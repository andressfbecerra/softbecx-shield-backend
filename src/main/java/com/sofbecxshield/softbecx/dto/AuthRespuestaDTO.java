package com.sofbecxshield.softbecx.dto;

public class AuthRespuestaDTO {

    private String accessToken;
    private String tokenType;
    private long expiresIn;
    private UsuarioRespuestaDTO usuario;

    public AuthRespuestaDTO() {
    }

    public AuthRespuestaDTO(
            String accessToken,
            long expiresIn,
            UsuarioRespuestaDTO usuario) {

        this.accessToken = accessToken;
        this.tokenType = "Bearer";
        this.expiresIn = expiresIn;
        this.usuario = usuario;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public UsuarioRespuestaDTO getUsuario() {
        return usuario;
    }

    public void setUsuario(UsuarioRespuestaDTO usuario) {
        this.usuario = usuario;
    }
}