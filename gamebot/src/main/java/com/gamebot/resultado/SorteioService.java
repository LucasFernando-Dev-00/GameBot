package com.gamebot.resultado;

import com.gamebot.rodada.GeradorNumeros;
import com.gamebot.rodada.Rodada;
import com.gamebot.rodada.RodadaRepository;
import com.gamebot.rodada.StatusRodada;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SorteioService {

    private final GeradorNumeros gerador;
    private final ResultadoRepository resultadoRepository;
    private final RodadaRepository rodadaRepository;

    public SorteioService(
            GeradorNumeros gerador,
            ResultadoRepository resultadoRepository,
            RodadaRepository rodadaRepository
    ) {
        this.gerador = gerador;
        this.resultadoRepository = resultadoRepository;
        this.rodadaRepository = rodadaRepository;
    }

    @Transactional
    public Resultado realizarSorteio(Long rodadaId) {

        Rodada rodada = rodadaRepository.findById(rodadaId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Rodada não encontrada.")
                );

        if (rodada.getStatus() != StatusRodada.ENCERRADA) {
            throw new IllegalStateException(
                    "A rodada precisa estar encerrada."
            );
        }

        if (resultadoRepository.findByRodadaId(rodadaId).isPresent()) {
            throw new IllegalStateException(
                    "Essa rodada já possui um resultado."
            );
        }

        List<Integer> numeros = gerador.gerar();

        Resultado resultado = new Resultado(
                rodada,
                numeros.get(0),
                numeros.get(1),
                numeros.get(2),
                numeros.get(3),
                numeros.get(4)
        );

        rodada.marcarComoSorteada();

        return resultadoRepository.save(resultado);
    }
}

