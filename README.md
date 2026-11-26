# CatDog — Backend (Spring Boot)

API REST de la tienda de mascotas **CatDog** (DSY1104 Desarrollo Fullstack II, Duoc UC).
Integrantes: **Karina Soto** y **Claudia González**.

| | |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.3 (Web, Data JPA, Validation, Security) |
| Base de datos | MySQL 8 (la base `catdog` se crea sola) |
| Seguridad | Spring Security + JWT (token de acceso 15 min + refresh token 7 días) |
| Documentación | Swagger / OpenAPI → http://localhost:8080/swagger-ui.html |
| Pruebas | JUnit 5 + MockMvc + H2 en memoria |

Frontend (React): https://github.com/Cat-Dog-1/Cat-Dog

## Cómo ejecutarlo

**Requisitos:** JDK 17 o superior y MySQL corriendo en el puerto 3306 (por ejemplo con XAMPP).
No hace falta instalar Maven: el proyecto trae el *Maven Wrapper* (`mvnw`).

```bash
# Windows (PowerShell o CMD)
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

Por defecto se conecta a `jdbc:mysql://localhost:3306/catdog` con usuario `root` y sin contraseña (XAMPP).
Si tu MySQL tiene otra clave, defínela antes de ejecutar:

```powershell
$env:DB_PASSWORD="tu_clave"; .\mvnw.cmd spring-boot:run
```

Al arrancar por primera vez se crean las tablas y los datos iniciales:

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@duoc.cl | admin123 |
| Vendedor | vendedor@duoc.cl | vende123 |
| Cliente | cliente@gmail.com | cliente123 |

## Pruebas

```bash
.\mvnw.cmd test
```

Usan H2 en memoria, así que **no necesitan MySQL encendido**.

## Estructura

```
src/main/java/cl/duoc/catdog
├── model/        Entidades JPA: Usuario, Categoria, Producto, Boleta, DetalleBoleta, MensajeContacto
├── repository/   Interfaces JpaRepository (acceso a datos)
├── service/      Lógica de negocio (stock, transacciones, reglas)
├── controller/   Controladores REST /api/v1/...
├── dto/          Objetos de entrada/salida con validaciones
├── security/     JwtService (crea/valida tokens) y JwtAuthFilter
├── config/       SecurityConfig, OpenApiConfig (Swagger), DataSeeder
└── exception/    Errores con respuesta JSON { "error": "..." }
```

## Modelo de datos

```
USUARIO 1 ── N BOLETA 1 ── N DETALLE_BOLETA N ── 1 PRODUCTO N ── 1 CATEGORIA
```

## Endpoints (versión v1)

| Método | Ruta | Acceso |
|---|---|---|
| POST | /api/v1/auth/registro | Público |
| POST | /api/v1/auth/login | Público |
| POST | /api/v1/auth/refresh | Público (con refresh token) |
| GET | /api/v1/auth/me | Con sesión |
| GET | /api/v1/productos, /api/v1/productos/{id} | Público |
| GET | /api/v1/productos/criticos | Administrador, Vendedor |
| POST / PUT / DELETE | /api/v1/productos[/{id}] | Administrador |
| GET | /api/v1/categorias, /api/v1/categorias/{id} | Público |
| POST / PUT / DELETE | /api/v1/categorias[/{id}] | Administrador |
| GET / POST / PUT / DELETE | /api/v1/usuarios[/{id}] | Administrador |
| POST | /api/v1/boletas | Con sesión |
| GET | /api/v1/boletas/mias | Con sesión |
| GET | /api/v1/boletas, /api/v1/boletas/{id} | Administrador, Vendedor (el cliente solo las suyas) |
| PUT | /api/v1/boletas/{id}/estado | Administrador |
| POST | /api/v1/mensajes | Público |
| GET / DELETE | /api/v1/mensajes[/{id}] | Administrador |

## Reglas de negocio principales

- El precio de una compra se lee de la base de datos, nunca del navegador.
- No se vende sin stock; el stock nunca queda negativo.
- La compra completa es una transacción: si un producto falla, no se guarda nada.
- Al anular una boleta, el stock vuelve a los productos.
- RUN (con dígito verificador) y correo únicos; solo correos @duoc.cl, @profesor.duoc.cl y @gmail.com.
- No se elimina un producto con ventas, una categoría con productos ni un usuario con compras.
- Un administrador no puede eliminarse ni quitarse su propio rol.
