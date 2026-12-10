package br.edu.ifsc.fln.financas.model;

import java.time.LocalDate;

// Classe Despesa: um gasto individual, com valor, data, categoria e situacao (status)

public class Despesa extends Transacao {

    private String descricao;
    private Categoria categoria;
    private StatusDespesa status;


    public Despesa() {
        super();
    }

    public Despesa(int id, String descricao, double valor, LocalDate data, Categoria categoria, StatusDespesa status, Usuario usuario) {
        super(id, valor, data, usuario);
        this.descricao = descricao;
        this.categoria = categoria;
        this.status = status;

    }

    // despesa SAI dinheiro: sinal negativo
    @Override
    public double getValorNoSaldo() {
        return -valor;
    }

    @Override
    public String getTipoLancamento() {
        return "Despesa";
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public StatusDespesa getStatus() {
        return status;
    }

    public void setStatus(StatusDespesa status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return descricao + " - R$ " + valor;
    }
}