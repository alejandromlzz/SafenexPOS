package Modelo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProveedoresDAO {

    private final Connection connection;

    public ProveedoresDAO() {
        this.connection = Conexion.getConnection();
    }

    public boolean insertar(Proveedores p) {
        String sql = """
                        INSERT INTO proveedores (nombre, ruc, telefono, direccion, activo,
                                                 creado_por, sesion_creacion)
                        VALUES (?, ?, ?, ?, TRUE, ?, ?)
                    """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getRuc());
            ps.setString(3, p.getTelefono());
            ps.setString(4, p.getDireccion());
            ps.setString(5, Modelo.SesionUsuario.getNombreCompleto());
            ps.setInt(6, Modelo.SesionUsuario.getUsuarioActual().getId_usuario());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar proveedor: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizar(Proveedores p) {
        String sql = """
                        UPDATE proveedores 
                           SET nombre=?, ruc=?, telefono=?, direccion=?,
                               actualizado_en=NOW(), actualizado_por=?, sesion_actualizacion=?
                         WHERE id_proveedor=?
                    """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getRuc());
            ps.setString(3, p.getTelefono());
            ps.setString(4, p.getDireccion());
            ps.setInt(5, p.getIdProveedor());
            ps.setString(5, Modelo.SesionUsuario.getNombreCompleto());
            ps.setInt(6, Modelo.SesionUsuario.getUsuarioActual().getId_usuario());
            ps.setInt(7, p.getIdProveedor());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar proveedor: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int idProveedor) {
        String sql = "DELETE FROM proveedores WHERE id_proveedor=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idProveedor);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar proveedor: " + e.getMessage());
            return false;
        }
    }

    public List<Proveedores> obtenerTodos() {
        List<Proveedores> lista = new ArrayList<>();
        String sql = "SELECT * FROM proveedores WHERE activo=TRUE ORDER BY nombre";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(extraer(rs));
        } catch (SQLException e) {
            System.err.println("Error al listar proveedores: " + e.getMessage());
        }
        return lista;
    }

    private Proveedores extraer(ResultSet rs) throws SQLException {
        Proveedores p = new Proveedores();
        p.setIdProveedor(rs.getInt("id_proveedor"));
        p.setNombre(rs.getString("nombre"));
        p.setRuc(rs.getString("ruc"));
        p.setTelefono(rs.getString("telefono"));
        p.setDireccion(rs.getString("direccion"));
        p.setActivo(rs.getBoolean("activo"));
        return p;
    }
}