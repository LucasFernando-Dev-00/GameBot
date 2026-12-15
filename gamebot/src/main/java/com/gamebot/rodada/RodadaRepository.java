package com.gamebot.rodada;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface RodadaRepository extends JpaRepository<Rodada, Long> {

    List<Rodada> findByStatusAndDataSorteioLessThanEqual(
            StatusRodada status,
            Instant data
    );

    Optional<Rodada> findFirstByStatusAndDataSorteioAfterOrderByDataSorteioAsc(
            StatusRodada status,
            Instant data
    );

    boolean existsByDataSorteioGreaterThanEqualAndDataSorteioLessThan(
            Instant inicio,
            Instant fim
    );
}


