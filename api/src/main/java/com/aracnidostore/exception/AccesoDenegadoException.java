package com.aracnidostore.exception;

/** El usuario está autenticado pero no puede acceder a ese recurso (p. ej. pedido ajeno). HTTP 403. */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
