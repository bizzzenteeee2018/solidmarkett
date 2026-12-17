package solidmarkett.controlador;

import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import solidmarkett.datos.ClienteDAO;
import solidmarkett.modelo.Cliente;
import solidmarkett.validacion.Validador;

public class NuevoClienteController {

    @FXML private TextField campoNombre;
    @FXML private TextField campoTelefono;
    @FXML private Label mensajeError;

    private Cliente cliente;

    public Cliente getCliente() {
        return cliente;
    }

    @FXML
    private void guardar() {
        try {
            cliente = ClienteDAO.insertar(Validador.nombre(campoNombre.getText()),
                    Validador.telefono(campoTelefono.getText()));
            cerrar();
        } catch (SQLException | RuntimeException e) {
            mensajeError.setText(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        campoNombre.getScene().getWindow().hide();
    }
}
