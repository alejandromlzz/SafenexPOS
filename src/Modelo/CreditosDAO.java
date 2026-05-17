package Modelo;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CreditosDAO {
    
    public static class PagoHistorialRow {
        public int idPago;
        public int idVenta;
        public String cliente;
        public LocalDateTime fechaPago;
        public double monto;
        public String tipoPago;
        public String registradoPor;
        public String observacion;

        public PagoHistorialRow(
                int idPago,
                int idVenta,
                String cliente,
                LocalDateTime fechaPago,
                double monto,
                String tipoPago,
                String registradoPor,
                String observacion
        ) {
            this.idPago = idPago;
            this.idVenta = idVenta;
            this.cliente = cliente;
            this.fechaPago = fechaPago;
            this.monto = monto;
            this.tipoPago = tipoPago;
            this.registradoPor = registradoPor;
            this.observacion = observacion;
        }
    }
    
    public List<PagoHistorialRow> obtenerHistorialPagos(
        String cliente,
        Integer nroVenta,
        int idClienteFiltro
    ) {
        List<PagoHistorialRow> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT
                pc.id_pago,
                pc.id_venta,
                COALESCE(c.nombre, 'OCASIONAL') AS cliente,
                pc.fecha_pago,
                pc.monto,
                pc.tipo_pago,
                COALESCE(u.usuario, '-') AS registrado_por,
                COALESCE(pc.observacion, '') AS observacion
            FROM pagos_credito pc
            JOIN ventas v ON v.id_venta = pc.id_venta
            LEFT JOIN clientes c ON c.id_cliente = v.id_cliente
            LEFT JOIN usuarios u ON u.id_usuario = pc.registrado_por
            WHERE 1=1
        """);

        List<Object> params = new ArrayList<>();

        if (nroVenta != null) {
            sql.append(" AND pc.id_venta = ? ");
            params.add(nroVenta);
        }

        if (cliente != null
                && !cliente.isBlank()
                && !cliente.equalsIgnoreCase("TODOS")) {
            if (idClienteFiltro > 0) {
                sql.append(" AND v.id_cliente = ? ");
                params.add(idClienteFiltro);
            } else {
                sql.append(" AND UPPER(c.nombre) = UPPER(?) ");
                params.add(cliente);
            }
        }

        sql.append(" ORDER BY pc.fecha_pago ASC ");

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha_pago");
                    lista.add(new PagoHistorialRow(
                            rs.getInt("id_pago"),
                            rs.getInt("id_venta"),
                            rs.getString("cliente"),
                            ts != null ? ts.toLocalDateTime() : null,
                            rs.getDouble("monto"),
                            rs.getString("tipo_pago"),
                            rs.getString("registrado_por"),
                            rs.getString("observacion")
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("Error obteniendo historial pagos: " + e.getMessage());
        }
        return lista;
    }

    public List<Creditos> obtenerCreditos(
            int idClienteFiltro,
            String cliente,
            String estado,
            java.util.Date desde,
            java.util.Date hasta,
            String vencimiento
    ) {

        List<Creditos> lista = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
            SELECT v.id_venta,
                   v.fecha,
                   COALESCE(c.nombre, 'OCASIONAL') AS cliente,
                   v.total_gs,
                   COALESCE(v.descuento_gs, 0) AS descuento_gs,
                   COALESCE(SUM(p.monto), 0) AS total_pagado,
                   COALESCE(SUM(dev.total_devuelto), 0) AS total_devuelto,
                   (v.total_gs
                    - COALESCE(SUM(p.monto), 0)
                    - COALESCE(SUM(dev.total_devuelto), 0)
                   ) AS saldo,
                   v.fecha_vencimiento,
                   v.estado_pago,
                   v.estado,
                   COALESCE(v.estado_devolucion, 'NINGUNA') AS estado_devolucion
            FROM ventas v
            LEFT JOIN clientes c ON c.id_cliente = v.id_cliente
            LEFT JOIN pagos_credito p ON p.id_venta = v.id_venta
            LEFT JOIN devoluciones dev ON dev.id_venta = v.id_venta

            WHERE v.tipo_pago = 'CREDITO'
        """);

        List<Object> params = new ArrayList<>();

        if (!cliente.isEmpty() && !cliente.equalsIgnoreCase("TODOS")) {

            if (idClienteFiltro > 0) {
                sql.append(" AND v.id_cliente = ? ");
                params.add(idClienteFiltro);
            } else {
                sql.append(" AND UPPER(c.nombre) = UPPER(?) ");
                params.add(cliente);
            }
        }

        if (!estado.equals("TODOS")) {
            sql.append(" AND v.estado_pago = ? ");
            params.add(estado);
        }

        if (desde != null) {
            sql.append(" AND v.fecha::date >= ? ");
            params.add(new java.sql.Date(desde.getTime()));
        }

        if (hasta != null) {
            sql.append(" AND v.fecha::date <= ? ");
            params.add(new java.sql.Date(hasta.getTime()));
        }

        sql.append("""
            GROUP BY v.id_venta, v.fecha, c.nombre,
                v.total_gs, v.descuento_gs,
                v.fecha_vencimiento,
                v.estado_pago,
                v.estado,
                v.estado_devolucion
        """);

        switch (vencimiento) {

            case "VENCIDOS" ->
                sql.append("""
                    HAVING v.fecha_vencimiento < NOW()
                    AND v.estado_pago = 'PENDIENTE'
                """);

            case "POR VENCER" ->
                sql.append("""
                    HAVING v.fecha_vencimiento
                    BETWEEN NOW()
                    AND NOW() + INTERVAL '7 days'

                    AND v.estado_pago = 'PENDIENTE'
                """);

            case "AL DIA" ->
                sql.append("""
                    HAVING v.fecha_vencimiento > NOW() + INTERVAL '7 days'
                    AND v.estado_pago = 'PENDIENTE'
                """);
        }

        sql.append(" ORDER BY v.fecha_vencimiento ASC ");

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Timestamp vencimientoTs = rs.getTimestamp("fecha_vencimiento");

                    lista.add(new Creditos(
                            rs.getInt("id_venta"),
                            rs.getTimestamp("fecha").toLocalDateTime(),
                            rs.getString("cliente"),

                            rs.getDouble("total_gs"),
                            rs.getDouble("descuento_gs"),
                            rs.getDouble("total_pagado"),
                            rs.getDouble("saldo"),

                            vencimientoTs != null
                                    ? vencimientoTs.toLocalDateTime()
                                    : null,

                            rs.getString("estado_pago"),
                            rs.getString("estado"),
                            rs.getString("estado_devolucion")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }
    
    public boolean registrarPago(
        int idVenta,
        double monto,
        double saldoActual,
        String tipoPago,
        String cliente,
        int idUsuario,
        CajaDAO.CuentaBancoRow cuentaSeleccionada
    ) {
        String sqlPago = """
            INSERT INTO pagos_credito
            (
                id_venta,
                monto,
                tipo_pago,
                observacion,
                registrado_por,
                fecha_pago,
                estado
            )
            VALUES (?, ?, ?, ?, ?, NOW(), ?)
        """;

        String sqlUpdateEstado = """
            UPDATE ventas
               SET estado_pago = ?
             WHERE id_venta = ?
        """;
        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            try {
                // REGISTRAR PAGO
                try (PreparedStatement ps = con.prepareStatement(sqlPago)) {
                    ps.setInt(1, idVenta);
                    ps.setDouble(2, monto);
                    ps.setString(3, tipoPago);
                    ps.setString(4, "Pago de crédito venta #" + idVenta);
                    ps.setInt(5, idUsuario);
                    ps.setString(6, "ACTIVO");
                    ps.executeUpdate();
                }
                
                // ACTUALIZAR ESTADO
                double nuevoSaldo = saldoActual - monto;
                String nuevoEstado = nuevoSaldo <= 0 ? "PAGADO" : "PENDIENTE";

                try (PreparedStatement ps = con.prepareStatement(sqlUpdateEstado)) {
                    ps.setString(1, nuevoEstado);
                    ps.setInt(2, idVenta);
                    ps.executeUpdate();
                }

                // REGISTRAR MOVIMIENTO
                CajaDAO cajaDAO = new CajaDAO();
                if ("EFECTIVO".equals(tipoPago)) {
                    cajaDAO.registrarMovimiento(
                            "INGRESO",
                            "COBRO_CREDITO",
                            "Crédito venta #" + idVenta + " - " + cliente,
                            monto,
                            idVenta,
                            idUsuario
                    );
                } else if (cuentaSeleccionada != null) {
                    cajaDAO.registrarMovimientoBanco(
                            cuentaSeleccionada.idCuenta,
                            "INGRESO",
                            "COBRO_CREDITO",
                            "Crédito venta #" + idVenta + " - " + cliente,
                            monto,
                            idVenta,
                            idUsuario
                    );
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}