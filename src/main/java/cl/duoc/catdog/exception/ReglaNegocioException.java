package cl.duoc.catdog.exception;

/** Se lanza cuando una operación rompe una regla de negocio (ej: sin stock). Responde 400. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
