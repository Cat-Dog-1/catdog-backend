package cl.duoc.catdog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos de una categoría")
public record CategoriaRequest(
        @Schema(example = "Snacks") @NotBlank(message = "El nombre de la categoría es obligatorio")
        @Size(max = 50, message = "El nombre admite máximo 50 caracteres") String nombre,
        @Schema(example = "Premios y golosinas") @Size(max = 255) String descripcion) {
}
