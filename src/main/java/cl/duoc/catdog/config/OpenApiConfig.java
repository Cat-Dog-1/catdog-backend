package cl.duoc.catdog.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Swagger (OpenAPI 3).
 * Documentación en http://localhost:8080/swagger-ui.html
 * El botón "Authorize" pide el token JWT del login para probar las rutas protegidas.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "CatDog API",
                version = "v1",
                description = "API REST de la tienda de mascotas CatDog: productos, categorías, usuarios, "
                        + "boletas y contacto. Autenticación con JWT y roles Administrador, Vendedor y Cliente.",
                contact = @Contact(name = "Karina Soto · Claudia González")),
        servers = @Server(url = "http://localhost:8080", description = "Servidor local"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
