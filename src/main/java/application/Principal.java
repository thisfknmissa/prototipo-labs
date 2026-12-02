package application;

import application.Controlador.CPrincipal;
import application.Controlador.CVista;
import application.Modelo.MDatos;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

/**
 * Punto de entrada MVC (JavaFX): carga Vista.fxml, instancia MDatos y conecta CPrincipal.
 */
public class Principal {

    public static class AppFX extends Application {
        private MDatos datos;

        @Override
        public void start(Stage stage) throws Exception {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/Vista/Vista.fxml"));
            Parent root = loader.load();

            CVista vista = loader.getController();
            datos = new MDatos();
            new CPrincipal(vista, datos, stage);

            Scene scene = new Scene(root, 1280, 800);
            scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
                if (e.getCode() == KeyCode.F11) {
                    stage.setFullScreen(!stage.isFullScreen());
                    e.consume();
                }
            });

            stage.setTitle("Apartado de espacios y laboratorios — Facultad de Ingeniería");
            stage.setScene(scene);
            stage.setMinWidth(1020);
            stage.setMinHeight(680);
            stage.setMaximized(true);
            stage.setFullScreenExitHint("Presione F11 o Esc para salir de pantalla completa");
            stage.show();
        }

        @Override
        public void stop() {
            if (datos != null) {
                datos.cerrar();
            }
        }
    }

    public static void main(String[] args) {
        Application.launch(AppFX.class, args);
    }
}
