package com.aracnidostore.dto;

import com.aracnidostore.model.Rol;

/** Respuesta de login/registro: el token JWT y los datos básicos del usuario. */
public record AuthResponse(String token, Long id, String nombre, String email, Rol rol) {
}
