package cl.duoc.catdog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Un producto del carrito: solo id y cantidad (el precio lo pone el backend). */
public record ItemCompraRequest(
        @Schema(example = "1") @NotNull(message = "Falta el id del producto") Long id,
        @Schema(example = "2") @NotNull(message = "Falta la cantidad")
        @Min(value = 1, message = "La cantidad debe ser mayor a 0") Integer cantidad) {
}
