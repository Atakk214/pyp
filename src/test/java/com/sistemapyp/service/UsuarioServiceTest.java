package com.sistemapyp.service;

import com.sistemapyp.model.Sintoma;
import com.sistemapyp.model.Usuario;
import com.sistemapyp.repository.ISintomaRepository;
import com.sistemapyp.repository.IUsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UsuarioServiceTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private SintomaService sintomaService;

    @Autowired
    private IUsuarioRepository usuarioRepository;

    @Autowired
    private ISintomaRepository sintomaRepository;

    @BeforeEach
    void setUp() {
        sintomaRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    @Test
    @DisplayName("CP01 - Debe registrar un nuevo paciente exitosamente")
    void debeRegistrarUsuarioExitosamente() {
        Usuario paciente = new Usuario(
                "1001", "Angie Garzon", "FEMENINO", 22,
                "3001234567", "Colombia", "PACIENTE"
        );

        Usuario guardado = usuarioService.registrar(paciente);

        assertNotNull(guardado);
        assertEquals("1001", guardado.getIdUsuario());
        assertEquals("PACIENTE", guardado.getTipoUsuario());
        assertTrue(usuarioRepository.existsById("1001"));
    }

    @Test
    @DisplayName("CP02 - Debe rechazar el registro si el documento de identidad ya existe")
    void debeLanzarExcepcionCuandoDocumentoYaExiste() {
        Usuario paciente1 = new Usuario(
                "1002", "Linyermar Altuzarra", "FEMENINO", 21,
                "3109876543", "Colombia", "PACIENTE"
        );
        usuarioService.registrar(paciente1);

        Usuario duplicado = new Usuario(
                "1002", "Otra Persona", "MASCULINO", 30,
                "3000000000", "Colombia", "PACIENTE"
        );

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrar(duplicado)
        );
        assertTrue(excepcion.getMessage().contains("Ya existe un usuario registrado"));
    }

    @Test
    @DisplayName("CP03 - Debe autenticar correctamente por username y contraseña")
    void debeAutenticarUsuario() {
        Usuario u = new Usuario(
                "2001", "Dr. Carlos Mendoza", "MASCULINO", 45,
                "3205557788", "Colombia", "PERSONAL_SALUD"
        );
        u.setUsername("dr.carlos");
        u.setPassword("1234");
        usuarioService.registrar(u);

        assertTrue(usuarioService.autenticar("dr.carlos", "1234").isPresent());
        assertTrue(usuarioService.autenticar("dr.carlos", "incorrecta").isEmpty());
    }

    @Test
    @DisplayName("CP04 - Debe rechazar fecha de nacimiento fuera de rango anterior a 1900")
    void debeRechazarFechaNacimientoFueraDeRango() {
        Usuario u = new Usuario(
                "3001", "Paciente Prueba", "FEMENINO", 30,
                "3001112233", "Colombia", "PACIENTE"
        );
        u.setFechaNacimiento(LocalDate.of(1850, 1, 1));

        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrar(u));
    }

    @Test
    @DisplayName("CP05 - Debe actualizar, listar por rol y eliminar usuario")
    void debeActualizarListarYEliminar() {
        usuarioService.registrar(new Usuario("1003", "Ana Gomez", "FEMENINO", 20, "3112223344", "Colombia", "PACIENTE"));
        usuarioService.registrar(new Usuario("2002", "Dr. Carlos Silva", "MASCULINO", 40, "3334445566", "Colombia", "PERSONAL_SALUD"));

        List<Usuario> pacientes = usuarioService.listarPorTipo("PACIENTE");
        assertEquals(1, pacientes.size());

        Usuario ana = pacientes.get(0);
        ana.setTelefono("3209999999");
        usuarioService.actualizar(ana);
        assertEquals("3209999999", usuarioService.buscarPorId("1003").orElseThrow().getTelefono());

        usuarioService.eliminar("1003");
        assertTrue(usuarioService.buscarPorId("1003").isEmpty());
    }

    @Test
    @DisplayName("CP06 - Debe registrar, consultar y eliminar un síntoma del paciente")
    void debeGestionarSintomaPaciente() {
        usuarioService.registrar(new Usuario("1004", "Maria Perez", "FEMENINO", 26, "3151234567", "Colombia", "PACIENTE"));

        Sintoma s = new Sintoma("1004", "Cefalea leve", LocalDate.now(), LocalTime.of(10, 30), 5, "Sin observaciones");
        Sintoma guardado = sintomaService.guardar(s);

        assertNotNull(guardado.getIdSintoma());
        assertEquals(1, sintomaService.listarPorUsuario("1004").size());

        sintomaService.eliminar(guardado.getIdSintoma());
        assertEquals(0, sintomaService.listarPorUsuario("1004").size());
    }
}
