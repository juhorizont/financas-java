package br.edu.ifsc.fln.financas.controller;

import br.edu.ifsc.fln.financas.util.Alerta;
import br.edu.ifsc.fln.financas.HelloApplication;
import br.edu.ifsc.fln.financas.model.Grupo;
import br.edu.ifsc.fln.financas.model.Usuario;
import br.edu.ifsc.fln.financas.model.Receita;
import br.edu.ifsc.fln.financas.model.Despesa;
import br.edu.ifsc.fln.financas.model.Calculadora;
import br.edu.ifsc.fln.financas.dao.ReceitaDAO;
import br.edu.ifsc.fln.financas.dao.DespesaDAO;
import br.edu.ifsc.fln.financas.dao.DAOException;
import javafx.scene.control.Alert;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;

//mostra os resultados: ele chama os métodos de cálculo do Usuario

public class DashboardController {

    @FXML
    private Label lblRendaTotal;
    @FXML
    private Label lblTotalGasto;
    @FXML
    private Label lbValorNecessidades;
    @FXML
    private Label lbValorDesejos;
    @FXML
    private Label lbValorEconomias;
    @FXML
    private ProgressBar pbNecessidades;
    @FXML
    private ProgressBar pbDesejos;
    @FXML
    private ProgressBar pbEconomia;
    @FXML
    private PieChart pizza50;

    @FXML
    public void initialize() {

        Usuario usuario = HelloApplication.usuarioAtual;

        List<Receita> receitas;
        List<Despesa> despesas;
        try {
            receitas = new ReceitaDAO().listarPorUsuario(usuario);
            despesas = new DespesaDAO().listarPorUsuario(usuario);
        } catch (DAOException e) {
            Alerta.mostrar(Alert.AlertType.ERROR,"Erro","Nao foi possivel carregar os dados: " + e.getMessage());
            return;
        }

        Calculadora calculadora = new Calculadora(receitas, despesas);

        lblRendaTotal.setText("Renda total: R$ " + calculadora.calcularTotalReceitas());

        // total gasto x renda: diz se sobrou ou se passou
        double sobraTotal = calculadora.calcularSobra();
        if (sobraTotal >= 0) {
            lblTotalGasto.setText("Total gasto: R$ " + calculadora.calcularTotalDespesas() + " (sobrou R$ " + sobraTotal + ")");
        } else {
            lblTotalGasto.setText("Total gasto: R$ " + calculadora.calcularTotalDespesas() + " (passou R$ " + (-sobraTotal) + ")");
            lblTotalGasto.setStyle("-fx-text-fill: red;");
        }

        // ----- necessidades -----
        double limiteNec = calculadora.calcularLimiteDoGrupo(Grupo.NECESSIDADE); // quanto pode gastar
        double gastoNec = calculadora.calcularGastoDoGrupo(Grupo.NECESSIDADE); // quanto ja gastou
        lbValorNecessidades.setText("Necessidades: gastou R$ " + gastoNec + " de R$ " + limiteNec);
        pbNecessidades.setProgress(gastoNec / limiteNec);    // enche a barra (gasto dividido pelo limite)
        if (gastoNec > limiteNec) {
            lbValorNecessidades.setStyle("-fx-text-fill: red;");   // passou do limite: pinta de vermelho
            pbNecessidades.setStyle("-fx-accent: red;");
        }


        // ----- desejos -----
        double limiteDes = calculadora.calcularLimiteDoGrupo(Grupo.DESEJO); // quanto pode gastar
        double gastoDes = calculadora.calcularGastoDoGrupo(Grupo.DESEJO); // quanto ja gastou
        lbValorDesejos.setText("Desejos: gastou R$ " + gastoDes + " de R$ " + limiteDes);
        pbDesejos.setProgress(gastoDes / limiteDes);    // enche a barra (gasto dividido pelo limite)
        if (gastoDes > limiteDes) {
            lbValorDesejos.setStyle("-fx-text-fill: red;");   // passou do limite: pinta de vermelho
            pbDesejos.setStyle("-fx-accent: red;");
        }


        // ----- economia (aqui olha o que sobrou, nao o gasto) -----
        double limiteEco = calculadora.calcularLimiteDoGrupo(Grupo.ECONOMIA);
        double sobra = calculadora.calcularSobra();
        lbValorEconomias.setText("Economia: sobrou R$ " + sobra + " de R$ " + limiteEco);
        pbEconomia.setProgress(Math.max(0, sobra / limiteEco));
        if (sobra < limiteEco) {
            lbValorEconomias.setStyle("-fx-text-fill: red;");    // guardou menos que a meta: vermelho
            pbEconomia.setStyle("-fx-accent: red;");
        }

        pizza50.getData().add(new PieChart.Data("Necessidades", limiteNec));
        pizza50.getData().add(new PieChart.Data("Desejos", limiteDes));
        pizza50.getData().add(new PieChart.Data("Economia", limiteEco));
    }

    @FXML
    public void onLancarDespesa(ActionEvent event) {
        HelloApplication.trocarTela((Node) event.getSource(), "despesa-view.fxml");
    }

    @FXML
    public void onAdicionarReceita(ActionEvent event) {
        HelloApplication.trocarTela((Node) event.getSource(), "receita-view.fxml");
    }

    @FXML
    public void onVoltar(ActionEvent event) {
        HelloApplication.trocarTela((Node) event.getSource(), "home-view.fxml");
    }

}