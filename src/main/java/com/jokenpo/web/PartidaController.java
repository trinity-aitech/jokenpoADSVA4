package com.jokenpo.web;

import com.jokenpo.facade.JogoFacade;
import com.jokenpo.model.ResumoRodadaDTO;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PartidaController {
    private final JogoFacade jogoFacade;

    public PartidaController(JogoFacade jogoFacade) {
        this.jogoFacade = jogoFacade;
    }

    public void servirArquivosEstaticos(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if ("/".equals(path)) {
            path = "/index.html";
        }

        String resourcePath = "static" + path;
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                enviarResposta(exchange, 404, "text/plain; charset=UTF-8", "Arquivo nao encontrado");
                return;
            }

            byte[] bytes = is.readAllBytes();
            String contentType = definirContentType(path);
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    public void handleJogar(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            enviarResposta(exchange, 405, "application/json; charset=UTF-8", "{\"erro\":\"Metodo nao permitido\"}");
            return;
        }

        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> params = parseFormUrlEncoded(body);
            String apelido = params.get("apelido");
            String escolha = params.get("escolha");

            ResumoRodadaDTO resumo = jogoFacade.jogarRodada(apelido, escolha);
            String json = String.format(
                    "{\"apelido\":\"%s\",\"jogadaJogador\":\"%s\",\"jogadaComputador\":\"%s\",\"resultado\":\"%s\",\"pontosRodada\":%d,\"pontuacaoTotal\":%d}",
                    escaparJson(resumo.apelido()),
                    resumo.jogadaJogador().name(),
                    resumo.jogadaComputador().name(),
                    resumo.resultado().name(),
                    resumo.pontosRodada(),
                    resumo.pontuacaoTotal()
            );
            enviarResposta(exchange, 200, "application/json; charset=UTF-8", json);
        } catch (IllegalArgumentException e) {
            String jsonErro = String.format("{\"erro\":\"%s\"}", escaparJson(e.getMessage()));
            enviarResposta(exchange, 400, "application/json; charset=UTF-8", jsonErro);
        } catch (Exception e) {
            String jsonErro = String.format("{\"erro\":\"%s\"}", escaparJson(e.getMessage()));
            enviarResposta(exchange, 500, "application/json; charset=UTF-8", jsonErro);
        }
    }

    public void handleHistorico(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            enviarResposta(exchange, 405, "application/json; charset=UTF-8", "{\"erro\":\"Metodo nao permitido\"}");
            return;
        }

        try {
            List<ResumoRodadaDTO> lista = jogoFacade.consultarHistorico();
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < lista.size(); i++) {
                ResumoRodadaDTO item = lista.get(i);
                if (i > 0) sb.append(",");
                sb.append(String.format(
                        "{\"apelido\":\"%s\",\"jogadaJogador\":\"%s\",\"jogadaComputador\":\"%s\",\"resultado\":\"%s\",\"pontosRodada\":%d,\"pontuacaoTotal\":%d}",
                        escaparJson(item.apelido()),
                        item.jogadaJogador().name(),
                        item.jogadaComputador().name(),
                        item.resultado().name(),
                        item.pontosRodada(),
                        item.pontuacaoTotal()
                ));
            }
            sb.append("]");
            enviarResposta(exchange, 200, "application/json; charset=UTF-8", sb.toString());
        } catch (Exception e) {
            String jsonErro = String.format("{\"erro\":\"%s\"}", escaparJson(e.getMessage()));
            enviarResposta(exchange, 500, "application/json; charset=UTF-8", jsonErro);
        }
    }

    private void enviarResposta(HttpExchange exchange, int status, String contentType, String conteudo) throws IOException {
        byte[] bytes = conteudo.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private Map<String, String> parseFormUrlEncoded(String body) {
        Map<String, String> map = new HashMap<>();
        if (body == null || body.isBlank()) return map;
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String value = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(key, value);
        }
        return map;
    }

    private String definirContentType(String path) {
        if (path.endsWith(".html")) return "text/html; charset=UTF-8";
        if (path.endsWith(".css")) return "text/css; charset=UTF-8";
        if (path.endsWith(".js")) return "application/javascript; charset=UTF-8";
        return "application/octet-stream";
    }

    private String escaparJson(String texto) {
        if (texto == null) return "";
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
