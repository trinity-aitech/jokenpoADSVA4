CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Tabela de Jogadores
CREATE TABLE IF NOT EXISTS jogador (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    apelido VARCHAR(50) NOT NULL UNIQUE,
    pontuacao_total INT NOT NULL DEFAULT 0,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tabela de Partidas
CREATE TABLE IF NOT EXISTS partida (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    jogador_id UUID NOT NULL REFERENCES jogador(id) ON DELETE CASCADE,
    data_hora_inicio TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_hora_fim TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'EM_ANDAMENTO'
        CHECK (status IN ('EM_ANDAMENTO', 'FINALIZADA'))
);

-- Tabela de Rodadas (Composição com Partida)
CREATE TABLE IF NOT EXISTS rodada (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partida_id UUID NOT NULL REFERENCES partida(id) ON DELETE CASCADE,
    numero INT NOT NULL,
    jogada_jogador VARCHAR(20) NOT NULL
        CHECK (jogada_jogador IN ('PEDRA', 'PAPEL', 'TESOURA')),
    jogada_computador VARCHAR(20) NOT NULL
        CHECK (jogada_computador IN ('PEDRA', 'PAPEL', 'TESOURA')),
    resultado VARCHAR(20) NOT NULL
        CHECK (resultado IN ('VITORIA', 'DERROTA', 'EMPATE')),
    pontos_obtidos INT NOT NULL DEFAULT 0,
    registrada_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_partida_numero_rodada UNIQUE (partida_id, numero)
);

CREATE INDEX IF NOT EXISTS idx_partida_jogador ON partida(jogador_id);
CREATE INDEX IF NOT EXISTS idx_rodada_partida ON rodada(partida_id);
