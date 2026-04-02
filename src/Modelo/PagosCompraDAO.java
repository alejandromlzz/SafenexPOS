package Modelo;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PagosCompraDAO {

    public static class PagoCompraRow {
        public int idPago, idCompra;
        public double monto;
        public String tipoPago, usuario, observacion;
        public LocalDateTime fecha;

        public PagoCompraRow(int idPago, int idCompra, double monto, String tipoPago,
                              LocalDateTime fecha, String usuario, String observacion) {
            this.idPago = idPago; this.idCompra = idCompra; this.monto = monto;
            this.tipoPago = tipoPago; this.fecha = fecha;
            this.usuario = usuario; this.observacion = observacion;
        }
    }

    // ======== REGISTRAR PAGO ========
    public boolean registrarPago(int idCompra, double monto, String tipoPago,
                                  int idUsuario, String observacion,
                                  Integer idCuenta) {
        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            try {
                // Verificar saldo pendiente
                double saldoPendiente = getSaldoPendiente(idCompra);
                if (monto > saldoPendiente) {
                    return false; // No se puede pagar más de lo que se debe
                }

                // Insertar pago
                String sqlPago = """
                    INSERT INTO pagos_compra (id_compra, monto, tipo_pago, id_usuario, observacion)
                    VALUES (?, ?, ?, ?, ?)
                """;
                try (PreparedStatement ps = con.prepareStatement(sqlPago)) {
                    ps.setInt(1, idCompra);
                    ps.setDouble(2, monto);
                    ps.setString(3, tipoPago);
                    ps.setInt(4, idUsuario);
                    ps.setString(5, observacion);
                    ps.executeUpdate();
                }

                // Actualizar saldo pendiente
                double nuevoSaldo = saldoPendiente - monto;
                String nuevoEstado = nuevoSaldo <= 0 ? "PAGADO" : "PENDIENTE";
                String sqlUpdate = """
                    UPDATE compras SET saldo_pendiente = ?, estado_pago = ?
                    WHERE id_compra = ?
                """;
                try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
                    ps.setDouble(1, nuevoSaldo);
                    ps.setString(2, nuevoEstado);
                    ps.setInt(3, idCompra);
                    ps.executeUpdate();
                }

                // Registrar movimiento en caja o banco
                CajaDAO cajaDAO = new CajaDAO();
                String desc = "Pago compra #" + idCompra;
                if ("EFECTIVO".equals(tipoPago)) {
                    cajaDAO.registrarMovimiento("EGRESO", "PAGO_COMPRA",
                        desc, monto, idCompra, idUsuario);
                } else if (idCuenta != null) {
                    cajaDAO.registrarMovimientoBanco(idCuenta, "EGRESO",
                        "PAGO_COMPRA", desc, monto, idCompra, idUsuario);
                }

                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                System.err.println("Error registrando pago compra: " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.err.println("Error de conexión: " + e.getMessage());
            return false;
        }
    }

    // ======== OBTENER HISTORIAL DE PAGOS ========
    public List<PagoCompraRow> obtenerPagos(int idCompra) {
        List<PagoCompraRow> lista = new ArrayList<>();
        String sql = """
            SELECT pc.id_pago, pc.id_compra, pc.monto, pc.tipo_pago,
                   pc.fecha, COALESCE(u.usuario, '-') AS usuario, pc.observacion
              FROM pagos_compra pc
              LEFT JOIN usuarios u ON u.id_usuario = pc.id_usuario
             WHERE pc.id_compra = ?
             ORDER BY pc.fecha DESC
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCompra);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha");
                    lista.add(new PagoCompraRow(
                        rs.getInt("id_pago"), rs.getInt("id_compra"),
                        rs.getDouble("monto"), rs.getString("tipo_pago"),
                        ts != null ? ts.toLocalDateTime() : null,
                        rs.getString("usuario"), rs.getString("observacion")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo pagos compra: " + e.getMessage());
        }
        return lista;
    }

    // ======== SALDO PENDIENTE ========
    public double getSaldoPendiente(int idCompra) {
        String sql = "SELECT saldo_pendiente FROM compras WHERE id_compra = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCompra);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo saldo pendiente: " + e.getMessage());
        }
        return 0;
    }

    // ======== TOTAL PAGADO ========
    public double getTotalPagado(int idCompra) {
        String sql = "SELECT COALESCE(SUM(monto), 0) FROM pagos_compra WHERE id_compra = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCompra);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo total pagado: " + e.getMessage());
        }
        return 0;
    }
}