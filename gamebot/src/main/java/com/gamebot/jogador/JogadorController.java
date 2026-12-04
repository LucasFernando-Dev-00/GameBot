
package com.gamebot.jogador;

import com.gamebot.jogador.dto.JogadorRequest;
import com.gamebot.jogador.dto.JogadorResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jogadores")
public class JogadorController {

    private final JogadorService service;

    public JogadorController(JogadorService service) {
        this.service = service;
    }

    // Cadastrar jogador
    @PostMapping
    public ResponseEntity<JogadorResponse> cadastrar(
            @Valid @RequestBody JogadorRequest dados) {

        JogadorResponse jogador = service.cadastrar(dados);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(jogador);
    }

    // Listar todos os jogadores
    @GetMapping
    public ResponseEntity<List<JogadorResponse>> listarTodos() {

        return ResponseEntity.ok(service.listarTodos());
    }

    // Buscar jogador pelo ID
    @GetMapping("/{id}")
    public ResponseEntity<JogadorResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.buscarPorId(id));
    }

    // Atualizar jogador
    @PutMapping("/{id}")
    public ResponseEntity<JogadorResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody JogadorRequest dados) {

        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    // Desativar jogador
    @PatchMapping("/{id}/desativar")
    public ResponseEntity<Void> desativar(
            @PathVariable Long id) {

        service.desativar(id);

        return ResponseEntity.noContent().build();
    }
}
