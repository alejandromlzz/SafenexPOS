package Modelo;

import java.time.LocalDateTime;

public class Ventas {

    private Integer idVenta;
    private LocalDateTime fecha;
    private Integer idCliente;
    private double totalGs;
    private String tipoPago;
    private Integer idUsuario;
    private Integer idVendedor;
    private String estado;
    private double descuentoGs;
    private int diasCredito;
    private LocalDateTime fechaVencimiento;
    private String estadoPago;
    private String estadoDevolucion;

    public Ventas() {}

    public Ventas(Integer idVenta, LocalDateTime fecha, Integer idCliente, double totalGs,
                  String tipoPago, Integer idUsuario, Integer idVendedor, String estado, 
                  double descuentoGs, int diasCredito, LocalDateTime fechaVencimiento, String estadoPago, String estadoDevolucion) {
        this.idVenta = idVenta;
        this.fecha = fecha;
        this.idCliente = idCliente;
        this.totalGs = totalGs;
        this.tipoPago = tipoPago;
        this.idUsuario = idUsuario;
        this.idVendedor = idVendedor;
        this.estado = estado;
        this.descuentoGs = descuentoGs;
        this.diasCredito = diasCredito;
        this.fechaVencimiento = fechaVencimiento;
        this.estadoPago = estadoPago;
        this.estadoDevolucion = estadoDevolucion;
    }

    public Integer getIdVenta() { 
        return idVenta; 
    }
    
    public void setIdVenta(Integer idVenta) { 
        this.idVenta = idVenta; 
    }

    public LocalDateTime getFecha() { 
        return fecha; 
    }
    
    public void setFecha(LocalDateTime fecha) { 
        this.fecha = fecha; 
    }

    public Integer getIdCliente() { 
        return idCliente; 
    }
    
    public void setIdCliente(Integer idCliente) { 
        this.idCliente = idCliente; 
    }

    public double getTotalGs() { 
        return totalGs; 
    }
    
    public void setTotalGs(double totalGs) {
        this.totalGs = totalGs; 
    }

    public String getTipoPago() { 
        return tipoPago; 
    }
    
    public void setTipoPago(String tipoPago) { 
        this.tipoPago = tipoPago; 
    }

    public Integer getIdUsuario() { 
        return idUsuario; 
    }
    
    public void setIdUsuario(Integer idUsuario) { 
        this.idUsuario = idUsuario;
    }

    public Integer getIdVendedor() {
        return idVendedor;
    }
    
    public void setIdVendedor(Integer idVendedor) { 
        this.idVendedor = idVendedor; 
    }

    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) { 
        this.estado = estado; 
    }

    public double getDescuentoGs() {
        return descuentoGs; 
    }
    
    public void setDescuentoGs(double descuentoGs) { 
        this.descuentoGs = descuentoGs; 
    }

    public int getDiasCredito() { 
        return diasCredito; 
    }

    public void setDiasCredito(int diasCredito) { 
        this.diasCredito = diasCredito; 
    }

    public LocalDateTime getFechaVencimiento() { 
        return fechaVencimiento; 
    }

    public void setFechaVencimiento(LocalDateTime fechaVencimiento) { 
        this.fechaVencimiento = fechaVencimiento; 
    }

    public String getEstadoPago() { 
        return estadoPago; 
    }

    public void setEstadoPago(String estadoPago) { 
        this.estadoPago = estadoPago; 
    }

    public String getEstadoDevolucion() { 
        return estadoDevolucion; 
    }

    public void setEstadoDevolucion(String estadoDevolucion) { 
        this.estadoDevolucion = estadoDevolucion; 
    }

    @Override
    public String toString() {
        return "Ventas{" +
                "idVenta=" + idVenta +
                ", fecha=" + fecha +
                ", idCliente=" + idCliente +
                ", totalGs=" + totalGs +
                ", tipoPago='" + tipoPago + '\'' +
                ", idUsuario=" + idUsuario +
                ", idVendedor=" + idVendedor +
                ", estado='" + estado + '\'' +
                '}';
    }
}