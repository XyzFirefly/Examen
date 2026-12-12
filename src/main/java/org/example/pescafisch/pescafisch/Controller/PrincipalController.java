package org.example.pescafisch.pescafisch.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class PrincipalController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox cmbTipo;

    @FXML
    private Button btnNuevo;

    @FXML
    private TableView tblPez;

    @FXML
    private TableColumn colCodigo, colTipo, colAlmacen, colEstado, colCosto;

    public void initialize(){
        cmbTipo.getItems().addAll("Congelado", "Fresco", "Ahumado");

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory();

    }



}
