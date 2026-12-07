package pe.gtics.portal;

import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.ResourceAccessException;

@Component
class ClienteApi {
    private final RestClient operador;
    private final RestClient tecnico;

    ClienteApi(@Value("${mesa.api.url}") String base,
              @Value("${mesa.api.operador-clave}") String operador,
              @Value("${mesa.api.tecnico-clave}") String tecnico) {
        var cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        var factory = new JdkClientHttpRequestFactory(cliente);
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.operador = cliente(base, factory, "operador-api", operador);
        this.tecnico = cliente(base, factory, "tecnico-api", tecnico);
    }

    private RestClient cliente(String base, JdkClientHttpRequestFactory factory, String usuario, String clave) {
        return RestClient.builder().baseUrl(base).requestFactory(factory)
            .defaultHeaders(h -> {
                h.setBasicAuth(usuario, clave);
                h.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
            }).build();
    }

    ResponseEntity<byte[]> pedir(boolean comoTecnico, HttpMethod metodo, String ruta,
                                 Object cuerpo, Object... variables) {
        RestClient seleccionado = comoTecnico ? tecnico : operador;
        var peticion = seleccionado.method(metodo).uri(ruta, variables);
        if (cuerpo != null) peticion.contentType(MediaType.APPLICATION_JSON).body(cuerpo);
        try {
            return peticion.exchange((req, res) -> {
                int status = res.getStatusCode().value();
                // 401/403 del servidor interno revelan un problema de credenciales técnicas.
                if (status == 401 || status == 403) return error(502, "El servicio interno rechazó las credenciales");
                if (status >= 500) return error(502, "El servicio interno no pudo completar la operación");
                return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON)
                    .body(res.getBody().readAllBytes());
            });
        } catch (ResourceAccessException e) {
            return error(502, "No se pudo conectar con el servidor de incidencias");
        }
    }

    private ResponseEntity<byte[]> error(int estado, String msg) {
        String json = "{\"result\":\"error\",\"msg\":\"" + msg + "\"}";
        return ResponseEntity.status(estado).contentType(MediaType.APPLICATION_JSON)
            .body(json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
