package br.edu.ifsc.fln.financas.controller;

import br.edu.ifsc.fln.financas.util.Alerta;
import br.edu.ifsc.fln.financas.dao.CategoriaDAO;
import br.edu.ifsc.fln.financas.model.Grupo;
import br.edu.ifsc.fln.financas.HelloApplication;
import br.edu.ifsc.fln.financas.model.Categoria;
import br.edu.ifsc.fln.financas.model.Despesa;
import br.edu.ifsc.fln.financas.model.StatusDespesa;
import br.edu.ifsc.fln.financas.model.Receita;
import br.edu.ifsc.fln.financas.model.Calculadora;
import br.edu.ifsc.fln.financas.dao.ReceitaDAO;
import br.edu.ifsc.fln.financas.dao.DespesaDAO;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;


import java.time.LocalDate;
import br.edu.ifsc.fln.financas.dao.DAOException;
public class DespesaController {

    @FXML private TextField tfDescricao;
    @FXML private TextField tfValorDespesa;
    @FXML private DatePicker dpDataDespesa;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private ComboBox<StatusDespesa> cbStatus;
    @FXML private Button btSalvarDespesa;
    @FXML private ListView<Despesa> lvDespesas;
    @FXML private Label lblTotalDespesas;

    @FXML
    public void initialize() {
        try {

            cbCategoria.getItems().addAll(new CategoriaDAO().listar());
        } catch (DAOException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Nao foi possível carregar as categorias: " + e.getMessage());
        }

        cbStatus.getItems().addAll(StatusDespesa.values());
        atualizarLista();
    }

    @FXML
    public void onSalvarDespesa() {
        String descricao = tfDescricao.getText();
        String textoValor = tfValorDespesa.getText();
        LocalDate data = dpDataDespesa.getValue();
        Categoria categoria = cbCategoria.getValue();
        StatusDespesa status = cbStatus.getValue();

        if (descricao.isBlank() || textoValor.isBlank()) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atencao", "Preencha descricao e valor.");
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
            Alerta.mostrar(Alert.AlertType.WARNING, "Atencao", "O valor deve ser maior que zero.");
            return;
        }

        if (categoria == null) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atencao", "Selecione a categoria.");
            return;
        }

        if (status == null) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atencao", "Selecione o status.");
            return;
        }

        if (data == null) {
            data = LocalDate.now();
        }

        Despesa despesa = new Despesa(0, descricao, valor, data, categoria, status, HelloApplication.usuarioAtual);
        try {
            new DespesaDAO().inserir(despesa);
        } catch (DAOException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Nao foi possivel salvar a despesa: " + e.getMessage());
            return;
        }

        // qual grupo é essa despesa, perguntando pra categoria dela
        // (A despesa não tem grupo direto; ela pega o grupo da categoria)

        Grupo grupo = categoria.getGrupo();
        double gastoGrupo;
        double limiteGrupo;
        try {
            List<Receita> receitas = new ReceitaDAO().listarPorUsuario(HelloApplication.usuarioAtual);
            List<Despesa> despesas = new DespesaDAO().listarPorUsuario(HelloApplication.usuarioAtual);
            Calculadora calculadora = new Calculadora(receitas, despesas);
            gastoGrupo = calculadora.calcularGastoDoGrupo(grupo);
            limiteGrupo = calculadora.calcularLimiteDoGrupo(grupo);
        } catch (DAOException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Nao foi possivel calcular o limite: " + e.getMessage());
            return;
        }

        if (gastoGrupo > limiteGrupo) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Limite ultrapassado",
                    "Voce passou o limite de " + grupo +
                            ".\nLimite: R$ " + limiteGrupo +
                            "\nGasto ate agora: R$ " + gastoGrupo);
        } else {
            Alerta.mostrar(Alert.AlertType.INFORMATION, "Despesa salva",
                    "Limite de " + grupo + ": R$ " + limiteGrupo +
                            "\nGasto ate agora: R$ " + gastoGrupo);
        }

        tfDescricao.clear();
        tfValorDespesa.clear();
        dpDataDespesa.setValue(null);
        cbCategoria.setValue(null);
        cbStatus.setValue(null);
        atualizarLista();
    }

    @FXML
    public void onVoltar() {
        try {
            HelloApplication.trocarTela(btSalvarDespesa, "home-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // DEPOIS
    private void atualizarLista() {
        try {
            List<Receita> receitas = new ReceitaDAO().listarPorUsuario(HelloApplication.usuarioAtual);
            List<Despesa> despesas = new DespesaDAO().listarPorUsuario(HelloApplication.usuarioAtual);
            Calculadora calculadora = new Calculadora(receitas, despesas);
            lvDespesas.getItems().setAll(despesas);
            lblTotalDespesas.setText("Total das despesas: R$ " + calculadora.calcularTotalDespesas());
        } catch (DAOException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Não foi possivel carregar as despesas: " + e.getMessage());
        }
    }

}