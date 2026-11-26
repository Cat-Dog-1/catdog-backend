package cl.duoc.catdog.controller;

import cl.duoc.catdog.dto.BoletaRequest;
import cl.duoc.catdog.dto.BoletaResponse;
import cl.duoc.catdog.dto.EstadoBoletaRequest;
import cl.duoc.catdog.security.UsuarioAutenticado;
import cl.duoc.catdog.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/boletas")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Boletas (órdenes)", description = "Compras de la tienda. Todas las rutas requieren token.")
@ApiResponse(responseCode = "401", description = "Sin token o token expirado")
public class BoletaController {

    private final BoletaService boletaService;

    public BoletaController(BoletaService boletaService) {
        this.boletaService = boletaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Pagar el carrito", description = "Cualquier usuario con sesión. Valida stock, usa los precios de la base de datos y descuenta el stock en una transacción.")
    @ApiResponse(responseCode = "201", description = "Boleta creada")
    @ApiResponse(responseCode = "400", description = "Carrito vacío o sin stock suficiente")
    public BoletaResponse crear(@Valid @RequestBody BoletaRequest datos,
                                @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado yo) {
        return boletaService.crear(yo.id(), datos);
    }

    @GetMapping("/mias")
    @Operation(summary = "Mis compras", description = "Boletas del usuario de la sesión.")
    public List<BoletaResponse> misBoletas(@Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado yo) {
        return boletaService.misBoletas(yo.id());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')")
    @Operation(summary = "Listar todas las órdenes", description = "Administrador y Vendedor.")
    @ApiResponse(responseCode = "403", description = "Rol sin permiso")
    public List<BoletaResponse> listar() {
        return boletaService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de una orden", description = "Administrador y Vendedor ven todas; un Cliente solo las suyas.")
    @ApiResponse(responseCode = "403", description = "La boleta es de otro cliente")
    @ApiResponse(responseCode = "404", description = "No existe")
    public BoletaResponse obtener(@PathVariable Long id,
                                  @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado yo) {
        return boletaService.obtener(id, yo);
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Cambiar estado de una orden", description = "Solo Administrador. Al ANULAR se devuelve el stock.")
    @ApiResponse(responseCode = "400", description = "La boleta ya estaba anulada")
    @ApiResponse(responseCode = "403", description = "Rol sin permiso")
    public BoletaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoBoletaRequest datos) {
        return boletaService.cambiarEstado(id, datos.estado());
    }
}
