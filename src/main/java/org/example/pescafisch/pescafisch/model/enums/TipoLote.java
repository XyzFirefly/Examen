package org.example.pescafisch.pescafisch.model.enums;

public enum TipoLote {
    FRESCO(10),
    CONGELADO(15),
    AHUMADO(8);

    private final int capacidad;

    TipoLote(int capacidad) {
        this.capacidad = capacidad;
    }

    public int getCapacidad() {
        return capacidad;
    }
}