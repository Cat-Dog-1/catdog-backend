package cl.duoc.catdog.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/** Compra enviada por el carrito. */
public record BoletaRequest(@NotEmpty(message = "El carrito está vacío") List<@Valid ItemCompraRequest> items) {
}
