package Modelo;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VentasDAO {

    private final Connection connection;

    public VentasDAO() {
        this.connection = Conexion.getConnection();
    }

    // ======== Row para tu JTable de Filtrar Ventas ========
    public static class VentaRow {
        public int idVenta;
        public LocalDateTime fecha;
        public String cliente;
        public String vendedor;
        public String usuario;
        public String estado;
        public String tipoPago;
        public double totalGs;
        public String estadoDevolucion;

        public VentaRow(int idVenta, LocalDateTime fecha, String cliente,
                        String vendedor, String usuario, String estado,
                        String tipoPago, double totalGs, String estadoDevolucion) {
            this.idVenta = idVenta;
            this.fecha = fecha;
            this.cliente = cliente;
            this.vendedor = vendedor;
            this.usuario = usuario;
            this.estado = estado;
            this.tipoPago = tipoPago;
            this.totalGs = totalGs;
            this.estadoDevolucion = estadoDevolucion;
        }
    }
    
    //  === ROW PARA FILTRAR POR PRODUCTO ===
    
    public static class VentaProductoRow {
        public int idVenta;
        public java.time.LocalDateTime fecha;
        public String cliente;
        public String producto;
        public int cantidad;
        public double precioUnitario;
        public double subtotal;
        public String vendedor;
        public String usuario;

        public VentaProductoRow(int idVenta, java.time.LocalDateTime fecha, String cliente,
                                 String producto, int cantidad, double precioUnitario,
                                 double subtotal, String vendedor, String usuario) {
            this.idVenta = idVenta;
            this.fecha = fecha;
            this.cliente = cliente;
            this.producto = producto;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
            this.subtotal = subtotal;
            this.vendedor = vendedor;
            this.usuario = usuario;
        }
    }

    public List<VentaProductoRow> filtrarPorProducto(
                                                String busqueda, String cliente,
                                                int idProducto, int idCliente,
                                                LocalDate desde, LocalDate hasta) {
        List<VentaProductoRow> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT v.id_venta, v.fecha,
                   COALESCE(c.nombre, 'OCASIONAL') AS cliente,
                   p.nombre AS producto,
                   dv.cantidad, dv.precio_unitario, dv.subtotal,
                   COALESCE(ven.nombre || ' ' || ven.apellido, '-') AS vendedor,
                   COALESCE(u.usuario, '-') AS usuario
              FROM detalle_ventas dv
              JOIN ventas v    ON v.id_venta     = dv.id_venta
              JOIN productos p ON p.id_producto  = dv.id_producto
              LEFT JOIN clientes   c   ON c.id_cliente   = v.id_cliente
              LEFT JOIN vendedores ven ON ven.id_vendedor = v.id_vendedor
              LEFT JOIN usuarios   u   ON u.id_usuario   = v.id_usuario
             WHERE v.estado != 'ANULADO'
        """);

        List<Object> params = new ArrayList<>();

        if (idProducto > 0) {
            sql.append(" AND p.id_producto = ? ");
            params.add(idProducto);
        } else if (busqueda != null && !busqueda.isBlank()) {
            sql.append(" AND (p.nombre ILIKE ? OR p.codigo_barra = ?) ");
            params.add("%" + busqueda.trim() + "%");
            params.add(busqueda.trim());
        }
        if (idCliente > 0) {
            sql.append(" AND c.id_cliente = ? ");
            params.add(idCliente);
        } else if (cliente != null && !cliente.isBlank() && !cliente.equalsIgnoreCase("TODOS")) {
            sql.append(" AND c.nombre ILIKE ? ");
            params.add("%" + cliente.trim() + "%");
        }
        if (desde != null) {
            sql.append(" AND v.fecha::date >= ? ");
            params.add(java.sql.Date.valueOf(desde));
        }
        if (hasta != null) {
            sql.append(" AND v.fecha::date <= ? ");
            params.add(java.sql.Date.valueOf(hasta));
        }
        sql.append(" ORDER BY v.fecha DESC ");

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new VentaProductoRow(
                        rs.getInt("id_venta"),
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getString("cliente"),
                        rs.getString("producto"),
                        rs.getInt("cantidad"),
                        rs.getDouble("precio_unitario"),
                        rs.getDouble("subtotal"),
                        rs.getString("vendedor"),
                        rs.getString("usuario")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error filtrar por producto: " + e.getMessage());
        }
        return lista;
    }

    // =========================
    // CREATE - Insertar venta
    // =========================
    public boolean insertar(Ventas venta) {
        if (venta.getFecha() == null) {
            venta.setFecha(LocalDateTime.now());
        }

        String sql = """
            INSERT INTO ventas (fecha, id_cliente, total_gs, tipo_pago, 
                                id_usuario, id_vendedor, estado, descuento_gs,
                                dias_credito, fecha_vencimiento, estado_pago)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (PreparedStatement pst = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setTimestamp(1, Timestamp.valueOf(venta.getFecha()));

            if (venta.getIdCliente() != null) pst.setInt(2, venta.getIdCliente());
            else pst.setNull(2, Types.INTEGER);

            pst.setDouble(3, venta.getTotalGs());
            pst.setString(4, venta.getTipoPago());

            if (venta.getIdUsuario() != null) pst.setInt(5, venta.getIdUsuario());
            else pst.setNull(5, Types.INTEGER);

            if (venta.getIdVendedor() != null) pst.setInt(6, venta.getIdVendedor());
            else pst.setNull(6, Types.INTEGER);

            String estado = (venta.getEstado() == null || venta.getEstado().isBlank())
                    ? "FINALIZADA" : venta.getEstado();
            pst.setString(7, estado);

            pst.setDouble(8, venta.getDescuentoGs());

            pst.setInt(9, venta.getDiasCredito());

            if (venta.getFechaVencimiento() != null)
                pst.setTimestamp(10, Timestamp.valueOf(venta.getFechaVencimiento()));
            else
                pst.setNull(10, Types.TIMESTAMP);

            String estadoPago = (venta.getEstadoPago() == null || venta.getEstadoPago().isBlank())
                    ? "PAGADO" : venta.getEstadoPago();
            pst.setString(11, estadoPago);

            int filas = pst.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) venta.setIdVenta(rs.getInt(1));
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error al insertar venta: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // =========================
    // READ - Obtener por ID
    // =========================
    public Ventas obtenerPorId(int idVenta) {
        String sql = "SELECT * FROM ventas WHERE id_venta = ?";
        Ventas venta = null;

        try (PreparedStatement pst = connection.prepareStatement(sql)) {

            pst.setInt(1, idVenta);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) venta = extraerVentaDeResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener venta: " + e.getMessage());
            e.printStackTrace();
        }

        return venta;
    }

    // =========================
    // READ - Obtener todas
    // =========================
    public List<Ventas> obtenerTodas() {
        String sql = "SELECT * FROM ventas ORDER BY fecha DESC";
        List<Ventas> ventas = new ArrayList<>();

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) ventas.add(extraerVentaDeResultSet(rs));

        } catch (SQLException e) {
            System.err.println("Error al obtener ventas: " + e.getMessage());
            e.printStackTrace();
        }

        return ventas;
    }

    // =========================
    // UPDATE
    // =========================
    public boolean actualizar(Ventas venta) {
        String sql = """
            UPDATE ventas
               SET fecha = ?, id_cliente = ?, total_gs = ?, tipo_pago = ?, id_usuario = ?, id_vendedor = ?, estado = ?
             WHERE id_venta = ?
        """;

        try (PreparedStatement pst = connection.prepareStatement(sql)) {

            pst.setTimestamp(1, Timestamp.valueOf(venta.getFecha()));

            if (venta.getIdCliente() != null) pst.setInt(2, venta.getIdCliente());
            else pst.setNull(2, Types.INTEGER);

            pst.setDouble(3, venta.getTotalGs());
            pst.setString(4, venta.getTipoPago());

            if (venta.getIdUsuario() != null) pst.setInt(5, venta.getIdUsuario());
            else pst.setNull(5, Types.INTEGER);

            if (venta.getIdVendedor() != null) pst.setInt(6, venta.getIdVendedor());
            else pst.setNull(6, Types.INTEGER);

            pst.setString(7, venta.getEstado());
            pst.setInt(8, venta.getIdVenta());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar venta: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // =========================
    // DELETE
    // =========================
    public boolean eliminar(int idVenta) {
        String sql = "DELETE FROM ventas WHERE id_venta = ?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idVenta);
            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar venta: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // =========================
    // CONSULTAS - PostgreSQL
    // =========================
    public double obtenerTotalVentasHoy() {
        String sql = "SELECT COALESCE(SUM(total_gs), 0) AS total FROM ventas WHERE fecha::date = CURRENT_DATE";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) return rs.getDouble("total");

        } catch (SQLException e) {
            System.err.println("Error total ventas hoy: " + e.getMessage());
            e.printStackTrace();
        }

        return 0.0;
    }

    public int obtenerCantidadVentasHoy() {
        String sql = "SELECT COUNT(*) AS cantidad FROM ventas WHERE fecha::date = CURRENT_DATE";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) return rs.getInt("cantidad");

        } catch (SQLException e) {
            System.err.println("Error cantidad ventas hoy: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    public List<Ventas> obtenerVentasHoy() {
        String sql = "SELECT * FROM ventas WHERE fecha::date = CURRENT_DATE ORDER BY fecha DESC";
        List<Ventas> ventas = new ArrayList<>();

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) ventas.add(extraerVentaDeResultSet(rs));

        } catch (SQLException e) {
            System.err.println("Error ventas hoy: " + e.getMessage());
            e.printStackTrace();
        }

        return ventas;
    }

    public List<Ventas> obtenerVentasMesActual() {
        String sql = """
            SELECT *
              FROM ventas
             WHERE date_trunc('month', fecha) = date_trunc('month', CURRENT_DATE)
             ORDER BY fecha DESC
        """;
        List<Ventas> ventas = new ArrayList<>();

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) ventas.add(extraerVentaDeResultSet(rs));

        } catch (SQLException e) {
            System.err.println("Error ventas mes actual: " + e.getMessage());
            e.printStackTrace();
        }

        return ventas;
    }

    public Ventas obtenerUltimaVenta() {
        String sql = "SELECT * FROM ventas ORDER BY id_venta DESC LIMIT 1";
        Ventas venta = null;

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) venta = extraerVentaDeResultSet(rs);

        } catch (SQLException e) {
            System.err.println("Error última venta: " + e.getMessage());
            e.printStackTrace();
        }

        return venta;
    }

    // =========================
    // NUMERO DE VENTA
    // =========================
    public int obtenerSiguienteNumeroVenta() {
        int numero = 1;
        String sql = "SELECT COALESCE(MAX(id_venta), 0) + 1 FROM ventas";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) numero = rs.getInt(1);

        } catch (Exception e) {
            System.out.println("Error obteniendo numero venta: " + e);
        }

        return numero;
    }

    // =========================
    // FILTRO (con vendedor/usuario/estado)
    // =========================
    public List<VentaRow> filtrarVentas(
        LocalDate desde,
        LocalDate hasta,
        String tipoPago,
        String clienteTexto,
        String estado,
        String usuario,
        String vendedor,
        Integer nroVenta
    ) {
        List<VentaRow> lista = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
            SELECT v.id_venta,
                   v.fecha,
                   COALESCE(c.nombre, 'OCASIONAL') AS cliente,
                   COALESCE(ven.nombre, '-')       AS vendedor,
                   COALESCE(u.usuario, '-')        AS usuario,
                   COALESCE(v.estado, '-')         AS estado,
                   v.tipo_pago,
                   v.total_gs,
                   COALESCE(v.estado_devolucion, 'NINGUNA') AS estado_devolucion
              FROM ventas v
              LEFT JOIN clientes   c   ON c.id_cliente   = v.id_cliente
              LEFT JOIN vendedores ven ON ven.id_vendedor = v.id_vendedor
              LEFT JOIN usuarios   u   ON u.id_usuario   = v.id_usuario
             WHERE 1=1
        """);

        List<Object> params = new ArrayList<>();

        if (desde != null) {
            sql.append(" AND v.fecha::date >= ? ");
            params.add(Date.valueOf(desde));
        }

        if (hasta != null) {
            sql.append(" AND v.fecha::date <= ? ");
            params.add(Date.valueOf(hasta));
        }

        if (tipoPago != null && !tipoPago.isBlank() && !tipoPago.equalsIgnoreCase("TODOS")) {
            sql.append(" AND v.tipo_pago = ? ");
            params.add(tipoPago);
        }

        if (clienteTexto != null && !clienteTexto.isBlank() && !clienteTexto.equalsIgnoreCase("TODOS")) {
            sql.append(" AND c.nombre ILIKE ? ");
            params.add("%" + clienteTexto.trim() + "%");
        }

        if (nroVenta != null) {
            sql.append(" AND v.id_venta = ? ");
            params.add(nroVenta);
        }

        if (estado != null && !estado.isBlank() && !estado.equalsIgnoreCase("TODOS")) {
            sql.append(" AND v.estado = ? ");
            params.add(estado);
        }

        // ✅ filtro por vendedor (combo trae nombre)
        if (vendedor != null && !vendedor.isBlank() && !vendedor.equalsIgnoreCase("TODOS")) {
            sql.append(" AND ven.nombre = ? ");
            params.add(vendedor);
        }

        // ✅ filtro por usuario (combo trae usuario/login)
        if (usuario != null && !usuario.isBlank() && !usuario.equalsIgnoreCase("TODOS")) {
            sql.append(" AND u.usuario = ? ");
            params.add(usuario);
        }

        sql.append(" ORDER BY v.fecha DESC ");

        try (PreparedStatement pst = connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                pst.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    lista.add(new VentaRow(
                        rs.getInt("id_venta"),
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getString("cliente"),
                        rs.getString("vendedor"),
                        rs.getString("usuario"),
                        rs.getString("estado"),
                        rs.getString("tipo_pago"),
                        rs.getDouble("total_gs"),
                        rs.getString("estado_devolucion")
                    ));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error filtrando ventas: " + e.getMessage());
            e.printStackTrace();
        }

        return lista;
    }

    // =========================
    // ResultSet -> Ventas (modelo)
    // =========================
    private Ventas extraerVentaDeResultSet(ResultSet rs) throws SQLException {
        Ventas venta = new Ventas();
        venta.setIdVenta(rs.getInt("id_venta"));

        Timestamp ts = rs.getTimestamp("fecha");
        if (ts != null) venta.setFecha(ts.toLocalDateTime());

        int idCliente = rs.getInt("id_cliente");
        if (!rs.wasNull()) venta.setIdCliente(idCliente);

        venta.setTotalGs(rs.getDouble("total_gs"));
        venta.setTipoPago(rs.getString("tipo_pago"));

        // Si existen en tu tabla:
        try {
            int idUsuario = rs.getInt("id_usuario");
            if (!rs.wasNull()) venta.setIdUsuario(idUsuario);
        } catch (SQLException ignored) {}

        try {
            int idVendedor = rs.getInt("id_vendedor");
            if (!rs.wasNull()) venta.setIdVendedor(idVendedor);
        } catch (SQLException ignored) {}

        try {
            venta.setEstado(rs.getString("estado"));
        } catch (SQLException ignored) {}
        
        try {
            venta.setDescuentoGs(rs.getDouble("descuento_gs"));
        } catch (SQLException ignored) {}

        try {
            venta.setDiasCredito(rs.getInt("dias_credito"));
            Timestamp fv = rs.getTimestamp("fecha_vencimiento");
            if (fv != null) venta.setFechaVencimiento(fv.toLocalDateTime());
            venta.setEstadoPago(rs.getString("estado_pago"));
        } catch (SQLException ignored) {}
        
        try {
            venta.setEstadoDevolucion(rs.getString("estado_devolucion"));
        } catch (SQLException ignored) {}
        
        return venta;
    }

    public void cerrarConexion() {
        try {
            if (connection != null) connection.close();
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexión: " + e.getMessage());
        }
    }
    
    public static class DetalleRow {
        public String producto;
        public int idProducto;
        public int cantidad;
        public double precioUnitario;
        public double subtotal;

        public DetalleRow(String producto, int idProducto, int cantidad, double precioUnitario, double subtotal) {
            this.producto = producto;
            this.idProducto = idProducto;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
            this.subtotal = subtotal;
        }
    }

    public List<DetalleRow> obtenerDetalle(int idVenta) {
        List<DetalleRow> lista = new ArrayList<>();
        String sql = """
            SELECT p.nombre, p.id_producto, d.cantidad, d.precio_unitario, d.subtotal
              FROM detalle_ventas d
              JOIN productos p ON p.id_producto = d.id_producto
             WHERE d.id_venta = ?
        """;
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idVenta);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    lista.add(new DetalleRow(
                        rs.getString("nombre"),
                        rs.getInt("id_producto"),
                        rs.getInt("cantidad"),
                        rs.getDouble("precio_unitario"),
                        rs.getDouble("subtotal")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error detalle venta: " + e.getMessage());
        }
        return lista;
    }
    
    public boolean insertarDetalle(int idVenta, int idProducto, int cantidad, double precioUnitario, double subtotal) {
        String sql = "INSERT INTO detalle_ventas (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idVenta);
            pst.setInt(2, idProducto);
            pst.setInt(3, cantidad);
            pst.setDouble(4, precioUnitario);
            pst.setDouble(5, subtotal);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar detalle: " + e.getMessage());
            return false;
        }
    }
    
    public String cancelarVenta(int idVenta) {
        // 1. Verificar estado actual
        Ventas venta = obtenerPorId(idVenta);
        if (venta == null) return "ERROR: Venta no encontrada.";
        if ("ANULADO".equals(venta.getEstado())) return "YA_CANCELADA";

        // 2. Verificar devolución completa
        if ("COMPLETA".equals(venta.getEstadoDevolucion()))
            return "DEVOLUCION_COMPLETA";

        // 3. Verificar pagos de crédito
        String sqlPagos = "SELECT COUNT(*) FROM pagos_credito WHERE id_venta = ?";
        try (PreparedStatement ps = connection.prepareStatement(sqlPagos)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0)
                    return "TIENE_PAGOS";
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }

        // 4. Obtener detalle para revertir stock
        List<DetalleRow> detalle = obtenerDetalle(idVenta);

        try {
            connection.setAutoCommit(false);

            // Cambiar estado venta a ANULADO
            String sqlAnular = "UPDATE ventas SET estado = 'ANULADO' WHERE id_venta = ?";
            try (PreparedStatement ps = connection.prepareStatement(sqlAnular)) {
                ps.setInt(1, idVenta);
                ps.executeUpdate();
            }

            // Revertir stock
            String sqlStock = "UPDATE productos SET stock = stock + ? WHERE id_producto = ?";
            for (DetalleRow d : detalle) {
                try (PreparedStatement ps = connection.prepareStatement(sqlStock)) {
                    ps.setInt(1, d.cantidad);
                    ps.setInt(2, d.idProducto);
                    ps.executeUpdate();
                }
            }

            // Actualizar comisión a VENTA_CANCELADA
            String sqlComision = """
                UPDATE comisiones SET estado = 'VENTA_CANCELADA'
                WHERE id_venta = ? AND (pagado = FALSE OR pagado IS NULL)
            """;
            try (PreparedStatement ps = connection.prepareStatement(sqlComision)) {
                ps.setInt(1, idVenta);
                ps.executeUpdate();
            }

            connection.commit();
            return "OK";

        } catch (SQLException e) {
            try { connection.rollback(); } catch (SQLException ex) {}
            return "ERROR: " + e.getMessage();
        } finally {
            try { connection.setAutoCommit(true); } catch (SQLException ex) {}
        }
    }
}

