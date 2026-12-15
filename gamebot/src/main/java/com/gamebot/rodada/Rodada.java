package com.gamebot.rodada;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "rodadas")
public class Rodada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_sorteio", nullable = false, unique = true)
    private Instant dataSorteio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusRodada status;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected Rodada() {
    }

    public Rodada(Instant dataSorteio) {
        this.dataSorteio = dataSorteio;
        this.status = StatusRodada.AGUARDANDO;
    }

    @PrePersist
    public void prePersist() {
        this.criadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Instant getDataSorteio() {
        return dataSorteio;
    }

    public StatusRodada getStatus() {
        return status;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public void encerrar() {
        if (status != StatusRodada.AGUARDANDO) {
            throw new IllegalStateException(
                    "A rodada não pode ser encerrada."
            );
        }

        status = StatusRodada.ENCERRADA;
    }

    public void marcarComoSorteada() {
        if (status != StatusRodada.ENCERRADA) {
            throw new IllegalStateException(
                    "A rodada precisa estar encerrada."
            );
        }

        status = StatusRodada.SORTEADA;
    }
}

