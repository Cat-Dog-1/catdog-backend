package cl.duoc.catdog.dto;

/** Reglas de formato compartidas por varios DTO. */
public final class Validaciones {

    /** Solo se aceptan correos @duoc.cl, @profesor.duoc.cl y @gmail.com. */
    public static final String REGEX_CORREO = "^[^\\s@]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$";
    public static final String MENSAJE_CORREO = "Solo se aceptan correos @duoc.cl, @profesor.duoc.cl o @gmail.com";

    private Validaciones() {
    }

    /** Valida el dígito verificador de un RUN chileno sin puntos ni guion (ej: 19011022K). */
    public static boolean runValido(String run) {
        if (run == null || !run.matches("^[0-9]{7,8}[0-9Kk]$")) {
            return false;
        }
        String cuerpo = run.substring(0, run.length() - 1);
        char dv = Character.toUpperCase(run.charAt(run.length() - 1));
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        char esperado = resto == 11 ? '0' : resto == 10 ? 'K' : (char) ('0' + resto);
        return dv == esperado;
    }
}
