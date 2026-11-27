package com.jokenpo.service;

public class ValidadorEntradaService {
    public void validar(String apelido, String escolha) {
        if (apelido == null || apelido.trim().length() < 2 || apelido.trim().length() > 50) {
            throw new IllegalArgumentException("O apelido deve ter entre 2 e 50 caracteres.");
        }
        if (escolha == null || escolha.isBlank()) {
            throw new IllegalArgumentException("Escolha uma jogada valida (PEDRA, PAPEL ou TESOURA).");
        }
    }
}
