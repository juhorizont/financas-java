package br.edu.ifsc.fln.financas.model;


public class Meta {
    private int id;
    private String descricao;
    private double valorAlvo;
    private int prazoMeses;
    private Caixinha caixinha;

    public Meta() {
    }

    public Meta(int id, String descricao, double valorAlvo, int prazoMeses) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Informe o objetivo da meta.");
        }
        if (valorAlvo <= 0) {
            throw new IllegalArgumentException("O valor-alvo deve ser maior que zero.");
        }
        if (prazoMeses <= 0) {
            throw new IllegalArgumentException("O prazo deve ser de pelo menos 1 mês.");
        }
        this.id = id;
        this.descricao = descricao.trim();
        this.valorAlvo = valorAlvo;
        this.prazoMeses = prazoMeses;
        this.caixinha = new Caixinha(0, "Caixinha - " + this.descricao);   // <- a caixinha nasce aqui
    }

    public Meta(int id, String descricao, double valorAlvo, int prazoMeses, Caixinha caixinha) {
        this.id = id;
        this.descricao = descricao;
        this.valorAlvo = valorAlvo;
        this.prazoMeses = prazoMeses;
        this.caixinha = caixinha;
    }

    public double calcularValorMensal() {
        if (prazoMeses <= 0) {
            return 0;
        }
        return valorAlvo / prazoMeses;
    }

    public double calcularFaltante() {
        return Math.max(0, valorAlvo - caixinha.getSaldo());
    }

    public double calcularProgresso() {
        return Math.min(1.0, caixinha.getSaldo() / valorAlvo);
    }

    public boolean isAtingida() {
        return caixinha.getSaldo() >= valorAlvo;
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

    public int calcularMesesParaAtingir(Usuario usuario) {
        return calcularMesesParaAtingir(usuario.calcularLimiteDoGrupo(Grupo.ECONOMIA));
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

    public Caixinha getCaixinha() {
        return caixinha;
    }

    @Override
    public String toString() {
        return descricao + " - alvo R$ " + String.format("%.2f", valorAlvo) + " em " + prazoMeses + " meses";
    }
}