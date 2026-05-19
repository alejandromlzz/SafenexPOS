package Modelo;

public class RolCliente {
    private int idRol;
    private String nombreRol;
    private String descripcion;
    private Double descuentoPorcentaje;

    public RolCliente() {}

    public RolCliente(int idRol, String nombreRol, String descripcion, Double descuentoPorcentaje) {
        this.idRol = idRol;
        this.nombreRol = nombreRol;
        this.descripcion = descripcion;
        this.descuentoPorcentaje = descuentoPorcentaje;
    }

    public int getIdRol() {
        return idRol;
    }

    public void setIdRol(int idRol) {
        this.idRol = idRol;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Double getDescuentoPorcentaje() {
        return descuentoPorcentaje;
    }

    public void setDescuentoPorcentaje(Double descuentoPorcentaje) {
        this.descuentoPorcentaje = descuentoPorcentaje;
    }
    
    @Override
    public String toString() {
        return this.nombreRol; // Retorna el texto que se verá en el ComboBox
    }
}