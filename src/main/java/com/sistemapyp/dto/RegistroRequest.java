package com.sistemapyp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * DTO DE ENTRADA: RegistroRequest
 * ============================================================================
 * Representa los datos JSON que envía un cliente (Postman o React) al endpoint
 * POST /api/v1/auth/registro para crear una nueva cuenta pública.
 *
 * Nota de seguridad: no incluye el campo tipoUsuario porque todo registro
 * público en el sistema se crea automáticamente con rol PACIENTE.
 */
public class RegistroRequest {

    @NotBlank(message = "El número de documento es obligatorio.")
    @Size(min = 4, max = 20, message = "El documento debe tener entre 4 y 20 caracteres.")
    @Pattern(regexp = "^[0-9]+$", message = "El documento debe contener únicamente dígitos numéricos.")
    private String idUsuario;

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres.")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s.]+$",
             message = "El nombre no debe contener números ni caracteres especiales.")
    private String nombre;

    @NotNull(message = "La fecha de nacimiento es obligatoria.")
    @Past(message = "La fecha de nacimiento debe ser anterior a la fecha actual.")
    private LocalDate fechaNacimiento;

    @NotBlank(message = "Debe seleccionar el género / sexo biológico.")
    @Pattern(regexp = "FEMENINO|MASCULINO|OTRO",
             message = "El sexo debe ser 'FEMENINO', 'MASCULINO' o 'OTRO'.")
    private String sexo;

    @NotNull(message = "La edad es obligatoria.")
    @Min(value = 0, message = "La edad mínima permitida es 0 años.")
    @Max(value = 120, message = "La edad máxima permitida es 120 años.")
    private Integer edad;

    @NotBlank(message = "El teléfono de contacto es obligatorio.")
    @Pattern(regexp = "^[0-9]{7,15}$",
             message = "El teléfono debe tener entre 7 y 15 dígitos numéricos.")
    private String telefono;

    @NotBlank(message = "El correo electrónico es obligatorio.")
    @Email(message = "Ingrese un correo electrónico válido (ejemplo: usuario@correo.com).")
    @Size(max = 120, message = "El correo no puede superar los 120 caracteres.")
    private String correo;

    @NotBlank(message = "El país de residencia es obligatorio.")
    @Size(min = 2, max = 80, message = "El país debe tener entre 2 y 80 caracteres.")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s]+$",
             message = "El país solo debe contener letras y espacios.")
    private String pais;

    @NotBlank(message = "El nombre de usuario es obligatorio.")
    @Size(min = 4, max = 50, message = "El nombre de usuario debe tener entre 4 y 50 caracteres.")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$",
             message = "El nombre de usuario no admite espacios ni caracteres especiales.")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Size(min = 4, max = 50, message = "La contraseña debe tener entre 4 y 50 caracteres.")
    private String password;

    @NotBlank(message = "Debe confirmar la contraseña.")
    private String confirmarPassword;

    public RegistroRequest() {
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmarPassword() {
        return confirmarPassword;
    }

    public void setConfirmarPassword(String confirmarPassword) {
        this.confirmarPassword = confirmarPassword;
    }
}
