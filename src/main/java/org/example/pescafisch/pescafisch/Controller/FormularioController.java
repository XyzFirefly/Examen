package org.example.pescafisch.pescafisch.Controller;

import javafx.scene.control.MenuItem;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class FormularioController {

    @FXML
    private MenuItem admLotes, cerrarSesion, agregarLote;

    @FXML
    public void initialize(){
        agregarLote.setOnAction(e -> agregarLotes());
        admLotes.setOnAction((e) -> mostrarLotes());
        cerrarSesion.setOnAction((e) -> cerrarSesion());
    }

    public void mostrarLotes(){

        try {
            // CARGAR LA VENTANA
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/pescafish/pescafish/formulario-lote.fxml")
            );

            Parent root = loader.load();

            // Crear una nueva ventana
            Stage ventana = new Stage();

            ventana.setTitle("Administracion de Usuarios");
            ventana.setScene(new Scene(root));

            // mostrar la ventana
            ventana.show();

        }catch(IOException e){
            System.out.println("Error: "+e.getMessage());
        }

    }

    public void agregarLotes(){

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/pescafisch/pescafisch/Admin-lote.fxml"));
            Parent root = loader.load();


            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            // Cuando se cierra el formulario, se vuelve a leer la tabla

        }catch(IOException e){
            System.out.println("Error: "+e.getMessage());
        }

    }

    public void cerrarSesion(){ Platform.exit();}










}
