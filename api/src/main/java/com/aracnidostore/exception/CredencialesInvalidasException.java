package com.aracnidostore.exception;

/** Email o contraseña incorrectos al hacer login. Se traduce a HTTP 401. */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Email o contraseña incorrectos");
    }
}
