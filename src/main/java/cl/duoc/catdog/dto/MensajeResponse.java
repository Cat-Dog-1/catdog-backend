package cl.duoc.catdog.dto;

import cl.duoc.catdog.model.MensajeContacto;
import java.time.LocalDateTime;

public record MensajeResponse(Long id, String nombre, String correo, String comentario, LocalDateTime fecha) {

    public static MensajeResponse desde(MensajeContacto m) {
        return new MensajeResponse(m.getId(), m.getNombre(), m.getCorreo(), m.getComentario(), m.getFecha());
    }
}
