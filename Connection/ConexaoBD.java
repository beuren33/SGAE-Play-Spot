package Connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoBD {
    private static Connection conn;

    private static final String URL = "jdbc:mysql://localhost:3306/arena_esportiva";
    private static final String USER = "root";
    private static final String PASSWORD = "utfprsh";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Erro no registro driver MySQL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private ConexaoBD() {}

    public static Connection getInstance() {
        if (conn == null) {
            try {
                conn = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Conexão com BD sucesso!");
            } catch (SQLException e) {
                System.err.println("Erro ao conectar com o banco: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return conn;
    }

    public static void closeConnection() {
        if (conn != null) {
            try {
                conn.close();
                conn = null;
                System.out.println("Conexão com BD fechada.");
            } catch (SQLException e) {
                System.err.println("Erro ao fechar conexão: " + e.getMessage());
            }
        }
    }
}