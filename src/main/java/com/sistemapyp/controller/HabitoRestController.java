package com.sistemapyp.controller;

import com.sistemapyp.model.Habito;
import com.sistemapyp.service.HabitoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * CONTROLADOR REST DE HÁBITOS SALUDABLES: /api/v1/habitos
 * ============================================================================
 * Expone en formato JSON los servicios existentes de HabitoService para
 * consultar, registrar y eliminar hábitos saludables desde React.
 *
 * Limitación académica: este prototipo local todavía no implementa autorización
 * por rol ni tokens JWT en el servidor sobre las rutas de dominio.
 */
@RestController
@RequestMapping("/api/v1/habitos")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class HabitoRestController {

    private final HabitoService habitoService;

    public HabitoRestController(HabitoService habitoService) {
        this.habitoService = habitoService;
    }

    /**
     * Consulta los hábitos saludables registrados por un usuario.
     * GET /api/v1/habitos/usuario/{idUsuario}
     */
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<Habito>> listarPorUsuario(@PathVariable("idUsuario") String idUsuario) {
        return ResponseEntity.ok(habitoService.listarPorUsuario(idUsuario));
    }

    /**
     * Registra un nuevo hábito saludable para un paciente.
     * POST /api/v1/habitos
     */
    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody Habito habito) {
        if (habito.getIdUsuario() == null || habito.getIdUsuario().trim().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("timestamp", LocalDateTime.now());
            error.put("status", HttpStatus.BAD_REQUEST.value());
            error.put("mensaje", "El identificador del usuario es obligatorio.");
            return ResponseEntity.badRequest().body(error);
        }

        habito.setIdUsuario(habito.getIdUsuario().trim());
        Habito guardado = habitoService.guardar(habito);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    /**
     * Elimina un hábito saludable por su identificador.
     * DELETE /api/v1/habitos/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Long id) {
        habitoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Captura errores de validación (@Valid) y responde HTTP 400 BAD REQUEST
     * con el detalle de cada campo erróneo en español.
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, Object> manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, Object> respuesta = new HashMap<>();
        Map<String, String> errores = new HashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            errores.put(err.getField(), err.getDefaultMessage());
        }
        respuesta.put("status", HttpStatus.BAD_REQUEST.value());
        respuesta.put("mensaje", "Verifique los datos ingresados para el hábito.");
        respuesta.put("errores", errores);
        return respuesta;
    }
}
