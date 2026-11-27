package com.jokenpo.model;

import java.util.UUID;

public class Jogador {
    private UUID id;
    private String apelido;
    private int pontuacaoTotal;

    public Jogador(UUID id, String apelido, int pontuacaoTotal) {
        this.id = id;
        this.apelido = apelido;
        this.pontuacaoTotal = pontuacaoTotal;
    }

    public void atualizarPontuacao(int pontos) {
        this.pontuacaoTotal += pontos;
    }

    public UUID getId() {
        return id;
    }

    public String getApelido() {
        return apelido;
    }

    public int getPontuacaoTotal() {
        return pontuacaoTotal;
    }
}
