package cl.duoc.catdog.service;

import cl.duoc.catdog.dto.BoletaRequest;
import cl.duoc.catdog.dto.BoletaResponse;
import cl.duoc.catdog.dto.ItemCompraRequest;
import cl.duoc.catdog.exception.RecursoNoEncontradoException;
import cl.duoc.catdog.exception.ReglaNegocioException;
import cl.duoc.catdog.model.Boleta;
import cl.duoc.catdog.model.DetalleBoleta;
import cl.duoc.catdog.model.EstadoBoleta;
import cl.duoc.catdog.model.Producto;
import cl.duoc.catdog.model.Rol;
import cl.duoc.catdog.model.Usuario;
import cl.duoc.catdog.repository.BoletaRepository;
import cl.duoc.catdog.repository.ProductoRepository;
import cl.duoc.catdog.repository.UsuarioRepository;
import cl.duoc.catdog.security.UsuarioAutenticado;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Compras (boletas): la lógica de negocio más importante de la tienda. */
@Service
public class BoletaService {

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public BoletaService(BoletaRepository boletaRepository, ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository) {
        this.boletaRepository = boletaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Registra una compra. Reglas:
     * 1. El navegador solo envía id y cantidad; el PRECIO se lee de la base de datos.
     * 2. Se revisa el stock de cada producto y se descuenta.
     * 3. Todo ocurre en UNA transacción: si un producto falla, no se guarda nada (rollback).
     * 4. Cada fila de producto se bloquea mientras dura la compra, así dos compras
     *    simultáneas no pueden vender el mismo stock.
     */
    @Transactional
    public BoletaResponse crear(Long idUsuario, BoletaRequest datos) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        // Si el mismo producto viene dos veces, se suman las cantidades
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (ItemCompraRequest item : datos.items()) {
            cantidades.merge(item.id(), item.cantidad(), Integer::sum);
        }

        Boleta boleta = new Boleta();
        boleta.setUsuario(usuario);
        boleta.setEstado(EstadoBoleta.PAGADA);
        int total = 0;

        for (Map.Entry<Long, Integer> entrada : cantidades.entrySet()) {
            Producto producto = productoRepository.findByIdParaActualizar(entrada.getKey())
                    .orElseThrow(() -> new ReglaNegocioException("Un producto del carrito ya no existe"));
            int cantidad = entrada.getValue();
            if (producto.getStock() < cantidad) {
                throw new ReglaNegocioException("No hay stock suficiente de \"" + producto.getNombre()
                        + "\" (quedan " + producto.getStock() + ")");
            }
            producto.setStock(producto.getStock() - cantidad);

            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProducto(producto);
            detalle.setNombreProducto(producto.getNombre());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setCantidad(cantidad);
            detalle.setSubtotal(producto.getPrecio() * cantidad);
            boleta.agregarDetalle(detalle);
            total += detalle.getSubtotal();
        }

        boleta.setTotal(total);
        return BoletaResponse.desde(boletaRepository.save(boleta));
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> misBoletas(Long idUsuario) {
        return boletaRepository.findByUsuarioIdOrderByIdDesc(idUsuario).stream().map(BoletaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listar() {
        return boletaRepository.findAllByOrderByIdDesc().stream().map(BoletaResponse::desde).toList();
    }

    /** Administrador y Vendedor ven cualquier boleta; un Cliente solo las suyas. */
    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id, UsuarioAutenticado solicitante) {
        Boleta boleta = buscar(id);
        boolean esPersonal = solicitante.rol() == Rol.ADMINISTRADOR || solicitante.rol() == Rol.VENDEDOR;
        if (!esPersonal && !boleta.getUsuario().getId().equals(solicitante.id())) {
            throw new AccessDeniedException("No puedes ver boletas de otros usuarios");
        }
        return BoletaResponse.desde(boleta);
    }

    /** Cambia el estado. Si se ANULA, el stock vendido vuelve a los productos. */
    @Transactional
    public BoletaResponse cambiarEstado(Long id, EstadoBoleta nuevoEstado) {
        Boleta boleta = buscar(id);
        if (boleta.getEstado() == EstadoBoleta.ANULADA) {
            throw new ReglaNegocioException("La boleta ya está anulada y no se puede modificar");
        }
        if (nuevoEstado == EstadoBoleta.ANULADA) {
            for (DetalleBoleta detalle : boleta.getDetalles()) {
                Producto producto = detalle.getProducto();
                if (producto != null) {
                    producto.setStock(producto.getStock() + detalle.getCantidad());
                }
            }
        }
        boleta.setEstado(nuevoEstado);
        return BoletaResponse.desde(boleta);
    }

    private Boleta buscar(Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Boleta no encontrada"));
    }
}
