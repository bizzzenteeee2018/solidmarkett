package solidmarkett;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

public class App extends Application {

    @Override
    public void start(Stage ventana) throws IOException {
        ventana.setTitle("solidmarkett · Pedidos por encargo");
        ventana.setMinWidth(900);
        ventana.setMinHeight(560);
        ventana.setScene(escena(cargador("Principal.fxml").load()));
        ventana.setWidth(1000);
        ventana.setHeight(640);
        ventana.show();
    }

    public static FXMLLoader cargador(String vista) {
        return new FXMLLoader(App.class.getResource("/vistas/" + vista));
    }

    public static Stage ventanaModal(String titulo, Parent raiz, Window propietaria) {
        Stage ventana = new Stage();
        ventana.setTitle(titulo);
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.initOwner(propietaria);
        ventana.setScene(escena(raiz));
        return ventana;
    }

    public static Scene escena(Parent raiz) {
        Scene escena = new Scene(raiz);
        escena.getStylesheets().add(estilo());
        return escena;
    }

    public static String estilo() {
        return App.class.getResource("/estilos/estilo.css").toExternalForm();
    }
}
