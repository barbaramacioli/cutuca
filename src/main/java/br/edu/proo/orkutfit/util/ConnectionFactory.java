package br.edu.proo.orkutfit.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * arquivo seguindo o padrão SINGLETON, instancia única para conexão com o banco
 */
public final class ConnectionFactory {

    private static final String ARQUIVO_CONFIG = "db.properties";

    private static ConnectionFactory instancia;

    private final String url;
    private final String usuario;
    private final String senha;

    private ConnectionFactory() {
        Properties props = new Properties();
        try (InputStream entrada = getClass().getClassLoader().getResourceAsStream(ARQUIVO_CONFIG)) {
            if (entrada == null) {
                throw new IllegalStateException("Arquivo " + ARQUIVO_CONFIG + " não encontrado em resources.");
            }
            props.load(entrada);
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao ler " + ARQUIVO_CONFIG, e);
        }
        this.url = props.getProperty("db.url");
        this.usuario = props.getProperty("db.usuario");
        this.senha = props.getProperty("db.senha");
    }

    public static synchronized ConnectionFactory getInstance() {
        if (instancia == null) {
            instancia = new ConnectionFactory();
        }
        return instancia;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }
}