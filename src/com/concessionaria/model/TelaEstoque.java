package com.concessionaria.model;

import javafx.scene.control.*;
import javafx.scene.layout.*;

import com.concessionaria.veiculo.*;
import static com.concessionaria.model.Componentes.*;
import java.util.Locale;

public class TelaEstoque extends VBox {
    public TelaEstoque(Concessionaria concessionaria) {

        pagina(this,"Estoque de veículos");
        TextField busca = new TextField();
        busca.setPromptText("Buscar marca, modelo ou chassi");

        ComboBox<String>
                filtro = new ComboBox<>();
        filtro.getItems().addAll("Todos","Disponíveis","Vendidos");
        filtro.setValue("Todos");

        TableView<Veiculo> t = tabela();
        coluna(t,"Chassi",Veiculo::getChassi);
        coluna(t,"Tipo",v -> v instanceof Carro ? "Carro" : "Moto");
        coluna(t,"Marca",Veiculo::getMarca);
        coluna(t,"Modelo",Veiculo::getModelo);
        coluna(t,"Ano",v -> ""+v.getAno());
        coluna(t,"Preço",v -> moeda(v.getPreco()));
        coluna(t,"Status",v -> v.isVendido()?"Vendido":"Disponível");

        Runnable atualizar = () -> { t.getItems().clear(); String q = busca.getText().toLowerCase(Locale.ROOT);
            for(Veiculo v : concessionaria.getVeiculos()) if((v.getMarca()+" "+v.getModelo()+" "+v.getChassi()).toLowerCase(Locale.ROOT).contains(q)
                    && (filtro.getValue().equals("Todos")
                    || (filtro.getValue().equals("Vendidos") == v.isVendido()))) t.getItems().add(v);
        };

        busca.textProperty().addListener((o,a,b) -> atualizar.run());
        filtro.setOnAction(e -> atualizar.run()); atualizar.run();
        HBox barra = new HBox(12,busca,filtro);
        HBox.setHgrow(busca,Priority.ALWAYS);
        Button editar = botao("Editar selecionado"), excluir = botao("Excluir selecionado");
        editar.disableProperty().bind(t.getSelectionModel().selectedItemProperty().isNull());
        excluir.disableProperty().bind(t.getSelectionModel().selectedItemProperty().isNull());
        editar.setOnAction(e -> TelaEdicao.veiculo(concessionaria,t.getSelectionModel().getSelectedItem(),atualizar));
        excluir.setOnAction(e -> {
            Veiculo v = t.getSelectionModel().getSelectedItem();
            if (v == null) return;
            if (v.isVendido()) { erro(new IllegalArgumentException("Veículo vendido não pode ser excluído.")); return; }
            if (confirmar("Excluir " + v.getMarca() + " " + v.getModelo() + "?")) {
                try { concessionaria.excluirVeiculo(v); atualizar.run(); aviso("Veículo excluído!"); }
                catch (IllegalArgumentException ex) { erro(ex); }
            }
        });
        getChildren().addAll(barra,t,new HBox(12,editar,excluir));
    }
}
