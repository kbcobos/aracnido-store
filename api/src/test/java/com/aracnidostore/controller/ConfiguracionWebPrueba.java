package com.aracnidostore.controller;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import com.aracnidostore.config.SecurityConfig;
import com.aracnidostore.security.JwtAuthenticationFilter;
import com.aracnidostore.security.JwtService;
import com.aracnidostore.security.RestSecurityErrorHandler;

/**
 * Configuración común de los tests de controladores: suma la seguridad real
 * (SecurityConfig, filtro JWT y manejo de errores 401/403) y una clave JWT de
 * prueba. @WebMvcTest solo carga los controladores, así que esto se agrega aparte.
 * Cada test que la use debe declarar @MockBean UsuarioDetailsService.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class, RestSecurityErrorHandler.class, JwtService.class })
@TestPropertySource(properties = {
        "jwt.secret=clave-de-prueba-con-mas-de-treinta-y-dos-caracteres",
        "jwt.expiration=60000"
})
public @interface ConfiguracionWebPrueba {
}
