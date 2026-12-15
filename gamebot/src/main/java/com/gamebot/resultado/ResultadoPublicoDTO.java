package com.gamebot.resultado;

import java.time.Instant;
import java.util.List;

public record ResultadoPublicoDTO(
        Instant dataSorteio,
        List<Integer> numeros
) {
}
