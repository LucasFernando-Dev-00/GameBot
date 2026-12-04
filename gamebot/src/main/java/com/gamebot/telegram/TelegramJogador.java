
package com.gamebot.telegram;

import com.gamebot.jogador.Jogador;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "telegram_jogadores",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_telegram_user_id",
                        columnNames = "telegram_user_id"
                )
        }
)
public class TelegramJogador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jogador_id", nullable = false)
    private Jogador jogador;

    @Column(name = "telegram_user_id", nullable = false, unique = true)
    private Long telegramUserId;

    @Column(name = "chat_id", nullable = false)
    private Long chatId;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "vinculado_em", nullable = false, updatable = false)
    private Instant vinculadoEm;

    protected TelegramJogador() {
    }

    public TelegramJogador(
            Jogador jogador,
            Long telegramUserId,
            Long chatId
    ) {
        this.jogador = jogador;
        this.telegramUserId = telegramUserId;
        this.chatId = chatId;
    }

    @PrePersist
    protected void aoCriar() {
        this.vinculadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public Long getTelegramUserId() {
        return telegramUserId;
    }

    public Long getChatId() {
        return chatId;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public Instant getVinculadoEm() {
        return vinculadoEm;
    }

    public void atualizarChatId(Long chatId) {
        this.chatId = chatId;
    }

    public void desativar() {
        this.ativo = false;
    }
}
