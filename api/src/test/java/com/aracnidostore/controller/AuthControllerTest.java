package com.aracnidostore.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.aracnidostore.dto.AuthResponse;
import com.aracnidostore.dto.LoginRequest;
import com.aracnidostore.dto.RegistroRequest;
import com.aracnidostore.exception.CredencialesInvalidasException;
import com.aracnidostore.exception.RecursoDuplicadoException;
import com.aracnidostore.model.Rol;
import com.aracnidostore.security.UsuarioDetailsService;
import com.aracnidostore.service.AuthService;

/** Tests de la capa HTTP del login y el registro (rutas públicas). */
@WebMvcTest(AuthController.class)
@ConfiguracionWebPrueba
class AuthControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private AuthService service;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;

    private static final String REGISTRO = """
            { "nombre": "Miles", "email": "miles@mail.com", "password": "spidey123" }
            """;

    @Test
    void registrarDevuelve201ConToken() throws Exception {
        when(service.registrar(any(RegistroRequest.class)))
                .thenReturn(new AuthResponse("token-falso", 3L, "Miles", "miles@mail.com", Rol.USER));

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(REGISTRO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("token-falso"))
                .andExpect(jsonPath("$.rol").value("USER"));
    }

    @Test
    void registrarConEmailRepetidoDevuelve409() throws Exception {
        when(service.registrar(any(RegistroRequest.class)))
                .thenThrow(new RecursoDuplicadoException("Ya existe un usuario con el email miles@mail.com"));

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(REGISTRO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void registrarConDatosInvalidosDevuelve400() throws Exception {
        String invalido = """
                { "nombre": "", "email": "no-es-email", "password": "123" }
                """;

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.email").exists())
                .andExpect(jsonPath("$.errores.password").exists());
    }

    @Test
    void loginCorrectoDevuelve200() throws Exception {
        when(service.login(any(LoginRequest.class)))
                .thenReturn(new AuthResponse("token-falso", 1L, "Admin", "admin@aracnido.com", Rol.ADMIN));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"email\": \"admin@aracnido.com\", \"password\": \"admin1234\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    void loginConCredencialesIncorrectasDevuelve401() throws Exception {
        when(service.login(any(LoginRequest.class))).thenThrow(new CredencialesInvalidasException());

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"email\": \"admin@aracnido.com\", \"password\": \"mal\" }"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void meSinTokenDevuelve401() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }
}
