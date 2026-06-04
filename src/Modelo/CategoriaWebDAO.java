package Modelo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import Servicio.SupabaseSyncService;

public class CategoriaWebDAO {

    public boolean guardar(CategoriaWeb categoria) throws SQLException {
        String sql =
            "INSERT INTO categoria_web(nombre, supabase_id) " +
            "VALUES (?, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, categoria.getNombre());
            ps.setObject(2, categoria.getSupabaseId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(CategoriaWeb categoria) throws SQLException {
        String sql =
            "UPDATE categoria_web " +
            "SET nombre=?, supabase_id=? " +
            "WHERE id_categoria=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, categoria.getNombre());
            ps.setObject(2, categoria.getSupabaseId());
            ps.setInt(3, categoria.getIdCategoria());
            return ps.executeUpdate() > 0;
        }
    }

    public CategoriaWeb buscarPorId(int idCategoria) throws SQLException {
        String sql =
            "SELECT * " +
            "FROM categoria_web " +
            "WHERE id_categoria=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCategoria);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    CategoriaWeb c = new CategoriaWeb();
                    c.setIdCategoria(rs.getInt("id_categoria"));
                    c.setNombre(rs.getString("nombre"));
                    c.setSupabaseId((Integer) rs.getObject("supabase_id"));
                    return c;
                }
            }
        }
        return null;
    }

    public CategoriaWeb buscarPorNombre(String nombre) throws SQLException {
        String sql =
            "SELECT * " +
            "FROM categoria_web " +
            "WHERE UPPER(nombre)=UPPER(?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    CategoriaWeb c = new CategoriaWeb();
                    c.setIdCategoria(rs.getInt("id_categoria"));
                    c.setNombre(rs.getString("nombre"));
                    c.setSupabaseId((Integer) rs.getObject("supabase_id"));
                    return c;
                }
            }
        }
        return null;
    }
    
    public List<CategoriaWeb> listar() throws SQLException {
        List<CategoriaWeb> lista = new ArrayList<>();
        String sql =
            "SELECT * " +
            "FROM categoria_web " +
            "ORDER BY nombre";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CategoriaWeb c = new CategoriaWeb();
                c.setIdCategoria(rs.getInt("id_categoria"));
                c.setNombre(rs.getString("nombre"));
                c.setSupabaseId((Integer) rs.getObject("supabase_id"));
                lista.add(c);
            }
        }
        return lista;
    }

    public boolean existeNombre(String nombre) throws SQLException {
        String sql =
            "SELECT COUNT(*) " +
            "FROM categoria_web " +
            "WHERE UPPER(nombre)=UPPER(?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean tieneProductosAsociados(int idCategoria) throws SQLException {
        String sql =
            "SELECT COUNT(*) " +
            "FROM producto_web " +
            "WHERE categoria_web_id=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCategoria);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    public boolean guardarYSincronizar(CategoriaWeb categoria)
        throws Exception {
        SupabaseSyncService sync =
                new SupabaseSyncService();
        Long supabaseId =
                sync.insertarCategoriaYRetornarId(
                        categoria.getNombre()
                );
        categoria.setSupabaseId(
                supabaseId.intValue()
        );
        return guardar(categoria);
    }
    
    public boolean actualizarYSincronizar(
        CategoriaWeb categoria
    ) throws Exception {
        CategoriaWeb actual =
                buscarPorId(
                    categoria.getIdCategoria()
                );
        if (actual == null) {
            throw new Exception(
                "Categoría no encontrada."
            );
        }
        if (actual.getSupabaseId() != null) {

            SupabaseSyncService sync =
                    new SupabaseSyncService();

            sync.actualizarCategoria(
                    actual.getSupabaseId(),
                    categoria.getNombre()
            );
        }
        categoria.setSupabaseId(
                actual.getSupabaseId()
        );
        return actualizar(categoria);
    }
}