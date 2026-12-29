
package com.gamebot.telegram;

import com.fasterxml.jackson.databind.JsonNode;
import com.gamebot.pagamento.PagamentoService;
import com.gamebot.pagamento.StatusPagamento;
import com.gamebot.participacao.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.gamebot.rodada.Rodada;
import com.gamebot.rodada.RodadaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;


import java.util.UUID;

@Service
public class TelegramPollingService {

    private static final Logger log =
            LoggerFactory.getLogger(TelegramPollingService.class);

    private final TelegramApiClient telegramApiClient;
    private final CadastroTelegramService cadastroTelegramService;
    private final PagamentoService pagamentoService;
    private final Long adminTelegramId;
    private final TelegramJogadorRepository telegramJogadorRepository;
    private final ConversaService conversaService;
    private final RodadaService rodadaService;
    private final ParticipacaoService participacaoService;
    private final SelecaoParticipacaoService selecaoParticipacaoService;
    private final ConfirmacaoParticipacaoService confirmacaoParticipacaoService;

    private Long ultimoOffset = null;

    public TelegramPollingService(
            TelegramApiClient telegramApiClient,
            CadastroTelegramService cadastroTelegramService,
            PagamentoService pagamentoService,
            @Value("${gamebot.admin.telegram-id}") Long adminTelegramId,
            TelegramJogadorRepository telegramJogadorRepository,
            ConversaService conversaService,
            RodadaService rodadaService,
            ParticipacaoService participacaoService,
            SelecaoParticipacaoService selecaoParticipacaoService,
            ConfirmacaoParticipacaoService confirmacaoParticipacaoService
    ) {
        this.telegramApiClient = telegramApiClient;
        this.cadastroTelegramService = cadastroTelegramService;
        this.pagamentoService = pagamentoService;
        this.adminTelegramId = adminTelegramId;
        this.telegramJogadorRepository = telegramJogadorRepository;
        this.conversaService = conversaService;
        this.rodadaService = rodadaService;
        this.participacaoService = participacaoService;
        this.selecaoParticipacaoService = selecaoParticipacaoService;
        this.confirmacaoParticipacaoService = confirmacaoParticipacaoService;
    }

    @Scheduled(fixedDelay = 1000)
    public void receberMensagens() {

        try {
            JsonNode resposta =
                    telegramApiClient.buscarAtualizacoes(ultimoOffset);

            if (resposta == null || !resposta.path("ok").asBoolean()) {
                return;
            }

            JsonNode atualizacoes = resposta.path("result");

            for (JsonNode atualizacao : atualizacoes) {

                long updateId =
                        atualizacao.path("update_id").asLong();

                if (atualizacao.hasNonNull("callback_query")) {
                    processarCallback(atualizacao.path("callback_query"));
                }

                JsonNode mensagem = atualizacao.path("message");

                if (mensagem.hasNonNull("text")
                        && mensagem.hasNonNull("from")
                        && mensagem.hasNonNull("chat")) {

                    JsonNode chat = mensagem.path("chat");
                    JsonNode remetente = mensagem.path("from");

                    if ("private".equals(chat.path("type").asText())) {

                        Long chatId = chat.path("id").asLong();
                        Long telegramUserId =
                                remetente.path("id").asLong();

                        String texto =
                                mensagem.path("text").asText();

                        cadastroTelegramService.processar(
                                telegramUserId,
                                chatId,
                                texto
                        );
                    }
                }

                ultimoOffset = updateId + 1;
            }

        } catch (Exception e) {
            log.error(
                    "Erro ao processar atualizações do Telegram",
                    e
            );
        }
    }



    private void processarCallback(JsonNode callback) {

        String callbackId = callback.path("id").asText();
        Long usuarioId = callback.path("from").path("id").asLong();
        String dados = callback.path("data").asText();

        try {

            if (dados == null || dados.isBlank()) {
                telegramApiClient.responderCallback(callbackId, "Ação inválida.", true);
                return;
            }

            String[] partes = dados.trim().split(":");
            log.info("Callback recebido: usuarioId={}, dados='{}', partes={}",
                    usuarioId, dados, java.util.Arrays.toString(partes));

// Primeiro verifica se é uma ação de seleção.
            if (partes[0].equals("selecao")) {

                if (partes.length != 4) {
                    telegramApiClient.responderCallback(
                            callbackId,
                            "Ação de seleção inválida.",
                            true
                    );
                    return;
                }

                processarSelecao(
                        callbackId,
                        usuarioId,
                        partes,
                        callback
                );
                return;
            }

            // 2. NOVO: Verifica se é ação pós-participação ("Nova aposta" / "Encerrar").
            if (partes.length >= 2 && ("pos".equals(partes[0]) || "pos_participacao".equals(partes[0]))) {

                if (partes.length != 2 && partes.length != 3) {
                    telegramApiClient.responderCallback(callbackId, "Ação inválida.", true);
                    return;
                }

                Long chatId = callback.path("message").path("chat").path("id").asLong();
                String acaoPos = partes[1];

                switch (acaoPos) {
                    case "nova" -> {
                        telegramApiClient.responderCallback(
                                callbackId,
                                "Iniciando nova aposta...",
                                false
                        );
                        cadastroTelegramService.processar(usuarioId, chatId, "/start");
                    }
                    case "encerrar" -> {
                        telegramApiClient.responderCallback(
                                callbackId,
                                "Conversa encerrada.",
                                false
                        );
                        telegramApiClient.enviarMensagem(
                                chatId,
                                "Conversa encerrada por aqui! Quando quiser jogar de novo, basta enviar /start. Boa sorte! 🍀"
                        );
                    }
                    default -> telegramApiClient.responderCallback(
                            callbackId,
                            "Ação desconhecida.",
                            true
                    );
                }
                return;
            }

// As ações de pagamento continuam exigindo 3 partes.
            if (partes.length != 3) {
                telegramApiClient.responderCallback(
                        callbackId,
                        "Ação inválida.",
                        true
                );
                return;
            }

// As demais ações continuam sendo de pagamento.
            if (!partes[0].equals("pagamento")) {
                telegramApiClient.responderCallback(
                        callbackId,
                        "Ação inválida.",
                        true
                );
                return;
            }

            String acao = partes[1];
            UUID referencia;
            try {
                referencia = UUID.fromString(partes[2]);
            } catch (IllegalArgumentException e) {
                telegramApiClient.responderCallback(
                        callbackId,
                        "Referência de pagamento inválida.",
                        true
                );
                return;
            }

            switch (acao) {

                // JOGADOR CONFIRMA QUE FEZ O PIX
                case "confirmar" -> {

                    var pagamento =
                            pagamentoService.buscarPorReferenciaPublica(referencia);

                    var vinculo = telegramJogadorRepository
                            .findByTelegramUserId(usuarioId);

                    if (vinculo.isEmpty()
                            || !vinculo.get().isAtivo()
                            || !vinculo.get().getJogador().getId()
                            .equals(pagamento.getJogador().getId())) {

                        telegramApiClient.responderCallback(
                                callbackId,
                                "Este pagamento não pertence à sua conta.",
                                true
                        );
                        return;
                    }

                    pagamento = pagamentoService.confirmarPagamento(referencia);

                    if (!pagamento.getStatus().name()
                            .equals("AGUARDANDO_APROVACAO")) {

                        telegramApiClient.responderCallback(
                                callbackId,
                                "Esse pagamento não pode ser confirmado.",
                                true
                        );
                        return;
                    }

                    String mensagemAdmin =
                            "🔔 PAGAMENTO AGUARDANDO CONFERÊNCIA\n\n"
                                    + "Jogador: " + pagamento.getJogador().getNome() + "\n"
                                    + "Titular Pix: " + pagamento.getTitularPix() + "\n"
                                    + "Valor: R$ "
                                    + java.math.BigDecimal.valueOf(
                                    pagamento.getValorCentavos(), 2
                            )
                                    + "\nReferência: " + referencia;

                    var botoes = java.util.List.of(
                            java.util.List.of(
                                    java.util.Map.of(
                                            "text", "✅ Aprovar",
                                            "callback_data",
                                            "pagamento:aprovar:" + referencia
                                    ),
                                    java.util.Map.of(
                                            "text", "❌ Rejeitar",
                                            "callback_data",
                                            "pagamento:rejeitar:" + referencia
                                    )
                            )
                    );

                    telegramApiClient.enviarMensagemAdministradorComBotoes(
                            mensagemAdmin,
                            botoes
                    );

                    telegramApiClient.responderCallback(
                            callbackId,
                            "Solicitação enviada para conferência!",
                            false
                    );
                }

                // ADMINISTRADOR APROVA

                case "aprovar" -> {

                    // Confere se quem clicou é o administrador.
                    if (!usuarioId.equals(adminTelegramId)) {
                        telegramApiClient.responderCallback(
                                callbackId,
                                "Você não tem autorização.",
                                true
                        );
                        return;
                    }

                    // Busca o pagamento.
                    var pagamento =
                            pagamentoService.buscarPorReferenciaPublica(referencia);

                    // Verifica o status antes de aprovar.
                    if (pagamento.getStatus() == StatusPagamento.AGUARDANDO_APROVACAO) {

                        pagamento = pagamentoService.aprovar(referencia, usuarioId);

                    } else if (pagamento.getStatus() != StatusPagamento.APROVADO) {

                        telegramApiClient.responderCallback(
                                callbackId,
                                "Este pagamento não pode ser aprovado.",
                                true
                        );
                        return;
                    }

                    Long jogadorId = pagamento.getJogador().getId();

                    // Busca o vínculo do jogador com o Telegram.
                    var vinculo = telegramJogadorRepository
                            .findByJogadorIdAndAtivoTrue(jogadorId);

                    if (vinculo.isEmpty()) {
                        throw new IllegalStateException(
                                "Jogador não possui vínculo ativo com Telegram."
                        );
                    }

                    Long chatId = vinculo.get().getChatId();

                    // Verifica se já existe uma seleção para este pagamento.
                    var existente = selecaoParticipacaoService
                            .buscarExistentePorPagamento(pagamento.getId());

                    SelecaoParticipacao selecao;

                    if (existente.isPresent()) {

                        selecao = existente.get();

                        if (!selecao.getJogador().getId().equals(jogadorId)) {
                            throw new IllegalStateException(
                                    "Esta seleção pertence a outro jogador."
                            );
                        }

                        if (selecao.getStatus() != StatusSelecao.EM_ANDAMENTO) {
                            telegramApiClient.responderCallback(
                                    callbackId,
                                    "Esta participação já foi finalizada.",
                                    true
                            );
                            return;
                        }

                    } else {

                        // Só procura uma nova rodada se ainda não existir seleção.
                        Rodada rodada =
                                rodadaService.buscarProximaRodadaDisponivel();

                        selecao = selecaoParticipacaoService.iniciarOuRecuperar(
                                jogadorId,
                                rodada.getId(),
                                pagamento.getId()
                        );
                    }

                    // Recupera os números que já foram selecionados.
                    int quantidade = selecao.getNumerosSelecionados().size();

                    // Envia ou reenvia os botões ao jogador.
                    telegramApiClient.enviarMensagemComBotoes(
                            chatId,
                            "🎉 PAGAMENTO APROVADO!\n\n"
                                    + "Sua participação foi liberada.\n\n"
                                    + "🎮 Rodada: " + selecao.getRodada().getId() + "\n\n"
                                    + "Escolha exatamente 5 números entre 1 e 15.\n"
                                    + "Clique novamente em um número para desmarcá-lo.\n\n"
                                    + "Selecionados: " + quantidade + " de 5",
                            construirBotoesSelecao(selecao)
                    );

                    telegramApiClient.responderCallback(
                            callbackId,
                            "Pagamento aprovado e seleção preparada!",
                            false
                    );
                }


                // ADMINISTRADOR REJEITA
                case "rejeitar" -> {

                    if (!usuarioId.equals(adminTelegramId)) {
                        telegramApiClient.responderCallback(
                                callbackId,
                                "Você não tem autorização.",
                                true
                        );
                        return;
                    }

                    var pagamento =
                            pagamentoService.buscarPorReferenciaPublica(referencia);

                    pagamentoService.rejeitar(
                            referencia,
                            "Rejeitado pelo administrador",
                            usuarioId
                    );

                    notificarJogador(
                            pagamento.getJogador().getId(),
                            "❌ Seu pagamento não foi aprovado.\n\n"
                                    + "Entre em contato com a administração "
                                    + "para obter mais informações."
                    );

                    telegramApiClient.responderCallback(
                            callbackId,
                            "Pagamento rejeitado.",
                            false
                    );
                }

                default -> telegramApiClient.responderCallback(
                        callbackId,
                        "Ação desconhecida.",
                        true
                );
            }

        } catch (Exception e) {

            log.error("Erro ao processar callback do Telegram", e);

            try {
                telegramApiClient.responderCallback(
                        callbackId,
                        "Não foi possível processar essa solicitação.",
                        true
                );
            } catch (Exception erroResposta) {
                log.error(
                        "Não foi possível responder ao callback do Telegram.",
                        erroResposta
                );
            }

            // Informa ao método de polling que houve uma falha.
            throw new IllegalStateException(
                    "Falha ao processar callback do Telegram.",
                    e
            );
        }
    }


    private void notificarJogador(Long jogadorId, String mensagem) {

        var vinculo = telegramJogadorRepository
                .findByJogadorIdAndAtivoTrue(jogadorId);

        if (vinculo.isEmpty()) {
            log.warn("Jogador {} não possui vínculo ativo com Telegram.", jogadorId);
            return;
        }

        Long chatId = vinculo.get().getChatId();

        telegramApiClient.enviarMensagem(chatId, mensagem);
    }


    private void processarSelecao(
            String callbackId,
            Long usuarioId,
            String[] partes,
            JsonNode callback
    ) {
        try {
            // Recupera o ID do pagamento.
            Long pagamentoId = Long.parseLong(partes[2]);

            // Busca a seleção persistida no PostgreSQL.
            SelecaoParticipacao selecao =
                    selecaoParticipacaoService.buscarPorPagamento(pagamentoId);

            // Confere se o Telegram pertence ao jogador.
            var vinculo = telegramJogadorRepository
                    .findByTelegramUserId(usuarioId);

            if (vinculo.isEmpty()
                    || !vinculo.get().isAtivo()
                    || !vinculo.get().getJogador().getId()
                    .equals(selecao.getJogador().getId())) {

                telegramApiClient.responderCallback(
                        callbackId,
                        "Você não tem autorização para alterar esta seleção.",
                        true
                );
                return;
            }

            // Não permite alterar uma seleção já finalizada.
            if (selecao.getStatus() != StatusSelecao.EM_ANDAMENTO) {
                telegramApiClient.responderCallback(
                        callbackId,
                        "Esta participação já foi finalizada.",
                        true
                );
                return;
            }

            String acao = partes[1];

            switch (acao) {

                // Selecionar ou desmarcar número.
                case "numero" -> {

                    Integer numero = Integer.parseInt(partes[3]);

                    selecao = selecaoParticipacaoService.alternarNumero(
                            pagamentoId,
                            selecao.getJogador().getId(),
                            numero
                    );

                    Long chatId = callback.path("message")
                            .path("chat").path("id").asLong();

                    Integer messageId = callback.path("message")
                            .path("message_id").asInt();

                    telegramApiClient.atualizarBotoes(
                            chatId,
                            messageId,
                            construirBotoesSelecao(selecao)
                    );

                    telegramApiClient.responderCallback(
                            callbackId,
                            "Selecionados: "
                                    + selecao.getNumerosSelecionados().size()
                                    + " de 5",
                            false
                    );
                }

                // Confirmar participação.
                case "confirmar" -> {

                    var numeros = selecao.getNumerosSelecionados();

                    if (numeros.size() != 5) {
                        telegramApiClient.responderCallback(
                                callbackId,
                                "Você precisa selecionar exatamente 5 números.",
                                true
                        );
                        return;
                    }

                    Long jogadorId = selecao.getJogador().getId();
                    Long rodadaId = selecao.getRodada().getId();

                    // Registra a participação, finaliza a seleção
                    // e contabiliza o valor no pote.
                    confirmacaoParticipacaoService.confirmar(
                            jogadorId,
                            rodadaId,
                            pagamentoId,
                            numeros
                    );

                    Long chatId = callback.path("message")
                            .path("chat").path("id").asLong();

                    String textoConfirmacao = "🎉 PARTICIPAÇÃO REGISTRADA!\n\n"
                            + "Seus números: " + numeros + "\n\n"
                            + "Boa sorte! 🍀";

                    var botoesPosParticipacao = java.util.List.of(
                            java.util.List.of(
                                    java.util.Map.of(
                                            "text", "🎲 Nova aposta",
                                            "callback_data", "pos_participacao:nova:" + rodadaId
                                    ),
                                    java.util.Map.of(
                                            "text", "✅ Encerrar",
                                            "callback_data", "pos_participacao:encerrar:" + rodadaId
                                    )
                            )
                    );

                    telegramApiClient.enviarMensagemComBotoes(
                            chatId,
                            textoConfirmacao,
                            botoesPosParticipacao
                    );

                    // Responde o callback da confirmação para fechar o loading do botão
                    telegramApiClient.responderCallback(
                            callbackId,
                            "Participação confirmada!",
                            false
                    );
                }

                default -> telegramApiClient.responderCallback(
                        callbackId,
                        "Ação desconhecida.",
                        true
                );
            }

        } catch (IllegalStateException | IllegalArgumentException e) {

            telegramApiClient.responderCallback(
                    callbackId,
                    e.getMessage() != null
                            ? e.getMessage()
                            : "Não foi possível processar essa seleção.",
                    true
            );
        }
    }

    private java.util.List<java.util.List<java.util.Map<String, String>>>
    construirBotoesSelecao(SelecaoParticipacao selecao) {

        var botoes = new java.util.ArrayList<
                java.util.List<java.util.Map<String, String>>
                >();

        var selecionados = selecao.getNumerosSelecionados();

        Long pagamentoId = selecao.getPagamento().getId();

        for (int inicio = 1; inicio <= 15; inicio += 3) {

            var linha = new java.util.ArrayList<
                    java.util.Map<String, String>
                    >();

            for (int numero = inicio; numero < inicio + 3; numero++) {

                boolean selecionado = selecionados.contains(numero);

                String texto = selecionado
                        ? "✅ " + numero
                        : String.valueOf(numero);

                linha.add(java.util.Map.of(
                        "text", texto,
                        "callback_data",
                        "selecao:numero:" + pagamentoId + ":" + numero
                ));
            }

            botoes.add(linha);
        }

        botoes.add(java.util.List.of(
                java.util.Map.of(
                        "text", "✅ Confirmar números (5)",
                        "callback_data",
                        "selecao:confirmar:" + pagamentoId + ":ok"
                )
        ));

        return botoes;
    }



}
