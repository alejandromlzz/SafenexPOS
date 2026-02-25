package Modelo;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VentasDAO {
    
    private Connection connection;
    
    // Constructor
    public VentasDAO() {
        this.connection = Conexion.getConnection();
    }
    
    // CREATE - Insertar una nueva venta
    public boolean insertar(Ventas venta) {
        String sql = "INSERT INTO ventas (fecha, id_cliente, total_gs, tipo_pago) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pst = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pst.setTimestamp(1, Timestamp.valueOf(venta.getFecha()));
            
            if (venta.getIdCliente() != null) {
                pst.setInt(2, venta.getIdCliente());
            } else {
                pst.setNull(2, Types.INTEGER);
            }
            
            pst.setInt(3, venta.getTotalGs());
            pst.setString(4, venta.getTipoPago());
            
            int filasAfectadas = pst.executeUpdate();
            
            if (filasAfectadas > 0) {
                // Obtener el ID generado
                ResultSet rs = pst.getGeneratedKeys();
                if (rs.next()) {
                    venta.setIdVenta(rs.getInt(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error al insertar venta: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // READ - Obtener una venta por ID
    public Ventas obtenerPorId(int idVenta) {
        String sql = "SELECT * FROM ventas WHERE id_venta = ?";
        Ventas venta = null;
        
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            
            pst.setInt(1, idVenta);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                venta = extraerVentaDeResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener venta: " + e.getMessage());
            e.printStackTrace();
        }
        
        return venta;
    }
    
    // READ - Obtener todas las ventas
    public List<Ventas> obtenerTodas() {
        String sql = "SELECT * FROM ventas ORDER BY fecha DESC";
        List<Ventas> ventas = new ArrayList<>();
        
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            while (rs.next()) {
                ventas.add(extraerVentaDeResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener ventas: " + e.getMessage());
            e.printStackTrace();
        }
        
        return ventas;
    }
    
    // READ - Obtener ventas por cliente
    public List<Ventas> obtenerPorCliente(int idCliente) {
        String sql = "SELECT * FROM ventas WHERE id_cliente = ? ORDER BY fecha DESC";
        List<Ventas> ventas = new ArrayList<>();
        
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            
            pst.setInt(1, idCliente);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                ventas.add(extraerVentaDeResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener ventas por cliente: " + e.getMessage());
            e.printStackTrace();
        }
        
        return ventas;
    }
    
    // READ - Obtener ventas por fecha
    public List<Ventas> obtenerPorFecha(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        String sql = "SELECT * FROM ventas WHERE fecha BETWEEN ? AND ? ORDER BY fecha DESC";
        List<Ventas> ventas = new ArrayList<>();
        
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            
            pst.setTimestamp(1, Timestamp.valueOf(fechaInicio));
            pst.setTimestamp(2, Timestamp.valueOf(fechaFin));
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                ventas.add(extraerVentaDeResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener ventas por fecha: " + e.getMessage());
            e.printStackTrace();
        }
        
        return ventas;
    }
    
    // READ - Obtener ventas por tipo de pago
    public List<Ventas> obtenerPorTipoPago(String tipoPago) {
        String sql = "SELECT * FROM ventas WHERE tipo_pago = ? ORDER BY fecha DESC";
        List<Ventas> ventas = new ArrayList<>();
        
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            
            pst.setString(1, tipoPago);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                ventas.add(extraerVentaDeResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener ventas por tipo de pago: " + e.getMessage());
            e.printStackTrace();
        }
        
        return ventas;
    }
    
    // UPDATE - Actualizar una venta
    public boolean actualizar(Ventas venta) {
        String sql = "UPDATE ventas SET fecha = ?, id_cliente = ?, total_gs = ?, tipo_pago = ? WHERE id_venta = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            
            pst.setTimestamp(1, Timestamp.valueOf(venta.getFecha()));
            
            if (venta.getIdCliente() != null) {
                pst.setInt(2, venta.getIdCliente());
            } else {
                pst.setNull(2, Types.INTEGER);
            }
            
            pst.setInt(3, venta.getTotalGs());
            pst.setString(4, venta.getTipoPago());
            pst.setInt(5, venta.getIdVenta());
            
            int filasAfectadas = pst.executeUpdate();
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al actualizar venta: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // DELETE - Eliminar una venta
    public boolean eliminar(int idVenta) {
        String sql = "DELETE FROM ventas WHERE id_venta = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            
            pst.setInt(1, idVenta);
            int filasAfectadas = pst.executeUpdate();
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al eliminar venta: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // CONSULTAS ESPECIALES
    
    // Obtener total de ventas del día
    public BigDecimal obtenerTotalVentasHoy() {
        String sql = "SELECT COALESCE(SUM(total_gs), 0) as total FROM ventas WHERE DATE(fecha) = CURDATE()";
        
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getBigDecimal("total");
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener total de ventas hoy: " + e.getMessage());
            e.printStackTrace();
        }
        
        return BigDecimal.ZERO;
    }
    
    // Obtener total de ventas por período
    public BigDecimal obtenerTotalVentasPeriodo(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        String sql = "SELECT COALESCE(SUM(total_gs), 0) as total FROM ventas WHERE fecha BETWEEN ? AND ?";
        
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            
            pst.setTimestamp(1, Timestamp.valueOf(fechaInicio));
            pst.setTimestamp(2, Timestamp.valueOf(fechaFin));
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return rs.getBigDecimal("total");
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener total de ventas por período: " + e.getMessage());
            e.printStackTrace();
        }
        
        return BigDecimal.ZERO;
    }
    
    // Obtener cantidad de ventas del día
    public int obtenerCantidadVentasHoy() {
        String sql = "SELECT COUNT(*) as cantidad FROM ventas WHERE DATE(fecha) = CURDATE()";
        
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt("cantidad");
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener cantidad de ventas hoy: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
    
    // Obtener ventas del día
    public List<Ventas> obtenerVentasHoy() {
        String sql = "SELECT * FROM ventas WHERE DATE(fecha) = CURDATE() ORDER BY fecha DESC";
        List<Ventas> ventas = new ArrayList<>();
        
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            while (rs.next()) {
                ventas.add(extraerVentaDeResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener ventas de hoy: " + e.getMessage());
            e.printStackTrace();
        }
        
        return ventas;
    }
    
    // Obtener ventas del mes actual
    public List<Ventas> obtenerVentasMesActual() {
        String sql = "SELECT * FROM ventas WHERE MONTH(fecha) = MONTH(CURDATE()) AND YEAR(fecha) = YEAR(CURDATE()) ORDER BY fecha DESC";
        List<Ventas> ventas = new ArrayList<>();
        
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            while (rs.next()) {
                ventas.add(extraerVentaDeResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener ventas del mes: " + e.getMessage());
            e.printStackTrace();
        }
        
        return ventas;
    }
    
    // Obtener la última venta registrada
    public Ventas obtenerUltimaVenta() {
        String sql = "SELECT * FROM ventas ORDER BY id_venta DESC LIMIT 1";
        Ventas venta = null;
        
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            if (rs.next()) {
                venta = extraerVentaDeResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener última venta: " + e.getMessage());
            e.printStackTrace();
        }
        
        return venta;
    }
    
    // Método auxiliar para extraer objeto Venta del ResultSet
    private Ventas extraerVentaDeResultSet(ResultSet rs) throws SQLException {
        Ventas venta = new Ventas();
        venta.setIdVenta(rs.getInt("id_venta"));
        
        Timestamp timestamp = rs.getTimestamp("fecha");
        if (timestamp != null) {
            venta.setFecha(timestamp.toLocalDateTime());
        }
        
        int idCliente = rs.getInt("id_cliente");
        if (!rs.wasNull()) {
            venta.setIdCliente(idCliente);
        }
        
        venta.setTotalGs(rs.getInt("total_gs"));
        venta.setTipoPago(rs.getString("tipo_pago"));
        
        return venta;
    }
    
    // Cerrar conexión
    public void cerrarConexion() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar conexión: " + e.getMessage());
            }
        }
    }
    
    public int obtenerSiguienteNumeroVenta() {
        int numero = 1;

        String sql = "SELECT MAX(id_venta) FROM ventas";

        try {

            Conexion con = new Conexion();

            Connection connection = con.getConnection();

            PreparedStatement ps = connection.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                numero = rs.getInt(1) + 1;

            }

        } catch (Exception e) {

            System.out.println("Error obteniendo numero venta: " + e);

        }

        return numero;
    }


    
}