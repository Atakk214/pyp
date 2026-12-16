# Sistema PyP — Promoción y Prevención en Salud

Proyecto formativo desarrollado para el programa **Tecnólogo en Análisis y Desarrollo de Software (ADSO)** del **SENA – Centro Minero (Ficha 3336045)**, dirigido a la instructora **Jenny Guio**.

Esta versión da continuidad a la evidencia **GA7-220501096-AA3-EV02** e implementa la evidencia **GA7-220501096-AA5-EV01** (*Diseño y desarrollo de servicios web — API REST de registro e inicio de sesión*).

> **Alcance académico:** Este proyecto es un **prototipo académico local** construido con fines formativos y datos ficticios. La autenticación actual implementa registro público de pacientes, inicio de sesión y hash de contraseñas con BCrypt, pero **todavía no implementa autorización completa (ni tokens JWT) sobre todas las rutas protegidas** del sistema.

---

## ¿Qué es el Sistema PyP y qué módulos resuelve?

**Sistema PyP** es una aplicación orientada al **diario de salud y seguimiento preventivo**, diseñada para conectar al paciente con el profesional de salud y dejar atrás los registros aislados:

- **API REST de Autenticación (`/api/v1/auth/registro` y `/api/v1/auth/login`):** Servicios web en formato JSON para registrar nuevos pacientes (asignando automáticamente el rol `PACIENTE` y guardando el hash de la contraseña con BCrypt) e iniciar sesión devolviendo respuestas claras de autenticación satisfactoria (`200 OK`) o incorrecta (`401 Unauthorized`), sin exponer nunca la contraseña.
- **Registro e Inicio de Sesión Web (`/registro` y `/login`):** Vistas Thymeleaf con validaciones de datos y sesiones HTTP. El registro público asigna siempre el rol `PACIENTE`.
- **Panel del Paciente (`/paciente`):** Consulta de datos personales, alertas preventivas, material educativo y gestión CRUD de **síntomas** y **hábitos saludables** en MySQL.
- **Panel del Personal de Salud (`/salud`):** Indicadores en tiempo real, buscador de pacientes, consulta del diario de síntomas y emisión de alertas preventivas.
- **Gestión Administrativa de Usuarios (`/usuarios`):** CRUD de usuarios registrados en MySQL con filtros por rol y búsqueda por nombre.
- **API REST de Dominio (`/api/v1/usuarios` y `/api/v1/sintomas`):** Servicios JSON para consumo desde clientes web o móviles.

---

## Tecnologías utilizadas

- **Backend:** Java 21, Spring Boot 3.3.5 (Spring MVC, Spring Data JPA / Hibernate, Jakarta Validation, `spring-security-crypto` con BCrypt).
- **Base de datos:** MySQL 8+ (esquema `sistema_pyp`) y H2 en memoria para pruebas automatizadas aisladas (`@ActiveProfiles("test")`).
- **Frontend actual:** HTML5, CSS3 (`sistema-pyp.css`) y plantillas dinámicas Thymeleaf.
- **Pruebas:** JUnit 5 + Spring Boot Test + MockMvc sobre H2.

---

## Estructura del proyecto

```text
pyp/
├── database/
│   ├── sistema_pyp.sql              # Script SQL histórico (evidencia AA3-EV02)
│   └── sistema_pyp_v2.sql           # Script SQL no destructivo para la BD limpia sistema_pyp_v2
├── docs/
│   ├── capturas_ide/                # Evidencias visuales previas del IDE
│   └── capturas_pruebas/            # Evidencias funcionales previas
├── src/
│   ├── main/
│   │   ├── java/com/sistemapyp/
│   │   │   ├── config/              # PasswordConfig (BCrypt) y DataInitializer
│   │   │   ├── controller/          # Controladores Web MVC y API REST (incluye AuthRestController)
│   │   │   ├── dto/                 # DTOs de entrada/salida para autenticación REST
│   │   │   ├── model/               # Entidades JPA con validaciones (@Entity)
│   │   │   ├── repository/          # Repositorios Spring Data JPA
│   │   │   └── service/             # Lógica de negocio y hash BCrypt
│   │   └── resources/
│   │       ├── static/css/          # Hojas de estilo del Sistema PyP
│   │       ├── templates/           # Vistas Thymeleaf (auth, paciente, salud, usuarios)
│   │       └── application.properties
│   └── test/                        # Pruebas automatizadas JUnit 5 + MockMvc (H2)
├── pom.xml
├── mvnw / mvnw.cmd
└── README.md
```

---

## Guía de instalación y ejecución local (para todo el equipo)

### Requisitos previos
- **Java 21** instalado y configurado en el `PATH`.
- **MySQL Server 8+** encendido en el puerto `3306`.
- **Git** instalado.

### 1. Clonar o actualizar el repositorio

```bash
git clone https://github.com/Atakk214/pyp.git
cd pyp
git checkout main
git pull origin main
```

*(Si deseas probar antes de fusionar el Pull Request, cambia a la rama `feat/GA7-220501096-AA5-EV01` con `git checkout feat/GA7-220501096-AA5-EV01`).*

### 2. Preparar la base de datos nueva `sistema_pyp_v2` (sin afectar bases anteriores)

Esta versión utiliza por defecto la base de datos **`sistema_pyp_v2`** para evitar conflictos con tablas antiguas de evidencias previas (`sistema_pyp` permanece intacta).

**Opción A (Recomendada — crea las 8 tablas completas con llaves foráneas y restricciones):**
```bash
mysql -u <tu_usuario_mysql> -p < database/sistema_pyp_v2.sql
```
*(También puedes abrir `database/sistema_pyp_v2.sql` en MySQL Workbench y ejecutarlo; es 100% no destructivo).*

**Opción B (Creación automática):**
Si no ejecutas el script manualmente, Spring Boot crea automáticamente la base `sistema_pyp_v2` y las 5 tablas JPA al iniciar gracias a `createDatabaseIfNotExist=true` y `ddl-auto=update`.

> Al arrancar por primera vez contra `sistema_pyp_v2` vacía, `DataInitializer` carga automáticamente los datos ficticios de demostración (usuarios con **hash BCrypt**, síntomas, hábitos, alertas y contenido educativo) sin duplicar registros en arranques posteriores.

### 3. Ejecutar las pruebas automatizadas (H2 en memoria, sin afectar MySQL)

En **Windows (PowerShell)**:
```powershell
.\mvnw.cmd test "-Dspring.profiles.active=test"
```

En **Linux / macOS**:
```bash
./mvnw test -Dspring.profiles.active=test
```

### 4. Configurar variables de entorno y levantar Spring Boot con MySQL

Por seguridad, `src/main/resources/application.properties` **no guarda credenciales reales en texto plano**; las lee desde variables de entorno (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).

En **Windows (PowerShell)**:
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/sistema_pyp_v2?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true"
$env:DB_USERNAME="tu_usuario_mysql"
$env:DB_PASSWORD="tu_password_mysql"
.\mvnw.cmd spring-boot:run
```

En **Linux / macOS**:
```bash
export DB_URL="jdbc:mysql://localhost:3306/sistema_pyp_v2?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true"
export DB_USERNAME="tu_usuario_mysql"
export DB_PASSWORD="tu_password_mysql"
./mvnw spring-boot:run
```

*(Nota: si usas el puerto `3306` y la base `sistema_pyp_v2`, `DB_URL` es opcional porque ya viene configurada como valor por defecto).*

Una vez iniciado el servidor en `http://localhost:8080`:
- **Login web:** http://localhost:8080/login
- **Registro web:** http://localhost:8080/registro
- **API REST Registro:** `POST http://localhost:8080/api/v1/auth/registro`
- **API REST Login:** `POST http://localhost:8080/api/v1/auth/login`

---

## Endpoints de la API REST de Autenticación (GA7-220501096-AA5-EV01)

Todas las peticiones deben incluir la cabecera `Content-Type: application/json`.

### 1. Registro público de paciente — `POST /api/v1/auth/registro`

Crea una cuenta nueva en MySQL asignando siempre el rol `PACIENTE` y almacenando la contraseña mediante hash **BCrypt**.

**Solicitud (Request JSON):**
```json
{
  "idUsuario": "1098765432",
  "nombre": "Laura Camila Prueba",
  "fechaNacimiento": "2002-05-18",
  "sexo": "FEMENINO",
  "edad": 24,
  "telefono": "3124567890",
  "correo": "laura.prueba@sistemapyp.edu.co",
  "pais": "Colombia",
  "username": "laura.prueba",
  "password": "ClaveDemo2026",
  "confirmarPassword": "ClaveDemo2026"
}
```

**Respuesta exitosa (`201 Created`):**
```json
{
  "autenticado": true,
  "mensaje": "Usuario registrado exitosamente con rol PACIENTE.",
  "usuario": {
    "idUsuario": "1098765432",
    "nombre": "Laura Camila Prueba",
    "fechaNacimiento": "2002-05-18",
    "sexo": "FEMENINO",
    "edad": 24,
    "telefono": "3124567890",
    "correo": "laura.prueba@sistemapyp.edu.co",
    "pais": "Colombia",
    "username": "laura.prueba",
    "tipoUsuario": "PACIENTE"
  }
}
```

**Posibles respuestas de error:**
- `400 Bad Request`: campos obligatorios vacíos, formato inválido o contraseñas que no coinciden.
- `409 Conflict`: el documento (`idUsuario`) o el nombre de usuario (`username`) ya está registrado.

---

### 2. Inicio de sesión — `POST /api/v1/auth/login`

Valida las credenciales ingresadas (`identificador` puede ser el `username` o el `idUsuario`, más `password`).

**Solicitud (Request JSON):**
```json
{
  "identificador": "laura.prueba",
  "password": "ClaveDemo2026"
}
```

**Respuesta de autenticación satisfactoria (`200 OK`):**
```json
{
  "autenticado": true,
  "mensaje": "Autenticación satisfactoria.",
  "usuario": {
    "idUsuario": "1098765432",
    "nombre": "Laura Camila Prueba",
    "fechaNacimiento": "2002-05-18",
    "sexo": "FEMENINO",
    "edad": 24,
    "telefono": "3124567890",
    "correo": "laura.prueba@sistemapyp.edu.co",
    "pais": "Colombia",
    "username": "laura.prueba",
    "tipoUsuario": "PACIENTE"
  }
}
```

**Respuesta de autenticación incorrecta (`401 Unauthorized`):**
```json
{
  "autenticado": false,
  "mensaje": "Error en la autenticación: usuario o contraseña incorrectos.",
  "usuario": null
}
```

**Error de validación (`400 Bad Request`):** se devuelve cuando `identificador` o `password` llegan vacíos.

> **Nota sobre tildes en Windows PowerShell 5.1:** La API responde siempre en `UTF-8` (`server.servlet.encoding.force-response=true`). En Postman, navegadores y React las tildes se ven correctamente de forma automática; si realizas pruebas desde Windows PowerShell 5.1, ejecuta `[Console]::OutputEncoding = [System.Text.Encoding]::UTF8` antes de consultar los endpoints.

---

## Resultados de pruebas verificadas (GA7-220501096-AA5-EV01)

### Pruebas manuales contra MySQL (`sistema_pyp_v2`, datos ficticios)
| Escenario probado | Endpoint | Código HTTP | Resultado verificado |
| :--- | :--- | :---: | :--- |
| Registro público de paciente | `POST /api/v1/auth/registro` | `201 Created` | `autenticado: true`, usuario registrado con rol `PACIENTE`, contraseña guardada con hash BCrypt y sin exponer `password` en JSON. |
| Inicio de sesión correcto | `POST /api/v1/auth/login` | `200 OK` | `autenticado: true`, mensaje `"Autenticación satisfactoria."` y datos del usuario sin contraseña. |
| Inicio de sesión incorrecto | `POST /api/v1/auth/login` | `401 Unauthorized` | `autenticado: false`, `usuario: null` y mensaje `"Error en la autenticación: usuario o contraseña incorrectos."`. |

### Pruebas automatizadas (JUnit 5 + MockMvc sobre H2)
- **`AuthRestControllerTest`:** 8 pruebas aprobadas (`API-01` a `API-08`).
- **`UsuarioServiceTest`:** 11 pruebas aprobadas (`CP01` a `CP11`).
- **Total:** `19/19` pruebas exitosas (`BUILD SUCCESS`).

---

## Control de Versiones (Git y GitHub)

El código fuente del proyecto está versionado en el siguiente repositorio de GitHub:

- **Enlace al repositorio:** https://github.com/Atakk214/pyp

```bash
git clone https://github.com/Atakk214/pyp.git
cd pyp
git branch -a
git log --oneline --decorate
```

---

**Autoras:** Angie Catalina Garzón Duarte & Linyermar Miryet Altuzarra Balza  
**Programa:** Análisis y Desarrollo de Software (ADSO) — Ficha 3336045  
**Centro:** SENA Centro Minero
