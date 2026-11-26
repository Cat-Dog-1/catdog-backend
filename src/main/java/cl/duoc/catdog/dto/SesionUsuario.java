package cl.duoc.catdog.dto;

import cl.duoc.catdog.model.Rol;
import cl.duoc.catdog.model.Usuario;

/** Datos mínimos del usuario que el frontend guarda en la sesión. */
public record SesionUsuario(Long id, String nombre, String apellidos, String correo, Rol tipo) {

    public static SesionUsuario desde(Usuario u) {
        return new SesionUsuario(u.getId(), u.getNombre(), u.getApellidos(), u.getCorreo(), u.getRol());
    }
}
