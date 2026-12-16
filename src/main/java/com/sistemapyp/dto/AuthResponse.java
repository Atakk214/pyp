package com.sistemapyp.dto;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * DTO DE SALIDA: AuthResponse
 * ============================================================================
 * Estructura estándar de respuesta JSON para los endpoints de registro
 * e inicio de sesión (/api/v1/auth/registro y /api/v1/auth/login).
 */
public class AuthResponse {

    private boolean autenticado;
    private String mensaje;
    private UsuarioResumenDto usuario;

    public AuthResponse() {
    }

    public AuthResponse(boolean autenticado, String mensaje, UsuarioResumenDto usuario) {
        this.autenticado = autenticado;
        this.mensaje = mensaje;
        this.usuario = usuario;
    }

    public boolean isAutenticado() {
        return autenticado;
    }

    public void setAutenticado(boolean autenticado) {
        this.autenticado = autenticado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public UsuarioResumenDto getUsuario() {
        return usuario;
    }

    public void setUsuario(UsuarioResumenDto usuario) {
        this.usuario = usuario;
    }
}
