-- ADAPTE 14: tabela principal e seus campos.
CREATE TABLE recursos (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL
);
