package Servicio;

import Modelo.ProductoWeb;
import Modelo.Productos;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class SupabaseProductsService {

    private final HttpClient client =
            HttpClient.newHttpClient();

    public void upsertProducto(
            Productos producto,
            ProductoWeb web
    ) throws Exception {

        
        String json =
                """
                {
                  "id": %d,
                  "name": "%s",
                  "slug": "%s",
                  "price": %s,
                  "img_url": "%s",
                  "stock": %d,
                  "mostrar_web": %s,
                  "info": "%s",
                  "category_id": %s
                }
                """.formatted(
                        producto.getId_producto(),
                        escapar(producto.getNombre()),
                        escapar(web.getSlug()),
                        producto.getPrecio_venta(),
                        web.getImgUrl() == null
                                ? ""
                                : escapar(web.getImgUrl()),
                        producto.getStock(),
                        web.isMostrarWeb(),
                        web.getDescripcionWeb() == null
                                ? ""
                                : escapar(web.getDescripcionWeb()),
                        web.getCategoriaWebId() == null
                                ? "null"
                                : web.getCategoriaWebId()
                );
        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                SupabaseConfig.SUPABASE_URL
                                + "/rest/v1/products?on_conflict=id"
                            )
                        )
                        .header(
                                "apikey",
                                SupabaseConfig.SUPABASE_SERVICE_KEY
                        )
                        .header(
                                "Authorization",
                                "Bearer "
                                + SupabaseConfig.SUPABASE_SERVICE_KEY
                        )
                        .header(
                                "Content-Type",
                                "application/json"
                        )
                        .header(
                                "Prefer",
                                "resolution=merge-duplicates"
                        )
                        .POST(
                                HttpRequest.BodyPublishers
                                        .ofString(json)
                        )
                        .build();

        HttpResponse<String> response =
                client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

        if(response.statusCode() >= 300){
            throw new RuntimeException(
                    "Error Supabase: "
                    + response.body()
            );
        }
    }

    private String escapar(String texto){
        if(texto == null){
            return "";
        }

        return texto
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
}