
package com.gamebot.participacao;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/participacoes")
public class ParticipacaoController {

    private final ParticipacaoService service;

    public ParticipacaoController(ParticipacaoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Participacao criar(@RequestBody CriarParticipacaoRequest request) {
        return service.criar(
                request.jogadorId(),
                request.rodadaId(),
                request.pagamentoId(),
                request.numeros()
        );
    }

    @GetMapping("/rodada/{rodadaId}")
    public List<Participacao> listarPorRodada(
            @PathVariable Long rodadaId
    ) {
        return service.listarPorRodada(rodadaId);
    }

    @GetMapping("/rodada/{rodadaId}/quantidade")
    public long contarPorRodada(@PathVariable Long rodadaId) {
        return service.contarPorRodada(rodadaId);
    }

    public record CriarParticipacaoRequest(
            Long jogadorId,
            Long rodadaId,
            Long pagamentoId,
            List<Integer> numeros
    ) {}
}


