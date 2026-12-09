package cl.duoc.ecostock.controller;

import cl.duoc.ecostock.App;
import cl.duoc.ecostock.dao.AlimentoRescatadoDAOImpl;
import cl.duoc.ecostock.dao.LocalConcesionDAOImpl;
import cl.duoc.ecostock.dao.PersistenciaException;
import cl.duoc.ecostock.model.AlimentoRescatado;
import cl.duoc.ecostock.repository.EcoStockRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la vista principal: tabla, búsqueda y botones.
 * Solo habla con el Repository; no contiene SQL ni datos de conexión.
 */
public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final EcoStockRepository repositorio =
            new EcoStockRepository(new AlimentoRescatadoDAOImpl(), new LocalConcesionDAOImpl());

    @FXML private TextField txtBuscar;
    @FXML private TableView<AlimentoRescatado> tabla;
    @FXML private TableColumn<AlimentoRescatado, String> colCodigo;
    @FXML private TableColumn<AlimentoRescatado, String> colTipo;
    @FXML private TableColumn<AlimentoRescatado, String> colNombre;
    @FXML private TableColumn<AlimentoRescatado, String> colLocal;
    @FXML private TableColumn<AlimentoRescatado, Integer> colCantidad;
    @FXML private TableColumn<AlimentoRescatado, String> colEstado;
    @FXML private TableColumn<AlimentoRescatado, String> colPrecio;
    @FXML private Label lblResumen;
    @FXML private Label lblMensaje;

    private FilteredList<AlimentoRescatado> lotesFiltrados;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colLocal.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLocal().getNombre()));
        colCantidad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidad()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecioFinal())));
        tabla.setPlaceholder(new Label("No hay lotes registrados."));

        // La tabla muestra una lista filtrada que "mira" la colección del repositorio,
        // así la búsqueda no reemplaza la fuente de datos original (IE 2.5.2).
        lotesFiltrados = new FilteredList<>(repositorio.getLotes(), lote -> true);
        tabla.setItems(lotesFiltrados);
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro(actual));

        cargarDatos();
    }

    private void cargarDatos() {
        try {
            repositorio.cargarDatos();
            actualizarResumen();
            mostrarInfo("Datos cargados desde la base de datos.");
        } catch (PersistenciaException e) {
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    // RF3: busca por código del lote o por nombre o RUT del local.
    private void aplicarFiltro(String texto) {
        String buscado = texto == null ? "" : texto.trim().toLowerCase();
        lotesFiltrados.setPredicate(lote -> {
            if (buscado.isEmpty()) {
                return true;
            }
            return lote.getCodigo().toLowerCase().contains(buscado)
                    || lote.getLocal().getNombre().toLowerCase().contains(buscado)
                    || lote.getLocal().getRut().toLowerCase().contains(buscado);
        });
        actualizarResumen();
    }

    @FXML
    private void onRegistrar() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        AlimentoRescatado seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un lote de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        AlimentoRescatado seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un lote de la tabla para eliminar.");
            return;
        }
        // RF5: confirmación antes de eliminar.
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Eliminar el lote " + seleccionado.getCodigo() + " (" + seleccionado.getNombre() + ")?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }
        try {
            repositorio.eliminarLote(seleccionado);
            actualizarResumen();
            mostrarExito("Lote " + seleccionado.getCodigo() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        AlimentoRescatado seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un lote de la tabla para cambiar su estado.");
            return;
        }
        String estadoAnterior = seleccionado.getEstado();
        try {
            seleccionado.avanzarEstado();
            repositorio.actualizarLote(seleccionado);
            tabla.refresh();
            mostrarExito("Lote " + seleccionado.getCodigo() + " pasó a " + seleccionado.getEstado() + ".");
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            seleccionado.setEstado(estadoAnterior);
            mostrarError(e.getMessage());
        }
    }

    // Abre la vista secundaria. Si lote es null se registra uno nuevo; si no, se edita (RF1 y RF4).
    private void abrirFormulario(AlimentoRescatado lote) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-view.fxml"));
            Scene escena = new Scene(loader.load());

            // Transferencia de datos entre controladores (IE 2.6.1).
            FormularioController formulario = loader.getController();
            formulario.iniciar(repositorio, lote);

            Stage ventana = new Stage();
            ventana.setTitle(lote == null ? "Registrar lote" : "Editar lote " + lote.getCodigo());
            ventana.setScene(escena);
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                tabla.refresh();
                actualizarResumen();
                mostrarExito(formulario.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario: " + e.getMessage());
        }
    }

    private void actualizarResumen() {
        lblResumen.setText("Lotes: " + lotesFiltrados.size()
                + "  |  Total en tabla: " + formatearPrecio(sumarFiltrados()));
    }

    private double sumarFiltrados() {
        double total = 0;
        for (AlimentoRescatado lote : lotesFiltrados) {
            total += lote.calcularPrecioFinal();
        }
        return total;
    }

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-info");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarMensaje(String mensaje, String claseCss) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-info", "mensaje-error");
        lblMensaje.getStyleClass().add(claseCss);
        lblMensaje.setText(mensaje);
    }
}
