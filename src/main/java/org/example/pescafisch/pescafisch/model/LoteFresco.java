package org.example.pescafisch.pescafisch.model;

import java.time.LocalDate;

public class LoteFresco extends Lote implements Perecible {


    public enum TipoHielo {
        ESCAMAS("Escamas"),
        GEL("Gel"),
        LIQUIDO("Líquido");

        private final String etiqueta;

        TipoHielo(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    // Rangos (los usa LoteService al validar)
    public static final int DIAS_MIN = 0;
    public static final int DIAS_MAX = 5;

    private int diasDesdeCaptura;
    private TipoHielo tipoHielo;

    /** Para registrar un lote nuevo (parte en RECIBIDO). */
    public LoteFresco(String codigo, Especie especie, double pesoKg, LocalDate fechaIngreso, Almacen almacen, int diasDesdeCaptura, TipoHielo tipoHielo) {
        super(codigo, especie, pesoKg, fechaIngreso, almacen);
        this.diasDesdeCaptura = diasDesdeCaptura;
        this.tipoHielo = tipoHielo;
    }

    /** Para cuando el DAO lee un lote de la base de datos. */
    public LoteFresco(String codigo, Especie especie, double pesoKg, LocalDate fechaIngreso, Estado estado, Almacen almacen, int diasDesdeCaptura, TipoHielo tipoHielo) {
        super(codigo, especie, pesoKg, fechaIngreso, estado, almacen);
        this.diasDesdeCaptura = diasDesdeCaptura;
        this.tipoHielo = tipoHielo;
    }

    @Override
    public double calcularCosto() {
        double costo = getPesoKg() * 50;
        if (diasDesdeCaptura > 2) {
            costo += 5000;
        }
        return costo;
    }

    @Override
    public TipoLote getTipo() {
        return TipoLote.FRESCO;
    }

    @Override
    public boolean requiereRevision() {
        return diasDesdeCaptura >= 3;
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
}
//