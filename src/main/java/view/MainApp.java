package view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import utils.JPAUtil;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Carrega a tela principal
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/MainView.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 1000, 700);

            // Configurações da janela principal
            primaryStage.setTitle("Sistema Acadêmico - Centro Universitário Alfredo Nasser");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            primaryStage.show();

            // Fecha a conexão com o banco quando a aplicação é fechada.
            primaryStage.setOnCloseRequest(e -> {
                JPAUtil.close();
            });

        } catch (Exception e) {
            e.printStackTrace();
            utils.AlertaUtil.mostrarErro("Erro ao Iniciar", "Erro ao inicializar a aplicação: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}