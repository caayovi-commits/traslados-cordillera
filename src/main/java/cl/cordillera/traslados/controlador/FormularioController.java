package cl.cordillera.traslados.controlador;

import cl.cordillera.traslados.excepciones.AccesoDatosException;
import cl.cordillera.traslados.excepciones.ValidacionException;
import cl.cordillera.traslados.modelo.Cliente;
import cl.cordillera.traslados.modelo.EstadoServicio;
import cl.cordillera.traslados.modelo.Flete;
import cl.cordillera.traslados.modelo.MudanzaResidencial;
import cl.cordillera.traslados.modelo.ObjetoEspecial;
import cl.cordillera.traslados.modelo.Servicio;
import cl.cordillera.traslados.modelo.TipoServicio;
import cl.cordillera.traslados.modelo.Validador;
import cl.cordillera.traslados.repositorio.ServicioRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.time.LocalDate;

/**
 * Controlador del formulario (vista secundaria) para registrar o editar un servicio.
 */
public class FormularioController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<TipoServicio> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<EstadoServicio> cbEstado;

    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private Pane panelNuevoCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    @FXML private DatePicker dpFecha;
    @FXML private TextField txtComunaOrigen;
    @FXML private TextField txtComunaDestino;
    @FXML private TextField txtDistancia;

    @FXML private Pane panelMudanza;
    @FXML private TextField txtAmbientes;
    @FXML private CheckBox chkEmbalaje;

    @FXML private Pane panelFlete;
    @FXML private TextField txtPeso;
    @FXML private TextField txtAyudantes;

    @FXML private Pane panelObjeto;
    @FXML private ComboBox<String> cbObjeto;
    @FXML private TextField txtPisos;

    private ServicioRepository repositorio;
    /** Servicio que se está editando; null cuando es un registro nuevo. */
    private Servicio servicioEditado;
    private boolean guardado = false;

    @FXML
    private void initialize() {
        cbTipo.getItems().setAll(TipoServicio.values());
        cbEstado.getItems().setAll(EstadoServicio.values());
        cbObjeto.getItems().setAll(ObjetoEspecial.TIPOS_OBJETO);
        dpFecha.setValue(LocalDate.now());

        // RF6: al elegir el tipo solo se habilitan sus datos propios
        cbTipo.valueProperty().addListener((obs, anterior, nuevo) -> habilitarDatosDelTipo(nuevo));
        habilitarDatosDelTipo(null);

        // Cliente: elegir uno registrado o registrar uno nuevo en este momento (RF1)
        chkNuevoCliente.selectedProperty().addListener((obs, anterior, nuevo) -> alternarNuevoCliente(nuevo));
        alternarNuevoCliente(false);
    }

    private void habilitarDatosDelTipo(TipoServicio tipo) {
        panelMudanza.setDisable(tipo != TipoServicio.MUDANZA_RESIDENCIAL);
        panelFlete.setDisable(tipo != TipoServicio.FLETE);
        panelObjeto.setDisable(tipo != TipoServicio.OBJETO_ESPECIAL);
        if (tipo != null && servicioEditado == null) {
            txtCodigo.setPromptText("TC-" + tipo.getPrefijo() + "0001");
        }
    }

    private void alternarNuevoCliente(boolean nuevo) {
        panelNuevoCliente.setDisable(!nuevo);
        cbCliente.setDisable(nuevo);
    }

    /**
     * Recibe los datos desde el controlador principal.
     * @param servicio servicio a editar, o null para registrar uno nuevo
     */
    public void setDatos(ServicioRepository repositorio, Servicio servicio) {
        this.repositorio = repositorio;
        this.servicioEditado = servicio;
        cbCliente.getItems().setAll(repositorio.getClientes());

        if (servicio == null) {
            lblTitulo.setText("Registrar servicio");
            // C6: todo servicio nuevo se registra en el primer estado
            cbEstado.setValue(EstadoServicio.inicial());
            cbEstado.setDisable(true);
        } else {
            lblTitulo.setText("Editar servicio " + servicio.getCodigo());
            cargarServicio(servicio);
        }
    }

    /** RF4: el formulario se abre con los datos cargados; código y tipo no se editan. */
    private void cargarServicio(Servicio s) {
        cbTipo.setValue(s.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(s.getCodigo());
        txtCodigo.setEditable(false);
        txtCodigo.getStyleClass().add("no-editable");
        cbEstado.setValue(s.getEstado());
        cbCliente.setValue(s.getCliente());
        dpFecha.setValue(s.getFecha());
        txtComunaOrigen.setText(s.getComunaOrigen());
        txtComunaDestino.setText(s.getComunaDestino());
        txtDistancia.setText(String.valueOf(s.getDistanciaKm()));

        if (s instanceof MudanzaResidencial m) {
            txtAmbientes.setText(String.valueOf(m.getAmbientes()));
            chkEmbalaje.setSelected(m.isEmbalajeIncluido());
        } else if (s instanceof Flete f) {
            txtPeso.setText(String.valueOf(f.getPesoKg()));
            txtAyudantes.setText(String.valueOf(f.getAyudantes()));
        } else if (s instanceof ObjetoEspecial o) {
            cbObjeto.setValue(o.getTipoObjeto());
            txtPisos.setText(String.valueOf(o.getPisosEscalera()));
        }
    }

    @FXML
    private void guardar() {
        try {
            Servicio servicio = construirServicio();
            if (servicioEditado == null) {
                repositorio.registrar(servicio);
            } else {
                repositorio.actualizar(servicio);
            }
            guardado = true;
            cerrar();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Revise los datos", e.getMessage());
        } catch (AccesoDatosException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    /** Crea el objeto del subtipo elegido. Los constructores validan cada dato. */
    private Servicio construirServicio() throws ValidacionException {
        TipoServicio tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Debe seleccionar el tipo de servicio.");
        }
        String codigo = txtCodigo.getText();
        Cliente cliente = obtenerCliente();
        LocalDate fecha = dpFecha.getValue();
        String origen = txtComunaOrigen.getText();
        String destino = txtComunaDestino.getText();
        int distancia = Validador.entero(txtDistancia.getText(), "Distancia (km)");
        EstadoServicio estado = cbEstado.getValue();

        return switch (tipo) {
            case MUDANZA_RESIDENCIAL -> new MudanzaResidencial(codigo, cliente, fecha, origen, destino, distancia,
                    estado, Validador.entero(txtAmbientes.getText(), "Ambientes"), chkEmbalaje.isSelected());
            case FLETE -> new Flete(codigo, cliente, fecha, origen, destino, distancia, estado,
                    Validador.entero(txtPeso.getText(), "Peso (kg)"),
                    Validador.entero(txtAyudantes.getText(), "Ayudantes"));
            case OBJETO_ESPECIAL -> new ObjetoEspecial(codigo, cliente, fecha, origen, destino, distancia, estado,
                    cbObjeto.getValue(), Validador.entero(txtPisos.getText(), "Pisos por escalera"));
        };
    }

    private Cliente obtenerCliente() throws ValidacionException {
        if (chkNuevoCliente.isSelected()) {
            Cliente nuevo = new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
            if (repositorio.existeCliente(nuevo.getRut())) {
                throw new ValidacionException("El cliente con RUT " + nuevo.getRut()
                        + " ya está registrado. Desmarque \"Cliente nuevo\" y selecciónelo de la lista.");
            }
            return nuevo;
        }
        if (cbCliente.getValue() == null) {
            throw new ValidacionException("Debe seleccionar un cliente o marcar \"Cliente nuevo\" para registrarlo.");
        }
        return cbCliente.getValue();
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }

    /** El controlador principal consulta esto para saber si debe refrescar la tabla. */
    public boolean isGuardado() {
        return guardado;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.initOwner(txtCodigo.getScene().getWindow());
        PrincipalController.aplicarEstilos(alerta);
        alerta.showAndWait();
    }
}
