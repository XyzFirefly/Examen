package org.example.pescafisch.pescafisch.Service;

import org.example.pescafisch.pescafisch.DAO.AlmacenDAO;
import org.example.pescafisch.pescafisch.DAO.LoteDAO;
import org.example.pescafisch.pescafisch.Exception.ReglaException;
import org.example.pescafisch.pescafisch.model.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Validaciones (C7) y reglas de negocio: compatibilidad lote-almacén,
 * R2 (máximo de lotes por almacén) y R3 (capacidad por tipo).
 *
 * Los controladores llaman a esta clase, nunca a los DAO directamente.
 * Cada error de validación lanza ReglaException con un mensaje para el usuario.
 */
public class LoteService {

    public static final int MAX_LOTES_POR_ALMACEN = 5;

    private final LoteDAO loteDAO = new LoteDAO();
    private final AlmacenDAO almacenDAO = new AlmacenDAO();

    // ---------- Consultas ----------

    public List<Lote> listarLotes() throws SQLException {
        return loteDAO.listar();
    }

    public List<Almacen> listarAlmacenes() throws SQLException {
        return almacenDAO.listar();
    }

    // ---------- Almacenes ----------

    public void registrarAlmacen(Almacen a) throws ReglaException, SQLException {
        if (a.getCodigo() == null || a.getCodigo().isBlank()) {
            throw new ReglaException(
                    "El código del almacén es obligatorio. Use el formato ALM-00, por ejemplo ALM-01.");
        }
        if (!a.getCodigo().matches(Almacen.FORMATO_CODIGO)) {
            throw new ReglaException(
                    "El código del almacén no es válido. Use el formato ALM-00, por ejemplo ALM-01.");
        }
        if (a.getNombre() == null || a.getNombre().isBlank()) {
            throw new ReglaException("El nombre del almacén es obligatorio.");
        }
        int largo = a.getNombre().trim().length();
        if (largo < Almacen.NOMBRE_MIN || largo > Almacen.NOMBRE_MAX) {
            throw new ReglaException("El nombre del almacén debe tener entre "
                    + Almacen.NOMBRE_MIN + " y " + Almacen.NOMBRE_MAX + " caracteres.");
        }
        if (a.getSector() == null) {
            throw new ReglaException("Debe elegir el sector del almacén.");
        }
        if (a.getTelefono() == null || !a.getTelefono().matches(Almacen.FORMATO_TELEFONO)) {
            throw new ReglaException("El teléfono del almacén debe tener exactamente 9 dígitos.");
        }
        if (a.getTipoConservacion() == null) {
            throw new ReglaException("Debe elegir el tipo de conservación del almacén.");
        }
        if (almacenDAO.existeCodigo(a.getCodigo())) {
            throw new ReglaException("Ya existe un almacén con el código " + a.getCodigo()
                    + ". Use un código distinto.");
        }
        almacenDAO.insertar(a);
    }

    // ---------- Lotes: registrar, editar, eliminar ----------

    public void registrarLote(Lote lote) throws ReglaException, SQLException {
        validarDatosComunes(lote);
        validarDatosPropios(lote);
        if (loteDAO.existeCodigo(lote.getCodigo())) {
            throw new ReglaException("Ya existe un lote con el código " + lote.getCodigo()
                    + ". Use un código distinto.");
        }
        validarReglasDeNegocio(lote);
        loteDAO.insertar(lote);
    }

    /** El código no cambia: identifica el lote que se está editando. */
    public void editarLote(Lote lote) throws ReglaException, SQLException {
        validarDatosComunes(lote);
        validarDatosPropios(lote);
        if (!loteDAO.existeCodigo(lote.getCodigo())) {
            throw new ReglaException("El lote " + lote.getCodigo() + " ya no existe.");
        }
        validarReglasDeNegocio(lote);
        loteDAO.actualizar(lote);
    }

    public void eliminarLote(String codigo) throws ReglaException, SQLException {
        if (!loteDAO.existeCodigo(codigo)) {
            throw new ReglaException("El lote " + codigo + " ya no existe.");
        }
        loteDAO.eliminar(codigo);
    }

    // ---------- Validaciones de formato, vacíos y rangos ----------

    private void validarDatosComunes(Lote l) throws ReglaException {
        if (l.getCodigo() == null || l.getCodigo().isBlank()) {
            throw new ReglaException(
                    "El código del lote es obligatorio. Use el formato PF-0000, por ejemplo PF-0001.");
        }
        if (!l.getCodigo().matches(Lote.FORMATO_CODIGO)) {
            throw new ReglaException(
                    "El código del lote no es válido. Use el formato PF-0000, por ejemplo PF-0001.");
        }
        if (l.getEspecie() == null) {
            throw new ReglaException("Debe elegir la especie del lote.");
        }
        if (l.getPesoKg() <= Lote.PESO_MINIMO_EXCLUSIVO || l.getPesoKg() > Lote.PESO_MAXIMO) {
            throw new ReglaException("El peso debe ser mayor a 0 y de hasta "
                    + (int) Lote.PESO_MAXIMO + " kg.");
        }
        if (l.getFechaIngreso() == null) {
            throw new ReglaException("La fecha de ingreso es obligatoria.");
        }
        if (l.getFechaIngreso().isAfter(LocalDate.now())) {
            throw new ReglaException("La fecha de ingreso no puede ser posterior a hoy.");
        }
        if (l.getEstado() == null) {
            throw new ReglaException("El lote debe tener un estado.");
        }
        if (l.getAlmacen() == null) {
            throw new ReglaException(
                    "Debe elegir un almacén para el lote o registrar uno nuevo.");
        }
    }

    private void validarDatosPropios(Lote l) throws ReglaException {
        if (l instanceof LoteFresco f) {
            if (f.getDiasDesdeCaptura() < LoteFresco.DIAS_MIN
                    || f.getDiasDesdeCaptura() > LoteFresco.DIAS_MAX) {
                throw new ReglaException("Los días desde la captura deben estar entre "
                        + LoteFresco.DIAS_MIN + " y " + LoteFresco.DIAS_MAX + ".");
            }
            if (f.getTipoHielo() == null) {
                throw new ReglaException("Debe elegir el tipo de hielo.");
            }
        } else if (l instanceof LoteCongelado c) {
            if (c.getTemperatura() < LoteCongelado.TEMPERATURA_MIN
                    || c.getTemperatura() > LoteCongelado.TEMPERATURA_MAX) {
                throw new ReglaException("La temperatura de conservación debe estar entre "
                        + (int) LoteCongelado.TEMPERATURA_MIN + " y "
                        + (int) LoteCongelado.TEMPERATURA_MAX + " °C.");
            }
            if (c.getMetodoCongelado() == null) {
                throw new ReglaException("Debe elegir el método de congelado.");
            }
        } else if (l instanceof LoteAhumado a) {
            if (a.getDiasVidaUtil() < LoteAhumado.VIDA_UTIL_MIN
                    || a.getDiasVidaUtil() > LoteAhumado.VIDA_UTIL_MAX) {
                throw new ReglaException("Los días de vida útil deben estar entre "
                        + LoteAhumado.VIDA_UTIL_MIN + " y " + LoteAhumado.VIDA_UTIL_MAX + ".");
            }
            if (a.getTipoAhumado() == null) {
                throw new ReglaException("Debe elegir el tipo de ahumado.");
            }
        }
    }

    // ---------- Reglas de negocio ----------

    /** Se usa tanto al registrar como al editar. */
    private void validarReglasDeNegocio(Lote lote) throws ReglaException, SQLException {
        // Se vuelve a leer el almacén desde la BD para no confiar en datos desactualizados.
        Almacen almacen = almacenDAO.buscarPorCodigo(lote.getAlmacen().getCodigo());
        if (almacen == null) {
            throw new ReglaException("El almacén " + lote.getAlmacen().getCodigo()
                    + " no está registrado.");
        }

        // Compatibilidad entre el tipo de lote y el tipo de conservación del almacén.
        if (lote.getTipo() != almacen.getTipoConservacion()) {
            throw new ReglaException("El almacén " + almacen.getCodigo() + " es de tipo "
                    + almacen.getTipoConservacion() + " y no puede recibir un lote "
                    + lote.getTipo() + ".");
        }

        // R2: máximo de lotes por almacén, contando todos los estados (incluso Despachado).
        int enAlmacen = loteDAO.contarPorAlmacen(almacen.getCodigo(), lote.getCodigo());
        if (enAlmacen >= MAX_LOTES_POR_ALMACEN) {
            throw new ReglaException("El almacén " + almacen.getCodigo() + " ya tiene "
                    + enAlmacen + " lotes registrados y el máximo es "
                    + MAX_LOTES_POR_ALMACEN + " (se cuentan también los despachados).");
        }

        // R3: capacidad por tipo, sin contar los Despachados.
        if (lote.getEstado() != Lote.Estado.DESPACHADO) {
            int activos = loteDAO.contarActivosPorTipo(lote.getTipo(), lote.getCodigo());
            int capacidad = lote.getTipo().getCapacidad();
            if (activos >= capacidad) {
                throw new ReglaException("Ya hay " + activos + " lotes " + lote.getTipo()
                        + " sin despachar y el máximo es " + capacidad
                        + ". Despache un lote antes de agregar otro.");
            }
        }
    }
}
