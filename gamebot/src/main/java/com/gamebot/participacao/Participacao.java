package com.gamebot.participacao;

import com.gamebot.jogador.Jogador;
import com.gamebot.rodada.Rodada;
import com.gamebot.pagamento.Pagamento;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "participacoes")
public class Participacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "jogador_id", nullable = false)
    private Jogador jogador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rodada_id", nullable = false)
    private Rodada rodada;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pagamento_id", nullable = false, unique = true)
    private Pagamento pagamento;

    @Column(name = "numero_1", nullable = false)
    private Integer numero1;

    @Column(name = "numero_2", nullable = false)
    private Integer numero2;

    @Column(name = "numero_3", nullable = false)
    private Integer numero3;

    @Column(name = "numero_4", nullable = false)
    private Integer numero4;

    @Column(name = "numero_5", nullable = false)
    private Integer numero5;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected Participacao() {}

    public Participacao(
            Jogador jogador,
            Rodada rodada,
            Pagamento pagamento,
            int numero1,
            int numero2,
            int numero3,
            int numero4,
            int numero5
    ) {
        this.jogador = jogador;
        this.rodada = rodada;
        this.pagamento = pagamento;
        this.numero1 = numero1;
        this.numero2 = numero2;
        this.numero3 = numero3;
        this.numero4 = numero4;
        this.numero5 = numero5;
    }

    @PrePersist
    public void prePersist() {
        this.criadoEm = Instant.now();
    }

    public Long getId() { return id; }
    public Jogador getJogador() { return jogador; }
    public Rodada getRodada() { return rodada; }
    public Pagamento getPagamento() { return pagamento; }
    public Integer getNumero1() { return numero1; }
    public Integer getNumero2() { return numero2; }
    public Integer getNumero3() { return numero3; }
    public Integer getNumero4() { return numero4; }
    public Integer getNumero5() { return numero5; }
    public Instant getCriadoEm() { return criadoEm; }
}


