package cl.duoc.catdog.service;

import cl.duoc.catdog.dto.AuthResponse;
import cl.duoc.catdog.dto.LoginRequest;
import cl.duoc.catdog.dto.RegistroRequest;
import cl.duoc.catdog.dto.SesionUsuario;
import cl.duoc.catdog.dto.UsuarioResponse;
import cl.duoc.catdog.dto.Validaciones;
import cl.duoc.catdog.exception.ConflictoException;
import cl.duoc.catdog.exception.RecursoNoEncontradoException;
import cl.duoc.catdog.exception.ReglaNegocioException;
import cl.duoc.catdog.model.Rol;
import cl.duoc.catdog.model.Usuario;
import cl.duoc.catdog.repository.UsuarioRepository;
import cl.duoc.catdog.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registro, inicio de sesión y renovación de tokens. */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** Crea una cuenta de Cliente. El RUN y el correo no se pueden repetir. */
    @Transactional
    public UsuarioResponse registrar(RegistroRequest datos) {
        String run = datos.run().trim().toUpperCase();
        String correo = datos.correo().trim().toLowerCase();
        if (!Validaciones.runValido(run)) {
            throw new ReglaNegocioException("El RUN no es válido (revisa el dígito verificador)");
        }
        if (usuarioRepository.existsByRun(run)) {
            throw new ConflictoException("Ya existe un usuario con ese RUN");
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("Ya existe un usuario con ese correo");
        }

        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellidos(datos.apellidos().trim());
        usuario.setCorreo(correo);
        usuario.setClave(passwordEncoder.encode(datos.clave()));
        usuario.setTelefono(vacioANulo(datos.telefono()));
        usuario.setRegion(vacioANulo(datos.region()));
        usuario.setComuna(vacioANulo(datos.comuna()));
        usuario.setDireccion(vacioANulo(datos.direccion()));
        usuario.setRol(Rol.CLIENTE); // el registro público nunca crea administradores
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    /** Revisa correo y contraseña; si están bien entrega el token de acceso y el de renovación. */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest datos) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(datos.correo().trim())
                .filter(u -> passwordEncoder.matches(datos.clave(), u.getClave()))
                .orElseThrow(() -> new BadCredentialsException("Correo o contraseña incorrectos"));
        return crearRespuesta(usuario);
    }

    /**
     * Renueva la sesión: recibe el refresh token, lo valida y entrega tokens nuevos
     * (el refresh también se renueva: "rotación de tokens").
     */
    @Transactional(readOnly = true)
    public AuthResponse refrescar(String refreshToken) {
        try {
            Claims claims = jwtService.validar(refreshToken, JwtService.TIPO_REFRESH);
            Usuario usuario = usuarioRepository.findById(jwtService.obtenerIdUsuario(claims))
                    .orElseThrow(() -> new BadCredentialsException("El usuario ya no existe"));
            return crearRespuesta(usuario);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BadCredentialsException("La sesión expiró, vuelve a iniciar sesión");
        }
    }

    @Transactional(readOnly = true)
    public SesionUsuario datosSesion(Long idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .map(SesionUsuario::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    private AuthResponse crearRespuesta(Usuario usuario) {
        return new AuthResponse(
                jwtService.generarTokenAcceso(usuario),
                jwtService.generarTokenRefresh(usuario),
                jwtService.getExpiracionAccesoSegundos(),
                SesionUsuario.desde(usuario));
    }

    static String vacioANulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
