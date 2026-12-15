
package com.gamebot.rodada;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/rodadas")
public class RodadaController {

    private final RodadaService service;

    public RodadaController(RodadaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Rodada criar(@RequestBody CriarRodadaRequest request) {
        return service.criar(request.dataSorteio());
    }

    @GetMapping
    public List<Rodada> listarTodas() {
        return service.listarTodas();
    }

    @GetMapping("/{id}")
    public Rodada buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    public record CriarRodadaRequest(Instant dataSorteio) {
    }
}

