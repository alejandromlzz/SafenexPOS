package Modelo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VendedoresDAO {

    private final Connection connection;

    public VendedoresDAO() {
        this.connection = Conexion.getConnection();
    }

    // =========================
    // CREATE
    // =========================
    public boolean insertar(Vendedores v) {
        String sql = """
            INSERT INTO vendedores (nombre, apellido, documento, telefono, email, direccion, comision_pct, activo)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement pst = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, v.getNombre());
            pst.setString(2, v.getApellido());
            pst.setString(3, v.getDocumento());
            pst.setString(4, v.getTelefono());
            pst.setString(5, v.getEmail());
            pst.setString(6, v.getDireccion());
            pst.setDouble(7, v.getComisionPct());
            pst.setBoolean(8, v.isActivo());

            int filas = pst.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) v.setIdVendedor(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar vendedor: " + e.getMessage());
        }
        return false;
    }

    // =========================
    // READ - todos
    // =========================
    public List<Vendedores> obtenerTodos() {
        List<Vendedores> lista = new ArrayList<>();
        String sql = "SELECT * FROM vendedores ORDER BY nombre";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(extraer(rs));
        } catch (SQLException e) {
            System.err.println("Error al obtener vendedores: " + e.getMessage());
        }
        return lista;
    }

    // =========================
    // READ - activos
    // =========================
    public List<Vendedores> obtenerActivos() {
        List<Vendedores> lista = new ArrayList<>();
        String sql = "SELECT * FROM vendedores WHERE activo = true ORDER BY nombre";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(extraer(rs));
        } catch (SQLException e) {
            System.err.println("Error al obtener vendedores activos: " + e.getMessage());
        }
        return lista;
    }

    // =========================
    // READ - por ID
    // =========================
    public Vendedores obtenerPorId(int id) {
        String sql = "SELECT * FROM vendedores WHERE id_vendedor = ?";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return extraer(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener vendedor: " + e.getMessage());
        }
        return null;
    }

    // =========================
    // READ - nombres para combo
    // =========================
    public List<String> obtenerNombres() {
        List<String> lista = new ArrayList<>();
        lista.add("TODOS");
        String sql = "SELECT nombre || ' ' || apellido AS nombre_completo FROM vendedores WHERE activo = true ORDER BY nombre";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(rs.getString("nombre_completo"));
        } catch (SQLException e) {
            System.err.println("Error al obtener nombres vendedores: " + e.getMessage());
        }
        return lista;
    }
    
    public List<String> obtenerNombresSinTodos() {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT nombre || ' ' || apellido AS nombre_completo FROM vendedores WHERE activo = true ORDER BY nombre";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(rs.getString("nombre_completo"));
        } catch (SQLException e) {
            System.err.println("Error al obtener nombres vendedores: " + e.getMessage());
        }
        return lista;
    }

    // =========================
    // UPDATE
    // =========================
    public boolean actualizar(Vendedores v) {
        String sql = """
            UPDATE vendedores
               SET nombre = ?, apellido = ?, documento = ?, telefono = ?,
                   email = ?, direccion = ?, comision_pct = ?, activo = ?
             WHERE id_vendedor = ?
        """;
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, v.getNombre());
            pst.setString(2, v.getApellido());
            pst.setString(3, v.getDocumento());
            pst.setString(4, v.getTelefono());
            pst.setString(5, v.getEmail());
            pst.setString(6, v.getDireccion());
            pst.setDouble(7, v.getComisionPct());
            pst.setBoolean(8, v.isActivo());
            pst.setInt(9, v.getIdVendedor());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar vendedor: " + e.getMessage());
        }
        return false;
    }

    // =========================
    // DELETE
    // =========================
    public boolean eliminar(int id) {
        String sql = "DELETE FROM vendedores WHERE id_vendedor = ?";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar vendedor: " + e.getMessage());
        }
        return false;
    }

    // =========================
    // ResultSet -> Vendedores
    // =========================
    private Vendedores extraer(ResultSet rs) throws SQLException {
        Vendedores v = new Vendedores();
        v.setIdVendedor(rs.getInt("id_vendedor"));
        v.setNombre(rs.getString("nombre"));
        v.setApellido(rs.getString("apellido"));
        v.setDocumento(rs.getString("documento"));
        v.setTelefono(rs.getString("telefono"));
        v.setEmail(rs.getString("email"));
        v.setDireccion(rs.getString("direccion"));
        v.setComisionPct(rs.getDouble("comision_pct"));
        v.setActivo(rs.getBoolean("activo"));

        Timestamp creado = rs.getTimestamp("creado_en");
        if (creado != null) v.setCreadoEn(creado.toLocalDateTime());

        Timestamp actualizado = rs.getTimestamp("actualizado_en");
        if (actualizado != null) v.setActualizadoEn(actualizado.toLocalDateTime());

        return v;
    }

    public void cerrarConexion() {
        try {
            if (connection != null) connection.close();
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexión: " + e.getMessage());
        }
    }
}