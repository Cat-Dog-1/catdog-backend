package cl.duoc.catdog;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class AuthIntegrationTest extends ApiTestBase {

    @Test
    void loginCorrectoEntregaTokensYRol() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@duoc.cl\",\"clave\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.refreshToken", notNullValue()))
                .andExpect(jsonPath("$.usuario.tipo").value("Administrador"));
    }

    @Test
    void loginConClaveIncorrectaResponde401() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@duoc.cl\",\"clave\":\"mala\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Correo o contraseña incorrectos"));
    }

    @Test
    void elRegistroSiempreCreaUnCliente() throws Exception {
        String json = """
                {"run":"123456785","nombre":"Ana","apellidos":"Pérez","correo":"ana.registro@gmail.com",
                 "clave":"clave1","tipo":"Administrador"}
                """;
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("Cliente"))
                .andExpect(jsonPath("$.clave").doesNotExist());
    }

    @Test
    void registroConCorreoRepetidoResponde409() throws Exception {
        String json = """
                {"run":"156782343","nombre":"Otra","apellidos":"Persona","correo":"admin@duoc.cl","clave":"clave1"}
                """;
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void registroConRunInvalidoResponde400() throws Exception {
        String json = """
                {"run":"111111112","nombre":"Ana","apellidos":"Pérez","correo":"run.malo@gmail.com","clave":"clave1"}
                """;
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void conElRefreshTokenSeObtieneUnTokenNuevo() throws Exception {
        String login = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"cliente@gmail.com\",\"clave\":\"cliente123\"}"))
                .andReturn().getResponse().getContentAsString();
        String refresh = mapper.readTree(login).get("refreshToken").asText();

        mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.usuario.correo").value("cliente@gmail.com"));
    }

    @Test
    void sinTokenNoSePuedeVerLaSesion() throws Exception {
        mvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void conTokenFalsoResponde401() throws Exception {
        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Token inválido o expirado"));
    }
}
