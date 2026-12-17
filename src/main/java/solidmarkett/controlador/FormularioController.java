package solidmarkett.controlador;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import solidmarkett.App;
import solidmarkett.datos.ClienteDAO;
import solidmarkett.datos.PedidoDAO;
import solidmarkett.modelo.Cliente;
import solidmarkett.modelo.Pedido;
import solidmarkett.modelo.Personalizadas;
import solidmarkett.modelo.Running;
import solidmarkett.modelo.Urbanas;
import solidmarkett.validacion.ValidacionException;
import solidmarkett.validacion.Validador;

public class FormularioController {

    private static final String SI = "Sí";
    private static final String NO = "No";

    @FXML private TextField campoCodigo;
    @FXML private ComboBox<Cliente> comboCliente;
    @FXML private DatePicker campoFecha;
    @FXML private ComboBox<Pedido.Estado> comboEstado;
    @FXML private ComboBox<Pedido.Tipo> comboTipo;
    @FXML private TextField campoPares;
    @FXML private ComboBox<String> comboDiseno;
    @FXML private ComboBox<Running.Amortiguacion> comboAmortiguacion;
    @FXML private ComboBox<Urbanas.Modelo> comboModelo;
    @FXML private Label mensajeError;

    private Pedido original;

    @FXML
    private void initialize() {
        comboEstado.getItems().setAll(Pedido.Estado.values());
        comboTipo.getItems().setAll(Pedido.Tipo.values());
        comboDiseno.getItems().setAll(SI, NO);
        comboAmortiguacion.getItems().setAll(Running.Amortiguacion.values());
        comboModelo.getItems().setAll(Urbanas.Modelo.values());
        campoPares.disableProperty().bind(comboTipo.valueProperty().isNull());
        comboDiseno.disableProperty().bind(comboTipo.valueProperty().isNotEqualTo(Pedido.Tipo.PERSONALIZADAS));
        comboAmortiguacion.disableProperty().bind(comboTipo.valueProperty().isNotEqualTo(Pedido.Tipo.RUNNING));
        comboModelo.disableProperty().bind(comboTipo.valueProperty().isNotEqualTo(Pedido.Tipo.URBANAS));
    }

    public void preparar(Pedido pedido) throws SQLException {
        comboCliente.getItems().setAll(ClienteDAO.listar());
        original = pedido;
        if (pedido == null) {
            campoFecha.setValue(Validador.fechaMinima());
            comboDiseno.setValue(NO);
            comboEstado.setValue(Pedido.Estado.RECIBIDO);
            comboEstado.setDisable(true);
        } else {
            cargar(pedido);
        }
    }

    private void cargar(Pedido pedido) {
        campoCodigo.setText(pedido.getCodigo());
        campoCodigo.setEditable(false);
        comboCliente.setValue(pedido.getCliente());
        campoFecha.setValue(pedido.getFechaEntrega());
        comboEstado.setValue(pedido.getEstado());
        comboTipo.setValue(pedido.getTipo());
        comboTipo.setDisable(true);
        campoPares.setText(String.valueOf(pedido.getPares()));
        switch (pedido) {
            case Personalizadas p -> comboDiseno.setValue(p.isConDiseno() ? SI : NO);
            case Running r -> comboAmortiguacion.setValue(r.getAmortiguacion());
            case Urbanas u -> comboModelo.setValue(u.getModelo());
        }
    }

    @FXML
    private void guardar() {
        try {
            Pedido pedido = construirPedido();
            if (original == null && PedidoDAO.existe(pedido.getCodigo())) {
                throw new ValidacionException("Ya existe un pedido con el código " + pedido.getCodigo()
                        + ". Usa otro código.");
            }
            PedidoDAO.guardar(pedido);
            cerrar();
        } catch (SQLException | RuntimeException e) {
            mensajeError.setText(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    @FXML
    private void nuevoCliente() {
        try {
            FXMLLoader cargador = App.cargador("NuevoCliente.fxml");
            Parent raiz = cargador.load();
            App.ventanaModal("Nuevo cliente", raiz, campoCodigo.getScene().getWindow()).showAndWait();
            Cliente creado = cargador.<NuevoClienteController>getController().getCliente();
            if (creado != null) {
                comboCliente.getItems().setAll(ClienteDAO.listar());
                comboCliente.setValue(creado);
            }
        } catch (IOException | SQLException | RuntimeException e) {
            mensajeError.setText(e.getMessage());
        }
    }

    private Pedido construirPedido() {
        Cliente cliente = Validador.obligatorio(comboCliente.getValue(), "Elige un cliente o crea uno nuevo.");
        Pedido.Tipo tipo = Validador.obligatorio(comboTipo.getValue(), "Elige el tipo de zapatillas.");
        Pedido.Estado estado = Validador.obligatorio(comboEstado.getValue(), "Elige el estado del pedido.");
        String codigo = original == null ? Validador.codigo(campoCodigo.getText()) : original.getCodigo();
        LocalDate fecha = validarFecha();
        int pares = Validador.pares(campoPares.getText());
        return switch (tipo) {
            case PERSONALIZADAS -> new Personalizadas(codigo, cliente, fecha, estado, pares,
                    SI.equals(comboDiseno.getValue()));
            case RUNNING -> new Running(codigo, cliente, fecha, estado, pares,
                    Validador.obligatorio(comboAmortiguacion.getValue(), "Elige el nivel de amortiguación."));
            case URBANAS -> new Urbanas(codigo, cliente, fecha, estado, pares,
                    Validador.obligatorio(comboModelo.getValue(), "Elige el modelo urbano."));
        };
    }

    private LocalDate validarFecha() {
        LocalDate fecha = Validador.obligatorio(campoFecha.getValue(), "Elige la fecha de entrega.");
        boolean sinCambios = original != null && fecha.equals(original.getFechaEntrega());
        return sinCambios ? fecha : Validador.fechaEntrega(fecha);
    }

    private void cerrar() {
        campoCodigo.getScene().getWindow().hide();
    }
}
