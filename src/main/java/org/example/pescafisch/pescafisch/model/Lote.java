package org.example.pescafisch.pescafisch.model;

import org.example.pescafisch.pescafisch.model.enums.Especie;
import org.example.pescafisch.pescafisch.model.enums.Estado;
import org.example.pescafisch.pescafisch.model.enums.TipoLote;

import java.time.LocalDate;

public abstract class Lote {

    private final String codigo;
    private Especie especie;
    private double pesoKg;
    private LocalDate fechaIngreso;
    private Estado estado;
    private Almacen almacen;

    public Lote(String codigo, Especie especie, double pesoKg, LocalDate fechaIngreso, Estado estado, Almacen almacen) {
        this.codigo = codigo;
        this.especie = especie;
        this.pesoKg = pesoKg;
        this.fechaIngreso = fechaIngreso;
        this.estado = estado;
        this.almacen = almacen;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public Especie getEspecie() {
        return especie;
    }

    public void setEspecie(Especie especie) {
        this.especie = especie;
    }

    public String getCodigo() {
        return codigo;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        this.pesoKg = pesoKg;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public Almacen getAlmacen() {
        return almacen;
    }

    public void setAlmacen(Almacen almacen) {
        this.almacen = almacen;
    }

    public abstract double calcularCosto();
    public abstract TipoLote getTipo();
}
