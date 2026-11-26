package cl.duoc.catdog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cl.duoc.catdog.model.Rol;
import cl.duoc.catdog.model.Usuario;
import cl.duoc.catdog.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

/** Pruebas unitarias de la generación y verificación de tokens. */
class JwtServiceTest {

    private static final String SECRETO =
            "Y2F0ZG9nLXNlY3JldG8tZGUtcHJ1ZWJhcy0xMjM0NTY3ODkwLWNhdGRvZy1zZWNyZXRvLWRlLXBydWViYXM=";

    private final JwtService jwt = new JwtService(SECRETO, 60_000, 120_000);

    private Usuario usuario() {
        Usuario u = new Usuario();
        u.setId(7L);
        u.setCorreo("ana@gmail.com");
        u.setRol(Rol.VENDEDOR);
        return u;
    }

    @Test
    void elTokenDeAccesoLlevaIdCorreoYRol() {
        Claims claims = jwt.validar(jwt.generarTokenAcceso(usuario()), JwtService.TIPO_ACCESO);
        assertEquals("ana@gmail.com", claims.getSubject());
        assertEquals(7L, jwt.obtenerIdUsuario(claims));
        assertEquals("VENDEDOR", claims.get("rol", String.class));
    }

    @Test
    void elRefreshTokenNoSirveComoTokenDeAcceso() {
        String refresh = jwt.generarTokenRefresh(usuario());
        assertThrows(JwtException.class, () -> jwt.validar(refresh, JwtService.TIPO_ACCESO));
    }

    @Test
    void unTokenModificadoSeRechaza() {
        String token = jwt.generarTokenAcceso(usuario());
        String alterado = token.substring(0, token.length() - 2) + (token.endsWith("A") ? "BB" : "AA");
        assertThrows(JwtException.class, () -> jwt.validar(alterado, JwtService.TIPO_ACCESO));
    }

    @Test
    void unTokenExpiradoSeRechaza() {
        JwtService vencido = new JwtService(SECRETO, -1_000, -1_000);
        String token = vencido.generarTokenAcceso(usuario());
        assertThrows(JwtException.class, () -> jwt.validar(token, JwtService.TIPO_ACCESO));
    }
}
