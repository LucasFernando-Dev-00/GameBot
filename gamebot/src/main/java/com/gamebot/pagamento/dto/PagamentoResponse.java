
package com.gamebot.pagamento.dto;

import com.gamebot.pagamento.StatusPagamento;

import java.time.Instant;
import java.util.UUID;

public record PagamentoResponse(
        Long id,
        UUID referencia,
        Long valorCentavos,
        String titularPix,
        StatusPagamento status,
        Instant criadoEm,
        Instant expiraEm,
        Instant confirmadoEm,
        Instant aprovadoEm,
        Instant decididoEm,
        String motivoRejeicao
) {
}

