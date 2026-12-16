package com.sistemapyp.config;

import com.sistemapyp.model.Alerta;
import com.sistemapyp.model.Contenido;
import com.sistemapyp.model.Habito;
import com.sistemapyp.model.Sintoma;
import com.sistemapyp.model.Usuario;
import com.sistemapyp.repository.IAlertaRepository;
import com.sistemapyp.repository.IContenidoRepository;
import com.sistemapyp.repository.IHabitoRepository;
import com.sistemapyp.repository.ISintomaRepository;
import com.sistemapyp.repository.IUsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Inicializador seguro de datos de demostración.
 * Si la base de datos MySQL está vacía, carga los usuarios, síntomas, hábitos,
 * alertas y contenidos educativos iniciales sin duplicar registros existentes.
 * Las cuentas iniciales se guardan con hash de contraseñas mediante BCrypt.
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final IUsuarioRepository usuarioRepository;
    private final ISintomaRepository sintomaRepository;
    private final IHabitoRepository habitoRepository;
    private final IAlertaRepository alertaRepository;
    private final IContenidoRepository contenidoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(IUsuarioRepository usuarioRepository,
                           ISintomaRepository sintomaRepository,
                           IHabitoRepository habitoRepository,
                           IAlertaRepository alertaRepository,
                           IContenidoRepository contenidoRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.sintomaRepository = sintomaRepository;
        this.habitoRepository = habitoRepository;
        this.alertaRepository = alertaRepository;
        this.contenidoRepository = contenidoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            String passwordDemoHash = passwordEncoder.encode("1234");
            usuarioRepository.save(new Usuario("1001", "Angie Garzon", LocalDate.of(2004, 5, 14),
                    "FEMENINO", 22, "3001234567", "angie.garzon@sistemapyp.edu.co",
                    "Colombia", "angie.garzon", passwordDemoHash, "PACIENTE"));
            usuarioRepository.save(new Usuario("1002", "Linyermar Altuzarra", LocalDate.of(2005, 3, 22),
                    "FEMENINO", 21, "3109876543", "linyer.altuzarra@sistemapyp.edu.co",
                    "Colombia", "linyer.altuzarra", passwordDemoHash, "PACIENTE"));
            usuarioRepository.save(new Usuario("1020304050", "Carlos Andres Rojas", LocalDate.of(1995, 11, 3),
                    "MASCULINO", 31, "3022961458", "carlos.rojas@sistemapyp.edu.co",
                    "Colombia", "carlos.rojas", passwordDemoHash, "PACIENTE"));
            usuarioRepository.save(new Usuario("2001", "Dr. Carlos Mendoza", LocalDate.of(1981, 2, 19),
                    "MASCULINO", 45, "3205557788", "dr.carlos@sistemapyp.edu.co",
                    "Colombia", "dr.carlos", passwordDemoHash, "PERSONAL_SALUD"));
        }

        if (sintomaRepository.count() == 0) {
            sintomaRepository.save(new Sintoma("1002", "Cefalea tensional moderada",
                    LocalDate.now().minusDays(3), LocalTime.of(15, 15), 6,
                    "Asociada a exposición prolongada a pantalla."));
            sintomaRepository.save(new Sintoma("1002", "Dolor lumbar leve",
                    LocalDate.now().minusDays(1), LocalTime.of(19, 30), 3,
                    "Se realizaron pausas activas y estiramiento."));
            sintomaRepository.save(new Sintoma("1020304050", "Dolor abdominal intenso",
                    LocalDate.now().minusDays(2), LocalTime.of(8, 20), 8,
                    "Episodio matutino reportado para valoración preventiva."));
        }

        if (habitoRepository.count() == 0) {
            habitoRepository.save(new Habito("1002", "Consumo de 2 litros de agua diarios", "Diario"));
            habitoRepository.save(new Habito("1002", "Pausas activas cada 2 horas", "Diario"));
            habitoRepository.save(new Habito("1020304050", "Alimentación baja en sodio", "Diario"));
        }

        if (alertaRepository.count() == 0) {
            alertaRepository.save(new Alerta("1002",
                    "Recordatorio de control preventivo semestral y evaluación visual.",
                    LocalDate.now().minusDays(1), LocalTime.of(9, 0), "MEDIA"));
            alertaRepository.save(new Alerta("1020304050",
                    "Valoración prioritaria por intensidad de dolor abdominal >= 8.",
                    LocalDate.now().minusDays(2), LocalTime.of(9, 0), "ALTA"));
        }

        if (contenidoRepository.count() == 0) {
            contenidoRepository.save(new Contenido(
                    "Guía de Pausas Activas y Ergonomía",
                    "Recomendaciones para prevenir lesiones osteomusculares durante jornadas de estudio y trabajo.",
                    "https://www.minsalud.gov.co/salud/Paginas/habitos-saludables.aspx"));
            contenidoRepository.save(new Contenido(
                    "Alimentación Saludable e Hidratación",
                    "Claves prácticas de promoción de la salud y prevención de enfermedades crónicas.",
                    "https://www.who.int/es/news-room/fact-sheets/detail/healthy-diet"));
        }
    }
}
