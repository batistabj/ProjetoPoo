package com.concessionaria.model;

import javafx.scene.control.*;
import javafx.scene.layout.*;

import com.concessionaria.veiculo.*;
import static com.concessionaria.model.Componentes.*;

public class TelaCadastroVeiculo extends VBox {

    public TelaCadastroVeiculo(Concessionaria concessionaria, boolean carro) {
        pagina(this, carro ? "Cadastrar carro" : "Cadastrar moto");

        GridPane g = grade();

        TextField chassi =
                campo(g,"Chassi",0),
                marca = campo(g,"Marca",1),
                modelo = campo(g,"Modelo",2),
                ano = campo(g,"Ano",3),
                preco = campo(g,"Preço (R$)",4);
        TextField extra = campo(g, carro ? "Quantidade de portas" : "Cilindradas",5);

        ComboBox<String> combustivel = new ComboBox<>();
        combustivel.getItems().addAll("Flex","Gasolina","Diesel","Elétrico","Híbrido");
        combustivel.setValue("Flex");

        if(carro) {
            g.add(new Label("Combustível"),0,6);
            g.add(combustivel,1,6); }

        Button salvar = botao("Salvar veículo");

        salvar.setOnAction(e -> {
            try {
                String id = texto(chassi);
                for(Veiculo v : concessionaria.getVeiculos())
                    if(v.getChassi().equalsIgnoreCase(id)) throw new IllegalArgumentException("Chassi já cadastrado.");

                Veiculo v;
                if(carro) v = new Carro(id,
                        texto(marca),
                        texto(modelo),
                        inteiro(ano),
                        decimal(preco),
                        inteiro(extra),
                        combustivel.getValue());

                else v = new Moto(id,
                        texto(marca),
                        texto(modelo),
                        inteiro(ano),
                        decimal(preco),
                        inteiro(extra));

                concessionaria.cadastrarVeiculo(v);

                for(TextField c : new TextField[]{chassi,marca,modelo,ano,preco,extra}) c.clear();
                aviso("Veículo cadastrado com sucesso!");
            } catch(IllegalArgumentException ex) { erro(ex); }
        });
        getChildren().addAll(g,salvar);
    }
}

