package Modelo;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DevolucionesDAO {

    private final Connection connection;

    public DevolucionesDAO() {
        this.connection = Conexion.getConnection();
    }

    // ======== Row para tabla de historial ========
    public static class DevolucionRow {
        public int idDevolucion;
        public int idVenta;
        public LocalDateTime fecha;
        public String tipoDevolucion;
        public String metodoReembolso;
        public double totalDevuelto;
        public String usuario;
        public String motivo;

        public DevolucionRow(int idDevolucion, int idVenta, LocalDateTime fecha,
                             String tipoDevolucion, String metodoReembolso,
                             double totalDevuelto, String usuario, String motivo) {
            this.idDevolucion   = idDevolucion;
            this.idVenta        = idVenta;
            this.fecha          = fecha;
            this.tipoDevolucion = tipoDevolucion;
            this.metodoReembolso = metodoReembolso;
            this.totalDevuelto  = totalDevuelto;
            this.usuario        = usuario;
            this.motivo         = motivo;
        }
    }

    // ======== Row para detalle de devolución ========
    public static class DetalleDevolucionRow {
        public int idDetalle;
        public int idProducto;
        public String producto;
        public int cantidadDevuelta;
        public double precioUnitario;
        public double subtotal;
        public LocalDateTime creadoEn;

        public DetalleDevolucionRow(int idDetalle, int idProducto, String producto,
                                    int cantidadDevuelta, double precioUnitario,
                                    double subtotal, LocalDateTime creadoEn) {
            this.idDetalle       = idDetalle;
            this.idProducto      = idProducto;
            this.producto        = producto;
            this.cantidadDevuelta = cantidadDevuelta;
            this.precioUnitario  = precioUnitario;
            this.subtotal        = subtotal;
            this.creadoEn        = creadoEn;
        }
    }

    // =========================
    // REGISTRAR DEVOLUCIÓN
    // =========================
    public int registrar(Devoluciones dev, List<DetalleDevolucionRow> detalles) throws SQLException {
        connection.setAutoCommit(false);
        int idDevolucion = 0;
        try {
            // 1. Insertar devolución
            String sqlDev = """
                INSERT INTO devoluciones (id_venta, fecha, tipo_devolucion, motivo, 
                                          metodo_reembolso, total_devuelto, id_usuario)
                VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
            try (PreparedStatement ps = connection.prepareStatement(sqlDev, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, dev.getIdVenta());
                ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                ps.setString(3, dev.getTipoDevolucion());
                ps.setString(4, dev.getMotivo());
                ps.setString(5, dev.getMetodoReembolso());
                ps.setDouble(6, dev.getTotalDevuelto());
                if (dev.getIdUsuario() != null) ps.setInt(7, dev.getIdUsuario());
                else ps.setNull(7, Types.INTEGER);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) idDevolucion = rs.getInt(1);
                }
            }

            // 2. Insertar detalle y actualizar stock
            String sqlDetalle = """
                INSERT INTO detalle_devoluciones 
                (id_devolucion, id_producto, cantidad_devuelta, precio_unitario, subtotal)
                VALUES (?, ?, ?, ?, ?)
            """;
            String sqlStock = "UPDATE productos SET stock = stock + ? WHERE id_producto = ?";
            for (DetalleDevolucionRow d : detalles) {
                try (PreparedStatement ps = connection.prepareStatement(sqlDetalle)) {
                    ps.setInt(1, idDevolucion);
                    ps.setInt(2, d.idProducto);
                    ps.setInt(3, d.cantidadDevuelta);
                    ps.setDouble(4, d.precioUnitario);
                    ps.setDouble(5, d.subtotal);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = connection.prepareStatement(sqlStock)) {
                    ps.setInt(1, d.cantidadDevuelta);
                    ps.setInt(2, d.idProducto);
                    ps.executeUpdate();
                }
            }

            // 3. Actualizar estado de devolución en ventas
            String tipoDevStr = dev.getTipoDevolucion().equals("COMPLETA") ? "COMPLETA" : "PARCIAL";
            String sqlEstado = "UPDATE ventas SET estado_devolucion = ? WHERE id_venta = ?";
            try (PreparedStatement ps = connection.prepareStatement(sqlEstado)) {
                ps.setString(1, tipoDevStr);
                ps.setInt(2, dev.getIdVenta());
                ps.executeUpdate();
            }

            // 4. Actualizar comisión según tipo de devolución
            if ("COMPLETA".equals(dev.getTipoDevolucion())) {
                String sqlComDev = """
                    UPDATE comisiones SET estado = 'VENTA_DEVUELTA'
                    WHERE id_venta = ? AND pagado = FALSE
                """;
                try (PreparedStatement ps = connection.prepareStatement(sqlComDev)) {
                    ps.setInt(1, dev.getIdVenta());
                    ps.executeUpdate();
                }
            } else {
                double totalDevuelto = dev.getTotalDevuelto();
                String sqlComParcial = """
                    UPDATE comisiones 
                    SET monto_venta = monto_venta - ?,
                        comision_gs = (monto_venta - ?) * (porcentaje / 100.0)
                    WHERE id_venta = ? AND pagado = FALSE
                """;
                try (PreparedStatement ps = connection.prepareStatement(sqlComParcial)) {
                    ps.setDouble(1, totalDevuelto);
                    ps.setDouble(2, totalDevuelto);
                    ps.setInt(3, dev.getIdVenta());
                    ps.executeUpdate();
                }
            }

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
        return idDevolucion;
    }

    // =========================
    // OBTENER HISTORIAL
    // =========================
    public List<DevolucionRow> obtenerHistorial() {
        List<DevolucionRow> lista = new ArrayList<>();
        String sql = """
            SELECT d.id_devolucion, d.id_venta, d.fecha, d.tipo_devolucion,
                   d.metodo_reembolso, d.total_devuelto,
                   COALESCE(u.usuario, '-') AS usuario, d.motivo
              FROM devoluciones d
              LEFT JOIN usuarios u ON u.id_usuario = d.id_usuario
             ORDER BY d.fecha DESC
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new DevolucionRow(
                    rs.getInt("id_devolucion"),
                    rs.getInt("id_venta"),
                    rs.getTimestamp("fecha").toLocalDateTime(),
                    rs.getString("tipo_devolucion"),
                    rs.getString("metodo_reembolso"),
                    rs.getDouble("total_devuelto"),
                    rs.getString("usuario"),
                    rs.getString("motivo")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error historial devoluciones: " + e.getMessage());
        }
        return lista;
    }

    // =========================
    // OBTENER DETALLE
    // =========================
    public List<DetalleDevolucionRow> obtenerDetalle(int idDevolucion) {
        List<DetalleDevolucionRow> lista = new ArrayList<>();
        String sql = """
            SELECT dd.id_detalle, dd.id_producto, p.nombre, dd.cantidad_devuelta,
                   dd.precio_unitario, dd.subtotal, dd.creado_en
              FROM detalle_devoluciones dd
              JOIN productos p ON p.id_producto = dd.id_producto
             WHERE dd.id_devolucion = ?
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idDevolucion);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("creado_en");
                    lista.add(new DetalleDevolucionRow(
                        rs.getInt("id_detalle"),
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getInt("cantidad_devuelta"),
                        rs.getDouble("precio_unitario"),
                        rs.getDouble("subtotal"),
                        ts != null ? ts.toLocalDateTime() : null
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error detalle devolucion: " + e.getMessage());
        }
        return lista;
    }

    // =========================
    // OBTENER DETALLE ORIGINAL DE VENTA
    // =========================
    public List<VentasDAO.DetalleRow> obtenerDetalleVentaOriginal(int idVenta) {
        return new VentasDAO().obtenerDetalle(idVenta);
    }
    
    public List<DetalleDevolucionRow> obtenerDetallesPorVenta(int idVenta) {
        List<DetalleDevolucionRow> lista = new ArrayList<>();
        String sql = """
            SELECT dd.id_detalle, dd.id_producto, p.nombre, 
                   dd.cantidad_devuelta, dd.precio_unitario, dd.subtotal, dd.creado_en
              FROM detalle_devoluciones dd
              JOIN devoluciones d ON d.id_devolucion = dd.id_devolucion
              JOIN productos p ON p.id_producto = dd.id_producto
             WHERE d.id_venta = ?
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("creado_en");
                    lista.add(new DetalleDevolucionRow(
                        rs.getInt("id_detalle"),
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getInt("cantidad_devuelta"),
                        rs.getDouble("precio_unitario"),
                        rs.getDouble("subtotal"),
                        ts != null ? ts.toLocalDateTime() : null
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error detalle devoluciones por venta: " + e.getMessage());
        }
        return lista;
    }
}