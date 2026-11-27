package com.jokenpo.model;

public class Rodada {
    private final int numero;
    private final Jogada jogadaJogador;
    private final Jogada jogadaComputador;
    private final ResultadoRodada resultado;
    private final int pontosObtidos;

    public Rodada(int numero, Jogada jogadaJogador, Jogada jogadaComputador,
                  ResultadoRodada resultado, int pontosObtidos) {
        this.numero = numero;
        this.jogadaJogador = jogadaJogador;
        this.jogadaComputador = jogadaComputador;
        this.resultado = resultado;
        this.pontosObtidos = pontosObtidos;
    }

    public int getNumero() {
        return numero;
    }

    public Jogada getJogadaJogador() {
        return jogadaJogador;
    }

    public Jogada getJogadaComputador() {
        return jogadaComputador;
    }

    public ResultadoRodada getResultado() {
        return resultado;
    }

    public int getPontosObtidos() {
        return pontosObtidos;
    }
}
