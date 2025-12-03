package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        try {
            // Carrega o FXML
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/app/DespesasView.fxml"));
            Parent root = fxmlLoader.load();

            Scene scene = new Scene(root);

            stage.setTitle("Registro de Despesas Pessoais");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Falha ao carregar o FXML: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}