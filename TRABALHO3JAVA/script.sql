-- Script DDL - Trabalho 3 Java (JDBC + DML)
-- Banco: PostgreSQL
-- 1) Crie o banco de dados (no pgAdmin ou psql):
--    CREATE DATABASE trabalho3;
-- 2) Conectado ao banco "trabalho3", execute:

CREATE TABLE pessoa (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100),
    cpf VARCHAR(14),
    email VARCHAR(100),
    telefone VARCHAR(20)
);

-- Consulta de verificação:
-- SELECT * FROM pessoa;
