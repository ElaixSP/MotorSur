package cl.duoc.motorsur;

import cl.duoc.motorsur.controller.MainController;
import cl.duoc.motorsur.dao.PropietarioDAOImpl;
import cl.duoc.motorsur.dao.VehiculoDAOImpl;
import cl.duoc.motorsur.repository.MotorSurRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la ventana principal definida en main-view.fxml.
 */
public class App extends Application {

    public static String hojaEstilos() {
        return App.class.getResource("css/motorsur.css").toExternalForm();
    }

    @Override
    public void start(Stage stage) throws Exception {
        MotorSurRepository repositorio = new MotorSurRepository(new VehiculoDAOImpl(), new PropietarioDAOImpl());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(hojaEstilos());

        MainController controlador = loader.getController();
        controlador.iniciar(repositorio);

        stage.setTitle("Taller Mecánico MotorSur");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
