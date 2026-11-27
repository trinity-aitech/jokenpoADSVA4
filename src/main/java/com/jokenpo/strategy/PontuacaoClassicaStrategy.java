package com.jokenpo.strategy;

import com.jokenpo.model.ResultadoRodada;

public class PontuacaoClassicaStrategy implements RegraPontuacaoStrategy {
    @Override
    public int calcularPontos(ResultadoRodada resultado) {
        return switch (resultado) {
            case VITORIA -> 3;
            case EMPATE -> 1;
            case DERROTA -> 0;
        };
    }
}
