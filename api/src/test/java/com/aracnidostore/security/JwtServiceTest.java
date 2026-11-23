package com.aracnidostore.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.aracnidostore.model.Rol;
import com.aracnidostore.model.Usuario;

/** Tests del servicio JWT (sin Spring: se instancia directo). */
class JwtServiceTest {

    private static final String SECRET = "clave-de-prueba-con-mas-de-treinta-y-dos-caracteres";

    private final Usuario usuario = new Usuario("Peter", "peter@dailybugle.com", "hash", Rol.USER);

    @Test
    void generaUnTokenYSeExtraeElEmail() {
        JwtService jwt = new JwtService(SECRET, 60_000);
        String token = jwt.generarToken(usuario);

        assertTrue(jwt.esTokenValido(token));
        assertEquals("peter@dailybugle.com", jwt.extraerEmail(token));
    }

    @Test
    void unTokenAlteradoNoEsValido() {
        JwtService jwt = new JwtService(SECRET, 60_000);
        String token = jwt.generarToken(usuario);
        String alterado = token.substring(0, token.length() - 2) + "xx";

        assertFalse(jwt.esTokenValido(alterado));
        assertFalse(jwt.esTokenValido("esto-no-es-un-jwt"));
    }

    @Test
    void unTokenVencidoNoEsValido() {
        JwtService jwt = new JwtService(SECRET, -1_000);

        assertFalse(jwt.esTokenValido(jwt.generarToken(usuario)));
    }

    @Test
    void unTokenFirmadoConOtraClaveNoEsValido() {
        JwtService otro = new JwtService("otra-clave-distinta-de-mas-de-32-caracteres-xyz", 60_000);

        assertFalse(new JwtService(SECRET, 60_000).esTokenValido(otro.generarToken(usuario)));
    }

    @Test
    void unaClaveCortaHaceFallarElArranque() {
        assertThrows(IllegalStateException.class, () -> new JwtService("corta", 60_000));
    }
}
