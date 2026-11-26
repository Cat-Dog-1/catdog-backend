package cl.duoc.catdog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o editar un producto")
public record ProductoRequest(
        @Schema(example = "P-009") @NotBlank(message = "El código es obligatorio")
        @Size(min = 3, max = 20, message = "El código debe tener entre 3 y 20 caracteres") String codigo,

        @Schema(example = "Collar reflectante") @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite máximo 100 caracteres") String nombre,

        @Schema(example = "Collar ajustable con banda reflectante")
        @Size(max = 500, message = "La descripción admite máximo 500 caracteres") String descripcion,

        @Schema(example = "7990") @NotNull(message = "El precio es obligatorio")
        @Min(value = 0, message = "El precio no puede ser negativo") Integer precio,

        @Schema(example = "20") @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo") Integer stock,

        @Schema(example = "5") @Min(value = 0, message = "El stock crítico no puede ser negativo") Integer stockCritico,

        @Schema(example = "img/correa.jpg") @Size(max = 255) String imagen,

        @Schema(example = "3") @NotNull(message = "La categoría es obligatoria") Long categoriaId) {
}
