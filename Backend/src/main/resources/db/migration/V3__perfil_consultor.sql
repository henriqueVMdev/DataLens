-- Fotos ficam em tabela própria para não carregar arquivos ao listar consultores.
CREATE TABLE fotos_perfil (
    id_consultor INTEGER PRIMARY KEY REFERENCES consultores (id_consultor) ON DELETE CASCADE,
    conteudo     BYTEA        NOT NULL,
    content_type VARCHAR(100) NOT NULL
);
