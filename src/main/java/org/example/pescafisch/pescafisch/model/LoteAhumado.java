package org.example.pescafisch.pescafisch.model;

import java.time.LocalDate;


public class LoteAhumado extends Lote implements Perecible {

    public enum TipoAhumado {
        FRIO("Frío"),
        CALIENTE("Caliente");

        private final String etiqueta;

        TipoAhumado(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }


    public static final int VIDA_UTIL_MIN = 1;
    public static final int VIDA_UTIL_MAX = 60;

    private int diasVidaUtil;
    private TipoAhumado tipoAhumado;


    public LoteAhumado(String codigo, Especie especie, double pesoKg,
                       LocalDate fechaIngreso, Almacen almacen,
                       int diasVidaUtil, TipoAhumado tipoAhumado) {
        super(codigo, especie, pesoKg, fechaIngreso, almacen);
        this.diasVidaUtil = diasVidaUtil;
        this.tipoAhumado = tipoAhumado;
    }


    public LoteAhumado(String codigo, Especie especie, double pesoKg,
                       LocalDate fechaIngreso, Estado estado, Almacen almacen,
                       int diasVidaUtil, TipoAhumado tipoAhumado) {
        super(codigo, especie, pesoKg, fechaIngreso, estado, almacen);
        this.diasVidaUtil = diasVidaUtil;
        this.tipoAhumado = tipoAhumado;
    }

    @Override
    public double calcularCosto() {
        double costo = getPesoKg() * 40;
        if (tipoAhumado == TipoAhumado.FRIO) {
            costo += 8000;
        }
        return costo;
    }

    @Override
    public TipoLote getTipo() {
        return TipoLote.AHUMADO;
    }

    @Override
    public boolean requiereRevision() {
        return diasVidaUtil <= 7;
    }

    public int getDiasVidaUtil() {
        return diasVidaUtil;
    }

    public void setDiasVidaUtil(int diasVidaUtil) {
        this.diasVidaUtil = diasVidaUtil;
    }

    public TipoAhumado getTipoAhumado() {
        return tipoAhumado;
    }

    public void setTipoAhumado(TipoAhumado tipoAhumado) {
        this.tipoAhumado = tipoAhumado;
    }
}

//