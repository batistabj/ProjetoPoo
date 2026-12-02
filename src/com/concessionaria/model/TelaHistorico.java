package com.concessionaria.model;

import javafx.scene.control.*;
import javafx.scene.layout.*;

import com.concessionaria.veiculo.*;
import static com.concessionaria.model.Componentes.*;
import java.time.format.DateTimeFormatter;

public class TelaHistorico extends VBox {

    public TelaHistorico(Concessionaria concessionaria) {
        pagina(this,"Histórico de vendas");
        TableView<Venda> t = tabela();

        coluna(t,"Data",v -> v.getDataVenda().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        coluna(t,"Veículo",v -> v.getVeiculo().getMarca()+" "+v.getVeiculo().getModelo());
        coluna(t,"Cliente",v -> v.getCliente().getNome());
        coluna(t,"Vendedor",v -> v.getVendedor().getNome());
        coluna(t,"Valor",v -> moeda(v.getValorFinal()));

        t.getItems().addAll(concessionaria.getVendas());

        double total = 0;
        for(Venda v : concessionaria.getVendas()) total += v.getValorFinal();

        Label resumo = new Label("Total: "+t.getItems().size()+" vendas | "+moeda(total));

        getChildren().addAll(resumo,t);
    }
}
