package com.aracnidostore.dto;

import com.aracnidostore.model.Rol;
import com.aracnidostore.model.Usuario;

/** JSON que sale al consultar un usuario (nunca incluye la contraseña). */
public record UsuarioResponse(Long id, String nombre, String email, Rol rol) {

    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol());
    }
}
