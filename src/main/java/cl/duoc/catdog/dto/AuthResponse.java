package cl.duoc.catdog.dto;

/**
 * Respuesta del login y del refresh.
 * - token: JWT de acceso (corta duración), se envía en "Authorization: Bearer ...".
 * - refreshToken: JWT de renovación (larga duración), solo sirve para pedir un token nuevo.
 * - expiraEn: segundos que dura el token de acceso.
 */
public record AuthResponse(String token, String refreshToken, long expiraEn, SesionUsuario usuario) {
}
