package Modelo;

import java.sql.*;

public class ProductoWebDAO {
    
    public boolean guardar(ProductoWeb p) throws SQLException {
        String sql =
            "INSERT INTO producto_web(" +
            "id_producto,mostrar_web,img_url," +
            "descripcion_web,slug,category_id) " +
            "VALUES(?,?,?,?,?,?)";
        try (
            Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setInt(1, p.getIdProducto());
            ps.setBoolean(2, p.isMostrarWeb());
            ps.setString(3, p.getImgUrl());
            ps.setString(4, p.getDescripcionWeb());
            ps.setString(5, p.getSlug());
            ps.setObject(6, p.getCategoriaWebId());

            return ps.executeUpdate() > 0;
        }
    }
    
    public boolean actualizar(ProductoWeb p)
        throws SQLException {
        String sql =
            "UPDATE producto_web " +
            "SET mostrar_web=?, " +
            "img_url=?, " +
            "descripcion_web=?, " +
            "slug=?, " +
            "category_id=? " +
            "WHERE id_producto=?";

        try (
            Connection con = Conexion.getConnection();
            PreparedStatement ps =
                    con.prepareStatement(sql)
        ) {
            ps.setBoolean(1, p.isMostrarWeb());
            ps.setString(2, p.getImgUrl());
            ps.setString(3, p.getDescripcionWeb());
            ps.setString(4, p.getSlug());
            ps.setObject(5, p.getCategoriaWebId());
            ps.setInt(6, p.getIdProducto());

            return ps.executeUpdate() > 0;
        }
    }
    
    public ProductoWeb buscarPorIdProducto(int idProducto)
        throws SQLException {
        String sql =
            "SELECT * " +
            "FROM producto_web " +
            "WHERE id_producto=?";
        try (
            Connection con = Conexion.getConnection();
            PreparedStatement ps =
                    con.prepareStatement(sql)
        ) {
            ps.setInt(1, idProducto);
            try(ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    ProductoWeb p =
                            new ProductoWeb();
                    p.setIdProducto(
                            rs.getInt("id_producto")
                    );
                    p.setMostrarWeb(
                            rs.getBoolean("mostrar_web")
                    );
                    p.setImgUrl(
                            rs.getString("img_url")
                    );
                    p.setDescripcionWeb(
                            rs.getString("descripcion_web")
                    );
                    p.setSlug(
                            rs.getString("slug")
                    );
                    p.setCategoriaWebId(
                            (Integer)
                                    rs.getObject(
                                            "category_id"
                                    )
                    );
                    return p;
                }
            }
        }
        return null;
    }
    
    public void crearSiNoExiste(
        int idProducto,
        String nombreProducto
    ) throws SQLException {
        ProductoWeb existente =
                buscarPorIdProducto(idProducto);
        if(existente != null) {
            return;
        }
        ProductoWeb p = new ProductoWeb();

        p.setIdProducto(idProducto);
        p.setMostrarWeb(false);
        p.setDescripcionWeb("");
        p.setImgUrl("");

        p.setSlug(
                generarSlug(nombreProducto)
        );
        guardar(p);
    }
    
    private String generarSlug(String texto) {
        return texto
                .toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-");
    }
}