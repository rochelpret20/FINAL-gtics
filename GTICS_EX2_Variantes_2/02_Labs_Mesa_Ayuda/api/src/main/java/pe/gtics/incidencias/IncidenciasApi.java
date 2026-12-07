package pe.gtics.incidencias;

import jakarta.validation.Valid;
import java.net.URI;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import static pe.gtics.incidencias.Datos.*;

@RestController
@RequestMapping(value = "/api/incidencias", produces = "application/json")
class IncidenciasApi {
    private final Servicio servicio;
    IncidenciasApi(Servicio servicio) { this.servicio = servicio; }

    @GetMapping List<Incidencia> listar(@RequestParam(required = false) Estado estado) {
        return servicio.listar(estado);
    }

    @GetMapping("/{codigo}") Incidencia ver(@PathVariable String codigo) {
        return servicio.ver(codigo);
    }

    @GetMapping("/{codigo}/historial") List<Evento> historial(@PathVariable String codigo) {
        return servicio.historial(codigo);
    }

    @PostMapping(consumes = "application/json")
    ResponseEntity<Incidencia> crear(@Valid @RequestBody Alta datos, Principal usuario) {
        Incidencia nueva = servicio.crear(datos, usuario.getName());
        return ResponseEntity.created(URI.create("/api/incidencias/" + nueva.codigo())).body(nueva);
    }

    @PatchMapping(value = "/{codigo}/estado", consumes = "application/json")
    Incidencia cambiar(@PathVariable String codigo, @Valid @RequestBody Cambio datos, Principal usuario) {
        return servicio.cambiar(codigo, datos, usuario.getName());
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ErrorApi> dominio(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(new ErrorApi("error", e.getReason()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
                       MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErrorApi> entrada() {
        return ResponseEntity.badRequest().body(new ErrorApi("error", "parámetros incorrectos"));
    }
}
