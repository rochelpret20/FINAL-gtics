package pe.gtics.mural;

import java.net.URI;
import java.security.Principal;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api", produces = "application/json")
class PostsApi {
    private final ServicioPosts servicio;

    PostsApi(ServicioPosts servicio) {
        this.servicio = servicio;
    }

    record Respuesta<T>(String result, T data) {}
    record ErrorApi(String result, String msg) {}
    record CsrfSalida(String header, String token) {}

    @GetMapping("/csrf")
    CsrfSalida csrf(CsrfToken token) {
        return new CsrfSalida(token.getHeaderName(), token.getToken());
    }

    @GetMapping("/posts")
    Respuesta<List<PostVista>> listar(@RequestParam(defaultValue = "") String titulo) {
        return exito(servicio.listar(titulo.strip()));
    }

    @GetMapping("/posts/detalle")
    Respuesta<PostVista> obtener(@RequestParam(required = false) String codigo) {
        return exito(servicio.obtener(codigo));
    }

    @PostMapping(value = "/posts", consumes = "application/json")
    ResponseEntity<Respuesta<PostVista>> crear(@Valid @RequestBody DatosPost datos,
                                                Principal usuario) {
        PostVista creado = servicio.crear(datos, usuario.getName());
        return ResponseEntity.created(URI.create("/api/posts/detalle?codigo=" + creado.codigo()))
            .body(exito(creado));
    }

    @PutMapping(value = "/posts/{codigo}", consumes = "application/json")
    Respuesta<PostVista> reemplazar(@PathVariable String codigo, @Valid @RequestBody DatosPost datos) {
        return exito(servicio.reemplazar(codigo, datos));
    }

    private <T> Respuesta<T> exito(T data) {
        return new Respuesta<>("success", data);
    }

    @ExceptionHandler(ProblemaPost.class)
    ResponseEntity<ErrorApi> problema(ProblemaPost e) {
        return ResponseEntity.status(e.estado).body(new ErrorApi("error", e.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ResponseEntity<ErrorApi> entradaInvalida() {
        return ResponseEntity.badRequest().body(new ErrorApi("error", "parámetros incorrectos"));
    }
}
