package cl.duoc.catdog.security;

import cl.duoc.catdog.model.Rol;

/** Quién hizo la petición (se obtiene del token JWT). */
public record UsuarioAutenticado(Long id, String correo, Rol rol) {
}
