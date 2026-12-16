package com.sistemapyp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sistemapyp.model.Alerta;
import com.sistemapyp.model.Contenido;
import com.sistemapyp.model.Habito;
import com.sistemapyp.model.Usuario;
import com.sistemapyp.repository.IAlertaRepository;
import com.sistemapyp.repository.IContenidoRepository;
import com.sistemapyp.repository.IHabitoRepository;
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
import java.time.LocalTime;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de integración para los endpoints REST de hábitos, alertas (solo consulta)
 * y contenidos educativos sobre la base de datos en memoria H2 (perfil 'test').
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ModulosPreventivosRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private IUsuarioRepository usuarioRepository;

    @Autowired
    private IHabitoRepository habitoRepository;

    @Autowired
    private IAlertaRepository alertaRepository;

    @Autowired
    private IContenidoRepository contenidoRepository;

    @BeforeEach
    void setUp() {
        habitoRepository.deleteAll();
        alertaRepository.deleteAll();
        contenidoRepository.deleteAll();
        usuarioRepository.deleteAll();

        Usuario paciente = new Usuario(
                "7001", "Paciente Modulo Prueba", LocalDate.of(2000, 5, 10), "FEMENINO", 26,
                "3101112233", "paciente.modulo@sistemapyp.edu.co", "Colombia",
                "paciente.modulo", "ClaveModulo2026", "PACIENTE"
        );
        usuarioService.registrar(paciente);
    }

    @Test
    @DisplayName("MOD-01 - Debe crear, consultar y eliminar hábitos saludables vía REST")
    void debeGestionarHabitosViaRest() throws Exception {
        Habito nuevo = new Habito("7001", "Caminar 30 minutos al aire libre", "Diario");

        String respuestaJson = mockMvc.perform(post("/api/v1/habitos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.habito", is("Caminar 30 minutos al aire libre")))
                .andExpect(jsonPath("$.frecuencia", is("Diario")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Habito creado = objectMapper.readValue(respuestaJson, Habito.class);

        mockMvc.perform(get("/api/v1/habitos/usuario/7001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idHabito", is(creado.getIdHabito().intValue())));

        mockMvc.perform(delete("/api/v1/habitos/" + creado.getIdHabito()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/habitos/usuario/7001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("MOD-02 - Debe rechazar hábitos con datos inválidos (400 Bad Request)")
    void debeRechazarHabitoInvalido() throws Exception {
        Habito invalido = new Habito("7001", "A", "");

        mockMvc.perform(post("/api/v1/habitos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.habito").exists())
                .andExpect(jsonPath("$.errores.frecuencia").exists());
    }

    @Test
    @DisplayName("MOD-03 - Debe consultar alertas preventivas existentes del paciente")
    void debeConsultarAlertasPorUsuario() throws Exception {
        alertaRepository.save(new Alerta(
                "7001",
                "Recordatorio preventivo de seguimiento general.",
                LocalDate.now(),
                LocalTime.of(9, 30),
                "MEDIA"
        ));

        mockMvc.perform(get("/api/v1/alertas/usuario/7001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nivel", is("MEDIA")))
                .andExpect(jsonPath("$[0].mensaje", is("Recordatorio preventivo de seguimiento general.")));
    }

    @Test
    @DisplayName("MOD-04 - Debe listar los contenidos educativos de promoción y prevención")
    void debeListarContenidosEducativos() throws Exception {
        contenidoRepository.save(new Contenido(
                "Pausas Activas y Bienestar",
                "Guía breve para cuidar la postura durante jornadas de estudio.",
                "https://www.who.int/es"
        ));

        mockMvc.perform(get("/api/v1/contenidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titulo", is("Pausas Activas y Bienestar")));
    }
}
