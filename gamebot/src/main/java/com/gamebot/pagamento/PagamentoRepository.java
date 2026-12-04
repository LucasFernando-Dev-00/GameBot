package com.gamebot.pagamento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PagamentoRepository
        extends JpaRepository<Pagamento, Long> {

    Optional<Pagamento> findByReferencia(UUID referencia);

    List<Pagamento> findByStatusOrderByCriadoEmAsc(
            StatusPagamento status
    );

    List<Pagamento> findByJogadorIdOrderByCriadoEmDesc(
            Long jogadorId
    );
}
