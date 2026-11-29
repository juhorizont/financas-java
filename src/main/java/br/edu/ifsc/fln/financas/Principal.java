package br.edu.ifsc.fln.financas;

import br.edu.ifsc.fln.financas.util.Conexao;
import java.sql.Connection;

    public class Principal {
        public static void main(String[] args) {
            try (Connection conn = Conexao.getConnection()) {
                System.out.println("Conectado: " + conn.getCatalog());
            } catch (Exception e) {
                System.out.println("Falhou: " + e.getMessage());
            }
        }
    }

