package br.edu.ifsc.fln.financas.controller;

import br.edu.ifsc.fln.financas.HelloApplication;
import br.edu.ifsc.fln.financas.model.Meta;
import br.edu.ifsc.fln.financas.model.Receita;
import br.edu.ifsc.fln.financas.model.Despesa;
import br.edu.ifsc.fln.financas.model.Calculadora;
import br.edu.ifsc.fln.financas.dao.MetaDAO;
import br.edu.ifsc.fln.financas.dao.ReceitaDAO;
import br.edu.ifsc.fln.financas.dao.DespesaDAO;
import br.edu.ifsc.fln.financas.dao.DAOException;
import br.edu.ifsc.fln.financas.util.Alerta;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.List;

public class MetaController {

    @FXML private TextField tfObjetivo;
    @FXML private TextField tfValorAlvo;
    @FXML private TextField tfPrazo;
    @FXML private Button btSalvarMeta;
    @FXML private ListView<String> lvListaMetas;

    @FXML
    public void initialize() {
        atualizarLista();
    }

    @FXML
    public void onSalvarMeta() {
        String objetivo = tfObjetivo.getText();
        String textoAlvo = tfValorAlvo.getText();
        String textoPrazo = tfPrazo.getText();

        double valorAlvo;
        int prazo;
        try {
            valorAlvo = Double.parseDouble(textoAlvo);
            prazo = Integer.parseInt(textoPrazo);
        } catch (NumberFormatException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Informe valor-alvo e prazo validos (numeros).");
            return;
        }

        // as regras (objetivo vazio, valor/prazo <= 0) estao no construtor da Meta
        Meta meta;
        try {
            meta = new Meta(0, objetivo, valorAlvo, prazo, HelloApplication.usuarioAtual);
        } catch (IllegalArgumentException e) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atenção", e.getMessage());
            return;
        }

        try {
            new MetaDAO().inserir(meta);
        } catch (DAOException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Nao foi possivel salvar a meta: " + e.getMessage());
            return;
        }

        Alerta.mostrar(Alert.AlertType.INFORMATION, "Sucesso", "Meta cadastrada!");
        tfObjetivo.clear();
        tfValorAlvo.clear();
        tfPrazo.clear();
        atualizarLista();
    }

    @FXML
    public void onVoltar() {
        try {
            HelloApplication.trocarTela(btSalvarMeta, "home-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void atualizarLista() {
        try {
            List<Meta> metas = new MetaDAO().listarPorUsuario(HelloApplication.usuarioAtual);
            List<Receita> receitas = new ReceitaDAO().listarPorUsuario(HelloApplication.usuarioAtual);
            List<Despesa> despesas = new DespesaDAO().listarPorUsuario(HelloApplication.usuarioAtual);
            Calculadora calculadora = new Calculadora(receitas, despesas);

            lvListaMetas.getItems().clear();
            for (Meta meta : metas) {
                lvListaMetas.getItems().add(montarLinha(meta, calculadora));
            }
        } catch (DAOException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Nao foi possivel carregar as metas: " + e.getMessage());
        }
    }

    // monta o texto do "plano" de cada meta
    private String montarLinha(Meta meta, Calculadora calculadora) {
        double guardado = meta.getReserva().getSaldo();
        double progresso = meta.calcularProgresso() * 100;
        double falta = meta.calcularFaltante();
        int meses = meta.calcularMesesParaAtingir(calculadora);

        String plano;
        if (meta.isAtingida()) {
            plano = "Meta atingida!";
        } else if (meses < 0) {
            plano = "Cadastre uma renda fixa pra calcular o prazo";
        } else {
            plano = "No seu ritmo de economia, ~" + meses + " meses";
        }

        return String.format("%s | guardei R$ %.2f de R$ %.2f (%.0f%%) | falta R$ %.2f | %s",
                meta.getDescricao(), guardado, meta.getValorAlvo(), progresso, falta, plano);
    }
}