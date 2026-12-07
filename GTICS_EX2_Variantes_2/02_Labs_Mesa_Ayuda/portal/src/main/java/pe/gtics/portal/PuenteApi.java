package pe.gtics.portal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpMethod.*;

@RestController
@RequestMapping(value = "/panel/incidencias", produces = "application/json")
class PuenteApi {
    private static final String BASE = "/api/incidencias";
    private final ClienteApi cliente;

    PuenteApi(ClienteApi cliente) { this.cliente = cliente; }

    record Alta(@NotBlank @Pattern(regexp = "[A-Z0-9]{4,12}") String codigo,
        @NotBlank @Size(max = 100) String titulo, @NotBlank @Size(max = 500) String descripcion) {}
    record AltaInterna(String codigo, String titulo, String descripcion, String reportadoPor) {}
    record Cambio(@NotBlank @Pattern(regexp = "ABIERTA|EN_ATENCION|RESUELTA") String estado,
                  @NotNull @PositiveOrZero Integer version) {}
    record Fallo(String result, String msg) {}

    @GetMapping
    ResponseEntity<byte[]> listar(@RequestParam(defaultValue = "") String estado, Authentication a) {
        if (estado.isBlank()) return cliente.pedir(Panel.tecnico(a), GET, BASE, null);
        return cliente.pedir(Panel.tecnico(a), GET, BASE + "?estado={estado}", null, estado);
    }

    @GetMapping("/{codigo}")
    ResponseEntity<byte[]> ver(@PathVariable String codigo, Authentication a) {
        return cliente.pedir(Panel.tecnico(a), GET, BASE + "/{codigo}", null, codigo);
    }

    @GetMapping("/{codigo}/historial")
    ResponseEntity<byte[]> historial(@PathVariable String codigo, Authentication a) {
        return cliente.pedir(Panel.tecnico(a), GET, BASE + "/{codigo}/historial", null, codigo);
    }

    @PostMapping(consumes = "application/json")
    ResponseEntity<byte[]> crear(@Valid @RequestBody Alta form, Authentication a) {
        AltaInterna datos = new AltaInterna(form.codigo(), form.titulo(), form.descripcion(), a.getName());
        ResponseEntity<byte[]> creada = cliente.pedir(Panel.tecnico(a), POST, BASE, datos);
        if (creada.getStatusCode().value() != 201) return creada;
        return ResponseEntity.created(URI.create("/panel/incidencias/" + form.codigo()))
            .contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(creada.getBody());
    }

    @PatchMapping(value = "/{codigo}/estado", consumes = "application/json")
    ResponseEntity<byte[]> cambiar(@PathVariable String codigo, @Valid @RequestBody Cambio datos,
                                   Authentication a) {
        return cliente.pedir(Panel.tecnico(a), PATCH, BASE + "/{codigo}/estado", datos, codigo);
    }

    @ExceptionHandler({org.springframework.web.bind.MethodArgumentNotValidException.class,
        org.springframework.http.converter.HttpMessageNotReadableException.class})
    ResponseEntity<Fallo> entrada() {
        return ResponseEntity.badRequest().body(new Fallo("error", "parámetros incorrectos"));
    }
}
