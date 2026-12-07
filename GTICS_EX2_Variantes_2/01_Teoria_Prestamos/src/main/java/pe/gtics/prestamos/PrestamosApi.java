package pe.gtics.prestamos;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import static pe.gtics.prestamos.Datos.*;

@RestController
@RequestMapping(value = "/api", produces = "application/json")
class PrestamosApi {
    private final ServicioPrestamos servicio;
    PrestamosApi(ServicioPrestamos servicio) { this.servicio = servicio; }

    @GetMapping("/csrf")
    Token token(CsrfToken t) { return new Token(t.getHeaderName(), t.getToken()); }

    @GetMapping("/equipos")
    Respuesta<List<Inventario>> equipos() { return correcto(servicio.inventario()); }

    @GetMapping("/prestamos")
    Respuesta<List<Vista>> listar(@RequestParam(defaultValue = "") String estado) {
        return correcto(servicio.listar(estado));
    }

    @GetMapping("/prestamos/{codigo}")
    Respuesta<Vista> ver(@PathVariable String codigo) { return correcto(servicio.detalle(codigo)); }

    @PostMapping(value = "/prestamos", consumes = "application/json")
    ResponseEntity<Respuesta<Vista>> crear(@Valid @RequestBody Alta datos) {
        Vista prestamo = servicio.prestar(datos);
        return ResponseEntity.created(URI.create("/api/prestamos/" + prestamo.codigo()))
            .body(correcto(prestamo));
    }

    @PutMapping(value = "/prestamos/{codigo}", consumes = "application/json")
    Respuesta<Vista> editar(@PathVariable String codigo, @Valid @RequestBody Edicion datos) {
        return correcto(servicio.editar(codigo, datos));
    }

    @PostMapping("/prestamos/{codigo}/devolucion")
    Respuesta<Vista> devolver(@PathVariable String codigo) {
        return correcto(servicio.devolver(codigo));
    }

    private <T> Respuesta<T> correcto(T data) { return new Respuesta<>("success", data); }

    @ExceptionHandler(ProblemaPrestamo.class)
    ResponseEntity<Fallo> problema(ProblemaPrestamo e) {
        return ResponseEntity.status(e.estado).body(new Fallo("error", e.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ResponseEntity<Fallo> valido() {
        return ResponseEntity.badRequest().body(new Fallo("error", "parámetros incorrectos"));
    }
}
