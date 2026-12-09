package br.edu.ifsc.fln.financas.controller;

import br.edu.ifsc.fln.financas.util.Alerta;
import br.edu.ifsc.fln.financas.HelloApplication;
import br.edu.ifsc.fln.financas.model.Receita;
import br.edu.ifsc.fln.financas.model.ReceitaTipo;
import br.edu.ifsc.fln.financas.model.Usuario;
import br.edu.ifsc.fln.financas.model.Calculadora;
import br.edu.ifsc.fln.financas.dao.UsuarioDAO;
import br.edu.ifsc.fln.financas.dao.ReceitaDAO;
import br.edu.ifsc.fln.financas.dao.DAOException;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;


//C controller instancia um Usuario (construtor vazio), e
// a cada renda cria uma Receita (construtor parametrizado)

import java.time.LocalDate;

public class CadastroUsuarioController {

    @FXML private TextField tfNome;
    @FXML private TextField tfCpf;
    @FXML private TextField tfRenda;
    @FXML private Button btAdicionarRenda;
    @FXML private ListView<String> lvRendas;
    @FXML private Label lblTotal;
    @FXML private Button btCadastrar;

    // usuario que esta sendo montado; vai guardando as rendas fixas
    private Usuario usuario = new Usuario();
    private final List<Receita> rendas = new ArrayList<>();

    // botao "Adicionar renda": soma mais uma renda fixa na lista
    @FXML
    public void onAdicionarRenda() {
        String textoRenda = tfRenda.getText();

        if (textoRenda.isBlank()) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atenção", "Informe o valor da renda.");
            return;
        }

        double valor;
        try {
            valor = Double.parseDouble(textoRenda);
        } catch (NumberFormatException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Informe um valor valido (numero).");
            return;
        }

        if (valor <= 0) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atenção", "O valor deve ser maior que zero.");
            return;
        }

        // cria a renda fixa e guarda no usuario  |
        // FIXA → grupo null (é dividida nos três).
        //EXTRA → grupo escolhido (vai inteira pra um)


        Receita renda = new Receita(0, "Renda fixa", valor, LocalDate.now(), ReceitaTipo.FIXA, null, usuario);
        rendas.add(renda);

        // mostra na lista e atualiza o total (usa o metodo do model)
        Calculadora calculadora = new Calculadora(rendas);
        lblTotal.setText("Total das rendas: R$ " + calculadora.calcularRendaFixa());

        tfRenda.clear();
    }

    // botao "Concluir cadastro": fecha o cadastro e vai pra home
    @FXML
    public void onCadastrar() {
        String nome = tfNome.getText();
        String cpf = tfCpf.getText();

        if (nome.isBlank() || cpf.isBlank()) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atenção", "Preencha nome e CPF.");
            return;
        }

        if (rendas.isEmpty()) {
            Alerta.mostrar(Alert.AlertType.WARNING, "Atenção", "Adicione pelo menos uma renda fixa.");
            return;
        }

        usuario.setNome(nome);
        usuario.setCPF(cpf);

        try {
            new UsuarioDAO().inserir(usuario);   // o banco gera o id e preenche no objeto usuario
            for (Receita renda : rendas) {
                new ReceitaDAO().inserir(renda);  // cada renda ja aponta pro mesmo usuario (ja tem id)
            }
        } catch (DAOException e) {
            Alerta.mostrar(Alert.AlertType.ERROR, "Erro", "Nao foi possivel cadastrar: " + e.getMessage());
            return;
        }

        HelloApplication.usuarioAtual = usuario;

        Alerta.mostrar(Alert.AlertType.INFORMATION, "Sucesso", "Usuario cadastrado com sucesso!");

        try {
            HelloApplication.trocarTela(btCadastrar, "home-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}