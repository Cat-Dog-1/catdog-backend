package cl.duoc.catdog;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class ProductoIntegrationTest extends ApiTestBase {

    private static final String NUEVO = """
            {"codigo":"%s","nombre":"Collar reflectante","descripcion":"Collar ajustable","precio":7990,
             "stock":20,"stockCritico":5,"imagen":"img/correa.jpg","categoriaId":3}
            """;

    @Test
    void cualquieraPuedeVerElCatalogo() throws Exception {
        mvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("P-001"))
                .andExpect(jsonPath("$[0].categoria").value("Alimento"));
    }

    @Test
    void crearProductoSinTokenResponde401() throws Exception {
        mvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON).content(NUEVO.formatted("T-401")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unClienteNoPuedeCrearProductos() throws Exception {
        mvc.perform(post("/api/v1/productos").header("Authorization", bearer(CLIENTE))
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO.formatted("T-403")))
                .andExpect(status().isForbidden());
    }

    @Test
    void unVendedorNoPuedeCrearProductos() throws Exception {
        mvc.perform(post("/api/v1/productos").header("Authorization", bearer(VENDEDOR))
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO.formatted("T-V403")))
                .andExpect(status().isForbidden());
    }

    @Test
    void elAdministradorCreaYEliminaUnProducto() throws Exception {
        String admin = bearer(ADMIN);
        String json = mvc.perform(post("/api/v1/productos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO.formatted("T-201")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoria").value("Accesorios"))
                .andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(json).get("id").asLong();

        mvc.perform(delete("/api/v1/productos/" + id).header("Authorization", admin))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/productos/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void codigoRepetidoResponde409() throws Exception {
        mvc.perform(post("/api/v1/productos").header("Authorization", bearer(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVO.formatted("P-001")))
                .andExpect(status().isConflict());
    }

    @Test
    void precioNegativoResponde400ConMensaje() throws Exception {
        String json = NUEVO.formatted("T-400").replace("7990", "-1");
        mvc.perform(post("/api/v1/productos").header("Authorization", bearer(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El precio no puede ser negativo"));
    }

    @Test
    void elVendedorVeLosProductosEnStockCritico() throws Exception {
        mvc.perform(get("/api/v1/productos/criticos").header("Authorization", bearer(VENDEDOR)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/productos/criticos").header("Authorization", bearer(CLIENTE)))
                .andExpect(status().isForbidden());
    }
}
