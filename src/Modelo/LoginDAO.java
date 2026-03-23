package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LoginDAO {
        
    Connection connection;
    PreparedStatement ps;
    ResultSet rs;
    
    public Login log(String usuario, String password){
        Login login = new Login();
        String sql = "SELECT * FROM usuarios WHERE usuario = ? AND password = ?";
        try {
            connection = Conexion.getConnection();
            if (connection == null) {
                javax.swing.JOptionPane.showMessageDialog(null, "No se pudo conectar a la base de datos.");
                return login;
            }
            ps = connection.prepareStatement(sql);
            ps.setString(1, usuario);
            ps.setString(2, password);
            rs = ps.executeQuery();
            if (rs.next()){
                login.setId_usuario(rs.getInt("id_usuario"));
                login.setNombre_completo(rs.getString("nombre_completo"));
                login.setUsuario(rs.getString("usuario"));
                login.setRol(rs.getString("rol"));
                login.setPassword(rs.getString("password"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Error SQL en login: " + e.getMessage());
        }
        return login;
    }
    
    public boolean registrarUsuarios(Login usu) {
        String sql = "INSERT INTO usuarios (nombre_completo, usuario, password, rol) VALUES (?,?,?,?)";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);
            ps.setString(1, usu.getNombre_completo());
            ps.setString(2, usu.getUsuario());
            ps.setString(3, usu.getPassword());
            ps.setString(4, usu.getRol());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al registrar: " + e.toString());
            return false;
        } finally {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    public List listarUsuarios() {
        List<Login> listarUsu = new ArrayList();
        String sql = "SELECT * FROM usuarios";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Login usu = new Login();
                usu.setId_usuario(rs.getInt("id_usuario"));
                usu.setNombre_completo(rs.getString("nombre_completo"));
                usu.setUsuario(rs.getString("usuario"));
                usu.setPassword(rs.getString("password"));
                usu.setRol(rs.getString("rol"));
                listarUsu.add(usu);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Error SQL en login: " + e.getMessage());
        }
        return listarUsu;
    }
    
    public boolean modificarUsuarios(Login usu) {
        // El SQL debe identificar al usuario por su ID
        String sql = "UPDATE usuarios SET nombre_completo=?, usuario=?, password=?, rol=? WHERE id_usuario=?";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);

            ps.setString(1, usu.getNombre_completo());
            ps.setString(2, usu.getUsuario());
            ps.setString(3, usu.getPassword());
            ps.setString(4, usu.getRol());
            ps.setInt(5, usu.getId_usuario()); // El ID para el WHERE

            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.toString());
            return false;
        } finally {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
                javax.swing.JOptionPane.showMessageDialog(null, "Error SQL en login: " + e.getMessage());
            }
        }
    }
    
    public boolean eliminarUsuario(int id) {
        String sql = "DELETE FROM usuarios WHERE id_usuario = ?";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar: " + e.toString());
            return false;
        } finally {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
                javax.swing.JOptionPane.showMessageDialog(null, "Error SQL en login: " + e.getMessage());
            }
        }
    }
    
    public List<String> obtenerUsuarios() {
        List<String> lista = new ArrayList<>();
        lista.add("TODOS");
        String sql = "SELECT usuario FROM usuarios ORDER BY usuario";
        try {
            connection = Conexion.getConnection();
            ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(rs.getString("usuario"));
        } catch (SQLException e) {
            System.err.println("Error al obtener usuarios: " + e.getMessage());
        }
        return lista;
    }   
}