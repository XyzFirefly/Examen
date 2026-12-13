package org.example.pescafisch.pescafisch.model;

import java.time.LocalDate;

public abstract class Lote {

    // ---------- Enums internos ----------

    public enum Estado {
        RECIBIDO("Recibido"),
        CLASIFICADO("Clasificado"),
        ALMACENADO("Almacenado"),
        DESPACHADO("Despachado");

        private final String etiqueta;

        Estado(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    public enum Especie {
        SALMON("Salmón"),
        MERLUZA("Merluza"),
        JUREL("Jurel"),
        REINETA("Reineta"),
        CONGRIO("Congrio"),
        ATUN("Atún");

        private final String etiqueta;

        Especie(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    /** Tipo de lote y su capacidad máxima (variante R3). */
    public enum TipoLote {
        FRESCO("Fresco", 10),
        CONGELADO("Congelado", 15),
        AHUMADO("Ahumado", 8);

        private final String etiqueta;
        private final int capacidad;

        TipoLote(String etiqueta, int capacidad) {
            this.etiqueta = etiqueta;
            this.capacidad = capacidad;
        }

        public int getCapacidad() {
            return capacidad;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }


    public static final String FORMATO_CODIGO = "PF-\\d{4}";
    public static final double PESO_MINIMO_EXCLUSIVO = 0;
    public static final double PESO_MAXIMO = 5000;



    private final String codigo;
    private Especie especie;
    private double pesoKg;
    private LocalDate fechaIngreso;
    private Estado estado;
    private Almacen almacen;


    protected Lote(String codigo, Especie especie, double pesoKg, LocalDate fechaIngreso, Almacen almacen) {
        this(codigo, especie, pesoKg, fechaIngreso, Estado.RECIBIDO, almacen);
    }

    /** Constructor completo, pensado para cuando el DAO lee un lote de la BD. */
    protected Lote(String codigo, Especie especie, double pesoKg, LocalDate fechaIngreso, Estado estado, Almacen almacen) {
        this.codigo = codigo;
        this.especie = especie;
        this.pesoKg = pesoKg;
        this.fechaIngreso = fechaIngreso;
        this.estado = estado;
        this.almacen = almacen;
    }


    public abstract double calcularCosto();


    public abstract TipoLote getTipo();



    public String getCodigo() {
        return codigo;
    }

    public Especie getEspecie() {
        return especie;
    }

    public void setEspecie(Especie especie) {
        this.especie = especie;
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

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public Almacen getAlmacen() {
        return almacen;
    }

    public void setAlmacen(Almacen almacen) {
        this.almacen = almacen;
    }
}