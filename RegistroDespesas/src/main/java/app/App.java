package app; // Mudando para 'package app;' se essa for sua estrutura raiz

import app.dao.JPAUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // CORREÇÃO ESSENCIAL:
        // 1. Removida a subpasta 'view'
        // 2. Corrigido o nome do arquivo para 'DespesasView.fxml' (conforme sua estrutura)
        Parent root = FXMLLoader.load(getClass().getResource("/app/DespesasView.fxml"));

        Scene scene = new Scene(root);
        stage.setTitle("Registro de Despesas");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * MÉTODO ESSENCIAL: Chamado quando o aplicativo é fechado.
     */
    @Override
    public void stop() {
        System.out.println("Encerrando aplicação e fechando a fábrica de entidades JPA...");
        // Garante que o recurso do Hibernate/JPA seja liberado
        JPAUtil.closeEntityManagerFactory();
    }

    public static void main(String[] args) {
        launch(args);
    }
}