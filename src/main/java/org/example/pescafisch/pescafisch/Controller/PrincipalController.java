package org.example.pescafisch.pescafisch.Controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.pescafisch.pescafisch.model.Almacen;
import org.example.pescafisch.pescafisch.model.Lote;

public class PrincipalController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox cmbTipo;

    @FXML
    private Button btnNuevo;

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
    private TableColumn<Lote, Double> colCosto;

    public void initialize(){
        cmbTipo.getItems().addAll("Congelado", "Fresco", "Ahumado");

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().getTipo()));
        colAlmacen.setCellValueFactory(new PropertyValueFactory<>("almacen"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colCosto.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().calcularCosto()));

    }



}
