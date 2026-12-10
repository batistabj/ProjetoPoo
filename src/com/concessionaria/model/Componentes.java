package com.concessionaria.model;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.property.ReadOnlyStringWrapper;
import java.util.function.Function;
import java.text.NumberFormat;
import java.util.Locale;

public class Componentes {

    public static void pagina(VBox tela, String titulo) {

        tela.setPadding(new Insets(30));
        tela.setSpacing(18);

        Label label = new Label(titulo);

        label.getStyleClass().add("titulo");
        tela.getChildren().add(label);
    }

    public static TextField campo(GridPane grade, String nome, int linha) {
        TextField campo = new TextField();

        campo.setPromptText(nome);
        grade.add(new Label(nome), 0, linha);
        grade.add(campo, 1, linha);

        GridPane.setHgrow(campo, Priority.ALWAYS);

        return campo;
    }
    public static GridPane grade() {
        GridPane g = new GridPane();

        g.setHgap(20);
        g.setVgap(12);
        g.setPadding(new Insets(20));
        g.getStyleClass().add("card");

        return g;
    }

    public static Button botao(String texto) {
        Button b = new Button(texto);

        b.getStyleClass().add("botao-principal");

        return b;
    }

    public static String texto(TextField c) {
        String t = c.getText().trim();

        if(t.isEmpty()) throw new IllegalArgumentException("Preencha todos os campos.");

        return t;
    }

    public static int inteiro(TextField c) {
        int n = Integer.parseInt(texto(c));

        if(n <= 0) throw new IllegalArgumentException("Informe números inteiros positivos.");

        return n;
    }

    public static double decimal(TextField c) {
        double n = Double.parseDouble(texto(c).replace(',', '.'));

        if(!Double.isFinite(n) || n <= 0) throw new IllegalArgumentException("Informe um valor positivo.");

        return n;
    }

    public static String moeda(double n) {

        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(n); }

    public static void aviso(String msg) {

        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait(); }

    public static void erro(Exception ex) {
        new Alert(Alert.AlertType.ERROR,
                ex instanceof NumberFormatException ? "Digite valores numéricos válidos." :
                        ex.getMessage()).showAndWait(); }

    public static <T> void coluna(TableView<T> tabela, String nome, Function<T,String> funcao) {
        TableColumn<T,String> c = new TableColumn<>(nome);

        c.setCellValueFactory(d -> new ReadOnlyStringWrapper(funcao.apply(d.getValue())));

        tabela.getColumns().add(c);
    }

    public static <T> TableView<T> tabela() {
        TableView<T> t = new TableView<>();

        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label("Nenhum registro encontrado"));

        VBox.setVgrow(t, Priority.ALWAYS);

        return t;
    }
    public static boolean confirmar(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        a.setTitle("Confirmar exclusão");
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
