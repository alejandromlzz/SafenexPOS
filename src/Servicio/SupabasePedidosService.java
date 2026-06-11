package Servicio;

import Modelo.PedidoItemWeb;
import Modelo.PedidoWeb;
import java.net.http.HttpClient;
import java.util.ArrayList;
import java.util.List;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SupabasePedidosService {

    private final HttpClient client =
            HttpClient.newHttpClient();

    public List<PedidoWeb> listarPedidosPendientes()
        throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        SupabaseConfig.SUPABASE_URL
                                        + "/rest/v1/pedidos"
                                        + "?select=*"
                                        + "&order=created_at.desc"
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
                        .GET()
                        .build();

        HttpResponse<String> response =
                client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

        if(response.statusCode() >= 300){
            throw new RuntimeException(
                    response.body()
            );
        }
        System.out.println(response.body());

        return parsearPedidos(
                response.body()
        );
    }
    
    private List<PedidoWeb> parsearPedidos(
        String json
    ){

        List<PedidoWeb> lista = new ArrayList<>();

        Pattern pattern =
            Pattern.compile(
                "\\{(.*?)\\}",
                Pattern.DOTALL
            );

        Matcher matcher = pattern.matcher(json);

        while(matcher.find()){
            String obj = matcher.group();
            PedidoWeb pedido = new PedidoWeb();
            pedido.setId(extraerLong(obj,"id"));
            pedido.setClienteName(extraerTexto(obj, "cliente_name"));
            pedido.setClienteTelefono(extraerTexto(obj, "cliente_telefono"));
            pedido.setClienteDireccion(extraerTexto(obj, "cliente_direccion"));
            pedido.setMetodoPago(extraerTexto(obj, "metodo_pago"));
            pedido.setEstado(extraerTexto(obj, "estado"));
            pedido.setCreatedAt(extraerTexto(obj, "created_at"));
            pedido.setProcesado(obj.contains("\"procesado\":true"));
            pedido.setTotal(extraerDouble(obj, "total"));
            lista.add(pedido);
        }
        return lista;
    }
    
    private String extraerTexto(
        String json,
        String campo
    ){
        Pattern p =
                Pattern.compile(
                        "\"" + campo
                        + "\"\\s*:\\s*\"(.*?)\""
                );

        Matcher m =
                p.matcher(json);

        return m.find()
                ? m.group(1)
                : "";
    }

    private long extraerLong(
        String json,
        String campo
    ){

        Pattern p =
                Pattern.compile(
                        "\"" + campo
                        + "\"\\s*:\\s*(\\d+)"
                );

        Matcher m =
                p.matcher(json);

        return m.find()
                ? Long.parseLong(
                        m.group(1)
                )
                : 0;
    }
    
    public List<PedidoItemWeb> listarItemsPedido(
        long pedidoId
    ) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        SupabaseConfig.SUPABASE_URL
                                        + "/rest/v1/pedido_items"
                                        + "?select=*," +
                                        "products(name)"
                                        + "&pedido_id=eq."
                                        + pedidoId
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
                        .GET()
                        .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if(response.statusCode() >= 300){
            throw new RuntimeException(
                response.body()
            );
        }
        return parsearItems(response.body());
    }
    
    private List<PedidoItemWeb> parsearItems(
        String json
    ){
        List<PedidoItemWeb> lista = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(json);
        while(matcher.find()){
            String obj = matcher.group();
            PedidoItemWeb item = new PedidoItemWeb();
            item.setPedidoId(extraerLong(obj, "pedido_id"));
            item.setProductoId(extraerLong(obj, "producto_id"));
            item.setCantidad((int) extraerLong(obj, "cantidad"));
            item.setPrecioUnitario(extraerLong(obj, "precio_unitario"));
            item.setProductoNombre(extraerNombreProducto(obj));
            lista.add(item);
        }
        return lista;
    }
    
    private String extraerNombreProducto(
        String json
    ){
        Pattern p = Pattern.compile("\"products\"\\s*:\\s*\\{.*?\"name\"\\s*:\\s*\"(.*?)\"", Pattern.DOTALL);
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : "";
    }
    
    public void marcarProcesado(long pedidoId)
        throws Exception {
        String json =
                "{"
                + "\"procesado\":true"
                + "}";

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        SupabaseConfig.SUPABASE_URL
                                        + "/rest/v1/pedidos?id=eq."
                                        + pedidoId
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

        if(response.statusCode() != 200 && response.statusCode() != 204){
            throw new RuntimeException(
                "Error al procesar pedido: "
                + response.body()
            );
        }
    }
   
    public PedidoWeb buscarPedidoPorId(long pedidoId) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                            URI.create(
                                SupabaseConfig.SUPABASE_URL
                                + "/rest/v1/pedidos"
                                + "?id=eq."
                                + pedidoId
                                + "&select=*"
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
                        .GET()
                        .build();
        
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if(response.statusCode() >= 300){
            throw new RuntimeException(
                    response.body()
            );
        }

        List<PedidoWeb> lista = parsearPedidos(response.body());

        if(lista.isEmpty()){
            return null;
        }
        return lista.get(0);
    }
    
    private double extraerDouble(String json, String campo){
        Pattern p =
            Pattern.compile(
                "\"" + campo
                + "\"\\s*:\\s*(\\d+(\\.\\d+)?)"
            );

        Matcher m = p.matcher(json);

        return m.find() ? Double.parseDouble(m.group(1)) : 0;
    }
    
    public void vincularPresupuesto(
        long pedidoId,
        int idPresupuesto
    ) throws Exception {
        String json =
                "{"
                + "\"id_presupuesto\":" + idPresupuesto
                + "}";

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        SupabaseConfig.SUPABASE_URL
                                        + "/rest/v1/pedidos?id=eq."
                                        + pedidoId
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

        if(response.statusCode() != 200
                && response.statusCode() != 204){

            throw new RuntimeException(
                    response.body()
            );
        }
    }
    
    public void cancelarPedido(long pedidoId) throws Exception {
        String json = "{\"estado\":\"CANCELADO\"}";

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(
                            URI.create(
                                SupabaseConfig.SUPABASE_URL
                                + "/rest/v1/pedidos?id=eq."
                                + pedidoId
                            )
                        )
                        .header("apikey", SupabaseConfig.SUPABASE_SERVICE_KEY)
                        .header("Authorization", "Bearer " + SupabaseConfig.SUPABASE_SERVICE_KEY)
                        .header("Content-Type", "application/json")
                        .method("PATCH", HttpRequest.BodyPublishers.ofString(json))
                        .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200 && response.statusCode() != 204) {
            throw new RuntimeException(
                "Error al cancelar pedido: " + response.body()
            );
        }
    }
}