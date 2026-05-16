package Modelo;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DevolucionesDAO {

    public static class DevolucionRow {
        public int idDevolucion, idVenta;
        public LocalDateTime fecha;
        public String tipoDevolucion, metodoReembolso, usuario, motivo;
        public double totalDevuelto;

        public DevolucionRow(int idDevolucion, int idVenta, LocalDateTime fecha,
                             String tipoDevolucion, String metodoReembolso,
                             double totalDevuelto, String usuario, String motivo) {
            this.idDevolucion = idDevolucion; this.idVenta = idVenta;
            this.fecha = fecha; this.tipoDevolucion = tipoDevolucion;
            this.metodoReembolso = metodoReembolso; this.totalDevuelto = totalDevuelto;
            this.usuario = usuario; this.motivo = motivo;
        }
    }

    public static class DetalleDevolucionRow {
        public int idDetalle, idProducto, cantidadDevuelta;
        public String producto;
        public double precioUnitario, subtotal;
        public LocalDateTime creadoEn;

        public DetalleDevolucionRow(int idDetalle, int idProducto, String producto,
                                    int cantidadDevuelta, double precioUnitario,
                                    double subtotal, LocalDateTime creadoEn) {
            this.idDetalle = idDetalle; this.idProducto = idProducto;
            this.producto = producto; this.cantidadDevuelta = cantidadDevuelta;
            this.precioUnitario = precioUnitario; this.subtotal = subtotal;
            this.creadoEn = creadoEn;
        }
    }

    public int registrar(Devoluciones dev, List<DetalleDevolucionRow> detalles) throws SQLException {
        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            try {
                // 1. Insertar devolución
                int idDevolucion = 0;
                String sqlDev = """
                    INSERT INTO devoluciones (
                        id_venta,
                        id_cliente,
                        id_usuario,
                        fecha,
                        tipo_devolucion,
                        motivo,
                        metodo_reembolso,
                        total_devuelto
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

                try (PreparedStatement ps = con.prepareStatement(sqlDev, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, dev.getIdVenta());

                    if (dev.getIdCliente() > 0) {
                        ps.setInt(2, dev.getIdCliente());
                    } else {
                        ps.setNull(2, Types.INTEGER);
                    }
                    
                    if (dev.getIdUsuario() > 0) {
                        ps.setInt(3, dev.getIdUsuario());
                    } else {
                        ps.setNull(3, Types.INTEGER);
                    }

                    ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                    ps.setString(5, dev.getTipoDevolucion());
                    ps.setString(6, dev.getMotivo());
                    ps.setString(7, dev.getMetodoReembolso());
                    ps.setDouble(8, dev.getTotalDevuelto());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            idDevolucion = rs.getInt(1);
                        }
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
                    try (PreparedStatement ps = con.prepareStatement(sqlDetalle)) {
                        ps.setInt(1, idDevolucion); ps.setInt(2, d.idProducto);
                        ps.setInt(3, d.cantidadDevuelta); ps.setDouble(4, d.precioUnitario);
                        ps.setDouble(5, d.subtotal); ps.executeUpdate();
                    }
                    try (PreparedStatement ps = con.prepareStatement(sqlStock)) {
                        ps.setInt(1, d.cantidadDevuelta); ps.setInt(2, d.idProducto);
                        ps.executeUpdate();
                    }
                }

                // 3. Actualizar estado devolución en ventas
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE ventas SET estado_devolucion = ? WHERE id_venta = ?")) {
                    ps.setString(1, dev.getTipoDevolucion());
                    ps.setInt(2, dev.getIdVenta()); ps.executeUpdate();
                }

                // 4. Actualizar comisión
                if ("COMPLETA".equals(dev.getTipoDevolucion())) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE comisiones SET estado = 'VENTA_DEVUELTA' WHERE id_venta = ? AND pagado = FALSE")) {
                        ps.setInt(1, dev.getIdVenta()); ps.executeUpdate();
                    }
                } else {
                    String sqlComParcial = """
                        UPDATE comisiones
                        SET monto_venta = monto_venta - ?,
                            comision_gs = (monto_venta - ?) * (porcentaje / 100.0)
                        WHERE id_venta = ? AND pagado = FALSE
                    """;
                    try (PreparedStatement ps = con.prepareStatement(sqlComParcial)) {
                        ps.setDouble(1, dev.getTotalDevuelto());
                        ps.setDouble(2, dev.getTotalDevuelto());
                        ps.setInt(3, dev.getIdVenta()); ps.executeUpdate();
                    }
                }
                
                // 5. Si es crédito, actualizar total y estado correctamente
                String sqlTipo = """
                    SELECT tipo_pago, total_gs
                    FROM ventas
                    WHERE id_venta = ?
                """;

                try (PreparedStatement ps2 = con.prepareStatement(sqlTipo)) {
                    ps2.setInt(1, dev.getIdVenta());
                    try (ResultSet rs2 = ps2.executeQuery()) {
                        if (rs2.next() && "CREDITO".equals(rs2.getString("tipo_pago"))) {
                            double totalActual = rs2.getDouble("total_gs");
                            // Valor real devuelto
                            double valorDevuelto = detalles.stream()
                                .mapToDouble(d -> d.subtotal)
                                .sum();
                            // Nuevo total de la venta
                            double nuevoTotal = Math.max(totalActual - valorDevuelto, 0);
                            // Total pagado actualmente
                            double totalPagado = obtenerTotalPagado(dev.getIdVenta());
                            // Nuevo saldo
                            double nuevoSaldo = Math.max(nuevoTotal - totalPagado, 0);
                            // Estado correcto
                            String nuevoEstado = nuevoSaldo <= 0
                                ? "PAGADO"
                                : "PENDIENTE";

                            // Actualizar venta
                            try (PreparedStatement psU = con.prepareStatement("""
                                    UPDATE ventas
                                    SET total_gs = ?,
                                        estado_pago = ?
                                    WHERE id_venta = ?
                            """)) {

                                psU.setDouble(1, nuevoTotal);
                                psU.setString(2, nuevoEstado);
                                psU.setInt(3, dev.getIdVenta());

                                psU.executeUpdate();
                            }

                            // ACTUALIZAR COMISIONES SI AÚN NO ESTÁN PAGADAS
                            try (PreparedStatement psC = con.prepareStatement("""
                                    UPDATE comisiones
                                    SET monto_venta = ?,
                                        comision_gs = (? * porcentaje / 100.0)
                                    WHERE id_venta = ?
                                    AND pagado = FALSE
                            """)) {

                                psC.setDouble(1, nuevoTotal);
                                psC.setDouble(2, nuevoTotal);
                                psC.setInt(3, dev.getIdVenta());

                                psC.executeUpdate();
                            }
                        }
                    }
                }

                con.commit();

                // Registrar egreso en caja o banco según método de reembolso
                int idUsuario = dev.getIdUsuario();
                String desc = "Devolución #" + idDevolucion + " - Venta #" + dev.getIdVenta();
                CajaDAO cajaDAO = new CajaDAO();

                if ("EFECTIVO".equals(dev.getMetodoReembolso())) {
                    cajaDAO.registrarMovimiento("EGRESO", "DEVOLUCION",
                        desc, dev.getTotalDevuelto(), dev.getIdVenta(), idUsuario);

                } else if ("TRANSFERENCIA".equals(dev.getMetodoReembolso()) 
                        || "QR".equals(dev.getMetodoReembolso())) {
                    // Obtener la cuenta bancaria de la venta original
                    String sqlCuenta = """
                        SELECT id_cuenta FROM movimientos_banco 
                        WHERE id_referencia = ? AND tipo = 'INGRESO'
                        ORDER BY fecha DESC LIMIT 1
                    """;
                    try (PreparedStatement ps2 = con.prepareStatement(sqlCuenta)) {
                        ps2.setInt(1, dev.getIdVenta());
                        try (ResultSet rs2 = ps2.executeQuery()) {
                            if (rs2.next()) {
                                cajaDAO.registrarMovimientoBanco(rs2.getInt(1),
                                    "EGRESO", "DEVOLUCION", desc,
                                    dev.getTotalDevuelto(), dev.getIdVenta(), idUsuario);
                            }
                        }
                    }
                }

                return idDevolucion;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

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
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new DevolucionRow(
                    rs.getInt("id_devolucion"), rs.getInt("id_venta"),
                    rs.getTimestamp("fecha").toLocalDateTime(),
                    rs.getString("tipo_devolucion"), rs.getString("metodo_reembolso"),
                    rs.getDouble("total_devuelto"), rs.getString("usuario"),
                    rs.getString("motivo")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error historial devoluciones: " + e.getMessage());
        }
        return lista;
    }

    public List<DetalleDevolucionRow> obtenerDetalle(int idDevolucion) {
        return obtenerDetallesPorQuery(
            "WHERE dd.id_devolucion = ?", idDevolucion);
    }

    public List<DetalleDevolucionRow> obtenerDetallesPorVenta(int idVenta) {
        return obtenerDetallesPorQuery(
            "JOIN devoluciones d ON d.id_devolucion = dd.id_devolucion WHERE d.id_venta = ?", idVenta);
    }

    private List<DetalleDevolucionRow> obtenerDetallesPorQuery(String condicion, int id) {
        List<DetalleDevolucionRow> lista = new ArrayList<>();
        String sql = """
            SELECT dd.id_detalle, dd.id_producto, p.nombre,
                   dd.cantidad_devuelta, dd.precio_unitario, dd.subtotal, dd.fecha
              FROM detalle_devoluciones dd
              JOIN productos p ON p.id_producto = dd.id_producto
        """ + condicion;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha");
                    lista.add(new DetalleDevolucionRow(
                        rs.getInt("id_detalle"), rs.getInt("id_producto"),
                        rs.getString("nombre"), rs.getInt("cantidad_devuelta"),
                        rs.getDouble("precio_unitario"), rs.getDouble("subtotal"),
                        ts != null ? ts.toLocalDateTime() : null
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error detalle devolución: " + e.getMessage());
        }
        return lista;
    }

    public List<VentasDAO.DetalleRow> obtenerDetalleVentaOriginal(int idVenta) {
        return new VentasDAO().obtenerDetalle(idVenta);
    }
    
     // Obtener total pagado de una venta a crédito
    public double obtenerTotalPagado(int idVenta) {
        String sql = "SELECT COALESCE(SUM(monto), 0) FROM pagos_credito WHERE id_venta = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (Exception e) {
            System.err.println("Error obteniendo total pagado: " + e.getMessage());
        }
        return 0;
    }
    
    // Calcular monto a devolver según tipo de crédito
    public double calcularMontoDevolver(int idVenta, double totalBrutoDevuelto, String tipo) {
        Ventas venta = new VentasDAO().obtenerPorId(idVenta);
        if (venta == null) return totalBrutoDevuelto;
 
        // Si no es crédito, devolver todo lo devuelto
        if (!"CREDITO".equals(venta.getTipoPago())) {
            return totalBrutoDevuelto;
        }
 
        // Si es crédito, calcular según lo pagado
        double totalPagado = obtenerTotalPagado(idVenta);
        double saldoPendiente = venta.getTotalGs() - totalPagado;
 
        if ("COMPLETA".equals(tipo)) {
            // Devolución completa: solo devolver lo que pagó
            return totalPagado;
        } else {
            // Devolución parcial: devolver excedente si existe
            // excedente = total_devuelto - saldo_pendiente
            double excedente = totalBrutoDevuelto - saldoPendiente;
            return excedente > 0 ? excedente : 0;
        }
    }
    
    // Obtener estado de devolución actual
    public String obtenerEstadoDevolucionActual(int idVenta) {
        String sql = "SELECT COALESCE(estado_devolucion, 'NINGUNA') FROM ventas WHERE id_venta = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString(1);
            }
        } catch (Exception e) {
            System.err.println("Error obteniendo estado devolución: " + e.getMessage());
        }
        return "NINGUNA";
    }
    
    // Obtener detalle de venta restando devoluciones previas
    public List<VentasDAO.DetalleRow> obtenerDetalleVentaParaDevolucion(int idVenta) {
        List<VentasDAO.DetalleRow> detalle = new VentasDAO().obtenerDetalle(idVenta);
        
        // Restar cantidades ya devueltas
        List<DetalleDevolucionRow> yaDevueltos = obtenerDetallesPorVenta(idVenta);
 
        for (VentasDAO.DetalleRow d : detalle) {
            for (DetalleDevolucionRow dev : yaDevueltos) {
                if (dev.idProducto == d.idProducto) {
                    d.cantidad -= dev.cantidadDevuelta;
                    d.subtotal = d.cantidad * d.precioUnitario;
                }
            }
        }
        
        // Eliminar productos sin stock disponible para devolver
        detalle.removeIf(d -> d.cantidad <= 0);
        
        return detalle;
    }
    
    public static class TicketData {
        public Object[] cabecera;
        public List<VentasDAO.DetalleRow> detalle;

        public TicketData(Object[] cabecera, List<VentasDAO.DetalleRow> detalle) {
            this.cabecera = cabecera;
            this.detalle = detalle;
        }
    }
}