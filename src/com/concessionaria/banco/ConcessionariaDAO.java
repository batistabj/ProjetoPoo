package com.concessionaria.banco;

import com.concessionaria.model.*;
import com.concessionaria.veiculo.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class ConcessionariaDAO {
    private final Conexao conexao;
    public ConcessionariaDAO(String arquivo) {
        conexao = new Conexao(arquivo);
        try { conexao.inicializar(); }
        catch (SQLException e) { throw falha(e); }
    }
    private IllegalArgumentException falha(SQLException e) {
        return new IllegalArgumentException("Erro no banco de dados: " + e.getMessage(), e);
    }
    public void inserirVeiculo(Veiculo v) {
        String sql = "INSERT INTO veiculos(chassi,tipo,marca,modelo,ano,preco,vendido,portas,combustivel,cilindradas) VALUES(?,?,?,?,?,?,0,?,?,?)";
        try (Connection c = conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1,v.getChassi());
            ps.setString(2,v instanceof Carro ? "CARRO" : "MOTO");
            ps.setString(3,v.getMarca()); ps.setString(4,v.getModelo());
            ps.setInt(5,v.getAno()); ps.setDouble(6,v.getPreco());
            ps.setNull(7,Types.INTEGER); ps.setNull(8,Types.VARCHAR); ps.setNull(9,Types.INTEGER);
            if (v instanceof Carro carro) {
                ps.setInt(7,carro.getQtdPortas()); ps.setString(8,carro.getTipoCombustivel());
            } else if (v instanceof Moto moto) ps.setInt(9,moto.getCilindradas());
            else throw new IllegalArgumentException("Tipo de veículo não suportado.");
            ps.executeUpdate();
        } catch (SQLException e) { throw falha(e); }
    }
    public void inserirPessoa(Pessoa p) {
        String sql = "INSERT INTO pessoas(cpf,tipo,nome,telefone,idade,endereco,matricula,salario,cargo,bonus) VALUES(?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            String tipo = p instanceof Cliente ? "CLIENTE" : p instanceof Vendedor ? "VENDEDOR" : p instanceof Gerente ? "GERENTE" : "FUNCIONARIO";
            ps.setString(1,p.getCpf()); ps.setString(2,tipo); ps.setString(3,p.getNome());
            ps.setString(4,p.getTelefone()); ps.setInt(5,p.getIdade());
            ps.setNull(6,Types.VARCHAR); ps.setNull(7,Types.VARCHAR); ps.setNull(8,Types.REAL);
            ps.setNull(9,Types.VARCHAR); ps.setNull(10,Types.REAL);
            if (p instanceof Cliente cliente) ps.setString(6,cliente.getEndereco());
            else if (p instanceof Funcionario f) {
                ps.setString(7,f.getMatricula()); ps.setDouble(8,f.getSalario()); ps.setString(9,f.getCargo());
                if (f instanceof Gerente g) ps.setDouble(10,g.getBonusSalarial());
            } else throw new IllegalArgumentException("Tipo de pessoa não suportado.");
            ps.executeUpdate();
        } catch (SQLException e) { throw falha(e); }
    }
    public List<Veiculo> listarVeiculos() {
        List<Veiculo> lista = new ArrayList<>();
        try (Connection c = conexao.abrir(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM veiculos ORDER BY rowid")) {
            while (rs.next()) {
                String chassi=rs.getString("chassi"), marca=rs.getString("marca"), modelo=rs.getString("modelo");
                int ano=rs.getInt("ano"); double preco=rs.getDouble("preco");
                Veiculo v = rs.getString("tipo").equals("CARRO")
                    ? new Carro(chassi,marca,modelo,ano,preco,rs.getInt("portas"),rs.getString("combustivel"))
                    : new Moto(chassi,marca,modelo,ano,preco,rs.getInt("cilindradas"));
                v.setVendido(rs.getBoolean("vendido")); lista.add(v);
            }
        } catch (SQLException e) { throw falha(e); }
        return lista;
    }
    public List<Pessoa> listarPessoas() {
        List<Pessoa> lista = new ArrayList<>();
        try (Connection c = conexao.abrir(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM pessoas ORDER BY rowid")) {
            while (rs.next()) {
                String nome=rs.getString("nome"), cpf=rs.getString("cpf"), telefone=rs.getString("telefone"), matricula=rs.getString("matricula");
                int idade=rs.getInt("idade"); double salario=rs.getDouble("salario");
                Pessoa p = switch(rs.getString("tipo")) {
                    case "CLIENTE" -> new Cliente(nome,cpf,telefone,idade,rs.getString("endereco"));
                    case "VENDEDOR" -> new Vendedor(nome,cpf,telefone,idade,matricula,salario);
                    case "GERENTE" -> new Gerente(nome,cpf,telefone,idade,matricula,salario,rs.getDouble("bonus"));
                    default -> new Funcionario(nome,cpf,telefone,idade,matricula,rs.getString("cargo"),salario);
                };
                lista.add(p);
            }
        } catch (SQLException e) { throw falha(e); }
        return lista;
    }
    public List<Venda> listarVendas(List<Veiculo> veiculos, List<Pessoa> pessoas) {
        Map<String,Veiculo> porChassi = new HashMap<>();
        Map<String,Pessoa> porCpf = new HashMap<>();
        for (Veiculo v:veiculos) porChassi.put(v.getChassi().toUpperCase(Locale.ROOT),v);
        for (Pessoa p:pessoas) porCpf.put(p.getCpf(),p);
        List<Venda> lista = new ArrayList<>();
        try (Connection c = conexao.abrir(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM vendas ORDER BY id")) {
            while(rs.next()) {
                Veiculo v=porChassi.get(rs.getString("chassi").toUpperCase(Locale.ROOT));
                Pessoa cliente=porCpf.get(rs.getString("cliente_cpf")), vendedor=porCpf.get(rs.getString("vendedor_cpf"));
                if(v==null || !(cliente instanceof Cliente cli) || !(vendedor instanceof Vendedor ven)) throw new IllegalArgumentException("Venda com referências inválidas no banco.");
                lista.add(new Venda(v,cli,ven,LocalDate.parse(rs.getString("data")),rs.getDouble("valor_final")));
            }
        } catch(SQLException e) { throw falha(e); }
        return lista;
    }
    // As duas operações são confirmadas juntas; se uma falhar, nenhuma é gravada.
    public boolean registrarVenda(Veiculo v, Cliente cliente, Vendedor vendedor, LocalDate data, double valor) {
        try(Connection c=conexao.abrir()) {
            c.setAutoCommit(false);
            try (PreparedStatement update=c.prepareStatement("UPDATE veiculos SET vendido=1 WHERE chassi=? AND vendido=0");
                 PreparedStatement insert=c.prepareStatement("INSERT INTO vendas(chassi,cliente_cpf,vendedor_cpf,data,valor_final) VALUES(?,?,?,?,?)")) {
                update.setString(1,v.getChassi());
                if(update.executeUpdate()==0) { c.rollback(); return false; }
                insert.setString(1,v.getChassi()); insert.setString(2,cliente.getCpf()); insert.setString(3,vendedor.getCpf());
                insert.setString(4,data.toString()); insert.setDouble(5,valor); insert.executeUpdate();
                c.commit(); return true;
            } catch(SQLException | RuntimeException e) { c.rollback(); throw e; }
        } catch(SQLException e) { throw falha(e); }
    }

    public void atualizarVeiculo(Veiculo v) {
        String sql = "UPDATE veiculos SET marca=?, modelo=?, ano=?, preco=?, portas=?, combustivel=?, cilindradas=? WHERE chassi=? AND vendido=0 AND tipo=?";
        try (Connection c = conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.getMarca());
            ps.setString(2, v.getModelo());
            ps.setInt(3, v.getAno());
            ps.setDouble(4, v.getPreco());
            ps.setNull(5, Types.INTEGER);
            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.INTEGER);
            if (v instanceof Carro carro) {
                ps.setInt(5, carro.getQtdPortas());
                ps.setString(6, carro.getTipoCombustivel());
            } else if (v instanceof Moto moto) {
                ps.setInt(7, moto.getCilindradas());
            } else throw new IllegalArgumentException("Tipo inválido.");
            ps.setString(8, v.getChassi());
            ps.setString(9, v instanceof Carro ? "CARRO" : "MOTO");
            if (ps.executeUpdate() != 1) throw new IllegalArgumentException("Veículo indisponível para edição.");
        } catch (SQLException e) { throw falha(e); }
    }

    public void excluirVeiculo(String chassi) {
        String sql = "DELETE FROM veiculos WHERE chassi=? AND vendido=0 AND NOT EXISTS (SELECT 1 FROM vendas WHERE vendas.chassi=veiculos.chassi)";
        try (Connection c = conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, chassi);
            if (ps.executeUpdate() != 1) throw new IllegalArgumentException("Veículo não encontrado ou vinculado a venda.");
        } catch (SQLException e) { throw falha(e); }
    }

    public void atualizarPessoa(Pessoa p) {
        boolean cliente = p instanceof Cliente;
        if (!cliente && !(p instanceof Vendedor)) throw new IllegalArgumentException("Tipo inválido.");
        String sql = cliente
            ? "UPDATE pessoas SET nome=?, telefone=?, idade=?, endereco=? WHERE cpf=? AND tipo='CLIENTE'"
            : "UPDATE pessoas SET nome=?, telefone=?, idade=?, matricula=?, salario=? WHERE cpf=? AND tipo='VENDEDOR'";
        try (Connection c = conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getTelefone());
            ps.setInt(3, p.getIdade());
            if (p instanceof Cliente cli) {
                ps.setString(4, cli.getEndereco());
                ps.setString(5, p.getCpf());
            } else if (p instanceof Vendedor ven) {
                ps.setString(4, ven.getMatricula());
                ps.setDouble(5, ven.getSalario());
                ps.setString(6, p.getCpf());
            }
            if (ps.executeUpdate() != 1) throw new IllegalArgumentException("Pessoa não encontrada.");
        } catch (SQLException e) { throw falha(e); }
    }

    public void excluirPessoa(String cpf) {
        String sql = "DELETE FROM pessoas WHERE cpf=? AND tipo IN ('CLIENTE','VENDEDOR') AND NOT EXISTS (SELECT 1 FROM vendas WHERE cliente_cpf=pessoas.cpf OR vendedor_cpf=pessoas.cpf)";
        try (Connection c = conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cpf);
            if (ps.executeUpdate() != 1) throw new IllegalArgumentException("Pessoa não encontrada ou vinculada a venda.");
        } catch (SQLException e) { throw falha(e); }
    }
}
