package cl.duoc.catdog.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Roles del sistema.
 * - ADMINISTRADOR: acceso total.
 * - VENDEDOR: ve productos y órdenes (solo lectura).
 * - CLIENTE: solo la tienda.
 * En el JSON se envían como "Administrador", "Vendedor" y "Cliente".
 */
public enum Rol {
    ADMINISTRADOR("Administrador"),
    VENDEDOR("Vendedor"),
    CLIENTE("Cliente");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @JsonValue
    public String getEtiqueta() {
        return etiqueta;
    }

    /** Acepta "Administrador", "ADMINISTRADOR", "administrador", etc. */
    @JsonCreator
    public static Rol desde(String valor) {
        if (valor == null) {
            return null;
        }
        for (Rol rol : values()) {
            if (rol.name().equalsIgnoreCase(valor.trim()) || rol.etiqueta.equalsIgnoreCase(valor.trim())) {
                return rol;
            }
        }
        throw new IllegalArgumentException("Tipo de usuario no válido: " + valor);
    }
}
