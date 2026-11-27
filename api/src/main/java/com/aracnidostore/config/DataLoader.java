package com.aracnidostore.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.aracnidostore.model.Categoria;
import com.aracnidostore.model.Producto;
import com.aracnidostore.repository.CategoriaRepository;
import com.aracnidostore.model.Rol;
import com.aracnidostore.model.Usuario;
import com.aracnidostore.repository.ProductoRepository;
import com.aracnidostore.repository.UsuarioRepository;

/**
 * Carga datos de ejemplo la primera vez (si las tablas están vacías).
 * Se ejecuta al arrancar la app; si ya hay datos, no hace nada.
 */
@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner cargarDatosIniciales(CategoriaRepository categorias,
                                           ProductoRepository productos) {
        return args -> {
            if (categorias.count() > 0 || productos.count() > 0) {
                return;
            }
            Categoria trajes = categorias.save(new Categoria("Trajes"));
            Categoria gadgets = categorias.save(new Categoria("Gadgets"));
            Categoria coleccion = categorias.save(new Categoria("Coleccionables"));

            productos.saveAll(List.of(
                new Producto("Lanzarredes Mecánico", "Lanzarredes de muñeca con cartuchos recargables",
                        new BigDecimal("45000.00"), 15, "img/lanzarredes.jpg", gadgets),
                new Producto("Traje Arácnido Clásico", "Traje rojo y azul, talle ajustable",
                        new BigDecimal("89000.00"), 8, "img/traje.jpg", trajes),
                new Producto("Máscara Arácnida", "Máscara con lentes ajustables",
                        new BigDecimal("22000.00"), 20, "img/mascara.jpg", trajes),
                new Producto("Cartucho de Telaraña x3", "Pack de 3 cartuchos de repuesto",
                        new BigDecimal("9500.00"), 3, "img/cartucho.jpg", gadgets),
                new Producto("Figura Coleccionable Arácnido", "Figura articulada de 30 cm",
                        new BigDecimal("35000.00"), 12, "img/figura.jpg", coleccion)
            ));
            System.out.println(">>> Datos de ejemplo cargados (3 categorías, 5 productos)");
        };
    }

    /**
     * Crea el usuario ADMIN (y un cliente de prueba) si no existen. Es
     * independiente del catálogo: corre siempre y no duplica por email.
     * Credenciales del admin: aracnido.admin.email / aracnido.admin.password.
     */
    @Bean
    CommandLineRunner cargarUsuariosIniciales(UsuarioRepository usuarios, PasswordEncoder encoder,
            @Value("${aracnido.admin.email}") String adminEmail,
            @Value("${aracnido.admin.password}") String adminPassword) {
        return args -> {
            if (usuarios.findByEmailIgnoreCase(adminEmail).isEmpty()) {
                usuarios.save(new Usuario("Administrador", adminEmail,
                        encoder.encode(adminPassword), Rol.ADMIN));
                System.out.println(">>> Usuario ADMIN creado: " + adminEmail);
            }
            String demo = "peter@dailybugle.com";
            if (usuarios.findByEmailIgnoreCase(demo).isEmpty()) {
                usuarios.save(new Usuario("Peter Parker", demo,
                        encoder.encode("peter1234"), Rol.USER));
                System.out.println(">>> Usuario demo creado: " + demo);
            }
        };
    }
}
