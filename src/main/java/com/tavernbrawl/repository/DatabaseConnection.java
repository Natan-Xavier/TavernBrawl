package com.tavernbrawl.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton responsável por fornecer e gerenciar a conexão JDBC com o banco de dados SQLite local.
 */
public class DatabaseConnection {

    // Caminho físico definido na nossa árvore de diretórios
    private static final String URL = "jdbc:sqlite:src/main/resources/db/tavernbrawl.db";
    private static Connection connection;

    // Construtor privado para impedir instigação fora do padrão Singleton
    private DatabaseConnection() {}

    /**
     * Retorna a conexão ativa ou cria uma nova se estiver fechada/nula.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL);
        }
        return connection;
    }

    /**
     * Fecha a conexão com segurança no encerramento da aplicação.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar a conexão com o banco de dados: " + e.getMessage());
        }
    }
}