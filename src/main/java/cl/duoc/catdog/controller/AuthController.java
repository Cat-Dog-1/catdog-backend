package cl.duoc.catdog.controller;

import cl.duoc.catdog.dto.AuthResponse;
import cl.duoc.catdog.dto.LoginRequest;
import cl.duoc.catdog.dto.RefreshRequest;
import cl.duoc.catdog.dto.RegistroRequest;
import cl.duoc.catdog.dto.SesionUsuario;
import cl.duoc.catdog.dto.UsuarioResponse;
import cl.duoc.catdog.security.UsuarioAutenticado;
import cl.duoc.catdog.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Registro, inicio de sesión y renovación del token JWT")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear cuenta de cliente", description = "Registro público. Siempre crea un usuario con rol Cliente.")
    @ApiResponse(responseCode = "201", description = "Usuario creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos (RUN, correo, contraseña...)")
    @ApiResponse(responseCode = "409", description = "El RUN o el correo ya existen")
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest datos) {
        return authService.registrar(datos);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Devuelve el token de acceso (15 min), el refresh token (7 días) y los datos del usuario.")
    @ApiResponse(responseCode = "200", description = "Credenciales correctas")
    @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos")
    public AuthResponse login(@Valid @RequestBody LoginRequest datos) {
        return authService.login(datos);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar el token", description = "Recibe el refresh token y entrega un token de acceso y un refresh token nuevos.")
    @ApiResponse(responseCode = "200", description = "Tokens renovados")
    @ApiResponse(responseCode = "401", description = "Refresh token inválido o expirado")
    public AuthResponse refrescar(@Valid @RequestBody RefreshRequest datos) {
        return authService.refrescar(datos.refreshToken());
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Datos del usuario de la sesión", description = "Sirve al frontend para comprobar que el token sigue siendo válido.")
    @ApiResponse(responseCode = "200", description = "Sesión válida")
    @ApiResponse(responseCode = "401", description = "Sin token o token expirado")
    public SesionUsuario yo(@Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return authService.datosSesion(usuario.id());
    }
}
