package Modelo;

public class PrecioPorRol {
    private Integer idPrecio;
    private Integer idProducto;
    private Integer idRol;
    private double precioEspecial;
    private String modo;
    private double descuentoOverride;

    public PrecioPorRol() {}
    
    public PrecioPorRol(Integer idPrecio, Integer idProducto, Integer idRol, double precioEspecial, String modo, double descuentoOverride) {
        this.idPrecio = idPrecio;
        this.idProducto = idProducto;
        this.idRol = idRol;
        this.precioEspecial = precioEspecial;
        this.modo = modo;
        this.descuentoOverride = descuentoOverride;
    }

    public Integer getIdPrecio() {
        return idPrecio;
    }

    public void setIdPrecio(Integer idPrecio) {
        this.idPrecio = idPrecio;
    }

    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
    }

    public Integer getIdRol() {
        return idRol;
    }

    public void setIdRol(Integer idRol) {
        this.idRol = idRol;
    }

    public double getPrecioEspecial() {
        return precioEspecial;
    }

    public void setPrecioEspecial(double precioEspecial) {
        this.precioEspecial = precioEspecial;
    }

    public String getModo() {
        return modo;
    }

    public void setModo(String modo) {
        this.modo = modo;
    }

    public double getDescuentoOverride() {
        return descuentoOverride;
    }

    public void setDescuentoOverride(double descuentoOverride) {
        this.descuentoOverride = descuentoOverride;
    }
}