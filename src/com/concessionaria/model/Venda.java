package com.concessionaria.model;

import com.concessionaria.veiculo.Veiculo;
import java.time.LocalDate;

public class Venda {
    private Veiculo veiculo;
    private Cliente cliente;
    private Vendedor vendedor;
    private LocalDate dataVenda;
    private double valorFinal;

    public Venda(Veiculo veiculo, Cliente cliente, Vendedor vendedor) {
        this.veiculo = veiculo;
        this.cliente = cliente;
        this.vendedor = vendedor;
        this.dataVenda = LocalDate.now();
        this.valorFinal = veiculo.getPreco();

        veiculo.setVendido(true);
        vendedor.registrarVendas();
    }
    public Veiculo getVeiculo() { return veiculo; }
    public Cliente getCliente() { return cliente; }
    public Vendedor getVendedor() { return vendedor; }
    public LocalDate getDataVenda() { return dataVenda; }
    public double getValorFinal() { return valorFinal; }
}