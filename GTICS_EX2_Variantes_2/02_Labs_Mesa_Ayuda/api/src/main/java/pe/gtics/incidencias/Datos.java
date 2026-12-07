package pe.gtics.incidencias;

import jakarta.validation.constraints.*;

final class Datos {
    private Datos() {}

    enum Estado { ABIERTA, EN_ATENCION, RESUELTA }

    record Alta(
        @NotBlank @Pattern(regexp = "[A-Z0-9]{4,12}") String codigo,
        @NotBlank @Size(max = 100) String titulo,
        @NotBlank @Size(max = 500) String descripcion,
        @NotBlank @Size(max = 60) String reportadoPor
    ) {}

    record Cambio(@NotNull Estado estado, @NotNull @PositiveOrZero Integer version) {}

    record Incidencia(String codigo, String titulo, String descripcion, String reportadoPor,
                      Estado estado, int version) {}
    record Evento(String accion, Estado estado, String actor) {}
    record ErrorApi(String result, String msg) {}
}
