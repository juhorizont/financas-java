package br.edu.ifsc.fln.financas.model;

public class Reserva {
    private int id;
    private String nome;
    private double saldo;

    public Reserva() {
    }

    public Reserva(int id, String nome) {
        this(id, nome, 0);
    }

    public Reserva(int id, String nome, double saldo) {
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
            throw new IllegalArgumentException("Saldo insuficiente na reserva.");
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

    // registra quanto ja guardei pra meta
    public void setSaldo(double saldo) {
        if (saldo < 0) {
            throw new IllegalArgumentException("O valor guardado nao pode ser negativo.");
        }
        this.saldo = saldo;
    }

    @Override
    public String toString() {
        return nome + " (R$ " + String.format("%.2f", saldo) + ")";
    }
}