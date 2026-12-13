package org.example.pescafisch.pescafisch.Controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import org.example.pescafisch.pescafisch.Exception.ReglaException;
import org.example.pescafisch.pescafisch.Service.LoteService;
import org.example.pescafisch.pescafisch.model.Almacen;
import org.example.pescafisch.pescafisch.model.Lote;
import org.example.pescafisch.pescafisch.model.LoteAhumado;
import org.example.pescafisch.pescafisch.model.LoteCongelado;
import org.example.pescafisch.pescafisch.model.LoteFresco;


import java.sql.SQLException;
import java.time.LocalDate;

public class AdminController {

    private final LoteService service = new LoteService();

    /** Lote que se está editando; null cuando el formulario registra uno nuevo. */
    private Lote enEdicion;

    // ---- Textos y mensajes ----
    @FXML private Label lblTituloFormulario, lblMensaje;

    // ---- Datos generales del lote ----
    @FXML private TextField txtCodigo, txtPeso;
    @FXML private ComboBox<Lote.TipoLote> cmbTipoLote;
    @FXML private ComboBox<Lote.Estado> cmbEstado;
    @FXML private ComboBox<Lote.Especie> cmbEspecie;
    @FXML private ComboBox<Almacen> cmbAlmacen;
    @FXML private DatePicker dpFechaIngreso;

    // ---- Datos propios de cada tipo ----
    @FXML private VBox boxFresco, boxCongelado, boxAhumado;
    @FXML private TextField txtDiasCaptura, txtTemperatura, txtDiasVidaUtil;
    @FXML private ComboBox<LoteFresco.TipoHielo> cmbTipoHielo;
    @FXML private ComboBox<LoteCongelado.MetodoCongelado> cmbMetodoCongelado;
    @FXML private ComboBox<LoteAhumado.TipoAhumado> cmbTipoAhumado;

    // ---- Panel para registrar un almacén nuevo ----
    @FXML private VBox boxNuevoAlmacen;
    @FXML private TextField txtAlmacenCodigo, txtAlmacenNombre, txtAlmacenTelefono;
    @FXML private ComboBox<Almacen.Sector> cmbAlmacenSector;
    @FXML private ComboBox<Lote.TipoLote> cmbAlmacenTipoConservacion;

    // ---- Botones ----
    @FXML private Button btnNuevoAlmacen, btnCancelarAlmacen, btnGuardarAlmacen;
    @FXML private Button btnCancelar, btnGuardar;

    public void initialize() {
        // Opciones de cada lista cerrada
        cmbTipoLote.setItems(FXCollections.observableArrayList(Lote.TipoLote.values()));
        cmbEstado.setItems(FXCollections.observableArrayList(Lote.Estado.values()));
        cmbEspecie.setItems(FXCollections.observableArrayList(Lote.Especie.values()));
        cmbTipoHielo.setItems(FXCollections.observableArrayList(LoteFresco.TipoHielo.values()));
        cmbMetodoCongelado.setItems(FXCollections.observableArrayList(LoteCongelado.MetodoCongelado.values()));
        cmbTipoAhumado.setItems(FXCollections.observableArrayList(LoteAhumado.TipoAhumado.values()));
        cmbAlmacenSector.setItems(FXCollections.observableArrayList(Almacen.Sector.values()));
        cmbAlmacenTipoConservacion.setItems(FXCollections.observableArrayList(Lote.TipoLote.values()));

        // Un lote nuevo siempre parte en Recibido y no se puede cambiar
        cmbEstado.setValue(Lote.Estado.RECIBIDO);
        cmbEstado.setDisable(true);

        // Al elegir el tipo, solo se habilitan sus datos propios (RF6)
        cmbTipoLote.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        btnNuevoAlmacen.setOnAction(event -> mostrarPanelAlmacen(true));
        btnCancelarAlmacen.setOnAction(event -> mostrarPanelAlmacen(false));
        btnGuardarAlmacen.setOnAction(event -> onGuardarAlmacen());
        btnGuardar.setOnAction(event -> onGuardar());
        btnCancelar.setOnAction(event -> cerrar());

        mostrarPanelAlmacen(false);
        actualizarCamposPorTipo();
        cargarAlmacenes();
    }

    /**
     * La llama PrincipalController justo después de abrir la ventana.
     * Si lote es null se registra uno nuevo; si no, se cargan sus datos para editarlo.
     */
    public void setLote(Lote lote) {
        if (lote == null) {
            return;
        }
        enEdicion = lote;

        // Primero el tipo: al elegirlo se limpian los datos de los otros tipos
        cmbTipoLote.setValue(lote.getTipo());
        cmbTipoLote.setDisable(true);      // el tipo no cambia al editar
        txtCodigo.setText(lote.getCodigo());
        txtCodigo.setDisable(true);        // el código no es editable
        cmbEstado.setValue(lote.getEstado());
        cmbEstado.setDisable(false);
        cmbEspecie.setValue(lote.getEspecie());
        txtPeso.setText(String.valueOf(lote.getPesoKg()));
        dpFechaIngreso.setValue(lote.getFechaIngreso());
        seleccionarAlmacen(lote.getAlmacen().getCodigo());

        if (lote instanceof LoteFresco fresco) {
            txtDiasCaptura.setText(String.valueOf(fresco.getDiasDesdeCaptura()));
            cmbTipoHielo.setValue(fresco.getTipoHielo());
        } else if (lote instanceof LoteCongelado congelado) {
            txtTemperatura.setText(String.valueOf(congelado.getTemperatura()));
            cmbMetodoCongelado.setValue(congelado.getMetodoCongelado());
        } else if (lote instanceof LoteAhumado ahumado) {
            txtDiasVidaUtil.setText(String.valueOf(ahumado.getDiasVidaUtil()));
            cmbTipoAhumado.setValue(ahumado.getTipoAhumado());
        }

        lblTituloFormulario.setText("Editar Lote");
        btnGuardar.setText("Guardar Cambios");
    }

    // ---------------------------------------------------------------- acciones

    private void onGuardar() {
        Lote lote;
        try {
            lote = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                service.registrarLote(lote);
            } else {
                service.editarLote(lote);
            }
            cerrar();   // al cerrar, PrincipalController vuelve a leer la tabla
        } catch (ReglaException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error en la base de datos: " + e.getMessage());
        }
    }

    private void onGuardarAlmacen() {
        Almacen almacen = new Almacen(
                txtAlmacenCodigo.getText().trim(),
                txtAlmacenNombre.getText().trim(),
                cmbAlmacenSector.getValue(),
                txtAlmacenTelefono.getText().trim(),
                cmbAlmacenTipoConservacion.getValue());
        try {
            service.registrarAlmacen(almacen);
            cargarAlmacenes();
            seleccionarAlmacen(almacen.getCodigo());
            mostrarPanelAlmacen(false);
            mostrarExito("Almacén " + almacen.getCodigo() + " registrado correctamente.");
        } catch (ReglaException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error en la base de datos: " + e.getMessage());
        }
    }

    private void cerrar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }

    // ---------------------------------------------------------------- apoyo

    /** Arma el lote del tipo elegido con los datos del formulario. */
    private Lote crearDesdeFormulario() {
        Lote.TipoLote tipo = cmbTipoLote.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de lote.");
        }
        String codigo = txtCodigo.getText().trim();
        Lote.Especie especie = cmbEspecie.getValue();
        double peso = leerDecimal(txtPeso.getText(), "Peso: debe ser un número.");
        LocalDate fecha = dpFechaIngreso.getValue();
        Almacen almacen = cmbAlmacen.getValue();
        // Un lote nuevo siempre es Recibido; al editar se usa el estado elegido
        Lote.Estado estado = (enEdicion == null) ? Lote.Estado.RECIBIDO : cmbEstado.getValue();

        if (tipo == Lote.TipoLote.FRESCO) {
            int dias = leerEntero(txtDiasCaptura.getText(), "Días desde captura: debe ser un número entero.");
            return new LoteFresco(codigo, especie, peso, fecha, estado, almacen,
                    dias, cmbTipoHielo.getValue());
        } else if (tipo == Lote.TipoLote.CONGELADO) {
            double temperatura = leerDecimal(txtTemperatura.getText(), "Temperatura: debe ser un número.");
            return new LoteCongelado(codigo, especie, peso, fecha, estado, almacen,
                    temperatura, cmbMetodoCongelado.getValue());
        } else {
            int vidaUtil = leerEntero(txtDiasVidaUtil.getText(), "Días de vida útil: debe ser un número entero.");
            return new LoteAhumado(codigo, especie, peso, fecha, estado, almacen,
                    vidaUtil, cmbTipoAhumado.getValue());
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /**
     * RF6: solo queda habilitado el cuadro del tipo elegido.
     * Los datos de los otros tipos se bloquean y se borran.
     */
    private void actualizarCamposPorTipo() {
        boolean esFresco = cmbTipoLote.getValue() == Lote.TipoLote.FRESCO;
        boolean esCongelado = cmbTipoLote.getValue() == Lote.TipoLote.CONGELADO;
        boolean esAhumado = cmbTipoLote.getValue() == Lote.TipoLote.AHUMADO;

        boxFresco.setDisable(!esFresco);
        boxCongelado.setDisable(!esCongelado);
        boxAhumado.setDisable(!esAhumado);

        if (!esFresco) {
            txtDiasCaptura.clear();
            cmbTipoHielo.setValue(null);
        }
        if (!esCongelado) {
            txtTemperatura.clear();
            cmbMetodoCongelado.setValue(null);
        }
        if (!esAhumado) {
            txtDiasVidaUtil.clear();
            cmbTipoAhumado.setValue(null);
        }
    }

    private void cargarAlmacenes() {
        try {
            cmbAlmacen.setItems(FXCollections.observableArrayList(service.listarAlmacenes()));
        } catch (SQLException e) {
            mostrarError("Error al leer los almacenes: " + e.getMessage());
        }
    }

    /** Elige en el ComboBox el almacén que tenga ese código. */
    private void seleccionarAlmacen(String codigo) {
        for (Almacen a : cmbAlmacen.getItems()) {
            if (a.getCodigo().equals(codigo)) {
                cmbAlmacen.setValue(a);
                return;
            }
        }
    }

    /** Muestra u oculta el panel de "Nuevo Almacén". Al ocultarlo, limpia sus campos. */
    private void mostrarPanelAlmacen(boolean mostrar) {
        boxNuevoAlmacen.setVisible(mostrar);
        boxNuevoAlmacen.setManaged(mostrar);
        if (!mostrar) {
            txtAlmacenCodigo.clear();
            txtAlmacenNombre.clear();
            txtAlmacenTelefono.clear();
            cmbAlmacenSector.setValue(null);
            cmbAlmacenTipoConservacion.setValue(null);
        }
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
