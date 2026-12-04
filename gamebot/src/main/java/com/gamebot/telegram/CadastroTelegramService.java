
package com.gamebot.telegram;

import com.gamebot.jogador.JogadorService;
import com.gamebot.jogador.dto.JogadorRequest;
import com.gamebot.pagamento.PagamentoService;
import com.gamebot.pagamento.PixConfig;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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

            enviar(chatId, "Cadastro cancelado. "
                    + "Quando quiser começar novamente, envie /start.");
            return;
        }

        if (texto.equals("/start")) {

            var cadastroExistente =
                    telegramRepository.findByTelegramUserId(telegramUserId);

            if (cadastroExistente.isPresent()
                    && cadastroExistente.get().isAtivo()) {

                enviar(chatId, "Você já está cadastrado no GameBot! 🎮");
                return;
            }

            conversaService.iniciar(telegramUserId);

            enviar(chatId, "Olá! Bem-vindo ao GameBot! 🎮\n\n"
                    + "Para começar, informe seu nome completo.");

            return;
        }

        Conversa conversa = conversaService.obter(telegramUserId);

        if (conversa == null) {
            enviar(chatId, "Para começar seu cadastro, envie /start.");
            return;
        }

        switch (conversa.getEtapa()) {

            case AGUARDANDO_NOME -> receberNome(
                    chatId, conversa, texto);

            case AGUARDANDO_EMAIL -> receberEmail(
                    chatId, conversa, texto);

            case AGUARDANDO_TELEFONE -> receberTelefone(
                    telegramUserId, chatId, conversa, texto);

            case FINALIZADO -> {
                conversaService.finalizar(telegramUserId);
                enviar(chatId, "Cadastro concluído! Envie /start "
                        + "para começar novamente.");
            }
        }
    }

    private void receberNome(
            Long chatId, Conversa conversa, String texto) {

        if (texto.length() < 2 || texto.length() > 120) {
            enviar(chatId, "Informe um nome com pelo menos "
                    + "2 caracteres e no máximo 120.");
            return;
        }

        conversa.setNome(texto);
        conversa.setEtapa(EtapaCadastro.AGUARDANDO_EMAIL);

        enviar(chatId, "Ótimo! Agora informe seu e-mail.");
    }

    private void receberEmail(
            Long chatId, Conversa conversa, String texto) {

        if (!texto.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            enviar(chatId, "Esse e-mail parece inválido. "
                    + "Digite um e-mail válido.");
            return;
        }

        conversa.setEmail(texto);
        conversa.setEtapa(EtapaCadastro.AGUARDANDO_TELEFONE);

        enviar(chatId, "Perfeito! Agora informe seu telefone "
                + "com DDD. Exemplo: 11999999999.");
    }


    private void receberTelefone(
            Long telegramUserId,
            Long chatId,
            Conversa conversa,
            String texto
    ) {

        String telefone = texto.replaceAll("\\D", "");

        if (!telefone.matches("^\\d{10,15}$")) {
            enviar(chatId, "Telefone inválido. Informe o número "
                    + "com DDD. Exemplo: 11999999999.");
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

            conversaService.finalizar(telegramUserId);

            if (!pixConfig.isHabilitado()) {
                enviar(chatId,
                        "Cadastro realizado com sucesso! 🎉\n\n"
                                + "Bem-vindo ao GameBot, " + jogador.nome() + "!\n\n"
                                + "A etapa de pagamentos ainda não está disponível.");
                return;
            }

            if (!pixConfig.estaConfigurado()) {
                enviar(chatId,
                        "Seu cadastro foi concluído, mas não foi possível "
                                + "carregar as instruções de pagamento. "
                                + "Entre em contato com o suporte.");
                return;
            }

            var pagamento = pagamentoService.criarPendente(
                    jogador.id(),
                    pixConfig.getValorCentavos()
            );

            java.math.BigDecimal valor = java.math.BigDecimal.valueOf(
                    pagamento.getValorCentavos(), 2
            );

            String valorFormatado = java.text.NumberFormat
                    .getCurrencyInstance(
                            new java.util.Locale("pt", "BR")
                    )
                    .format(valor);

            enviar(chatId,
                    "Cadastro realizado com sucesso! 🎉\n\n"
                            + "Olá, " + jogador.nome() + "!\n\n"
                            + "Valor: " + valorFormatado + "\n"
                            + "Chave Pix: " + pixConfig.getChave() + "\n"
                            + "Titular: " + pixConfig.getTitular() + "\n"
                            + "Instituição: " + pixConfig.getInstituicao() + "\n\n"
                            + "Referência: " + pagamento.getReferencia() + "\n\n"
                            + "Após a transferência, aguarde a conferência "
                            + "do pagamento pela administração. "
                            + "O envio de comprovante não confirma o recebimento.");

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


    private void enviar(Long chatId, String mensagem) {
        telegramApiClient.enviarMensagem(chatId, mensagem);
    }
}

