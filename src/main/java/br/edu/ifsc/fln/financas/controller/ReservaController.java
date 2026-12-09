package br.edu.ifsc.fln.financas.controller;

import br.edu.ifsc.fln.financas.HelloApplication;
import br.edu.ifsc.fln.financas.model.Meta;
import br.edu.ifsc.fln.financas.dao.MetaDAO;
import br.edu.ifsc.fln.financas.dao.ReservaDAO;
import br.edu.ifsc.fln.financas.dao.DAOException;
import br.edu.ifsc.fln.financas.util.Alerta;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.List;

public class ReservaController {

    @FXML private ComboBox<Meta> cbSelectReserva;
    @FXML private Label lblSaldoAtual;
    @FXML private TextField tfValorGuardado;
    @FXML private Button btAtualizar;

    @FXML
    public void initialize() {
        try {
            List<Meta> metas = new MetaDAO().listarPorUsuario(HelloApplication.usuarioAtual);
            cbSelectReserva.getItems().setAll(metas);
        } catch (DAOException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Nao foi possivel carregar as metas: " + e.getMessage());
        }
    }

    @FXML
    public void onSelecionarMeta() {
        Meta meta = cbSelectReserva.getValue();
        if (meta != null) {
            double guardado = meta.getReserva().getSaldo();
            lblSaldoAtual.setText(String.format("Guardado atual: R$ %.2f", guardado));
            tfValorGuardado.setText(String.format("%.2f", guardado));
        }
    }

    @FXML
    public void onAtualizar() {
        Meta meta = cbSelectReserva.getValue();
        if (meta == null) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atenção", "Selecione uma meta.");
            return;
        }

        double valor;
        try {
            valor = Double.parseDouble(tfValorGuardado.getText());
        } catch (NumberFormatException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Informe um valor valido (numero).");
            return;
        }

        // o setSaldo valida (nao aceita negativo) no model
        try {
            meta.getReserva().setSaldo(valor);
        } catch (IllegalArgumentException e) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atenção", e.getMessage());
            return;
        }

        try {
            new ReservaDAO().atualizar(meta.getReserva());
        } catch (DAOException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Nao foi possivel salvar: " + e.getMessage());
            return;
        }

        Alerta.mostrar(Alert.AlertType.INFORMATION, "Sucesso", "Progresso atualizado!");
        onSelecionarMeta();
    }

    @FXML
    public void onVoltar() {
        try {
            HelloApplication.trocarTela(btAtualizar, "home-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}