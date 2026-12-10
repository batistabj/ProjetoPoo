package com.concessionaria.model;

import com.concessionaria.veiculo.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.event.ActionEvent;
import static com.concessionaria.model.Componentes.*;

public class TelaEdicao {
    private static TextField preenchido(GridPane g, String nome, int linha, Object valor) {
        TextField c = campo(g, nome, linha);
        c.setText(String.valueOf(valor));
        return c;
    }

    private static void abrir(String titulo, GridPane g, Runnable gravar, Runnable atualizar) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle(titulo);
        d.getDialogPane().setContent(g);
        d.getDialogPane().setPrefWidth(520);
        ButtonType salvar = new ButtonType("Salvar alterações", ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(salvar, ButtonType.CANCEL);
        d.getDialogPane().lookupButton(salvar).addEventFilter(ActionEvent.ACTION, e -> {
            try { gravar.run(); }
            catch (IllegalArgumentException ex) { erro(ex); e.consume(); }
        });
        if (d.showAndWait().orElse(ButtonType.CANCEL) == salvar) {
            atualizar.run();
            aviso("Alterações salvas com sucesso!");
        }
    }

    public static void veiculo(Concessionaria c, Veiculo v, Runnable atualizar) {
        if (v.isVendido()) { erro(new IllegalArgumentException("Veículos vendidos não podem ser editados.")); return; }
        GridPane g = new GridPane(); g.setHgap(12); g.setVgap(10);
        TextField chassi = preenchido(g,"Chassi",0,v.getChassi()); chassi.setEditable(false);
        TextField marca = preenchido(g,"Marca",1,v.getMarca());
        TextField modelo = preenchido(g,"Modelo",2,v.getModelo());
        TextField ano = preenchido(g,"Ano",3,v.getAno());
        TextField preco = preenchido(g,"Preço (R$)",4,v.getPreco());
        boolean carro = v instanceof Carro;
        TextField extra = preenchido(g,carro ? "Portas" : "Cilindradas",5,carro ? ((Carro)v).getQtdPortas() : ((Moto)v).getCilindradas());
        TextField combustivel = carro ? preenchido(g,"Combustível",6,((Carro)v).getTipoCombustivel()) : null;
        abrir("Editar veículo",g,() -> {
            Veiculo novo = carro
                ? new Carro(v.getChassi(),texto(marca),texto(modelo),inteiro(ano),decimal(preco),inteiro(extra),texto(combustivel))
                : new Moto(v.getChassi(),texto(marca),texto(modelo),inteiro(ano),decimal(preco),inteiro(extra));
            c.atualizarVeiculo(novo);
        },atualizar);
    }

    public static void pessoa(Concessionaria c, Pessoa p, Runnable atualizar) {
        GridPane g = new GridPane(); g.setHgap(12); g.setVgap(10);
        TextField cpf = preenchido(g,"CPF",0,p.getCpf()); cpf.setEditable(false);
        TextField nome = preenchido(g,"Nome",1,p.getNome());
        TextField telefone = preenchido(g,"Telefone",2,p.getTelefone());
        TextField idade = preenchido(g,"Idade",3,p.getIdade());
        if (p instanceof Cliente cli) {
            TextField endereco = preenchido(g,"Endereço",4,cli.getEndereco());
            abrir("Editar cliente",g,() -> c.atualizarPessoa(new Cliente(texto(nome),p.getCpf(),texto(telefone),inteiro(idade),texto(endereco))),atualizar);
        } else if (p instanceof Vendedor ven) {
            TextField matricula = preenchido(g,"Matrícula",4,ven.getMatricula());
            TextField salario = preenchido(g,"Salário (R$)",5,ven.getSalario());
            abrir("Editar vendedor",g,() -> c.atualizarPessoa(new Vendedor(texto(nome),p.getCpf(),texto(telefone),inteiro(idade),texto(matricula),decimal(salario))),atualizar);
        }
    }
}
