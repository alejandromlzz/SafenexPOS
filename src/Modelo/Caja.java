package Modelo;

import java.time.LocalDateTime;

public class Caja {
    
    private int idCaja;
    private LocalDateTime fechaApertura;
    private LocalDateTime fechaCierre;
    private double montoApertura;
    private double montoCierreReal;
    private double montoCierreSistema;
    private double diferencia;
    private String estado;
    private Integer idUsuario;
    private LocalDateTime creadoEn;

    public Caja(){}

    public Caja(int idCaja, LocalDateTime fechaApertura, LocalDateTime fechaCierre, double montoApertura, double montoCierreReal, double montoCierreSistema, double diferencia, String estado, Integer idUsuario, LocalDateTime creadoEn) {
        this.idCaja = idCaja;
        this.fechaApertura = fechaApertura;
        this.fechaCierre = fechaCierre;
        this.montoApertura = montoApertura;
        this.montoCierreReal = montoCierreReal;
        this.montoCierreSistema = montoCierreSistema;
        this.diferencia = diferencia;
        this.estado = estado;
        this.idUsuario = idUsuario;
        this.creadoEn = creadoEn;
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

    public double getMontoCierreSistema() {
        return montoCierreSistema;
    }

    public void setMontoCierreSistema(double montoCierreSistema) {
        this.montoCierreSistema = montoCierreSistema;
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

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }
}