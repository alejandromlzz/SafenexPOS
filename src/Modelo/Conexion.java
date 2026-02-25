package Modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private static final String URL = "jdbc:mysql://localhost:3306/sistema_ventas?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "ramonapp";
    private static final String PASSWORD = "27312422";

    public static Connection getConnection() {

        Connection conn = null;

        try {

            conn = DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("Conexion exitosa a MariaDB");

        } catch (SQLException e) {

            System.out.println("Error de conexion: " + e.getMessage());

        }

        return conn;
    }

}