
package com.gamebot.telegram;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class TelegramPollingService {

    private static final Logger log =
            LoggerFactory.getLogger(TelegramPollingService.class);

    private final TelegramApiClient telegramApiClient;
    private final CadastroTelegramService cadastroTelegramService;

    private Long ultimoOffset = null;

    public TelegramPollingService(
            TelegramApiClient telegramApiClient,
            CadastroTelegramService cadastroTelegramService
    ) {
        this.telegramApiClient = telegramApiClient;
        this.cadastroTelegramService = cadastroTelegramService;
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

                JsonNode mensagem = atualizacao.path("message");

                if (mensagem.hasNonNull("text")
                        && mensagem.hasNonNull("from")
                        && mensagem.hasNonNull("chat")) {

                    JsonNode chat = mensagem.path("chat");
                    JsonNode remetente = mensagem.path("from");

                    // Por enquanto, aceitamos somente conversas privadas.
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
            log.error("Erro ao processar atualizações do Telegram: {}",
                    e.getMessage());
        }
    }
}

