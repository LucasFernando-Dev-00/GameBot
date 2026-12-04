
package com.gamebot.jogador;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
        name = "jogadores",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_jogadores_email",
                        columnNames = "email"
                )
        }
)
public class Jogador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 180)
    private String email;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Jogador() {
        // Construtor exigido pelo JPA
    }

    public Jogador(String nome, String email, String telefone) {
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
    }


    public void atualizarDados(String nome, String email, String telefone) {
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
    }


    @PrePersist
    protected void aoCriar() {
        this.criadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefone() {
        return telefone;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public void atualizarNome(String nome) {
        this.nome = nome;
    }

    public void desativar() {
        this.ativo = false;
    }
}
