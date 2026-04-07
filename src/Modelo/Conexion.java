package Modelo;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class Conexion {

    private static HikariDataSource pool;

    static {
        try {
            Properties props = new Properties();
            Path configPath = Paths.get(System.getProperty("user.dir"), "config.properties");

            try (InputStream in = Files.newInputStream(configPath)) {
                props.load(in);
            }

            String host     = props.getProperty("db.host");
            String port     = props.getProperty("db.port");
            String name     = props.getProperty("db.name");
            String user     = props.getProperty("db.user");
            String password = props.getProperty("db.password");

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:postgresql://" + host + ":" + port + "/" + name);
            config.setUsername(user);
            config.setPassword(password);
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setConnectionTimeout(30000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);
            config.setPoolName("SafenexPOSPool");

            pool = new HikariDataSource(config);

        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "No se pudo cargar config.properties.\n" + e.getMessage(),
                "Error de conexión", javax.swing.JOptionPane.ERROR_MESSAGE);
            System.exit(1);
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