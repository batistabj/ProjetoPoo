package com.concessionaria.model;

public class Vendedor extends Funcionario {
    private int totalVendas;

public Vendedor(String nome, String cpf, String telefone, int idade, String matricula, double salario){
    super(nome, cpf, telefone, idade, matricula,"com.concessionaria.model.Vendedor", salario);
    this.totalVendas = 0;
}
public void registrarVendas() {
    this.totalVendas++;
}

    public int getTotalVendas() {
        return totalVendas;
    }
}
