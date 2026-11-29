package br.edu.ifsc.fln.financas.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

    public class Conexao {

        private static final String URL = "jdbc:mysql://localhost:3306/financas?useTimezone=true&serverTimezone=America/Sao_Paulo";
        private static final String USUARIO = "root";
        private static final String SENHA = ""; // Ajuste para a senha do seu MySQL

        public static Connection getConnection() throws SQLException {
            return DriverManager.getConnection(URL, USUARIO, SENHA);
        }
}
