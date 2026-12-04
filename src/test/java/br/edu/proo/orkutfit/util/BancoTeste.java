package br.edu.proo.orkutfit.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * esse arquivo serve para recriar todas as tabelas do banco de teste (H2)
 * executando o schema.sql, deixando o banco vazio antes de cada teste.
 */
public final class BancoTeste {

    private static final String ARQUIVO_SCHEMA = "schema.sql";

    private BancoTeste() {
    }

    public static void recriarTabelas() throws SQLException, IOException {
        String script = lerScript();

        String semComentarios = script.lines()
                .filter(linha -> !linha.trim().startsWith("--"))
                .collect(Collectors.joining("\n"));

        try (Connection conexao = ConnectionFactory.getInstance().getConnection();
             Statement comando = conexao.createStatement()) {
            for (String sql : semComentarios.split(";")) {
                if (!sql.isBlank()) {
                    comando.execute(sql);
                }
            }
        }
    }

    private static String lerScript() throws IOException {
        try (InputStream entrada = BancoTeste.class.getClassLoader().getResourceAsStream(ARQUIVO_SCHEMA)) {
            if (entrada == null) {
                throw new IllegalStateException("Arquivo " + ARQUIVO_SCHEMA + " não encontrado.");
            }
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}