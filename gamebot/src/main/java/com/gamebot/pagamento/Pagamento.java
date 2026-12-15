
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

    @Column(name = "titular_pix", length = 150)
    private String titularPix;

    @Column(name = "motivo_rejeicao", length = 300)
    private String motivoRejeicao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    @Column(name = "expira_em")
    private Instant expiraEm;

    @Column(name = "confirmado_em")
    private Instant confirmadoEm;

    @Column(name = "decidido_em")
    private Instant decididoEm;

    @Column(name = "administrador_telegram_id")
    private Long administradorTelegramId;

    @Column(name = "aprovado_em")
    private Instant aprovadoEm;

    protected Pagamento() {
    }

    public Pagamento(
            Jogador jogador,
            Long valorCentavos,
            String titularPix,
            Instant expiraEm
    ) {
        this.jogador = jogador;
        this.valorCentavos = valorCentavos;
        this.titularPix = titularPix;
        this.expiraEm = expiraEm;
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

    public void confirmarPagamento(Instant agora) {

        if (status != StatusPagamento.PENDENTE) {
            throw new IllegalStateException(
                    "Este pagamento não está mais pendente."
            );
        }

        this.status = StatusPagamento.AGUARDANDO_APROVACAO;
        this.confirmadoEm = agora;
    }

    public void aprovar(Long administradorTelegramId, Instant agora) {

        if (status != StatusPagamento.AGUARDANDO_APROVACAO) {
            throw new IllegalStateException(
                    "Somente pagamentos aguardando aprovação podem ser aprovados."
            );
        }

        this.status = StatusPagamento.APROVADO;
        this.aprovadoEm = agora;
        this.decididoEm = agora;
        this.administradorTelegramId = administradorTelegramId;
        this.motivoRejeicao = null;
    }

    public void rejeitar(
            String motivo,
            Long administradorTelegramId,
            Instant agora
    ) {

        if (status != StatusPagamento.AGUARDANDO_APROVACAO) {
            throw new IllegalStateException(
                    "Somente pagamentos aguardando aprovação podem ser rejeitados."
            );
        }

        this.status = StatusPagamento.REJEITADO;
        this.motivoRejeicao = motivo;
        this.decididoEm = agora;
        this.administradorTelegramId = administradorTelegramId;
    }

    public void expirar() {

        if (status == StatusPagamento.PENDENTE ||
                status == StatusPagamento.AGUARDANDO_APROVACAO) {

            this.status = StatusPagamento.EXPIRADO;
        }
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

    public String getTitularPix() {
        return titularPix;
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

    public Instant getExpiraEm() {
        return expiraEm;
    }

    public Instant getConfirmadoEm() {
        return confirmadoEm;
    }

    public Instant getDecididoEm() {
        return decididoEm;
    }

    public Long getAdministradorTelegramId() {
        return administradorTelegramId;
    }

    public Instant getAprovadoEm() {
        return aprovadoEm;
    }
}


