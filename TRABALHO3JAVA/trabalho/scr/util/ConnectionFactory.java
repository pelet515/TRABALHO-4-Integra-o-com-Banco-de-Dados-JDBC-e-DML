package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe responsável por gerenciar a abertura de conexões com o banco de dados
 * utilizando a interface java.sql.Connection (JDBC).
 */
public class ConnectionFactory {

    private static final String URL = "jdbc:postgresql://localhost:5432/trabalho3";
    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres"; // troque pela senha definida na instalação do PostgreSQL

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Teste rápido de conexão: rodar esta classe direto
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Conexão com o banco realizada com sucesso!");
        } catch (SQLException e) {
            System.err.println("Falha ao conectar no banco: " + e.getMessage());
        }
    }
}
