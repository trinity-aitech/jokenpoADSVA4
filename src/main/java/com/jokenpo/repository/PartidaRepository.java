package com.jokenpo.repository;

import com.jokenpo.model.Jogada;
import com.jokenpo.model.ResultadoRodada;
import com.jokenpo.model.ResumoRodadaDTO;

import java.util.List;

public interface PartidaRepository {
    int salvarRodada(String apelido, Jogada jogadaJogador, Jogada jogadaComputador,
                     ResultadoRodada resultado, int pontos);

    List<ResumoRodadaDTO> listarUltimasRodadas(int limite);
}
