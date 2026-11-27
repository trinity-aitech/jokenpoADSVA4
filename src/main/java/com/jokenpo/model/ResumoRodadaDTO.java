package com.jokenpo.model;

public record ResumoRodadaDTO(
        String apelido,
        Jogada jogadaJogador,
        Jogada jogadaComputador,
        ResultadoRodada resultado,
        int pontosRodada,
        int pontuacaoTotal
) {}
