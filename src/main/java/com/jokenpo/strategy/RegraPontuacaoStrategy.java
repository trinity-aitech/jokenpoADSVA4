package com.jokenpo.strategy;

import com.jokenpo.model.ResultadoRodada;

/**
 * Padrão Comportamental: Strategy
 * Encapsula o algoritmo de cálculo de pontuação por resultado da rodada.
 */
public interface RegraPontuacaoStrategy {
    int calcularPontos(ResultadoRodada resultado);
}
