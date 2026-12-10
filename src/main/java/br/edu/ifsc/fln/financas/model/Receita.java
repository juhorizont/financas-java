package br.edu.ifsc.fln.financas.model;
import java.time.LocalDate;


//Receita e uma Transacao. Tem o que é so dela: nome, tipo (FIXA/EXTRA) e grupo

public class Receita extends Transacao {

    private String nome;
    private ReceitaTipo tipo;
    private Grupo grupo;

    public Receita() {
        super();
    }


    public Receita(int id, String nome, double valor, LocalDate data, ReceitaTipo tipo, Grupo grupo, Usuario usuario) {
        super(id, valor, data, usuario);  // manda pra classe Transacao preencher
        this.nome = nome;
        this.tipo = tipo;
        this.grupo = grupo;
    }

    // receita ENTRA dinheiro: sinal positivo
    @Override
    public double getValorNoSaldo() {
        return valor;
    }

    @Override
    public String getDescricao() {
        return nome;
    }

    @Override
    public String getTipoLancamento() {
        return "Receita";
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public ReceitaTipo getTipo() {
        return tipo;
    }

    public void setTipo(ReceitaTipo tipo) {
        this.tipo = tipo;
    }

    public Grupo getGrupo() {
        return grupo;
    }

    public void setGrupo(Grupo grupo) {
        this.grupo = grupo;
    }

    @Override
    public String toString() {
        return nome + " - R$ " + valor + " (" + tipo + ")";
    }
}
