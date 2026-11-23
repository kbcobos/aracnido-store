package com.aracnidostore.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aracnidostore.dto.AuthResponse;
import com.aracnidostore.dto.LoginRequest;
import com.aracnidostore.dto.RegistroRequest;
import com.aracnidostore.service.AuthService;

import jakarta.validation.Valid;

/** Endpoints públicos de autenticación: /api/auth (salvo /me, que pide token). */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    // POST /api/auth/register -> 201 (+ token), 400 datos inválidos, 409 email repetido
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(req));
    }

    // POST /api/auth/login -> 200 (+ token), 401 credenciales incorrectas
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req);
    }

    // GET /api/auth/me -> datos del usuario del token (401 sin token)
    @GetMapping("/me")
    public AuthResponse me(@AuthenticationPrincipal UserDetails usuario) {
        return service.perfil(usuario.getUsername());
    }
}
