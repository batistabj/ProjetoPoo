package com.concessionaria.model;

import com.concessionaria.veiculo.*;
import com.concessionaria.banco.ConcessionariaDAO;
import java.util.*;
import java.time.LocalDate;

public class Concessionaria {
    private final String nome;
    private final List<Veiculo> veiculos;
    private final List<Pessoa> pessoas;
    private final List<Venda> vendas;
    private final ConcessionariaDAO dao;

    public Concessionaria(String nome) { this(nome, "concessionaria.db"); }

    public Concessionaria(String nome, String arquivoBanco) {
        this.nome = nome;
        dao = new ConcessionariaDAO(arquivoBanco);
        veiculos = dao.listarVeiculos();
        pessoas = dao.listarPessoas();
        vendas = dao.listarVendas(veiculos, pessoas);
    }
    public void cadastrarVeiculo(Veiculo veiculo) {
        if(veiculos.stream().anyMatch(v -> v.getChassi().equalsIgnoreCase(veiculo.getChassi())))
            throw new IllegalArgumentException("Chassi já cadastrado.");
        dao.inserirVeiculo(veiculo);
        veiculos.add(veiculo);
    }
    public void cadastrarPessoa(Pessoa pessoa) {
        // Aceita CPF com ou sem pontuação, sem alterar a regra de cadastro acadêmica.
        pessoa.setCpf(pessoa.getCpf().trim().replaceAll("[.\\-]", ""));
        if(pessoas.stream().anyMatch(p -> p.getCpf().equals(pessoa.getCpf())))
            throw new IllegalArgumentException("CPF já cadastrado.");
        if(pessoa instanceof Funcionario f && pessoas.stream().anyMatch(p -> p instanceof Funcionario outro && outro.getMatricula().equalsIgnoreCase(f.getMatricula())))
            throw new IllegalArgumentException("Matrícula já cadastrada.");
        dao.inserirPessoa(pessoa);
        pessoas.add(pessoa);
    }
    public boolean fazerVenda(Veiculo veiculo, Cliente cliente, Vendedor vendedor) {
        if(!veiculos.contains(veiculo) || !pessoas.contains(cliente) || !pessoas.contains(vendedor))
            throw new IllegalArgumentException("Selecione registros cadastrados.");
        if(veiculo.isVendido()) return false;
        LocalDate data = LocalDate.now();
        double valor = veiculo.getPreco();
        if(!dao.registrarVenda(veiculo,cliente,vendedor,data,valor)) return false;
        vendas.add(new Venda(veiculo,cliente,vendedor,data,valor));
        return true;
    }
    public String getNome() { return nome; }
    public List<Veiculo> getVeiculos() { return Collections.unmodifiableList(veiculos); }
    public List<Pessoa> getPessoas() { return Collections.unmodifiableList(pessoas); }
    public List<Venda> getVendas() { return Collections.unmodifiableList(vendas); }

    public void atualizarVeiculo(Veiculo novo) {
        Veiculo antigo = veiculos.stream().filter(v -> v.getChassi().equalsIgnoreCase(novo.getChassi()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Veículo não encontrado."));
        if (antigo.isVendido() || antigo.getClass() != novo.getClass())
            throw new IllegalArgumentException("Veículo vendido ou tipo incompatível.");
        if (novo.getMarca().isBlank() || novo.getModelo().isBlank() || novo.getAno() <= 0 || !Double.isFinite(novo.getPreco()) || novo.getPreco() <= 0)
            throw new IllegalArgumentException("Dados do veículo inválidos.");
        if (novo instanceof Carro carro && (carro.getQtdPortas() <= 0 || carro.getTipoCombustivel().isBlank()))
            throw new IllegalArgumentException("Informe portas e combustível.");
        if (novo instanceof Moto moto && moto.getCilindradas() <= 0)
            throw new IllegalArgumentException("Informe cilindradas positivas.");
        dao.atualizarVeiculo(novo);
        antigo.setMarca(novo.getMarca()); antigo.setModelo(novo.getModelo());
        antigo.setAno(novo.getAno()); antigo.setPreco(novo.getPreco());
        if (antigo instanceof Carro a && novo instanceof Carro n) {
            a.setQtdPortas(n.getQtdPortas()); a.setTipoCombustivel(n.getTipoCombustivel());
        } else if (antigo instanceof Moto a && novo instanceof Moto n) a.setCilindradas(n.getCilindradas());
    }

    public void excluirVeiculo(Veiculo v) {
        if (!veiculos.contains(v) || v.isVendido() || vendas.stream().anyMatch(x -> x.getVeiculo() == v))
            throw new IllegalArgumentException("Veículo indisponível para exclusão.");
        dao.excluirVeiculo(v.getChassi());
        veiculos.remove(v);
    }

    public void atualizarPessoa(Pessoa novo) {
        Pessoa antigo = pessoas.stream().filter(p -> p.getCpf().equals(novo.getCpf()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Pessoa não encontrada."));
        if (antigo.getClass() != novo.getClass() || !(novo instanceof Cliente || novo instanceof Vendedor))
            throw new IllegalArgumentException("Tipo incompatível.");
        if (novo.getNome().isBlank() || novo.getTelefone().isBlank() || novo.getIdade() <= 0)
            throw new IllegalArgumentException("Dados pessoais inválidos.");
        if (novo instanceof Cliente cli && cli.getEndereco().isBlank()) throw new IllegalArgumentException("Informe o endereço.");
        if (novo instanceof Vendedor ven) {
            if (ven.getMatricula().isBlank() || !Double.isFinite(ven.getSalario()) || ven.getSalario() <= 0)
                throw new IllegalArgumentException("Matrícula ou salário inválido.");
            if (pessoas.stream().anyMatch(p -> p != antigo && p instanceof Funcionario f && f.getMatricula().equalsIgnoreCase(ven.getMatricula())))
                throw new IllegalArgumentException("Matrícula já cadastrada.");
        }
        dao.atualizarPessoa(novo);
        antigo.setNome(novo.getNome()); antigo.setTelefone(novo.getTelefone()); antigo.setIdade(novo.getIdade());
        if (antigo instanceof Cliente a && novo instanceof Cliente n) a.setEndereco(n.getEndereco());
        else if (antigo instanceof Vendedor a && novo instanceof Vendedor n) {
            a.setMatricula(n.getMatricula()); a.setSalario(n.getSalario());
        }
    }

    public void excluirPessoa(Pessoa p) {
        if (!pessoas.contains(p) || !(p instanceof Cliente || p instanceof Vendedor) || vendas.stream().anyMatch(v -> v.getCliente() == p || v.getVendedor() == p))
            throw new IllegalArgumentException("Pessoa indisponível para exclusão: verifique as vendas vinculadas.");
        dao.excluirPessoa(p.getCpf());
        pessoas.remove(p);
    }
}
