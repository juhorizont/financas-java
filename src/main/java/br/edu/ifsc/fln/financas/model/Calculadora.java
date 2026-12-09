package br.edu.ifsc.fln.financas.model;
import java.util.ArrayList;
import java.util.List;

public class Calculadora {

    private List<Receita> receitas;
    private List<Despesa> despesas;

    public Calculadora(List<Receita> receitas, List<Despesa> despesas) {
        this.receitas = receitas;
        this.despesas = despesas;
    }

    public Calculadora(List<Receita> receitas) {
        this(receitas, new ArrayList<>());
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

}
