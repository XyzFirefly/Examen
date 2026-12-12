package org.example.pescafisch.pescafisch.model;

import org.example.pescafisch.pescafisch.model.enums.Especie;
import org.example.pescafisch.pescafisch.model.enums.Estado;
import org.example.pescafisch.pescafisch.model.enums.TipoHielo;
import org.example.pescafisch.pescafisch.model.enums.TipoLote;

import java.time.LocalDate;

public class LoteFresco extends Lote implements Perecible {
    private int diasDesdeCaptura;
    private TipoHielo tipoHielo;

    public LoteFresco(String codigo, Especie especie, double pesoKg, LocalDate fechaIngreso, Estado estado, Almacen almacen, int diasDesdeCaptura) {
        super(codigo, especie, pesoKg, fechaIngreso, estado, almacen);
        this.diasDesdeCaptura = diasDesdeCaptura;
    }

    public LoteFresco(String codigo, Especie especie, double pesoKg, LocalDate fechaIngreso, Estado estado, Almacen almacen, TipoHielo tipoHielo, int diasDesdeCaptura) {
        super(codigo, especie, pesoKg, fechaIngreso, estado, almacen);
        this.tipoHielo = tipoHielo;
        this.diasDesdeCaptura = diasDesdeCaptura;
    }

    public int getDiasDesdeCaptura() {
        return diasDesdeCaptura;
    }

    public void setDiasDesdeCaptura(int diasDesdeCaptura) {
        this.diasDesdeCaptura = diasDesdeCaptura;
    }

    public TipoHielo getTipoHielo() {
        return tipoHielo;
    }

    public void setTipoHielo(TipoHielo tipoHielo) {
        this.tipoHielo = tipoHielo;
    }

    @Override
    public double calcularCosto() {
        return 0;
    }

    @Override
    public TipoLote getTipo() {
        return null;
    }

    @Override
    public boolean requiereRevision() {
        return false;
    }
}
