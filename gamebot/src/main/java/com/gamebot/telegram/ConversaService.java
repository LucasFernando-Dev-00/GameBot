package com.gamebot.telegram;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class ConversaService {

    // Conversas utilizadas durante o cadastro.
    private final ConcurrentMap<Long, Conversa> conversas =
            new ConcurrentHashMap<>();

    // Cada pagamento terá sua própria seleção.
    private final ConcurrentMap<Long, Conversa> selecoes =
            new ConcurrentHashMap<>();

    public void iniciar(Long telegramUserId) {
        conversas.put(telegramUserId, new Conversa());
    }

    public Conversa obter(Long telegramUserId) {
        return conversas.get(telegramUserId);
    }

    public Conversa iniciarSelecao(
            Long telegramUserId,
            Long jogadorId,
            Long pagamentoId,
            Long rodadaId
    ) {
        Conversa conversa = new Conversa();

        conversa.setJogadorId(jogadorId);
        conversa.setPagamentoId(pagamentoId);
        conversa.setRodadaId(rodadaId);

        selecoes.put(pagamentoId, conversa);

        return conversa;
    }

    public Conversa obterSelecao(Long pagamentoId) {
        return selecoes.get(pagamentoId);
    }

    public void finalizarSelecao(Long pagamentoId) {
        selecoes.remove(pagamentoId);
    }

    public void finalizar(Long telegramUserId) {
        conversas.remove(telegramUserId);
    }
}




