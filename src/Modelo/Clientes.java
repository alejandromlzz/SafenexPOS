package Modelo;

public class Clientes {
    private Integer idCliente;
    private String rucCedula;
    private String nombre;
    private String telefono;
    private String direccion;
    private String apellido;
    private Integer idRol;
    private String nombreRol;
    private double descuentoPorcentaje;

    public Clientes() {}

    public Clientes(Integer idCliente, String rucCedula, String nombre, String telefono, String direccion, String apellido, Integer idRol, String nombreRol, double descuentoPorcentaje) {
        this.idCliente = idCliente;
        this.rucCedula = rucCedula;
        this.nombre = nombre;
        this.telefono = telefono;
        this.direccion = direccion;
        this.apellido = apellido;
        this.idRol = idRol;
        this.nombreRol = nombreRol;
        this.descuentoPorcentaje = descuentoPorcentaje;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public String getRucCedula() {
        return rucCedula;
    }

    public void setRucCedula(String rucCedula) {
        this.rucCedula = rucCedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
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

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public Integer getIdRol() {
        return idRol;
    }

    public void setIdRol(Integer idRol) {
        this.idRol = idRol;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }

    public double getDescuentoPorcentaje() {
        return descuentoPorcentaje;
    }

    public void setDescuentoPorcentaje(double descuentoPorcentaje) {
        this.descuentoPorcentaje = descuentoPorcentaje;
    }

    @Override
    public String toString() {
        return nombre + " " + apellido + " (" + (nombreRol != null ? nombreRol : "OCASIONAL") + ")";
    }
}