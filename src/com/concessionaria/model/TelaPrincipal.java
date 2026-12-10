package com.concessionaria.model;
//imports interface
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;

public class TelaPrincipal extends Application {

    private Concessionaria concessionaria;

    private BorderPane raiz = new BorderPane();

    //Abrindo a janela
    @Override
    public void start(Stage janela) {

        try {
            concessionaria = new Concessionaria("POO Veículos");
        } catch (IllegalArgumentException ex) {
            Componentes.erro(ex);
            javafx.application.Platform.exit();
            return;
        }
        VBox menu = criarMenu();

        raiz.setLeft(menu);

        mostrarDashboard();

        Scene cena = new Scene(raiz, 1200, 750);
        //linkando o css para definir estilo
        cena.getStylesheets().add(
                getClass().getResource("/estilo.css")
                        .toExternalForm()
        );
        //definições da janela
        janela.setTitle("Sistema de concessionaria");
        janela.setMinWidth(900);
        janela.setMinHeight(600);
        janela.setScene(cena);
        janela.show();
    }

    //criando o menu
    private VBox criarMenu() {

        VBox menu = new VBox(10);

        menu.setPadding(new Insets(20));
        menu.setPrefWidth(230);
        menu.getStyleClass().add("menu-lateral");

        Label logo = new Label("Concessionaria");
        logo.getStyleClass().add("logo");
        //botões da tela principal
        Button inicio = criarBotao("Visão geral");
        Button estoque = criarBotao("Estoque");
        Button carro = criarBotao("Cadastrar carro");
        Button moto = criarBotao("Cadastrar moto");
        Button cliente = criarBotao("Clientes");
        Button vendedor = criarBotao("Vendedores");
        Button venda = criarBotao("Realizar venda");
        Button historico = criarBotao("Histórico");
        Button relatorio = criarBotao("Relatórios");

        //definindo as ações dos botões
        inicio.setOnAction(e -> mostrarDashboard());

        estoque.setOnAction(e ->
                mostrarTela(new TelaEstoque(concessionaria)));

        carro.setOnAction(e ->
                mostrarTela(new TelaCadastroVeiculo(concessionaria, true)));

        moto.setOnAction(e ->
                mostrarTela(new TelaCadastroVeiculo(concessionaria, false)));

        cliente.setOnAction(e ->
                mostrarTela(new TelaCadastroCliente(concessionaria)));

        vendedor.setOnAction(e ->
                mostrarTela(new TelaCadastroVendedor(concessionaria)));

        venda.setOnAction(e ->
                mostrarTela(new TelaVenda(concessionaria)));

        historico.setOnAction(e ->
                mostrarTela(new TelaHistorico(concessionaria)));

        relatorio.setOnAction(e ->
                RelatorioSwing.abrir(concessionaria));

        menu.getChildren().addAll(
                logo, inicio, estoque, carro, moto,
                cliente, vendedor, venda,
                historico, relatorio
        );

        return menu;
    }

    private Button criarBotao(String texto) {

        Button botao = new Button(texto);

        botao.setMaxWidth(Double.MAX_VALUE);
        botao.getStyleClass().add("botao-menu");

        return botao;
    }
    //mostrar a pagina
    private void mostrarTela(VBox painel) {
        javafx.scene.control.ScrollPane scroll = new javafx.scene.control.ScrollPane(painel);
        scroll.setFitToWidth(true); scroll.setFitToHeight(true);
        raiz.setCenter(scroll);
    }
    //mostrar o painel de controle
    private void mostrarDashboard() {

        TelaDashboard dashboard =
                new TelaDashboard(concessionaria);

        raiz.setCenter(dashboard);
    }
}