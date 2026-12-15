
package com.gamebot.pote;

import com.gamebot.pagamento.Pagamento;
import com.gamebot.pagamento.PagamentoRepository;
import com.gamebot.pagamento.StatusPagamento;
import com.gamebot.rodada.Rodada;
import com.gamebot.rodada.RodadaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PoteService {

    private final MovimentacaoPoteRepository movimentacaoRepository;
    private final PagamentoRepository pagamentoRepository;
    private final RodadaRepository rodadaRepository;

    public PoteService(
            MovimentacaoPoteRepository movimentacaoRepository,
            PagamentoRepository pagamentoRepository,
            RodadaRepository rodadaRepository
    ) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.rodadaRepository = rodadaRepository;
    }

    @Transactional
    public MovimentacaoPote registrar(
            Long pagamentoId,
            Long rodadaId
    ) {
        if (movimentacaoRepository.existsByPagamentoId(pagamentoId)) {
            throw new IllegalStateException(
                    "Esse pagamento já foi contabilizado no pote."
            );
        }

        Pagamento pagamento = pagamentoRepository.findById(pagamentoId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Pagamento não encontrado.")
                );

        if (pagamento.getStatus() != StatusPagamento.APROVADO) {
            throw new IllegalStateException(
                    "Somente pagamentos aprovados podem entrar no pote."
            );
        }

        Rodada rodada = rodadaRepository.findById(rodadaId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Rodada não encontrada.")
                );

        Long valorRecebido = pagamento.getValorCentavos();

        if (valorRecebido == null || valorRecebido <= 0) {
            throw new IllegalStateException("Valor do pagamento inválido.");
        }

        Long comissao = BigDecimal.valueOf(valorRecebido)
                .multiply(BigDecimal.valueOf(15))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
                .longValueExact();

        Long valorPote = valorRecebido - comissao;

        MovimentacaoPote movimentacao = new MovimentacaoPote(
                rodada,
                pagamento,
                valorRecebido,
                comissao,
                valorPote
        );

        return movimentacaoRepository.save(movimentacao);
    }

    @Transactional(readOnly = true)
    public Long consultarValorPorRodada(Long rodadaId) {
        return movimentacaoRepository.somarPotePorRodada(rodadaId);
    }
}
