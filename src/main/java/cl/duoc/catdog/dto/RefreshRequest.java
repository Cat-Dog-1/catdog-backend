package cl.duoc.catdog.dto;

import jakarta.validation.constraints.NotBlank;

/** Token de renovación que entregó el login. */
public record RefreshRequest(@NotBlank(message = "El refreshToken es obligatorio") String refreshToken) {
}
