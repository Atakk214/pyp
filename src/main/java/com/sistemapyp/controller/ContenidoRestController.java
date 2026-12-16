package com.sistemapyp.controller;

import com.sistemapyp.model.Contenido;
import com.sistemapyp.service.AlertaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * CONTROLADOR REST DE EDUCACIÓN EN SALUD: /api/v1/contenidos
 * ============================================================================
 * Expone en formato JSON el material educativo de Promoción y Prevención
 * almacenado en la tabla 'contenido' mediante el servicio existente.
 */
@RestController
@RequestMapping("/api/v1/contenidos")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class ContenidoRestController {

    private final AlertaService alertaService;

    public ContenidoRestController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    /**
     * Lista todo el material educativo de promoción y prevención en salud.
     * GET /api/v1/contenidos
     */
    @GetMapping
    public ResponseEntity<List<Contenido>> listarTodos() {
        return ResponseEntity.ok(alertaService.listarContenidosEducativos());
    }
}
