package com.concessionaria.model;
import com.concessionaria.veiculo.Veiculo;
//imports interface
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import java.text.NumberFormat;
import java.util.Locale;

//Criando a tela do painel
public class TelaDashboard extends VBox {
    //definindo a tela
    public TelaDashboard(Concessionaria concessionaria) {

        setSpacing(25);
        setPadding(new Insets(30));

        int total = concessionaria.getVeiculos().size();

        int disponiveis = 0;
        int vendidos = 0;

        double faturamento = 0;

        for (Veiculo v : concessionaria.getVeiculos()) {

            if (v.isVendido()) {
                vendidos++;
            } else {
                disponiveis++;
            }
        }

        for (Venda venda : concessionaria.getVendas()) {

            faturamento += venda.getValorFinal();
        }

        NumberFormat moeda =
                NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("pt-BR")
                );

        Label titulo = new Label("Visão geral");
        titulo.getStyleClass().add("titulo");

        Label subtitulo = new Label(
                "Gerencie sua concessionária"
        );

        HBox linha1 = new HBox(20);

        linha1.getChildren().addAll(
                criarCard("Veículos cadastrados", "" + total),
                criarCard("Disponíveis", "" + disponiveis)
        );

        HBox linha2 = new HBox(20);

        linha2.getChildren().addAll(
                criarCard("Veículos vendidos", "" + vendidos),
                criarCard("Faturamento", moeda.format(faturamento))
        );

        getChildren().addAll(
                titulo, subtitulo, linha1, linha2
        );
    }
    //definindo o objeto card
    private VBox criarCard(String texto, String valor) {

        Label nome = new Label(texto);

        Label numero = new Label(valor);
        numero.getStyleClass().add("numero-card");

        VBox card = new VBox(12, nome, numero);

        card.setPrefWidth(350);
        card.setPadding(new Insets(25));
        card.getStyleClass().add("card");

        HBox.setHgrow(
                card,
                javafx.scene.layout.Priority.ALWAYS
        );

        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }
}