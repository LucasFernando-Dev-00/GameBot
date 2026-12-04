
package com.gamebot.telegram;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class TelegramApiClient {

    private final RestClient restClient;
    private final String token;

    public TelegramApiClient(
            @Value("${telegram.bot.token}") String token
    ) {
        this.token = token;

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
}

