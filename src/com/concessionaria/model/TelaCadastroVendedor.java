package com.concessionaria.model;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import com.concessionaria.veiculo.*;
import static com.concessionaria.model.Componentes.*;

public class TelaCadastroVendedor extends VBox {

    public TelaCadastroVendedor(Concessionaria concessionaria) {

        pagina(this,"Cadastro de vendedores"); GridPane g = grade();

        TextField nome = campo(g,"Nome",0),
                cpf = campo(g,"CPF",1),
                telefone = campo(g,"Telefone",2),
                idade = campo(g,"Idade",3);
        TextField matricula = campo(g,"Matrícula",4),
                salario = campo(g,"Salário (R$)",5);

        TableView<Vendedor> t = tabela();
        coluna(t,"Nome",Pessoa::getNome);
        coluna(t,"CPF",Pessoa::getCpf);
        coluna(t,"Matrícula",Vendedor::getMatricula);
        coluna(t,"Vendas",v -> ""+v.getTotalVendas());

        for(Pessoa p : concessionaria.getPessoas())
            if(p instanceof Vendedor) t.getItems().add((Vendedor)p);
        //Botao salvar o cadastro
        Button salvar = botao("Salvar cadastro"); salvar.setOnAction(e -> {
            try {
                Vendedor p = new Vendedor(
                        texto(nome),
                        texto(cpf),
                        texto(telefone),
                        inteiro(idade),
                        texto(matricula),
                        decimal(salario));

                concessionaria.cadastrarPessoa(p); t.getItems().add(p);

                for(TextField c : new TextField[]{nome,cpf,telefone,idade,matricula,salario}) c.clear();
                aviso("Cadastro realizado com sucesso!");
            } catch(IllegalArgumentException ex) { erro(ex); }
        });
        Button editar = botao("Editar selecionado"), excluir = botao("Excluir selecionado");
        editar.disableProperty().bind(t.getSelectionModel().selectedItemProperty().isNull());
        excluir.disableProperty().bind(t.getSelectionModel().selectedItemProperty().isNull());
        editar.setOnAction(e -> TelaEdicao.pessoa(concessionaria,t.getSelectionModel().getSelectedItem(),t::refresh));
        excluir.setOnAction(e -> {
            Vendedor p = t.getSelectionModel().getSelectedItem();
            if (p != null && confirmar("Excluir " + p.getNome() + "?")) {
                try { concessionaria.excluirPessoa(p); t.getItems().remove(p); aviso("Cadastro excluído!"); }
                catch (IllegalArgumentException ex) { erro(ex); }
            }
        });
        getChildren().addAll(g,salvar,t,new HBox(12,editar,excluir));
    }
}
