package com.concessionaria.model;

import com.concessionaria.veiculo.Veiculo;
import java.util.ArrayList;
import java.util.List;

public class Concessionaria {
    private String nome;
    private List<Veiculo> veiculos;
    private List<Pessoa> pessoas; //Vai guardar os clientes e funcionarios
    private List<Venda> vendas;

    public Concessionaria(String nome){
        this.nome = nome;
        this.veiculos = new ArrayList<>();
        this.pessoas = new ArrayList<>();
        this.vendas = new ArrayList<>();
    }
    //metodos do cadastro
    public void cadastrarVeiculo(Veiculo veiculo){
        veiculos.add(veiculo);
    }
    public void cadastrarPessoa(Pessoa pessoa){
        pessoas.add(pessoa);
    }
    //metodo para a venda segura
    public boolean fazerVenda(Veiculo veiculo, Cliente cliente, Vendedor vendedor){
            if (!veiculo.isVendido()){
                Venda novaVenda = new Venda(veiculo, cliente, vendedor);
                vendas.add(novaVenda);
                return true; //com.concessionaria.model.Venda feita com sucesso
            }
            return false; //O veiculo já havia sido vendido
    }

    public String getNome() {
        return nome;
    }

    public List<Veiculo> getVeiculos() {
        return veiculos;
    }

    public List<Pessoa> getPessoas() {
        return pessoas;
    }

    public List<Venda> getVendas() {
        return vendas;
    }
}
