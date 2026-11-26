package cl.duoc.catdog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MensajeRequest(
        @Schema(example = "Ana Pérez") @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite máximo 100 caracteres") String nombre,
        @Schema(example = "ana@gmail.com") @NotBlank(message = "El correo es obligatorio")
        @Pattern(regexp = Validaciones.REGEX_CORREO, message = Validaciones.MENSAJE_CORREO) String correo,
        @Schema(example = "¿Tienen despacho a Peñalolén?") @NotBlank(message = "El comentario es obligatorio")
        @Size(max = 500, message = "El comentario admite máximo 500 caracteres") String comentario) {
}
