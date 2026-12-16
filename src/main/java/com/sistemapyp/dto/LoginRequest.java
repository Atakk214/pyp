package com.sistemapyp.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * DTO DE ENTRADA: LoginRequest
 * ============================================================================
 * Representa las credenciales JSON enviadas al endpoint POST /api/v1/auth/login.
 * Permite iniciar sesión usando el nombre de usuario (username) o el documento.
 */
public class LoginRequest {

    @NotBlank(message = "Debe ingresar su nombre de usuario o número de documento.")
    private String identificador;

    @NotBlank(message = "Debe ingresar su contraseña.")
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String identificador, String password) {
        this.identificador = identificador;
        this.password = password;
    }

    public String getIdentificador() {
        return identificador;
    }

    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
