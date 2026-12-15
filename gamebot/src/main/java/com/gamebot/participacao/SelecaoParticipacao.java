
package com.gamebot.participacao;

import com.gamebot.jogador.Jogador;
import com.gamebot.pagamento.Pagamento;
import com.gamebot.rodada.Rodada;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "selecoes_participacao",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_selecao_pagamento",
                        columnNames = "pagamento_id"
                )
        }
)
public class SelecaoParticipacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jogador_id", nullable = false)
    private Jogador jogador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rodada_id", nullable = false)
    private Rodada rodada;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pagamento_id", nullable = false, unique = true)
    private Pagamento pagamento;

    @Column(name = "numero_1")
    private Integer numero1;

    @Column(name = "numero_2")
    private Integer numero2;

    @Column(name = "numero_3")
    private Integer numero3;

    @Column(name = "numero_4")
    private Integer numero4;

    @Column(name = "numero_5")
    private Integer numero5;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusSelecao status = StatusSelecao.EM_ANDAMENTO;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    protected SelecaoParticipacao() {
    }

    public SelecaoParticipacao(
            Jogador jogador,
            Rodada rodada,
            Pagamento pagamento
    ) {
        this.jogador = jogador;
        this.rodada = rodada;
        this.pagamento = pagamento;
    }

    @PrePersist
    public void aoCriar() {
        Instant agora = Instant.now();
        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    @PreUpdate
    public void aoAtualizar() {
        this.atualizadoEm = Instant.now();
    }

    public void alternarNumero(Integer numero) {

        if (status != StatusSelecao.EM_ANDAMENTO) {
            throw new IllegalStateException(
                    "Esta seleção já foi finalizada."
            );
        }

        if (numero == null || numero < 1 || numero > 15) {
            throw new IllegalArgumentException(
                    "Escolha um número entre 1 e 15."
            );
        }

        List<Integer> numeros = new ArrayList<>(
                getNumerosSelecionados()
        );

        if (numeros.contains(numero)) {
            numeros.remove(numero);
        } else {
            if (numeros.size() >= 5) {
                throw new IllegalStateException(
                        "Você já selecionou cinco números."
                );
            }

            numeros.add(numero);
        }

        numero1 = numeros.size() > 0 ? numeros.get(0) : null;
        numero2 = numeros.size() > 1 ? numeros.get(1) : null;
        numero3 = numeros.size() > 2 ? numeros.get(2) : null;
        numero4 = numeros.size() > 3 ? numeros.get(3) : null;
        numero5 = numeros.size() > 4 ? numeros.get(4) : null;
    }

    public List<Integer> getNumerosSelecionados() {
        List<Integer> numeros = new ArrayList<>();

        if (numero1 != null) numeros.add(numero1);
        if (numero2 != null) numeros.add(numero2);
        if (numero3 != null) numeros.add(numero3);
        if (numero4 != null) numeros.add(numero4);
        if (numero5 != null) numeros.add(numero5);

        return List.copyOf(numeros);
    }

    public void finalizar() {

        if (getNumerosSelecionados().size() != 5) {
            throw new IllegalStateException(
                    "É necessário selecionar cinco números."
            );
        }

        this.status = StatusSelecao.FINALIZADA;
    }

    public Long getId() { return id; }
    public Jogador getJogador() { return jogador; }
    public Rodada getRodada() { return rodada; }
    public Pagamento getPagamento() { return pagamento; }
    public StatusSelecao getStatus() { return status; }
    public Instant getCriadoEm() { return criadoEm; }
    public Instant getAtualizadoEm() { return atualizadoEm; }
}

