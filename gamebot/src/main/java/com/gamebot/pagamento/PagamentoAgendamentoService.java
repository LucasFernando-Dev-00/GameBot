package com.gamebot.pagamento;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PagamentoAgendamentoService {

    private static final Logger log =
            LoggerFactory.getLogger(PagamentoAgendamentoService.class);

    private final PagamentoService pagamentoService;

    public PagamentoAgendamentoService(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @Scheduled(fixedDelay = 30_000)
    public void verificarAprovacoesVencidas() {

        int quantidade = pagamentoService.expirarAprovacoesVencidas();

        if (quantidade > 0) {
            log.info("{} pagamento(s) expiraram aguardando aprovação.",
                    quantidade);
        }
    }
}

