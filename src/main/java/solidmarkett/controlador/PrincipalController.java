package solidmarkett.controlador;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import solidmarkett.App;
import solidmarkett.datos.PedidoDAO;
import solidmarkett.modelo.Pedido;
import solidmarkett.validacion.Validador;

public class PrincipalController {

    private static final String TODOS = "Todos";
    private static final NumberFormat FORMATO_PESOS = NumberFormat.getIntegerInstance(Locale.of("es", "CL"));

    @FXML private TextField campoBusqueda;
    @FXML private ComboBox<String> filtroTipo;
    @FXML private TableView<Pedido> tabla;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colEntrega;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, String> colValor;
    @FXML private Label indicadores;
    @FXML private Button botonEditar;
    @FXML private Button botonEliminar;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(f -> new SimpleStringProperty(f.getValue().getCodigo()));
        colTipo.setCellValueFactory(f -> new SimpleStringProperty(f.getValue().getTipo().toString()));
        colCliente.setCellValueFactory(f -> new SimpleStringProperty(f.getValue().getCliente().nombre()));
        colEntrega.setCellValueFactory(f -> new SimpleStringProperty(
                f.getValue().getFechaEntrega().format(Validador.FORMATO_FECHA)));
        colEstado.setCellValueFactory(f -> new SimpleStringProperty(f.getValue().getEstado().toString()));
        colValor.setCellValueFactory(f -> new SimpleStringProperty(pesos(f.getValue().calcularValor())));

        tabla.setRowFactory(vista -> new TableRow<>() {
            @Override
            protected void updateItem(Pedido pedido, boolean vacia) {
                super.updateItem(pedido, vacia);
                getStyleClass().removeIf(clase -> clase.startsWith("fila-"));
                if (pedido != null && !vacia) {
                    getStyleClass().add("fila-" + pedido.getEstado().name().toLowerCase(Locale.ROOT));
                }
            }
        });

        filtroTipo.getItems().add(TODOS);
        for (Pedido.Tipo tipo : Pedido.Tipo.values()) {
            filtroTipo.getItems().add(tipo.toString());
        }
        filtroTipo.setValue(TODOS);
        campoBusqueda.textProperty().addListener((obs, anterior, nuevo) -> refrescar());
        filtroTipo.valueProperty().addListener((obs, anterior, nuevo) -> refrescar());

        botonEditar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        botonEliminar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        tabla.setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2) {
                editarPedido();
            }
        });
        refrescar();
    }

    @FXML
    private void nuevoPedido() {
        abrirFormulario(null);
    }

    @FXML
    private void editarPedido() {
        Pedido seleccionado = seleccionado();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    private void eliminarPedido() {
        Pedido seleccionado = seleccionado();
        if (seleccionado == null || !pedirConfirmacion("¿Eliminar el pedido " + seleccionado.getCodigo()
                + "? Esta acción no se puede deshacer.")) {
            return;
        }
        try {
            PedidoDAO.eliminar(seleccionado.getCodigo());
            refrescar();
        } catch (SQLException | RuntimeException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirFormulario(Pedido pedido) {
        try {
            FXMLLoader cargador = App.cargador("Formulario.fxml");
            Parent raiz = cargador.load();
            cargador.<FormularioController>getController().preparar(pedido);
            String titulo = pedido == null ? "Nuevo pedido" : "Editar pedido " + pedido.getCodigo();
            App.ventanaModal(titulo, raiz, tabla.getScene().getWindow()).showAndWait();
            refrescar();
        } catch (IOException | SQLException | RuntimeException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void refrescar() {
        String codigoSeleccionado = Optional.ofNullable(seleccionado()).map(Pedido::getCodigo).orElse(null);
        try {
            List<Pedido> pedidos = PedidoDAO.buscar(campoBusqueda.getText(), tipoFiltrado());
            tabla.getItems().setAll(pedidos);
            tabla.getItems().stream()
                    .filter(pedido -> pedido.getCodigo().equals(codigoSeleccionado))
                    .findFirst()
                    .ifPresent(pedido -> tabla.getSelectionModel().select(pedido));
            mostrarIndicadores(pedidos);
        } catch (SQLException | RuntimeException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarIndicadores(List<Pedido> pedidos) {
        double total = pedidos.stream().mapToDouble(Pedido::calcularValor).sum();
        String cantidad = pedidos.size() == 1 ? "1 pedido" : pedidos.size() + " pedidos";
        indicadores.setText(cantidad + " · Valor total " + pesos(total));
    }

    private Pedido seleccionado() {
        return tabla.getSelectionModel().getSelectedItem();
    }

    private Pedido.Tipo tipoFiltrado() {
        String opcion = filtroTipo.getValue();
        return Arrays.stream(Pedido.Tipo.values())
                .filter(tipo -> tipo.toString().equals(opcion))
                .findFirst()
                .orElse(null);
    }

    private static String pesos(double valor) {
        return "$" + FORMATO_PESOS.format(Math.round(valor));
    }

    private static void mostrarError(String mensaje) {
        configurarAlerta(new Alert(Alert.AlertType.ERROR, mensaje), "Error").showAndWait();
    }

    private static boolean pedirConfirmacion(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.OK, ButtonType.CANCEL);
        return configurarAlerta(alerta, "Confirmar").showAndWait().filter(boton -> boton == ButtonType.OK).isPresent();
    }

    private static Alert configurarAlerta(Alert alerta, String titulo) {
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.getDialogPane().getStylesheets().add(App.estilo());
        return alerta;
    }
}
