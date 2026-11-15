import com.concessionaria.model.Cliente;
import com.concessionaria.model.Concessionaria;
import com.concessionaria.model.Pessoa;
import com.concessionaria.model.Venda;
import com.concessionaria.model.Vendedor;
import com.concessionaria.veiculo.Carro;
import com.concessionaria.veiculo.Moto;
import com.concessionaria.veiculo.Veiculo;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner entrada = new Scanner(System.in);
    private static final Concessionaria concessionaria = new Concessionaria("POO Veículos");

    public static void main(String[] args) {
        System.out.println("===== Sistema da Concessionária =====");

        int opcao;
        do {
            exibirMenu();
            opcao = lerInt("Escolha uma opção: ");

            switch (opcao) {
                case 1: cadastrarCarro(); break;
                case 2: cadastrarMoto(); break;
                case 3: cadastrarCliente(); break;
                case 4: cadastrarVendedor(); break;
                case 5: listarVeiculos(); break;
                case 6: realizarVenda(); break;
                case 7: listarVendas(); break;
                case 0: System.out.println("Encerrando o sistema..."); break;
                default: System.out.println("Opção inválida.");
            }
        } while (opcao != 0);

        entrada.close();
    }

    // ---------- Menu ----------

    private static void exibirMenu() {
        System.out.println("\n--- MENU ---");
        System.out.println("1 - Cadastrar carro");
        System.out.println("2 - Cadastrar moto");
        System.out.println("3 - Cadastrar cliente");
        System.out.println("4 - Cadastrar vendedor");
        System.out.println("5 - Listar veículos");
        System.out.println("6 - Realizar venda");
        System.out.println("7 - Listar vendas");
        System.out.println("0 - Sair");
    }

    // ---------- Cadastros ----------

    private static void cadastrarCarro() {
        System.out.println("\n--- Cadastrar carro ---");
        String chassi = lerChassi();
        String marca = lerTexto("Marca: ");
        String modelo = lerTexto("Modelo: ");
        int ano = lerInt("Ano: ");
        double preco = lerDouble("Preço (R$): ");
        int portas = lerInt("Quantidade de portas: ");
        String combustivel = lerTexto("Tipo de combustível: ");

        concessionaria.cadastrarVeiculo(new Carro(chassi, marca, modelo, ano, preco, portas, combustivel));
        System.out.println("Carro cadastrado com sucesso!");
    }

    private static void cadastrarMoto() {
        System.out.println("\n--- Cadastrar moto ---");
        String chassi = lerChassi();
        String marca = lerTexto("Marca: ");
        String modelo = lerTexto("Modelo: ");
        int ano = lerInt("Ano: ");
        double preco = lerDouble("Preço (R$): ");
        int cilindradas = lerInt("Cilindradas: ");

        concessionaria.cadastrarVeiculo(new Moto(chassi, marca, modelo, ano, preco, cilindradas));
        System.out.println("Moto cadastrada com sucesso!");
    }

    private static void cadastrarCliente() {
        System.out.println("\n--- Cadastrar cliente ---");
        String nome = lerTexto("Nome: ");
        String cpf = lerTexto("CPF: ");
        String telefone = lerTexto("Telefone: ");
        int idade = lerInt("Idade: ");
        String endereco = lerTexto("Endereço: ");

        concessionaria.cadastrarPessoa(new Cliente(nome, cpf, telefone, idade, endereco));
        System.out.println("Cliente cadastrado com sucesso!");
    }

    private static void cadastrarVendedor() {
        System.out.println("\n--- Cadastrar vendedor ---");
        String nome = lerTexto("Nome: ");
        String cpf = lerTexto("CPF: ");
        String telefone = lerTexto("Telefone: ");
        int idade = lerInt("Idade: ");
        String matricula = lerTexto("Matrícula: ");
        double salario = lerDouble("Salário (R$): ");

        concessionaria.cadastrarPessoa(new Vendedor(nome, cpf, telefone, idade, matricula, salario));
        System.out.println("Vendedor cadastrado com sucesso!");
    }

    // ---------- Listagens ----------

    private static void listarVeiculos() {
        System.out.println("\n--- Veículos cadastrados ---");
        List<Veiculo> veiculos = concessionaria.getVeiculos();

        if (veiculos.isEmpty()) {
            System.out.println("Nenhum veículo cadastrado.");
            return;
        }

        for (int i = 0; i < veiculos.size(); i++) {
            Veiculo v = veiculos.get(i);
            String status = v.isVendido() ? "VENDIDO" : "Disponível";
            System.out.println((i + 1) + ") " + descricaoVeiculo(v) + " [" + status + "]");
        }
    }

    private static void listarVendas() {
        System.out.println("\n--- Vendas realizadas ---");
        List<Venda> vendas = concessionaria.getVendas();

        if (vendas.isEmpty()) {
            System.out.println("Nenhuma venda registrada.");
            return;
        }

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (int i = 0; i < vendas.size(); i++) {
            Venda venda = vendas.get(i);
            System.out.println("Venda " + (i + 1) + ":");
            System.out.println(" - Cliente: " + venda.getCliente().getNome());
            System.out.println(" - Vendedor(a): " + venda.getVendedor().getNome()
                    + " (total de vendas: " + venda.getVendedor().getTotalVendas() + ")");
            System.out.println(" - Veículo: " + descricaoVeiculo(venda.getVeiculo()));
            System.out.printf(" - Valor final: R$ %.2f%n", venda.getValorFinal());
            System.out.println(" - Data: " + venda.getDataVenda().format(formato));
        }
        System.out.println("\nTotal de vendas registradas: " + vendas.size());
    }

    // ---------- Venda ----------

    private static void realizarVenda() {
        System.out.println("\n--- Realizar venda ---");

        List<Veiculo> disponiveis = new ArrayList<>();
        for (Veiculo v : concessionaria.getVeiculos()) {
            if (!v.isVendido()) {
                disponiveis.add(v);
            }
        }

        List<Cliente> clientes = new ArrayList<>();
        List<Vendedor> vendedores = new ArrayList<>();
        for (Pessoa p : concessionaria.getPessoas()) {
            if (p instanceof Cliente) {
                clientes.add((Cliente) p);
            } else if (p instanceof Vendedor) {
                vendedores.add((Vendedor) p);
            }
        }

        if (disponiveis.isEmpty()) {
            System.out.println("Não há veículos disponíveis para venda.");
            return;
        }
        if (clientes.isEmpty()) {
            System.out.println("Cadastre pelo menos um cliente antes de vender.");
            return;
        }
        if (vendedores.isEmpty()) {
            System.out.println("Cadastre pelo menos um vendedor antes de vender.");
            return;
        }

        List<String> descVeiculos = new ArrayList<>();
        for (Veiculo v : disponiveis) {
            descVeiculos.add(descricaoVeiculo(v));
        }
        List<String> descClientes = new ArrayList<>();
        for (Cliente c : clientes) {
            descClientes.add(c.getNome() + " (CPF: " + c.getCpf() + ")");
        }
        List<String> descVendedores = new ArrayList<>();
        for (Vendedor v : vendedores) {
            descVendedores.add(v.getNome() + " (Matrícula: " + v.getMatricula() + ")");
        }

        Veiculo veiculo = disponiveis.get(escolherIndice("Escolha o veículo:", descVeiculos));
        Cliente cliente = clientes.get(escolherIndice("Escolha o cliente:", descClientes));
        Vendedor vendedor = vendedores.get(escolherIndice("Escolha o vendedor:", descVendedores));

        boolean vendaRealizada = concessionaria.fazerVenda(veiculo, cliente, vendedor);
        if (vendaRealizada) {
            System.out.println("Venda realizada com sucesso!");
        } else {
            System.out.println("Não foi possível realizar a venda: o veículo já foi vendido.");
        }
    }

    // ---------- Auxiliares de apresentação ----------

    private static String descricaoVeiculo(Veiculo v) {
        String tipo = (v instanceof Carro) ? "Carro" : "Moto";
        return String.format("%s %s %s %d - R$ %.2f", tipo, v.getMarca(), v.getModelo(), v.getAno(), v.getPreco());
    }

    private static int escolherIndice(String titulo, List<String> opcoes) {
        System.out.println(titulo);
        for (int i = 0; i < opcoes.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + opcoes.get(i));
        }

        while (true) {
            int escolha = lerInt("Número: ");
            if (escolha >= 1 && escolha <= opcoes.size()) {
                return escolha - 1;
            }
            System.out.println("Escolha um número entre 1 e " + opcoes.size() + ".");
        }
    }

    // ---------- Leitura segura do teclado ----------

    private static String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = entrada.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("Este campo não pode ficar vazio.");
        }
    }

    private static int lerInt(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                return Integer.parseInt(entrada.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número inteiro.");
            }
        }
    }

    private static double lerDouble(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                double valor = Double.parseDouble(entrada.nextLine().trim().replace(",", "."));
                if (valor < 0) {
                    System.out.println("O valor não pode ser negativo.");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Exemplo: 35000 ou 35000,50");
            }
        }
    }

    private static String lerChassi() {
        while (true) {
            String chassi = lerTexto("Chassi: ");
            boolean jaExiste = false;
            for (Veiculo v : concessionaria.getVeiculos()) {
                if (v.getChassi().equalsIgnoreCase(chassi)) {
                    jaExiste = true;
                    break;
                }
            }
            if (!jaExiste) {
                return chassi;
            }
            System.out.println("Já existe um veículo com esse chassi.");
        }
    }
}