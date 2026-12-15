
package com.gamebot.rodada;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RodadaAgendador {

    private final RodadaService rodadaService;

    public RodadaAgendador(RodadaService rodadaService) {
        this.rodadaService = rodadaService;
    }

    // Executa quando a aplicação termina de iniciar.
    @EventListener(ApplicationReadyEvent.class)
    public void aoIniciar() {
        rodadaService.criarRodadaDiariaSeNecessario();
    }

    // Executa diariamente à meia-noite e um minuto.
    @Scheduled(
            cron = "0 1 0 * * *",
            zone = "America/Sao_Paulo"
    )
    public void criarRodadaDiaria() {
        rodadaService.criarRodadaDiariaSeNecessario();
    }
}

