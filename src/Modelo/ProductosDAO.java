package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.ResultSet;

public class ProductosDAO {
    
    Connection connection;
    PreparedStatement ps;

    public boolean registrarProducto(Productos pro) {
        String sql = "INSERT INTO productos (nombre, precio_compra, precio_venta, stock, categoria, marca, codigo_barra) VALUES (?,?,?,?,?,?,?)";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);

            ps.setString(1, pro.getNombre());
            ps.setInt(2, pro.getPrecio_compra());
            ps.setInt(3, pro.getPrecio_venta());
            ps.setInt(4, pro.getStock());
            ps.setString(5, pro.getCategoria());
            ps.setString(6, pro.getMarca());
            ps.setString(7, pro.getCodigo_barra());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al registrar: " + e.toString());
            return false;
        } finally {
            try {
                connection.close();
            } catch (SQLException e) {
                System.out.println(e.toString());
            }
        }
    }
    
    public List listarProductos() {
        List<Productos> listaPro = new ArrayList();
        String sql = "SELECT * FROM productos";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Productos pro = new Productos();
                pro.setId_producto(rs.getInt("id_producto"));
                pro.setCodigo_barra(rs.getString("codigo_barra"));
                pro.setNombre(rs.getString("nombre"));
                pro.setPrecio_compra(rs.getInt("precio_compra"));
                pro.setPrecio_venta(rs.getInt("precio_venta"));
                pro.setStock(rs.getInt("stock"));
                pro.setCategoria(rs.getString("categoria"));
                pro.setMarca(rs.getString("marca"));
                listaPro.add(pro);
            }
        } catch (SQLException e) {
            System.out.println(e.toString());
        }
        return listaPro;
    }
    
    public boolean modificarProducto(Productos pro) {
        String sql = "UPDATE productos SET codigo_barra=?, nombre=?, precio_compra=?, precio_venta=?, stock=?, categoria=?, marca=? WHERE id_producto=?";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);

            ps.setString(1, pro.getCodigo_barra());
            ps.setString(2, pro.getNombre());
            ps.setInt(3, pro.getPrecio_compra());
            ps.setInt(4, pro.getPrecio_venta());
            ps.setInt(5, pro.getStock());
            ps.setString(6, pro.getCategoria());
            ps.setString(7, pro.getMarca());
            ps.setInt(8, pro.getId_producto());

            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.toString());
            return false;
        } finally {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.out.println(e.toString());
            }
        }
    }
    
    public boolean eliminarProducto(int id) {
        String sql = "DELETE FROM productos WHERE id_producto = ?";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar: " + e.toString());
            return false;
        } finally {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.out.println(e.toString());
            }
        }
    }
    
    // ============= NUEVOS MÉTODOS PARA BUSCAR PRODUCTOS =============
    
    /**
     * Buscar producto por código de barra
     * @param codigoBarra - Código de barra del producto
     * @return Objeto Productos o null si no se encuentra
     */
    public Productos buscarPorCodigoBarra(String codigoBarra) {
        Productos pro = null;
        String sql = "SELECT * FROM productos WHERE codigo_barra = ?";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);
            ps.setString(1, codigoBarra);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                pro = new Productos();
                pro.setId_producto(rs.getInt("id_producto"));
                pro.setCodigo_barra(rs.getString("codigo_barra"));
                pro.setNombre(rs.getString("nombre"));
                pro.setPrecio_compra(rs.getInt("precio_compra"));
                pro.setPrecio_venta(rs.getInt("precio_venta"));
                pro.setStock(rs.getInt("stock"));
                pro.setCategoria(rs.getString("categoria"));
                pro.setMarca(rs.getString("marca"));
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar por código de barra: " + e.toString());
        } finally {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.out.println(e.toString());
            }
        }
        return pro;
    }
    
    /**
     * Buscar producto por ID
     * @param id - ID del producto
     * @return Objeto Productos o null si no se encuentra
     */
    public Productos buscarPorId(int id) {
        Productos pro = null;
        String sql = "SELECT * FROM productos WHERE id_producto = ?";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                pro = new Productos();
                pro.setId_producto(rs.getInt("id_producto"));
                pro.setCodigo_barra(rs.getString("codigo_barra"));
                pro.setNombre(rs.getString("nombre"));
                pro.setPrecio_compra(rs.getInt("precio_compra"));
                pro.setPrecio_venta(rs.getInt("precio_venta"));
                pro.setStock(rs.getInt("stock"));
                pro.setCategoria(rs.getString("categoria"));
                pro.setMarca(rs.getString("marca"));
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar por ID: " + e.toString());
        } finally {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.out.println(e.toString());
            }
        }
        return pro;
    }
    
    /**
 * Buscar producto por código de barra, ID o nombre
 * Método inteligente que decide cómo buscar
 */
    public Productos buscarProducto(String busqueda) {
        Productos pro = null;

        // Primero intentar por código de barra (más específico)
        pro = buscarPorCodigoBarra(busqueda);

        // Si no encuentra, intentar como ID
        if (pro == null) {
            try {
                int id = Integer.parseInt(busqueda);
                pro = buscarPorId(id);
            } catch (NumberFormatException e) {
                // No es un número, continuar
            }
        }

        // Si aún no encuentra, buscar por nombre (retorna null para manejarlo después)
        return pro;
    }
    
    /**
     * Buscar producto por nombre (búsqueda aproximada)
     * @param nombre - Nombre del producto (puede ser parcial)
     * @return Primer producto que coincida o null
     */
    public Productos buscarPorNombre(String nombre) {
        Productos pro = null;
        String sql = "SELECT * FROM productos WHERE nombre LIKE ? LIMIT 1";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);
            ps.setString(1, "%" + nombre + "%");
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                pro = new Productos();
                pro.setId_producto(rs.getInt("id_producto"));
                pro.setCodigo_barra(rs.getString("codigo_barra"));
                pro.setNombre(rs.getString("nombre"));
                pro.setPrecio_compra(rs.getInt("precio_compra"));
                pro.setPrecio_venta(rs.getInt("precio_venta"));
                pro.setStock(rs.getInt("stock"));
                pro.setCategoria(rs.getString("categoria"));
                pro.setMarca(rs.getString("marca"));
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar por nombre: " + e.toString());
        } finally {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.out.println(e.toString());
            }
        }
        return pro;
    }
    
    /**
     * Actualizar stock del producto después de una venta
     * @param idProducto - ID del producto
     * @param cantidadVendida - Cantidad a restar del stock
     * @return true si se actualizó correctamente
     */
    public boolean actualizarStock(int idProducto, int cantidadVendida) {
        String sql = "UPDATE productos SET stock = stock - ? WHERE id_producto = ?";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);
            ps.setInt(1, cantidadVendida);
            ps.setInt(2, idProducto);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al actualizar stock: " + e.toString());
            return false;
        } finally {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.out.println(e.toString());
            }
        }
    }
    
    /**
     * Verificar si hay stock disponible
     * @param idProducto - ID del producto
     * @param cantidad - Cantidad requerida
     * @return true si hay stock suficiente
     */
    public boolean verificarStock(int idProducto, int cantidad) {
        String sql = "SELECT stock FROM productos WHERE id_producto = ?";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);
            ps.setInt(1, idProducto);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                int stockActual = rs.getInt("stock");
                return stockActual >= cantidad;
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar stock: " + e.toString());
        } finally {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.out.println(e.toString());
            }
        }
        return false;
    }
    
    /**
    * Buscar múltiples productos por nombre (para cuando hay coincidencias)
    * @param nombre - Nombre del producto (puede ser parcial)
    * @return Lista de productos que coinciden
    */
   public List<Productos> buscarProductosPorNombre(String nombre) {
       List<Productos> listaProductos = new ArrayList<>();
       String sql = "SELECT * FROM productos WHERE nombre LIKE ?";
       try {
           connection = Conexion.getConnection();
           ps = connection.prepareStatement(sql);
           ps.setString(1, "%" + nombre + "%");
           ResultSet rs = ps.executeQuery();

           while (rs.next()) {
               Productos pro = new Productos();
               pro.setId_producto(rs.getInt("id_producto"));
               pro.setCodigo_barra(rs.getString("codigo_barra"));
               pro.setNombre(rs.getString("nombre"));
               pro.setPrecio_compra(rs.getInt("precio_compra"));
               pro.setPrecio_venta(rs.getInt("precio_venta"));
               pro.setStock(rs.getInt("stock"));
               pro.setCategoria(rs.getString("categoria"));
               pro.setMarca(rs.getString("marca"));
               listaProductos.add(pro);
           }
       } catch (SQLException e) {
           System.out.println("Error al buscar productos por nombre: " + e.toString());
       } finally {
           try {
               if (connection != null) connection.close();
           } catch (SQLException e) {
               System.out.println(e.toString());
           }
       }
       return listaProductos;
   }
   
   /**
    * Buscar productos por categoría
    */
   public List<Productos> buscarPorCategoria(String categoria) {
       List<Productos> listaProductos = new ArrayList<>();
       String sql = "SELECT * FROM productos WHERE categoria LIKE ?";
       try {
           connection = Conexion.getConnection();
           ps = connection.prepareStatement(sql);
           ps.setString(1, "%" + categoria + "%");
           ResultSet rs = ps.executeQuery();

           while (rs.next()) {
               Productos pro = new Productos();
               pro.setId_producto(rs.getInt("id_producto"));
               pro.setCodigo_barra(rs.getString("codigo_barra"));
               pro.setNombre(rs.getString("nombre"));
               pro.setPrecio_compra(rs.getInt("precio_compra"));
               pro.setPrecio_venta(rs.getInt("precio_venta"));
               pro.setStock(rs.getInt("stock"));
               pro.setCategoria(rs.getString("categoria"));
               pro.setMarca(rs.getString("marca"));
               listaProductos.add(pro);
           }
       } catch (SQLException e) {
           System.out.println("Error al buscar por categoría: " + e.toString());
       } finally {
           try {
               if (connection != null) connection.close();
           } catch (SQLException e) {
               System.out.println(e.toString());
           }
       }
       return listaProductos;
   }

   /**
    * Buscar productos por marca
    */
   public List<Productos> buscarPorMarca(String marca) {
       List<Productos> listaProductos = new ArrayList<>();
       String sql = "SELECT * FROM productos WHERE marca LIKE ?";
       try {
           connection = Conexion.getConnection();
           ps = connection.prepareStatement(sql);
           ps.setString(1, "%" + marca + "%");
           ResultSet rs = ps.executeQuery();

           while (rs.next()) {
               Productos pro = new Productos();
               pro.setId_producto(rs.getInt("id_producto"));
               pro.setCodigo_barra(rs.getString("codigo_barra"));
               pro.setNombre(rs.getString("nombre"));
               pro.setPrecio_compra(rs.getInt("precio_compra"));
               pro.setPrecio_venta(rs.getInt("precio_venta"));
               pro.setStock(rs.getInt("stock"));
               pro.setCategoria(rs.getString("categoria"));
               pro.setMarca(rs.getString("marca"));
               listaProductos.add(pro);
           }
       } catch (SQLException e) {
           System.out.println("Error al buscar por marca: " + e.toString());
       } finally {
           try {
               if (connection != null) connection.close();
           } catch (SQLException e) {
               System.out.println(e.toString());
           }
       }
       return listaProductos;
   }

   /**
    * Buscar productos por nombre o ID
    */
   public List<Productos> buscarPorNombreOId(String busqueda) {
       List<Productos> listaProductos = new ArrayList<>();

       // Primero intentar buscar por ID exacto
       try {
           int id = Integer.parseInt(busqueda);
           Productos pro = buscarPorId(id);
           if (pro != null) {
               listaProductos.add(pro);
               return listaProductos;
           }
       } catch (NumberFormatException e) {
           // No es un número, buscar por nombre
       }

       // Buscar por nombre
       return buscarProductosPorNombre(busqueda);
   }
   
    public Integer obtenerPrecioPorRol(int idProducto, int idRol) {
      // Buscar precio especial para ese producto y rol
      String sqlEspecifico = "SELECT precio_especial FROM precio_por_rol WHERE id_producto = ? AND id_rol = ? LIMIT 1";

      try (Connection con = new Conexion().getConnection();
           PreparedStatement ps = con.prepareStatement(sqlEspecifico)) {
          ps.setInt(1, idProducto);
          ps.setInt(2, idRol);
          try (ResultSet rs = ps.executeQuery()) {
              if (rs.next()) {
                  return rs.getInt("precio_especial");
              }
          }
      } catch (Exception e) {
          System.out.println("Error obtenerPrecioPorRol especifico: " + e);
      }

      // Si no hay precio especial, aplicar descuento del rol sobre precio_venta
      String sqlGeneral = "SELECT descuento_porcentaje FROM rol_cliente WHERE id_rol = ? LIMIT 1";

      try (Connection con = new Conexion().getConnection();
           PreparedStatement ps = con.prepareStatement(sqlGeneral)) {
          ps.setInt(1, idRol);
          try (ResultSet rs = ps.executeQuery()) {
              if (rs.next()) {
                  double descuento = rs.getDouble("descuento_porcentaje");
                  if (descuento > 0) {
                      Productos pro = buscarPorId(idProducto);
                      if (pro != null) {
                          // Precio con descuento sobre precio_venta
                          double precioConDescuento = pro.getPrecio_venta() * (1 - descuento / 100.0);

                          // Verificar que no baje del margen mínimo
                          double margenMinimo = obtenerMargenMinimo();
                          double pisoMinimo = pro.getPrecio_compra() * (1 + margenMinimo / 100.0);

                          return (int) Math.round(Math.max(precioConDescuento, pisoMinimo));
                      }
                  }
              }
          }
      } catch (Exception e) {
          System.out.println("Error obtenerPrecioPorRol general: " + e);
      }

      return null;
  }

    private double obtenerMargenMinimo() {
        String sql = "SELECT margen_minimo FROM config_precios WHERE id_config = 1";
        try (Connection con = new Conexion().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) {
            System.out.println("Error obtenerMargenMinimo: " + e);
        }
        return 30.0; // fallback
    }
    
    public int obtenerSiguienteNumeroCompra() {
        int numero = 1;
        String sql = "SELECT COALESCE(MAX(id_compra), 0) + 1 FROM compras";
        try (Connection connection = Conexion.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) numero = rs.getInt(1);
        } catch (Exception e) {
            System.out.println("Error obteniendo numero compra: " + e);
        }
        return numero;
    }
}