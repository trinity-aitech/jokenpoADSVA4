package com.jokenpo.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoPostgres {
    private final String url;
    private final String usuario;
    private final String senha;

    public ConexaoPostgres() {
        this.url = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/jokenpo");
        this.usuario = System.getenv().getOrDefault("DB_USER", "postgres");
        this.senha = System.getenv().getOrDefault("DB_PASSWORD", "postgres");
    }

    public Connection obterConexao() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }
}
