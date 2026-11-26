package cl.duoc.catdog.security;

import cl.duoc.catdog.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Genera y verifica los tokens JWT.
 * - Token de ACCESO: dura poco (15 min) y viaja en cada petición.
 * - Token de REFRESH: dura 7 días y solo sirve para pedir un token de acceso nuevo.
 * Ambos van firmados con HMAC-SHA y una clave secreta que solo conoce el backend:
 * si alguien modifica el token, la firma deja de coincidir y se rechaza.
 */
@Service
public class JwtService {

    public static final String TIPO_ACCESO = "acceso";
    public static final String TIPO_REFRESH = "refresh";

    private final SecretKey clave;
    private final long expiracionAccesoMs;
    private final long expiracionRefreshMs;

    public JwtService(@Value("${jwt.secret}") String secreto,
                      @Value("${jwt.expiracion-acceso-ms}") long expiracionAccesoMs,
                      @Value("${jwt.expiracion-refresh-ms}") long expiracionRefreshMs) {
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreto));
        this.expiracionAccesoMs = expiracionAccesoMs;
        this.expiracionRefreshMs = expiracionRefreshMs;
    }

    public String generarTokenAcceso(Usuario usuario) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(usuario.getCorreo())
                .claim("id", usuario.getId())
                .claim("rol", usuario.getRol().name())
                .claim("tipo", TIPO_ACCESO)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracionAccesoMs))
                .signWith(clave)
                .compact();
    }

    public String generarTokenRefresh(Usuario usuario) {
        Date ahora = new Date();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(usuario.getCorreo())
                .claim("id", usuario.getId())
                .claim("tipo", TIPO_REFRESH)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracionRefreshMs))
                .signWith(clave)
                .compact();
    }

    /**
     * Verifica la firma, la fecha de expiración y el tipo del token.
     * Lanza JwtException si algo no calza.
     */
    public Claims validar(String token, String tipoEsperado) {
        Claims claims = Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        if (!tipoEsperado.equals(claims.get("tipo", String.class))) {
            throw new JwtException("El tipo de token no corresponde");
        }
        return claims;
    }

    public Long obtenerIdUsuario(Claims claims) {
        Object id = claims.get("id");
        if (!(id instanceof Number numero)) {
            throw new JwtException("El token no trae el id del usuario");
        }
        return numero.longValue();
    }

    public long getExpiracionAccesoSegundos() {
        return expiracionAccesoMs / 1000;
    }
}
