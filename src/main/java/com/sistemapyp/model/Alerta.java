package com.sistemapyp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * ENTIDAD JPA: Alerta (Alertas preventivas emitidas por el personal de salud)
 * ============================================================================
 */
@Entity
@Table(name = "alerta")
public class Alerta implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_alerta")
    private Long idAlerta;

    @Column(name = "id_usuario", length = 30, nullable = false)
    private String idUsuario;

    @Column(name = "mensaje", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "El mensaje de la alerta es obligatorio.")
    @Size(min = 5, max = 500, message = "El mensaje debe tener entre 5 y 500 caracteres.")
    private String mensaje;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "hora", nullable = false)
    private LocalTime hora;

    @Column(name = "nivel", length = 30, nullable = false)
    @NotBlank(message = "El nivel de prioridad es obligatorio.")
    private String nivel;

    public Alerta() {
    }

    public Alerta(String idUsuario, String mensaje, LocalDate fecha, LocalTime hora, String nivel) {
        this.idUsuario = idUsuario;
        this.mensaje = mensaje;
        this.fecha = fecha;
        this.hora = hora;
        this.nivel = nivel;
    }

    public Long getIdAlerta() {
        return idAlerta;
    }

    public void setIdAlerta(Long idAlerta) {
        this.idAlerta = idAlerta;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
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

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }
}
