package com.gamebot.pote;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MovimentacaoPoteRepository
        extends JpaRepository<MovimentacaoPote, Long> {

    boolean existsByPagamentoId(Long pagamentoId);

    @Query("""
        SELECT COALESCE(SUM(m.valorPoteCentavos), 0)
        FROM MovimentacaoPote m
        WHERE m.rodada.id = :rodadaId
    """)
    Long somarPotePorRodada(@Param("rodadaId") Long rodadaId);
}

