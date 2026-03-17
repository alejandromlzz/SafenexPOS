package Modelo;

import java.time.LocalDateTime;

public class Proveedores {

    private int idProveedor;
    private String nombre;
    private String ruc;
    private String telefono;
    private String direccion;
    private boolean activo;
    private LocalDateTime creadoEn;
    private String creadoPor;
    private Integer sesionCreacion;
    private LocalDateTime actualizadoEn;
    private String actualizadoPor;
    private Integer sesionActualizacion;

    public Proveedores() {}

    public Proveedores(int idProveedor, String nombre, String ruc, String telefono, String direccion, boolean activo, LocalDateTime creadoEn, String creadoPor, Integer sesionCreacion, LocalDateTime actualizadoEn, String actualizadoPor, Integer sesionActualizacion) {
        this.idProveedor = idProveedor;
        this.nombre = nombre;
        this.ruc = ruc;
        this.telefono = telefono;
        this.direccion = direccion;
        this.activo = activo;
        this.creadoEn = creadoEn;
        this.creadoPor = creadoPor;
        this.sesionCreacion = sesionCreacion;
        this.actualizadoEn = actualizadoEn;
        this.actualizadoPor = actualizadoPor;
        this.sesionActualizacion = sesionActualizacion;
    }

    public int getIdProveedor()             { return idProveedor; }
    public String getNombre()               { return nombre; }
    public String getRuc()                  { return ruc; }
    public String getTelefono()             { return telefono; }
    public String getDireccion()            { return direccion; }
    public boolean isActivo()               { return activo; }
    public LocalDateTime getCreadoEn()      { return creadoEn; }
    public String getCreadoPor()            { return creadoPor; }
    public Integer getSesionCreacion()      { return sesionCreacion; }
    public LocalDateTime getActualizadoEn() { return actualizadoEn; }
    public String getActualizadoPor()       { return actualizadoPor; }
    public Integer getSesionActualizacion() { return sesionActualizacion; }

    public void setIdProveedor(int idProveedor)               { this.idProveedor = idProveedor; }
    public void setNombre(String nombre)                      { this.nombre = nombre; }
    public void setRuc(String ruc)                            { this.ruc = ruc; }
    public void setTelefono(String telefono)                  { this.telefono = telefono; }
    public void setDireccion(String direccion)                { this.direccion = direccion; }
    public void setActivo(boolean activo)                     { this.activo = activo; }
    public void setCreadoEn(LocalDateTime creadoEn)           { this.creadoEn = creadoEn; }
    public void setCreadoPor(String creadoPor)                { this.creadoPor = creadoPor; }
    public void setSesionCreacion(Integer sesionCreacion)     { this.sesionCreacion = sesionCreacion; }
    public void setActualizadoEn(LocalDateTime actualizadoEn) { this.actualizadoEn = actualizadoEn; }
    public void setActualizadoPor(String actualizadoPor)      { this.actualizadoPor = actualizadoPor; }
    public void setSesionActualizacion(Integer s)             { this.sesionActualizacion = s; }

    @Override
    public String toString() { return nombre; }
}