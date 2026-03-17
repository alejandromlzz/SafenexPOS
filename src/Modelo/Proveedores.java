package Modelo;

public class Proveedores {

    private int idProveedor;
    private String nombre;
    private String ruc;
    private String telefono;
    private String direccion;
    private boolean activo;

    public Proveedores() {}

    public int getIdProveedor()    { return idProveedor; }
    public String getNombre()      { return nombre; }
    public String getRuc()         { return ruc; }
    public String getTelefono()    { return telefono; }
    public String getDireccion()   { return direccion; }
    public boolean isActivo()      { return activo; }

    public void setIdProveedor(int idProveedor)  { this.idProveedor = idProveedor; }
    public void setNombre(String nombre)         { this.nombre = nombre; }
    public void setRuc(String ruc)               { this.ruc = ruc; }
    public void setTelefono(String telefono)     { this.telefono = telefono; }
    public void setDireccion(String direccion)   { this.direccion = direccion; }
    public void setActivo(boolean activo)        { this.activo = activo; }

    @Override
    public String toString() { return nombre; }
}