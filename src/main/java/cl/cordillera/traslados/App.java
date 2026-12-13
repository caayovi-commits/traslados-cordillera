package cl.cordillera.traslados;

import cl.cordillera.traslados.controlador.PrincipalController;
import cl.cordillera.traslados.dao.ClienteDAOMySQL;
import cl.cordillera.traslados.dao.ServicioDAOMySQL;
import cl.cordillera.traslados.repositorio.ServicioRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase de inicio de JavaFX: arma las capas y muestra la vista principal.
 */
public class App extends Application {

    /** Hoja de estilos propia de la aplicación (RF7), usada por todas las vistas. */
    public static final String ESTILOS = "/cl/cordillera/traslados/css/estilos.css";

    @Override
    public void start(Stage stage) throws IOException {
        // Se inyectan las implementaciones MySQL en el Repository
        ServicioRepository repositorio = new ServicioRepository(new ServicioDAOMySQL(), new ClienteDAOMySQL());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("vistas/principal.fxml"));
        Parent raiz = loader.load();
        PrincipalController controlador = loader.getController();
        controlador.setRepositorio(repositorio);

        Scene escena = new Scene(raiz, 1260, 650);
        escena.getStylesheets().add(App.class.getResource(ESTILOS).toExternalForm());

        stage.setTitle("Traslados Cordillera - Gestión de servicios");
        stage.setMinWidth(950);
        stage.setMinHeight(500);
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
