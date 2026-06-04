package Modelo;

public class ProductoWeb {

    private Integer idProducto;
    private boolean mostrarWeb;
    private String imgUrl;
    private String descripcionWeb;
    private String slug;
    private Integer categoriaWebId;

    public ProductoWeb() {}

    public ProductoWeb(Integer idProducto, boolean mostrarWeb, String imgUrl, String descripcionWeb, String slug, Integer categoriaWebId) {
        this.idProducto = idProducto;
        this.mostrarWeb = mostrarWeb;
        this.imgUrl = imgUrl;
        this.descripcionWeb = descripcionWeb;
        this.slug = slug;
        this.categoriaWebId = categoriaWebId;
    }

    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
    }

    public boolean isMostrarWeb() {
        return mostrarWeb;
    }

    public void setMostrarWeb(boolean mostrarWeb) {
        this.mostrarWeb = mostrarWeb;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }

    public String getDescripcionWeb() {
        return descripcionWeb;
    }

    public void setDescripcionWeb(String descripcionWeb) {
        this.descripcionWeb = descripcionWeb;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public Integer getCategoriaWebId() {
        return categoriaWebId;
    }

    public void setCategoriaWebId(Integer categoriaWebId) {
        this.categoriaWebId = categoriaWebId;
    }
} 