-- ADAPTE 15: tabela dependente e chave estrangeira.
CREATE TABLE registros (
    id BIGSERIAL PRIMARY KEY,
    responsavel VARCHAR(255) NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL,
    recurso_id BIGINT NOT NULL REFERENCES recursos(id)
);
