package org.example.pescafisch.pescafisch.model;

import java.time.LocalDate;

public class LoteCongelado extends Lote {

    public enum MetodoCongelado {
        PLACAS("Placas"),
        TUNEL("Túnel"),
        SALMUERA("Salmuera");

        private final String etiqueta;

        MetodoCongelado(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    // Rangos (los usa LoteService al validar)
    public static final double TEMPERATURA_MIN = -30;
    public static final double TEMPERATURA_MAX = -18;

    private double temperatura;
    private MetodoCongelado metodoCongelado;

    /** Para registrar un lote nuevo (parte en RECIBIDO). */
    public LoteCongelado(String codigo, Especie especie, double pesoKg,
                         LocalDate fechaIngreso, Almacen almacen,
                         double temperatura, MetodoCongelado metodoCongelado) {
        super(codigo, especie, pesoKg, fechaIngreso, almacen);
        this.temperatura = temperatura;
        this.metodoCongelado = metodoCongelado;
    }

    /** Para cuando el DAO lee un lote de la base de datos. */
    public LoteCongelado(String codigo, Especie especie, double pesoKg,
                         LocalDate fechaIngreso, Estado estado, Almacen almacen,
                         double temperatura, MetodoCongelado metodoCongelado) {
        super(codigo, especie, pesoKg, fechaIngreso, estado, almacen);
        this.temperatura = temperatura;
        this.metodoCongelado = metodoCongelado;
    }

    @Override
    public double calcularCosto() {
        double costo = getPesoKg() * 80;
        if (temperatura < -25) {
            costo += 10000;
        }
        return costo;
    }

    @Override
    public TipoLote getTipo() {
        return TipoLote.CONGELADO;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temperatura) {
        this.temperatura = temperatura;
    }

    public MetodoCongelado getMetodoCongelado() {
        return metodoCongelado;
    }

    public void setMetodoCongelado(MetodoCongelado metodoCongelado) {
        this.metodoCongelado = metodoCongelado;
    }
}
//