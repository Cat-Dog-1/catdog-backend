package cl.duoc.catdog.security;

import cl.duoc.catdog.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Se ejecuta en cada petición: si trae "Authorization: Bearer <token>",
 * valida el token y deja registrado quién es el usuario y su rol.
 * El rol se vuelve a leer desde la base de datos, así un cambio de rol
 * o un usuario eliminado se aplican de inmediato.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    public static final String ATRIBUTO_ERROR = "catdog.errorToken";

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthFilter(JwtService jwtService, UsuarioRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String cabecera = request.getHeader("Authorization");

        if (cabecera != null && cabecera.startsWith("Bearer ")) {
            String token = cabecera.substring(7);
            try {
                Claims claims = jwtService.validar(token, JwtService.TIPO_ACCESO);
                Long id = jwtService.obtenerIdUsuario(claims);
                usuarioRepository.findById(id).ifPresentOrElse(usuario -> {
                    UsuarioAutenticado principal =
                            new UsuarioAutenticado(usuario.getId(), usuario.getCorreo(), usuario.getRol());
                    var autoridades = List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
                    var autenticacion = new UsernamePasswordAuthenticationToken(principal, null, autoridades);
                    SecurityContextHolder.getContext().setAuthentication(autenticacion);
                }, () -> request.setAttribute(ATRIBUTO_ERROR, "El usuario del token ya no existe"));
            } catch (JwtException | IllegalArgumentException ex) {
                request.setAttribute(ATRIBUTO_ERROR, "Token inválido o expirado");
            }
        }
        chain.doFilter(request, response);
    }
}
