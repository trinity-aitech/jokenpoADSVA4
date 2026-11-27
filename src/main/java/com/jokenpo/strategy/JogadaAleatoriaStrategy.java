package com.jokenpo.strategy;

import com.jokenpo.model.Jogada;
import java.util.Random;

public class JogadaAleatoriaStrategy implements EstrategiaComputador {
    private final Random random = new Random();
    private final Jogada[] opcoes = Jogada.values();

    @Override
    public Jogada escolherJogada() {
        return opcoes[random.nextInt(opcoes.length)];
    }
}
