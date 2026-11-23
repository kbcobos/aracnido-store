package com.aracnidostore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.aracnidostore.dto.AuthResponse;
import com.aracnidostore.dto.LoginRequest;
import com.aracnidostore.dto.RegistroRequest;
import com.aracnidostore.exception.CredencialesInvalidasException;
import com.aracnidostore.exception.RecursoDuplicadoException;
import com.aracnidostore.model.Rol;
import com.aracnidostore.model.Usuario;
import com.aracnidostore.repository.UsuarioRepository;
import com.aracnidostore.security.JwtService;

/** Tests de registro y login con repositorio falso y BCrypt real. */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarios;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtService jwt = new JwtService("clave-de-prueba-con-mas-de-treinta-y-dos-caracteres", 60_000);
    private AuthService service;

    @BeforeEach
    void preparar() {
        service = new AuthService(usuarios, encoder, jwt);
    }

    @Test
    void registrarGuardaHashYRolUser() {
        when(usuarios.findByEmailIgnoreCase("ana@mail.com")).thenReturn(Optional.empty());
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse r = service.registrar(new RegistroRequest("Ana", "ana@mail.com", "secreto1"));

        assertEquals(Rol.USER, r.rol());
        assertEquals("ana@mail.com", jwt.extraerEmail(r.token()));
    }

    @Test
    void registrarNoGuardaLaContrasenaEnTextoPlano() {
        when(usuarios.findByEmailIgnoreCase("ana@mail.com")).thenReturn(Optional.empty());
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        service.registrar(new RegistroRequest("Ana", "ana@mail.com", "secreto1"));

        org.mockito.ArgumentCaptor<Usuario> captor = org.mockito.ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(captor.capture());
        assertNotEquals("secreto1", captor.getValue().getPassword());
        assertEquals(true, encoder.matches("secreto1", captor.getValue().getPassword()));
    }

    @Test
    void registrarConEmailRepetidoLanzaExcepcion() {
        when(usuarios.findByEmailIgnoreCase("ana@mail.com"))
                .thenReturn(Optional.of(new Usuario("Ana", "ana@mail.com", "h", Rol.USER)));

        assertThrows(RecursoDuplicadoException.class,
                () -> service.registrar(new RegistroRequest("Ana", "ana@mail.com", "secreto1")));
        verify(usuarios, never()).save(any(Usuario.class));
    }

    @Test
    void loginCorrectoDevuelveToken() {
        Usuario u = new Usuario("Ana", "ana@mail.com", encoder.encode("secreto1"), Rol.USER);
        when(usuarios.findByEmailIgnoreCase("ana@mail.com")).thenReturn(Optional.of(u));

        AuthResponse r = service.login(new LoginRequest("ana@mail.com", "secreto1"));

        assertEquals("ana@mail.com", jwt.extraerEmail(r.token()));
    }

    @Test
    void loginConContrasenaIncorrectaLanzaExcepcion() {
        Usuario u = new Usuario("Ana", "ana@mail.com", encoder.encode("secreto1"), Rol.USER);
        when(usuarios.findByEmailIgnoreCase("ana@mail.com")).thenReturn(Optional.of(u));

        assertThrows(CredencialesInvalidasException.class,
                () -> service.login(new LoginRequest("ana@mail.com", "otra")));
    }

    @Test
    void loginConEmailInexistenteLanzaLaMismaExcepcion() {
        when(usuarios.findByEmailIgnoreCase("nadie@mail.com")).thenReturn(Optional.empty());

        assertThrows(CredencialesInvalidasException.class,
                () -> service.login(new LoginRequest("nadie@mail.com", "x")));
    }
}
