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

    public static class DetallePresupuestoRow {
        public int idDetalle, idProducto, cantidad;
        public String producto, codigoBarra;
        public double precioUnitario, subtotal;

        public DetallePresupuestoRow(int idDetalle, int idProducto, String producto,
                                      String codigoBarra, int cantidad,
                                      double precioUnitario, double subtotal) {
            this.idDetalle = idDetalle; this.idProducto = idProducto;
            this.producto = producto; this.codigoBarra = codigoBarra;
            this.cantidad = cantidad; this.precioUnitario = precioUnitario;
            this.subtotal = subtotal;
        }
    }

    public static class PresupuestoCompleto {
        public int idPresupuesto;
        public LocalDateTime fecha;
        public Integer idCliente, idUsuario, idVendedor;
        public String cliente, tipoPago, estado, vendedor, observacion;
        public double totalGs, descuentoGs;
    }

    public int guardar(Integer idCliente, double totalGs, double descuentoGs,
                       String tipoPago, Integer idUsuario, Integer idVendedor,
                       String observacion, List<DetallePresupuestoRow> detalle) {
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

    public boolean actualizar(int idPresupuesto, Integer idCliente, double totalGs,
                              double descuentoGs, String tipoPago, Integer idVendedor,
                              List<DetallePresupuestoRow> detalle) {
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
                        "DELETE FROM detalle_presupuestos WHERE id_presupuesto = ?")) {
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

    private void insertarDetalle(Connection con, int idPresupuesto,
                                  List<DetallePresupuestoRow> detalle) throws SQLException {
        String sql = """
            INSERT INTO detalle_presupuestos (id_presupuesto, id_producto, cantidad, precio_unitario, subtotal)
            VALUES (?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (DetallePresupuestoRow d : detalle) {
                ps.setInt(1, idPresupuesto); ps.setInt(2, d.idProducto);
                ps.setInt(3, d.cantidad); ps.setDouble(4, d.precioUnitario);
                ps.setDouble(5, d.subtotal); ps.executeUpdate();
            }
        }
    }

    public PresupuestoCompleto obtenerPorId(int idPresupuesto) {
        String sql = """
            SELECT p.*,
                   COALESCE(c.nombre, 'OCASIONAL') AS nombre_cliente,
                   COALESCE(v.nombre || ' ' || v.apellido, '-') AS nombre_vendedor
              FROM presupuestos p
              LEFT JOIN clientes   c ON c.id_cliente  = p.id_cliente
              LEFT JOIN vendedores v ON v.id_vendedor = p.id_vendedor
             WHERE p.id_presupuesto = ?
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPresupuesto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PresupuestoCompleto p = new PresupuestoCompleto();
                    p.idPresupuesto = rs.getInt("id_presupuesto");
                    Timestamp ts = rs.getTimestamp("fecha");
                    p.fecha = ts != null ? ts.toLocalDateTime() : null;
                    p.idCliente  = rs.getObject("id_cliente")  != null ? rs.getInt("id_cliente")  : null;
                    p.idUsuario  = rs.getObject("id_usuario")  != null ? rs.getInt("id_usuario")  : null;
                    p.idVendedor = rs.getObject("id_vendedor") != null ? rs.getInt("id_vendedor") : null;
                    p.cliente = rs.getString("nombre_cliente");
                    p.vendedor = rs.getString("nombre_vendedor");
                    p.totalGs = rs.getDouble("total_gs");
                    p.descuentoGs = rs.getDouble("descuento_gs");
                    p.tipoPago = rs.getString("tipo_pago");
                    p.estado = rs.getString("estado");
                    p.observacion = rs.getString("observacion");
                    return p;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo presupuesto: " + e.getMessage());
        }
        return null;
    }

    public List<DetallePresupuestoRow> obtenerDetalle(int idPresupuesto) {
        List<DetallePresupuestoRow> lista = new ArrayList<>();
        String sql = """
            SELECT dp.id_detalle, dp.id_producto, p.nombre,
                   p.codigo_barra, dp.cantidad, dp.precio_unitario, dp.subtotal
              FROM detalle_presupuestos dp
              JOIN productos p ON p.id_producto = dp.id_producto
             WHERE dp.id_presupuesto = ?
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPresupuesto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new DetallePresupuestoRow(
                        rs.getInt("id_detalle"), rs.getInt("id_producto"),
                        rs.getString("nombre"), rs.getString("codigo_barra"),
                        rs.getInt("cantidad"), rs.getDouble("precio_unitario"),
                        rs.getDouble("subtotal")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo detalle presupuesto: " + e.getMessage());
        }
        return lista;
    }

    public List<PresupuestoRow> filtrar(String cliente, String estado, Integer nro) {
        List<PresupuestoRow> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT p.id_presupuesto, p.fecha,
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
        sql.append(" ORDER BY p.fecha DESC ");

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha");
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
        String sql = "UPDATE presupuestos SET estado = ? WHERE id_presupuesto = ?";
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