
package com.gamebot.telegram;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TelegramJogadorRepository
        extends JpaRepository<TelegramJogador, Long> {

    Optional<TelegramJogador> findByTelegramUserId(Long telegramUserId);

    boolean existsByTelegramUserId(Long telegramUserId);
}

