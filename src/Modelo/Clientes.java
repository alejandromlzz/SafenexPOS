package Modelo;

public class Clientes {
    private int id_cliente;
    private String ruc_cedula;
    private String nombre;
    private String telefono;
    private String direccion;
    private String apellido;
    private int id_rol;
    private String nombreRol;
    private double descuentoPorcentaje;

    public Clientes() {}

    public Clientes(int id_cliente, String ruc_cedula, String nombre, String telefono, 
                    String direccion, String apellido, int id_rol) {
        this.id_cliente = id_cliente;
        this.ruc_cedula = ruc_cedula;
        this.nombre = nombre;
        this.telefono = telefono;
        this.direccion = direccion;
        this.apellido = apellido;
        this.id_rol = id_rol;
    }

    public int getId_cliente() { 
        return id_cliente; 
    }
    
    public void setId_cliente(int id_cliente) { 
        this.id_cliente = id_cliente; 
    }

    public String getRuc_cedula() { 
        return ruc_cedula; 
    }
    public void setRuc_cedula(String ruc_cedula) { 
        this.ruc_cedula = ruc_cedula; 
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

    public int getId_rol() { 
        return id_rol; 
    }
    
    public void setId_rol(int id_rol) { 
        this.id_rol = id_rol; 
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
        return nombre + " " + apellido + 
               " (" + (nombreRol != null ? nombreRol : "OCASIONAL") + ")";
    }
}