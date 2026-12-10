package com.concessionaria.model;

import javafx.scene.control.*;
import javafx.scene.layout.*;

import com.concessionaria.veiculo.*;
import static com.concessionaria.model.Componentes.*;

public class TelaCadastroCliente extends VBox {

    public TelaCadastroCliente(Concessionaria concessionaria) {

        pagina(this,"Cadastro de clientes"); GridPane g = grade();

        TextField nome = campo(g,"Nome",0),
                cpf = campo(g,"CPF",1),
                telefone = campo(g,"Telefone",2),
                idade = campo(g,"Idade",3);
        TextField endereco = campo(g,"Endereço",4);

        TableView<Cliente> t = tabela();
        coluna(t,"Nome",Pessoa::getNome);
        coluna(t,"CPF",Pessoa::getCpf);
        coluna(t,"Endereço",Cliente::getEndereco);

        for(Pessoa p : concessionaria.getPessoas()) if(p instanceof Cliente) t.getItems().add((Cliente)p);
        //Botao salvar cadastro
        Button salvar = botao("Salvar cadastro"); salvar.setOnAction(e -> {
            try {
                Cliente p = new Cliente(texto(nome),
                                texto(cpf),
                                texto(telefone),
                                inteiro(idade),
                                texto(endereco));

                concessionaria.cadastrarPessoa(p); t.getItems().add(p);

                for(TextField c : new TextField[]{nome,cpf,telefone,idade,endereco}) c.clear();

                aviso("Cadastro realizado com sucesso!");
            } catch(IllegalArgumentException ex) { erro(ex); }
        });
        Button editar = botao("Editar selecionado"), excluir = botao("Excluir selecionado");
        editar.disableProperty().bind(t.getSelectionModel().selectedItemProperty().isNull());
        excluir.disableProperty().bind(t.getSelectionModel().selectedItemProperty().isNull());
        editar.setOnAction(e -> TelaEdicao.pessoa(concessionaria,t.getSelectionModel().getSelectedItem(),t::refresh));
        excluir.setOnAction(e -> {
            Cliente p = t.getSelectionModel().getSelectedItem();
            if (p != null && confirmar("Excluir " + p.getNome() + "?")) {
                try { concessionaria.excluirPessoa(p); t.getItems().remove(p); aviso("Cadastro excluído!"); }
                catch (IllegalArgumentException ex) { erro(ex); }
            }
        });
        getChildren().addAll(g,salvar,t,new HBox(12,editar,excluir));
    }
}