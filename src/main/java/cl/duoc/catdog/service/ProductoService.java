package cl.duoc.catdog.service;

import cl.duoc.catdog.dto.ProductoRequest;
import cl.duoc.catdog.dto.ProductoResponse;
import cl.duoc.catdog.exception.ConflictoException;
import cl.duoc.catdog.exception.RecursoNoEncontradoException;
import cl.duoc.catdog.exception.ReglaNegocioException;
import cl.duoc.catdog.model.Producto;
import cl.duoc.catdog.repository.DetalleBoletaRepository;
import cl.duoc.catdog.repository.ProductoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final DetalleBoletaRepository detalleBoletaRepository;
    private final CategoriaService categoriaService;

    public ProductoService(ProductoRepository productoRepository, DetalleBoletaRepository detalleBoletaRepository,
                           CategoriaService categoriaService) {
        this.productoRepository = productoRepository;
        this.detalleBoletaRepository = detalleBoletaRepository;
        this.categoriaService = categoriaService;
    }

    /** Lista todos los productos o, si viene categoriaId, solo los de esa categoría. */
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Long categoriaId) {
        List<Producto> productos = categoriaId == null
                ? productoRepository.findAllByOrderByIdAsc()
                : productoRepository.findByCategoriaIdOrderByIdAsc(categoriaId);
        return productos.stream().map(ProductoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(buscar(id));
    }

    /** Productos cuyo stock llegó al stock crítico (para reponer). */
    @Transactional(readOnly = true)
    public List<ProductoResponse> enStockCritico() {
        return productoRepository.findEnStockCritico().stream().map(ProductoResponse::desde).toList();
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest datos) {
        String codigo = datos.codigo().trim().toUpperCase();
        if (productoRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new ConflictoException("Ya existe un producto con ese código");
        }
        Producto producto = new Producto();
        copiarDatos(producto, datos, codigo);
        return ProductoResponse.desde(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest datos) {
        Producto producto = buscar(id);
        String codigo = datos.codigo().trim().toUpperCase();
        if (productoRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new ConflictoException("Ya existe un producto con ese código");
        }
        copiarDatos(producto, datos, codigo);
        return ProductoResponse.desde(productoRepository.save(producto));
    }

    /**
     * Regla: un producto que ya se vendió no se elimina (las boletas lo referencian).
     * En ese caso se recomienda dejar su stock en 0.
     */
    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscar(id);
        if (detalleBoletaRepository.existsByProductoId(id)) {
            throw new ReglaNegocioException(
                    "No se puede eliminar: el producto tiene ventas registradas. Deja su stock en 0.");
        }
        productoRepository.delete(producto);
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }

    private void copiarDatos(Producto producto, ProductoRequest datos, String codigo) {
        producto.setCodigo(codigo);
        producto.setNombre(datos.nombre().trim());
        producto.setDescripcion(AuthService.vacioANulo(datos.descripcion()));
        producto.setPrecio(datos.precio());
        producto.setStock(datos.stock());
        producto.setStockCritico(datos.stockCritico() == null ? 0 : datos.stockCritico());
        producto.setImagen(AuthService.vacioANulo(datos.imagen()));
        producto.setCategoria(categoriaService.buscar(datos.categoriaId()));
    }
}
