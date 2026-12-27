
package com.gamebot.telegram;

import com.gamebot.jogador.JogadorService;
import com.gamebot.jogador.dto.JogadorRequest;
import com.gamebot.pagamento.PagamentoService;
import com.gamebot.telegram.PixConfig;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CadastroTelegramService {

    private final ConversaService conversaService;
    private final JogadorService jogadorService;
    private final TelegramJogadorService telegramJogadorService;
    private final TelegramJogadorRepository telegramRepository;
    private final TelegramApiClient telegramApiClient;
    private final PagamentoService pagamentoService;
    private final PixConfig pixConfig;

    public CadastroTelegramService(
            ConversaService conversaService,
            JogadorService jogadorService,
            TelegramJogadorService telegramJogadorService,
            TelegramJogadorRepository telegramRepository,
            TelegramApiClient telegramApiClient,
            PagamentoService pagamentoService,
            PixConfig pixConfig
    ) {
        this.conversaService = conversaService;
        this.jogadorService = jogadorService;
        this.telegramJogadorService = telegramJogadorService;
        this.telegramRepository = telegramRepository;
        this.telegramApiClient = telegramApiClient;
        this.pagamentoService = pagamentoService;
        this.pixConfig = pixConfig;
    }

    public void processar(Long telegramUserId, Long chatId, String texto) {

        texto = texto.trim();

        if (texto.equals("/cancel")) {
            conversaService.finalizar(telegramUserId);

            enviar(chatId,
                    "Processo cancelado. "
                            + "Quando quiser começar novamente, envie /start.");

            return;
        }


        if (texto.equals("/start")) {

            var cadastroExistente =
                    telegramRepository.buscarComJogador(telegramUserId);

            if (cadastroExistente.isPresent()
                    && cadastroExistente.get().isAtivo()) {

                var jogador = cadastroExistente.get().getJogador();

                // Inicia uma conversa para a nova participação.
                conversaService.iniciar(telegramUserId);

                Conversa conversa = conversaService.obter(telegramUserId);

                // Recupera os dados do jogador já cadastrado.
                conversa.setJogadorId(jogador.getId());
                conversa.setNome(jogador.getNome());

                // Encaminha diretamente para o pagamento.
                conversa.setEtapa(EtapaCadastro.AGUARDANDO_TITULAR_PIX);

                enviar(chatId,
                        "Olá, " + jogador.getNome() + "! 🎮\n\n"
                                + "Vamos participar de uma nova rodada!\n\n"
                                + "Para continuar, informe o nome completo "
                                + "do titular da conta Pix que será utilizada.");

                return;
            }

            conversaService.iniciar(telegramUserId);

            enviar(chatId,
                    "Olá! Bem-vindo ao Prêmio Dourado! 🎮\n\n"
                            + "Para começar, informe seu nome completo.");

            return;
        }


        Conversa conversa = conversaService.obter(telegramUserId);

        if (conversa == null) {
            enviar(chatId, "Para começar seu cadastro, envie /start.");
            return;
        }

        switch (conversa.getEtapa()) {

            case AGUARDANDO_NOME ->
                    receberNome(chatId, conversa, texto);

            case AGUARDANDO_EMAIL ->
                    receberEmail(chatId, conversa, texto);

            case AGUARDANDO_TELEFONE ->
                    receberTelefone(telegramUserId, chatId, conversa, texto);

            case AGUARDANDO_TITULAR_PIX ->
                    receberTitularPix(telegramUserId, chatId, conversa, texto);

            case FINALIZADO -> {
                conversaService.finalizar(telegramUserId);
                enviar(chatId,
                        "Cadastro concluído! Envie /start para começar novamente.");
            }
        }
    }

    private void receberNome(
            Long chatId,
            Conversa conversa,
            String texto
    ) {

        if (texto.length() < 2 || texto.length() > 120) {
            enviar(chatId,
                    "Informe um nome com pelo menos 2 caracteres "
                            + "e no máximo 120.");
            return;
        }

        conversa.setNome(texto);
        conversa.setEtapa(EtapaCadastro.AGUARDANDO_EMAIL);

        enviar(chatId, "Ótimo! Agora informe seu e-mail.");
    }

    private void receberEmail(
            Long chatId,
            Conversa conversa,
            String texto
    ) {

        if (!texto.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            enviar(chatId,
                    "Esse e-mail parece inválido. Digite um e-mail válido.");
            return;
        }

        conversa.setEmail(texto);
        conversa.setEtapa(EtapaCadastro.AGUARDANDO_TELEFONE);

        enviar(chatId,
                "Perfeito! Agora informe seu telefone com DDD. "
                        + "Exemplo: 11999999999.");
    }

    private void receberTelefone(
            Long telegramUserId,
            Long chatId,
            Conversa conversa,
            String texto
    ) {

        String telefone = texto.replaceAll("\\D", "");

        if (!telefone.matches("^\\d{10,15}$")) {
            enviar(chatId,
                    "Telefone inválido. Informe o número com DDD. "
                            + "Exemplo: 11999999999.");
            return;
        }

        try {

            var jogador = jogadorService.cadastrar(
                    new JogadorRequest(
                            conversa.getNome(),
                            conversa.getEmail(),
                            telefone
                    )
            );

            telegramJogadorService.vincular(
                    jogador.id(),
                    telegramUserId,
                    chatId
            );

            if (!pixConfig.isHabilitado()) {

                conversaService.finalizar(telegramUserId);

                enviar(chatId,
                        "Cadastro realizado com sucesso! 🎉\n\n"
                                + "Bem-vindo ao Prêmio Dourado, "
                                + jogador.nome() + "!\n\n"
                                + "A etapa de pagamentos ainda não está disponível.");

                return;
            }

            if (!pixConfig.estaConfigurado()) {

                conversaService.finalizar(telegramUserId);

                enviar(chatId,
                        "Seu cadastro foi concluído, mas não foi possível "
                                + "carregar as instruções de pagamento. "
                                + "Entre em contato com o suporte.");

                return;
            }

            conversa.setJogadorId(jogador.id());
            conversa.setEtapa(EtapaCadastro.AGUARDANDO_TITULAR_PIX);

            enviar(chatId,
                    "Cadastro realizado com sucesso! 🎉\n\n"
                            + "Olá, " + jogador.nome() + "!\n\n"
                            + "Agora informe o nome completo do titular "
                            + "da conta Pix que será utilizada.");

        } catch (ResponseStatusException e) {

            if (e.getStatusCode() == HttpStatus.CONFLICT) {

                conversa.setEtapa(EtapaCadastro.AGUARDANDO_EMAIL);

                enviar(chatId,
                        "Esse e-mail já está cadastrado ou existe "
                                + "um conflito no cadastro.\n\n"
                                + "Informe outro e-mail para continuar.");

                return;
            }

            throw e;
        }
    }

    private void receberTitularPix(
            Long telegramUserId,
            Long chatId,
            Conversa conversa,
            String texto
    ) {

        if (texto.length() < 3 || texto.length() > 150) {
            enviar(chatId,
                    "Informe o nome do titular do Pix "
                            + "com pelo menos 3 caracteres e no máximo 150.");
            return;
        }

        try {

            var pagamento = pagamentoService.criarPendente(
                    conversa.getJogadorId(),
                    pixConfig.getValorCentavos(),
                    texto
            );

            BigDecimal valor = BigDecimal.valueOf(
                    pagamento.getValorCentavos(), 2
            );

            String valorFormatado = NumberFormat
                    .getCurrencyInstance(new Locale("pt", "BR"))
                    .format(valor);

            List<List<Map<String, String>>> botoes = List.of(
                    List.of(
                            Map.of(
                                    "text", "Já fiz o Pix",
                                    "callback_data", "pagamento:confirmar:"
                                            + pagamento.getReferencia()
                            )
                    )
            );

            telegramApiClient.enviarMensagemComBotoes(
                    chatId,
                    "Solicitação de participação criada! 🎮\n\n"
                            + "Sua participação na próxima rodada está quase pronta!\n\n"
                            + "Valor: " + valorFormatado + "\n\n"
                            + "Para realizar o pagamento:\n"
                            + "1. Acesse nossa página de pagamento.\n"
                            + "2. Copie o código Pix.\n"
                            + "3. Realize a transferência.\n"
                            + "4. Volte aqui e clique em 'Já fiz o Pix'.\n\n"
                            + "Página de pagamento:\n"
                            + "https://gamebot-produ1.vercel.app/pix.html\n\n"
                            + "Após confirmar, seu pagamento será enviado "
                            + "para conferência da administração.",
                    botoes
            );

        } catch (ResponseStatusException e) {

            enviar(chatId,
                    "Não foi possível criar sua solicitação: "
                            + e.getReason());

            conversaService.finalizar(telegramUserId);
        }
    }

    private void enviar(Long chatId, String mensagem) {
        telegramApiClient.enviarMensagem(chatId, mensagem);
    }
}


