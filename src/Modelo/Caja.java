package Modelo;

import java.time.LocalDateTime;

public class Caja {
    
    private int idCaja;
    private LocalDateTime fechaApertura;
    private LocalDateTime fechaCierre;
    private double montoApertura;
    private double montoCierreReal;
    private double montoCierre_Sistema;
    private double diferencia;
    private String estado;
    private Integer idUsuario;

    public Caja(){}

    public Caja(int idCaja, LocalDateTime fechaApertura, LocalDateTime fechaCierre, double montoApertura, double montoCierreReal, double montoCierre_Sistema, double diferencia, String estado, Integer idUsuario) {
        this.idCaja = idCaja;
        this.fechaApertura = fechaApertura;
        this.fechaCierre = fechaCierre;
        this.montoApertura = montoApertura;
        this.montoCierreReal = montoCierreReal;
        this.montoCierre_Sistema = montoCierre_Sistema;
        this.diferencia = diferencia;
        this.estado = estado;
        this.idUsuario = idUsuario;
    }

    public int getIdCaja() {
        return idCaja;
    }

    public void setIdCaja(int idCaja) {
        this.idCaja = idCaja;
    }

    public LocalDateTime getFechaApertura() {
        return fechaApertura;
    }

    public void setFechaApertura(LocalDateTime fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    public LocalDateTime getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(LocalDateTime fechaCierre) {
        this.fechaCierre = fechaCierre;
    }

    public double getMontoApertura() {
        return montoApertura;
    }

    public void setMontoApertura(double montoApertura) {
        this.montoApertura = montoApertura;
    }

    public double getMontoCierreReal() {
        return montoCierreReal;
    }

    public void setMontoCierreReal(double montoCierreReal) {
        this.montoCierreReal = montoCierreReal;
    }

    public double getMontoCierre_Sistema() {
        return montoCierre_Sistema;
    }

    public void setMontoCierre_Sistema(double montoCierre_Sistema) {
        this.montoCierre_Sistema = montoCierre_Sistema;
    }

    public double getDiferencia() {
        return diferencia;
    }

    public void setDiferencia(double diferencia) {
        this.diferencia = diferencia;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }   
}