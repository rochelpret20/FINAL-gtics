package pe.gtics.mural;

import jakarta.validation.constraints.*;

public record DatosPost(
    @NotBlank @Pattern(regexp = "[A-Z0-9]{4,12}",
                       message = "Usa entre 4 y 12 letras mayúsculas o dígitos") String codigo,
    @NotBlank(message = "Indica el título") @Size(max = 100) String titulo,
    @NotBlank(message = "Indica el mensaje") @Size(max = 500) String mensaje,
    @NotNull(message = "Elige una categoría") @Positive Long categoriaId
) {}
