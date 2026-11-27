package com.jokenpo.strategy;

import com.jokenpo.model.Jogada;

/**
 * Padrão Comportamental: Strategy
 * Encapsula o algoritmo de decisão da jogada do computador.
 */
public interface EstrategiaComputador {
    Jogada escolherJogada();
}
