package cl.duoc.catdog.dto;

import cl.duoc.catdog.model.Producto;

public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Integer precio,
        Integer stock,
        Integer stockCritico,
        boolean enStockCritico,
        String imagen,
        Long categoriaId,
        String categoria) {

    public static ProductoResponse desde(Producto p) {
        return new ProductoResponse(p.getId(), p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getPrecio(),
                p.getStock(), p.getStockCritico(), p.isEnStockCritico(), p.getImagen(),
                p.getCategoria().getId(), p.getCategoria().getNombre());
    }
}
