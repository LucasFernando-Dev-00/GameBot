package com.gamebot.telegram;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TelegramJogadorRepository
        extends JpaRepository<TelegramJogador, Long> {

    Optional<TelegramJogador> findByTelegramUserId(Long telegramUserId);

    boolean existsByTelegramUserId(Long telegramUserId);

    Optional<TelegramJogador> findByJogadorIdAndAtivoTrue(Long jogadorId);

    boolean existsByJogadorIdAndTelegramUserIdAndAtivoTrue(
            Long jogadorId,
            Long telegramUserId
    );

    @Query("""
    SELECT tj
    FROM TelegramJogador tj
    JOIN FETCH tj.jogador
    WHERE tj.telegramUserId = :telegramUserId
""")
    Optional<TelegramJogador> buscarComJogador(
            @Param("telegramUserId") Long telegramUserId
    );
}
