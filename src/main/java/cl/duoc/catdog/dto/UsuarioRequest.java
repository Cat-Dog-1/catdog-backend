package cl.duoc.catdog.dto;

import cl.duoc.catdog.model.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos que envía el administrador para crear o editar un usuario. */
@Schema(description = "Usuario creado o editado por el administrador")
public record UsuarioRequest(
        @Schema(example = "156782343")
        @NotBlank(message = "El RUN es obligatorio")
        @Pattern(regexp = "^[0-9]{7,8}[0-9Kk]$", message = "El RUN debe ir sin puntos ni guion (ej: 19011022K)")
        String run,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre admite máximo 50 caracteres") String nombre,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Los apellidos admiten máximo 100 caracteres") String apellidos,

        @NotBlank(message = "El correo es obligatorio")
        @Size(max = 100, message = "El correo admite máximo 100 caracteres")
        @Pattern(regexp = Validaciones.REGEX_CORREO, message = Validaciones.MENSAJE_CORREO)
        String correo,

        @Schema(description = "Obligatoria al crear. Al editar, si viene vacía se mantiene la actual.")
        @Size(max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres")
        String clave,

        @Size(max = 20) String telefono,

        @Schema(example = "Vendedor", allowableValues = {"Administrador", "Vendedor", "Cliente"})
        @NotNull(message = "El tipo de usuario es obligatorio")
        Rol tipo,

        @Size(max = 100) String region,
        @Size(max = 100) String comuna,
        @Size(max = 300, message = "La dirección admite máximo 300 caracteres") String direccion) {
}
