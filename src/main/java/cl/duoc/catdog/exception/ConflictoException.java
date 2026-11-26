package cl.duoc.catdog.exception;

/** Se lanza cuando un dato único ya existe (RUN, correo, código...). Responde 409. */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
