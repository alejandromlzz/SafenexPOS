package Modelo;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PresupuestosDAO {

    public static class PresupuestoRow {
        public int idPresupuesto;
        public LocalDateTime fecha;
        public String cliente, tipoPago, estado, usuario, vendedor;
        public double totalGs, descuentoGs;

        public PresupuestoRow(int idPresupuesto, LocalDateTime fecha, String cliente,
                              double totalGs, double descuentoGs, String tipoPago,
                              String estado, String usuario, String vendedor) {
            this.idPresupuesto = idPresupuesto; this.fecha = fecha; this.cliente = cliente;
            this.totalGs = totalGs; this.descuentoGs = descuentoGs; this.tipoPago = tipoPago;
            this.estado = estado; this.usuario = usuario; this.vendedor = vendedor;
        }
    }

    public int guardar(Integer idCliente, double totalGs, double descuentoGs, String tipoPago, Integer idUsuario, Integer idVendedor, String observacion, List<DetallePresupuestos> detalle) {
        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            try {
                int idPresupuesto = 0;
                String sql = """
                    INSERT INTO presupuestos
                    (id_cliente, total_gs, descuento_gs, tipo_pago, id_usuario, id_vendedor, observacion)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    if (idCliente != null) ps.setInt(1, idCliente); else ps.setNull(1, Types.INTEGER);
                    ps.setDouble(2, totalGs); ps.setDouble(3, descuentoGs);
                    ps.setString(4, tipoPago);
                    if (idUsuario != null) ps.setInt(5, idUsuario); else ps.setNull(5, Types.INTEGER);
                    if (idVendedor != null) ps.setInt(6, idVendedor); else ps.setNull(6, Types.INTEGER);
                    ps.setString(7, observacion);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) idPresupuesto = rs.getInt(1);
                    }
                }
                insertarDetalle(con, idPresupuesto, detalle);
                con.commit();
                return idPresupuesto;
            } catch (SQLException e) {
                con.rollback();
                System.err.println("Error guardando presupuesto: " + e.getMessage());
                return -1;
            }
        } catch (SQLException e) {
            System.err.println("Error de conexión: " + e.getMessage());
            return -1;
        }
    }

    public boolean actualizar(int idPresupuesto, Integer idCliente, double totalGs, double descuentoGs, String tipoPago, Integer idVendedor, List<DetallePresupuestos> detalle) {
        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            try {
                String sql = """
                    UPDATE presupuestos SET
                        id_cliente = ?, total_gs = ?, descuento_gs = ?,
                        tipo_pago = ?, id_vendedor = ?
                    WHERE id_presupuesto = ?
                """;
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    if (idCliente != null) ps.setInt(1, idCliente); else ps.setNull(1, Types.INTEGER);
                    ps.setDouble(2, totalGs); ps.setDouble(3, descuentoGs);
                    ps.setString(4, tipoPago);
                    if (idVendedor != null) ps.setInt(5, idVendedor); else ps.setNull(5, Types.INTEGER);
                    ps.setInt(6, idPresupuesto);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM detalle_presupuesto WHERE id_presupuesto = ?")) {
                    ps.setInt(1, idPresupuesto); ps.executeUpdate();
                }
                insertarDetalle(con, idPresupuesto, detalle);
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                System.err.println("Error actualizando presupuesto: " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.err.println("Error de conexión: " + e.getMessage());
            return false;
        }
    }

    private void insertarDetalle(Connection con, int idPresupuesto, List<DetallePresupuestos> detalle) throws SQLException {
        String sql = """
            INSERT INTO detalle_presupuesto (id_presupuesto, id_producto, cantidad, precio_unitario, subtotal)
            VALUES (?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (DetallePresupuestos d : detalle) {
                ps.setInt(1, idPresupuesto);
                ps.setInt(2, d.getIdProducto());
                ps.setInt(3, d.getCantidad());
                ps.setDouble(4, d.getPrecioUnitario());
                ps.setDouble(5, d.getSubtotal());
                ps.executeUpdate();
            }
        }
    }

    public Presupuestos obtenerPorId(int idPresupuesto) {
        String sql = """
            SELECT p.*,
                   COALESCE(c.nombre, 'OCASIONAL') AS nombre_cliente
            FROM presupuestos p
            LEFT JOIN clientes c
                   ON c.id_cliente = p.id_cliente
            WHERE p.id_presupuesto = ?
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPresupuesto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Presupuestos p = new Presupuestos();
                    p.setIdPresupuesto(rs.getInt("id_presupuesto"));
                    if (rs.getObject("id_cliente") != null)
                        p.setIdCliente(rs.getInt("id_cliente"));
                    if (rs.getObject("id_usuario") != null)
                        p.setIdUsuario(rs.getInt("id_usuario"));
                    if (rs.getObject("id_vendedor") != null)
                        p.setIdVendedor(rs.getInt("id_vendedor"));
                    p.setNombre(rs.getString("nombre_cliente"));
                    p.setDescuentoGs(rs.getDouble("descuento_gs"));
                    p.setTipoPago(rs.getString("tipo_pago"));
                    p.setEstado(rs.getString("estado"));
                    p.setObservacion(rs.getString("observacion"));
                    p.setTotalGs(rs.getDouble("total_gs"));
                    Timestamp ts = rs.getTimestamp("fecha_creacion");
                    if (ts != null)
                        p.setFechaCreacion(ts.toLocalDateTime());
                    return p;
                }
            }
        } catch (SQLException e) {
            System.err.println(
                "Error obteniendo presupuesto: "
                + e.getMessage()
            );
        }
        return null;
    }

    public List<DetallePresupuestos> obtenerDetalle(int idPresupuesto) {
        List<DetallePresupuestos> lista = new ArrayList<>();
        String sql = """
            SELECT
                dp.id_detalle,
                dp.id_presupuesto,
                dp.id_producto,
                dp.cantidad,
                dp.precio_unitario,
                dp.subtotal
            FROM detalle_presupuesto dp
            WHERE dp.id_presupuesto = ?
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPresupuesto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetallePresupuestos d = new DetallePresupuestos();
                    d.setIdDetalle(rs.getInt("id_detalle"));
                    d.setIdPresupuesto(rs.getInt("id_presupuesto"));
                    d.setIdProducto(rs.getInt("id_producto"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitario(rs.getDouble("precio_unitario"));
                    d.setSubtotal(rs.getDouble("subtotal"));
                    lista.add(d);
                }
            }
        } catch (SQLException e) {
            System.err.println(
                "Error obteniendo detalle presupuesto: "
                + e.getMessage()
            );
        }
        return lista;
    }

    public List<PresupuestoRow> filtrar(String cliente, String estado, Integer nro) {
        List<PresupuestoRow> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT p.id_presupuesto, p.fecha_creacion,
                   COALESCE(c.nombre, 'OCASIONAL') AS cliente,
                   p.total_gs, p.descuento_gs, p.tipo_pago, p.estado,
                   COALESCE(u.usuario, '-') AS usuario,
                   COALESCE(v.nombre || ' ' || v.apellido, '-') AS vendedor
              FROM presupuestos p
              LEFT JOIN clientes   c ON c.id_cliente  = p.id_cliente
              LEFT JOIN usuarios   u ON u.id_usuario  = p.id_usuario
              LEFT JOIN vendedores v ON v.id_vendedor = p.id_vendedor
             WHERE 1=1
        """);
        List<Object> params = new ArrayList<>();
        if (cliente != null && !cliente.isBlank() && !cliente.equalsIgnoreCase("TODOS"))
            { sql.append(" AND c.nombre ILIKE ? "); params.add("%" + cliente.trim() + "%"); }
        if (estado != null && !estado.isBlank() && !estado.equalsIgnoreCase("TODOS"))
            { sql.append(" AND p.estado = ? ");    params.add(estado); }
        if (nro != null)
            { sql.append(" AND p.id_presupuesto = ? "); params.add(nro); }
        sql.append(" ORDER BY p.fecha_creacion DESC ");

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha_creacion");
                    lista.add(new PresupuestoRow(
                        rs.getInt("id_presupuesto"),
                        ts != null ? ts.toLocalDateTime() : null,
                        rs.getString("cliente"), rs.getDouble("total_gs"),
                        rs.getDouble("descuento_gs"), rs.getString("tipo_pago"),
                        rs.getString("estado"), rs.getString("usuario"),
                        rs.getString("vendedor")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error filtrando presupuestos: " + e.getMessage());
        }
        return lista;
    }

    public int siguienteNumero() {
        String sql = "SELECT COALESCE(MAX(id_presupuesto), 0) + 1 FROM presupuestos";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Error obteniendo siguiente número: " + e.getMessage());
        }
        return 1;
    }

    public boolean marcarFacturado(int idPresupuesto) {
        return actualizarEstado(idPresupuesto, "FACTURADO");
    }

    public boolean cancelar(int idPresupuesto) {
        return actualizarEstado(idPresupuesto, "CANCELADO");
    }

    private boolean actualizarEstado(int idPresupuesto, String estado) {
        String sql = "UPDATE presupuestos SET estado = UPPER(?) WHERE id_presupuesto = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado); ps.setInt(2, idPresupuesto);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error actualizando estado presupuesto: " + e.getMessage());
        }
        return false;
    }
}