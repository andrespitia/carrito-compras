package es.ugr.tienda;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasKey;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Pruebas de la API REST con autenticación HTTP Basic, como haría Postman. */
@SpringBootTest
@AutoConfigureMockMvc
class ApiRestTests {

    private static final String NEW_PRODUCT = """
            {"name": "Aceitunas aliñadas", "price": 3.15}
            """;

    @Autowired
    private MockMvc mvc;

    @Test
    void listarProductosEsPublico() throws Exception {
        mvc.perform(get("/api/products"))
           .andExpect(status().isOk())
           .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
           .andExpect(jsonPath("$[0].name").exists())
           .andExpect(jsonPath("$[0].price").exists());
    }

    @Test
    void crearSinCredencialesDevuelve401() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(NEW_PRODUCT))
           .andExpect(status().isUnauthorized());
    }

    @Test
    void crearComoUsuarioNormalDevuelve403() throws Exception {
        mvc.perform(post("/api/products").with(httpBasic("usuario", "usuario123"))
                .contentType(MediaType.APPLICATION_JSON).content(NEW_PRODUCT))
           .andExpect(status().isForbidden());
    }

    @Test
    void cicloCompletoCrudComoAdmin() throws Exception {
        String location = mvc.perform(post("/api/products").with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_PRODUCT))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(put(location).with(httpBasic("admin", "admin123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Aceitunas gordales\", \"price\": 4.50}"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.name").value("Aceitunas gordales"));

        mvc.perform(delete(location).with(httpBasic("admin", "admin123")))
           .andExpect(status().isNoContent());

        mvc.perform(get(location))
           .andExpect(status().isNotFound());
    }

    @Test
    void productoInvalidoDevuelve400ConLosCampos() throws Exception {
        mvc.perform(post("/api/products").with(httpBasic("admin", "admin123"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\": \"\", \"price\": -2}"))
           .andExpect(status().isBadRequest())
           .andExpect(jsonPath("$.fields", hasKey("name")))
           .andExpect(jsonPath("$.fields", hasKey("price")));
    }

    @Test
    void exportarComoAdminDevuelveSql() throws Exception {
        mvc.perform(get("/api/products/export").with(httpBasic("admin", "admin123")))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("CREATE")))
           .andExpect(content().string(containsString("INSERT INTO")));
    }

    @Test
    void exportarSinSerAdminDevuelve403() throws Exception {
        mvc.perform(get("/api/products/export").with(httpBasic("usuario", "usuario123")))
           .andExpect(status().isForbidden());
    }

    @Test
    void carritoRequiereAutenticacion() throws Exception {
        mvc.perform(get("/api/cart"))
           .andExpect(status().isUnauthorized());
    }

    @Test
    void anadirAlCarritoDevuelveElTotal() throws Exception {
        mvc.perform(post("/api/cart/items").with(httpBasic("usuario", "usuario123"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"productId\": 1, \"quantity\": 2}"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.itemCount").value(2))
           .andExpect(jsonPath("$.items[0].quantity").value(2))
           .andExpect(jsonPath("$.total").exists());
    }
}
