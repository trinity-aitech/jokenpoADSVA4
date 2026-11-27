package com.jokenpo;

import com.jokenpo.config.ConexaoPostgres;
import com.jokenpo.facade.JogoFacade;
import com.jokenpo.factory.JogadaClassicaFactory;
import com.jokenpo.repository.PartidaRepository;
import com.jokenpo.repository.PostgresPartidaRepository;
import com.jokenpo.service.ValidadorEntradaService;
import com.jokenpo.strategy.JogadaAleatoriaStrategy;
import com.jokenpo.strategy.PontuacaoClassicaStrategy;
import com.jokenpo.web.PartidaController;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws IOException {
        ConexaoPostgres conexaoPostgres = new ConexaoPostgres();
        PartidaRepository repository = new PostgresPartidaRepository(conexaoPostgres);

        JogoFacade jogoFacade = new JogoFacade(
                new ValidadorEntradaService(),
                new JogadaClassicaFactory(),
                new JogadaAleatoriaStrategy(),
                new PontuacaoClassicaStrategy(),
                repository
        );

        PartidaController controller = new PartidaController(jogoFacade);

        int porta = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(porta), 0);
        server.createContext("/", controller::servirArquivosEstaticos);
        server.createContext("/api/jogar", controller::handleJogar);
        server.createContext("/api/historico", controller::handleHistorico);
        server.setExecutor(null);
        server.start();

        System.out.println("Sistema de Jokenpo Monolitico rodando em http://localhost:" + porta);
    }
}
