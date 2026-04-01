package Modelo;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class Conexion {

    private static HikariDataSource pool;

    static {
        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:postgresql://localhost:5432/sistema_ventas");
            config.setUsername("ramonapp");
            config.setPassword("27312422");
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setConnectionTimeout(30000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);
            config.setPoolName("SistemaVentasPool");
            pool = new HikariDataSource(config);
        } catch (Exception e) {
            System.err.println("Error iniciando pool: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Connection getConnection() {
        try {
            return pool.getConnection();
        } catch (SQLException e) {
            System.err.println("Error obteniendo conexión: " + e.getMessage());
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error de conexión: " + e.getMessage());
            return null;
        }
    }
}