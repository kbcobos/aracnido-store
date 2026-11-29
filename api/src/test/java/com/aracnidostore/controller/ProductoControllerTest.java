package com.aracnidostore.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.aracnidostore.exception.ProductoNoEncontradoException;
import com.aracnidostore.model.Categoria;
import com.aracnidostore.model.Producto;
import com.aracnidostore.security.UsuarioDetailsService;
import com.aracnidostore.service.ProductoService;

/** Tests de la capa HTTP de productos: rutas, códigos de respuesta, validaciones y permisos. */
@WebMvcTest(ProductoController.class)
@ConfiguracionWebPrueba
class ProductoControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private ProductoService service;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

    private static final String JSON_VALIDO = """
            { "nombre": "Guantes", "descripcion": "Con agarre", "precio": 15000.00,
              "stock": 10, "imagenUrl": "img/guantes.jpg", "categoriaId": 1 }
            """;

    private Producto producto(Long id, String nombre) {
        Categoria cat = new Categoria("Gadgets");
        cat.setId(1L);
        Producto p = new Producto(nombre, "desc", new BigDecimal("15000.00"), 10, null, cat);
        p.setId(id);
        return p;
    }

    @Test
    void listarEsPublicoYDevuelve200() throws Exception {
        when(service.listar()).thenReturn(List.of(producto(1L, "Guantes")));

        mvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Guantes"))
                .andExpect(jsonPath("$[0].categoriaNombre").value("Gadgets"));
    }

    @Test
    void productoInexistenteDevuelve404ConMensaje() throws Exception {
        when(service.obtener(99L)).thenThrow(new ProductoNoEncontradoException(99L));

        mvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void crearSinTokenDevuelve401() throws Exception {
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        verify(service, never()).crear(any());
    }

    @Test
    void crearComoUserDevuelve403() throws Exception {
        mvc.perform(post("/api/productos").with(user("peter@dailybugle.com").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        verify(service, never()).crear(any());
    }

    @Test
    void crearComoAdminDevuelve201YLocation() throws Exception {
        when(service.crear(any())).thenReturn(producto(7L, "Guantes"));

        mvc.perform(post("/api/productos").with(user("admin@aracnido.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/productos/7"))
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void crearConDatosInvalidosDevuelve400ConDetallePorCampo() throws Exception {
        String invalido = """
                { "nombre": "", "precio": -5, "stock": 1, "categoriaId": 1 }
                """;

        mvc.perform(post("/api/productos").with(user("admin@aracnido.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.precio").exists());

        verify(service, never()).crear(any());
    }

    @Test
    void eliminarComoAdminDevuelve204() throws Exception {
        mvc.perform(delete("/api/productos/3").with(user("admin@aracnido.com").roles("ADMIN")))
                .andExpect(status().isNoContent());

        verify(service).eliminar(3L);
    }
}
