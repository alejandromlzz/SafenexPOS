package Modelo;

public class RolCliente {
    private int id_rol;
    private String nombre_rol;
    private String descripcion;
    private Double descuento_porcentaje;

    public RolCliente() {
    }

    public RolCliente(int id_rol, String nombre_rol, String descripcion, Double descuento_porcentaje) {
        this.id_rol = id_rol;
        this.nombre_rol = nombre_rol;
        this.descripcion = descripcion;
        this.descuento_porcentaje = descuento_porcentaje;
    }

    public int getId_rol() {
        return id_rol;
    }

    public void setId_rol(int id_rol) {
        this.id_rol = id_rol;
    }

    public String getNombre_rol() {
        return nombre_rol;
    }

    public void setNombre_rol(String nombre_rol) {
        this.nombre_rol = nombre_rol;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Double getDescuento_porcentaje() {
        return descuento_porcentaje;
    }

    public void setDescuento_porcentaje(Double descuento_porcentaje) {
        this.descuento_porcentaje = descuento_porcentaje;
    }
    
    @Override
    public String toString() {
        return this.getNombre_rol(); // o el campo que quieras mostrar: descripcion, rol, etc.
    }
}
