package com.sistemapyp.controller;

import com.sistemapyp.dto.AuthResponse;
import com.sistemapyp.dto.LoginRequest;
import com.sistemapyp.dto.RegistroRequest;
import com.sistemapyp.dto.UsuarioResumenDto;
import com.sistemapyp.model.Usuario;
import com.sistemapyp.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * EVIDENCIA: GA7-220501096-AA5-EV01
 * CONTROLADOR REST DE AUTENTICACIÓN: /api/v1/auth
 * ============================================================================
 * Expone los servicios web REST en formato JSON para:
 * 1. Registro público de nuevos pacientes (POST /api/v1/auth/registro).
 * 2. Inicio de sesión con respuesta satisfactoria o de error (POST /api/v1/auth/login).
 *
 * Reutiliza la lógica de negocio y el hash BCrypt de UsuarioService.
 */
@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class AuthRestController {

    private static final String ROL_PUBLICO_DEFECTO = "PACIENTE";

    private final UsuarioService usuarioService;

    public AuthRestController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * [REGISTRO PÚBLICO DE USUARIO]
     * POST /api/v1/auth/registro
     *
     * Crea una nueva cuenta en la base de datos asignando siempre el rol PACIENTE
     * y almacenando la contraseña con hash BCrypt.
     *
     * @param request Datos del formulario de registro en formato JSON.
     * @return 201 CREATED si el registro fue exitoso, 400 BAD REQUEST si hay errores
     *         de validación o 409 CONFLICT si el documento o usuario ya existe.
     */
    @PostMapping("/registro")
    public ResponseEntity<?> registrar(@Valid @RequestBody RegistroRequest request) {
        // Verificar que la contraseña y su confirmación coincidan
        if (!request.getPassword().equals(request.getConfirmarPassword())) {
            Map<String, String> errores = new HashMap<>();
            errores.put("confirmarPassword", "La confirmación de contraseña no coincide.");

            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("timestamp", LocalDateTime.now());
            respuesta.put("autenticado", false);
            respuesta.put("status", HttpStatus.BAD_REQUEST.value());
            respuesta.put("error", "Validación fallida");
            respuesta.put("mensaje", "La confirmación de contraseña no coincide.");
            respuesta.put("errores", errores);
            return ResponseEntity.badRequest().body(respuesta);
        }

        // Construir la entidad Usuario asignando siempre el rol público PACIENTE
        Usuario nuevoUsuario = new Usuario(
                request.getIdUsuario(),
                request.getNombre(),
                request.getFechaNacimiento(),
                request.getSexo().trim().toUpperCase(),
                request.getEdad(),
                request.getTelefono(),
                request.getCorreo(),
                request.getPais(),
                request.getUsername(),
                request.getPassword(),
                ROL_PUBLICO_DEFECTO
        );

        try {
            Usuario registrado = usuarioService.registrar(nuevoUsuario);
            AuthResponse respuesta = new AuthResponse(
                    true,
                    "Usuario registrado exitosamente con rol PACIENTE.",
                    UsuarioResumenDto.desdeEntidad(registrado)
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
        } catch (IllegalArgumentException ex) {
            boolean esConflicto = ex.getMessage() != null
                    && (ex.getMessage().contains("Ya existe") || ex.getMessage().contains("ya está en uso"));
            HttpStatus estado = esConflicto ? HttpStatus.CONFLICT : HttpStatus.BAD_REQUEST;

            Map<String, Object> error = new HashMap<>();
            error.put("timestamp", LocalDateTime.now());
            error.put("autenticado", false);
            error.put("status", estado.value());
            error.put("error", esConflicto ? "Conflicto de registro" : "Error de validación");
            error.put("mensaje", ex.getMessage());
            return ResponseEntity.status(estado).body(error);
        }
    }

    /**
     * [INICIO DE SESIÓN]
     * POST /api/v1/auth/login
     *
     * Verifica el identificador (nombre de usuario o documento) y la contraseña
     * contra la base de datos usando UsuarioService.
     *
     * @param request Credenciales JSON (identificador y password).
     * @return 200 OK con mensaje de autenticación satisfactoria y datos del usuario
     *         (sin contraseña), o 401 UNAUTHORIZED si las credenciales son incorrectas.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> iniciarSesion(@Valid @RequestBody LoginRequest request) {
        Optional<Usuario> autenticado = usuarioService.autenticar(
                request.getIdentificador(),
                request.getPassword()
        );

        if (autenticado.isEmpty()) {
            AuthResponse errorAuth = new AuthResponse(
                    false,
                    "Error en la autenticación: usuario o contraseña incorrectos.",
                    null
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorAuth);
        }

        AuthResponse okAuth = new AuthResponse(
                true,
                "Autenticación satisfactoria.",
                UsuarioResumenDto.desdeEntidad(autenticado.get())
        );
        return ResponseEntity.ok(okAuth);
    }

    /**
     * Captura los errores de validación (@Valid) y responde HTTP 400 BAD REQUEST
     * con el detalle de cada campo erróneo en español.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarErroresValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            errores.put(err.getField(), err.getDefaultMessage());
        }

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("timestamp", LocalDateTime.now());
        respuesta.put("autenticado", false);
        respuesta.put("status", HttpStatus.BAD_REQUEST.value());
        respuesta.put("error", "Validación fallida");
        respuesta.put("mensaje", "Verifique los datos enviados en la petición.");
        respuesta.put("errores", errores);
        return ResponseEntity.badRequest().body(respuesta);
    }

    /**
     * Captura errores de formato JSON (por ejemplo, una fecha inválida o texto en edad)
     * y responde HTTP 400 BAD REQUEST con un mensaje comprensible.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("timestamp", LocalDateTime.now());
        respuesta.put("autenticado", false);
        respuesta.put("status", HttpStatus.BAD_REQUEST.value());
        respuesta.put("error", "Formato JSON inválido");
        respuesta.put("mensaje", "Revise el formato de los datos enviados (fechas en AAAA-MM-DD y valores numéricos).");
        return ResponseEntity.badRequest().body(respuesta);
    }
}
