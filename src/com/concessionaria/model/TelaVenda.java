package com.concessionaria.model;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import com.concessionaria.veiculo.*;
import static com.concessionaria.model.Componentes.*;
import javafx.util.StringConverter;
import java.util.function.Function;

public class TelaVenda extends VBox {
    public TelaVenda(Concessionaria concessionaria) {

        pagina(this,"Realizar venda"); GridPane g = grade();
        ComboBox<Veiculo> veiculos = escolha(v -> v.getMarca()+" "+v.getModelo()+" | "+v.getChassi()+" | "+moeda(v.getPreco()));
        ComboBox<Cliente> clientes = escolha(c -> c.getNome()+" | "+c.getCpf());
        ComboBox<Vendedor> vendedores = escolha(v -> v.getNome()+" | "+v.getMatricula());

        for(Veiculo v : concessionaria.getVeiculos())
            if(!v.isVendido()) veiculos.getItems().add(v);
        for(Pessoa p : concessionaria.getPessoas())
        { if(p instanceof Cliente) clientes.getItems().add((Cliente)p);
            if(p instanceof Vendedor) vendedores.getItems().add((Vendedor)p); }

        g.add(new Label("Veículo"),0,0);
        g.add(veiculos,1,0);
        g.add(new Label("Cliente"),0,1);
        g.add(clientes,1,1);
        g.add(new Label("Vendedor"),0,2);
        g.add(vendedores,1,2);

        Label valor = new Label("Selecione um veículo");

        valor.getStyleClass().add("numero-card");
        veiculos.setOnAction(e -> valor.setText
                (veiculos.getValue()==null ? "Selecione um veículo" : moeda(veiculos.getValue().getPreco())));

        Button confirmar = botao("Confirmar venda"); confirmar.setOnAction(e -> {
            Veiculo v = veiculos.getValue();
            Cliente c = clientes.getValue();
            Vendedor vendedor = vendedores.getValue();

            if(v==null || c==null || vendedor==null) {
                aviso("Selecione veículo, cliente e vendedor. Cadastre-os antes, se necessário."); return; }

            Alert dialogo = new Alert(Alert.AlertType.CONFIRMATION,"Confirmar venda por "+moeda(v.getPreco())+"?",ButtonType.YES,ButtonType.NO);

            if(dialogo.showAndWait().orElse(ButtonType.NO)!=ButtonType.YES) return;

            try {
            if(concessionaria.fazerVenda(v,c,vendedor))
            { veiculos.getSelectionModel().clearSelection();
                veiculos.getItems().remove(v);
                valor.setText("Selecione um veículo");
                aviso("Venda realizada com sucesso!"); }

            else aviso("Veículo já vendido.");
            } catch(IllegalArgumentException ex) { erro(ex); }
        }); getChildren().addAll(g,valor,confirmar);
    }
    private <T> ComboBox<T> escolha(Function<T,String> descricao) {
        ComboBox<T> c = new ComboBox<>();

        c.setPromptText("Selecione");
        c.setMaxWidth(Double.MAX_VALUE);

        GridPane.setHgrow(c,Priority.ALWAYS);

        c.setConverter(new StringConverter<T>() {
            public String toString(T obj) {
                return obj==null?"":descricao.apply(obj); }

            public T fromString(String s) {
                return null; } });

        return c;
    }
}
