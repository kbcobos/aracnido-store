package com.aracnidostore.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.aracnidostore.dto.PedidoRequest;
import com.aracnidostore.dto.PedidoResponse;
import com.aracnidostore.exception.AccesoDenegadoException;
import com.aracnidostore.exception.StockInsuficienteException;
import com.aracnidostore.exception.TransicionEstadoInvalidaException;
import com.aracnidostore.model.EstadoPedido;
import com.aracnidostore.security.UsuarioDetailsService;
import com.aracnidostore.service.PedidoService;

/** Tests de la capa HTTP de pedidos: códigos de respuesta y quién puede hacer cada cosa. */
@WebMvcTest(PedidoController.class)
@ConfiguracionWebPrueba
class PedidoControllerTest {

    private static final String EMAIL_USER = "peter@dailybugle.com";
    private static final String EMAIL_ADMIN = "admin@aracnido.com";
    private static final String PEDIDO_JSON = """
            { "itemsPedido": [ { "productoId": 1, "cantidad": 2 } ] }
            """;

    @Autowired
    private MockMvc mvc;

    @MockBean
    private PedidoService service;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

    private PedidoResponse pedido(Long id, EstadoPedido estado) {
        return new PedidoResponse(id, 2L, "Peter", LocalDateTime.of(2026, 11, 23, 10, 0),
                estado, new BigDecimal("90000.00"), List.of());
    }

    @Test
    void crearSinTokenDevuelve401() throws Exception {
        mvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(PEDIDO_JSON))
                .andExpect(status().isUnauthorized());

        verify(service, never()).crear(any(), any(), eq(false));
    }

    @Test
    void crearComoUserDevuelve201YUsaElEmailDelToken() throws Exception {
        when(service.crear(any(PedidoRequest.class), eq(EMAIL_USER), eq(false)))
                .thenReturn(pedido(5L, EstadoPedido.PENDIENTE));

        mvc.perform(post("/api/pedidos").with(user(EMAIL_USER).roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON).content(PEDIDO_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/pedidos/5"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
    }

    @Test
    void crearComoAdminLePasaAlServicioQueEsAdmin() throws Exception {
        when(service.crear(any(PedidoRequest.class), eq(EMAIL_ADMIN), eq(true)))
                .thenReturn(pedido(6L, EstadoPedido.PENDIENTE));

        mvc.perform(post("/api/pedidos").with(user(EMAIL_ADMIN).roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(PEDIDO_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void pedidoVacioDevuelve400() throws Exception {
        mvc.perform(post("/api/pedidos").with(user(EMAIL_USER).roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{ \"itemsPedido\": [] }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.itemsPedido").exists());
    }

    @Test
    void stockInsuficienteDevuelve400() throws Exception {
        when(service.crear(any(PedidoRequest.class), any(), eq(false)))
                .thenThrow(new StockInsuficienteException("Lanzarredes", 1, 5));

        mvc.perform(post("/api/pedidos").with(user(EMAIL_USER).roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON).content(PEDIDO_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listarTodosComoUserDevuelve403() throws Exception {
        mvc.perform(get("/api/pedidos").with(user(EMAIL_USER).roles("USER")))
                .andExpect(status().isForbidden());

        verify(service, never()).listar();
    }

    @Test
    void listarTodosComoAdminDevuelve200() throws Exception {
        when(service.listar()).thenReturn(List.of(pedido(1L, EstadoPedido.ENTREGADO)));

        mvc.perform(get("/api/pedidos").with(user(EMAIL_ADMIN).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void historialDeOtroUsuarioDevuelve403() throws Exception {
        when(service.listarPorUsuario(eq(9L), eq(EMAIL_USER), eq(false)))
                .thenThrow(new AccesoDenegadoException("Solo podés ver tu propio historial de pedidos"));

        mvc.perform(get("/api/usuarios/9/pedidos").with(user(EMAIL_USER).roles("USER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void historialSinTokenDevuelve401() throws Exception {
        mvc.perform(get("/api/usuarios/2/pedidos")).andExpect(status().isUnauthorized());
    }

    @Test
    void cambiarEstadoComoUserDevuelve403() throws Exception {
        mvc.perform(patch("/api/pedidos/1/estado").with(user(EMAIL_USER).roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{ \"estado\": \"ENVIADO\" }"))
                .andExpect(status().isForbidden());

        verify(service, never()).cambiarEstado(any(), any());
    }

    @Test
    void cambiarEstadoComoAdminDevuelve200() throws Exception {
        when(service.cambiarEstado(1L, EstadoPedido.CONFIRMADO))
                .thenReturn(pedido(1L, EstadoPedido.CONFIRMADO));

        mvc.perform(patch("/api/pedidos/1/estado").with(user(EMAIL_ADMIN).roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{ \"estado\": \"CONFIRMADO\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CONFIRMADO"));
    }

    @Test
    void transicionDeEstadoInvalidaDevuelve409() throws Exception {
        when(service.cambiarEstado(1L, EstadoPedido.CONFIRMADO))
                .thenThrow(new TransicionEstadoInvalidaException(EstadoPedido.ENTREGADO, EstadoPedido.CONFIRMADO));

        mvc.perform(patch("/api/pedidos/1/estado").with(user(EMAIL_ADMIN).roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{ \"estado\": \"CONFIRMADO\" }"))
                .andExpect(status().isConflict());
    }

    @Test
    void estadoInexistenteEnElJsonDevuelve400() throws Exception {
        mvc.perform(patch("/api/pedidos/1/estado").with(user(EMAIL_ADMIN).roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{ \"estado\": \"VOLANDO\" }"))
                .andExpect(status().isBadRequest());
    }
}
