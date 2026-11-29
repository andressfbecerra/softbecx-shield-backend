package com.sofbecxshield.softbecx.service;

import com.sofbecxshield.softbecx.dto.AuthRespuestaDTO;
import com.sofbecxshield.softbecx.dto.LoginRequestDTO;
import com.sofbecxshield.softbecx.dto.UsuarioRespuestaDTO;
import com.sofbecxshield.softbecx.model.Usuario;
import com.sofbecxshield.softbecx.repository.UsuarioRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final long DURACION_TOKEN_MINUTOS = 15;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public AuthRespuestaDTO iniciarSesion(LoginRequestDTO datos) {

        String correo = datos.getCorreo().trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new BadCredentialsException(
                        "Credenciales invalidas o cuenta inactiva."
                ));

        if (usuario.getEstado() == null || usuario.getEstado() != 1) {
            throw new BadCredentialsException(
                    "Credenciales invalidas o cuenta inactiva."
            );
        }

        if (!passwordEncoder.matches(
                datos.getPassword(),
                usuario.getPasswordHash())) {

            throw new BadCredentialsException(
                    "Credenciales invalidas o cuenta inactiva."
            );
        }

        Instant ahora = Instant.now();
        Instant expiracion = ahora.plus(
                DURACION_TOKEN_MINUTOS,
                ChronoUnit.MINUTES
        );

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("softbecx-shield")
                .issuedAt(ahora)
                .expiresAt(expiracion)
                .subject(usuario.getCorreo())
                .claim("userId", usuario.getIdUsuario())
                .claim("rol", usuario.getRol())
                .claim("roles", List.of("ROLE_" + usuario.getRol()))
                .build();

        JwsHeader encabezado = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(encabezado, claims)
        ).getTokenValue();

        return new AuthRespuestaDTO(
                token,
                DURACION_TOKEN_MINUTOS * 60,
                new UsuarioRespuestaDTO(usuario)
        );
    }
}