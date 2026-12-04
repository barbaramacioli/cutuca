package br.edu.proo.orkutfit.util;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConnectionFactoryTest {

    private static final List<String> TABELAS = List.of(
            "usuario", "dia_descanso", "conexao", "checkin",
            "grupo", "grupo_membro", "recado", "post_grupo");

    @BeforeEach
    void prepararBanco() throws SQLException, IOException {
        BancoTeste.recriarTabelas();
    }

    @Test
    void getInstanceDeveRetornarSempreAMesmaInstancia() {
        ConnectionFactory primeira = ConnectionFactory.getInstance();
        ConnectionFactory segunda = ConnectionFactory.getInstance();

        assertSame(primeira, segunda);
    }

    @Test
    void testesDevemUsarOBancoH2() throws SQLException {
        try (Connection conexao = ConnectionFactory.getInstance().getConnection()) {
            assertEquals("H2", conexao.getMetaData().getDatabaseProductName());
        }
    }

    @Test
    void todasAsTabelasDevemExistirEComecarVazias() throws SQLException {
        try (Connection conexao = ConnectionFactory.getInstance().getConnection();
             Statement comando = conexao.createStatement()) {
            for (String tabela : TABELAS) {
                try (ResultSet resultado = comando.executeQuery("SELECT COUNT(*) FROM " + tabela)) {
                    resultado.next();
                    assertEquals(0, resultado.getInt(1), "Tabela " + tabela + " deveria estar vazia");
                }
            }
        }
    }
}