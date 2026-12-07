package pe.gtics.puzzle;

import java.net.URI;
import java.util.List;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(value = "/api/partidas", produces = "application/json")
class PuzzleApi {
    private final ServicioPuzzle servicio;

    PuzzleApi(ServicioPuzzle servicio) {
        this.servicio = servicio;
    }

    record Inicio(@NotNull @Min(3) @Max(5) Integer lado) {}
    record Movimiento(@NotNull @PositiveOrZero Integer origen,
                      @NotNull @PositiveOrZero Long version) {}
    record ErrorApi(String result, String msg) {}

    @PostMapping(consumes = "application/json")
    ResponseEntity<ServicioPuzzle.Vista> iniciar(@Valid @RequestBody Inicio datos, HttpSession sesion) {
        ServicioPuzzle.Vista nueva = servicio.crear(sesion.getId(), datos.lado());
        return ResponseEntity.created(URI.create("/api/partidas/" + nueva.id())).body(nueva);
    }

    @GetMapping("/{id}")
    ServicioPuzzle.Vista estado(@PathVariable Long id, HttpSession sesion) {
        return servicio.obtener(id, sesion.getId());
    }

    @PostMapping(value = "/{id}/movimientos", consumes = "application/json")
    ServicioPuzzle.Vista mover(@PathVariable Long id, @Valid @RequestBody Movimiento datos,
                              HttpSession sesion) {
        return servicio.mover(id, sesion.getId(), datos.origen(), datos.version());
    }

    @GetMapping("/{id}/historial")
    List<ServicioPuzzle.Evento> historial(@PathVariable Long id, HttpSession sesion) {
        return servicio.historial(id, sesion.getId());
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ErrorApi> problema(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(new ErrorApi("error", e.getReason()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ResponseEntity<ErrorApi> entradaInvalida() {
        return ResponseEntity.badRequest().body(new ErrorApi("error", "parámetros incorrectos"));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ErrorApi> versionAntigua() {
        return ResponseEntity.status(409).body(new ErrorApi("error", "Tablero desactualizado"));
    }
}
