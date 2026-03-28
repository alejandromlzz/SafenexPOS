package Modelo;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CajaDAO {

    private final Connection connection;

    public CajaDAO() {
        this.connection = Conexion.getConnection();
    }

    // Verificar si hay caja abierta
    public boolean hayCajaAbierta() {
        String sql = "SELECT COUNT(*) FROM cajas WHERE estado = 'ABIERTA'";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("Error verificando caja: " + e.getMessage());
        }
        return false;
    }

    // Obtener caja abierta actual
    public int getIdCajaAbierta() {
        String sql = "SELECT id_caja FROM cajas WHERE estado = 'ABIERTA' LIMIT 1";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt("id_caja");
        } catch (SQLException e) {
            System.err.println("Error obteniendo caja abierta: " + e.getMessage());
        }
        return -1;
    }

    // Abrir caja
    public boolean abrirCaja(double montoApertura, int idUsuario) {
        // Verificar si ya existe una caja hoy
        String sqlVerificar = """
            SELECT COUNT(*) FROM cajas 
            WHERE fecha_apertura::date = CURRENT_DATE
        """;
        try (PreparedStatement ps = connection.prepareStatement(sqlVerificar);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0)
                return false; // ya hay caja hoy
        } catch (SQLException e) {
            System.err.println("Error verificando caja: " + e.getMessage());
            return false;
        }

        String sql = """
            INSERT INTO cajas (fecha_apertura, monto_apertura, estado, id_usuario)
            VALUES (NOW(), ?, 'ABIERTA', ?)
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, montoApertura);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error abriendo caja: " + e.getMessage());
        }
        return false;
    }

    // Calcular saldo actual de la caja
    public double getSaldoActual() {
        int idCaja = getIdCajaAbierta();
        if (idCaja == -1) return 0;

        String sql = """
            SELECT c.monto_apertura,
                   COALESCE(SUM(CASE WHEN m.tipo = 'INGRESO' THEN m.monto ELSE -m.monto END), 0) AS movimientos
              FROM cajas c
              LEFT JOIN movimientos_caja m ON m.id_caja = c.id_caja
             WHERE c.id_caja = ?
             GROUP BY c.monto_apertura
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idCaja);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getDouble("monto_apertura") + rs.getDouble("movimientos");
            }
        } catch (SQLException e) {
            System.err.println("Error calculando saldo: " + e.getMessage());
        }
        return 0;
    }

    // Cerrar caja
    public boolean cerrarCaja(double montoReal, int idUsuario) {
        int idCaja = getIdCajaAbierta();
        if (idCaja == -1) return false;

        double montoSistema = getSaldoActual();
        double diferencia = montoReal - montoSistema;

        String sql = """
            UPDATE cajas SET 
                fecha_cierre = NOW(),
                monto_cierre_real = ?,
                monto_cierre_sistema = ?,
                diferencia = ?,
                estado = 'CERRADA'
            WHERE id_caja = ?
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, montoReal);
            ps.setDouble(2, montoSistema);
            ps.setDouble(3, diferencia);
            ps.setInt(4, idCaja);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error cerrando caja: " + e.getMessage());
        }
        return false;
    }

    // Registrar movimiento en caja
    public boolean registrarMovimiento(String tipo, String concepto, String descripcion,
                                        double monto, Integer idReferencia, int idUsuario) {
        int idCaja = getIdCajaAbierta();
        if (idCaja == -1) return false;

        String sql = """
            INSERT INTO movimientos_caja (id_caja, tipo, concepto, descripcion, monto, id_referencia, id_usuario)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idCaja);
            ps.setString(2, tipo);
            ps.setString(3, concepto);
            ps.setString(4, descripcion);
            ps.setDouble(5, monto);
            if (idReferencia != null) ps.setInt(6, idReferencia);
            else ps.setNull(6, Types.INTEGER);
            ps.setInt(7, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrando movimiento caja: " + e.getMessage());
        }
        return false;
    }

    // Obtener movimientos de la caja abierta
    public static class MovimientoCajaRow {
        public int idMovimiento;
        public LocalDateTime fecha;
        public String tipo;
        public String concepto;
        public String descripcion;
        public double monto;
        public String usuario;

        public MovimientoCajaRow(int idMovimiento, LocalDateTime fecha, String tipo,
                                  String concepto, String descripcion, double monto, String usuario) {
            this.idMovimiento = idMovimiento;
            this.fecha        = fecha;
            this.tipo         = tipo;
            this.concepto     = concepto;
            this.descripcion  = descripcion;
            this.monto        = monto;
            this.usuario      = usuario;
        }
    }

    public List<MovimientoCajaRow> getMovimientosActuales() {
        List<MovimientoCajaRow> lista = new ArrayList<>();
        int idCaja = getIdCajaAbierta();
        if (idCaja == -1) return lista;

        String sql = """
            SELECT m.id_movimiento, m.creado_en, m.tipo, m.concepto,
                   m.descripcion, m.monto,
                   COALESCE(u.usuario, '-') AS usuario
              FROM movimientos_caja m
              LEFT JOIN usuarios u ON u.id_usuario = m.id_usuario
             WHERE m.id_caja = ?
             ORDER BY m.creado_en DESC
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idCaja);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new MovimientoCajaRow(
                        rs.getInt("id_movimiento"),
                        rs.getTimestamp("creado_en").toLocalDateTime(),
                        rs.getString("tipo"),
                        rs.getString("concepto"),
                        rs.getString("descripcion"),
                        rs.getDouble("monto"),
                        rs.getString("usuario")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo movimientos: " + e.getMessage());
        }
        return lista;
    }

    // Historial de cajas cerradas
    public static class CajaRow {
        public int idCaja;
        public LocalDateTime fechaApertura;
        public LocalDateTime fechaCierre;
        public double montoApertura;
        public double montoCierreReal;
        public double montoCierre_Sistema;
        public double diferencia;
        public String estado;
        public String usuario;

        public CajaRow(int idCaja, LocalDateTime fechaApertura, LocalDateTime fechaCierre,
                       double montoApertura, double montoCierreReal, double montoCierre_Sistema,
                       double diferencia, String estado, String usuario) {
            this.idCaja           = idCaja;
            this.fechaApertura    = fechaApertura;
            this.fechaCierre      = fechaCierre;
            this.montoApertura    = montoApertura;
            this.montoCierreReal  = montoCierreReal;
            this.montoCierre_Sistema = montoCierre_Sistema;
            this.diferencia       = diferencia;
            this.estado           = estado;
            this.usuario          = usuario;
        }
    }

    public List<CajaRow> getHistorialCajas() {
        List<CajaRow> lista = new ArrayList<>();
        String sql = """
            SELECT c.id_caja, c.fecha_apertura, c.fecha_cierre,
                   c.monto_apertura, c.monto_cierre_real, c.monto_cierre_sistema,
                   c.diferencia, c.estado,
                   COALESCE(u.usuario, '-') AS usuario
              FROM cajas c
              LEFT JOIN usuarios u ON u.id_usuario = c.id_usuario
             ORDER BY c.fecha_apertura DESC
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp cierre = rs.getTimestamp("fecha_cierre");
                lista.add(new CajaRow(
                    rs.getInt("id_caja"),
                    rs.getTimestamp("fecha_apertura").toLocalDateTime(),
                    cierre != null ? cierre.toLocalDateTime() : null,
                    rs.getDouble("monto_apertura"),
                    rs.getDouble("monto_cierre_real"),
                    rs.getDouble("monto_cierre_sistema"),
                    rs.getDouble("diferencia"),
                    rs.getString("estado"),
                    rs.getString("usuario")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error historial cajas: " + e.getMessage());
        }
        return lista;
    }
    
    public double getSaldoUltimoCierre() {
        String sql = """
            SELECT monto_cierre_real FROM cajas 
            WHERE estado = 'CERRADA' 
            ORDER BY fecha_cierre DESC 
            LIMIT 1
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble("monto_cierre_real");
        } catch (SQLException e) {
            System.err.println("Error obteniendo último cierre: " + e.getMessage());
        }
        return -1; // -1 significa que no hay cierre anterior
    }

    // ==============================
    // ===== BANCO ==================
    // ==============================

    // Obtener cuentas bancarias activas
    public static class CuentaBancoRow {
        public int idCuenta;
        public String banco;
        public String numeroCuenta;
        public String tipoCuenta;
        public String titular;
        public double saldoInicial;

        public CuentaBancoRow(int idCuenta, String banco, String numeroCuenta,
                               String tipoCuenta, String titular, double saldoInicial) {
            this.idCuenta     = idCuenta;
            this.banco        = banco;
            this.numeroCuenta = numeroCuenta;
            this.tipoCuenta   = tipoCuenta;
            this.titular      = titular;
            this.saldoInicial = saldoInicial;
        }
    }

    public List<CuentaBancoRow> getCuentasBanco() {
        return getCuentasBanco(true); // por defecto solo activas
    }

    public List<CuentaBancoRow> getCuentasBanco(boolean soloActivas) {
        List<CuentaBancoRow> lista = new ArrayList<>();
        String sql = soloActivas
            ? "SELECT * FROM cuentas_banco WHERE activo = TRUE ORDER BY banco"
            : "SELECT * FROM cuentas_banco ORDER BY banco";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new CuentaBancoRow(
                    rs.getInt("id_cuenta"),
                    rs.getString("banco"),
                    rs.getString("numero_cuenta"),
                    rs.getString("tipo_cuenta"),
                    rs.getString("titular"),
                    rs.getDouble("saldo_inicial")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo cuentas banco: " + e.getMessage());
        }
        return lista;
    }

    // Calcular saldo de una cuenta
    public double getSaldoCuenta(int idCuenta) {
        String sql = """
            SELECT cb.saldo_inicial,
                   COALESCE(SUM(CASE WHEN m.tipo = 'INGRESO' THEN m.monto ELSE -m.monto END), 0) AS movimientos
              FROM cuentas_banco cb
              LEFT JOIN movimientos_banco m ON m.id_cuenta = cb.id_cuenta
             WHERE cb.id_cuenta = ?
             GROUP BY cb.saldo_inicial
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getDouble("saldo_inicial") + rs.getDouble("movimientos");
            }
        } catch (SQLException e) {
            System.err.println("Error calculando saldo cuenta: " + e.getMessage());
        }
        return 0;
    }

    // Registrar movimiento banco
    public boolean registrarMovimientoBanco(int idCuenta, String tipo, String concepto,
                                             String descripcion, double monto,
                                             Integer idReferencia, int idUsuario) {
        String sql = """
            INSERT INTO movimientos_banco (id_cuenta, tipo, concepto, descripcion, monto, id_referencia, id_usuario)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            ps.setString(2, tipo);
            ps.setString(3, concepto);
            ps.setString(4, descripcion);
            ps.setDouble(5, monto);
            if (idReferencia != null) ps.setInt(6, idReferencia);
            else ps.setNull(6, Types.INTEGER);
            ps.setInt(7, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrando movimiento banco: " + e.getMessage());
        }
        return false;
    }

    // Registrar cuenta bancaria
    public boolean registrarCuenta(String banco, String numeroCuenta, String tipoCuenta,
                                    String titular, double saldoInicial) {
        String sql = """
            INSERT INTO cuentas_banco (banco, numero_cuenta, tipo_cuenta, titular, saldo_inicial)
            VALUES (?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, banco);
            ps.setString(2, numeroCuenta);
            ps.setString(3, tipoCuenta);
            ps.setString(4, titular);
            ps.setDouble(5, saldoInicial);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrando cuenta: " + e.getMessage());
        }
        return false;
    }

    // ==============================
    // ===== GASTOS =================
    // ==============================

    public boolean registrarGasto(String categoria, String descripcion, double monto, int idUsuario) {
        int idCaja = getIdCajaAbierta();
        if (idCaja == -1) return false;

        try {
            connection.setAutoCommit(false);

            // Insertar gasto
            String sqlGasto = """
                INSERT INTO gastos (categoria, descripcion, monto, id_usuario, id_caja)
                VALUES (?, ?, ?, ?, ?)
            """;
            int idGasto = 0;
            try (PreparedStatement ps = connection.prepareStatement(sqlGasto, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, categoria);
                ps.setString(2, descripcion);
                ps.setDouble(3, monto);
                ps.setInt(4, idUsuario);
                ps.setInt(5, idCaja);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) idGasto = rs.getInt(1);
                }
            }

            // Registrar egreso en movimientos_caja
            registrarMovimiento("EGRESO", "GASTO", categoria + ": " + descripcion,
                monto, idGasto, idUsuario);

            connection.commit();
            return true;
        } catch (SQLException e) {
            try { connection.rollback(); } catch (SQLException ex) {}
            System.err.println("Error registrando gasto: " + e.getMessage());
            return false;
        } finally {
            try { connection.setAutoCommit(true); } catch (SQLException ex) {}
        }
    }
    
    public boolean registrarGastoBanco(String categoria, String descripcion, double monto, int idUsuario, int idCuenta) {
        int idCaja = getIdCajaAbierta();
        if (idCaja == -1) return false;
        try {
            connection.setAutoCommit(false);

            // Insertar gasto
            String sqlGasto = """
                INSERT INTO gastos (categoria, descripcion, monto, id_usuario, id_caja)
                VALUES (?, ?, ?, ?, ?)
            """;
            int idGasto = 0;
            try (PreparedStatement ps = connection.prepareStatement(sqlGasto, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, categoria);
                ps.setString(2, descripcion);
                ps.setDouble(3, monto);
                ps.setInt(4, idUsuario);
                ps.setInt(5, idCaja);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) idGasto = rs.getInt(1);
                }
            }

            // Registrar egreso en movimientos_banco
            registrarMovimientoBanco(idCuenta, "EGRESO", "GASTO",
                categoria + ": " + descripcion, monto, idGasto, idUsuario);

            connection.commit();
            return true;
        } catch (SQLException e) {
            try { connection.rollback(); } catch (SQLException ex) {}
            System.err.println("Error registrando gasto banco: " + e.getMessage());
            return false;
        } finally {
            try { connection.setAutoCommit(true); } catch (SQLException ex) {}
        }
    }

    public static class GastoRow {
        public int idGasto;
        public LocalDateTime fecha;
        public String categoria;
        public String descripcion;
        public double monto;
        public String usuario;

        public GastoRow(int idGasto, LocalDateTime fecha, String categoria,
                         String descripcion, double monto, String usuario) {
            this.idGasto     = idGasto;
            this.fecha       = fecha;
            this.categoria   = categoria;
            this.descripcion = descripcion;
            this.monto       = monto;
            this.usuario     = usuario;
        }
    }

    public List<GastoRow> getGastosActuales() {
        List<GastoRow> lista = new ArrayList<>();
        int idCaja = getIdCajaAbierta();
        if (idCaja == -1) return lista;

        String sql = """
            SELECT g.id_gasto, g.fecha, g.categoria, g.descripcion, g.monto,
                   COALESCE(u.usuario, '-') AS usuario
              FROM gastos g
              LEFT JOIN usuarios u ON u.id_usuario = g.id_usuario
             WHERE g.id_caja = ?
             ORDER BY g.fecha DESC
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idCaja);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new GastoRow(
                        rs.getInt("id_gasto"),
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getString("categoria"),
                        rs.getString("descripcion"),
                        rs.getDouble("monto"),
                        rs.getString("usuario")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo gastos: " + e.getMessage());
        }
        return lista;
    }
}