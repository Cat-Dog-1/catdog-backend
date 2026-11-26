package cl.duoc.catdog.service;

import cl.duoc.catdog.dto.UsuarioRequest;
import cl.duoc.catdog.dto.UsuarioResponse;
import cl.duoc.catdog.dto.Validaciones;
import cl.duoc.catdog.exception.ConflictoException;
import cl.duoc.catdog.exception.RecursoNoEncontradoException;
import cl.duoc.catdog.exception.ReglaNegocioException;
import cl.duoc.catdog.model.Rol;
import cl.duoc.catdog.model.Usuario;
import cl.duoc.catdog.repository.BoletaRepository;
import cl.duoc.catdog.repository.UsuarioRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CRUD de usuarios (solo Administrador). */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BoletaRepository boletaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, BoletaRepository boletaRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.boletaRepository = boletaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll(Sort.by("id")).stream().map(UsuarioResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest datos) {
        if (datos.clave() == null || datos.clave().length() < 4) {
            throw new ReglaNegocioException("La contraseña debe tener entre 4 y 10 caracteres");
        }
        Usuario usuario = new Usuario();
        copiarDatos(usuario, datos, null);
        usuario.setClave(passwordEncoder.encode(datos.clave()));
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    /** Edita un usuario. La contraseña solo cambia si se envía una nueva. */
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest datos, Long idSolicitante) {
        Usuario usuario = buscar(id);
        if (id.equals(idSolicitante) && datos.tipo() != Rol.ADMINISTRADOR) {
            throw new ReglaNegocioException("No puedes quitarte a ti mismo el rol de Administrador");
        }
        copiarDatos(usuario, datos, id);
        if (datos.clave() != null && !datos.clave().isBlank()) {
            if (datos.clave().length() < 4) {
                throw new ReglaNegocioException("La contraseña debe tener entre 4 y 10 caracteres");
            }
            usuario.setClave(passwordEncoder.encode(datos.clave()));
        }
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(Long id, Long idSolicitante) {
        Usuario usuario = buscar(id);
        if (usuario.getId().equals(idSolicitante)) {
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta");
        }
        if (boletaRepository.existsByUsuarioId(id)) {
            throw new ReglaNegocioException("No se puede eliminar: el usuario tiene compras registradas");
        }
        usuarioRepository.delete(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    /** Valida RUN y correo únicos y copia los datos del formulario a la entidad. */
    private void copiarDatos(Usuario usuario, UsuarioRequest datos, Long idActual) {
        String run = datos.run().trim().toUpperCase();
        String correo = datos.correo().trim().toLowerCase();
        if (!Validaciones.runValido(run)) {
            throw new ReglaNegocioException("El RUN no es válido (revisa el dígito verificador)");
        }
        boolean runRepetido = idActual == null
                ? usuarioRepository.existsByRun(run)
                : usuarioRepository.existsByRunAndIdNot(run, idActual);
        if (runRepetido) {
            throw new ConflictoException("Ya existe un usuario con ese RUN");
        }
        boolean correoRepetido = idActual == null
                ? usuarioRepository.existsByCorreoIgnoreCase(correo)
                : usuarioRepository.existsByCorreoIgnoreCaseAndIdNot(correo, idActual);
        if (correoRepetido) {
            throw new ConflictoException("Ya existe un usuario con ese correo");
        }
        usuario.setRun(run);
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellidos(datos.apellidos().trim());
        usuario.setCorreo(correo);
        usuario.setTelefono(AuthService.vacioANulo(datos.telefono()));
        usuario.setRegion(AuthService.vacioANulo(datos.region()));
        usuario.setComuna(AuthService.vacioANulo(datos.comuna()));
        usuario.setDireccion(AuthService.vacioANulo(datos.direccion()));
        usuario.setRol(datos.tipo());
    }
}
