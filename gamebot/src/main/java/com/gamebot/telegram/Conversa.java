package com.gamebot.telegram;

import java.util.ArrayList;
import java.util.List;

public class Conversa {

    private EtapaCadastro etapa;

    private String nome;
    private String email;
    private String telefone;
    private String titularPix;
    private Long jogadorId;

    // Dados da participação
    private Long pagamentoId;
    private Long rodadaId;
    private final List<Integer> numerosSelecionados = new ArrayList<>();

    public Conversa() {
        this.etapa = EtapaCadastro.AGUARDANDO_NOME;
    }

    public EtapaCadastro getEtapa() {
        return etapa;
    }

    public void setEtapa(EtapaCadastro etapa) {
        this.etapa = etapa;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getTitularPix() {
        return titularPix;
    }

    public void setTitularPix(String titularPix) {
        this.titularPix = titularPix;
    }

    public Long getJogadorId() {
        return jogadorId;
    }

    public void setJogadorId(Long jogadorId) {
        this.jogadorId = jogadorId;
    }

    public Long getPagamentoId() {
        return pagamentoId;
    }

    public void setPagamentoId(Long pagamentoId) {
        this.pagamentoId = pagamentoId;
    }

    public Long getRodadaId() {
        return rodadaId;
    }

    public void setRodadaId(Long rodadaId) {
        this.rodadaId = rodadaId;
    }

    public List<Integer> getNumerosSelecionados() {
        return List.copyOf(numerosSelecionados);
    }

    public void alternarNumero(Integer numero) {

        if (numero == null || numero < 1 || numero > 15) {
            throw new IllegalArgumentException(
                    "Escolha um número entre 1 e 15."
            );
        }

        // Se já estiver selecionado, remove.
        if (numerosSelecionados.contains(numero)) {
            numerosSelecionados.remove(numero);
            return;
        }

        // Impede selecionar mais de cinco.
        if (numerosSelecionados.size() >= 5) {
            throw new IllegalStateException(
                    "Você já selecionou cinco números."
            );
        }

        numerosSelecionados.add(numero);
    }

    public void limparSelecao() {
        numerosSelecionados.clear();
    }
}
