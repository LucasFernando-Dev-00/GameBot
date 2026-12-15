package com.gamebot.resultado;

import com.gamebot.rodada.Rodada;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "resultados")
public class Resultado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "rodada_id", nullable = false, unique = true)
    private Rodada rodada;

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

    protected Resultado() {}

    public Resultado(
            Rodada rodada,
            int numero1,
            int numero2,
            int numero3,
            int numero4,
            int numero5
    ) {
        this.rodada = rodada;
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
    public Rodada getRodada() { return rodada; }
    public Integer getNumero1() { return numero1; }
    public Integer getNumero2() { return numero2; }
    public Integer getNumero3() { return numero3; }
    public Integer getNumero4() { return numero4; }
    public Integer getNumero5() { return numero5; }
    public Instant getCriadoEm() { return criadoEm; }
}
