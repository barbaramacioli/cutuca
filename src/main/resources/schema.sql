-- =====================================================
-- Orkutfit - criação das tabelas
-- Os DROP vêm na ordem inversa por causa das chaves estrangeiras
-- =====================================================
DROP TABLE IF EXISTS post_grupo;
DROP TABLE IF EXISTS recado;
DROP TABLE IF EXISTS grupo_membro;
DROP TABLE IF EXISTS grupo;
DROP TABLE IF EXISTS checkin;
DROP TABLE IF EXISTS conexao;
DROP TABLE IF EXISTS dia_descanso;
DROP TABLE IF EXISTS usuario;

CREATE TABLE usuario (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    senha_hash    VARCHAR(64)  NOT NULL,
    data_cadastro DATE         NOT NULL
);

CREATE TABLE dia_descanso (
    usuario_id BIGINT      NOT NULL,
    dia_semana VARCHAR(10) NOT NULL,
    PRIMARY KEY (usuario_id, dia_semana),
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

CREATE TABLE conexao (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    amigo_id   BIGINT NOT NULL,
    UNIQUE (usuario_id, amigo_id),
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE,
    FOREIGN KEY (amigo_id)   REFERENCES usuario(id) ON DELETE CASCADE
);

CREATE TABLE checkin (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    data       DATE   NOT NULL,
    hora       TIME   NOT NULL,
    UNIQUE (usuario_id, data),
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

CREATE TABLE grupo (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL UNIQUE,
    descricao VARCHAR(255)
);

CREATE TABLE grupo_membro (
    grupo_id   BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    PRIMARY KEY (grupo_id, usuario_id),
    FOREIGN KEY (grupo_id)   REFERENCES grupo(id)   ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

CREATE TABLE recado (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    autor_id        BIGINT       NOT NULL,
    destinatario_id BIGINT       NOT NULL,
    texto           VARCHAR(280) NOT NULL,
    data_hora       DATETIME     NOT NULL,
    FOREIGN KEY (autor_id)        REFERENCES usuario(id) ON DELETE CASCADE,
    FOREIGN KEY (destinatario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

CREATE TABLE post_grupo (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    grupo_id  BIGINT       NOT NULL,
    autor_id  BIGINT       NOT NULL,
    texto     VARCHAR(280) NOT NULL,
    data_hora DATETIME     NOT NULL,
    FOREIGN KEY (grupo_id) REFERENCES grupo(id)   ON DELETE CASCADE,
    FOREIGN KEY (autor_id) REFERENCES usuario(id) ON DELETE CASCADE
);