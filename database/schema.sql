-- Script de criação do banco de dados `Projeto-Basquete` (Simulador de Draft de Basquete)
-- Compatível com MySQL e H2 (MODE=MySQL)

CREATE TABLE IF NOT EXISTS candidato (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    documento VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL,
    data_nascimento DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS avaliacao_draft (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tipo_avaliacao VARCHAR(40) NOT NULL,
    descricao VARCHAR(150) NOT NULL,
    taxa_desconto_risco DOUBLE NOT NULL,
    nivel_conferencia VARCHAR(30),
    nota_fisica DOUBLE,
    bonus_mensal_treino DOUBLE
);

CREATE TABLE IF NOT EXISTS inscricao_draft (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pontuacao_base DOUBLE NOT NULL,
    meses_observacao INT NOT NULL DEFAULT 0,
    candidato_id BIGINT NOT NULL,
    avaliacao_id BIGINT NOT NULL,
    CONSTRAINT fk_inscricao_candidato FOREIGN KEY (candidato_id) REFERENCES candidato(id),
    CONSTRAINT fk_inscricao_avaliacao FOREIGN KEY (avaliacao_id) REFERENCES avaliacao_draft(id)
);
