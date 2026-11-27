package com.jokenpo.repository;

import com.jokenpo.config.ConexaoPostgres;
import com.jokenpo.model.Jogada;
import com.jokenpo.model.ResultadoRodada;
import com.jokenpo.model.ResumoRodadaDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PostgresPartidaRepository implements PartidaRepository {
    private final ConexaoPostgres conexaoPostgres;

    public PostgresPartidaRepository(ConexaoPostgres conexaoPostgres) {
        this.conexaoPostgres = conexaoPostgres;
    }

    @Override
    public int salvarRodada(String apelido, Jogada jogadaJogador, Jogada jogadaComputador,
                            ResultadoRodada resultado, int pontos) {
        String apelidoLimpo = apelido.trim();

        try (Connection conn = conexaoPostgres.obterConexao()) {
            conn.setAutoCommit(false);
            try {
                UUID jogadorId = obterOuCriarJogador(conn, apelidoLimpo);
                UUID partidaId = obterOuCriarPartidaAtiva(conn, jogadorId);
                int proximoNumero = obterProximoNumeroRodada(conn, partidaId);

                String insertRodada =
                    "INSERT INTO rodada (partida_id, numero, jogada_jogador, jogada_computador, resultado, pontos_obtidos) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertRodada)) {
                    ps.setObject(1, partidaId);
                    ps.setInt(2, proximoNumero);
                    ps.setString(3, jogadaJogador.name());
                    ps.setString(4, jogadaComputador.name());
                    ps.setString(5, resultado.name());
                    ps.setInt(6, pontos);
                    ps.executeUpdate();
                }

                String updatePontos =
                    "UPDATE jogador SET pontuacao_total = pontuacao_total + ? WHERE id = ? RETURNING pontuacao_total";
                int pontuacaoAtualizada = 0;
                try (PreparedStatement ps = conn.prepareStatement(updatePontos)) {
                    ps.setInt(1, pontos);
                    ps.setObject(2, jogadorId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            pontuacaoAtualizada = rs.getInt("pontuacao_total");
                        }
                    }
                }

                conn.commit();
                return pontuacaoAtualizada;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao persistir rodada no PostgreSQL: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ResumoRodadaDTO> listarUltimasRodadas(int limite) {
        String sql =
            "SELECT j.apelido, j.pontuacao_total, r.jogada_jogador, r.jogada_computador, r.resultado, r.pontos_obtidos " +
            "FROM rodada r " +
            "JOIN partida p ON p.id = r.partida_id " +
            "JOIN jogador j ON j.id = p.jogador_id " +
            "ORDER BY r.registrada_em DESC LIMIT ?";
        List<ResumoRodadaDTO> historico = new ArrayList<>();
        try (Connection conn = conexaoPostgres.obterConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    historico.add(new ResumoRodadaDTO(
                            rs.getString("apelido"),
                            Jogada.valueOf(rs.getString("jogada_jogador")),
                            Jogada.valueOf(rs.getString("jogada_computador")),
                            ResultadoRodada.valueOf(rs.getString("resultado")),
                            rs.getInt("pontos_obtidos"),
                            rs.getInt("pontuacao_total")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar historico no PostgreSQL: " + e.getMessage(), e);
        }
        return historico;
    }

    private UUID obterOuCriarJogador(Connection conn, String apelido) throws SQLException {
        String selectSql = "SELECT id FROM jogador WHERE LOWER(apelido) = LOWER(?)";
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setString(1, apelido);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return (UUID) rs.getObject("id");
                }
            }
        }

        String insertSql = "INSERT INTO jogador (apelido) VALUES (?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            ps.setString(1, apelido);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return (UUID) rs.getObject("id");
            }
        }
    }

    private UUID obterOuCriarPartidaAtiva(Connection conn, UUID jogadorId) throws SQLException {
        String selectSql = "SELECT id FROM partida WHERE jogador_id = ? AND status = 'EM_ANDAMENTO' ORDER BY data_hora_inicio DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setObject(1, jogadorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return (UUID) rs.getObject("id");
                }
            }
        }

        String insertSql = "INSERT INTO partida (jogador_id) VALUES (?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            ps.setObject(1, jogadorId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return (UUID) rs.getObject("id");
            }
        }
    }

    private int obterProximoNumeroRodada(Connection conn, UUID partidaId) throws SQLException {
        String sql = "SELECT COALESCE(MAX(numero), 0) + 1 AS proximo FROM rodada WHERE partida_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, partidaId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("proximo");
            }
        }
    }
}
