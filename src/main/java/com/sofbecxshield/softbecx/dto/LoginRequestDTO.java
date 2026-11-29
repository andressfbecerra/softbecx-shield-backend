package com.sofbecxshield.softbecx.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginRequestDTO {

    @NotBlank(message = "El correo electronico es obligatorio.")
    @Email(message = "El correo electronico no es valido.")
    private String correo;

    @NotBlank(message = "La contrasena es obligatoria.")
    private String password;

    public LoginRequestDTO() {
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}