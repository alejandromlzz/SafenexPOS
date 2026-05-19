package Modelo;

public class PrecioConfig {
    private Integer idConfig;
    private double margenBase;
    private double margenMinimo;
    private double descuentoA;
    private double descuentoB;
    private double descuentoC;
    private double descuentoMayorista;

    public PrecioConfig() {}

    public PrecioConfig(Integer idConfig, double margenBase, double margenMinimo, double descuentoA, double descuentoB, double descuentoC, double descuentoMayorista) {
        this.idConfig = idConfig;
        this.margenBase = margenBase;
        this.margenMinimo = margenMinimo;
        this.descuentoA = descuentoA;
        this.descuentoB = descuentoB;
        this.descuentoC = descuentoC;
        this.descuentoMayorista = descuentoMayorista;
    }

    public Integer getIdConfig() {
        return idConfig;
    }

    public void setIdConfig(Integer idConfig) {
        this.idConfig = idConfig;
    }

    public double getMargenBase() {
        return margenBase;
    }

    public void setMargenBase(double margenBase) {
        this.margenBase = margenBase;
    }

    public double getMargenMinimo() {
        return margenMinimo;
    }

    public void setMargenMinimo(double margenMinimo) {
        this.margenMinimo = margenMinimo;
    }

    public double getDescuentoA() {
        return descuentoA;
    }

    public void setDescuentoA(double descuentoA) {
        this.descuentoA = descuentoA;
    }

    public double getDescuentoB() {
        return descuentoB;
    }

    public void setDescuentoB(double descuentoB) {
        this.descuentoB = descuentoB;
    }

    public double getDescuentoC() {
        return descuentoC;
    }

    public void setDescuentoC(double descuentoC) {
        this.descuentoC = descuentoC;
    }

    public double getDescuentoMayorista() {
        return descuentoMayorista;
    }

    public void setDescuentoMayorista(double descuentoMayorista) {
        this.descuentoMayorista = descuentoMayorista;
    }
}