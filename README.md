# Sistema PyP — Promoción y Prevención en Salud

Proyecto formativo desarrollado para el programa **Tecnólogo en Análisis y Desarrollo de Software (ADSO)** del **SENA – Centro Minero (Ficha 3336045)**, correspondiente a la evidencia **GA7-220501096-AA3-EV02** (*Módulos de software stand-alone, web y móvil codificados y probados*), dirigido a la instructora **Jenny Guio**.

---

## ¿Qué es el Sistema PyP y qué módulos resuelve?

**Sistema PyP** es una aplicación web orientada al seguimiento preventivo de la salud, diseñada para conectar al paciente con el profesional de salud y dejar atrás los registros aislados. En esta entrega se unificó el prototipo visual inicial con un backend completo en **Spring Boot** conectado de forma real a **MySQL**:

- **Registro e Inicio de Sesión (`/registro` y `/login`):** Permite crear cuentas reales en la base de datos MySQL con validaciones estrictas de datos (documento, fecha de nacimiento, edad entre 0 y 120 años, teléfono, correo, usuario y contraseña) e iniciar sesión según el rol (`PACIENTE` o `PERSONAL_SALUD`).
- **Panel del Paciente (`/paciente`):** Espacio personal donde el paciente consulta sus datos básicos, visualiza alertas preventivas y material educativo, y realiza operaciones completas (**crear, consultar, editar y eliminar**) sobre sus registros de **síntomas** y **hábitos saludables** directamente en MySQL.
- **Panel del Personal de Salud (`/salud`):** Panel clínico con indicadores reales en tiempo real (total de usuarios, pacientes activos, personal de salud y síntomas registrados), buscador de pacientes, consulta del historial clínico del paciente seleccionado, registro/edición de evoluciones clínicas y emisión de alertas preventivas.
- **Gestión Administrativa de Usuarios (`/usuarios`):** CRUD completo de usuarios registrados en la tabla `usuario` de MySQL con filtros por rol y búsqueda por nombre.
- **API REST (`/api/v1/usuarios` y `/api/v1/sintomas`):** Servicios web en formato JSON listos para ser consumidos desde el módulo móvil o clientes externos.

---

## Tecnologías utilizadas

- **Backend:** Java 21+, Spring Boot 3.3.5 (Spring MVC, Spring Data JPA / Hibernate, Jakarta Validation).
- **Base de datos:** MySQL 8+ (esquema `sistema_pyp`) y H2 en memoria para pruebas unitarias aisladas (`@ActiveProfiles("test")`).
- **Frontend:** HTML5, CSS3 personalizado (`sistema-pyp.css`) y plantillas dinámicas Thymeleaf integradas con el servidor.
- **Pruebas:** JUnit 5 + Spring Boot Test y pruebas automatizadas end-to-end sobre la interfaz web con Playwright.

---

## Estructura del proyecto

```text
pyp/
├── database/
│   └── sistema_pyp.sql          # Script SQL completo (estructura + datos de prueba)
├── docs/
│   └── capturas_pruebas/        # Evidencias visuales tomadas con Playwright
├── src/
│   ├── main/
│   │   ├── java/com/sistemapyp/
│   │   │   ├── config/          # Inicializador seguro de datos
│   │   │   ├── controller/      # Controladores Web MVC y API REST
│   │   │   ├── model/           # Entidades JPA con validaciones (@Entity)
│   │   │   ├── repository/      # Repositorios Spring Data JPA
│   │   │   └── service/         # Lógica de negocio y reglas de validación
│   │   └── resources/
│   │       ├── static/css/      # Hojas de estilo del Sistema PyP
│   │       ├── templates/       # Vistas Thymeleaf (auth, paciente, salud, usuarios)
│   │       └── application.properties
│   └── test/                    # Pruebas unitarias JUnit 5
├── pom.xml
├── mvnw / mvnw.cmd
└── README.md
```

---

## Cómo importar la base de datos y ejecutar el proyecto localmente

### 1. Importar el script SQL en MySQL

Asegúrate de tener **MySQL Server** encendido en el puerto `3306`. Luego importa el script incluido en `database/sistema_pyp.sql` desde MySQL Workbench o desde la terminal:

```bash
mysql -u root -p < database/sistema_pyp.sql
```

Esto creará automáticamente la base de datos `sistema_pyp`, sus 8 tablas (`usuario`, `sintoma`, `habito`, `medicamento`, `registro_medicamento`, `antecedente`, `alerta`, `contenido`), las llaves foráneas, restricciones `CHECK` y los registros iniciales de prueba.

> Si tu usuario o contraseña local de MySQL es diferente a `root` / `root`, actualízalos en `src/main/resources/application.properties` antes de arrancar.

### 2. Ejecutar las pruebas unitarias

```bash
./mvnw test
```
*(En Windows: `mvnw.cmd test`)*

### 3. Levantar la aplicación Spring Boot

```bash
./mvnw spring-boot:run
```
*(En Windows: `mvnw.cmd spring-boot:run`)*

Cuando termine de iniciar, abre en tu navegador:
- **Inicio de sesión:** http://localhost:8080/login
- **Registro de nuevos usuarios:** http://localhost:8080/registro
- **API REST de usuarios:** http://localhost:8080/api/v1/usuarios

### Credenciales de demostración incluidas en MySQL

- **Paciente:** usuario `linyer.altuzarra` — contraseña `1234`
- **Personal de Salud:** usuario `dr.carlos` — contraseña `1234`

*(También puedes registrar un usuario nuevo desde `/registro` e iniciar sesión inmediatamente con él).*

---

## Control de Versiones (Git y GitHub)

El código fuente del proyecto está versionado y disponible en el siguiente repositorio público de GitHub:

- **Enlace al repositorio:** https://github.com/Atakk214/pyp

Para verificar la rama principal y revisar el historial completo de commits desde la terminal, puedes ejecutar:

```bash
git clone https://github.com/Atakk214/pyp.git
cd pyp
git branch -a
git log --oneline --decorate
```

También es posible consultar directamente en GitHub la pestaña **Commits** sobre la rama `main` para validar la evolución desde el prototipo inicial hasta la unificación actual con Spring Boot, MySQL y las pruebas documentadas.

---

**Autoras:** Angie Catalina Garzón Duarte & Linyermar Miryet Altuzarra Balza  
**Programa:** Análisis y Desarrollo de Software (ADSO) — Ficha 3336045  
**Centro:** SENA Centro Minero
