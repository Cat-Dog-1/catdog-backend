package cl.duoc.catdog;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Base de las pruebas de integración: levanta la aplicación completa con H2
 * (datos iniciales incluidos) y llama a la API como lo haría el frontend.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class ApiTestBase {

    protected static final String ADMIN = "admin@duoc.cl";
    protected static final String VENDEDOR = "vendedor@duoc.cl";
    protected static final String CLIENTE = "cliente@gmail.com";

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper mapper;

    /** Inicia sesión y devuelve "Bearer <token>". */
    protected String bearer(String correo) throws Exception {
        String clave = switch (correo) {
            case ADMIN -> "admin123";
            case VENDEDOR -> "vende123";
            default -> "cliente123";
        };
        String respuesta = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"clave\":\"" + clave + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + mapper.readTree(respuesta).get("token").asText();
    }

    protected JsonNode leer(String url) throws Exception {
        String json = mvc.perform(get(url)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(json);
    }

    protected int stockDe(long idProducto) throws Exception {
        return leer("/api/v1/productos/" + idProducto).get("stock").asInt();
    }
}
