package com.concessionaria.banco;

import java.sql.*;

public final class Conexao {
    private final String url;
    public Conexao(String arquivo) { url = "jdbc:sqlite:" + arquivo; }
    public Connection abrir() throws SQLException {
        Connection c = DriverManager.getConnection(url);
        try (Statement st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA busy_timeout = 5000");
            return c;
        } catch (SQLException e) { c.close(); throw e; }
    }
    public void inicializar() throws SQLException {
        try (Connection c = abrir(); Statement st = c.createStatement()) {
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS veiculos (
                    chassi TEXT PRIMARY KEY NOT NULL COLLATE NOCASE,
                    tipo TEXT NOT NULL CHECK(tipo IN ('CARRO','MOTO')),
                    marca TEXT NOT NULL, modelo TEXT NOT NULL,
                    ano INTEGER NOT NULL CHECK(ano > 0),
                    preco REAL NOT NULL CHECK(preco > 0),
                    vendido INTEGER NOT NULL DEFAULT 0 CHECK(vendido IN (0,1)),
                    portas INTEGER, combustivel TEXT, cilindradas INTEGER
                )
                """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS pessoas (
                    cpf TEXT PRIMARY KEY NOT NULL,
                    tipo TEXT NOT NULL CHECK(tipo IN ('CLIENTE','VENDEDOR','GERENTE','FUNCIONARIO')),
                    nome TEXT NOT NULL, telefone TEXT NOT NULL,
                    idade INTEGER NOT NULL CHECK(idade > 0), endereco TEXT,
                    matricula TEXT UNIQUE COLLATE NOCASE, salario REAL CHECK(salario >= 0),
                    cargo TEXT, bonus REAL
                )
                """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS vendas (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    chassi TEXT NOT NULL UNIQUE COLLATE NOCASE REFERENCES veiculos(chassi),
                    cliente_cpf TEXT NOT NULL REFERENCES pessoas(cpf),
                    vendedor_cpf TEXT NOT NULL REFERENCES pessoas(cpf),
                    data TEXT NOT NULL, valor_final REAL NOT NULL CHECK(valor_final > 0)
                )
                """);
        }
    }
}
