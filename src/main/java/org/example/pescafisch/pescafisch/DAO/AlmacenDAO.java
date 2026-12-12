package org.example.pescafisch.pescafisch.DAO;

import org.example.pescafisch.pescafisch.model.Almacen;
import org.example.pescafisch.pescafisch.model.Lote;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class AlmacenDAO {

    public void insertar(Almacen a) throws SQLException {
        String sql = "INSERT INTO almacen (codigo, nombre, sector, telefono, tipo_conservacion) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getCodigo());
            ps.setString(2, a.getNombre());
            ps.setString(3, a.getSector().name());
            ps.setString(4, a.getTelefono());
            ps.setString(5, a.getTipoConservacion().name());
            ps.executeUpdate();
        }
    }

    public List<Almacen> listar() throws SQLException {
        String sql = "SELECT * FROM almacen ORDER BY codigo";
        List<Almacen> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }


    public Almacen buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT * FROM almacen WHERE codigo = ?";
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

    private Almacen mapear(ResultSet rs) throws SQLException {
        return new Almacen(
                rs.getString("codigo"),
                rs.getString("nombre"),
                Almacen.Sector.valueOf(rs.getString("sector")),
                rs.getString("telefono"),
                Lote.TipoLote.valueOf(rs.getString("tipo_conservacion")));
    }
}
