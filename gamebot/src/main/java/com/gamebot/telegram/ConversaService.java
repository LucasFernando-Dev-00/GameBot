package com.gamebot.telegram;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class ConversaService {

    private final ConcurrentMap<Long, Conversa> conversas =
            new ConcurrentHashMap<>();

    public void iniciar(Long telegramUserId) {
        conversas.put(telegramUserId, new Conversa());
    }

    public Conversa obter(Long telegramUserId) {
        return conversas.get(telegramUserId);
    }

    public void finalizar(Long telegramUserId) {
        conversas.remove(telegramUserId);
    }
}


