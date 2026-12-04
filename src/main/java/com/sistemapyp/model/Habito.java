package com.sistemapyp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * ENTIDAD JPA: Habito (Hábitos saludables registrados en MySQL)
 * ============================================================================
 */
@Entity
@Table(name = "habito")
public class Habito implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_habito")
    private Long idHabito;

    @Column(name = "id_usuario", length = 30, nullable = false)
    private String idUsuario;

    @Column(name = "habito", length = 150, nullable = false)
    @NotBlank(message = "La descripción del hábito saludable es obligatoria.")
    @Size(min = 3, max = 150, message = "El hábito debe tener entre 3 y 150 caracteres.")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ0-9\\s.,()-]+$",
             message = "El hábito contiene caracteres especiales no permitidos.")
    private String habito;

    @Column(name = "frecuencia", length = 50, nullable = false)
    @NotBlank(message = "La frecuencia del hábito es obligatoria.")
    @Size(min = 2, max = 50, message = "La frecuencia debe tener entre 2 y 50 caracteres.")
    private String frecuencia;

    public Habito() {
    }

    public Habito(String idUsuario, String habito, String frecuencia) {
        this.idUsuario = idUsuario;
        this.habito = habito;
        this.frecuencia = frecuencia;
    }

    public Long getIdHabito() {
        return idHabito;
    }

    public void setIdHabito(Long idHabito) {
        this.idHabito = idHabito;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getHabito() {
        return habito;
    }

    public void setHabito(String habito) {
        this.habito = habito;
    }

    public String getFrecuencia() {
        return frecuencia;
    }

    public void setFrecuencia(String frecuencia) {
        this.frecuencia = frecuencia;
    }
}
