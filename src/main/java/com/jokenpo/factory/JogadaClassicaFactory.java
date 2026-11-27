package com.jokenpo.factory;

import com.jokenpo.model.Jogada;

public class JogadaClassicaFactory extends JogadaFactory {
    @Override
    public Jogada criarJogada(String entrada) {
        if (entrada == null || entrada.isBlank()) {
            throw new IllegalArgumentException("A jogada deve ser informada.");
        }
        return switch (entrada.trim().toUpperCase()) {
            case "PEDRA" -> Jogada.PEDRA;
            case "PAPEL" -> Jogada.PAPEL;
            case "TESOURA" -> Jogada.TESOURA;
            default -> throw new IllegalArgumentException("Jogada invalida: " + entrada);
        };
    }
}
