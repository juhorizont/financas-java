package br.edu.ifsc.fln.financas.controller;

import br.edu.ifsc.fln.financas.HelloApplication;
import br.edu.ifsc.fln.financas.model.Usuario;
import br.edu.ifsc.fln.financas.dao.UsuarioDAO;
import br.edu.ifsc.fln.financas.dao.DAOException;
import br.edu.ifsc.fln.financas.util.Alerta;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

public class EntradaController {

    @FXML
    private Button btCadastrar;
    @FXML private TextField tfCpf;
    @FXML private Button btEntrar;


    @FXML
    public void onEntrar() {
        String cpf = tfCpf.getText();
        if (cpf == null || cpf.isBlank()) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atenção", "Informe o CPF.");
            return;
        }

        Usuario usuario;
        try {
            usuario = new UsuarioDAO().buscarPorCpf(cpf.trim());
        } catch (DAOException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Nao foi possivel buscar: " + e.getMessage());
            return;
        }

        if (usuario == null) {
            Alerta.mostrar(Alert.AlertType.INFORMATION, "Nao encontrado",
                    "Nenhum usuario com esse CPF. Cadastre primeiro.");
            return;
        }

        HelloApplication.usuarioAtual = usuario;
        try {
            HelloApplication.trocarTela(btEntrar, "home-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void onCadastrar() {
        try {
            HelloApplication.trocarTela(btCadastrar, "cadastro-usuario-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
