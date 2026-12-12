package org.example.pescafisch.pescafisch.DAO;

import org.example.pescafisch.pescafisch.model.*;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a la tabla lote. Solo hace SQL: las reglas están en LoteService.
 * Los enums se guardan con su nombre (FRESCO, SALMON, MUELLE...).
 */
public class LoteDAO {

    // Trae el lote junto con los datos de su almacén en una sola consulta.
    private static final String SELECT_BASE =
            "SELECT l.*, a.nombre AS a_nombre, a.sector AS a_sector, "
                    + "a.telefono AS a_telefono, a.tipo_conservacion AS a_tipo "
                    + "FROM lote l JOIN almacen a ON l.codigo_almacen = a.codigo";

    // ---------- Operaciones básicas ----------

    public void insertar(Lote lote) throws SQLException {
        String sql = "INSERT INTO lote (tipo, estado, especie, peso_kg, fecha_ingreso, "
                + "codigo_almacen, dias_captura, tipo_hielo, temperatura, "
                + "metodo_congelado, dias_vida_util, tipo_ahumado, codigo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignarParametros(ps, lote);
            ps.setString(13, lote.getCodigo());
            ps.executeUpdate();
        }
    }

    /** Actualiza todo menos el código, que identifica el lote y no cambia. */
    public void actualizar(Lote lote) throws SQLException {
        String sql = "UPDATE lote SET tipo = ?, estado = ?, especie = ?, peso_kg = ?, "
                + "fecha_ingreso = ?, codigo_almacen = ?, dias_captura = ?, "
                + "tipo_hielo = ?, temperatura = ?, metodo_congelado = ?, "
                + "dias_vida_util = ?, tipo_ahumado = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignarParametros(ps, lote);
            ps.setString(13, lote.getCodigo());
            ps.executeUpdate();
        }
    }

    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM lote WHERE codigo = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    public List<Lote> listar() throws SQLException {
        String sql = SELECT_BASE + " ORDER BY l.codigo";
        List<Lote> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** Devuelve el lote o null si no existe. */
    public Lote buscarPorCodigo(String codigo) throws SQLException {
        String sql = SELECT_BASE + " WHERE l.codigo = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public boolean existeCodigo(String codigo) throws SQLException {
        return buscarPorCodigo(codigo) != null;
    }

    // ---------- Conteos para las reglas R2 y R3 ----------

    /**
     * R2: cuenta todos los lotes del almacén, sin importar su estado
     * (incluye los Despachados). Excluye el lote indicado, para no contarlo
     * dos veces cuando se está editando.
     */
    public int contarPorAlmacen(String codigoAlmacen, String codigoExcluido) throws SQLException {
        String sql = "SELECT COUNT(*) FROM lote WHERE codigo_almacen = ? AND codigo <> ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoAlmacen);
            ps.setString(2, codigoExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * R3: cuenta los lotes de ese tipo que NO están Despachados.
     * Excluye el lote indicado, para no contarlo dos veces al editar.
     */
    public int contarActivosPorTipo(Lote.TipoLote tipo, String codigoExcluido) throws SQLException {
        String sql = "SELECT COUNT(*) FROM lote "
                + "WHERE tipo = ? AND estado <> 'DESPACHADO' AND codigo <> ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipo.name());
            ps.setString(2, codigoExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // ---------- Apoyo: de objeto a SQL y de SQL a objeto ----------

    /**
     * Rellena los parámetros 1 a 12 (el 13 es el código y lo pone quien llama).
     * Los datos propios de otros tipos quedan en NULL.
     */
    private void asignarParametros(PreparedStatement ps, Lote lote) throws SQLException {
        ps.setString(1, lote.getTipo().name());
        ps.setString(2, lote.getEstado().name());
        ps.setString(3, lote.getEspecie().name());
        ps.setDouble(4, lote.getPesoKg());
        ps.setDate(5, Date.valueOf(lote.getFechaIngreso()));
        ps.setString(6, lote.getAlmacen().getCodigo());

        ps.setNull(7, Types.INTEGER);   // dias_captura
        ps.setNull(8, Types.VARCHAR);   // tipo_hielo
        ps.setNull(9, Types.DECIMAL);   // temperatura
        ps.setNull(10, Types.VARCHAR);  // metodo_congelado
        ps.setNull(11, Types.INTEGER);  // dias_vida_util
        ps.setNull(12, Types.VARCHAR);  // tipo_ahumado

        if (lote instanceof LoteFresco f) {
            ps.setInt(7, f.getDiasDesdeCaptura());
            ps.setString(8, f.getTipoHielo().name());
        } else if (lote instanceof LoteCongelado c) {
            ps.setDouble(9, c.getTemperatura());
            ps.setString(10, c.getMetodoCongelado().name());
        } else if (lote instanceof LoteAhumado a) {
            ps.setInt(11, a.getDiasVidaUtil());
            ps.setString(12, a.getTipoAhumado().name());
        }
    }

    /** Arma el subtipo correcto según la columna tipo. */
    private Lote mapear(ResultSet rs) throws SQLException {
        Almacen almacen = new Almacen(
                rs.getString("codigo_almacen"),
                rs.getString("a_nombre"),
                Almacen.Sector.valueOf(rs.getString("a_sector")),
                rs.getString("a_telefono"),
                Lote.TipoLote.valueOf(rs.getString("a_tipo")));

        String codigo = rs.getString("codigo");
        Lote.Especie especie = Lote.Especie.valueOf(rs.getString("especie"));
        double peso = rs.getDouble("peso_kg");
        var fecha = rs.getDate("fecha_ingreso").toLocalDate();
        Lote.Estado estado = Lote.Estado.valueOf(rs.getString("estado"));

        Lote.TipoLote tipo = Lote.TipoLote.valueOf(rs.getString("tipo"));
        return switch (tipo) {
            case FRESCO -> new LoteFresco(codigo, especie, peso, fecha, estado, almacen,
                    rs.getInt("dias_captura"),
                    LoteFresco.TipoHielo.valueOf(rs.getString("tipo_hielo")));
            case CONGELADO -> new LoteCongelado(codigo, especie, peso, fecha, estado, almacen,
                    rs.getDouble("temperatura"),
                    LoteCongelado.MetodoCongelado.valueOf(rs.getString("metodo_congelado")));
            case AHUMADO -> new LoteAhumado(codigo, especie, peso, fecha, estado, almacen,
                    rs.getInt("dias_vida_util"),
                    LoteAhumado.TipoAhumado.valueOf(rs.getString("tipo_ahumado")));
        };
    }
}
//