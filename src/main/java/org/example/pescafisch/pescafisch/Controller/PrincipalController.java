package org.example.pescafisch.pescafisch.Controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.pescafisch.pescafisch.exception.ReglaException;
import org.example.pescafisch.pescafisch.model.Almacen;
import org.example.pescafisch.pescafisch.model.Lote;
import org.example.pescafisch.pescafisch.service.LoteService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;

public class PrincipalController {

    private final LoteService service = new LoteService();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    /** Todos los lotes leídos desde la base de datos (sin filtrar). */
    private final ObservableList<Lote> todos = FXCollections.observableArrayList();

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private Button btnNuevo, btnEditar, btnEliminar;

    @FXML
    private TableView<Lote> tblPez;

    @FXML
    private TableColumn<Lote, Lote.TipoLote> colTipo;
    @FXML
    private TableColumn<Lote, String> colCodigo;
    @FXML
    private TableColumn<Lote, Almacen> colAlmacen;
    @FXML
    private TableColumn<Lote, Lote.Estado> colEstado;
    @FXML
    private TableColumn<Lote, String> colCosto;

    public void initialize() {
        cmbTipo.getItems().addAll("Todos", "Fresco", "Congelado", "Ahumado");
        cmbTipo.setValue("Todos");

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getTipo()));
        colAlmacen.setCellValueFactory(new PropertyValueFactory<>("almacen"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colCosto.setCellValueFactory(cellData ->
                new SimpleStringProperty(formatearCosto(cellData.getValue().calcularCosto())));
        tblPez.setPlaceholder(new Label("No hay lotes para mostrar."));

        btnNuevo.setOnAction(event -> abrirFormulario(null));
        btnEditar.setOnAction(event -> editar());
        btnEliminar.setOnAction(event -> eliminar());

        // Búsqueda en tiempo real (RF3) y filtro por tipo (I3): los dos llaman a filtrar()
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrar());
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> filtrar());

        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    /** Abre el formulario. Si lote es null, registra uno nuevo; si no, lo edita. */
    public void abrirFormulario(Lote lote) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/pescafisch/pescafisch/formulario-lote.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.setLote(lote);

            Stage stage = new Stage();
            stage.setTitle(lote == null ? "Nuevo lote" : "Editar lote");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            // Cuando se cierra el formulario, se vuelve a leer la tabla
            cargarTabla();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void editar() {
        Lote seleccionado = tblPez.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un lote de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    private void eliminar() {
        Lote seleccionado = tblPez.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un lote de la tabla para eliminar.");
            return;
        }

        // Confirmación antes de eliminar (RF5)
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que quieres eliminar el lote " + seleccionado.getCodigo() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            service.eliminarLote(seleccionado.getCodigo());
            cargarTabla();
        } catch (ReglaException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error en la base de datos: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todos los lotes desde la base de datos y los muestra en la tabla. */
    private void cargarTabla() {
        try {
            todos.setAll(service.listarLotes());
        } catch (SQLException e) {
            todos.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
        filtrar();
    }

    /** Muestra solo los lotes que cumplen el tipo elegido Y el texto buscado. */
    private void filtrar() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbTipo.getValue();

        ObservableList<Lote> resultado = FXCollections.observableArrayList();
        for (Lote lote : todos) {
            boolean cumpleTipo = tipo == null || tipo.equals("Todos")
                    || lote.getTipo().toString().equals(tipo);
            boolean cumpleTexto = texto.isEmpty()
                    || lote.getCodigo().toLowerCase().contains(texto)
                    || lote.getAlmacen().getCodigo().toLowerCase().contains(texto)
                    || lote.getAlmacen().getNombre().toLowerCase().contains(texto);
            if (cumpleTipo && cumpleTexto) {
                resultado.add(lote);
            }
        }
        tblPez.setItems(resultado);
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
