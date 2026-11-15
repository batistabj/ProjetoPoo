package com.concessionaria.veiculo;

public class Carro  extends Veiculo {
    private int qtdPortas;
    private String tipoCombustivel;

    public Carro(String chassi, String marca, String modelo, int ano, double preco, int qtdPortas, String tipoCombustivel){
        super(chassi, marca, modelo, ano, preco);
        this.qtdPortas = qtdPortas;
        this.tipoCombustivel = tipoCombustivel;
    }

    public int getQtdPortas() {
        return qtdPortas;
    }

    public void setQtdPortas(int qtdPortas) {
        this.qtdPortas = qtdPortas;
    }

    public String getTipoCombustivel() {
        return tipoCombustivel;
    }

    public void setTipoCombustivel(String tipoCombustivel) {
        this.tipoCombustivel = tipoCombustivel;
    }
}
