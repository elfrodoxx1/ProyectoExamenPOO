package cl.duoc.maquinaria;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la ventana principal de TecnoFix.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/tecnofix-view.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());
        stage.setTitle("TecnoFix — Gestión de reparaciones");
        stage.setScene(scene);
        stage.show();
    }
}
