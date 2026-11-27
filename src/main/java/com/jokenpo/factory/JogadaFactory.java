package com.jokenpo.factory;

import com.jokenpo.model.Jogada;

/**
 * Padrão Criacional: Factory Method
 * Define a interface para criação de objetos Jogada sem acoplar o cliente
 * às regras de conversão ou validação de variantes.
 */
public abstract class JogadaFactory {
    public abstract Jogada criarJogada(String entrada);
}
