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

    /*===== REGISTRAR CLIENTE =====*/ 
    public boolean registrarCliente(Clientes c) {
        String sql = "INSERT INTO clientes (ruc_cedula, nombre, apellido, telefono, direccion, id_rol) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getRuc_cedula());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getApellido());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getDireccion());
            ps.setInt(6, c.getId_rol());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al registrar cliente: " + e.getMessage());
            return false;
        }
    }
    
    /*===== LISTAR TODOS CON ROL =====*/
    public List<Clientes> listarTodos() {
        List<Clientes> lista = new ArrayList<>();
        String sql = "SELECT c.*, r.nombre_rol, r.descuento_porcentaje FROM clientes c LEFT JOIN rol_cliente r ON c.id_rol = r.id_rol ORDER BY c.nombre";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(extraerCliente(rs));
        } catch (SQLException e) {
            System.err.println("Error listarTodos: " + e.getMessage());
        }
        return lista;
    }
    
    /*===== MODIFICAR CLIENTE =====*/
     public boolean modificarCliente(Clientes c) {
        String sql = "UPDATE clientes SET ruc_cedula=?, nombre=?, apellido=?, telefono=?, direccion=?, id_rol=? WHERE id_cliente=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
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
            System.err.println("Error al modificar cliente: " + e.getMessage());
            return false;
        }
    }
     
     /*===== ELIMINAR CLIENTE =====*/
    public boolean eliminarCliente(int id) {
        String sql = "DELETE FROM clientes WHERE id_cliente = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al eliminar cliente: " + e.getMessage());
            return false;
        }
    }
    
    /*===== BUSCAR POR ID =====*/
    public Clientes buscarPorId(int id) {
        String sql = "SELECT c.*, r.nombre_rol, r.descuento_porcentaje FROM clientes c LEFT JOIN rol_cliente r ON c.id_rol = r.id_rol WHERE c.id_cliente = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return extraerCliente(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error buscarPorId: " + e.getMessage());
        }
        return null;
    }
    
    /*===== BUSCAR POR RUC/CEDULA EXACTO =====*/
    public Clientes buscarPorRucCedula(String rucCedula) {
        String sql = "SELECT c.*, r.nombre_rol, r.descuento_porcentaje FROM clientes c LEFT JOIN rol_cliente r ON c.id_rol = r.id_rol WHERE c.ruc_cedula = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rucCedula);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return extraerCliente(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error buscarPorRucCedula: " + e.getMessage());
        }
        return null;
    }

    /*===== BUSCAR POR NOMBRE O ID =====*/
    public List<Clientes> buscarPorNombreOId(String texto) {
        List<Clientes> lista = new ArrayList<>();
        boolean esNumero = texto != null && texto.trim().matches("\\d+");
        String t = "%" + texto.trim() + "%";

        String sql = esNumero
            ? """
                SELECT id_cliente, ruc_cedula, nombre, apellido, telefono, direccion, id_rol
                  FROM clientes
                 WHERE id_cliente = ?
                 ORDER BY nombre LIMIT 50
              """
            : """
                SELECT id_cliente, ruc_cedula, nombre, apellido, telefono, direccion, id_rol
                  FROM clientes
                 WHERE nombre ILIKE ? OR apellido ILIKE ?
                    OR CONCAT(nombre,' ',apellido) ILIKE ?
                 ORDER BY nombre LIMIT 50
              """;

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (esNumero) {
                ps.setInt(1, Integer.parseInt(texto.trim()));
            } else {
                ps.setString(1, t);
                ps.setString(2, t);
                ps.setString(3, t);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(extraerClienteSimple(rs));
            }
        } catch (Exception e) {
            System.err.println("Error buscarPorNombreOId: " + e.getMessage());
        }
        return lista;
    }
    
    /*===== BUSCAR POR TELÉFONO =====*/
    public List<Clientes> buscarPorTelefonoLike(String telefono) {
        return buscarPorCampo("telefono", telefono);
    }
 
    /*===== BUSCAR POR DIRECCIÓN =====*/
    public List<Clientes> buscarPorDireccionLike(String direccion) {
        return buscarPorCampo("direccion", direccion);
    }
 
    /*===== BUSCAR POR RUC LIKE =====*/
    public List<Clientes> buscarPorRucLike(String ruc) {
        return buscarPorCampo("ruc_cedula", ruc);
    }
    
    private List<Clientes> buscarPorCampo(String campo, String valor) {
        List<Clientes> lista = new ArrayList<>();
        String sql = "SELECT id_cliente, ruc_cedula, nombre, apellido, telefono, direccion, id_rol FROM clientes WHERE " + campo + " ILIKE ? ORDER BY nombre LIMIT 50";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + valor.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(extraerClienteSimple(rs));
            }
        } catch (Exception e) {
            System.err.println("Error buscarPorCampo " + campo + ": " + e.getMessage());
        }
        return lista;
    }

    /*===== OBTENER PRECIO SEGÚN ROL =====*/
    public int obtenerPrecioSegunRol(int idProducto, int idRol) {
        String sql = "SELECT precio_especial FROM precio_por_rol WHERE id_producto = ? AND id_rol = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            ps.setInt(2, idRol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("precio_especial");
            }
        } catch (SQLException e) {
            System.err.println("Error obtenerPrecioSegunRol: " + e.getMessage());
        }
        return -1;
    }

    /*===== LISTAR ROLES =====*/
    public List<RolCliente> listarRoles() {
        List<RolCliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM rol_cliente";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RolCliente rol = new RolCliente();
                rol.setId_rol(rs.getInt("id_rol"));
                rol.setNombre_rol(rs.getString("nombre_rol"));
                rol.setDescuento_porcentaje(rs.getDouble("descuento_porcentaje"));
                lista.add(rol);
            }
        } catch (SQLException e) {
            System.err.println("Error listarRoles: " + e.getMessage());
        }
        return lista;
    }

    /*===== LISTAR CON ROL EN TABLA =====*/
    public DefaultTableModel listarConRol(DefaultTableModel modelo) {
        modelo.setRowCount(0);
        String sql = """
            SELECT c.id_cliente, c.ruc_cedula, c.nombre, c.apellido, c.telefono, c.direccion, r.nombre_rol AS rol
            FROM clientes c
            LEFT JOIN rol_cliente r ON c.id_rol = r.id_rol
            ORDER BY c.id_cliente DESC
        """;
        try (Connection con = Conexion.getConnection();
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

    /*===== BUSCAR POR RUC EXACTO =====*/
    public Clientes buscarPorRucCiExacto(String doc) {
        String sql = " SELECT id_cliente, ruc_cedula, nombre, apellido, telefono, direccion, id_rol FROM clientes WHERE ruc_cedula = ? LIMIT 1";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, doc);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return extraerClienteSimple(rs);
            }
        } catch (Exception e) {
            System.err.println("Error buscarPorRucCiExacto: " + e.getMessage());
        }
        return null;
    }

    /*===== AUXILIARES =====*/
    private Clientes extraerCliente(ResultSet rs) throws SQLException {
        Clientes c = extraerClienteSimple(rs);
        try {
            c.setNombreRol(rs.getString("nombre_rol"));
            c.setDescuentoPorcentaje(rs.getDouble("descuento_porcentaje"));
        } catch (SQLException e) {
            c.setNombreRol("OCASIONAL");
            c.setDescuentoPorcentaje(0.0);
        }
        return c;
    }
 
    private Clientes extraerClienteSimple(ResultSet rs) throws SQLException {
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