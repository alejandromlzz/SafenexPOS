package Modelo;

import Servicio.SupabaseProductsService;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ComprasDAO {

    public static class CompraRow {
        public int idCompra;
        public LocalDateTime fecha;
        public String proveedor, tipoPago, usuario, estado;
        public long totalGs;

        public CompraRow(int idCompra, LocalDateTime fecha, String proveedor, long totalGs, String tipoPago, String usuario, String estado) {
            this.idCompra = idCompra; this.fecha = fecha; this.proveedor = proveedor;
            this.totalGs = totalGs; this.tipoPago = tipoPago;
            this.usuario = usuario; this.estado = estado;
        }
    }

    public static class DetalleCompraRow {
        public int idDetalle;
        public int idProducto;
        public int cantidad;

        public String producto;

        public long precioUnitario;

        public DetalleCompraRow(
            int idDetalle,
            int idProducto,
            String producto,
            int cantidad,
            long precioUnitario
        ) {
            this.idDetalle = idDetalle;
            this.idProducto = idProducto;
            this.producto = producto;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
        }

        public long getSubtotal() {
            return cantidad * precioUnitario;
        }
    }
    
    public List<CompraRow> filtrarCompras(LocalDate desde, LocalDate hasta,
            String proveedor, String tipoPago, Integer nroCompra, String estado) {

        List<CompraRow> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT c.id_compra, c.fecha,
                   COALESCE(p.nombre, '-') AS proveedor,
                   c.total_gs, c.tipo_pago,
                   COALESCE(u.usuario, '-') AS usuario,
                   COALESCE(c.estado, 'FINALIZADA') AS estado
              FROM compras c
              LEFT JOIN proveedores p ON p.id_proveedor = c.id_proveedor
              LEFT JOIN usuarios    u ON u.id_usuario   = c.id_usuario
             WHERE 1=1
        """);

        List<Object> params = new ArrayList<>();
        if (desde != null)    { sql.append(" AND c.fecha::date >= ? "); params.add(Date.valueOf(desde)); }
        if (hasta != null)    { sql.append(" AND c.fecha::date <= ? "); params.add(Date.valueOf(hasta)); }
        if (proveedor != null && !proveedor.isBlank() && !proveedor.equalsIgnoreCase("TODOS"))
                              { sql.append(" AND p.nombre ILIKE ? ");   params.add("%" + proveedor.trim() + "%"); }
        if (tipoPago != null && !tipoPago.isBlank() && !tipoPago.equalsIgnoreCase("TODOS"))
                              { sql.append(" AND c.tipo_pago = ? ");    params.add(tipoPago); }
        if (nroCompra != null){ sql.append(" AND c.id_compra = ? ");    params.add(nroCompra); }
        if (estado != null && !estado.isBlank() && !estado.equalsIgnoreCase("TODOS"))
                              { sql.append(" AND c.estado = ? ");       params.add(estado); }
        sql.append(" ORDER BY c.fecha DESC ");

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha");
                    lista.add(new CompraRow(
                        rs.getInt("id_compra"),
                        ts != null ? ts.toLocalDateTime() : null,
                        rs.getString("proveedor"), rs.getLong("total_gs"),
                        rs.getString("tipo_pago"), rs.getString("usuario"),
                        rs.getString("estado")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error filtrando compras: " + e.getMessage());
        }
        return lista;
    }

    public List<DetalleCompraRow> obtenerDetalle(int idCompra) {
        List<DetalleCompraRow> lista = new ArrayList<>();
        String sql = """
            SELECT
                dc.id_detalle,
                dc.id_producto,
                p.nombre,
                dc.cantidad,
                dc.precio_unitario
            FROM detalle_compras dc
            JOIN productos p
                ON p.id_producto = dc.id_producto
            WHERE dc.id_compra = ?
        """;
        try (
            Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setInt(1, idCompra);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    lista.add(new DetalleCompraRow(
                        rs.getInt("id_detalle"),
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getInt("cantidad"),
                        rs.getLong("precio_unitario")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error detalle compra: " + e.getMessage());
        }
        return lista;
    }

    public CompraRow obtenerPorId(int idCompra) {
        String sql = """
            SELECT c.id_compra, c.fecha,
                   COALESCE(p.nombre, '-') AS proveedor,
                   c.total_gs, c.tipo_pago,
                   COALESCE(u.usuario, '-') AS usuario,
                   COALESCE(c.estado, 'FINALIZADA') AS estado
              FROM compras c
              LEFT JOIN proveedores p ON p.id_proveedor = c.id_proveedor
              LEFT JOIN usuarios    u ON u.id_usuario   = c.id_usuario
             WHERE c.id_compra = ?
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCompra);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha");
                    return new CompraRow(
                        rs.getInt("id_compra"),
                        ts != null ? ts.toLocalDateTime() : null,
                        rs.getString("proveedor"), rs.getLong("total_gs"),
                        rs.getString("tipo_pago"), rs.getString("usuario"),
                        rs.getString("estado")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obtener compra: " + e.getMessage());
        }
        return null;
    }
    
    public int registrarCompra(
        int idProveedor,
        String tipoPago,
        int idUsuario,
        List<CompraDetalle> detalles,
        Integer idCuentaBanco
    ) throws Exception {

        if (detalles == null || detalles.isEmpty()) {
            throw new Exception("La compra no tiene productos.");
        }

        long totalGs = 0;

        for (CompraDetalle d : detalles) {
            totalGs += d.getSubtotal();
        }

        CajaDAO cajaDAO = new CajaDAO();

        if ("EFECTIVO".equals(tipoPago) && !cajaDAO.hayCajaAbierta()) {
            throw new Exception("No hay una caja abierta.");
        }

        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            try {
                String estadoPago =
                        "CREDITO".equals(tipoPago)
                        ? "PENDIENTE"
                        : "PAGADO";

                long saldoPendiente =
                        "CREDITO".equals(tipoPago)
                        ? totalGs
                        : 0;

                // Insertar Compra
                String sqlCompra = """
                    INSERT INTO compras (
                        fecha,
                        id_proveedor,
                        total_gs,
                        tipo_pago,
                        estado,
                        estado_pago,
                        saldo_pendiente,
                        id_usuario
                    )
                    VALUES (?, ?, ?, ?, 'FINALIZADA', ?, ?, ?)
                """;

                int idCompra = 0;

                try (PreparedStatement ps = con.prepareStatement(
                        sqlCompra,
                        Statement.RETURN_GENERATED_KEYS)) {

                    ps.setTimestamp(1,
                            Timestamp.valueOf(LocalDateTime.now()));

                    ps.setInt(2, idProveedor);
                    ps.setLong(3, totalGs);
                    ps.setString(4, tipoPago);
                    ps.setString(5, estadoPago);
                    ps.setLong(6, saldoPendiente);
                    ps.setInt(7, idUsuario);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            idCompra = rs.getInt(1);
                        }
                    }
                }

                // Detalle + Stock
                String sqlDetalle = """
                    INSERT INTO detalle_compras (
                        id_compra,
                        id_producto,
                        cantidad,
                        precio_unitario,
                        subtotal
                    )
                    VALUES (?, ?, ?, ?, ?)
                """;

                String sqlStock = """
                    UPDATE productos
                    SET stock = stock + ?,
                        precio_compra = ?
                    WHERE id_producto = ?
                """;

                PreparedStatement psDetalle =con.prepareStatement(sqlDetalle);

                PreparedStatement psStock = con.prepareStatement(sqlStock);

                for (CompraDetalle d : detalles) {

                    // detalle
                    psDetalle.setInt(1, idCompra);
                    psDetalle.setInt(2, d.getIdProducto());
                    psDetalle.setInt(3, d.getCantidad());
                    psDetalle.setLong(4, d.getPrecioUnitario());
                    psDetalle.setLong(5, d.getSubtotal());

                    psDetalle.addBatch();

                    // stock
                    psStock.setInt(1, d.getCantidad());
                    psStock.setLong(2, d.getPrecioUnitario());
                    psStock.setInt(3, d.getIdProducto());

                    psStock.addBatch();
                }

                psDetalle.executeBatch();
                psStock.executeBatch();

                psDetalle.close();
                psStock.close();

                con.commit();
                
                ProductosDAO productosDAO =
                        new ProductosDAO();

                ProductoWebDAO productoWebDAO =
                        new ProductoWebDAO();

                SupabaseProductsService supabase =
                        new SupabaseProductsService();

                for (CompraDetalle d : detalles) {

                    Productos producto =
                            productosDAO.buscarPorId(
                                    d.getIdProducto()
                            );

                    ProductoWeb web =
                            productoWebDAO.buscarPorIdProducto(
                                    d.getIdProducto()
                            );

                    if(web != null){
                        supabase.upsertProducto(
                                producto,
                                web
                        );
                    }
                }

                // Movimiento Caja/Banco
                String desc = "Compra #" + idCompra;

                if ("EFECTIVO".equals(tipoPago)) {

                    cajaDAO.registrarMovimiento(
                            "EGRESO",
                            "COMPRA",
                            desc,
                            totalGs,
                            idCompra,
                            idUsuario
                    );

                } else if (
                        ("TRANSFERENCIA".equals(tipoPago)
                        || "QR".equals(tipoPago))
                        && idCuentaBanco != null
                ) {

                    cajaDAO.registrarMovimientoBanco(
                            idCuentaBanco,
                            "EGRESO",
                            "COMPRA",
                            desc,
                            totalGs,
                            idCompra,
                            idUsuario
                    );
                }

                return idCompra;

            } catch (Exception e) {

                con.rollback();
                throw e;
            }
        }
    }
    
    public double obtenerTotalPagadoCompra(int idCompra) {
        String sql = """
            SELECT COALESCE(SUM(monto), 0)
            FROM pagos_compra
            WHERE id_compra = ?
        """;

        try (Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCompra);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo pagos compra: " + e.getMessage());
        }
        return 0;
    }

    public String cancelarCompra(int idCompra, String metodoDevolucion, Integer idCuentaBanco, int idUsuario) {
        List<DetalleCompraRow> detalle = obtenerDetalle(idCompra);
        if (detalle.isEmpty()) {
            return "ERROR: La compra no tiene detalle registrado.";
        }

        LocalDateTime fechaCompra = null;

        long saldoPendiente = 0;
        long totalCompra = 0;
        String tipoPago = "";

        try (
            Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement("""
                SELECT fecha,
                       saldo_pendiente,
                       total_gs,
                       tipo_pago
                FROM compras
                WHERE id_compra = ?
            """)
        ) {

            ps.setInt(1, idCompra);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Timestamp ts = rs.getTimestamp("fecha");

                    if (ts != null) {
                        fechaCompra = ts.toLocalDateTime();
                    }

                    saldoPendiente = rs.getLong("saldo_pendiente");
                    totalCompra = rs.getLong("total_gs");
                    tipoPago = rs.getString("tipo_pago");
                }
            }

        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }

        if (fechaCompra == null) {
            return "ERROR: No se pudo obtener la fecha de la compra.";
        }

        // validar ventas posteriores
        String sqlVenta = """
            SELECT COUNT(*)
            FROM detalle_ventas dv
            JOIN ventas v
                ON v.id_venta = dv.id_venta
            WHERE dv.id_producto = ?
            AND v.fecha > ?
            AND v.estado != 'ANULADO'
        """;

        try (
            Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sqlVenta)
        ) {

            for (DetalleCompraRow d : detalle) {

                ps.setInt(1, d.idProducto);
                ps.setTimestamp(2, Timestamp.valueOf(fechaCompra));

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {
                        return "NO_CANCELABLE:" + d.producto;
                    }
                }
            }

        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }

        long montoPagado = totalCompra - saldoPendiente;

        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            try {
                // cancelar compra
                try (
                    PreparedStatement ps = con.prepareStatement("""
                        UPDATE compras
                        SET estado = 'CANCELADA'
                        WHERE id_compra = ?
                    """)
                ) {

                    ps.setInt(1, idCompra);
                    ps.executeUpdate();
                }

                // revertir stock
                try (
                    PreparedStatement ps = con.prepareStatement("""
                        UPDATE productos
                        SET stock = stock - ?
                        WHERE id_producto = ?
                    """)
                ) {
                    for (DetalleCompraRow d : detalle) {

                        ps.setInt(1, d.cantidad);
                        ps.setInt(2, d.idProducto);

                        ps.executeUpdate();
                    }
                }

                // DEVOLUCIÓN DE DINERO
                if (montoPagado > 0) {
                    CajaDAO cajaDAO = new CajaDAO();

                    String descripcion = "Devolución compra cancelada #" + idCompra;

                    // ACEPTAR "CAJA" o "BANCO"
                    if ("CAJA".equals(metodoDevolucion)) {
                        if (!cajaDAO.hayCajaAbierta()) {
                            con.rollback();
                            return "ERROR: No hay caja abierta.";
                        }

                        cajaDAO.registrarMovimiento(
                            "INGRESO",
                            "DEVOLUCION_COMPRA",
                            descripcion,
                            montoPagado,
                            idCompra,
                            idUsuario
                        );
                    } 
                    else if ("BANCO".equals(metodoDevolucion)) {
                        if (idCuentaBanco == null) {
                            con.rollback();
                            return "ERROR: Debe seleccionar una cuenta bancaria.";
                        }

                        cajaDAO.registrarMovimientoBanco(
                            idCuentaBanco,
                            "INGRESO",
                            "DEVOLUCION_COMPRA",
                            descripcion,
                            montoPagado,
                            idCompra,
                            idUsuario
                        );
                    }

                    // guardar devolución
                    try (
                        PreparedStatement ps = con.prepareStatement("""
                            INSERT INTO devoluciones_compra (
                                id_compra,
                                monto,
                                metodo,
                                id_cuenta_banco,
                                observacion
                            )
                            VALUES (?, ?, ?, ?, ?)
                        """)
                    ) {
                        ps.setInt(1, idCompra);
                        ps.setLong(2, montoPagado);
                        ps.setString(3, metodoDevolucion);  // ✅ Ahora acepta "CAJA" o "BANCO"

                        if (idCuentaBanco != null) {
                            ps.setInt(4, idCuentaBanco);
                        } else {
                            ps.setNull(4, Types.INTEGER);
                        }

                        ps.setString(5, "Compra cancelada con devolución");
                        ps.executeUpdate();
                    }
                }

                con.commit();
                return "OK";
            } catch (Exception e) {
                con.rollback();
                return "ERROR: " + e.getMessage();
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }
    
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