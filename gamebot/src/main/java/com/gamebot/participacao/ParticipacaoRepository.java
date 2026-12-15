package com.gamebot.participacao;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParticipacaoRepository
        extends JpaRepository<Participacao, Long> {

    List<Participacao> findByJogadorId(Long jogadorId);

    List<Participacao> findByRodadaId(Long rodadaId);

    long countByRodadaId(Long rodadaId);

    boolean existsByPagamentoId(Long pagamentoId);
}

