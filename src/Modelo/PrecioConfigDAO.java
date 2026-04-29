package Modelo;

import java.sql.*;
import java.util.*;

public class PrecioConfigDAO {
    
    public static class ConfigGeneral {
        public double margenBase;
        public double margenMinimo;
        public double descA;
        public double descB;
        public double descC;
        public double descMayorista;
    }

    public ConfigGeneral obtenerConfigGeneral() throws SQLException {
        ConfigGeneral cfg = new ConfigGeneral();

        String sqlCfg = "SELECT margen_base, margen_minimo FROM config_precios WHERE id_config=1";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlCfg);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                cfg.margenBase   = rs.getDouble("margen_base");
                cfg.margenMinimo = rs.getDouble("margen_minimo");
            }
        }

        cfg.descA         = obtenerDescuentoRol("A");
        cfg.descB         = obtenerDescuentoRol("B");
        cfg.descC         = obtenerDescuentoRol("C");
        cfg.descMayorista = obtenerDescuentoRol("MAYORISTA");

        return cfg;
    }

    public double obtenerDescuentoRol(String nombreRol) throws SQLException {
        String sql = "SELECT descuento_porcentaje FROM rol_cliente WHERE nombre_rol=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreRol);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        }
    }

    public void guardarConfigGeneral(double margenMinimo, double descA, double descB, double descC, double descMayorista) throws SQLException {
        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            String sqlCfg = "UPDATE config_precios SET margen_minimo=? WHERE id_config=1";
            try (PreparedStatement ps = con.prepareStatement(sqlCfg)) {
                ps.setDouble(1, margenMinimo);
                ps.executeUpdate();
            }
            actualizarDescuentoRol(con, "A", descA);
            actualizarDescuentoRol(con, "B", descB);
            actualizarDescuentoRol(con, "C", descC);
            actualizarDescuentoRol(con, "MAYORISTA", descMayorista);
            con.commit();
        }
    }

    private void actualizarDescuentoRol(Connection con, String nombreRol, double descuento) throws SQLException {
        String sql = "UPDATE rol_cliente SET descuento_porcentaje=? WHERE nombre_rol=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, descuento);
            ps.setString(2, nombreRol);
            ps.executeUpdate();
        }
    }

    public int obtenerPrecioCompra(int idProducto) throws SQLException {
        String sql = "SELECT precio_compra FROM productos WHERE id_producto=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public void guardarPreciosEspecialesProducto(int idProducto, Long a, Long b, Long c, Long m) throws SQLException {
        Integer idRolA = obtenerIdRolPorNombre("A");
        Integer idRolB = obtenerIdRolPorNombre("B");
        Integer idRolC = obtenerIdRolPorNombre("C");
        Integer idRolM = obtenerIdRolPorNombre("MAYORISTA");

        // una sola conexión para las 4 operaciones
        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);

            guardarPrecioEspecial(con, idProducto, idRolA, a);
            guardarPrecioEspecial(con, idProducto, idRolB, b);
            guardarPrecioEspecial(con, idProducto, idRolC, c);
            guardarPrecioEspecial(con, idProducto, idRolM, m);

            con.commit();
        }
    }

    public void eliminarPreciosEspecialesProducto(int idProducto) throws SQLException {
        String sql = "DELETE FROM precio_por_rol WHERE id_producto = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            ps.executeUpdate();
        }
    }

    private Integer obtenerIdRolPorNombre(String nombreRol) throws SQLException {
        String sql = "SELECT id_rol FROM rol_cliente WHERE nombre_rol = ? LIMIT 1";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreRol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("No existe el rol: " + nombreRol);
    }

    private void guardarPrecioEspecial(Connection con, int idProducto, int idRol, Long precio) throws SQLException {
        if (precio == null) {
            String del = "DELETE FROM precio_por_rol WHERE id_producto=? AND id_rol=?";
            try (PreparedStatement ps = con.prepareStatement(del)) {
                ps.setInt(1, idProducto);
                ps.setInt(2, idRol);
                ps.executeUpdate();
            }
            return;
        }

        // ← AGREGAR: validar margen mínimo antes de guardar
        int precioCompra = obtenerPrecioCompra(idProducto);
        if (precioCompra > 0) {
            double margenMinimo = 0;
            String sqlMargen = "SELECT margen_minimo FROM config_precios WHERE id_config=1";
            try (PreparedStatement ps = con.prepareStatement(sqlMargen);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) margenMinimo = rs.getDouble(1);
            }
            long pisoMinimo = Math.round(precioCompra * (1.0 + margenMinimo / 100.0));
            if (precio < pisoMinimo) {
                throw new SQLException(
                    "El precio " + precio + " es menor al mínimo permitido (" + pisoMinimo + " Gs). " +
                    "Margen mínimo: " + (int)margenMinimo + "%"
                );
            }
        }

        String up =
            "INSERT INTO precio_por_rol (id_producto, id_rol, precio_especial) " +
            "VALUES (?, ?, ?) " +
            "ON CONFLICT (id_producto, id_rol) DO UPDATE SET precio_especial = EXCLUDED.precio_especial";

        try (PreparedStatement ps = con.prepareStatement(up)) {
            ps.setInt(1, idProducto);
            ps.setInt(2, idRol);
            ps.setLong(3, precio);
            ps.executeUpdate();
        }
    }

    // ==========================
    // PREVIEW TABLAS
    // ==========================
   public List<Object[]> obtenerPreviewProductos() throws SQLException {
        String sql =
            "SELECT " +
            "  p.nombre AS producto, " +
            "  CASE WHEN (pra.precio_especial IS NULL AND prb.precio_especial IS NULL AND prc.precio_especial IS NULL AND prm.precio_especial IS NULL) " +
            "       THEN 'GENERAL' ELSE 'MIXTO' END AS modo, " +
            "  p.precio_venta, cfg.margen_minimo, " +
            "  CASE WHEN pra.precio_especial IS NOT NULL THEN pra.precio_especial " +
            "       ELSE ROUND(GREATEST(p.precio_venta*(1-ra.descuento_porcentaje/100), (p.precio_compra*(1+cfg.margen_minimo/100)))) " +
            "  END AS precio_a, " +
            "  CASE WHEN prb.precio_especial IS NOT NULL THEN prb.precio_especial " +
            "       ELSE ROUND(GREATEST(p.precio_venta*(1-rb.descuento_porcentaje/100), (p.precio_compra*(1+cfg.margen_minimo/100)))) " +
            "  END AS precio_b, " +
            "  CASE WHEN prc.precio_especial IS NOT NULL THEN prc.precio_especial " +
            "       ELSE ROUND(GREATEST(p.precio_venta*(1-rc.descuento_porcentaje/100), (p.precio_compra*(1+cfg.margen_minimo/100)))) " +
            "  END AS precio_c, " +
            "  CASE WHEN prm.precio_especial IS NOT NULL THEN prm.precio_especial " +
            "       ELSE ROUND(GREATEST(p.precio_venta*(1-rm.descuento_porcentaje/100), (p.precio_compra*(1+cfg.margen_minimo/100)))) " +
            "  END AS precio_mayorista " +
            "FROM productos p " +
            "CROSS JOIN config_precios cfg " +
            "JOIN rol_cliente ra ON ra.nombre_rol='A' " +
            "JOIN rol_cliente rb ON rb.nombre_rol='B' " +
            "JOIN rol_cliente rc ON rc.nombre_rol='C' " +
            "JOIN rol_cliente rm ON rm.nombre_rol='MAYORISTA' " +
            "LEFT JOIN precio_por_rol pra ON pra.id_producto=p.id_producto AND pra.id_rol=ra.id_rol " +
            "LEFT JOIN precio_por_rol prb ON prb.id_producto=p.id_producto AND prb.id_rol=rb.id_rol " +
            "LEFT JOIN precio_por_rol prc ON prc.id_producto=p.id_producto AND prc.id_rol=rc.id_rol " +
            "LEFT JOIN precio_por_rol prm ON prm.id_producto=p.id_producto AND prm.id_rol=rm.id_rol " +
            "WHERE cfg.id_config=1 ORDER BY p.nombre";

        List<Object[]> filas = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new Object[]{
                    rs.getString("producto"),
                    rs.getString("modo"),
                    rs.getLong("precio_venta"),
                    rs.getDouble("margen_minimo"),
                    rs.getLong("precio_a"),
                    rs.getLong("precio_b"),
                    rs.getLong("precio_c"),
                    rs.getLong("precio_mayorista")
                });
            }
        }
        return filas;
    }

    public List<Object[]> obtenerPreviewProductosConId() throws SQLException {
        String sql =
            "SELECT " +
            "  p.id_producto, p.nombre AS producto, " +
            "  CASE WHEN (pra.precio_especial IS NULL AND prb.precio_especial IS NULL AND prc.precio_especial IS NULL AND prm.precio_especial IS NULL) " +
            "       THEN 'GENERAL' ELSE 'MIXTO' END AS modo, " +
            "  p.precio_venta, cfg.margen_minimo, " +
            "  CASE WHEN pra.precio_especial IS NOT NULL THEN pra.precio_especial " +
            "       ELSE ROUND(GREATEST(p.precio_venta*(1-ra.descuento_porcentaje/100), (p.precio_compra*(1+cfg.margen_minimo/100)))) " +
            "  END AS precio_a, " +
            "  CASE WHEN prb.precio_especial IS NOT NULL THEN prb.precio_especial " +
            "       ELSE ROUND(GREATEST(p.precio_venta*(1-rb.descuento_porcentaje/100), (p.precio_compra*(1+cfg.margen_minimo/100)))) " +
            "  END AS precio_b, " +
            "  CASE WHEN prc.precio_especial IS NOT NULL THEN prc.precio_especial " +
            "       ELSE ROUND(GREATEST(p.precio_venta*(1-rc.descuento_porcentaje/100), (p.precio_compra*(1+cfg.margen_minimo/100)))) " +
            "  END AS precio_c, " +
            "  CASE WHEN prm.precio_especial IS NOT NULL THEN prm.precio_especial " +
            "       ELSE ROUND(GREATEST(p.precio_venta*(1-rm.descuento_porcentaje/100), (p.precio_compra*(1+cfg.margen_minimo/100)))) " +
            "  END AS precio_mayorista " +
            "FROM productos p " +
            "CROSS JOIN config_precios cfg " +
            "JOIN rol_cliente ra ON ra.nombre_rol='A' " +
            "JOIN rol_cliente rb ON rb.nombre_rol='B' " +
            "JOIN rol_cliente rc ON rc.nombre_rol='C' " +
            "JOIN rol_cliente rm ON rm.nombre_rol='MAYORISTA' " +
            "LEFT JOIN precio_por_rol pra ON pra.id_producto=p.id_producto AND pra.id_rol=ra.id_rol " +
            "LEFT JOIN precio_por_rol prb ON prb.id_producto=p.id_producto AND prb.id_rol=rb.id_rol " +
            "LEFT JOIN precio_por_rol prc ON prc.id_producto=p.id_producto AND prc.id_rol=rc.id_rol " +
            "LEFT JOIN precio_por_rol prm ON prm.id_producto=p.id_producto AND prm.id_rol=rm.id_rol " +
            "WHERE cfg.id_config=1 ORDER BY p.nombre";

        List<Object[]> filas = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new Object[]{
                    rs.getInt("id_producto"),
                    rs.getString("producto"),
                    rs.getString("modo"),
                    rs.getLong("precio_venta"),
                    rs.getDouble("margen_minimo"),
                    rs.getLong("precio_a"),
                    rs.getLong("precio_b"),
                    rs.getLong("precio_c"),
                    rs.getLong("precio_mayorista")
                });
            }
        }
        return filas;
    }
    
    public void guardarPreciosProducto(int idProducto, Long precioA, Long precioB, Long precioC, Long precioMayorista) throws SQLException {
        String sql = """
        UPDATE productos SET 
            precio_a = COALESCE(?, precio_a),
            precio_b = COALESCE(?, precio_b),
            precio_c = COALESCE(?, precio_c),
            precio_mayorista = COALESCE(?, precio_mayorista)
        WHERE id_producto = ?
        """;

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setObject(1, precioA);
            ps.setObject(2, precioB);
            ps.setObject(3, precioC);
            ps.setObject(4, precioMayorista);
            ps.setInt(5, idProducto);

            ps.executeUpdate();
        }
    }
    
    public void recalcularPreciosProductos(double margenMin, double descA, double descB, double descC, double descM) throws SQLException {
        String sql = """
        UPDATE productos SET 
            precio_a = ROUND(precio_compra * (1 + ?/100) * (1 - ?/100)),
            precio_b = ROUND(precio_compra * (1 + ?/100) * (1 - ?/100)),
            precio_c = ROUND(precio_compra * (1 + ?/100) * (1 - ?/100)),
            precio_mayorista = ROUND(precio_compra * (1 + ?/100) * (1 - ?/100))
        WHERE 1=1
        """;

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, margenMin);
            ps.setDouble(2, descA);

            ps.setDouble(3, margenMin);
            ps.setDouble(4, descB);

            ps.setDouble(5, margenMin);
            ps.setDouble(6, descC);

            ps.setDouble(7, margenMin);
            ps.setDouble(8, descM);

            ps.executeUpdate();
        }
    }
}