package Modelo;

public class SesionUsuario {
    
    private static Login usuarioActual;
    
    // Guardar el usuario logueado
    public static void setUsuarioActual(Login usuario) {
        usuarioActual = usuario;
    }
    
    // Obtener el usuario actual
    public static Login getUsuarioActual() {
        return usuarioActual;
    }
    
    // Verificar si es administrador
    public static boolean esAdministrador() {
        if (usuarioActual != null && usuarioActual.getRol() != null) {
            return "administrador".equalsIgnoreCase(usuarioActual.getRol());
        }
        return false;
    }
    
    // Verificar si es funcionario/usuario
    public static boolean esFuncionario() {
        if (usuarioActual != null && usuarioActual.getRol() != null) {
            return "usuario".equalsIgnoreCase(usuarioActual.getRol()) || 
                   "funcionario/a".equalsIgnoreCase(usuarioActual.getRol());
        }
        return false;
    }
    
    // Obtener el rol actual
    public static String getRolActual() {
        if (usuarioActual != null && usuarioActual.getRol() != null) {
            return usuarioActual.getRol();
        }
        return "Sin rol";
    }
    
    // Obtener nombre completo
    public static String getNombreCompleto() {
        if (usuarioActual != null) {
            return usuarioActual.getNombre_completo();
        }
        return "Invitado";
    }
    
    // Cerrar sesión
    public static void cerrarSesion() {
        usuarioActual = null;
    }
}