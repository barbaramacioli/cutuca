package br.edu.proo.orkutfit;

import java.sql.Connection;
import java.sql.SQLException;

import br.edu.proo.orkutfit.util.ConnectionFactory;

public class App {

    public static void main(String[] args) {
        try (Connection conexao = ConnectionFactory.getInstance().getConnection()) {
            System.out.println("Conectado ao MySQL " + conexao.getMetaData().getDatabaseProductVersion());
        } catch (SQLException e) {
            System.out.println("Falha ao conectar: " + e.getMessage());
        }
    }
}