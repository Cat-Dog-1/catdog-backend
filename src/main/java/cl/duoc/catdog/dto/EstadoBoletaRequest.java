package cl.duoc.catdog.dto;

import cl.duoc.catdog.model.EstadoBoleta;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record EstadoBoletaRequest(
        @Schema(example = "ENVIADA") @NotNull(message = "El estado es obligatorio") EstadoBoleta estado) {
}
