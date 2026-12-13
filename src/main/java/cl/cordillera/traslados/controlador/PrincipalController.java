package cl.cordillera.traslados.controlador;

import cl.cordillera.traslados.App;
import cl.cordillera.traslados.excepciones.AccesoDatosException;
import cl.cordillera.traslados.modelo.Asegurable;
import cl.cordillera.traslados.modelo.Servicio;
import cl.cordillera.traslados.modelo.TipoServicio;
import cl.cordillera.traslados.repositorio.ServicioRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la vista principal: tabla, búsqueda, filtro por tipo y CRUD.
 */
public class PrincipalController {

    private static final String TODOS = "Todos";
    private static final NumberFormat PESOS = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private TableView<Servicio> tablaServicios;
    @FXML private TableColumn<Servicio, String> colCodigo;
    @FXML private TableColumn<Servicio, String> colTipo;
    @FXML private TableColumn<Servicio, String> colCliente;
    @FXML private TableColumn<Servicio, String> colFecha;
    @FXML private TableColumn<Servicio, String> colRuta;
    @FXML private TableColumn<Servicio, String> colDetalle;
    @FXML private TableColumn<Servicio, String> colSeguro;
    @FXML private TableColumn<Servicio, String> colEstado;
    @FXML private TableColumn<Servicio, Double> colCosto;
    @FXML private TableColumn<Servicio, String> colDescuento;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Label lblResumen;

    private ServicioRepository repositorio;

    /** Colección observable: cuando cambia, la tabla se actualiza sola. */
    private final ObservableList<Servicio> datos = FXCollections.observableArrayList();
    private FilteredList<Servicio> filtrados;

    /** Lo llama FXMLLoader al cargar la vista: estado inicial de los componentes. */
    @FXML
    private void initialize() {
        configurarColumnas();

        cbFiltroTipo.getItems().add(TODOS);
        for (TipoServicio tipo : TipoServicio.values()) {
            cbFiltroTipo.getItems().add(tipo.getNombre());
        }
        cbFiltroTipo.setValue(TODOS);

        // Filtrado en tiempo real: búsqueda (RF3) combinada con el filtro por tipo (I3)
        filtrados = new FilteredList<>(datos, s -> true);
        SortedList<Servicio> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaServicios.comparatorProperty());
        tablaServicios.setItems(ordenados);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());

        // Editar y eliminar solo se habilitan con una fila seleccionada
        btnEditar.disableProperty().bind(tablaServicios.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaServicios.getSelectionModel().selectedItemProperty().isNull());

        // Doble clic sobre una fila abre la edición
        tablaServicios.setRowFactory(tabla -> {
            TableRow<Servicio> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !fila.isEmpty()) {
                    abrirFormulario(fila.getItem());
                }
            });
            return fila;
        });

        tablaServicios.setPlaceholder(new Label("No hay servicios que coincidan con la búsqueda."));
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo().getNombre()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().format(FORMATO_FECHA)));
        colRuta.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getComunaOrigen() + " → "
                + c.getValue().getComunaDestino() + " (" + c.getValue().getDistanciaKm() + " km)"));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        // Interfaz Asegurable: solo los servicios que la implementan tienen monto asegurado
        colSeguro.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof Asegurable a ? formatearPesos(a.montoAsegurado()) : "—"));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getNombre()));
        colDescuento.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().tieneDescuento() ? "10 %" : "—"));

        // Polimorfismo: calcularCosto() ejecuta la regla de cada subtipo
        colCosto.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calcularCosto()));
        colCosto.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Double valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : formatearPesos(valor));
            }
        });
    }

    /** Recibe el Repository desde App (inyección) y carga los datos iniciales. */
    public void setRepositorio(ServicioRepository repositorio) {
        this.repositorio = repositorio;
        refrescar();
    }

    private void refrescar() {
        try {
            repositorio.cargar();
            mostrarDatos();
        } catch (AccesoDatosException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No fue posible conectarse a MySQL.\n" + e.getMessage()
                    + "\n\nRevise que el servidor esté encendido y que exista la base traslados_cordillera.");
        }
    }

    private void mostrarDatos() {
        datos.setAll(repositorio.getServicios());
        actualizarResumen();
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText();
        TipoServicio tipo = obtenerTipoFiltro();
        filtrados.setPredicate(servicio -> servicio.coincideCon(texto, tipo));
        actualizarResumen();
    }

    /** Convierte la opción del selector en un TipoServicio; "Todos" equivale a null. */
    private TipoServicio obtenerTipoFiltro() {
        String valor = cbFiltroTipo.getValue();
        for (TipoServicio tipo : TipoServicio.values()) {
            if (tipo.getNombre().equals(valor)) {
                return tipo;
            }
        }
        return null;
    }

    private void actualizarResumen() {
        lblResumen.setText("Mostrando " + filtrados.size() + " de " + datos.size() + " servicios");
    }

    @FXML
    private void nuevoServicio() {
        abrirFormulario(null);
    }

    @FXML
    private void editarServicio() {
        Servicio seleccionado = tablaServicios.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    private void eliminarServicio() {
        Servicio seleccionado = tablaServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el servicio " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText(seleccionado.getTipo().getNombre() + " de " + seleccionado.getCliente().getNombre()
                + ".\nEsta acción no se puede deshacer.");
        aplicarEstilos(confirmacion);

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminar(seleccionado);
                mostrarDatos();
            } catch (AccesoDatosException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    /**
     * Abre el formulario en una ventana modal. Se le pasa el Repository y el
     * servicio a editar (null si es nuevo). Al cerrarse, si se guardó, se refresca la tabla.
     */
    private void abrirFormulario(Servicio servicio) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("vistas/formulario.fxml"));
            Parent raiz = loader.load();
            FormularioController formulario = loader.getController();
            formulario.setDatos(repositorio, servicio);

            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(App.class.getResource(App.ESTILOS).toExternalForm());

            Stage ventana = new Stage();
            ventana.setTitle(servicio == null ? "Nuevo servicio" : "Editar servicio " + servicio.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaServicios.getScene().getWindow());
            ventana.setScene(escena);
            ventana.setResizable(false);
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                mostrarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    static String formatearPesos(double valor) {
        return PESOS.format(Math.round(valor));
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        aplicarEstilos(alerta);
        alerta.showAndWait();
    }

    static void aplicarEstilos(Alert alerta) {
        alerta.getDialogPane().getStylesheets().add(App.class.getResource(App.ESTILOS).toExternalForm());
    }
}
