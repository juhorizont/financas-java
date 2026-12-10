package br.edu.ifsc.fln.financas.controller;

import br.edu.ifsc.fln.financas.HelloApplication;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

public class HomeController {

    @FXML private Label lblBemVindo;

    // roda assim que a tela abre
    @FXML
    public void initialize() {
        if (HelloApplication.usuarioAtual != null) {
            lblBemVindo.setText("Bem-vinda(o), " + HelloApplication.usuarioAtual.getNome() + "!");
        }
    }


    @FXML
    public void onPainel() {
        try {
            HelloApplication.trocarTela(lblBemVindo, "dashboard-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onDespesas() {
        try {
            HelloApplication.trocarTela(lblBemVindo, "despesa-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void onReceitas() {
        try {
            HelloApplication.trocarTela(lblBemVindo, "receita-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void onCategorias() {
        try {
            HelloApplication.trocarTela(lblBemVindo, "categoria-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void onMetas() {
        try {
            HelloApplication.trocarTela(lblBemVindo, "meta-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
@FXML
public void onReservas() {
try {
HelloApplication.trocarTela(lblBemVindo, "reserva-operacoes-view.fxml");
} catch (Exception e) {
  e.printStackTrace();
 }
    }
@FXML
public void onExtrato() {
try {
HelloApplication.trocarTela(lblBemVindo, "extrato-view.fxml");
} catch (Exception e) {
  e.printStackTrace();
}
    }
       }