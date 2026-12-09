package br.edu.ifsc.fln.financas.model;


// Como o usuario usa o app.
// as receitas e despesas conhecem o usuario; os calculos ficam na Calculadora

public class Usuario {
    private int id;
    private String nome;
    private String CPF;


    // construtor p criar e preencher depois com os setters.
    public Usuario() {

    }

    //cria o usuario ja com id, nome e CPF preenchidos
    public Usuario(int id, String nome, String CPF) {
        this.id = id;          //o this serve para diferenciar o atributo da classe
        this.nome = nome;
        this.CPF = CPF;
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

    public String getCPF() {
        return CPF;
    }

    public void setCPF(String CPF) {
        this.CPF = CPF;
    }


}