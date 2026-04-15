package Modelo;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VentasDAO {

    /*===== INNER CLASSES =====*/
    
    public static class VentaRow {
        public int idVenta;
        public LocalDateTime fecha;
        public String cliente, vendedor, usuario, estado, tipoPago, estadoDevolucion;
        public double totalGs;
 
        public VentaRow(int idVenta, LocalDateTime fecha, String cliente,
                        String vendedor, String usuario, String estado,
                        String tipoPago, double totalGs, String estadoDevolucion) {
            this.idVenta = idVenta; this.fecha = fecha; this.cliente = cliente;
            this.vendedor = vendedor; this.usuario = usuario; this.estado = estado;
            this.tipoPago = tipoPago; this.totalGs = totalGs;
            this.estadoDevolucion = estadoDevolucion;
        }
    }
 
    public static class VentaProductoRow {
        public int idVenta, cantidad;
        public LocalDateTime fecha;
        public String cliente, producto, vendedor, usuario;
        public double precioUnitario, subtotal;
 
        public VentaProductoRow(int idVenta, LocalDateTime fecha, String cliente,
                                 String producto, int cantidad, double precioUnitario,
                                 double subtotal, String vendedor, String usuario) {
            this.idVenta = idVenta; this.fecha = fecha; this.cliente = cliente;
            this.producto = producto; this.cantidad = cantidad;
            this.precioUnitario = precioUnitario; this.subtotal = subtotal;
            this.vendedor = vendedor; this.usuario = usuario;
        }
    }
 
    public static class DetalleRow {
        public String producto;
        public int idProducto, cantidad;
        public double precioUnitario, subtotal;
 
        public DetalleRow(String producto, int idProducto, int cantidad,
                          double precioUnitario, double subtotal) {
            this.producto = producto; this.idProducto = idProducto;
            this.cantidad = cantidad; this.precioUnitario = precioUnitario;
            this.subtotal = subtotal;
        }
    }
    
    /*===== INSERT =====*/
    
    public boolean insertar(Ventas venta) {
        if (venta.getFecha() == null) venta.setFecha(LocalDateTime.now());
 
        String sql = """
            INSERT INTO ventas (fecha, id_cliente, total_gs, tipo_pago,
                                id_usuario, id_vendedor, estado, descuento_gs,
                                dias_credito, fecha_vencimiento, estado_pago)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(venta.getFecha()));
            if (venta.getIdCliente() != null) ps.setInt(2, venta.getIdCliente());
            else ps.setNull(2, Types.INTEGER);
            ps.setDouble(3, venta.getTotalGs());
            ps.setString(4, venta.getTipoPago());
            if (venta.getIdUsuario() != null) ps.setInt(5, venta.getIdUsuario());
            else ps.setNull(5, Types.INTEGER);
            if (venta.getIdVendedor() != null) ps.setInt(6, venta.getIdVendedor());
            else ps.setNull(6, Types.INTEGER);
            ps.setString(7, venta.getEstado() == null || venta.getEstado().isBlank()
                ? "FINALIZADA" : venta.getEstado());
            ps.setDouble(8, venta.getDescuentoGs());
            ps.setInt(9, venta.getDiasCredito());
            if (venta.getFechaVencimiento() != null)
                ps.setTimestamp(10, Timestamp.valueOf(venta.getFechaVencimiento()));
            else ps.setNull(10, Types.TIMESTAMP);
            ps.setString(11, venta.getEstadoPago() == null || venta.getEstadoPago().isBlank()
                ? "PAGADO" : venta.getEstadoPago());
 
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) venta.setIdVenta(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar venta: " + e.getMessage());
        }
        return false;
    }
    
    public boolean insertarDetalle(int idVenta, int idProducto, int cantidad,
                                    double precioUnitario, double subtotal) {
        String sql = """
            INSERT INTO detalle_ventas (id_venta, id_producto, cantidad, precio_unitario, subtotal)
            VALUES (?, ?, ?, ?, ?)
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            ps.setInt(2, idProducto);
            ps.setInt(3, cantidad);
            ps.setDouble(4, precioUnitario);
            ps.setDouble(5, subtotal);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar detalle: " + e.getMessage());
            return false;
        }
    }
    
     // ======== SELECT ========
 
    public Ventas obtenerPorId(int idVenta) {
        String sql = "SELECT * FROM ventas WHERE id_venta = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return extraerVenta(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener venta: " + e.getMessage());
        }
        return null;
    }
 
    public List<Ventas> obtenerTodas() {
        List<Ventas> lista = new ArrayList<>();
        String sql = "SELECT * FROM ventas ORDER BY fecha DESC";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(extraerVenta(rs));
        } catch (SQLException e) {
            System.err.println("Error al obtener ventas: " + e.getMessage());
        }
        return lista;
    }
    
    public List<DetalleRow> obtenerDetalle(int idVenta) {
        List<DetalleRow> lista = new ArrayList<>();
        String sql = """
            SELECT p.nombre, p.id_producto, d.cantidad, d.precio_unitario, d.subtotal
              FROM detalle_ventas d
              JOIN productos p ON p.id_producto = d.id_producto
             WHERE d.id_venta = ?
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new DetalleRow(
                        rs.getString("nombre"), rs.getInt("id_producto"),
                        rs.getInt("cantidad"), rs.getDouble("precio_unitario"),
                        rs.getDouble("subtotal")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error detalle venta: " + e.getMessage());
        }
        return lista;
    }
    
    public int obtenerSiguienteNumeroVenta() {
        String sql = "SELECT COALESCE(MAX(id_venta), 0) + 1 FROM ventas";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            System.err.println("Error obteniendo numero venta: " + e.getMessage());
        }
        return 1;
    }
    
    public double obtenerTotalVentasHoy() {
        String sql = "SELECT COALESCE(SUM(total_gs), 0) FROM ventas WHERE fecha::date = CURRENT_DATE";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("Error total ventas hoy: " + e.getMessage());
        }
        return 0;
    }
    
    public int obtenerCantidadVentasHoy() {
        String sql = "SELECT COUNT(*) FROM ventas WHERE fecha::date = CURRENT_DATE";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Error cantidad ventas hoy: " + e.getMessage());
        }
        return 0;
    }
    
    public Ventas obtenerUltimaVenta() {
        String sql = "SELECT * FROM ventas ORDER BY id_venta DESC LIMIT 1";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return extraerVenta(rs);
        } catch (SQLException e) {
            System.err.println("Error última venta: " + e.getMessage());
        }
        return null;
    }
    
    /*===== UPDATE =====*/
 
    public boolean actualizar(Ventas venta) {
        String sql = """
            UPDATE ventas SET fecha=?, id_cliente=?, total_gs=?, tipo_pago=?,
                   id_usuario=?, id_vendedor=?, estado=?
             WHERE id_venta=?
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(venta.getFecha()));
            if (venta.getIdCliente() != null) ps.setInt(2, venta.getIdCliente());
            else ps.setNull(2, Types.INTEGER);
            ps.setDouble(3, venta.getTotalGs());
            ps.setString(4, venta.getTipoPago());
            if (venta.getIdUsuario() != null) ps.setInt(5, venta.getIdUsuario());
            else ps.setNull(5, Types.INTEGER);
            if (venta.getIdVendedor() != null) ps.setInt(6, venta.getIdVendedor());
            else ps.setNull(6, Types.INTEGER);
            ps.setString(7, venta.getEstado());
            ps.setInt(8, venta.getIdVenta());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar venta: " + e.getMessage());
        }
        return false;
    }
 
    // ======== DELETE ========
 
    public boolean eliminar(int idVenta) {
        String sql = "DELETE FROM ventas WHERE id_venta = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar venta: " + e.getMessage());
        }
        return false;
    }
    
    /*===== FILTROS =====*/
 
    public List<VentaRow> filtrarVentas(LocalDate desde, LocalDate hasta,
            String tipoPago, String clienteTexto, String estado,
            String usuario, String vendedor, Integer nroVenta) {
 
        List<VentaRow> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT v.id_venta, v.fecha,
                   COALESCE(c.nombre, 'OCASIONAL') AS cliente,
                   COALESCE(ven.nombre, '-')       AS vendedor,
                   COALESCE(u.usuario, '-')        AS usuario,
                   COALESCE(v.estado, '-')         AS estado,
                   v.tipo_pago, v.total_gs,
                   COALESCE(v.estado_devolucion, 'NINGUNA') AS estado_devolucion
              FROM ventas v
              LEFT JOIN clientes   c   ON c.id_cliente   = v.id_cliente
              LEFT JOIN vendedores ven ON ven.id_vendedor = v.id_vendedor
              LEFT JOIN usuarios   u   ON u.id_usuario   = v.id_usuario
             WHERE 1=1
        """);
 
        List<Object> params = new ArrayList<>();
        if (desde != null)        { sql.append(" AND v.fecha::date >= ? "); params.add(Date.valueOf(desde)); }
        if (hasta != null)        { sql.append(" AND v.fecha::date <= ? "); params.add(Date.valueOf(hasta)); }
        if (tipoPago != null && !tipoPago.isBlank() && !tipoPago.equalsIgnoreCase("TODOS"))
                                  { sql.append(" AND v.tipo_pago = ? ");    params.add(tipoPago); }
        if (clienteTexto != null && !clienteTexto.isBlank() && !clienteTexto.equalsIgnoreCase("TODOS"))
                                  { sql.append(" AND c.nombre ILIKE ? ");   params.add("%" + clienteTexto.trim() + "%"); }
        if (nroVenta != null)     { sql.append(" AND v.id_venta = ? ");     params.add(nroVenta); }
        if (estado != null && !estado.isBlank() && !estado.equalsIgnoreCase("TODOS"))
                                  { sql.append(" AND v.estado = ? ");       params.add(estado); }
        if (vendedor != null && !vendedor.isBlank() && !vendedor.equalsIgnoreCase("TODOS"))
                                  { sql.append(" AND ven.nombre = ? ");     params.add(vendedor); }
        if (usuario != null && !usuario.isBlank() && !usuario.equalsIgnoreCase("TODOS"))
                                  { sql.append(" AND u.usuario = ? ");      params.add(usuario); }
        sql.append(" ORDER BY v.fecha DESC ");
 
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new VentaRow(
                        rs.getInt("id_venta"),
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getString("cliente"), rs.getString("vendedor"),
                        rs.getString("usuario"), rs.getString("estado"),
                        rs.getString("tipo_pago"), rs.getDouble("total_gs"),
                        rs.getString("estado_devolucion")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error filtrando ventas: " + e.getMessage());
        }
        return lista;
    }
    
    public List<VentaProductoRow> filtrarPorProducto(String busqueda, String cliente,
            int idProducto, int idCliente, LocalDate desde, LocalDate hasta) {
 
        List<VentaProductoRow> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT v.id_venta, v.fecha,
                   COALESCE(c.nombre, 'OCASIONAL') AS cliente,
                   p.nombre AS producto,
                   dv.cantidad, dv.precio_unitario, dv.subtotal,
                   COALESCE(ven.nombre || ' ' || ven.apellido, '-') AS vendedor,
                   COALESCE(u.usuario, '-') AS usuario
              FROM detalle_ventas dv
              JOIN ventas v    ON v.id_venta    = dv.id_venta
              JOIN productos p ON p.id_producto = dv.id_producto
              LEFT JOIN clientes   c   ON c.id_cliente   = v.id_cliente
              LEFT JOIN vendedores ven ON ven.id_vendedor = v.id_vendedor
              LEFT JOIN usuarios   u   ON u.id_usuario   = v.id_usuario
             WHERE v.estado != 'ANULADO'
        """);
 
        List<Object> params = new ArrayList<>();
        if (idProducto > 0) {
            sql.append(" AND p.id_producto = ? "); params.add(idProducto);
        } else if (busqueda != null && !busqueda.isBlank()) {
            sql.append(" AND (p.nombre ILIKE ? OR p.codigo_barra = ?) ");
            params.add("%" + busqueda.trim() + "%"); params.add(busqueda.trim());
        }
        if (idCliente > 0) {
            sql.append(" AND c.id_cliente = ? "); params.add(idCliente);
        } else if (cliente != null && !cliente.isBlank() && !cliente.equalsIgnoreCase("TODOS")) {
            sql.append(" AND c.nombre ILIKE ? "); params.add("%" + cliente.trim() + "%");
        }
        if (desde != null) { sql.append(" AND v.fecha::date >= ? "); params.add(Date.valueOf(desde)); }
        if (hasta != null)  { sql.append(" AND v.fecha::date <= ? "); params.add(Date.valueOf(hasta)); }
        sql.append(" ORDER BY v.fecha DESC ");
 
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new VentaProductoRow(
                        rs.getInt("id_venta"),
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getString("cliente"), rs.getString("producto"),
                        rs.getInt("cantidad"), rs.getDouble("precio_unitario"),
                        rs.getDouble("subtotal"), rs.getString("vendedor"),
                        rs.getString("usuario")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error filtrar por producto: " + e.getMessage());
        }
        return lista;
    }
    
    // ======== CANCELAR VENTA ========
 
    public String cancelarVenta(int idVenta) {
        Ventas venta = obtenerPorId(idVenta);
        if (venta == null) return "ERROR: Venta no encontrada.";
        if ("ANULADO".equals(venta.getEstado())) return "YA_CANCELADA";
        if ("COMPLETA".equals(venta.getEstadoDevolucion())) return "DEVOLUCION_COMPLETA";
        if ("PARCIAL".equals(venta.getEstadoDevolucion())) return "DEVOLUCION_PARCIAL";
 
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COUNT(*) FROM pagos_credito WHERE id_venta = ?")) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) return "TIENE_PAGOS";
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
 
        List<DetalleRow> detalle = obtenerDetalle(idVenta);
 
        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE ventas SET estado = 'ANULADO' WHERE id_venta = ?")) {
                    ps.setInt(1, idVenta); ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE productos SET stock = stock + ? WHERE id_producto = ?")) {
                    for (DetalleRow d : detalle) {
                        ps.setInt(1, d.cantidad); ps.setInt(2, d.idProducto); ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE comisiones SET estado = 'VENTA_CANCELADA' WHERE id_venta = ? AND (pagado = FALSE OR pagado IS NULL)")) {
                    ps.setInt(1, idVenta); ps.executeUpdate();
                }
                con.commit();

                // Registrar egreso en caja o banco
                int idUsuario = venta.getIdUsuario() != null ? venta.getIdUsuario() : 0;
                String desc = "Cancelación venta #" + idVenta;
                CajaDAO cajaDAO = new CajaDAO();

                if ("EFECTIVO".equals(venta.getTipoPago())) {
                    cajaDAO.registrarMovimiento("EGRESO", "CANCELACION_VENTA",
                        desc, venta.getTotalGs(), idVenta, idUsuario);

                } else if ("TRANSFERENCIA".equals(venta.getTipoPago()) 
                        || "QR".equals(venta.getTipoPago())) {
                    String sqlCuenta = """
                        SELECT id_cuenta FROM movimientos_banco 
                        WHERE id_referencia = ? AND tipo = 'INGRESO'
                        ORDER BY fecha DESC LIMIT 1
                    """;
                    try (PreparedStatement ps2 = con.prepareStatement(sqlCuenta)) {
                        ps2.setInt(1, idVenta);
                        try (ResultSet rs2 = ps2.executeQuery()) {
                            if (rs2.next()) {
                                cajaDAO.registrarMovimientoBanco(rs2.getInt(1),
                                    "EGRESO", "CANCELACION_VENTA", desc,
                                    venta.getTotalGs(), idVenta, idUsuario);
                            }
                        }
                    }
                }
                // CREDITO no descuenta nada de caja

                return "OK";
            } catch (SQLException e) {
                con.rollback();
                return "ERROR: " + e.getMessage();
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    /*===== AUXILIAR =====*/
 
    private Ventas extraerVenta(ResultSet rs) throws SQLException {
        Ventas v = new Ventas();
        v.setIdVenta(rs.getInt("id_venta"));
        Timestamp ts = rs.getTimestamp("fecha");
        if (ts != null) v.setFecha(ts.toLocalDateTime());
        int idCliente = rs.getInt("id_cliente");
        if (!rs.wasNull()) v.setIdCliente(idCliente);
        v.setTotalGs(rs.getDouble("total_gs"));
        v.setTipoPago(rs.getString("tipo_pago"));
        try { int u = rs.getInt("id_usuario"); if (!rs.wasNull()) v.setIdUsuario(u); } catch (SQLException ignored) {}
        try { int ven = rs.getInt("id_vendedor"); if (!rs.wasNull()) v.setIdVendedor(ven); } catch (SQLException ignored) {}
        try { v.setEstado(rs.getString("estado")); } catch (SQLException ignored) {}
        try { v.setDescuentoGs(rs.getDouble("descuento_gs")); } catch (SQLException ignored) {}
        try {
            v.setDiasCredito(rs.getInt("dias_credito"));
            Timestamp fv = rs.getTimestamp("fecha_vencimiento");
            if (fv != null) v.setFechaVencimiento(fv.toLocalDateTime());
            v.setEstadoPago(rs.getString("estado_pago"));
        } catch (SQLException ignored) {}
        try { v.setEstadoDevolucion(rs.getString("estado_devolucion")); } catch (SQLException ignored) {}
        return v;
    }   
}