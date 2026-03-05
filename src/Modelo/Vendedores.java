package Modelo;

import java.time.LocalDateTime;

public class Vendedores {

    private int idVendedor;
    private String nombre;
    private String apellido;
    private String documento;
    private String telefono;
    private String email;
    private String direccion;
    private double comisionPct;
    private boolean activo;
    private LocalDateTime creadoEn;
    private LocalDateTime actualizadoEn;

    public Vendedores() {}

    public Vendedores(int idVendedor, String nombre, String apellido, String documento,
                      String telefono, String email, String direccion,
                      double comisionPct, boolean activo) {
        this.idVendedor  = idVendedor;
        this.nombre      = nombre;
        this.apellido    = apellido;
        this.documento   = documento;
        this.telefono    = telefono;
        this.email       = email;
        this.direccion   = direccion;
        this.comisionPct = comisionPct;
        this.activo      = activo;
    }

    // ========== GETTERS ==========
    public int getIdVendedor()         { return idVendedor; }
    public String getNombre()          { return nombre; }
    public String getApellido()        { return apellido; }
    public String getNombreCompleto()  { return nombre + " " + apellido; }
    public String getDocumento()       { return documento; }
    public String getTelefono()        { return telefono; }
    public String getEmail()           { return email; }
    public String getDireccion()       { return direccion; }
    public double getComisionPct()     { return comisionPct; }
    public boolean isActivo()          { return activo; }
    public LocalDateTime getCreadoEn()      { return creadoEn; }
    public LocalDateTime getActualizadoEn() { return actualizadoEn; }

    // ========== SETTERS ==========
    public void setIdVendedor(int idVendedor)       { this.idVendedor = idVendedor; }
    public void setNombre(String nombre)            { this.nombre = nombre; }
    public void setApellido(String apellido)        { this.apellido = apellido; }
    public void setDocumento(String documento)      { this.documento = documento; }
    public void setTelefono(String telefono)        { this.telefono = telefono; }
    public void setEmail(String email)              { this.email = email; }
    public void setDireccion(String direccion)      { this.direccion = direccion; }
    public void setComisionPct(double comisionPct)  { this.comisionPct = comisionPct; }
    public void setActivo(boolean activo)           { this.activo = activo; }
    public void setCreadoEn(LocalDateTime c)        { this.creadoEn = c; }
    public void setActualizadoEn(LocalDateTime a)   { this.actualizadoEn = a; }

    @Override
    public String toString() { return getNombreCompleto(); }
}