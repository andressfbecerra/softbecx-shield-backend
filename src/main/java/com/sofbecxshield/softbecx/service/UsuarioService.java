package com.sofbecxshield.softbecx.service;

import com.sofbecxshield.softbecx.dto.UsuarioRegistroDTO;
import com.sofbecxshield.softbecx.dto.UsuarioRespuestaDTO;
import com.sofbecxshield.softbecx.model.Usuario;
import com.sofbecxshield.softbecx.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private String normalizarCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException(
                    "El correo electronico es obligatorio.");
        }

        return correo.trim().toLowerCase();
    }

    public List<UsuarioRespuestaDTO> listarUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .map(UsuarioRespuestaDTO::new)
                .toList();
    }

    public Optional<UsuarioRespuestaDTO> buscarUsuarioPorId(
            Integer id) {

        return usuarioRepository.findById(id)
                .map(UsuarioRespuestaDTO::new);
    }

    public UsuarioRespuestaDTO guardarUsuario(
            UsuarioRegistroDTO datos) {

        String correo = normalizarCorreo(datos.getCorreo());

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException(
                    "El correo electronico ya esta registrado.");
        }

        Usuario usuario = new Usuario();

        usuario.setNombre(datos.getNombre().trim());
        usuario.setApellido(datos.getApellido().trim());
        usuario.setCorreo(correo);
        usuario.setPasswordHash(
                passwordEncoder.encode(datos.getPassword()));

        usuario.setRol("CLIENTE");
        usuario.setEstado((byte) 1);

        Usuario usuarioGuardado =
                usuarioRepository.save(usuario);

        return new UsuarioRespuestaDTO(usuarioGuardado);
    }

    public UsuarioRespuestaDTO actualizarUsuario(
            Integer id, UsuarioRespuestaDTO datos) {

        Optional<Usuario> usuarioExistente =
                usuarioRepository.findById(id);

        if (usuarioExistente.isEmpty()) {
            return null;
        }

        Usuario usuarioActual = usuarioExistente.get();
        String correo = normalizarCorreo(datos.getCorreo());

        Optional<Usuario> usuarioConCorreo =
                usuarioRepository.findByCorreo(correo);

        if (usuarioConCorreo.isPresent()
                && !usuarioConCorreo.get().getIdUsuario().equals(id)) {
            throw new IllegalArgumentException(
                    "El correo electronico ya pertenece a otro usuario.");
        }

        usuarioActual.setNombre(datos.getNombre().trim());
        usuarioActual.setApellido(datos.getApellido().trim());
        usuarioActual.setCorreo(correo);
        usuarioActual.setEstado(datos.getEstado());

        Usuario usuarioActualizado =
                usuarioRepository.save(usuarioActual);

        return new UsuarioRespuestaDTO(usuarioActualizado);
    }

    public void eliminarUsuario(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "No existe el usuario con ID: " + id);
        }

        usuarioRepository.deleteById(id);
    }
}