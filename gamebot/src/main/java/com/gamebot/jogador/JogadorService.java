
package com.gamebot.jogador;

import com.gamebot.jogador.dto.JogadorRequest;
import com.gamebot.jogador.dto.JogadorResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class JogadorService {

    private final JogadorRepository repository;

    public JogadorService(JogadorRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public JogadorResponse cadastrar(JogadorRequest dados) {

        String email = normalizarEmail(dados.email());

        if (repository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este e-mail já está cadastrado."
            );
        }

        Jogador jogador = new Jogador(
                dados.nome().trim(),
                email,
                dados.telefone().trim()
        );

        return JogadorResponse.fromEntity(repository.save(jogador));
    }

    @Transactional(readOnly = true)
    public JogadorResponse buscarPorId(Long id) {

        Jogador jogador = buscarJogador(id);

        return JogadorResponse.fromEntity(jogador);
    }

    @Transactional(readOnly = true)
    public List<JogadorResponse> listarTodos() {

        return repository.findAll()
                .stream()
                .map(JogadorResponse::fromEntity)
                .toList();
    }

    @Transactional
    public JogadorResponse atualizar(Long id, JogadorRequest dados) {

        Jogador jogador = buscarJogador(id);

        if (!jogador.isAtivo()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não é possível atualizar um jogador desativado."
            );
        }

        String email = normalizarEmail(dados.email());

        if (repository.existsByEmailAndIdNot(email, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este e-mail já pertence a outro jogador."
            );
        }

        jogador.atualizarDados(
                dados.nome().trim(),
                email,
                dados.telefone().trim()
        );

        return JogadorResponse.fromEntity(jogador);
    }

    @Transactional
    public void desativar(Long id) {

        Jogador jogador = buscarJogador(id);

        jogador.desativar();
    }

    private Jogador buscarJogador(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Jogador não encontrado."
                ));
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}

