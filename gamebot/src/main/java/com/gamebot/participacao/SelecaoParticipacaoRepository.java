
package com.gamebot.participacao;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SelecaoParticipacaoRepository
        extends JpaRepository<SelecaoParticipacao, Long> {

    Optional<SelecaoParticipacao> findByPagamentoId(Long pagamentoId);

    Optional<SelecaoParticipacao> findByPagamentoIdAndStatus(
            Long pagamentoId,
            StatusSelecao status
    );

    boolean existsByPagamentoId(Long pagamentoId);
}

