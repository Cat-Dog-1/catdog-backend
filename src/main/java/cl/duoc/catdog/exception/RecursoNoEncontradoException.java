package cl.duoc.catdog.exception;

/** Se lanza cuando no existe el registro pedido. Responde 404. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
