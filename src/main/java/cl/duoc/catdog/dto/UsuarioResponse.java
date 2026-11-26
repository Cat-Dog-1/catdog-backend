package cl.duoc.catdog.dto;

import cl.duoc.catdog.model.Rol;
import cl.duoc.catdog.model.Usuario;
import java.time.LocalDateTime;

/** Usuario tal como se envía al frontend (nunca incluye la contraseña). */
public record UsuarioResponse(
        Long id,
        String run,
        String nombre,
        String apellidos,
        String correo,
        String telefono,
        String region,
        String comuna,
        String direccion,
        Rol tipo,
        LocalDateTime fechaCreacion) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(),
                u.getTelefono(), u.getRegion(), u.getComuna(), u.getDireccion(), u.getRol(), u.getFechaCreacion());
    }
}
