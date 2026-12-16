package com.sistemapyp.dto;

import com.sistemapyp.model.Usuario;

import java.time.LocalDate;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * DTO DE SALIDA: UsuarioResumenDto
 * ============================================================================
 * Contiene únicamente los datos seguros del usuario que la API puede devolver
 * en formato JSON. Nunca incluye la contraseña ni su hash.
 */
public class UsuarioResumenDto {

    private String idUsuario;
    private String nombre;
    private LocalDate fechaNacimiento;
    private String sexo;
    private Integer edad;
    private String telefono;
    private String correo;
    private String pais;
    private String username;
    private String tipoUsuario;

    public UsuarioResumenDto() {
    }

    /**
     * Convierte una entidad Usuario de la base de datos en un DTO seguro
     * listo para enviar en la respuesta JSON de la API REST.
     */
    public static UsuarioResumenDto desdeEntidad(Usuario usuario) {
        UsuarioResumenDto dto = new UsuarioResumenDto();
        dto.setIdUsuario(usuario.getIdUsuario());
        dto.setNombre(usuario.getNombre());
        dto.setFechaNacimiento(usuario.getFechaNacimiento());
        dto.setSexo(usuario.getSexo());
        dto.setEdad(usuario.getEdad());
        dto.setTelefono(usuario.getTelefono());
        dto.setCorreo(usuario.getCorreo());
        dto.setPais(usuario.getPais());
        dto.setUsername(usuario.getUsername());
        dto.setTipoUsuario(usuario.getTipoUsuario());
        return dto;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public Integer getEdad() {
        return edad;
    }

    public void setEdad(Integer edad) {
        this.edad = edad;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }
}
