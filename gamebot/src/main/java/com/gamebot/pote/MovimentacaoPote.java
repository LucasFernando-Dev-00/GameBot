package com.gamebot.pote;

import com.gamebot.pagamento.Pagamento;
import com.gamebot.rodada.Rodada;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "movimentacoes_pote",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_movimentacao_pagamento",
                        columnNames = "pagamento_id"
                )
        }
)
public class MovimentacaoPote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rodada_id", nullable = false)
    private Rodada rodada;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pagamento_id", nullable = false, unique = true)
    private Pagamento pagamento;

    @Column(name = "valor_recebido_centavos", nullable = false)
    private Long valorRecebidoCentavos;

    @Column(name = "comissao_centavos", nullable = false)
    private Long comissaoCentavos;

    @Column(name = "valor_pote_centavos", nullable = false)
    private Long valorPoteCentavos;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected MovimentacaoPote() {
    }

    public MovimentacaoPote(
            Rodada rodada,
            Pagamento pagamento,
            Long valorRecebidoCentavos,
            Long comissaoCentavos,
            Long valorPoteCentavos
    ) {
        this.rodada = rodada;
        this.pagamento = pagamento;
        this.valorRecebidoCentavos = valorRecebidoCentavos;
        this.comissaoCentavos = comissaoCentavos;
        this.valorPoteCentavos = valorPoteCentavos;
    }

    @PrePersist
    public void aoCriar() {
        this.criadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Rodada getRodada() {
        return rodada;
    }

    public Pagamento getPagamento() {
        return pagamento;
    }

    public Long getValorRecebidoCentavos() {
        return valorRecebidoCentavos;
    }

    public Long getComissaoCentavos() {
        return comissaoCentavos;
    }

    public Long getValorPoteCentavos() {
        return valorPoteCentavos;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}

