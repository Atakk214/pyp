package com.sistemapyp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sistemapyp.dto.LoginRequest;
import com.sistemapyp.dto.RegistroRequest;
import com.sistemapyp.model.Usuario;
import com.sistemapyp.repository.IUsuarioRepository;
import com.sistemapyp.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * PRUEBAS DE INTEGRACIÓN DE LA API REST DE AUTENTICACIÓN (GA7-220501096-AA5-EV01)
 * ============================================================================
 * Valida los endpoints POST /api/v1/auth/registro y POST /api/v1/auth/login
 * utilizando MockMvc sobre la base de datos en memoria H2 (perfil 'test').
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private IUsuarioRepository usuarioRepository;

    @BeforeEach
    void setUp() {
        usuarioRepository.deleteAll();
    }

    /**
     * Construye un objeto RegistroRequest ficticio válido para reutilizar en las pruebas.
     */
    private RegistroRequest crearRegistroValido(String documento, String username) {
        RegistroRequest req = new RegistroRequest();
        req.setIdUsuario(documento);
        req.setNombre("Camila Torres Prueba");
        req.setFechaNacimiento(LocalDate.of(2001, 6, 15));
        req.setSexo("FEMENINO");
        req.setEdad(25);
        req.setTelefono("3145678901");
        req.setCorreo("camila.torres@sistemapyp.edu.co");
        req.setPais("Colombia");
        req.setUsername(username);
        req.setPassword("ClaveDemo2026");
        req.setConfirmarPassword("ClaveDemo2026");
        return req;
    }

    @Test
    @DisplayName("API-01 - Debe registrar un paciente con hash BCrypt y responder 201 Created sin exponer la contraseña")
    void debeRegistrarPacienteExitosamente() throws Exception {
        RegistroRequest request = crearRegistroValido("5001", "camila.torres");

        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.autenticado", is(true)))
                .andExpect(jsonPath("$.mensaje", containsString("registrado exitosamente")))
                .andExpect(jsonPath("$.usuario.idUsuario", is("5001")))
                .andExpect(jsonPath("$.usuario.username", is("camila.torres")))
                .andExpect(jsonPath("$.usuario.tipoUsuario", is("PACIENTE")))
                .andExpect(jsonPath("$.usuario.password").doesNotExist());

        // Verifica que en base de datos H2 la contraseña quedó guardada como hash BCrypt
        Usuario guardado = usuarioRepository.findById("5001").orElseThrow();
        assertNotEquals("ClaveDemo2026", guardado.getPassword());
        assertTrue(guardado.getPassword().startsWith("$2a$")
                || guardado.getPassword().startsWith("$2b$")
                || guardado.getPassword().startsWith("$2y$"));
    }

    @Test
    @DisplayName("API-02 - Debe rechazar registro con documento o usuario duplicado (409 Conflict)")
    void debeRechazarRegistroDuplicado() throws Exception {
        RegistroRequest primero = crearRegistroValido("5002", "usuario.unico");
        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(primero)))
                .andExpect(status().isCreated());

        // Intento con mismo documento
        RegistroRequest mismoDoc = crearRegistroValido("5002", "otro.usuario");
        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mismoDoc)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.autenticado", is(false)))
                .andExpect(jsonPath("$.mensaje", containsString("Ya existe un usuario registrado")));

        // Intento con mismo username
        RegistroRequest mismoUser = crearRegistroValido("5003", "usuario.unico");
        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mismoUser)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.autenticado", is(false)))
                .andExpect(jsonPath("$.mensaje", containsString("ya está en uso")));
    }

    @Test
    @DisplayName("API-03 - Debe rechazar registro con contraseñas distintas o campos inválidos (400 Bad Request)")
    void debeRechazarRegistroInvalido() throws Exception {
        // Caso A: contraseñas no coinciden
        RegistroRequest clavesDistintas = crearRegistroValido("5004", "claves.distintas");
        clavesDistintas.setConfirmarPassword("OtraClave999");

        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clavesDistintas)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.autenticado", is(false)))
                .andExpect(jsonPath("$.errores.confirmarPassword", containsString("no coincide")));

        // Caso B: correo inválido y edad fuera de rango
        RegistroRequest datosInvalidos = crearRegistroValido("5005", "datos.invalidos");
        datosInvalidos.setCorreo("correo-invalido");
        datosInvalidos.setEdad(150);

        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datosInvalidos)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.autenticado", is(false)))
                .andExpect(jsonPath("$.errores.correo").exists())
                .andExpect(jsonPath("$.errores.edad").exists());
    }

    @Test
    @DisplayName("API-04 - Debe autenticar satisfactoriamente por username y por documento (200 OK)")
    void debeIniciarSesionExitosamente() throws Exception {
        RegistroRequest registro = crearRegistroValido("5006", "paciente.login");
        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registro)))
                .andExpect(status().isCreated());

        // Login por username
        LoginRequest loginUser = new LoginRequest("paciente.login", "ClaveDemo2026");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado", is(true)))
                .andExpect(jsonPath("$.mensaje", is("Autenticación satisfactoria.")))
                .andExpect(jsonPath("$.usuario.idUsuario", is("5006")))
                .andExpect(jsonPath("$.usuario.tipoUsuario", is("PACIENTE")))
                .andExpect(jsonPath("$.usuario.password").doesNotExist());

        // Login por número de documento
        LoginRequest loginDoc = new LoginRequest("5006", "ClaveDemo2026");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDoc)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado", is(true)))
                .andExpect(jsonPath("$.usuario.username", is("paciente.login")));
    }

    @Test
    @DisplayName("API-05 - Debe responder 401 Unauthorized cuando la contraseña o el usuario son incorrectos")
    void debeRechazarCredencialesIncorrectas() throws Exception {
        RegistroRequest registro = crearRegistroValido("5007", "paciente.error");
        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registro)))
                .andExpect(status().isCreated());

        // Contraseña incorrecta
        LoginRequest claveErronea = new LoginRequest("paciente.error", "ClaveMala");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claveErronea)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.autenticado", is(false)))
                .andExpect(jsonPath("$.mensaje", containsString("Error en la autenticación")))
                .andExpect(jsonPath("$.usuario", nullValue()));

        // Usuario inexistente
        LoginRequest noExiste = new LoginRequest("no.existe", "ClaveDemo2026");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(noExiste)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.autenticado", is(false)))
                .andExpect(jsonPath("$.usuario", nullValue()));
    }

    @Test
    @DisplayName("API-06 - Debe responder 400 Bad Request si faltan credenciales en el login")
    void debeRechazarLoginConCamposVacios() throws Exception {
        LoginRequest vacio = new LoginRequest("", "");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vacio)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.autenticado", is(false)))
                .andExpect(jsonPath("$.errores.identificador").exists())
                .andExpect(jsonPath("$.errores.password").exists());
    }

    @Test
    @DisplayName("API-07 - Debe permitir login de Personal de Salud existente conservando su rol")
    void debePermitirLoginPersonalSaludExistente() throws Exception {
        Usuario profesional = new Usuario(
                "6001", "Dra. Elena Prueba", LocalDate.of(1985, 3, 10), "FEMENINO", 41,
                "3190001122", "dra.elena@sistemapyp.edu.co", "Colombia",
                "dra.elena", "ClaveSalud2026", "PERSONAL_SALUD"
        );
        usuarioService.registrar(profesional);

        LoginRequest loginSalud = new LoginRequest("dra.elena", "ClaveSalud2026");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginSalud)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado", is(true)))
                .andExpect(jsonPath("$.usuario.tipoUsuario", is("PERSONAL_SALUD")));
    }

    @Test
    @DisplayName("API-08 - El registro público (REST y Web) siempre asigna rol PACIENTE aunque se intente enviar PERSONAL_SALUD")
    void debeForzarRolPacienteEnRegistroPublico() throws Exception {
        // Intento por API REST agregando manualmente tipoUsuario=PERSONAL_SALUD en el JSON
        String jsonConRolPrivilegiado = """
                {
                  "idUsuario": "6002",
                  "nombre": "Carlos Prueba Publica",
                  "fechaNacimiento": "2000-01-15",
                  "sexo": "MASCULINO",
                  "edad": 26,
                  "telefono": "3120001122",
                  "correo": "carlos.publico@sistemapyp.edu.co",
                  "pais": "Colombia",
                  "username": "carlos.publico",
                  "password": "ClavePublica2026",
                  "confirmarPassword": "ClavePublica2026",
                  "tipoUsuario": "PERSONAL_SALUD"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonConRolPrivilegiado))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.tipoUsuario", is("PACIENTE")));

        // Intento por formulario web público /registro enviando tipoUsuario=PERSONAL_SALUD
        mockMvc.perform(post("/registro")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("idUsuario", "6003")
                        .param("nombre", "Lucia Prueba Web")
                        .param("fechaNacimiento", "2001-03-20")
                        .param("sexo", "FEMENINO")
                        .param("edad", "25")
                        .param("telefono", "3130001122")
                        .param("correo", "lucia.web@sistemapyp.edu.co")
                        .param("pais", "Colombia")
                        .param("username", "lucia.web")
                        .param("password", "ClaveWeb2026")
                        .param("confirmarPassword", "ClaveWeb2026")
                        .param("tipoUsuario", "PERSONAL_SALUD"))
                .andExpect(status().is3xxRedirection());

        Usuario guardadoWeb = usuarioRepository.findById("6003").orElseThrow();
        assertTrue("PACIENTE".equals(guardadoWeb.getTipoUsuario()));
    }
}
