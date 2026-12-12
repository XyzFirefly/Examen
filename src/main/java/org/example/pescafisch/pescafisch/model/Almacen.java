package org.example.pescafisch.pescafisch.model;


public class Almacen {

    public enum Sector {
        MUELLE("Muelle"),
        PLANTA("Planta"),
        CENTRO_DISTRIBUCION("Centro de distribución");

        private final String etiqueta;

        Sector(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    // Reglas de validación (las usa LoteService)
    public static final String FORMATO_CODIGO = "ALM-\\d{2}";
    public static final int NOMBRE_MIN = 3;
    public static final int NOMBRE_MAX = 40;
    public static final String FORMATO_TELEFONO = "\\d{9}";

    private final String codigo;   // no se puede modificar
    private String nombre;
    private Sector sector;
    private String telefono;
    private Lote.TipoLote tipoConservacion;

    public Almacen(String codigo, String nombre, Sector sector,
                   String telefono, Lote.TipoLote tipoConservacion) {
        this.codigo = codigo;
        this.nombre = nombre;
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

    public Lote.TipoLote getTipoConservacion() {
        return tipoConservacion;
    }

    public void setTipoConservacion(Lote.TipoLote tipoConservacion) {
        this.tipoConservacion = tipoConservacion;
    }

    /** Así se muestra en los ComboBox del formulario. */
    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
//