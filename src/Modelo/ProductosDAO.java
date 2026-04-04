package Modelo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductosDAO {

    // ======== AUXILIAR ========

    private Productos extraerProducto(ResultSet rs) throws SQLException {
        Productos pro = new Productos();
        pro.setId_producto(rs.getInt("id_producto"));
        pro.setCodigo_barra(rs.getString("codigo_barra"));
        pro.setNombre(rs.getString("nombre"));
        pro.setPrecio_compra(rs.getInt("precio_compra"));
        pro.setPrecio_venta(rs.getInt("precio_venta"));
        pro.setStock(rs.getInt("stock"));
        pro.setCategoria(rs.getString("categoria"));
        pro.setMarca(rs.getString("marca"));
        return pro;
    }

    // ======== CRUD ========

    public boolean registrarProducto(Productos pro) {
        String sql = """
            INSERT INTO productos (nombre, precio_compra, precio_venta, stock, categoria, marca, codigo_barra)
            VALUES (?,?,?,?,?,?,?)
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pro.getNombre()); ps.setInt(2, pro.getPrecio_compra());
            ps.setInt(3, pro.getPrecio_venta()); ps.setInt(4, pro.getStock());
            ps.setString(5, pro.getCategoria()); ps.setString(6, pro.getMarca());
            ps.setString(7, pro.getCodigo_barra());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al registrar producto: " + e.getMessage());
            return false;
        }
    }

    public List<Productos> listarProductos() {
        List<Productos> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos ORDER BY nombre";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(extraerProducto(rs));
        } catch (SQLException e) {
            System.err.println("Error al listar productos: " + e.getMessage());
        }
        return lista;
    }

    public boolean modificarProducto(Productos pro) {
        String sql = """
            UPDATE productos SET codigo_barra=?, nombre=?, precio_compra=?,
                   precio_venta=?, stock=?, categoria=?, marca=?
             WHERE id_producto=?
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pro.getCodigo_barra()); ps.setString(2, pro.getNombre());
            ps.setInt(3, pro.getPrecio_compra()); ps.setInt(4, pro.getPrecio_venta());
            ps.setInt(5, pro.getStock()); ps.setString(6, pro.getCategoria());
            ps.setString(7, pro.getMarca()); ps.setInt(8, pro.getId_producto());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al modificar producto: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarProducto(int id) {
        String sql = "DELETE FROM productos WHERE id_producto = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id); ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al eliminar producto: " + e.getMessage());
            return false;
        }
    }

    // ======== BÚSQUEDAS ========

    public Productos buscarPorCodigoBarra(String codigoBarra) {
        String sql = "SELECT * FROM productos WHERE codigo_barra = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoBarra);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return extraerProducto(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error buscarPorCodigoBarra: " + e.getMessage());
        }
        return null;
    }

    public Productos buscarPorId(int id) {
        String sql = "SELECT * FROM productos WHERE id_producto = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return extraerProducto(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error buscarPorId: " + e.getMessage());
        }
        return null;
    }

    public List<Productos> buscarPorNombreOId(String busqueda) {
        // Si es número, buscar por ID exacto primero
        if (busqueda != null && busqueda.trim().matches("\\d+")) {
            Productos pro = buscarPorId(Integer.parseInt(busqueda.trim()));
            if (pro != null) return List.of(pro);
        }
        return buscarPorCampo("nombre", busqueda);
    }

    public List<Productos> buscarProductosPorNombre(String nombre) {
        return buscarPorCampo("nombre", nombre);
    }

    public List<Productos> buscarPorCategoria(String categoria) {
        return buscarPorCampo("categoria", categoria);
    }

    public List<Productos> buscarPorMarca(String marca) {
        return buscarPorCampo("marca", marca);
    }

    private List<Productos> buscarPorCampo(String campo, String valor) {
        List<Productos> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE " + campo + " ILIKE ? ORDER BY nombre";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + valor + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(extraerProducto(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error buscarPorCampo " + campo + ": " + e.getMessage());
        }
        return lista;
    }

    // ======== STOCK ========

    public boolean actualizarStock(int idProducto, int cantidadVendida) {
        String sql = "UPDATE productos SET stock = stock - ? WHERE id_producto = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cantidadVendida); ps.setInt(2, idProducto);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error actualizarStock: " + e.getMessage());
            return false;
        }
    }

    public boolean verificarStock(int idProducto, int cantidad) {
        String sql = "SELECT stock FROM productos WHERE id_producto = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("stock") >= cantidad;
            }
        } catch (SQLException e) {
            System.err.println("Error verificarStock: " + e.getMessage());
        }
        return false;
    }

    // ======== PRECIOS POR ROL ========

    public Integer obtenerPrecioPorRol(int idProducto, int idRol) {
        // Precio especial específico
        String sqlEspecifico = """
            SELECT precio_especial FROM precio_por_rol
            WHERE id_producto = ? AND id_rol = ? LIMIT 1
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlEspecifico)) {
            ps.setInt(1, idProducto); ps.setInt(2, idRol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("precio_especial");
            }
        } catch (Exception e) {
            System.err.println("Error obtenerPrecioPorRol especifico: " + e.getMessage());
        }

        // Aplicar descuento del rol sobre precio_venta
        String sqlGeneral = "SELECT descuento_porcentaje FROM rol_cliente WHERE id_rol = ? LIMIT 1";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlGeneral)) {
            ps.setInt(1, idRol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double descuento = rs.getDouble("descuento_porcentaje");
                    if (descuento > 0) {
                        Productos pro = buscarPorId(idProducto);
                        if (pro != null) {
                            double precioConDescuento = pro.getPrecio_venta() * (1 - descuento / 100.0);
                            double margenMinimo = obtenerMargenMinimo();
                            double pisoMinimo = pro.getPrecio_compra() * (1 + margenMinimo / 100.0);
                            return (int) Math.round(Math.max(precioConDescuento, pisoMinimo));
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error obtenerPrecioPorRol general: " + e.getMessage());
        }
        return null;
    }

    public double obtenerMargenMinimo() {
        String sql = "SELECT margen_minimo FROM config_precios WHERE id_config = 1";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) {
            System.err.println("Error obtenerMargenMinimo: " + e.getMessage());
        }
        return 30.0;
    }

    // ======== OTROS ========

    public int obtenerSiguienteNumeroCompra() {
        String sql = "SELECT COALESCE(MAX(id_compra), 0) + 1 FROM compras";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            System.err.println("Error obteniendo numero compra: " + e.getMessage());
        }
        return 1;
    }
}