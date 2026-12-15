
package com.gamebot.resultado;

import com.gamebot.rodada.Rodada;
import com.gamebot.rodada.RodadaRepository;
import com.gamebot.rodada.StatusRodada;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class SorteioAgendador {

    private final RodadaRepository rodadaRepository;
    private final SorteioService sorteioService;

    public SorteioAgendador(
            RodadaRepository rodadaRepository,
            SorteioService sorteioService
    ) {
        this.rodadaRepository = rodadaRepository;
        this.sorteioService = sorteioService;
    }

    // Executa diariamente às 17:30.
    @Scheduled(
            cron = "0 30 17 * * *",
            zone = "America/Sao_Paulo"
    )
    public void executarSorteioDiario() {

        List<Rodada> rodadas = rodadaRepository
                .findByStatusAndDataSorteioLessThanEqual(
                        StatusRodada.ENCERRADA,
                        Instant.now()
                );

        for (Rodada rodada : rodadas) {
            sorteioService.realizarSorteio(rodada.getId());
        }
    }
}

