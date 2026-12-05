package br.edu.ifsc.fln.financas.model;

public class Caixinha {
    private int id;
    private String nome;
    private double saldo;

    public Caixinha() {
    }

    public Caixinha(int id, String nome) {
        this(id, nome, 0);
    }

    public Caixinha(int id, String nome, double saldo) {
        this.id = id;
        this.nome = nome;
        this.saldo = saldo;
    }

    public void depositar(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor do depósito deve ser maior que zero.");
        }
        saldo = saldo + valor;
    }

    public void sacar(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor do saque deve ser maior que zero.");
        }
        if (valor > saldo) {
            throw new IllegalArgumentException("Saldo insuficiente na caixinha.");
        }
        saldo = saldo - valor;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getSaldo() {
        return saldo;
    }

    @Override
    public String toString() {
        return nome + " (R$ " + String.format("%.2f", saldo) + ")";
    }
}