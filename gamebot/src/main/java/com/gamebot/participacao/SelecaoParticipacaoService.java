
package com.gamebot.participacao;

import com.gamebot.jogador.Jogador;
import com.gamebot.jogador.JogadorRepository;
import com.gamebot.pagamento.Pagamento;
import com.gamebot.pagamento.PagamentoRepository;
import com.gamebot.pagamento.StatusPagamento;
import com.gamebot.rodada.Rodada;
import com.gamebot.rodada.RodadaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SelecaoParticipacaoService {

    private final SelecaoParticipacaoRepository selecaoRepository;
    private final JogadorRepository jogadorRepository;
    private final RodadaRepository rodadaRepository;
    private final PagamentoRepository pagamentoRepository;

    public SelecaoParticipacaoService(
            SelecaoParticipacaoRepository selecaoRepository,
            JogadorRepository jogadorRepository,
            RodadaRepository rodadaRepository,
            PagamentoRepository pagamentoRepository
    ) {
        this.selecaoRepository = selecaoRepository;
        this.jogadorRepository = jogadorRepository;
        this.rodadaRepository = rodadaRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    @Transactional
    public SelecaoParticipacao iniciarOuRecuperar(
            Long jogadorId,
            Long rodadaId,
            Long pagamentoId
    ) {

        // Primeiro verifica se já existe uma seleção.
        var existente = selecaoRepository.findByPagamentoId(pagamentoId);

        if (existente.isPresent()) {
            SelecaoParticipacao selecao = existente.get();

            if (!selecao.getJogador().getId().equals(jogadorId)
                    || !selecao.getRodada().getId().equals(rodadaId)) {
                throw new IllegalStateException(
                        "A seleção não pertence a este jogador ou rodada."
                );
            }

            if (selecao.getStatus() != StatusSelecao.EM_ANDAMENTO) {
                throw new IllegalStateException(
                        "Esta seleção já foi finalizada."
                );
            }

            return selecao;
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

        // Busca o pagamento.
        Pagamento pagamento = pagamentoRepository.findById(pagamentoId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Pagamento não encontrado.")
                );

        // Confere o status do pagamento.
        if (pagamento.getStatus() != StatusPagamento.APROVADO) {
            throw new IllegalStateException(
                    "O pagamento ainda não foi aprovado."
            );
        }

        // Confere se o pagamento pertence ao jogador.
        if (!pagamento.getJogador().getId().equals(jogadorId)) {
            throw new IllegalStateException(
                    "Esse pagamento não pertence a este jogador."
            );
        }

        // Cria e salva a seleção.
        SelecaoParticipacao selecao =
                new SelecaoParticipacao(jogador, rodada, pagamento);

        return selecaoRepository.save(selecao);
    }

    @Transactional(readOnly = true)
    public SelecaoParticipacao buscarPorPagamento(Long pagamentoId) {
        return selecaoRepository.findByPagamentoId(pagamentoId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Seleção não encontrada.")
                );
    }

    @Transactional
    public SelecaoParticipacao alternarNumero(
            Long pagamentoId,
            Long jogadorId,
            Integer numero
    ) {

        SelecaoParticipacao selecao = buscarPorPagamento(pagamentoId);

        if (!selecao.getJogador().getId().equals(jogadorId)) {
            throw new IllegalStateException(
                    "Esta seleção não pertence a este jogador."
            );
        }

        selecao.alternarNumero(numero);

        return selecaoRepository.save(selecao);
    }

    @Transactional
    public SelecaoParticipacao finalizar(Long pagamentoId, Long jogadorId) {

        SelecaoParticipacao selecao = buscarPorPagamento(pagamentoId);

        if (!selecao.getJogador().getId().equals(jogadorId)) {
            throw new IllegalStateException(
                    "Esta seleção não pertence a este jogador."
            );
        }

        selecao.finalizar();

        return selecaoRepository.save(selecao);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<SelecaoParticipacao> buscarExistentePorPagamento(
            Long pagamentoId
    ) {
        return selecaoRepository.findByPagamentoId(pagamentoId);
    }
}

