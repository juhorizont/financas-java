package br.edu.ifsc.fln.financas.controller;

import br.edu.ifsc.fln.financas.util.Alerta;
import javafx.scene.control.Label;
import br.edu.ifsc.fln.financas.HelloApplication;
import br.edu.ifsc.fln.financas.model.Grupo;
import br.edu.ifsc.fln.financas.model.Receita;
import br.edu.ifsc.fln.financas.model.ReceitaTipo;
import br.edu.ifsc.fln.financas.model.Calculadora;
import br.edu.ifsc.fln.financas.dao.ReceitaDAO;
import br.edu.ifsc.fln.financas.dao.DAOException;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.time.LocalDate;

public class ReceitaController {

    @FXML private TextField tfNomeRenda;
    @FXML private TextField tfValorRenda;
    @FXML private DatePicker dpDataReceita;
    @FXML private ComboBox<ReceitaTipo> cbTipo;
    @FXML private ComboBox<Grupo> cbGrupo;
    @FXML private Button btSalvarReceita;
    @FXML private ListView<Receita> lvReceitas;
    @FXML private Label lblTotalRendas;

    @FXML
    public void initialize() {
        // enche os combosbox
        cbTipo.getItems().addAll(ReceitaTipo.values());
        cbGrupo.getItems().addAll(Grupo.values());
        // mostra as receitas que o usuario ja tem (inclui as rendas fixas do cadastro)
        atualizarLista();
    }

    @FXML
    public void onSalvarReceita() {
        String nome = tfNomeRenda.getText();
        String textoValor = tfValorRenda.getText();
        ReceitaTipo tipo = cbTipo.getValue();
        Grupo grupo = cbGrupo.getValue();
        LocalDate data = dpDataReceita.getValue();

        if (nome.isBlank() || textoValor.isBlank()) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atenção", "Preencha nome e valor.");
            return;
        }

        double valor;
        try {
            valor = Double.parseDouble(textoValor);
        } catch (NumberFormatException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Informe um valor valido (numero).");
            return;
        }

        if (valor <= 0) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atenção", "O valor deve ser maior que zero.");
            return;
        }

        if (tipo == null) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atenção", "Selecione o tipo (Fixa ou Extra).");
            return;
        }


        // regra: extra precisa de grupo; fixa nao usa grupo
        if (tipo == ReceitaTipo.EXTRA && grupo == null) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atenção", "Para renda extra, selecione o grupo.");
            return;
        }
        // se é FIXA -> apaga qualquer grupo (fixa NAO usa grupo).
        if (tipo == ReceitaTipo.FIXA) {
            grupo = null;
        }

        // se nao escolheu data, usa hoje
        if (data == null) {
            data = LocalDate.now();
        }

        Receita receita = new Receita(0, nome, valor, data, tipo, grupo, HelloApplication.usuarioAtual);
        try {
            new ReceitaDAO().inserir(receita);
        } catch (DAOException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Nao foi possivel salvar a receita: " + e.getMessage());
            return;
        }
        Alerta.mostrar(Alert.AlertType.INFORMATION, "Sucesso", "Receita adicionada!");

        tfNomeRenda.clear();
        tfValorRenda.clear();
        cbTipo.setValue(null);
        cbGrupo.setValue(null);
        dpDataReceita.setValue(null);
        atualizarLista();
    }

    @FXML
    public void onVoltar() {
        try {
            HelloApplication.trocarTela(btSalvarReceita, "home-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void atualizarLista() {
        try {
            List<Receita> receitas = new ReceitaDAO().listarPorUsuario(HelloApplication.usuarioAtual);
            lvReceitas.getItems().setAll(receitas);
            Calculadora calculadora = new Calculadora(receitas);
            lblTotalRendas.setText("Total das rendas: R$ " + calculadora.calcularTotalReceitas());
        } catch (DAOException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Nao foi possivel carregar as receitas: " + e.getMessage());
        }
    }

}