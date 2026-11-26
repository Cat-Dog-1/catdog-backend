package cl.duoc.catdog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Datos para iniciar sesión")
public record LoginRequest(
        @Schema(example = "admin@duoc.cl") @NotBlank(message = "El correo es obligatorio") String correo,
        @Schema(example = "admin123") @NotBlank(message = "La contraseña es obligatoria") String clave) {
}
