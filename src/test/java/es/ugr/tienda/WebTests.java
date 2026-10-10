package es.ugr.tienda;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Pruebas de la parte web (plantillas Thymeleaf) y de los permisos por rol. */
@SpringBootTest
@AutoConfigureMockMvc
class WebTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void laPortadaEsPublicaYMuestraNoticias() throws Exception {
        mvc.perform(get("/"))
           .andExpect(status().isOk())
           .andExpect(view().name("index"))
           .andExpect(model().attributeExists("news"));
    }

    @Test
    void elCatalogoEsPublico() throws Exception {
        mvc.perform(get("/products"))
           .andExpect(status().isOk())
           .andExpect(view().name("products"))
           .andExpect(model().attributeExists("products"));
    }

    @Test
    void laAdministracionRedirigeAlLoginSinAutenticar() throws Exception {
        mvc.perform(get("/admin"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void unUsuarioNormalNoPuedeAdministrar() throws Exception {
        mvc.perform(get("/admin"))
           .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void unUsuarioNormalNoPuedeEliminarProductos() throws Exception {
        mvc.perform(post("/products/delete/1").with(csrf()))
           .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void unAdminPuedeAdministrar() throws Exception {
        mvc.perform(get("/admin"))
           .andExpect(status().isOk())
           .andExpect(view().name("admin"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void unAdminPuedeCrearUnProducto() throws Exception {
        mvc.perform(post("/products/add").with(csrf())
                .param("name", "Aceitunas aliñadas")
                .param("price", "3.15"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/admin"))
           .andExpect(flash().attributeExists("message"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void unProductoInvalidoNoSeGuarda() throws Exception {
        mvc.perform(post("/products/add").with(csrf())
                .param("name", "")
                .param("price", "-1"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/admin"))
           .andExpect(flash().attributeExists("error"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void elFormularioDeEdicionMuestraElProducto() throws Exception {
        mvc.perform(get("/products/edit/1"))
           .andExpect(status().isOk())
           .andExpect(view().name("product_form"))
           .andExpect(model().attributeExists("product"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void laExportacionDevuelveUnScriptSql() throws Exception {
        mvc.perform(get("/admin/export"))
           .andExpect(status().isOk())
           .andExpect(header().string("Content-Disposition", containsString(".sql")))
           .andExpect(content().string(containsString("INSERT INTO")));
    }

    @Test
    @WithMockUser
    void unUsuarioPuedeAnadirAlCarritoYVerlo() throws Exception {
        mvc.perform(post("/cart/add/1").with(csrf()))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/products"));

        mvc.perform(get("/cart"))
           .andExpect(status().isOk())
           .andExpect(view().name("cart"))
           .andExpect(model().attributeExists("cartItems", "total"));
    }
}
