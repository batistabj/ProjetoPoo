package com.concessionaria.model;

public class Gerente extends Funcionario {
    private double bonusSalarial;

    public Gerente(String nome, String cpf, String telefone, int idade, String matricula, double salario, double bonusSalarial){
        super(nome, cpf, telefone, idade, matricula,"com.concessionaria.model.Gerente", salario);
        this.bonusSalarial = bonusSalarial;
    }

    public double getBonusSalarial() {
        return bonusSalarial;
    }
}
