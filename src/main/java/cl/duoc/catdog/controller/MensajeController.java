package cl.duoc.catdog.controller;

import cl.duoc.catdog.dto.MensajeRequest;
import cl.duoc.catdog.dto.MensajeResponse;
import cl.duoc.catdog.service.MensajeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/mensajes")
@Tag(name = "Contacto", description = "Mensajes del formulario de contacto")
public class MensajeController {

    private final MensajeService mensajeService;

    public MensajeController(MensajeService mensajeService) {
        this.mensajeService = mensajeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enviar mensaje de contacto", description = "Público.")
    @ApiResponse(responseCode = "201", description = "Mensaje guardado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    public MensajeResponse crear(@Valid @RequestBody MensajeRequest datos) {
        return mensajeService.crear(datos);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar mensajes", description = "Solo Administrador.")
    public List<MensajeResponse> listar() {
        return mensajeService.listar();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar mensaje", description = "Solo Administrador.")
    public void eliminar(@PathVariable Long id) {
        mensajeService.eliminar(id);
    }
}
