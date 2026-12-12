package org.example.pescafisch.pescafisch.model;

import org.example.pescafisch.pescafisch.model.enums.Sector;
import org.example.pescafisch.pescafisch.model.enums.TipoConservacion;

import java.util.ArrayList;

public class Almacen {

    private final String codigo;
    private String nombre;
    private Sector sector;
    private String telefono;
    private TipoConservacion tipoConservacion;

    public Almacen(String nombre, String codigo, Sector sector, String telefono, TipoConservacion tipoConservacion) {
        this.nombre = nombre;
        this.codigo = codigo;
        this.sector = sector;
        this.telefono = telefono;
        this.tipoConservacion = tipoConservacion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Sector getSector() {
        return sector;
    }

    public void setSector(Sector sector) {
        this.sector = sector;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public TipoConservacion getTipoConservacion() {
        return tipoConservacion;
    }

    public void setTipoConservacion(TipoConservacion tipoConservacion) {
        this.tipoConservacion = tipoConservacion;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + tipoConservacion + ")";
    }
}
