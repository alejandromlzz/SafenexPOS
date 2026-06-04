package Servicio;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.util.UUID;

public class SupabaseStorageService {

    private final HttpClient client =
            HttpClient.newHttpClient();

    public String subirImagen(File archivo)
            throws Exception {

        String nombreArchivo =
                UUID.randomUUID()
                + "-"
                + archivo.getName();

        byte[] contenido =
                Files.readAllBytes(
                        archivo.toPath()
                );

        HttpRequest request =
                HttpRequest.newBuilder()
                .uri(
                    URI.create(
                        SupabaseConfig.SUPABASE_URL
                        + "/storage/v1/object/productos/"
                        + nombreArchivo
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
                    "image/jpeg"
                )
                .POST(
                    HttpRequest.BodyPublishers
                    .ofByteArray(contenido)
                )
                .build();

        HttpResponse<String> response =
                client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
                );

        if (response.statusCode() >= 300) {
            throw new RuntimeException(
                response.body()
            );
        }

        return
            SupabaseConfig.SUPABASE_URL
            + "/storage/v1/object/public/productos/"
            + nombreArchivo;
    }
}