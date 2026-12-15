package com.gamebot.resultado;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ResultadoRepository
        extends JpaRepository<Resultado, Long> {

    Optional<Resultado> findByRodadaId(Long rodadaId);

    @Query("""
        SELECT r
        FROM Resultado r
        JOIN FETCH r.rodada
        ORDER BY r.rodada.dataSorteio DESC
    """)
    List<Resultado> buscarResultadosRecentes(Pageable pageable);
}

