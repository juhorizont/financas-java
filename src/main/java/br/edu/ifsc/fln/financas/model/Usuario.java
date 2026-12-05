package br.edu.ifsc.fln.financas.model;

import java.util.List;
import java.util.ArrayList;

// Como o usuario usa o app.
// Guarda os dados dele e as listas de receitas, despesas, metas e caixinhas.
// A partir das receitas, calcula os limites do metodo 50/30/20

public class Usuario {
    private int id;
    private String nome;
    private String CPF;
    private List<Receita> receitas;
    private List<Despesa> despesas;
    private List<Meta> metas;


    // construtor p criar e preencher depois com os setters.
    public Usuario() {
        this.receitas = new ArrayList<>(); // cria a lista de receitas vazia (pra nao ficar null)
        this.despesas = new ArrayList<>();
        this.metas = new ArrayList<>();
    }

    //cria o usuario ja com id, nome e CPF preenchidos
    public Usuario(int id, String nome, String CPF) {
        this.id = id;          //o this serve para diferenciar o atributo da classe
        this.nome = nome;
        this.CPF = CPF;
        this.receitas = new ArrayList<>();
        this.despesas = new ArrayList<>();
        this.metas = new ArrayList<>();
    }


    // ----- Cálculos de receita -----

    // Soma o valor de todas as receitas do tipo FIXA (o salario).
    public double calcularRendaFixa() {
        double total = 0;
        for (Receita receita : receitas) {   //percorre a lista receitas item por item. para cada receita dentro de receitas
            if (receita.getTipo() == ReceitaTipo.FIXA) {
                total = total + receita.getValor();
            }
        }
        return total;
    }

    // Soma o valor dos ganhos EXTRAS destinados a um grupo (ex: so economia).
    // pergunta que responde: “quanto de extra entrou pra este grupo específico?”

    public double calcularExtraDoGrupo(Grupo grupo) {
        double total = 0;
        for (Receita receita : receitas) {
            if (receita.getTipo() == ReceitaTipo.EXTRA && receita.getGrupo() == grupo) {  // seesta receita for extra E for do grupo que eu quero.
                total = total + receita.getValor();
            }
        }
        return total;
    }

    // Soma todas as receitas (fixas + extras)
    public double calcularTotalReceitas() {
        double total = 0;
        for (Receita receita : receitas) {
            total = total + receita.getValor();
        }
        return total;
    }

    // ----- Cálculos de despesa -----

    // soma o valor de todas as despesas
    public double calcularTotalDespesas() {
        double total = 0;
        for (Despesa despesa : despesas) {
            total = total + despesa.getValor();
        }
        return total;
    }

    //ele responde “quanto eu JÁ gastei neste grupo”?
    public double calcularGastoDoGrupo(Grupo grupo) {
        double total = 0;
        for (Despesa despesa : despesas) {
            if (despesa.getCategoria().getGrupo() == grupo) {
                total = total + despesa.getValor();
            }
        }
        return total;
    }

    // ----- Cálculos do 50/30/20 -----

    // limite do grupo = parte da renda fixa + os extras daquele grupo
    //responde “quanto eu POSSO gastar neste grupo"?
    public double calcularLimiteDoGrupo(Grupo grupo) {
        double percentual = 0;
        if (grupo == Grupo.NECESSIDADE) {
            percentual = 0.50;
        } else if (grupo == Grupo.DESEJO) {
            percentual = 0.30;
        } else if (grupo == Grupo.ECONOMIA) {
            percentual = 0.20;
        }
        return calcularRendaFixa() * percentual + calcularExtraDoGrupo(grupo);
    }

    // quanto sobrou da renda depois das despesas (vai pra economia).
    public double calcularSobra() {
        return calcularTotalReceitas() - calcularTotalDespesas();
    }


    // adicionam um item na lista do usuario.
    public void adicionarReceita(Receita receita) {
        receitas.add(receita);
    }

    public void adicionarDespesa(Despesa despesa) {
        despesas.add(despesa);
    }

    public void adicionarMeta(Meta meta) {
        metas.add(meta);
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

    public List<Receita> getReceitas() {
        return receitas;
    }

    public List<Despesa> getDespesas() {
        return despesas;
    }

    public List<Meta> getMetas() {
        return metas;
    }

    // As caixinhas nascem junto com as metas: aqui elas sao descobertas a partir das metas
    public List<Caixinha> getCaixinhas() {
        List<Caixinha> lista = new ArrayList<>();
        for (Meta meta : metas) {
            lista.add(meta.getCaixinha());
        }
        return lista;
    }

    // soma o saldo de todas as caixinhas (quanto ja foi guardado para as metas)
    public double calcularTotalGuardado() {
        double total = 0;
        for (Meta meta : metas) {
            total = total + meta.getCaixinha().getSaldo();
        }
        return total;
    }
}