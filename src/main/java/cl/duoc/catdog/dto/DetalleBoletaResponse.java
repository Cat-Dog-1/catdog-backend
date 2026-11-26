package cl.duoc.catdog.dto;

import cl.duoc.catdog.model.DetalleBoleta;

public record DetalleBoletaResponse(Long productoId, String nombre, Integer precio, Integer cantidad, Integer subtotal) {

    public static DetalleBoletaResponse desde(DetalleBoleta d) {
        Long productoId = d.getProducto() != null ? d.getProducto().getId() : null;
        return new DetalleBoletaResponse(productoId, d.getNombreProducto(), d.getPrecioUnitario(),
                d.getCantidad(), d.getSubtotal());
    }
}
