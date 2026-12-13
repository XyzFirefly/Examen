package org.example.pescafisch.pescafisch.Controller;

import javafx.scene.control.MenuItem;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class FormularioController {

    @FXML
    private MenuItem admLotes, cerrarSesion;

    @FXML
    public void initialize(){
        admLotes.setOnAction((e) -> administrarLotes());
        cerrarSesion.setOnAction((e) -> cerrarSesion());
    }

    public void administrarLotes(){

        try {
            // CARGAR LA VENTANA
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/crud/view/formulario-lote.fxml")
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

    public void cerrarSesion(){ Platform.exit();}










}
