package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class ClientesDAO {

    Conexion cn = new Conexion();
    Connection con;
    PreparedStatement ps;

    // ========== REGISTRAR CLIENTE ==========
    public boolean registrarCliente(Clientes c) {
        String sql = "INSERT INTO clientes (ruc_cedula, nombre, apellido, telefono, direccion, id_rol) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, c.getRuc_cedula());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getApellido());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getDireccion());
            ps.setInt(6, c.getId_rol());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al registrar cliente: " + e.toString());
            return false;
        } finally {
            try { if (con != null) con.close(); }
            catch (SQLException e) { System.out.println(e.toString()); }
        }
    }

    // ========== LISTAR TODOS CON ROL ==========
    public List<Clientes> listarTodos() {
        List<Clientes> lista = new ArrayList<>();
        String sql = "SELECT c.*, r.nombre_rol, r.descuento_porcentaje " +
                     "FROM clientes c " +
                     "LEFT JOIN rol_cliente r ON c.id_rol = r.id_rol " +
                     "ORDER BY c.nombre";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(extraerCliente(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error listarTodos: " + e.toString());
        } finally {
            try { if (con != null) con.close(); }
            catch (SQLException e) { System.out.println(e.toString()); }
        }
        return lista;
    }

    // ========== MODIFICAR CLIENTE ==========
    public boolean modificarCliente(Clientes c) {
        String sql = "UPDATE clientes SET ruc_cedula=?, nombre=?, apellido=?, " +
                     "telefono=?, direccion=?, id_rol=? WHERE id_cliente=?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, c.getRuc_cedula());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getApellido());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getDireccion());
            ps.setInt(6, c.getId_rol());
            ps.setInt(7, c.getId_cliente());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al modificar: " + e.toString());
            return false;
        } finally {
            try { if (con != null) con.close(); }
            catch (SQLException e) { System.out.println(e.toString()); }
        }
    }

    // ========== ELIMINAR CLIENTE ==========
    public boolean eliminarCliente(int id) {
        String sql = "DELETE FROM clientes WHERE id_cliente = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar: " + e.toString());
            return false;
        } finally {
            try { if (con != null) con.close(); }
            catch (SQLException e) { System.out.println(e.toString()); }
        }
    }

    // ========== BUSCAR POR ID ==========
    public Clientes buscarPorId(int id) {
        Clientes cliente = null;
        String sql = "SELECT c.*, r.nombre_rol, r.descuento_porcentaje " +
                     "FROM clientes c " +
                     "LEFT JOIN rol_cliente r ON c.id_rol = r.id_rol " +
                     "WHERE c.id_cliente = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                cliente = extraerCliente(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error buscarPorId: " + e.toString());
        } finally {
            try { if (con != null) con.close(); }
            catch (SQLException e) { System.out.println(e.toString()); }
        }
        return cliente;
    }

    // ========== BUSCAR POR RUC/CEDULA EXACTO ==========
    public Clientes buscarPorRucCedula(String rucCedula) {
        Clientes cliente = null;
        String sql = "SELECT c.*, r.nombre_rol, r.descuento_porcentaje " +
                     "FROM clientes c " +
                     "LEFT JOIN rol_cliente r ON c.id_rol = r.id_rol " +
                     "WHERE c.ruc_cedula = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, rucCedula);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                cliente = extraerCliente(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error buscarPorRucCedula: " + e.toString());
        } finally {
            try { if (con != null) con.close(); }
            catch (SQLException e) { System.out.println(e.toString()); }
        }
        return cliente;
    }

    // ========== BUSCAR POR NOMBRE (puede retornar varios) ==========
    public List<Clientes> buscarPorNombre(String nombre) {
        List<Clientes> lista = new ArrayList<>();
        String sql = "SELECT c.*, r.nombre_rol, r.descuento_porcentaje " +
                     "FROM clientes c " +
                     "LEFT JOIN rol_cliente r ON c.id_rol = r.id_rol " +
                     "WHERE CONCAT(c.nombre, ' ', c.apellido) LIKE ? " +
                     "ORDER BY c.nombre, c.apellido " +
                     "LIMIT 50";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, "%" + nombre + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(extraerCliente(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error buscarPorNombre: " + e.toString());
        } finally {
            try { if (con != null) con.close(); }
            catch (SQLException e) { System.out.println(e.toString()); }
        }
        return lista;
    }

    // ========== BUSCAR CLIENTE (por ID, RUC o nombre exacto/like) ==========
    public Clientes buscarCliente(String busqueda) {
        Clientes cliente = null;

        // Intentar por ID primero
        try {
            int id = Integer.parseInt(busqueda);
            cliente = buscarPorId(id);
        } catch (NumberFormatException e) {
            // No es número, buscar por RUC/Cédula exacto
            cliente = buscarPorRucCedula(busqueda);
        }

        return cliente;
    }

    // ============================================================
    // ✅ MÉTODOS NUEVOS PARA FrmVenta (lo que vos pediste)
    // ============================================================

    // TXT CLIENTE: buscar por ID o por nombre/apellido (LIKE)
    public List<Clientes> buscarPorNombreOId(String texto) {
        List<Clientes> lista = new ArrayList<>();

        boolean esNumero = texto != null && texto.trim().matches("\\d+");
        String t = "%" + texto.trim() + "%";

        String sql = esNumero
            ? """
                SELECT id_cliente, ruc_cedula, nombre, apellido, telefono, direccion, id_rol
                FROM clientes
                WHERE id_cliente = ? OR nombre LIKE ? OR apellido LIKE ? OR CONCAT(nombre,' ',apellido) LIKE ?
                ORDER BY nombre, apellido
                LIMIT 50
              """
            : """
                SELECT id_cliente, ruc_cedula, nombre, apellido, telefono, direccion, id_rol
                FROM clientes
                WHERE nombre LIKE ? OR apellido LIKE ? OR CONCAT(nombre,' ',apellido) LIKE ?
                ORDER BY nombre, apellido
                LIMIT 50
              """;

        try (Connection con = new Conexion().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int idx = 1;

            if (esNumero) {
                ps.setInt(idx++, Integer.parseInt(texto.trim()));
            }

            ps.setString(idx++, t);
            ps.setString(idx++, t);
            ps.setString(idx++, t);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Clientes c = new Clientes();
                    c.setId_cliente(rs.getInt("id_cliente"));
                    c.setRuc_cedula(rs.getString("ruc_cedula"));
                    c.setNombre(rs.getString("nombre"));
                    c.setApellido(rs.getString("apellido"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setDireccion(rs.getString("direccion"));
                    c.setId_rol(rs.getInt("id_rol"));
                    lista.add(c);
                }
            }

        } catch (Exception e) {
            System.out.println("Error buscarPorNombreOId: " + e);
        }

        return lista;
    }

    // TXT TELEFONO: buscar por teléfono (LIKE)
    public List<Clientes> buscarPorTelefonoLike(String telefono) {
        List<Clientes> lista = new ArrayList<>();

        String sql = """
            SELECT id_cliente, ruc_cedula, nombre, apellido, telefono, direccion, id_rol
            FROM clientes
            WHERE telefono LIKE ?
            ORDER BY nombre, apellido
            LIMIT 50
        """;

        try (Connection con = new Conexion().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + telefono.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Clientes c = new Clientes();
                    c.setId_cliente(rs.getInt("id_cliente"));
                    c.setRuc_cedula(rs.getString("ruc_cedula"));
                    c.setNombre(rs.getString("nombre"));
                    c.setApellido(rs.getString("apellido"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setDireccion(rs.getString("direccion"));
                    c.setId_rol(rs.getInt("id_rol"));
                    lista.add(c);
                }
            }

        } catch (Exception e) {
            System.out.println("Error buscarPorTelefonoLike: " + e);
        }

        return lista;
    }

    // TXT DIRECCION: buscar por dirección (LIKE)
    public List<Clientes> buscarPorDireccionLike(String direccion) {
        List<Clientes> lista = new ArrayList<>();

        String sql = """
            SELECT id_cliente, ruc_cedula, nombre, apellido, telefono, direccion, id_rol
            FROM clientes
            WHERE direccion LIKE ?
            ORDER BY nombre, apellido
            LIMIT 50
        """;

        try (Connection con = new Conexion().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + direccion.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Clientes c = new Clientes();
                    c.setId_cliente(rs.getInt("id_cliente"));
                    c.setRuc_cedula(rs.getString("ruc_cedula"));
                    c.setNombre(rs.getString("nombre"));
                    c.setApellido(rs.getString("apellido"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setDireccion(rs.getString("direccion"));
                    c.setId_rol(rs.getInt("id_rol"));
                    lista.add(c);
                }
            }

        } catch (Exception e) {
            System.out.println("Error buscarPorDireccionLike: " + e);
        }

        return lista;
    }

    // TXT RUC/CI: buscar por ruc/ci (LIKE)
    public List<Clientes> buscarPorRucLike(String ruc) {
        List<Clientes> lista = new ArrayList<>();

        String sql = """
            SELECT id_cliente, ruc_cedula, nombre, apellido, telefono, direccion, id_rol
            FROM clientes
            WHERE ruc_cedula LIKE ?
            ORDER BY nombre, apellido
            LIMIT 50
        """;

        try (Connection con = new Conexion().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + ruc.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Clientes c = new Clientes();
                    c.setId_cliente(rs.getInt("id_cliente"));
                    c.setRuc_cedula(rs.getString("ruc_cedula"));
                    c.setNombre(rs.getString("nombre"));
                    c.setApellido(rs.getString("apellido"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setDireccion(rs.getString("direccion"));
                    c.setId_rol(rs.getInt("id_rol"));
                    lista.add(c);
                }
            }

        } catch (Exception e) {
            System.out.println("Error buscarPorRucLike: " + e);
        }

        return lista;
    }

    // ============================================================
    // FIN MÉTODOS NUEVOS
    // ============================================================

    // ========== OBTENER PRECIO SEGÚN ROL ==========
    public int obtenerPrecioSegunRol(int idProducto, int idRol) {
        String sql = "SELECT precio_especial FROM precio_por_rol " +
                     "WHERE id_producto = ? AND id_rol = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idProducto);
            ps.setInt(2, idRol);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("precio_especial");
            }
        } catch (SQLException e) {
            System.out.println("Error obtenerPrecioSegunRol: " + e.toString());
        } finally {
            try { if (con != null) con.close(); }
            catch (SQLException e) { System.out.println(e.toString()); }
        }
        return -1;
    }

    // ========== LISTAR ROLES (para el JComboBox) ==========
    public List<RolCliente> listarRoles() {
        List<RolCliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM rol_cliente";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                RolCliente rol = new RolCliente();
                rol.setId_rol(rs.getInt("id_rol"));
                rol.setNombre_rol(rs.getString("nombre_rol"));
                rol.setDescripcion(rs.getString("descripcion"));
                rol.setDescuento_porcentaje(rs.getDouble("descuento_porcentaje"));
                lista.add(rol);
            }
        } catch (SQLException e) {
            System.out.println("Error listarRoles: " + e.toString());
        } finally {
            try { if (con != null) con.close(); }
            catch (SQLException e) { System.out.println(e.toString()); }
        }
        return lista;
    }

    // ========== MÉTODO AUXILIAR: EXTRAER CLIENTE DEL RESULTSET ==========
    private Clientes extraerCliente(ResultSet rs) throws SQLException {
        Clientes c = new Clientes();
        c.setId_cliente(rs.getInt("id_cliente"));
        c.setRuc_cedula(rs.getString("ruc_cedula"));
        c.setNombre(rs.getString("nombre"));
        c.setApellido(rs.getString("apellido"));
        c.setTelefono(rs.getString("telefono"));
        c.setDireccion(rs.getString("direccion"));
        c.setId_rol(rs.getInt("id_rol"));

        try {
            c.setNombreRol(rs.getString("nombre_rol"));
            c.setDescuentoPorcentaje(rs.getDouble("descuento_porcentaje"));
        } catch (SQLException e) {
            c.setNombreRol("OCASIONAL");
            c.setDescuentoPorcentaje(0.0);
        }

        return c;
    }

    // ==================== TU LISTADO CON ROL (tal cual) ====================
    public DefaultTableModel listarConRol(DefaultTableModel modelo) {

        modelo.setRowCount(0);

        String sql = """
        SELECT c.id_cliente, c.ruc_cedula, c.nombre, c.apellido,
               c.telefono, c.direccion,
               r.nombre_rol AS rol
        FROM clientes c
        LEFT JOIN rol_cliente r ON c.id_rol = r.id_rol
        ORDER BY c.id_cliente DESC
        """;

        try (Connection con = new Conexion().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id_cliente"),
                    rs.getString("ruc_cedula"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("telefono"),
                    rs.getString("direccion"),
                    rs.getString("rol")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }

        return modelo;
    }

    // ==================== TU MÉTODO EXACTO (lo dejo por si ya lo usás) ====================
    public Clientes buscarPorRucCiExacto(String doc) {
        String sql = """
            SELECT id_cliente, ruc_cedula, nombre, apellido, telefono, direccion, id_rol
            FROM clientes
            WHERE ruc_cedula = ?
            LIMIT 1
        """;

        try (Connection con = new Conexion().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, doc);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Clientes c = new Clientes();
                    c.setId_cliente(rs.getInt("id_cliente"));
                    c.setRuc_cedula(rs.getString("ruc_cedula"));
                    c.setNombre(rs.getString("nombre"));
                    c.setApellido(rs.getString("apellido"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setDireccion(rs.getString("direccion"));
                    c.setId_rol(rs.getInt("id_rol"));
                    return c;
                }
            }
        } catch (Exception e) {
            System.out.println("Error buscarPorRucCiExacto: " + e);
        }
        return null;
    }

    // ==================== TU MÉTODO LIKE GENERAL (lo dejo también) ====================
    public List<Clientes> buscarClientesLike(String texto) {
        List<Clientes> lista = new ArrayList<>();

        String sql = """
            SELECT id_cliente, ruc_cedula, nombre, apellido, telefono, direccion
            FROM clientes
            WHERE nombre LIKE ? OR apellido LIKE ? OR ruc_cedula LIKE ?
            ORDER BY nombre, apellido
            LIMIT 50
        """;

        try (Connection con = new Conexion().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String t = "%" + texto + "%";
            ps.setString(1, t);
            ps.setString(2, t);
            ps.setString(3, t);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Clientes c = new Clientes();
                    c.setId_cliente(rs.getInt("id_cliente"));
                    c.setRuc_cedula(rs.getString("ruc_cedula"));
                    c.setNombre(rs.getString("nombre"));
                    c.setApellido(rs.getString("apellido"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setDireccion(rs.getString("direccion"));
                    lista.add(c);
                }
            }
        } catch (Exception e) {
            System.out.println("Error buscarClientesLike: " + e);
        }

        return lista;
    }
}
