
package com.gamebot.participacao;

import com.gamebot.jogador.Jogador;
import com.gamebot.jogador.JogadorRepository;
import com.gamebot.rodada.Rodada;
import com.gamebot.rodada.RodadaRepository;
import com.gamebot.rodada.StatusRodada;
import com.gamebot.pagamento.Pagamento;
import com.gamebot.pagamento.PagamentoRepository;
import com.gamebot.pagamento.StatusPagamento;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ParticipacaoService {

    private final ParticipacaoRepository participacaoRepository;
    private final JogadorRepository jogadorRepository;
    private final RodadaRepository rodadaRepository;
    private final PagamentoRepository pagamentoRepository;

    public ParticipacaoService(
            ParticipacaoRepository participacaoRepository,
            JogadorRepository jogadorRepository,
            RodadaRepository rodadaRepository,
            PagamentoRepository pagamentoRepository
    ) {
        this.participacaoRepository = participacaoRepository;
        this.jogadorRepository = jogadorRepository;
        this.rodadaRepository = rodadaRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    @Transactional
    public Participacao criar(
            Long jogadorId,
            Long rodadaId,
            Long pagamentoId,
            List<Integer> numeros
    ) {

        // Verifica se foram enviados exatamente cinco números.
        if (numeros == null || numeros.size() != 5) {
            throw new IllegalArgumentException(
                    "Você precisa informar exatamente cinco números."
            );
        }

        // Verifica se os números estão entre 1 e 15.
        if (numeros.stream().anyMatch(n -> n == null || n < 1 || n > 15)) {
            throw new IllegalArgumentException(
                    "Os números devem estar entre 1 e 15."
            );
        }

        // Verifica se existem números repetidos.
        if (numeros.stream().distinct().count() != 5) {
            throw new IllegalArgumentException(
                    "Não é permitido repetir números."
            );
        }

        // Busca o jogador.
        Jogador jogador = jogadorRepository.findById(jogadorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Jogador não encontrado.")
                );

        // Busca a rodada.
        Rodada rodada = rodadaRepository.findById(rodadaId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Rodada não encontrada.")
                );

        // Verifica se a rodada está recebendo participações.
        if (rodada.getStatus() != StatusRodada.AGUARDANDO) {
            throw new IllegalStateException(
                    "Essa rodada não está recebendo participações."
            );
        }

        // Busca o pagamento.
        Pagamento pagamento = pagamentoRepository.findById(pagamentoId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Pagamento não encontrado.")
                );

        // Verifica se o pagamento foi aprovado.
        if (pagamento.getStatus() != StatusPagamento.APROVADO) {
            throw new IllegalStateException(
                    "Esse pagamento ainda não foi aprovado."
            );
        }

        // Verifica se o pagamento pertence ao jogador.
        if (!pagamento.getJogador().getId().equals(jogadorId)) {
            throw new IllegalStateException(
                    "Esse pagamento não pertence a este jogador."
            );
        }

        // Verifica se o pagamento já foi utilizado.
        boolean pagamentoUtilizado =
                participacaoRepository.existsByPagamentoId(pagamentoId);

        if (pagamentoUtilizado) {
            throw new IllegalStateException(
                    "Esse pagamento já foi utilizado em outra participação."
            );
        }

        // Organiza os números em ordem crescente.
        List<Integer> ordenados = numeros.stream()
                .sorted()
                .toList();

        Participacao participacao = new Participacao(
                jogador,
                rodada,
                pagamento,
                ordenados.get(0),
                ordenados.get(1),
                ordenados.get(2),
                ordenados.get(3),
                ordenados.get(4)
        );

        return participacaoRepository.save(participacao);
    }

    public List<Participacao> listarPorRodada(Long rodadaId) {
        return participacaoRepository.findByRodadaId(rodadaId);
    }

    public long contarPorRodada(Long rodadaId) {
        return participacaoRepository.countByRodadaId(rodadaId);
    }
}


