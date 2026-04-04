package Modelo;

public class Login {
    
    private int id_usuario;
    private String nombre_completo;
    private String usuario;
    private String password;
    private String rol;

    public Login(){}

    public Login(int id_usuario, String nombre_completo, String usuario, String password, String rol) {
        this.id_usuario = id_usuario;
        this.nombre_completo = nombre_completo;
        this.usuario = usuario;
        this.password = password;
        this.rol = rol;
    }

    public int getId_usuario() { 
        return id_usuario; 
    }

    public void setId_usuario(int id_usuario) { 
        this.id_usuario = id_usuario; 
    }

    public String getNombre_completo() { 
        return nombre_completo; 
    }

    public void setNombre_completo(String nombre_completo) {
        this.nombre_completo = nombre_completo; 
    }

    public String getUsuario() {
        return usuario; 
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario; 
    }

    public String getPassword() { 
        return password; 
    }

    public void setPassword(String password) { 
        this.password = password; 
    }

    public String getRol() {
        return rol; 
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}