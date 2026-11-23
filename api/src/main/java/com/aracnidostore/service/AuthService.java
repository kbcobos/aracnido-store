package com.aracnidostore.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aracnidostore.dto.AuthResponse;
import com.aracnidostore.dto.LoginRequest;
import com.aracnidostore.dto.RegistroRequest;
import com.aracnidostore.exception.CredencialesInvalidasException;
import com.aracnidostore.exception.RecursoDuplicadoException;
import com.aracnidostore.model.Rol;
import com.aracnidostore.model.Usuario;
import com.aracnidostore.repository.UsuarioRepository;
import com.aracnidostore.security.JwtService;

/** Registro y login. La contraseña se guarda hasheada con BCrypt. */
@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    /** Todo registro público crea un USER; el ADMIN solo se crea desde DataLoader. */
    @Transactional
    public AuthResponse registrar(RegistroRequest req) {
        String email = req.email().trim();
        if (usuarios.findByEmailIgnoreCase(email).isPresent()) {
            throw new RecursoDuplicadoException("Ya existe un usuario con el email " + email);
        }
        Usuario u = usuarios.save(new Usuario(req.nombre().trim(), email,
                encoder.encode(req.password()), Rol.USER));
        return respuesta(u);
    }

    /** Mismo error para email inexistente y contraseña incorrecta (no revela cuál falló). */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        Usuario u = usuarios.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(CredencialesInvalidasException::new);
        if (!encoder.matches(req.password(), u.getPassword())) {
            throw new CredencialesInvalidasException();
        }
        return respuesta(u);
    }

    @Transactional(readOnly = true)
    public AuthResponse perfil(String email) {
        Usuario u = usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(CredencialesInvalidasException::new);
        return respuesta(u);
    }

    private AuthResponse respuesta(Usuario u) {
        return new AuthResponse(jwt.generarToken(u), u.getId(), u.getNombre(), u.getEmail(), u.getRol());
    }
}
