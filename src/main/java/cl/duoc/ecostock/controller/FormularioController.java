package cl.duoc.ecostock.controller;

import cl.duoc.ecostock.dao.PersistenciaException;
import cl.duoc.ecostock.model.AlimentoRescatado;
import cl.duoc.ecostock.model.LocalConcesion;
import cl.duoc.ecostock.model.PlatoPreparado;
import cl.duoc.ecostock.model.ProductoEnvasado;
import cl.duoc.ecostock.repository.EcoStockRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador de la vista secundaria: registra un lote nuevo o edita uno existente.
 */
public class FormularioController {

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtHoras;

    @FXML private ComboBox<LocalConcesion> cbLocal;
    @FXML private CheckBox chkNuevoLocal;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreLocal;
    @FXML private TextField txtPabellon;
    @FXML private TextField txtCorreo;

    @FXML private ComboBox<String> cbDieta;
    @FXML private CheckBox chkCalentado;
    @FXML private ComboBox<String> cbCategoria;
    @FXML private TextField txtDias;

    @FXML private Button btnGuardar;
    @FXML private Label lblMensaje;

    private EcoStockRepository repositorio;
    private AlimentoRescatado loteEnEdicion;
    private boolean guardado;
    private String mensajeResultado;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(PlatoPreparado.TIPO, ProductoEnvasado.TIPO));
        cbDieta.setItems(FXCollections.observableArrayList(PlatoPreparado.DIETAS));
        cbCategoria.setItems(FXCollections.observableArrayList(ProductoEnvasado.CATEGORIAS));

        // RF6: al elegir el tipo, solo quedan habilitados los datos propios de ese tipo.
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        chkNuevoLocal.selectedProperty().addListener((obs, anterior, actual) -> actualizarCamposLocal());

        actualizarCamposPorTipo();
        actualizarCamposLocal();
    }

    // Lo llama MainController al abrir la ventana: recibe el repositorio y, si se edita, el lote.
    public void iniciar(EcoStockRepository repositorio, AlimentoRescatado lote) {
        this.repositorio = repositorio;
        this.loteEnEdicion = lote;
        cbLocal.setItems(repositorio.getLocales());
        if (lote != null) {
            cargarLote(lote);
        }
    }

    // RF4: el formulario se abre con los datos cargados y el código no es editable.
    private void cargarLote(AlimentoRescatado lote) {
        cbTipo.setValue(lote.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(lote.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(lote.getNombre());
        txtPrecio.setText(String.valueOf(lote.getPrecioBase()));
        txtCantidad.setText(String.valueOf(lote.getCantidad()));
        txtHoras.setText(String.valueOf(lote.getHorasRestantes()));
        for (LocalConcesion local : repositorio.getLocales()) {
            if (local.getId() == lote.getLocal().getId()) {
                cbLocal.setValue(local);
            }
        }
        if (lote instanceof PlatoPreparado plato) {
            cbDieta.setValue(plato.getTipoDieta());
            chkCalentado.setSelected(plato.isRequiereCalentado());
        } else if (lote instanceof ProductoEnvasado envasado) {
            cbCategoria.setValue(envasado.getCategoria());
            txtDias.setText(String.valueOf(envasado.getDiasMargen()));
        }
        btnGuardar.setText("Guardar cambios");
    }

    @FXML
    private void onGuardar() {
        try {
            LocalConcesion local = obtenerLocal();
            AlimentoRescatado lote = crearLoteDesdeFormulario(local);

            if (loteEnEdicion == null) {
                registrarLocalSiEsNuevo(local);
                repositorio.registrarLote(lote);
                mensajeResultado = "Lote " + lote.getCodigo() + " registrado correctamente.";
            } else {
                lote.setId(loteEnEdicion.getId());
                lote.setEstado(loteEnEdicion.getEstado());
                registrarLocalSiEsNuevo(local);
                repositorio.actualizarLote(lote);
                mensajeResultado = "Lote " + lote.getCodigo() + " actualizado correctamente.";
            }
            guardado = true;
            cerrarVentana();
        } catch (IllegalArgumentException | PersistenciaException e) {
            // IE 2.6.2: se rechaza el dato con un mensaje y el formulario queda como estaba.
            mostrarError(e.getMessage());
        }
    }

    // Si se marcó "Registrar local nuevo", lo guarda y lo deja seleccionado en la lista (RF1).
    private void registrarLocalSiEsNuevo(LocalConcesion local) throws PersistenciaException {
        if (chkNuevoLocal.isSelected()) {
            repositorio.registrarLocal(local);
            chkNuevoLocal.setSelected(false);
            cbLocal.setValue(local);
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private LocalConcesion obtenerLocal() {
        if (chkNuevoLocal.isSelected()) {
            int pabellon = leerEntero(txtPabellon.getText(), "El pabellón debe ser un número entero.");
            return new LocalConcesion(txtRut.getText(), txtNombreLocal.getText(), pabellon, txtCorreo.getText());
        }
        if (cbLocal.getValue() == null) {
            throw new IllegalArgumentException("Selecciona el local o marca \"Registrar local nuevo\".");
        }
        return cbLocal.getValue();
    }

    private AlimentoRescatado crearLoteDesdeFormulario(LocalConcesion local) {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de lote.");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        int precio = leerEntero(txtPrecio.getText(), "El precio base debe ser un número entero.");
        int cantidad = leerEntero(txtCantidad.getText(), "La cantidad debe ser un número entero.");
        int horas = leerEntero(txtHoras.getText(), "Las horas restantes deben ser un número entero.");

        if (PlatoPreparado.TIPO.equals(tipo)) {
            return new PlatoPreparado(codigo, nombre, precio, cantidad, horas, local,
                    cbDieta.getValue(), chkCalentado.isSelected());
        }
        int dias = leerEntero(txtDias.getText(), "Los días de margen deben ser un número entero.");
        return new ProductoEnvasado(codigo, nombre, precio, cantidad, horas, local,
                cbCategoria.getValue(), dias);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esPlato = PlatoPreparado.TIPO.equals(cbTipo.getValue());
        boolean esEnvasado = ProductoEnvasado.TIPO.equals(cbTipo.getValue());
        cbDieta.setDisable(!esPlato);
        chkCalentado.setDisable(!esPlato);
        cbCategoria.setDisable(!esEnvasado);
        txtDias.setDisable(!esEnvasado);
    }

    private void actualizarCamposLocal() {
        boolean nuevo = chkNuevoLocal.isSelected();
        cbLocal.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtNombreLocal.setDisable(!nuevo);
        txtPabellon.setDisable(!nuevo);
        txtCorreo.setDisable(!nuevo);
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) btnGuardar.getScene().getWindow();
        ventana.close();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().removeAll("mensaje-error");
        lblMensaje.getStyleClass().add("mensaje-error");
        lblMensaje.setText(mensaje);
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }
}
