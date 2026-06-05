package Servicio;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SupabaseSyncService {

    private final HttpClient client = HttpClient.newHttpClient();

    public String insertarCategoria(String nombre)
            throws IOException, InterruptedException {

        String json =
                "[{" +
                "\"name\":\"" + escapar(nombre) + "\"" +
                "}]";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        SupabaseConfig.SUPABASE_URL +
                        "/rest/v1/category"))
                .header("apikey",
                        SupabaseConfig.SUPABASE_SERVICE_KEY)
                .header("Authorization",
                        "Bearer " +
                        SupabaseConfig.SUPABASE_SERVICE_KEY)
                .header("Content-Type",
                        "application/json")
                .header("Prefer",
                        "return=representation")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

        return response.body();
    }

    private String escapar(String texto) {
        return texto.replace("\"", "\\\"");
    }
    
    public Long insertarCategoriaYRetornarId(String nombre)
        throws IOException, InterruptedException {
        String json =
                "[{" +
                "\"name\":\"" + escapar(nombre) + "\"," +
                "\"created_at\":\"" + Instant.now().toString() + "\"" +
                "}]";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        SupabaseConfig.SUPABASE_URL +
                        "/rest/v1/category"))
                .header("apikey",
                        SupabaseConfig.SUPABASE_SERVICE_KEY)
                .header("Authorization",
                        "Bearer " +
                        SupabaseConfig.SUPABASE_SERVICE_KEY)
                .header("Content-Type",
                        "application/json")
                .header("Prefer",
                        "return=representation")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

        System.out.println("STATUS: " + response.statusCode());
        System.out.println("BODY: " + response.body());
        
        if (response.statusCode() != 201) {
            throw new RuntimeException(
                    "Error Supabase: " + response.body()
            );
        }
        return extraerId(response.body());
    }
    
    private Long extraerId(String json) {
        Pattern pattern =
                Pattern.compile("\"id\"\\s*:\\s*(\\d+)");

        Matcher matcher =
                pattern.matcher(json);

        if (matcher.find()) {
            return Long.parseLong(matcher.group(1));
        }
        return null;
    }
    
    public void actualizarCategoria(
        int supabaseId,
        String nombre
    ) throws IOException, InterruptedException {

        String json =
                "{"
                + "\"name\":\"" + escapar(nombre) + "\""
                + "}";

        HttpRequest request =
                HttpRequest.newBuilder()
                .uri(
                    URI.create(
                        SupabaseConfig.SUPABASE_URL
                        + "/rest/v1/category?id=eq."
                        + supabaseId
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
                .method(
                    "PATCH",
                    HttpRequest.BodyPublishers.ofString(json)
                )
                .build();

        HttpResponse<String> response =
                client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
                );

        if (response.statusCode() != 200
                && response.statusCode() != 204) {

            throw new RuntimeException(
                "Error actualizando categoría: "
                + response.body()
            );
        }
    }
}