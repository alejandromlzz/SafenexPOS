package Modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Ventas {
    private Integer idVenta;
    private LocalDateTime fecha;
    private Integer idCliente;
    private Integer totalGs;
    private String tipoPago;

    public Ventas() {
    }

    public Ventas(Integer idVenta, LocalDateTime fecha, Integer idCliente, Integer totalGs, String tipoPago) {
        this.idVenta = idVenta;
        this.fecha = fecha;
        this.idCliente = idCliente;
        this.totalGs = totalGs;
        this.tipoPago = tipoPago;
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

    public Integer getTotalGs() {
        return totalGs;
    }

    public void setTotalGs(Integer totalGs) {
        this.totalGs = totalGs;
    }

    public String getTipoPago() {
        return tipoPago;
    }

    public void setTipoPago(String tipoPago) {
        this.tipoPago = tipoPago;
    }
    
    @Override
    public String toString() {
        return "Venta{" +
                "idVenta=" + idVenta +
                ", fecha=" + fecha +
                ", idCliente=" + idCliente +
                ", totalGs=" + totalGs +
                ", tipoPago='" + tipoPago + '\'' +
                '}';
    }
}
