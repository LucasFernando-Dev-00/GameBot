package com.gamebot.telegram;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class TelegramApiClient {

    private final RestClient restClient;
    private final String token;
    private final Long adminTelegramId;

    public TelegramApiClient(
            @Value("${telegram.bot.token}") String token,
            @Value("${gamebot.admin.telegram-id}") Long adminTelegramId
    ) {
        this.token = token;
        this.adminTelegramId = adminTelegramId;

        this.restClient = RestClient.builder()
                .baseUrl("https://api.telegram.org")
                .build();
    }

    public JsonNode buscarAtualizacoes(Long offset) {

        return restClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                            .path("/bot{token}/getUpdates")
                            .queryParam("timeout", 25);

                    if (offset != null) {
                        builder.queryParam("offset", offset);
                    }

                    return builder.build(token);
                })
                .retrieve()
                .body(JsonNode.class);
    }

    public void enviarMensagem(Long chatId, String mensagem) {

        restClient.post()
                .uri("/bot{token}/sendMessage", token)
                .body(Map.of(
                        "chat_id", chatId,
                        "text", mensagem
                ))
                .retrieve()
                .toBodilessEntity();
    }

    public void enviarMensagemAdministrador(String mensagem) {
        enviarMensagem(adminTelegramId, mensagem);
    }

    public void responderCallback(
            String callbackQueryId,
            String mensagem,
            boolean mostrarAlerta
    ) {
        restClient.post()
                .uri("/bot{token}/answerCallbackQuery", token)
                .body(Map.of(
                        "callback_query_id", callbackQueryId,
                        "text", mensagem,
                        "show_alert", mostrarAlerta
                ))
                .retrieve()
                .toBodilessEntity();
    }

    public void enviarMensagemComBotoes(
            Long chatId,
            String mensagem,
            List<List<Map<String, String>>> botoes
    ) {
        Map<String, Object> replyMarkup = Map.of(
                "inline_keyboard", botoes
        );

        Map<String, Object> corpo = Map.of(
                "chat_id", chatId,
                "text", mensagem,
                "reply_markup", replyMarkup
        );

        restClient.post()
                .uri("/bot{token}/sendMessage", token)
                .body(corpo)
                .retrieve()
                .toBodilessEntity();
    }

    public void enviarMensagemAdministradorComBotoes(
            String mensagem,
            List<List<Map<String, String>>> botoes
    ) {
        enviarMensagemComBotoes(adminTelegramId, mensagem, botoes);
    }


    public void atualizarBotoes(
            Long chatId,
            Integer messageId,
            List<List<Map<String, String>>> botoes
    ) {
        Map<String, Object> replyMarkup = Map.of(
                "inline_keyboard", botoes
        );

        Map<String, Object> corpo = Map.of(
                "chat_id", chatId,
                "message_id", messageId,
                "reply_markup", replyMarkup
        );

        restClient.post()
                .uri("/bot{token}/editMessageReplyMarkup", token)
                .body(corpo)
                .retrieve()
                .toBodilessEntity();
    }


}


