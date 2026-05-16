package Modelo;

import java.time.LocalDateTime;

public class Devoluciones {

    private int idDevolucion;
    private int idVenta;
    private int idCliente;
    private int idUsuario;
    private LocalDateTime fecha;
    private String tipoDevolucion;
    private String motivo;
    private String metodoReembolso;
    private double totalDevuelto;

    public Devoluciones() {}

    public Devoluciones(int idDevolucion, int idVenta, int idCliente, int idUsuario, LocalDateTime fecha, String tipoDevolucion, String motivo, String metodoReembolso, double totalDevuelto) {
        this.idDevolucion = idDevolucion;
        this.idVenta = idVenta;
        this.idCliente = idCliente;
        this.idUsuario = idUsuario;
        this.fecha = fecha;
        this.tipoDevolucion = tipoDevolucion;
        this.motivo = motivo;
        this.metodoReembolso = metodoReembolso;
        this.totalDevuelto = totalDevuelto;
    }

    public int getIdDevolucion() {
        return idDevolucion;
    }

    public void setIdDevolucion(int idDevolucion) {
        this.idDevolucion = idDevolucion;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getTipoDevolucion() {
        return tipoDevolucion;
    }

    public void setTipoDevolucion(String tipoDevolucion) {
        this.tipoDevolucion = tipoDevolucion;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getMetodoReembolso() {
        return metodoReembolso;
    }

    public void setMetodoReembolso(String metodoReembolso) {
        this.metodoReembolso = metodoReembolso;
    }

    public double getTotalDevuelto() {
        return totalDevuelto;
    }

    public void setTotalDevuelto(double totalDevuelto) {
        this.totalDevuelto = totalDevuelto;
    }
}