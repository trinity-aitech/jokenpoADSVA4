package com.jokenpo.facade;

import com.jokenpo.factory.JogadaFactory;
import com.jokenpo.model.Jogada;
import com.jokenpo.model.ResultadoRodada;
import com.jokenpo.model.ResumoRodadaDTO;
import com.jokenpo.repository.PartidaRepository;
import com.jokenpo.service.ValidadorEntradaService;
import com.jokenpo.strategy.EstrategiaComputador;
import com.jokenpo.strategy.RegraPontuacaoStrategy;

import java.util.List;

/**
 * Padrão Estrutural: Facade
 * Fornece uma interface unificada e simples para a camada Web/Controller,
 * coordenando validação, criação de jogada, lógica do jogo, pontuação e persistência.
 */
public class JogoFacade {
    private final ValidadorEntradaService validador;
    private final JogadaFactory jogadaFactory;
    private final EstrategiaComputador estrategiaComputador;
    private final RegraPontuacaoStrategy regraPontuacao;
    private final PartidaRepository partidaRepository;

    public JogoFacade(
            ValidadorEntradaService validador,
            JogadaFactory jogadaFactory,
            EstrategiaComputador estrategiaComputador,
            RegraPontuacaoStrategy regraPontuacao,
            PartidaRepository partidaRepository) {
        this.validador = validador;
        this.jogadaFactory = jogadaFactory;
        this.estrategiaComputador = estrategiaComputador;
        this.regraPontuacao = regraPontuacao;
        this.partidaRepository = partidaRepository;
    }

    public ResumoRodadaDTO jogarRodada(String apelido, String escolhaTexto) {
        validador.validar(apelido, escolhaTexto);

        Jogada jogadaJogador = jogadaFactory.criarJogada(escolhaTexto);
        Jogada jogadaComputador = estrategiaComputador.escolherJogada();

        ResultadoRodada resultado;
        if (jogadaJogador == jogadaComputador) {
            resultado = ResultadoRodada.EMPATE;
        } else if (jogadaJogador.venceDe(jogadaComputador)) {
            resultado = ResultadoRodada.VITORIA;
        } else {
            resultado = ResultadoRodada.DERROTA;
        }

        int pontos = regraPontuacao.calcularPontos(resultado);
        int pontuacaoTotal = partidaRepository.salvarRodada(
                apelido.trim(), jogadaJogador, jogadaComputador, resultado, pontos
        );

        return new ResumoRodadaDTO(
                apelido.trim(),
                jogadaJogador,
                jogadaComputador,
                resultado,
                pontos,
                pontuacaoTotal
        );
    }

    public List<ResumoRodadaDTO> consultarHistorico() {
        return partidaRepository.listarUltimasRodadas(10);
    }
}
