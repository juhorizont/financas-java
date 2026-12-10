package br.edu.ifsc.fln.financas.model;

import java.time.LocalDate;

// Classe MAE de Receita e Despesa
// Guarda o que as duas tem em comum: id, valor, data e o usuario dono
// É abstrata: ninguem cria "uma Transacao", ou é Receita ou é Despesa

public abstract class Transacao {
    protected int id;
    protected double valor;
    protected LocalDate data;
    protected Usuario usuario;   // no banco: coluna id_usuario

    public Transacao() {
    }

    public Transacao(int id, double valor, LocalDate data, Usuario usuario) {

        this.id = id;
        this.valor = valor;
        this.data = data;
        this.usuario = usuario;
    }

    // metodo abstrato

    public abstract double getValorNoSaldo();
    public abstract String getDescricao();
    public abstract String getTipoLancamento();

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public double getValor() {
        return valor;
    }
    public void setValor(double valor) {
        this.valor = valor;
    }

    public LocalDate getData() {
        return data;
    }
    public void setData(LocalDate data) {
        this.data = data;
    }

    public Usuario getUsuario() {
        return usuario;
    }
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}