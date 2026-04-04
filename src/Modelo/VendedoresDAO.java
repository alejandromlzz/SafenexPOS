package Modelo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VendedoresDAO {

    public boolean insertar(Vendedores v) {
        String sql = """
            INSERT INTO vendedores (nombre, apellido, documento, telefono, email, direccion, comision_pct, activo)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getNombre()); ps.setString(2, v.getApellido());
            ps.setString(3, v.getDocumento()); ps.setString(4, v.getTelefono());
            ps.setString(5, v.getEmail()); ps.setString(6, v.getDireccion());
            ps.setDouble(7, v.getComisionPct()); ps.setBoolean(8, v.isActivo());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) v.setIdVendedor(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar vendedor: " + e.getMessage());
        }
        return false;
    }

    public List<Vendedores> obtenerTodos() {
        return obtenerPorFiltro("SELECT * FROM vendedores ORDER BY nombre");
    }

    public List<Vendedores> obtenerActivos() {
        return obtenerPorFiltro("SELECT * FROM vendedores WHERE activo = true ORDER BY nombre");
    }

    private List<Vendedores> obtenerPorFiltro(String sql) {
        List<Vendedores> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(extraer(rs));
        } catch (SQLException e) {
            System.err.println("Error al obtener vendedores: " + e.getMessage());
        }
        return lista;
    }

    public Vendedores obtenerPorId(int id) {
        String sql = "SELECT * FROM vendedores WHERE id_vendedor = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return extraer(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener vendedor: " + e.getMessage());
        }
        return null;
    }

    public List<String> obtenerNombres() {
        return obtenerNombresInterno(true);
    }

    public List<String> obtenerNombresSinTodos() {
        return obtenerNombresInterno(false);
    }

    private List<String> obtenerNombresInterno(boolean conTodos) {
        List<String> lista = new ArrayList<>();
        if (conTodos) lista.add("TODOS");
        String sql = "SELECT nombre || ' ' || apellido AS nombre_completo FROM vendedores WHERE activo = true ORDER BY nombre";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(rs.getString("nombre_completo"));
        } catch (SQLException e) {
            System.err.println("Error al obtener nombres vendedores: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizar(Vendedores v) {
        String sql = """
            UPDATE vendedores
               SET nombre=?, apellido=?, documento=?, telefono=?,
                   email=?, direccion=?, comision_pct=?, activo=?
             WHERE id_vendedor=?
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getNombre()); ps.setString(2, v.getApellido());
            ps.setString(3, v.getDocumento()); ps.setString(4, v.getTelefono());
            ps.setString(5, v.getEmail()); ps.setString(6, v.getDireccion());
            ps.setDouble(7, v.getComisionPct()); ps.setBoolean(8, v.isActivo());
            ps.setInt(9, v.getIdVendedor());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar vendedor: " + e.getMessage());
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM vendedores WHERE id_vendedor = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar vendedor: " + e.getMessage());
        }
        return false;
    }

    private Vendedores extraer(ResultSet rs) throws SQLException {
        Vendedores v = new Vendedores();
        v.setIdVendedor(rs.getInt("id_vendedor"));
        v.setNombre(rs.getString("nombre")); v.setApellido(rs.getString("apellido"));
        v.setDocumento(rs.getString("documento")); v.setTelefono(rs.getString("telefono"));
        v.setEmail(rs.getString("email")); v.setDireccion(rs.getString("direccion"));
        v.setComisionPct(rs.getDouble("comision_pct")); v.setActivo(rs.getBoolean("activo"));
        Timestamp creado = rs.getTimestamp("creado_en");
        if (creado != null) v.setCreadoEn(creado.toLocalDateTime());
        Timestamp actualizado = rs.getTimestamp("actualizado_en");
        if (actualizado != null) v.setActualizadoEn(actualizado.toLocalDateTime());
        return v;
    }
}