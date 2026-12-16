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

    @Test
    @DisplayName("CP07 - Debe almacenar la contraseña con hash BCrypt y validar autenticación correcta e incorrecta")
    void debeGuardarPasswordConHashBcryptYAutenticar() {
        Usuario paciente = new Usuario(
                "4001", "Laura Prueba", LocalDate.of(2002, 4, 15), "FEMENINO", 24,
                "3123456789", "laura.prueba@sistemapyp.edu.co", "Colombia",
                "laura.prueba", "ClaveSegura2026", "PACIENTE"
        );

        Usuario guardado = usuarioService.registrar(paciente);

        // La contraseña almacenada no debe quedar en texto plano y debe tener formato BCrypt
        assertNotEquals("ClaveSegura2026", guardado.getPassword());
        assertTrue(guardado.getPassword().startsWith("$2a$")
                || guardado.getPassword().startsWith("$2b$")
                || guardado.getPassword().startsWith("$2y$"));
        assertEquals(60, guardado.getPassword().length());

        // Autenticación correcta por username y por documento
        assertTrue(usuarioService.autenticar("laura.prueba", "ClaveSegura2026").isPresent());
        assertTrue(usuarioService.autenticar("4001", "ClaveSegura2026").isPresent());

        // Autenticación incorrecta con clave errónea o usuario inexistente
        assertTrue(usuarioService.autenticar("laura.prueba", "ClaveIncorrecta").isEmpty());
        assertTrue(usuarioService.autenticar("usuario.no.existe", "ClaveSegura2026").isEmpty());
    }

    @Test
    @DisplayName("CP08 - Debe rechazar el registro si la contraseña viene vacía o nula")
    void debeRechazarRegistroSinPassword() {
        Usuario sinClave = new Usuario(
                "4002", "Pedro SinClave", LocalDate.of(1998, 7, 10), "MASCULINO", 28,
                "3100001111", "pedro@sistemapyp.edu.co", "Colombia",
                "pedro.sinclave", "   ", "PACIENTE"
        );

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrar(sinClave)
        );
        assertTrue(ex.getMessage().contains("La contraseña es obligatoria"));
    }

    @Test
    @DisplayName("CP09 - Debe actualizar usuario sin cambiar contraseña y sin volver a generar hash")
    void debeActualizarSinCambiarPasswordSinDobleHash() {
        Usuario paciente = new Usuario(
                "4003", "Sofia Prueba", LocalDate.of(2001, 2, 20), "FEMENINO", 25,
                "3151112233", "sofia@sistemapyp.edu.co", "Colombia",
                "sofia.prueba", "MiClave123", "PACIENTE"
        );
        Usuario registrado = usuarioService.registrar(paciente);
        String hashOriginal = registrado.getPassword();

        // Caso A: actualización enviando contraseña vacía (como hace el formulario de edición)
        Usuario datosEditados = new Usuario(
                "4003", "Sofia Prueba Actualizada", LocalDate.of(2001, 2, 20), "FEMENINO", 25,
                "3204445566", "sofia@sistemapyp.edu.co", "Colombia",
                "sofia.prueba", "", "PACIENTE"
        );
        Usuario actualizadoVacio = usuarioService.actualizar(datosEditados);
        assertEquals(hashOriginal, actualizadoVacio.getPassword());
        assertTrue(usuarioService.autenticar("sofia.prueba", "MiClave123").isPresent());

        // Caso B: actualización conservando el hash ya almacenado en el objeto (evita doble hash)
        actualizadoVacio.setPais("Peru");
        Usuario actualizadoMismoHash = usuarioService.actualizar(actualizadoVacio);
        assertEquals(hashOriginal, actualizadoMismoHash.getPassword());
        assertTrue(usuarioService.autenticar("sofia.prueba", "MiClave123").isPresent());
    }

    @Test
    @DisplayName("CP10 - Debe actualizar usuario con nueva contraseña usando hash BCrypt")
    void debeActualizarConNuevaPasswordConHashBcrypt() {
        Usuario paciente = new Usuario(
                "4004", "Andres Prueba", LocalDate.of(1999, 9, 9), "MASCULINO", 27,
                "3167778899", "andres@sistemapyp.edu.co", "Colombia",
                "andres.prueba", "ClaveAnterior1", "PACIENTE"
        );
        Usuario registrado = usuarioService.registrar(paciente);
        String hashAnterior = registrado.getPassword();

        Usuario conNuevaClave = new Usuario(
                "4004", "Andres Prueba", LocalDate.of(1999, 9, 9), "MASCULINO", 27,
                "3167778899", "andres@sistemapyp.edu.co", "Colombia",
                "andres.prueba", "ClaveNueva2026", "PACIENTE"
        );
        Usuario actualizado = usuarioService.actualizar(conNuevaClave);

        assertNotEquals("ClaveNueva2026", actualizado.getPassword());
        assertNotEquals(hashAnterior, actualizado.getPassword());
        assertTrue(usuarioService.autenticar("andres.prueba", "ClaveNueva2026").isPresent());
        assertTrue(usuarioService.autenticar("andres.prueba", "ClaveAnterior1").isEmpty());
    }

    @Test
    @DisplayName("CP11 - Debe mantener compatibilidad temporal con cuentas ficticias anteriores sin hash")
    void debeMantenerCompatibilidadTemporalConCuentaAnteriorSinHash() {
        // Se guarda directo en el repositorio simulando un registro antiguo en MySQL sin hash
        Usuario cuentaAntigua = new Usuario(
                "4005", "Cuenta Antigua Ficticia", LocalDate.of(1995, 5, 5), "FEMENINO", 31,
                "3170009988", "antigua@sistemapyp.edu.co", "Colombia",
                "cuenta.antigua", "claveAntiguaDemo", "PACIENTE"
        );
        usuarioRepository.save(cuentaAntigua);

        assertTrue(usuarioService.autenticar("cuenta.antigua", "claveAntiguaDemo").isPresent());
        assertTrue(usuarioService.autenticar("cuenta.antigua", "otraClave").isEmpty());
    }
}
