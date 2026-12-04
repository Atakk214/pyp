package com.sistemapyp.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * SENA - CENTRO MINERO | REGIONAL BOYACÁ
 * TECNÓLOGO EN ANÁLISIS Y DESARROLLO DE SOFTWARE (ADSO) - FICHA: 3336045
 *
 * EVIDENCIA: GA7-220501096-AA3-EV02
 * ENTIDAD JPA: Usuario (Pacientes y Personal de Salud)
 * ============================================================================
 */
@Entity
@Table(name = "usuario")
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "id_usuario", length = 30, nullable = false)
    @NotBlank(message = "El número de documento es obligatorio.")
    @Size(min = 4, max = 20, message = "El documento debe tener entre 4 y 20 caracteres.")
    @Pattern(regexp = "^[0-9]+$", message = "El documento debe contener únicamente dígitos numéricos.")
    private String idUsuario;

    @Column(name = "nombre", length = 120, nullable = false)
    @NotBlank(message = "El nombre completo es obligatorio.")
    @Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres.")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s.]+$",
             message = "El nombre no debe contener números ni caracteres especiales (@, #, $, %, etc.).")
    private String nombre;

    @Column(name = "fecha_nacimiento")
    @NotNull(message = "La fecha de nacimiento es obligatoria.")
    @Past(message = "La fecha de nacimiento debe ser anterior a la fecha actual.")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaNacimiento;

    @Column(name = "sexo", length = 30)
    @NotBlank(message = "Debe seleccionar el género / sexo biológico.")
    private String sexo;

    @Column(name = "edad", nullable = false)
    @NotNull(message = "La edad es obligatoria.")
    @Min(value = 0, message = "La edad mínima permitida es 0 años.")
    @Max(value = 120, message = "La edad máxima permitida es 120 años.")
    private Integer edad;

    @Column(name = "telefono", length = 30)
    @NotBlank(message = "El teléfono de contacto es obligatorio.")
    @Pattern(regexp = "^[0-9]{7,15}$",
             message = "El teléfono debe tener entre 7 y 15 dígitos numéricos (sin letras ni símbolos).")
    private String telefono;

    @Column(name = "correo", length = 120)
    @NotBlank(message = "El correo electrónico es obligatorio.")
    @Email(message = "Ingrese un correo electrónico válido (ejemplo: usuario@correo.com).")
    @Size(max = 120, message = "El correo no puede superar los 120 caracteres.")
    private String correo;

    @Column(name = "pais", length = 80)
    @NotBlank(message = "El país de residencia es obligatorio.")
    @Size(min = 2, max = 80, message = "El país debe tener entre 2 y 80 caracteres.")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s]+$",
             message = "El país solo debe contener letras y espacios.")
    private String pais;

    @Column(name = "username", length = 50, unique = true)
    @NotBlank(message = "El nombre de usuario es obligatorio.")
    @Size(min = 4, max = 50, message = "El nombre de usuario debe tener entre 4 y 50 caracteres.")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$",
             message = "El nombre de usuario no admite espacios ni caracteres especiales (@, #, $, %, <, >).")
    private String username;

    @JsonIgnore
    @Column(name = "password", length = 120)
    private String password;

    @Column(name = "tipo_usuario", length = 30, nullable = false)
    @NotBlank(message = "El rol en el sistema es obligatorio.")
    @Pattern(regexp = "PACIENTE|PERSONAL_SALUD",
             message = "El tipo de usuario debe ser exactamente 'PACIENTE' o 'PERSONAL_SALUD'.")
    private String tipoUsuario;

    public Usuario() {
    }

    /**
     * Constructor compatible con pruebas unitarias de versiones previas.
     */
    public Usuario(String idUsuario, String nombre, String sexo, Integer edad,
                   String telefono, String pais, String tipoUsuario) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.sexo = sexo;
        this.edad = edad;
        this.telefono = telefono;
        this.pais = pais;
        this.tipoUsuario = tipoUsuario;
        this.fechaNacimiento = LocalDate.of(2000, 1, 1);
        this.correo = "usuario" + idUsuario + "@sistemapyp.edu.co";
        this.username = "user" + idUsuario;
        this.password = "1234";
    }

    public Usuario(String idUsuario, String nombre, LocalDate fechaNacimiento, String sexo,
                   Integer edad, String telefono, String correo, String pais,
                   String username, String password, String tipoUsuario) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.fechaNacimiento = fechaNacimiento;
        this.sexo = sexo;
        this.edad = edad;
        this.telefono = telefono;
        this.correo = correo;
        this.pais = pais;
        this.username = username;
        this.password = password;
        this.tipoUsuario = tipoUsuario;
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

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Usuario usuario = (Usuario) o;
        return Objects.equals(idUsuario, usuario.idUsuario);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUsuario);
    }
}
