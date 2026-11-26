package cl.duoc.catdog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/** Prueba la lógica de negocio de las compras a través de la API. */
class BoletaIntegrationTest extends ApiTestBase {

    private String compra(long id, int cantidad) {
        return "{\"items\":[{\"id\":" + id + ",\"cantidad\":" + cantidad + "}]}";
    }

    @Test
    void unaCompraDescuentaStockYUsaElPrecioDeLaBaseDeDatos() throws Exception {
        int antes = stockDe(3); // Pelota de Goma: $4.990
        mvc.perform(post("/api/v1/boletas").header("Authorization", bearer(CLIENTE))
                        .contentType(MediaType.APPLICATION_JSON).content(compra(3, 2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(9980))
                .andExpect(jsonPath("$.estado").value("PAGADA"))
                .andExpect(jsonPath("$.items[0].nombre").value("Pelota de Goma Resistente"));
        assertEquals(antes - 2, stockDe(3));
    }

    @Test
    void sinStockSuficienteNoSeGuardaNada() throws Exception {
        int antesCama = stockDe(5);
        int antesArena = stockDe(8);
        String json = "{\"items\":[{\"id\":8,\"cantidad\":1},{\"id\":5,\"cantidad\":9999}]}";
        mvc.perform(post("/api/v1/boletas").header("Authorization", bearer(CLIENTE))
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
        // rollback: la arena tampoco se descontó
        assertEquals(antesArena, stockDe(8));
        assertEquals(antesCama, stockDe(5));
    }

    @Test
    void carritoVacioResponde400() throws Exception {
        mvc.perform(post("/api/v1/boletas").header("Authorization", bearer(CLIENTE))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"items\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El carrito está vacío"));
    }

    @Test
    void elVendedorVeLasOrdenesPeroElClienteNo() throws Exception {
        mvc.perform(get("/api/v1/boletas").header("Authorization", bearer(VENDEDOR))).andExpect(status().isOk());
        mvc.perform(get("/api/v1/boletas").header("Authorization", bearer(CLIENTE))).andExpect(status().isForbidden());
    }

    @Test
    void alAnularUnaBoletaVuelveElStock() throws Exception {
        String cliente = bearer(CLIENTE);
        int antes = stockDe(4);
        String json = mvc.perform(post("/api/v1/boletas").header("Authorization", cliente)
                        .contentType(MediaType.APPLICATION_JSON).content(compra(4, 1)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long idBoleta = mapper.readTree(json).get("id").asLong();
        assertEquals(antes - 1, stockDe(4));

        // El vendedor no puede cambiar estados
        mvc.perform(put("/api/v1/boletas/" + idBoleta + "/estado").header("Authorization", bearer(VENDEDOR))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"ANULADA\"}"))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/v1/boletas/" + idBoleta + "/estado").header("Authorization", bearer(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"ANULADA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ANULADA"));
        assertEquals(antes, stockDe(4));
    }

    @Test
    void elClienteVeSusComprasEnMias() throws Exception {
        String cliente = bearer(CLIENTE);
        mvc.perform(post("/api/v1/boletas").header("Authorization", cliente)
                        .contentType(MediaType.APPLICATION_JSON).content(compra(6, 1)))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/v1/boletas/mias").header("Authorization", cliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].correo").value("cliente@gmail.com"));
    }
}
