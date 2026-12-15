
package com.gamebot.pote;

import com.gamebot.rodada.Rodada;
import com.gamebot.rodada.RodadaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PotePublicoService {

    private final RodadaService rodadaService;
    private final PoteService poteService;

    public PotePublicoService(
            RodadaService rodadaService,
            PoteService poteService
    ) {
        this.rodadaService = rodadaService;
        this.poteService = poteService;
    }

    @Transactional(readOnly = true)
    public PotePublicoDTO consultarPoteAtual() {

        try {
            Rodada rodada = rodadaService.buscarProximaRodadaDisponivel();

            Long valorPote = poteService.consultarValorPorRodada(
                    rodada.getId()
            );

            return new PotePublicoDTO(valorPote);

        } catch (IllegalStateException e) {
            return new PotePublicoDTO(0L);
        }
    }
}

