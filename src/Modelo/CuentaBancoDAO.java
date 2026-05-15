package Modelo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CuentaBancoDAO {
    public List<CuentaBanco> obtenerCuentasActivas() {
        List<CuentaBanco> lista = new ArrayList<>();

        String sql = """
            SELECT *
            FROM cuentas_banco
            WHERE activo = TRUE
            ORDER BY banco
        """;

        try (
            Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                CuentaBanco c = new CuentaBanco();
                c.setIdCuenta(rs.getInt("id_cuenta"));
                c.setBanco(rs.getString("banco"));
                c.setNumeroCuenta(rs.getString("numero_cuenta"));
                c.setTipoCuenta(rs.getString("tipo_cuenta"));
                c.setTitular(rs.getString("titular"));
                lista.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo cuentas: " + e.getMessage());
        }

        return lista;
    }

    public boolean registrarMovimientoBanco(
        int idCuenta,
        String tipo,
        String concepto,
        String descripcion,
        long monto,
        Integer idReferencia,
        int idUsuario
    ) {
        String sql = """
            INSERT INTO movimientos_banco
            (
                id_cuenta,
                tipo,
                concepto,
                descripcion,
                monto,
                id_referencia,
                id_usuario
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (
            Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setInt(1, idCuenta);
            ps.setString(2, tipo);
            ps.setString(3, concepto);
            ps.setString(4, descripcion);
            ps.setLong(5, monto);

            if (idReferencia != null)
                ps.setInt(6, idReferencia);
            else
                ps.setNull(6, Types.INTEGER);

            ps.setInt(7, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrando movimiento banco: " + e.getMessage());
        }
        return false;
    }
    
    public List<CuentaBanco> obtenerTodos() {
        List<CuentaBanco> lista = new ArrayList<>();
        String sql = "SELECT * FROM cuentas_banco ORDER BY banco";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                CuentaBanco c = new CuentaBanco();
                c.setIdCuenta(rs.getInt("id_cuenta"));
                c.setBanco(rs.getString("banco"));
                c.setNumeroCuenta(rs.getString("numero_cuenta"));
                c.setTipoCuenta(rs.getString("tipo_cuenta"));
                c.setTitular(rs.getString("titular"));
                c.setActivo(rs.getBoolean("activo"));
                lista.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo cuentas: " + e.getMessage());
        }
        return lista;
    }
}