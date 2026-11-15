package com.concessionaria.veiculo;

public class Moto extends Veiculo {
    private int cilindradas;

    public Moto(String chassi, String marca, String modelo, int ano, double preco, int cilindradas){
        super(chassi, marca, modelo, ano, preco);
        this.cilindradas = cilindradas;
    }

    public int getCilindradas() {
        return cilindradas;
    }

    public void setCilindradas(int cilindradas) {
        this.cilindradas = cilindradas;
    }
}
