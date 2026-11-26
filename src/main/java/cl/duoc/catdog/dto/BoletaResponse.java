package cl.duoc.catdog.dto;

import cl.duoc.catdog.model.Boleta;
import cl.duoc.catdog.model.EstadoBoleta;
import java.time.LocalDateTime;
import java.util.List;

public record BoletaResponse(
        Long id,
        LocalDateTime fecha,
        EstadoBoleta estado,
        Integer total,
        Long clienteId,
        String cliente,
        String correo,
        List<DetalleBoletaResponse> items) {

    /** Debe llamarse dentro de una transacción (lee usuario y detalles). */
    public static BoletaResponse desde(Boleta b) {
        return new BoletaResponse(b.getId(), b.getFecha(), b.getEstado(), b.getTotal(),
                b.getUsuario().getId(), b.getUsuario().getNombreCompleto(), b.getUsuario().getCorreo(),
                b.getDetalles().stream().map(DetalleBoletaResponse::desde).toList());
    }
}
