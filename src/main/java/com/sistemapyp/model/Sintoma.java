package com.sistemapyp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * ENTIDAD JPA: Sintoma (Registro clínico de síntomas en MySQL)
 * ============================================================================
 */
@Entity
@Table(name = "sintoma")
public class Sintoma implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sintoma")
    private Long idSintoma;

    @Column(name = "id_usuario", length = 30, nullable = false)
    private String idUsuario;

    @Column(name = "sintoma", length = 150, nullable = false)
    @NotBlank(message = "El nombre o descripción del síntoma es obligatorio.")
    @Size(min = 3, max = 150, message = "El síntoma debe tener entre 3 y 150 caracteres.")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ0-9\\s.,()-]+$",
             message = "El síntoma contiene caracteres especiales no permitidos (@, #, $, %, <, >).")
    private String sintoma;

    @Column(name = "fecha", nullable = false)
    @NotNull(message = "La fecha del síntoma es obligatoria.")
    @PastOrPresent(message = "La fecha del síntoma no puede ser una fecha futura.")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fecha;

    @Column(name = "hora", nullable = false)
    @NotNull(message = "La hora del registro es obligatoria.")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime hora;

    @Column(name = "intensidad", nullable = false)
    @NotNull(message = "La intensidad del síntoma es obligatoria.")
    @Min(value = 0, message = "La intensidad mínima permitida es 0.")
    @Max(value = 10, message = "La intensidad máxima permitida es 10.")
    private Integer intensidad;

    @Column(name = "observaciones", length = 500)
    @Size(max = 500, message = "Las observaciones no deben superar los 500 caracteres.")
    @Pattern(regexp = "^$|^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ0-9\\s.,;:()-]+$",
             message = "Las observaciones contienen caracteres especiales no permitidos.")
    private String observaciones;

    public Sintoma() {
    }

    public Sintoma(String idUsuario, String sintoma, LocalDate fecha, LocalTime hora,
                   Integer intensidad, String observaciones) {
        this.idUsuario = idUsuario;
        this.sintoma = sintoma;
        this.fecha = fecha;
        this.hora = hora;
        this.intensidad = intensidad;
        this.observaciones = observaciones;
    }

    public Long getIdSintoma() {
        return idSintoma;
    }

    public void setIdSintoma(Long idSintoma) {
        this.idSintoma = idSintoma;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getSintoma() {
        return sintoma;
    }

    public void setSintoma(String sintoma) {
        this.sintoma = sintoma;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public Integer getIntensidad() {
        return intensidad;
    }

    public void setIntensidad(Integer intensidad) {
        this.intensidad = intensidad;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
