package com.aracnidostore.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.web.servlet.MockMvc;

import com.aracnidostore.model.Rol;
import com.aracnidostore.model.Usuario;
import com.aracnidostore.security.JwtService;
import com.aracnidostore.security.UsuarioDetailsService;
import com.aracnidostore.service.PedidoService;

/**
 * Prueba el filtro JWT de punta a punta con tokens reales (firmados por JwtService),
 * sobre una ruta protegida de ADMIN (GET /api/pedidos).
 */
@WebMvcTest(PedidoController.class)
@ConfiguracionWebPrueba
class SeguridadJwtTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtService jwt;

    @MockBean
    private PedidoService pedidoService;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

    private String tokenDe(String email, Rol rol) {
        return jwt.generarToken(new Usuario("Alguien", email, "hash", rol));
    }

    private void existeElUsuario(String email, Rol rol) {
        when(usuarioDetailsService.loadUserByUsername(email))
                .thenReturn(User.withUsername(email).password("hash").roles(rol.name()).build());
    }

    @Test
    void tokenValidoDeAdminPermiteListarPedidos() throws Exception {
        existeElUsuario("admin@aracnido.com", Rol.ADMIN);
        when(pedidoService.listar()).thenReturn(List.of());

        mvc.perform(get("/api/pedidos").header("Authorization", "Bearer " + tokenDe("admin@aracnido.com", Rol.ADMIN)))
                .andExpect(status().isOk());
    }

    @Test
    void tokenValidoDeUserNoAlcanzaParaRutasDeAdmin() throws Exception {
        existeElUsuario("peter@dailybugle.com", Rol.USER);

        mvc.perform(get("/api/pedidos").header("Authorization", "Bearer " + tokenDe("peter@dailybugle.com", Rol.USER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void tokenAlteradoDevuelve401() throws Exception {
        String token = tokenDe("admin@aracnido.com", Rol.ADMIN);
        String alterado = token.substring(0, token.length() - 2) + "xx";

        mvc.perform(get("/api/pedidos").header("Authorization", "Bearer " + alterado))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenDeUnUsuarioQueYaNoExisteDevuelve401() throws Exception {
        when(usuarioDetailsService.loadUserByUsername(any())).thenThrow(new UsernameNotFoundException("no existe"));

        mvc.perform(get("/api/pedidos").header("Authorization", "Bearer " + tokenDe("borrado@mail.com", Rol.ADMIN)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sinEncabezadoAuthorizationDevuelve401() throws Exception {
        mvc.perform(get("/api/pedidos")).andExpect(status().isUnauthorized());
    }
}
