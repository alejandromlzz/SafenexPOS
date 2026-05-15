package Modelo;

import java.time.LocalDateTime;

public class Creditos {

    private int idVenta;
    private LocalDateTime fecha;
    private String cliente;

    private double totalGs;
    private double descuentoGs;
    private double totalPagado;
    private double saldo;

    private LocalDateTime fechaVencimiento;

    private String estadoPago;
    private String estado;
    private String estadoDevolucion;

    public Creditos() {}

    public Creditos(int idVenta, LocalDateTime fecha, String cliente, double totalGs, double descuentoGs, double totalPagado, double saldo, LocalDateTime fechaVencimiento, String estadoPago, String estado, String estadoDevolucion) {
        this.idVenta = idVenta;
        this.fecha = fecha;
        this.cliente = cliente;
        this.totalGs = totalGs;
        this.descuentoGs = descuentoGs;
        this.totalPagado = totalPagado;
        this.saldo = saldo;
        this.fechaVencimiento = fechaVencimiento;
        this.estadoPago = estadoPago;
        this.estado = estado;
        this.estadoDevolucion = estadoDevolucion;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getCliente() {
        return cliente;
    }

    public double getTotalGs() {
        return totalGs;
    }

    public double getDescuentoGs() {
        return descuentoGs;
    }

    public double getTotalPagado() {
        return totalPagado;
    }

    public double getSaldo() {
        return saldo;
    }

    public LocalDateTime getFechaVencimiento() {
        return fechaVencimiento;
    }

    public String getEstadoPago() {
        return estadoPago;
    }

    public String getEstado() {
        return estado;
    }

    public String getEstadoDevolucion() {
        return estadoDevolucion;
    }
}