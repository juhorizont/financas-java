package br.edu.ifsc.fln.financas.model;


public class Meta {
    private int id;
    private String descricao;
    private double valorAlvo;
    private int prazoMeses;
    private Reserva reserva;
    private Usuario usuario;

    public Meta() {
    }

    public Meta(int id, String descricao, double valorAlvo, int prazoMeses, Usuario usuario) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Informe o objetivo da meta.");
        }
        if (valorAlvo <= 0) {
            throw new IllegalArgumentException("O valor-alvo deve ser maior que zero.");
        }
        if (prazoMeses <= 0) {
            throw new IllegalArgumentException("O prazo deve ser de pelo menos 1 mês.");
        }
        this.usuario = usuario;
        this.id = id;
        this.descricao = descricao.trim();
        this.valorAlvo = valorAlvo;
        this.prazoMeses = prazoMeses;
        this.reserva = new Reserva(0, "Reserva - " + this.descricao);   // <- a reserva nasce aqui
    }

    public Meta(int id, String descricao, double valorAlvo, int prazoMeses, Reserva reserva,  Usuario usuario) {
        this.id = id;
        this.descricao = descricao;
        this.valorAlvo = valorAlvo;
        this.prazoMeses = prazoMeses;
        this.reserva = reserva;
        this.usuario = usuario;
    }

    public double calcularValorMensal() {
        if (prazoMeses <= 0) {
            return 0;
        }
        return valorAlvo / prazoMeses;
    }

    public double calcularFaltante() {
        return Math.max(0, valorAlvo - reserva.getSaldo());
    }

    public double calcularProgresso() {
        return Math.min(1.0, reserva.getSaldo() / valorAlvo);
    }

    public boolean isAtingida() {
        return reserva.getSaldo() >= valorAlvo;
    }

    public int calcularMesesParaAtingir(double valorMensal) {
        double faltante = calcularFaltante();
        if (faltante == 0) {
            return 0;
        }
        if (valorMensal <= 0) {
            return -1;
        }
        return (int) Math.ceil(faltante / valorMensal);
    }

    public int calcularMesesParaAtingir(Calculadora calculadora) {
        return calcularMesesParaAtingir(calculadora.calcularLimiteDoGrupo(Grupo.ECONOMIA));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getValorAlvo() {
        return valorAlvo;
    }

    public int getPrazoMeses() {
        return prazoMeses;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override
    public String toString() {
        return descricao + " - alvo R$ " + String.format("%.2f", valorAlvo) + " em " + prazoMeses + " meses";
    }
}