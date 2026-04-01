package Modelo;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ComisionesDAO {

    public static class ComisionRow {
        public int idComision, idVenta;
        public String vendedor, estado;
        public double porcentaje, montoVenta, comisionGs;
        public LocalDateTime fecha, fechaPago;
        public boolean pagado;

        public ComisionRow(int idComision, int idVenta, String vendedor,
                           double porcentaje, double montoVenta, double comisionGs,
                           LocalDateTime fecha, boolean pagado, LocalDateTime fechaPago, String estado) {
            this.idComision = idComision; this.idVenta = idVenta; this.vendedor = vendedor;
            this.porcentaje = porcentaje; this.montoVenta = montoVenta; this.comisionGs = comisionGs;
            this.fecha = fecha; this.pagado = pagado; this.fechaPago = fechaPago; this.estado = estado;
        }
    }

    public boolean registrar(int idVenta, int idVendedor, double porcentaje, double montoVenta) {
        double comisionGs = montoVenta * (porcentaje / 100.0);
        String sql = """
            INSERT INTO comisiones (id_venta, id_vendedor, porcentaje, monto_venta, comision_gs, estado)
            VALUES (?, ?, ?, ?, ?, 'ACTIVA')
        """;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta); ps.setInt(2, idVendedor);
            ps.setDouble(3, porcentaje); ps.setDouble(4, montoVenta); ps.setDouble(5, comisionGs);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar comisión: " + e.getMessage());
        }
        return false;
    }

    public boolean marcarPagado(int idComision) {
        String sql = "UPDATE comisiones SET pagado = TRUE, fecha_pago = NOW(), estado = 'PAGADO' WHERE id_comision = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idComision);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al marcar pagado: " + e.getMessage());
        }
        return false;
    }

    public List<ComisionRow> obtener(String vendedor, Boolean pagado) {
        List<ComisionRow> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT c.id_comision, c.id_venta,
                   v.nombre || ' ' || v.apellido AS vendedor,
                   c.porcentaje, c.monto_venta, c.comision_gs,
                   c.fecha, c.pagado, c.fecha_pago,
                   COALESCE(c.estado, 'ACTIVA') AS estado
              FROM comisiones c
              JOIN vendedores v ON v.id_vendedor = c.id_vendedor
             WHERE 1=1
        """);
        List<Object> params = new ArrayList<>();

        if (vendedor != null && !vendedor.isBlank() && !vendedor.equalsIgnoreCase("TODOS")) {
            sql.append(" AND v.nombre || ' ' || v.apellido = ? ");
            params.add(vendedor);
        }
        if (pagado != null) {
            sql.append(" AND c.pagado = ? ");
            params.add(pagado);
        }
        sql.append(" ORDER BY c.fecha DESC");

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp fp = rs.getTimestamp("fecha_pago");
                    lista.add(new ComisionRow(
                        rs.getInt("id_comision"), rs.getInt("id_venta"),
                        rs.getString("vendedor"), rs.getDouble("porcentaje"),
                        rs.getDouble("monto_venta"), rs.getDouble("comision_gs"),
                        rs.getTimestamp("fecha").toLocalDateTime(), rs.getBoolean("pagado"),
                        fp != null ? fp.toLocalDateTime() : null, rs.getString("estado")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener comisiones: " + e.getMessage());
        }
        return lista;
    }

    public double totalPendiente(int idVendedor) {
        String sql = "SELECT COALESCE(SUM(comision_gs), 0) FROM comisiones WHERE id_vendedor = ? AND pagado = FALSE AND estado = 'ACTIVA'";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVendedor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Error total pendiente: " + e.getMessage());
        }
        return 0;
    }
}