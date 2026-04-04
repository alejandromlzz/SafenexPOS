package Modelo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoginDAO {

    public Login log(String usuario, String password) {
        Login login = new Login();
        String sql = "SELECT * FROM usuarios WHERE usuario = ? AND password = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    login.setId_usuario(rs.getInt("id_usuario"));
                    login.setNombre_completo(rs.getString("nombre_completo"));
                    login.setUsuario(rs.getString("usuario"));
                    login.setRol(rs.getString("rol"));
                    login.setPassword(rs.getString("password"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en login: " + e.getMessage());
            javax.swing.JOptionPane.showMessageDialog(null, "Error SQL en login: " + e.getMessage());
        }
        return login;
    }

    public boolean registrarUsuarios(Login usu) {
        String sql = "INSERT INTO usuarios (nombre_completo, usuario, password, rol) VALUES (?,?,?,?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usu.getNombre_completo());
            ps.setString(2, usu.getUsuario());
            ps.setString(3, usu.getPassword());
            ps.setString(4, usu.getRol());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al registrar usuario: " + e.getMessage());
            return false;
        }
    }

    public List<Login> listarUsuarios() {
        List<Login> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Login usu = new Login();
                usu.setId_usuario(rs.getInt("id_usuario"));
                usu.setNombre_completo(rs.getString("nombre_completo"));
                usu.setUsuario(rs.getString("usuario"));
                usu.setPassword(rs.getString("password"));
                usu.setRol(rs.getString("rol"));
                lista.add(usu);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar usuarios: " + e.getMessage());
        }
        return lista;
    }

    public boolean modificarUsuarios(Login usu) {
        String sql = "UPDATE usuarios SET nombre_completo=?, usuario=?, password=?, rol=? WHERE id_usuario=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usu.getNombre_completo());
            ps.setString(2, usu.getUsuario());
            ps.setString(3, usu.getPassword());
            ps.setString(4, usu.getRol());
            ps.setInt(5, usu.getId_usuario());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al modificar usuario: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarUsuario(int id) {
        String sql = "DELETE FROM usuarios WHERE id_usuario = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al eliminar usuario: " + e.getMessage());
            return false;
        }
    }

    public List<String> obtenerUsuarios() {
        List<String> lista = new ArrayList<>();
        lista.add("TODOS");
        String sql = "SELECT usuario FROM usuarios ORDER BY usuario";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(rs.getString("usuario"));
        } catch (SQLException e) {
            System.err.println("Error al obtener usuarios: " + e.getMessage());
        }
        return lista;
    }
}