package Modelo;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ComprasDAO {

    private final Connection connection;

    public ComprasDAO() {
        this.connection = Conexion.getConnection();
    }

    // ======== Row para tabla historial ========
    public static class CompraRow {
        public int idCompra;
        public LocalDateTime fecha;
        public String proveedor;
        public double totalGs;
        public String tipoPago;
        public String usuario;
        public String estado;

        public CompraRow(int idCompra, LocalDateTime fecha, String proveedor,
                         double totalGs, String tipoPago, String usuario, String estado) {
            this.idCompra  = idCompra;
            this.fecha     = fecha;
            this.proveedor = proveedor;
            this.totalGs   = totalGs;
            this.tipoPago  = tipoPago;
            this.usuario   = usuario;
            this.estado    = estado;
        }
    }

    // ======== Row para detalle ========
    public static class DetalleCompraRow {
        public int idDetalle;
        public int idProducto;
        public String producto;
        public int cantidad;
        public double precioUnitario;
        public double subtotal;

        public DetalleCompraRow(int idDetalle, int idProducto, String producto,
                                int cantidad, double precioUnitario, double subtotal) {
            this.idDetalle      = idDetalle;
            this.idProducto     = idProducto;
            this.producto       = producto;
            this.cantidad       = cantidad;
            this.precioUnitario = precioUnitario;
            this.subtotal       = subtotal;
        }
    }

    // =========================
    // FILTRAR COMPRAS
    // =========================
    public List<CompraRow> filtrarCompras(
            LocalDate desde, LocalDate hasta,
            String proveedor, String tipoPago,
            Integer nroCompra, String estado) {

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

        if (desde != null) {
            sql.append(" AND c.fecha::date >= ? ");
            params.add(Date.valueOf(desde));
        }
        if (hasta != null) {
            sql.append(" AND c.fecha::date <= ? ");
            params.add(Date.valueOf(hasta));
        }
        if (proveedor != null && !proveedor.isBlank() && !proveedor.equalsIgnoreCase("TODOS")) {
            sql.append(" AND p.nombre ILIKE ? ");
            params.add("%" + proveedor.trim() + "%");
        }
        if (tipoPago != null && !tipoPago.isBlank() && !tipoPago.equalsIgnoreCase("TODOS")) {
            sql.append(" AND c.tipo_pago = ? ");
            params.add(tipoPago);
        }
        if (nroCompra != null) {
            sql.append(" AND c.id_compra = ? ");
            params.add(nroCompra);
        }
        if (estado != null && !estado.isBlank() && !estado.equalsIgnoreCase("TODOS")) {
            sql.append(" AND c.estado = ? ");
            params.add(estado);
        }

        sql.append(" ORDER BY c.fecha DESC ");

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha");
                    lista.add(new CompraRow(
                        rs.getInt("id_compra"),
                        ts != null ? ts.toLocalDateTime() : null,
                        rs.getString("proveedor"),
                        rs.getDouble("total_gs"),
                        rs.getString("tipo_pago"),
                        rs.getString("usuario"),
                        rs.getString("estado")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error filtrando compras: " + e.getMessage());
        }
        return lista;
    }

    // =========================
    // OBTENER DETALLE
    // =========================
    public List<DetalleCompraRow> obtenerDetalle(int idCompra) {
        List<DetalleCompraRow> lista = new ArrayList<>();
        String sql = """
            SELECT dc.id_detalle, dc.id_producto, p.nombre,
                   dc.cantidad, dc.precio_unitario, dc.subtotal
              FROM detalle_compras dc
              JOIN productos p ON p.id_producto = dc.id_producto
             WHERE dc.id_compra = ?
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idCompra);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new DetalleCompraRow(
                        rs.getInt("id_detalle"),
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getInt("cantidad"),
                        rs.getDouble("precio_unitario"),
                        rs.getDouble("subtotal")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error detalle compra: " + e.getMessage());
        }
        return lista;
    }

    // =========================
    // OBTENER COMPRA POR ID
    // =========================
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
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idCompra);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha");
                    return new CompraRow(
                        rs.getInt("id_compra"),
                        ts != null ? ts.toLocalDateTime() : null,
                        rs.getString("proveedor"),
                        rs.getDouble("total_gs"),
                        rs.getString("tipo_pago"),
                        rs.getString("usuario"),
                        rs.getString("estado")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obtener compra: " + e.getMessage());
        }
        return null;
    }

    // =========================
    // CANCELAR COMPRA
    // =========================
    public String cancelarCompra(int idCompra) {
        // 1. Obtener detalle y fecha de la compra
        List<DetalleCompraRow> detalle = obtenerDetalle(idCompra);
        if (detalle.isEmpty()) return "ERROR: La compra no tiene detalle registrado.";

        // Obtener fecha de la compra
        LocalDateTime fechaCompra = null;
        String sqlFecha = "SELECT fecha FROM compras WHERE id_compra = ?";
        try (PreparedStatement ps = connection.prepareStatement(sqlFecha)) {
            ps.setInt(1, idCompra);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha");
                    if (ts != null) fechaCompra = ts.toLocalDateTime();
                }
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }

        if (fechaCompra == null) return "ERROR: No se pudo obtener la fecha de la compra.";

        // 2. Verificar si algún producto fue vendido después de la compra
        String sqlVenta = """
            SELECT COUNT(*) FROM detalle_ventas dv
              JOIN ventas v ON v.id_venta = dv.id_venta
             WHERE dv.id_producto = ?
               AND v.fecha > ?
               AND v.estado != 'ANULADO'
        """;

        try {
            for (DetalleCompraRow d : detalle) {
                try (PreparedStatement ps = connection.prepareStatement(sqlVenta)) {
                    ps.setInt(1, d.idProducto);
                    ps.setTimestamp(2, Timestamp.valueOf(fechaCompra));
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            return "NO_CANCELABLE:" + d.producto;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }

        // 3. Cancelar — revertir stock y cambiar estado
        try {
            connection.setAutoCommit(false);

            String sqlEstado = "UPDATE compras SET estado = 'CANCELADA' WHERE id_compra = ?";
            try (PreparedStatement ps = connection.prepareStatement(sqlEstado)) {
                ps.setInt(1, idCompra);
                ps.executeUpdate();
            }

            String sqlStock = "UPDATE productos SET stock = stock - ? WHERE id_producto = ?";
            for (DetalleCompraRow d : detalle) {
                try (PreparedStatement ps = connection.prepareStatement(sqlStock)) {
                    ps.setInt(1, d.cantidad);
                    ps.setInt(2, d.idProducto);
                    ps.executeUpdate();
                }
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