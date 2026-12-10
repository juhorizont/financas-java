package br.edu.ifsc.fln.financas.controller;

import br.edu.ifsc.fln.financas.HelloApplication;
import br.edu.ifsc.fln.financas.dao.DAOException;
import br.edu.ifsc.fln.financas.dao.DespesaDAO;
import br.edu.ifsc.fln.financas.dao.ReceitaDAO;
import br.edu.ifsc.fln.financas.model.Transacao;
import br.edu.ifsc.fln.financas.util.Alerta;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ExtratoController {
    @FXML private ListView<String> lvExtrato;
    @FXML private Label lblSaldo;
    @FXML private Button btVoltar;
    @FXML
    public void initialize() {
    try {

// A lista de Transação guarda Receitas e Despesas juntas (polimorfismo)
 List<Transacao> extrato = new ArrayList<>();
 extrato.addAll(new ReceitaDAO().listarPorUsuario(HelloApplication.usuarioAtual));
 extrato.addAll(new DespesaDAO().listarPorUsuario(HelloApplication.usuarioAtual));

// ordena pela data
extrato.sort(Comparator.comparing(Transacao::getData));

double saldo = 0;
for (Transacao t : extrato) {

// o mesmo laço trata os dois tipos: cada objeto responde do seu jeito
saldo = saldo + t.getValorNoSaldo();
      lvExtrato.getItems().add(String.format("%s | %-8s | %s | %+.2f",
      t.getData(), t.getTipoLancamento(), t.getDescricao(), t.getValorNoSaldo()));
        }
      lblSaldo.setText(String.format("Saldo: R$ %.2f", saldo));

        } catch (DAOException e) {
Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Nao foi possível carregar o extrato: " + e.getMessage());
  }
    }

@FXML
public void onVoltar() {
try {
 HelloApplication.trocarTela(btVoltar, "home-view.fxml");
   } catch (Exception e) {
    e.printStackTrace();
}
   }
     }