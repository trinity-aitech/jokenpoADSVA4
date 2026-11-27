package com.jokenpo.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Partida {
    private final UUID id;
    private final LocalDateTime dataHoraInicio;
    private String status;
    private final List<Rodada> rodadas = new ArrayList<>();

    public Partida(UUID id, LocalDateTime dataHoraInicio, String status) {
        this.id = id;
        this.dataHoraInicio = dataHoraInicio;
        this.status = status;
    }

    public void registrarRodada(Rodada rodada) {
        this.rodadas.add(rodada);
    }

    public int obterPlacar() {
        return rodadas.stream().mapToInt(Rodada::getPontosObtidos).sum();
    }

    public UUID getId() {
        return id;
    }

    public LocalDateTime getDataHoraInicio() {
        return dataHoraInicio;
    }

    public String getStatus() {
        return status;
    }

    public List<Rodada> getRodadas() {
        return Collections.unmodifiableList(rodadas);
    }
}
