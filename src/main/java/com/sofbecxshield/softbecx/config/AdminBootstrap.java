package com.sofbecxshield.softbecx.config;

import com.sofbecxshield.softbecx.model.Usuario;
import com.sofbecxshield.softbecx.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_NOMBRE:}")
    private String nombre;

    @Value("${ADMIN_APELLIDO:}")
    private String apellido;

    @Value("${ADMIN_CORREO:}")
    private String correo;

    @Value("${ADMIN_PASSWORD:}")
    private String password;

    public AdminBootstrap(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (usuarioRepository.existsByRol("ADMIN")) {
            System.out.println(
                "Ya existe un administrador. No se creo otra cuenta."
            );
            return;
        }

        if (nombre.isBlank()
                || apellido.isBlank()
                || correo.isBlank()
                || password.isBlank()) {
            throw new IllegalStateException(
                "Faltan las variables de entorno necesarias para crear "
                + "el primer administrador."
            );
        }

        if (password.length() < 12) {
            throw new IllegalStateException(
                "La contrasena inicial del administrador debe tener "
                + "al menos 12 caracteres."
            );
        }

        String correoNormalizado = correo.trim().toLowerCase();

        if (usuarioRepository.existsByCorreo(correoNormalizado)) {
            throw new IllegalStateException(
                "El correo configurado para el administrador ya esta "
                + "registrado con otra cuenta."
            );
        }

        Usuario administrador = new Usuario();

        administrador.setNombre(nombre.trim());
        administrador.setApellido(apellido.trim());
        administrador.setCorreo(correoNormalizado);
        administrador.setPasswordHash(passwordEncoder.encode(password));
        administrador.setRol("ADMIN");
        administrador.setEstado((byte) 1);

        usuarioRepository.save(administrador);

        System.out.println(
            "Primer administrador creado correctamente."
        );
    }
}