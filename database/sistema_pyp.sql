-- ============================================================================
-- SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
-- SENA - CENTRO MINERO | REGIONAL BOYACÁ
-- TECNÓLOGO EN ANÁLISIS Y DESARROLLO DE SOFTWARE (ADSO) - FICHA: 3336045
-- APRENDICES: Angie Catalina Garzón Duarte & Linyermar Miryet Altuzarra Balza
-- INSTRUCTORA: Jenny Guio
-- EVIDENCIA: GA7-220501096-AA3-EV02 (Con base en AA2-EV01, AA2-EV02 y AA3-EV01)
-- ============================================================================
-- Script SQL completo para crear la base de datos 'sistema_pyp', sus tablas,
-- restricciones de integridad (PK, FK, CHECK) y datos iniciales de prueba.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS `sistema_pyp`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `sistema_pyp`;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `alerta`;
DROP TABLE IF EXISTS `antecedente`;
DROP TABLE IF EXISTS `registro_medicamento`;
DROP TABLE IF EXISTS `medicamento`;
DROP TABLE IF EXISTS `habito`;
DROP TABLE IF EXISTS `sintoma`;
DROP TABLE IF EXISTS `contenido`;
DROP TABLE IF EXISTS `usuario`;

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. Tabla principal: usuario (Pacientes y Personal de Salud)
-- ----------------------------------------------------------------------------
CREATE TABLE `usuario` (
  `id_usuario` varchar(30) NOT NULL,
  `nombre` varchar(120) NOT NULL,
  `fecha_nacimiento` date DEFAULT NULL,
  `sexo` varchar(30) DEFAULT NULL,
  `edad` int NOT NULL,
  `telefono` varchar(30) DEFAULT NULL,
  `correo` varchar(120) DEFAULT NULL,
  `pais` varchar(80) DEFAULT NULL,
  `username` varchar(50) DEFAULT NULL,
  `password` varchar(120) DEFAULT NULL,
  `tipo_usuario` varchar(30) NOT NULL,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `uk_usuario_username` (`username`),
  CONSTRAINT `chk_edad` CHECK ((`edad` BETWEEN 0 AND 120)),
  CONSTRAINT `chk_tipo_usuario` CHECK ((`tipo_usuario` IN ('PACIENTE', 'PERSONAL_SALUD')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. Tabla: sintoma (Seguimiento clínico de síntomas registrados por pacientes)
-- ----------------------------------------------------------------------------
CREATE TABLE `sintoma` (
  `id_sintoma` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` varchar(30) NOT NULL,
  `sintoma` varchar(150) NOT NULL,
  `fecha` date NOT NULL,
  `hora` time NOT NULL,
  `intensidad` smallint NOT NULL,
  `observaciones` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id_sintoma`),
  KEY `idx_sintoma_usuario` (`id_usuario`),
  CONSTRAINT `fk_sintoma_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE CASCADE,
  CONSTRAINT `chk_intensidad_sintoma` CHECK ((`intensidad` BETWEEN 0 AND 10))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. Tabla: habito (Hábitos saludables y prevención)
-- ----------------------------------------------------------------------------
CREATE TABLE `habito` (
  `id_habito` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` varchar(30) NOT NULL,
  `habito` varchar(150) NOT NULL,
  `frecuencia` varchar(50) NOT NULL,
  PRIMARY KEY (`id_habito`),
  KEY `fk_habito_usuario` (`id_usuario`),
  CONSTRAINT `fk_habito_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. Tabla: medicamento (Catálogo base de medicamentos)
-- ----------------------------------------------------------------------------
CREATE TABLE `medicamento` (
  `id_medicamento` bigint NOT NULL AUTO_INCREMENT,
  `medicamento` varchar(150) NOT NULL,
  PRIMARY KEY (`id_medicamento`),
  UNIQUE KEY `uk_medicamento_nombre` (`medicamento`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. Tabla: registro_medicamento (Medicamentos formulados o reportados)
-- ----------------------------------------------------------------------------
CREATE TABLE `registro_medicamento` (
  `id_registro` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` varchar(30) NOT NULL,
  `id_medicamento` bigint DEFAULT NULL,
  `otro_medicamento` varchar(150) DEFAULT NULL,
  `frecuencia` varchar(50) NOT NULL,
  `dosis` varchar(50) NOT NULL,
  `horario` varchar(100) NOT NULL,
  PRIMARY KEY (`id_registro`),
  KEY `fk_registro_usuario` (`id_usuario`),
  KEY `fk_registro_medicamento` (`id_medicamento`),
  CONSTRAINT `fk_registro_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE CASCADE,
  CONSTRAINT `fk_registro_medicamento` FOREIGN KEY (`id_medicamento`) REFERENCES `medicamento` (`id_medicamento`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. Tabla: antecedente (Antecedentes clínicos personales y familiares)
-- ----------------------------------------------------------------------------
CREATE TABLE `antecedente` (
  `id_antecedente` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` varchar(30) NOT NULL,
  `tipo` varchar(20) NOT NULL,
  `descripcion` text NOT NULL,
  PRIMARY KEY (`id_antecedente`),
  KEY `fk_antecedente_usuario` (`id_usuario`),
  CONSTRAINT `fk_antecedente_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE CASCADE,
  CONSTRAINT `chk_tipo_antecedente` CHECK ((`tipo` IN ('PERSONAL', 'FAMILIAR')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. Tabla: alerta (Alertas preventivas y recomendaciones clínicas)
-- ----------------------------------------------------------------------------
CREATE TABLE `alerta` (
  `id_alerta` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` varchar(30) NOT NULL,
  `mensaje` text NOT NULL,
  `fecha` date NOT NULL,
  `hora` time NOT NULL,
  `nivel` varchar(30) NOT NULL,
  PRIMARY KEY (`id_alerta`),
  KEY `fk_alerta_usuario` (`id_usuario`),
  CONSTRAINT `fk_alerta_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 8. Tabla: contenido (Material educativo de Promoción y Prevención)
-- ----------------------------------------------------------------------------
CREATE TABLE `contenido` (
  `id_contenido` bigint NOT NULL AUTO_INCREMENT,
  `titulo` varchar(200) NOT NULL,
  `descripcion` text,
  `url` text,
  PRIMARY KEY (`id_contenido`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- DATOS INICIALES DE PRUEBA (FICTICIOS PARA VALIDACIÓN ACADÉMICA)
-- ============================================================================

INSERT INTO `usuario`
(`id_usuario`, `nombre`, `fecha_nacimiento`, `sexo`, `edad`, `telefono`, `correo`, `pais`, `username`, `password`, `tipo_usuario`)
VALUES
('1001', 'Angie Garzon', '2004-05-14', 'FEMENINO', 22, '3001234567', 'angie.garzon@sistemapyp.edu.co', 'Colombia', 'angie.garzon', '1234', 'PACIENTE'),
('1002', 'Linyermar Altuzarra', '2005-03-22', 'FEMENINO', 21, '3109876543', 'linyer.altuzarra@sistemapyp.edu.co', 'Colombia', 'linyer.altuzarra', '1234', 'PACIENTE'),
('1003', 'Valentina Gomez', '1997-08-11', 'FEMENINO', 29, '3158889900', 'valentina.gomez@sistemapyp.edu.co', 'Colombia', 'valentina.gomez', '1234', 'PACIENTE'),
('1020304050', 'Carlos Andres Rojas', '1995-11-03', 'MASCULINO', 31, '3022961458', 'carlos.rojas@sistemapyp.edu.co', 'Colombia', 'carlos.rojas', '1234', 'PACIENTE'),
('2001', 'Dr. Carlos Mendoza', '1981-02-19', 'MASCULINO', 45, '3205557788', 'dr.carlos@sistemapyp.edu.co', 'Colombia', 'dr.carlos', '1234', 'PERSONAL_SALUD'),
('2002', 'Dra. Patricia Silva', '1988-09-27', 'FEMENINO', 38, '3114443322', 'dra.patricia@sistemapyp.edu.co', 'Colombia', 'dra.patricia', '1234', 'PERSONAL_SALUD');

INSERT INTO `sintoma` (`id_usuario`, `sintoma`, `fecha`, `hora`, `intensidad`, `observaciones`) VALUES
('1001', 'Fatiga leve después de jornada académica', '2026-11-20', '18:30:00', 4, 'Mejoró con hidratación y descanso nocturno.'),
('1002', 'Cefalea tensional moderada', '2026-11-22', '15:15:00', 6, 'Asociada a exposición prolongada a pantalla.'),
('1002', 'Dolor lumbar leve', '2026-11-28', '19:45:00', 3, 'Se realizaron pausas activas y estiramiento.'),
('1020304050', 'Dolor abdominal intenso', '2026-11-25', '08:20:00', 8, 'Episodio matutino reportado para valoración preventiva.'),
('1020304050', 'Náuseas y malestar general', '2026-11-26', '10:00:00', 6, 'Seguimiento médico programado.');

INSERT INTO `habito` (`id_usuario`, `habito`, `frecuencia`) VALUES
('1001', 'Caminata aeróbica 30 minutos', '5 veces por semana'),
('1002', 'Consumo de 2 litros de agua diarios', 'Diario'),
('1002', 'Pausas activas cada 2 horas', 'Diario'),
('1020304050', 'Alimentación baja en sodio y grasas saturadas', 'Diario');

INSERT INTO `medicamento` (`medicamento`) VALUES
('Acetaminofén 500 mg'),
('Omeprazol 20 mg'),
('Sales de rehidratación oral'),
('Vitamina D3 1000 UI');

INSERT INTO `registro_medicamento` (`id_usuario`, `id_medicamento`, `otro_medicamento`, `frecuencia`, `dosis`, `horario`) VALUES
('1002', 1, NULL, 'Cada 8 horas si hay dolor', '500 mg', '08:00 - 16:00'),
('1020304050', 2, NULL, 'Una vez al día', '20 mg', '07:00 en ayunas');

INSERT INTO `antecedente` (`id_usuario`, `tipo`, `descripcion`) VALUES
('1002', 'FAMILIAR', 'Hipertensión arterial controlada en línea materna.'),
('1020304050', 'PERSONAL', 'Gastritis leve en seguimiento nutricional.');

INSERT INTO `alerta` (`id_usuario`, `mensaje`, `fecha`, `hora`, `nivel`) VALUES
('1002', 'Recordatorio de control preventivo semestral y evaluación visual.', '2026-12-01', '09:00:00', 'MEDIA'),
('1020304050', 'Valoración prioritaria por intensidad de dolor abdominal >= 8.', '2026-11-25', '09:00:00', 'ALTA');

INSERT INTO `contenido` (`titulo`, `descripcion`, `url`) VALUES
('Guía de Pausas Activas y Ergonomía', 'Recomendaciones para prevenir lesiones osteomusculares durante jornadas de estudio y trabajo.', 'https://www.minsalud.gov.co/salud/Paginas/habitos-saludables.aspx'),
('Alimentación Saludable e Hidratación', 'Claves prácticas de promoción de la salud y prevención de enfermedades crónicas.', 'https://www.who.int/es/news-room/fact-sheets/detail/healthy-diet'),
('Control Preventivo y Signos de Alarma', 'Cómo identificar síntomas que requieren consulta oportuna con el profesional de salud.', 'https://www.minsalud.gov.co/salud/publica/Paginas/promocion-y-prevencion.aspx');
