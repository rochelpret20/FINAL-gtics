package pe.gtics.prestamos;

import jakarta.validation.constraints.*;

public final class Datos {
    private Datos() {}

    public record Alta(
        @NotBlank @Pattern(regexp = "[A-Z0-9]{4,12}") String codigo,
        @NotBlank @Size(max = 80) String responsable,
        @NotBlank @Email @Size(max = 120) String correo,
        @NotBlank @Pattern(regexp = "[A-Z0-9]{4,12}") String equipoCodigo,
        @NotNull @Min(1) @Max(10) Integer cantidad
    ) {}

    public record Edicion(
        @NotBlank @Size(max = 80) String responsable,
        @NotBlank @Email @Size(max = 120) String correo
    ) {}

    public record Vista(String codigo, String responsable, String equipo, int cantidad, String estado) {}
    public record Inventario(String codigo, String nombre, int disponibles) {}
    public record Respuesta<T>(String result, T data) {}
    public record Fallo(String result, String msg) {}
    public record Token(String header, String token) {}
}
