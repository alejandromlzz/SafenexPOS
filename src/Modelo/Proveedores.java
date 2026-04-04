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

    public int getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(int idProveedor) {
        this.idProveedor = idProveedor;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }

    public String getCreadoPor() {
        return creadoPor;
    }

    public void setCreadoPor(String creadoPor) {
        this.creadoPor = creadoPor;
    }

    public Integer getSesionCreacion() {
        return sesionCreacion;
    }

    public void setSesionCreacion(Integer sesionCreacion) {
        this.sesionCreacion = sesionCreacion;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }

    public void setActualizadoEn(LocalDateTime actualizadoEn) {
        this.actualizadoEn = actualizadoEn;
    }

    public String getActualizadoPor() {
        return actualizadoPor;
    }

    public void setActualizadoPor(String actualizadoPor) {
        this.actualizadoPor = actualizadoPor;
    }

    public Integer getSesionActualizacion() {
        return sesionActualizacion;
    }

    public void setSesionActualizacion(Integer sesionActualizacion) {
        this.sesionActualizacion = sesionActualizacion;
    }

    @Override
    public String toString() { return nombre; }
}