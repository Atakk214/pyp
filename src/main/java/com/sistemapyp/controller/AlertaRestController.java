package com.sistemapyp.controller;

import com.sistemapyp.model.Alerta;
import com.sistemapyp.service.AlertaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * CONTROLADOR REST DE ALERTAS PREVENTIVAS (SOLO CONSULTA): /api/v1/alertas
 * ============================================================================
 * Expone únicamente la consulta de alertas existentes en base de datos.
 * De acuerdo con las reglas del Sistema PyP, las alertas pertenecen al sistema
 * y no son emitidas manualmente desde la interfaz del personal de salud.
 *
 * Limitación académica: este prototipo local todavía no implementa autorización
 * por rol ni tokens JWT en el servidor.
 */
@RestController
@RequestMapping("/api/v1/alertas")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class AlertaRestController {

    private final AlertaService alertaService;

    public AlertaRestController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    /**
     * Consulta las alertas preventivas registradas para un usuario.
     * GET /api/v1/alertas/usuario/{idUsuario}
     */
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<Alerta>> listarPorUsuario(@PathVariable("idUsuario") String idUsuario) {
        return ResponseEntity.ok(alertaService.listarAlertasPorUsuario(idUsuario));
    }
}
