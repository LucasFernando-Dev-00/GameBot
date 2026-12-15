package com.gamebot.pagamento;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PagamentoRepository
        extends JpaRepository<Pagamento, Long> {

    @EntityGraph(attributePaths = "jogador")
    Optional<Pagamento> findByReferencia(UUID referencia);

    List<Pagamento> findByStatusOrderByCriadoEmAsc(
            StatusPagamento status
    );

    List<Pagamento> findByJogadorIdOrderByCriadoEmDesc(
            Long jogadorId
    );

    List<Pagamento> findByStatusAndExpiraEmLessThanEqual(
            StatusPagamento status,
            Instant data
    );

    List<Pagamento> findByStatusInOrderByCriadoEmAsc(
            List<StatusPagamento> status
    );

    boolean existsByReferenciaAndStatus(
            UUID referencia,
            StatusPagamento status
    );
}

