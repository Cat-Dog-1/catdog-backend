package cl.duoc.catdog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Registro público: siempre crea un usuario con rol Cliente. */
@Schema(description = "Datos para crear una cuenta de cliente")
public record RegistroRequest(
        @Schema(example = "19011022K")
        @NotBlank(message = "El RUN es obligatorio")
        @Pattern(regexp = "^[0-9]{7,8}[0-9Kk]$", message = "El RUN debe ir sin puntos ni guion (ej: 19011022K)")
        String run,

        @Schema(example = "Ana") @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre admite máximo 50 caracteres") String nombre,

        @Schema(example = "Pérez Soto") @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Los apellidos admiten máximo 100 caracteres") String apellidos,

        @Schema(example = "ana@gmail.com")
        @NotBlank(message = "El correo es obligatorio")
        @Size(max = 100, message = "El correo admite máximo 100 caracteres")
        @Pattern(regexp = Validaciones.REGEX_CORREO, message = Validaciones.MENSAJE_CORREO)
        String correo,

        @Schema(example = "clave123")
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres")
        String clave,

        @Size(max = 20) String telefono,
        @Size(max = 100) String region,
        @Size(max = 100) String comuna,
        @Size(max = 300, message = "La dirección admite máximo 300 caracteres") String direccion) {
}
