package cl.duoc.catdog.config;

import cl.duoc.catdog.model.Categoria;
import cl.duoc.catdog.model.Producto;
import cl.duoc.catdog.model.Rol;
import cl.duoc.catdog.model.Usuario;
import cl.duoc.catdog.repository.CategoriaRepository;
import cl.duoc.catdog.repository.ProductoRepository;
import cl.duoc.catdog.repository.UsuarioRepository;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Datos iniciales: se cargan al arrancar solo si las tablas están vacías.
 * Así la tienda funciona apenas se levanta el backend por primera vez.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(CategoriaRepository categoriaRepository, ProductoRepository productoRepository,
                      UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categoriaRepository.count() == 0) {
            categoriaRepository.save(new Categoria("Alimento", "Alimento seco y húmedo para perros y gatos"));
            categoriaRepository.save(new Categoria("Juguetes", "Juguetes para jugar y morder"));
            categoriaRepository.save(new Categoria("Accesorios", "Correas, camas, rascadores y más"));
            categoriaRepository.save(new Categoria("Higiene", "Shampoo, arena y cuidado"));
            log.info("Categorías iniciales creadas");
        }

        if (productoRepository.count() == 0) {
            Map<String, Categoria> cat = Map.of(
                    "Alimento", categoriaRepository.findByNombreIgnoreCase("Alimento").orElseThrow(),
                    "Juguetes", categoriaRepository.findByNombreIgnoreCase("Juguetes").orElseThrow(),
                    "Accesorios", categoriaRepository.findByNombreIgnoreCase("Accesorios").orElseThrow(),
                    "Higiene", categoriaRepository.findByNombreIgnoreCase("Higiene").orElseThrow());
            producto("P-001", "Alimento para Perro Adulto 15kg", "Alimento balanceado para perros adultos, rico en proteínas y vitaminas.", 24990, 30, 5, "img/perro_alimento.jpg", cat.get("Alimento"));
            producto("P-002", "Alimento para Gato 5kg", "Fórmula completa para gatos adultos, favorece un pelaje sano.", 15990, 20, 5, "img/leonardosalmon.2-1.jpg", cat.get("Alimento"));
            producto("P-003", "Pelota de Goma Resistente", "Juguete resistente para perros, ideal para juegos de buscar y morder.", 4990, 50, 10, "img/pelota.jpg", cat.get("Juguetes"));
            producto("P-004", "Correa Ajustable 1.5m", "Correa resistente y ajustable, cómoda para paseos largos.", 8990, 15, 3, "img/correa.jpg", cat.get("Accesorios"));
            producto("P-005", "Cama Acolchada para Mascotas", "Cama suave y lavable, disponible para perros y gatos de distintos tamaños.", 19990, 10, 2, "img/cama.jpg", cat.get("Accesorios"));
            producto("P-006", "Shampoo Antipulgas 500ml", "Shampoo especial que elimina pulgas y garrapatas sin dañar la piel.", 6990, 25, 5, "img/shampoo.jpg", cat.get("Higiene"));
            producto("P-007", "Rascador para Gatos", "Rascador de sisal con plataforma, ideal para el afilado de uñas.", 22990, 8, 2, "img/rascador.jpg", cat.get("Accesorios"));
            producto("P-008", "Arena Sanitaria 10kg", "Arena aglomerante de alta absorción y control de olores.", 9990, 40, 8, "img/arena.jpg", cat.get("Higiene"));
            log.info("Productos iniciales creados");
        }

        // Usuarios de prueba (uno por rol)
        usuario("111111111", "Admin", "CatDog", "admin@duoc.cl", "admin123", Rol.ADMINISTRADOR);
        usuario("222222222", "Vera", "Vendedora", "vendedor@duoc.cl", "vende123", Rol.VENDEDOR);
        usuario("190110222", "Carla", "Cliente", "cliente@gmail.com", "cliente123", Rol.CLIENTE);
    }

    private void producto(String codigo, String nombre, String descripcion, int precio, int stock,
                          int stockCritico, String imagen, Categoria categoria) {
        Producto p = new Producto();
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setPrecio(precio);
        p.setStock(stock);
        p.setStockCritico(stockCritico);
        p.setImagen(imagen);
        p.setCategoria(categoria);
        productoRepository.save(p);
    }

    private void usuario(String run, String nombre, String apellidos, String correo, String clave, Rol rol) {
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            return;
        }
        Usuario u = new Usuario();
        u.setRun(run);
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setCorreo(correo);
        u.setClave(passwordEncoder.encode(clave));
        u.setRol(rol);
        u.setRegion("Región Metropolitana de Santiago");
        u.setComuna("Santiago");
        u.setDireccion("Av. Principal 123");
        usuarioRepository.save(u);
        log.info("Usuario de prueba creado: {} ({})", correo, rol.getEtiqueta());
    }
}
