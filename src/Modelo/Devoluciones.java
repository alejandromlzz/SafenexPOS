package Modelo;

import java.time.LocalDateTime;

public class Devoluciones {

    private int idDevolucion;
    private int idVenta;
    private LocalDateTime fecha;
    private String tipoDevolucion;
    private String motivo;
    private String metodoReembolso;
    private double totalDevuelto;
    private Integer idUsuario;
    private LocalDateTime creadoEn;

    public Devoluciones() {}

    public int getIdDevolucion()       { return idDevolucion; }
    public int getIdVenta()            { return idVenta; }
    public LocalDateTime getFecha()    { return fecha; }
    public String getTipoDevolucion()  { return tipoDevolucion; }
    public String getMotivo()          { return motivo; }
    public String getMetodoReembolso() { return metodoReembolso; }
    public double getTotalDevuelto()   { return totalDevuelto; }
    public Integer getIdUsuario()      { return idUsuario; }
    public LocalDateTime getCreadoEn() { return creadoEn; }

    public void setIdDevolucion(int idDevolucion)           { this.idDevolucion = idDevolucion; }
    public void setIdVenta(int idVenta)                     { this.idVenta = idVenta; }
    public void setFecha(LocalDateTime fecha)               { this.fecha = fecha; }
    public void setTipoDevolucion(String tipoDevolucion)    { this.tipoDevolucion = tipoDevolucion; }
    public void setMotivo(String motivo)                    { this.motivo = motivo; }
    public void setMetodoReembolso(String metodoReembolso)  { this.metodoReembolso = metodoReembolso; }
    public void setTotalDevuelto(double totalDevuelto)      { this.totalDevuelto = totalDevuelto; }
    public void setIdUsuario(Integer idUsuario)             { this.idUsuario = idUsuario; }
    public void setCreadoEn(LocalDateTime creadoEn)         { this.creadoEn = creadoEn; }
}