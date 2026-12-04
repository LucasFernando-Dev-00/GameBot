
package com.gamebot.jogador.dto;

import com.gamebot.jogador.Jogador;
import java.time.Instant;

public record JogadorResponse(
        Long id,
        String nome,
        String email,
        String telefone,
        boolean ativo,
        Instant criadoEm
) {

    public static JogadorResponse fromEntity(Jogador jogador) {
        return new JogadorResponse(
                jogador.getId(),
                jogador.getNome(),
                jogador.getEmail(),
                jogador.getTelefone(),
                jogador.isAtivo(),
                jogador.getCriadoEm()
        );
    }
}
