package Modelo;

import java.time.LocalDateTime;

public class CategoriaWeb {
    private Integer idCategoria;
    private String nombre;
    private Integer supabaseId;
    private LocalDateTime creadoEn;

    public CategoriaWeb() {
    }

    public CategoriaWeb(Integer idCategoria, String nombre, Integer supabaseId, LocalDateTime creadoEn) {
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.supabaseId = supabaseId;
        this.creadoEn = creadoEn;
    }

    public Integer getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Integer idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getSupabaseId() {
        return supabaseId;
    }

    public void setSupabaseId(Integer supabaseId) {
        this.supabaseId = supabaseId;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }
}