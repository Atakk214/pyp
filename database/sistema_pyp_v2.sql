-- ============================================================================
-- SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
-- SENA - CENTRO MINERO | REGIONAL BOYACÁ
-- TECNÓLOGO EN ANÁLISIS Y DESARROLLO DE SOFTWARE (ADSO) - FICHA: 3336045
-- APRENDICES: Angie Catalina Garzón Duarte & Linyermar Miryet Altuzarra Balza
-- INSTRUCTORA: Jenny Guio
-- EVIDENCIA: GA7-220501096-AA5-EV01 (Base de datos limpia compatible con JPA/BCrypt)
-- ============================================================================
-- Script SQL NO DESTRUCTIVO para crear la nueva base de datos 'sistema_pyp_v2'
-- sin modificar ni eliminar una base de datos anterior ('sistema_pyp').
--
-- Notas:
-- 1. Las columnas coinciden exactamente con las entidades JPA actuales.
-- 2. La columna usuario.password (varchar 120) soporta hashes BCrypt (60 caracteres).
-- 3. Al iniciar Spring Boot contra 'sistema_pyp_v2' vacía, DataInitializer crea
--    automáticamente las cuentas ficticias de demostración con hash BCrypt.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS `sistema_pyp_v2`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `sistema_pyp_v2`;

-- ----------------------------------------------------------------------------
-- 1. Tabla principal: usuario (Pacientes y Personal de Salud)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `usuario` (
  `id_usuario` varchar(30) NOT NULL,
  `nombre` varchar(120) NOT NULL,
  `fecha_nacimiento` date NOT NULL,
  `sexo` varchar(30) NOT NULL,
  `edad` int NOT NULL,
  `telefono` varchar(30) NOT NULL,
  `correo` varchar(120) NOT NULL,
  `pais` varchar(80) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(120) NOT NULL,
  `tipo_usuario` varchar(30) NOT NULL,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `uk_usuario_username` (`username`),
  CONSTRAINT `chk_v2_edad` CHECK ((`edad` BETWEEN 0 AND 120)),
  CONSTRAINT `chk_v2_tipo_usuario` CHECK ((`tipo_usuario` IN ('PACIENTE', 'PERSONAL_SALUD')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. Tabla: sintoma (Diario preventivo de síntomas)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `sintoma` (
  `id_sintoma` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` varchar(30) NOT NULL,
  `sintoma` varchar(150) NOT NULL,
  `fecha` date NOT NULL,
  `hora` time NOT NULL,
  `intensidad` int NOT NULL,
  `observaciones` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id_sintoma`),
  KEY `idx_sintoma_usuario` (`id_usuario`),
  CONSTRAINT `fk_v2_sintoma_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE CASCADE,
  CONSTRAINT `chk_v2_intensidad_sintoma` CHECK ((`intensidad` BETWEEN 0 AND 10))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. Tabla: habito (Hábitos saludables y prevención)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `habito` (
  `id_habito` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` varchar(30) NOT NULL,
  `habito` varchar(150) NOT NULL,
  `frecuencia` varchar(50) NOT NULL,
  PRIMARY KEY (`id_habito`),
  KEY `idx_habito_usuario` (`id_usuario`),
  CONSTRAINT `fk_v2_habito_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. Tabla: medicamento (Catálogo base de medicamentos)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `medicamento` (
  `id_medicamento` bigint NOT NULL AUTO_INCREMENT,
  `medicamento` varchar(150) NOT NULL,
  PRIMARY KEY (`id_medicamento`),
  UNIQUE KEY `uk_v2_medicamento_nombre` (`medicamento`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. Tabla: registro_medicamento (Medicamentos formulados o reportados)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `registro_medicamento` (
  `id_registro` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` varchar(30) NOT NULL,
  `id_medicamento` bigint DEFAULT NULL,
  `otro_medicamento` varchar(150) DEFAULT NULL,
  `frecuencia` varchar(50) NOT NULL,
  `dosis` varchar(50) NOT NULL,
  `horario` varchar(100) NOT NULL,
  PRIMARY KEY (`id_registro`),
  KEY `idx_registro_usuario` (`id_usuario`),
  KEY `idx_registro_medicamento` (`id_medicamento`),
  CONSTRAINT `fk_v2_registro_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE CASCADE,
  CONSTRAINT `fk_v2_registro_medicamento` FOREIGN KEY (`id_medicamento`) REFERENCES `medicamento` (`id_medicamento`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. Tabla: antecedente (Antecedentes clínicos personales y familiares)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `antecedente` (
  `id_antecedente` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` varchar(30) NOT NULL,
  `tipo` varchar(20) NOT NULL,
  `descripcion` text NOT NULL,
  PRIMARY KEY (`id_antecedente`),
  KEY `idx_antecedente_usuario` (`id_usuario`),
  CONSTRAINT `fk_v2_antecedente_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE CASCADE,
  CONSTRAINT `chk_v2_tipo_antecedente` CHECK ((`tipo` IN ('PERSONAL', 'FAMILIAR')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. Tabla: alerta (Alertas preventivas y recomendaciones clínicas)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `alerta` (
  `id_alerta` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` varchar(30) NOT NULL,
  `mensaje` text NOT NULL,
  `fecha` date NOT NULL,
  `hora` time NOT NULL,
  `nivel` varchar(30) NOT NULL,
  PRIMARY KEY (`id_alerta`),
  KEY `idx_alerta_usuario` (`id_usuario`),
  CONSTRAINT `fk_v2_alerta_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 8. Tabla: contenido (Material educativo de Promoción y Prevención)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `contenido` (
  `id_contenido` bigint NOT NULL AUTO_INCREMENT,
  `titulo` varchar(200) NOT NULL,
  `descripcion` text,
  `url` text,
  PRIMARY KEY (`id_contenido`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
