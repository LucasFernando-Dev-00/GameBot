
package com.gamebot.participacao;

import com.gamebot.pote.PoteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConfirmacaoParticipacaoService {

    private final ParticipacaoService participacaoService;
    private final SelecaoParticipacaoService selecaoService;
    private final PoteService poteService;

    public ConfirmacaoParticipacaoService(
            ParticipacaoService participacaoService,
            SelecaoParticipacaoService selecaoService,
            PoteService poteService
    ) {
        this.participacaoService = participacaoService;
        this.selecaoService = selecaoService;
        this.poteService = poteService;
    }

    @Transactional
    public Participacao confirmar(
            Long jogadorId,
            Long rodadaId,
            Long pagamentoId,
            List<Integer> numeros
    ) {
        // 1. Registra a participação
        Participacao participacao = participacaoService.criar(
                jogadorId,
                rodadaId,
                pagamentoId,
                numeros
        );

        // 2. Finaliza a seleção dos números
        selecaoService.finalizar(pagamentoId, jogadorId);

        // 3. Contabiliza o valor no pote
        poteService.registrar(pagamentoId, rodadaId);

        return participacao;
    }
}

