package gtics;

import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestController
@RequestMapping("/api/orders")
public class Orders {

    private final Games games;

    Orders(Games games) {
        this.games = games;
    }

    record Input(String nombre, String descripcion, Double precio, String image,
                 Integer idgenero, Integer idplataforma, Integer ideditora,
                 Integer iddistribuidora) {

        boolean completo() {
            return nombre != null && descripcion != null && precio != null && image != null
                && idgenero != null && idplataforma != null && ideditora != null
                && iddistribuidora != null;
        }
    }

    // La vista de lectura no declara IDs y devuelve los nombres de los catálogos.
    record View(String nombre, String descripcion, Double precio, String image,
                String genero, String plataforma, String editora, String distribuidora) {}

    @GetMapping
    Map<String, Object> listar() {
        return ok(games.listar());
    }

    @GetMapping("/game")
    Map<String, Object> obtener(@RequestParam(name = "id", required = false) Integer id) {
        if (id == null) {
            throw new BadInput();
        }
        return ok(games.obtener(id).orElseThrow(BadInput::new));
    }

    @PostMapping(consumes = "application/json")
    ResponseEntity<Map<String, Object>> crear(@RequestBody Input input) {
        if (!input.completo()) {
            throw new BadInput();
        }
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ok(Map.of("new_id", games.crear(input))));
    }

    @PutMapping(value = {"", "/{id}"}, consumes = "application/json")
    Map<String, Object> actualizar(@PathVariable(name = "id", required = false) Integer id,
                                   @RequestBody Input input) {
        if (id == null || !input.completo() || !games.actualizar(id, input)) {
            throw new BadInput();
        }
        return ok(Map.of("updated_id", id));
    }

    private Map<String, Object> ok(Object data) {
        return Map.of("result", "success", "data", data);
    }

    static class BadInput extends RuntimeException {}

    @ExceptionHandler({BadInput.class, HttpMessageNotReadableException.class,
                       MethodArgumentTypeMismatchException.class,
                       DataIntegrityViolationException.class})
    ResponseEntity<Map<String, String>> parametrosIncorrectos() {
        return ResponseEntity.badRequest()
            .body(Map.of("result", "error", "msg", "parámetros incorrectos"));
    }
}
