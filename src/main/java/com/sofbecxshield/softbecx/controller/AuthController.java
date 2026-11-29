package com.sofbecxshield.softbecx.controller;

import com.sofbecxshield.softbecx.dto.AuthRespuestaDTO;
import com.sofbecxshield.softbecx.dto.LoginRequestDTO;
import com.sofbecxshield.softbecx.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthRespuestaDTO> iniciarSesion(
            @Valid @RequestBody LoginRequestDTO datos) {

        AuthRespuestaDTO respuesta = authService.iniciarSesion(datos);

        return ResponseEntity.status(HttpStatus.OK).body(respuesta);
    }
}