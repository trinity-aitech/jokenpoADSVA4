package com.jokenpo;

import com.jokenpo.facade.JogoFacade;
import com.jokenpo.factory.JogadaClassicaFactory;
import com.jokenpo.model.Jogada;
import com.jokenpo.model.ResultadoRodada;
import com.jokenpo.model.ResumoRodadaDTO;
import com.jokenpo.repository.PartidaRepository;
import com.jokenpo.service.ValidadorEntradaService;
import com.jokenpo.strategy.EstrategiaComputador;
import com.jokenpo.strategy.PontuacaoClassicaStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JogoFacadeTest {

    private PartidaRepositoryStub repositoryStub;
    private ValidadorEntradaService validador;
    private JogadaClassicaFactory factory;
    private PontuacaoClassicaStrategy pontuacaoStrategy;

    static class PartidaRepositoryStub implements PartidaRepository {
        final Map<String, Integer> pontuacoes = new HashMap<>();
        final List<ResumoRodadaDTO> historico = new ArrayList<>();

        @Override
        public int salvarRodada(String apelido, Jogada jogadaJogador,
                                Jogada jogadaComputador, ResultadoRodada resultado, int pontos) {
            int total = pontuacoes.getOrDefault(apelido, 0) + pontos;
            pontuacoes.put(apelido, total);
            historico.add(0, new ResumoRodadaDTO(
                    apelido, jogadaJogador, jogadaComputador, resultado, pontos, total
            ));
            return total;
        }

        @Override
        public List<ResumoRodadaDTO> listarUltimasRodadas(int limite) {
            return historico.stream().limit(limite).toList();
        }
    }

    @BeforeEach
    void setUp() {
        repositoryStub = new PartidaRepositoryStub();
        validador = new ValidadorEntradaService();
        factory = new JogadaClassicaFactory();
        pontuacaoStrategy = new PontuacaoClassicaStrategy();
    }

    @Test
    void deveRetornarVitoriaEPersistir3PontosQuandoJogadorVence() {
        EstrategiaComputador computadorFixo = () -> Jogada.TESOURA;
        JogoFacade facade = new JogoFacade(
                validador, factory, computadorFixo, pontuacaoStrategy, repositoryStub
        );

        ResumoRodadaDTO resumo = facade.jogarRodada("Arthur", "pedra");

        assertEquals(ResultadoRodada.VITORIA, resumo.resultado());
        assertEquals(Jogada.PEDRA, resumo.jogadaJogador());
        assertEquals(Jogada.TESOURA, resumo.jogadaComputador());
        assertEquals(3, resumo.pontosRodada());
        assertEquals(3, resumo.pontuacaoTotal());
    }

    @Test
    void deveRetornarEmpateEPersistir1PontoQuandoJogadasSaoIguais() {
        EstrategiaComputador computadorFixo = () -> Jogada.PAPEL;
        JogoFacade facade = new JogoFacade(
                validador, factory, computadorFixo, pontuacaoStrategy, repositoryStub
        );

        ResumoRodadaDTO resumo = facade.jogarRodada("Isaac", "PAPEL");

        assertEquals(ResultadoRodada.EMPATE, resumo.resultado());
        assertEquals(1, resumo.pontosRodada());
        assertEquals(1, resumo.pontuacaoTotal());
    }

    @Test
    void deveRetornarDerrotaEPersistir0PontosQuandoComputadorVence() {
        EstrategiaComputador computadorFixo = () -> Jogada.PAPEL;
        JogoFacade facade = new JogoFacade(
                validador, factory, computadorFixo, pontuacaoStrategy, repositoryStub
        );

        ResumoRodadaDTO resumo = facade.jogarRodada("Pedro", "pedra");

        assertEquals(ResultadoRodada.DERROTA, resumo.resultado());
        assertEquals(0, resumo.pontosRodada());
        assertEquals(0, resumo.pontuacaoTotal());
    }

    @Test
    void deveLancarExcecaoQuandoJogadaForInvalida() {
        EstrategiaComputador computadorFixo = () -> Jogada.PEDRA;
        JogoFacade facade = new JogoFacade(
                validador, factory, computadorFixo, pontuacaoStrategy, repositoryStub
        );

        assertThrows(IllegalArgumentException.class, () -> {
            facade.jogarRodada("Gabriel", "LAGARTO");
        });
    }
}
