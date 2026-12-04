
package com.gamebot.pagamento;

import com.gamebot.jogador.Jogador;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "pagamentos",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "pagamentos_referencia_key",
                        columnNames = "referencia"
                )
        }
)
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jogador_id", nullable = false)
    private Jogador jogador;

    @Column(nullable = false, unique = true)
    private UUID referencia;

    @Column(name = "valor_centavos", nullable = false)
    private Long valorCentavos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusPagamento status;

    @Column(name = "motivo_rejeicao", length = 300)
    private String motivoRejeicao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    @Column(name = "aprovado_em")
    private Instant aprovadoEm;

    protected Pagamento() {
    }

    public Pagamento(Jogador jogador, Long valorCentavos) {
        this.jogador = jogador;
        this.valorCentavos = valorCentavos;
        this.referencia = UUID.randomUUID();
        this.status = StatusPagamento.PENDENTE;
    }

    @PrePersist
    protected void aoCriar() {
        this.criadoEm = Instant.now();
        this.atualizadoEm = this.criadoEm;
    }

    @PreUpdate
    protected void aoAtualizar() {
        this.atualizadoEm = Instant.now();
    }

    public void aprovar() {
        if (status != StatusPagamento.PENDENTE) {
            throw new IllegalStateException(
                    "Somente pagamentos pendentes podem ser aprovados."
            );
        }

        this.status = StatusPagamento.APROVADO;
        this.aprovadoEm = Instant.now();
        this.motivoRejeicao = null;
    }

    public void rejeitar(String motivo) {
        if (status != StatusPagamento.PENDENTE) {
            throw new IllegalStateException(
                    "Somente pagamentos pendentes podem ser rejeitados."
            );
        }

        this.status = StatusPagamento.REJEITADO;
        this.motivoRejeicao = motivo;
    }

    public Long getId() {
        return id;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public UUID getReferencia() {
        return referencia;
    }

    public Long getValorCentavos() {
        return valorCentavos;
    }

    public StatusPagamento getStatus() {
        return status;
    }

    public String getMotivoRejeicao() {
        return motivoRejeicao;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }

    public Instant getAprovadoEm() {
        return aprovadoEm;
    }
}

