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

    private Concessionaria concessionaria =
            new Concessionaria("POO Veículos");

    private BorderPane raiz = new BorderPane();

    //Abrindo a janela
    @Override
    public void start(Stage janela) {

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
        janela.setTitle("POO Veículos");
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

        Label logo = new Label("POO AUTO");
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
                mostrarPagina("Estoque de veículos"));

        carro.setOnAction(e ->
                mostrarPagina("Cadastrar carro"));

        moto.setOnAction(e ->
                mostrarPagina("Cadastrar moto"));

        cliente.setOnAction(e ->
                mostrarPagina("Cadastrar cliente"));

        vendedor.setOnAction(e ->
                mostrarPagina("Cadastrar vendedor"));

        venda.setOnAction(e ->
                mostrarPagina("Realizar venda"));

        historico.setOnAction(e ->
                mostrarPagina("Histórico de vendas"));

        relatorio.setOnAction(e ->
                mostrarPagina("Relatórios"));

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
    private void mostrarPagina(String texto) {

        Label titulo = new Label(texto);

        titulo.getStyleClass().add("titulo");

        VBox painel = new VBox(20, titulo);

        painel.setPadding(new Insets(30));

        raiz.setCenter(painel);
    }
    //mostrar o painel de controle
    private void mostrarDashboard() {

        TelaDashboard dashboard =
                new TelaDashboard(concessionaria);

        raiz.setCenter(dashboard);
    }
}