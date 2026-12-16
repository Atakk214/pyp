# Sistema PyP — Promoción y Prevención en Salud

Proyecto formativo desarrollado para el programa **Tecnólogo en Análisis y Desarrollo de Software (ADSO)** del **SENA – Centro Minero | Regional Boyacá (Ficha 3336045)**, dirigido a la instructora **Jenny Guio**.

Esta versión consolida la continuidad del ciclo formativo implementando la evidencia **GA7-220501096-AA4-EV03** (*Componente front-end del proyecto formativo en React*), integrada directamente con el backend Spring Boot, la base de datos MySQL (`sistema_pyp_v2`) y la API REST de autenticación desarrollada en **GA7-220501096-AA5-EV01**.

> **Alcance académico:** Este proyecto es un **prototipo académico local** diseñado exclusivamente con fines formativos y **datos ficticios**. El Sistema PyP funciona como un **diario de salud y seguimiento preventivo** (no es un sistema de agendamiento de citas). Las restricciones de acceso entre vistas y el modo de solo consulta del personal de salud se aplican actualmente en el front-end; la autorización efectiva por roles en el servidor y el uso de tokens (como JWT) quedan documentados como pendientes para iteraciones futuras.

---

## 1. Descripción y objetivo del Sistema PyP

**Sistema PyP** facilita el seguimiento preventivo cotidiano de la salud permitiendo al paciente registrar su evolución diaria (síntomas y hábitos saludables), consultar alertas preventivas y revisar material educativo, mientras el personal de salud realiza acompañamiento de consulta y seguimiento preventivo sobre el historial de los pacientes registrados.

---

## 2. Tecnologías utilizadas

- **Front-end (React):** React 19, Vite 6, JavaScript (ES2022), CSS3 con variables personalizadas y diseño responsive, ESLint 9 y consumo de API REST mediante `fetch`.
- **Back-end:** Java 21, Spring Boot 3.3.5 (Spring Web MVC, Spring Data JPA / Hibernate, Jakarta Validation, `spring-security-crypto` con hash BCrypt).
- **Vistas heredadas conservadas:** HTML5, CSS3 y plantillas Thymeleaf en `src/main/resources/templates/`.
- **Base de datos:** MySQL 8+ (esquema `sistema_pyp_v2`, conservando el script histórico `sistema_pyp.sql`) y H2 en memoria para pruebas automatizadas aisladas (`@ActiveProfiles("test")`).
- **Pruebas y verificación:** JUnit 5 + Spring Boot Test + MockMvc (backend) y ESLint + Vite Build (front-end).

---

## 3. Arquitectura y estructura de carpetas

El proyecto adopta una arquitectura cliente-servidor desacoplada sobre el mismo repositorio:
- **Backend (`src/`):** Spring Boot en `http://localhost:8080`, organizado en capas (`controller`, `dto`, `service`, `repository`, `model`, `config`). Conserva tanto los endpoints REST `/api/v1/**` como las vistas Thymeleaf previas.
- **Front-end (`frontend/`):** SPA ligera en React + Vite en `http://localhost:5173`, organizada en `pages/`, `components/`, `services/` y `styles/`, usando componentes funcionales, `props`, `useState`, `useEffect` y `fetch`.

```text
pyp/
├── database/
│   ├── sistema_pyp.sql                   # Script SQL histórico (AA3-EV02)
│   └── sistema_pyp_v2.sql                # Script SQL no destructivo (esquema limpio sistema_pyp_v2)
├── docs/
│   ├── capturas_ide/                     # Evidencias históricas del IDE
│   └── capturas_pruebas/                 # Evidencias funcionales históricas
├── frontend/                             # Componente front-end React (GA7-220501096-AA4-EV03)
│   ├── index.html
│   ├── package.json
│   ├── package-lock.json                 # Bloqueo de versiones para reproducibilidad
│   ├── vite.config.js
│   ├── eslint.config.js
│   └── src/
│       ├── main.jsx
│       ├── App.jsx
│       ├── styles/
│       │   └── sistema-pyp.css           # Paleta Azul índigo y malva + diseño responsive
│       ├── services/                     # Consumo real de la API REST con fetch
│       │   ├── apiConfig.js
│       │   ├── authService.js
│       │   ├── sintomaService.js
│       │   ├── habitoService.js
│       │   ├── alertaService.js
│       │   ├── contenidoService.js
│       │   └── usuarioService.js
│       ├── components/                   # 16 componentes funcionales reutilizables
│       │   ├── Icons.jsx
│       │   ├── Navbar.jsx
│       │   ├── Sidebar.jsx
│       │   ├── Footer.jsx
│       │   ├── AlertMessage.jsx
│       │   ├── MetricCard.jsx
│       │   ├── FormField.jsx
│       │   ├── IntensityBadge.jsx
│       │   ├── ConfirmDialog.jsx
│       │   ├── SymptomForm.jsx
│       │   ├── SymptomTable.jsx
│       │   ├── HabitForm.jsx
│       │   ├── HabitList.jsx
│       │   ├── AlertsList.jsx
│       │   ├── EducationList.jsx
│       │   └── ProfileSection.jsx
│       └── pages/                        # Pantallas principales
│           ├── LoginPage.jsx
│           ├── RegisterPage.jsx
│           ├── PacienteDashboardPage.jsx
│           └── SaludDashboardPage.jsx
├── src/
│   ├── main/
│   │   ├── java/com/sistemapyp/
│   │   │   ├── config/                   # PasswordConfig (BCrypt) y DataInitializer
│   │   │   ├── controller/               # Controladores Web MVC y API REST
│   │   │   ├── dto/                      # DTOs de autenticación REST
│   │   │   ├── model/                    # Entidades JPA (@Entity)
│   │   │   ├── repository/               # Repositorios Spring Data JPA
│   │   │   └── service/                  # Lógica de negocio y reglas de validación
│   │   └── resources/
│   │       ├── static/css/
│   │       ├── templates/                # Vistas Thymeleaf conservadas
│   │       └── application.properties    # Credenciales por variables de entorno
│   └── test/                             # Pruebas automatizadas JUnit 5 + MockMvc (H2)
├── pom.xml
├── mvnw / mvnw.cmd
└── README.md
```

---

## 4. Funcionalidades implementadas por tipo de usuario

### Acceso público
- **Inicio de sesión (`LoginPage`):** autenticación por nombre de usuario o número de documento contra `POST /api/v1/auth/login`, con manejo de errores, estado de carga y limpieza inmediata de la contraseña (nunca se almacena la contraseña en el navegador).
- **Registro público de pacientes (`RegisterPage`):** validaciones en cliente y servidor contra `POST /api/v1/auth/registro`, cálculo sugerido de edad desde la fecha de nacimiento, asignación fija del rol `PACIENTE` y almacenamiento con hash BCrypt.

### Panel del Paciente (`PacienteDashboardPage`)
Organizado mediante menú lateral responsive (`Sidebar`):
- **Inicio:** resumen con 4 tarjetas de indicadores reales (síntomas registrados, intensidad promedio, hábitos saludables y alertas preventivas) más accesos rápidos.
- **Mis síntomas:** registro con escala interactiva `0–10`, consulta del historial y eliminación con diálogo modal de confirmación (`ConfirmDialog`).
- **Mis hábitos saludables:** registro de rutinas preventivas con frecuencia, consulta y eliminación con confirmación.
- **Mis alertas:** consulta de las alertas preventivas existentes asociadas al usuario (solo lectura).
- **Educación en salud:** consulta del material educativo de promoción y prevención con enlaces externos.
- **Mi perfil:** consulta de datos personales de la cuenta.

### Panel del Personal de Salud (`SaludDashboardPage` — Consulta y seguimiento preventivo)
Organizado mediante menú lateral responsive (`Sidebar`), con rol estrictamente de **consulta y seguimiento**:
- **Inicio:** indicadores generales en tiempo real (total de usuarios, pacientes activos, personal de salud y total de registros de síntomas) y accesos rápidos.
- **Pacientes:** buscador por nombre o documento y selección del paciente en seguimiento.
- **Consulta de síntomas:** visualización en modo solo lectura del historial de síntomas del paciente seleccionado (sin controles de creación, edición ni eliminación).
- **Consulta de hábitos:** visualización en modo solo lectura de los hábitos saludables del paciente seleccionado.
- **Educación en salud:** consulta del material educativo preventivo.
- **Mi perfil:** consulta de datos de la cuenta profesional.

---

## 5. Componentes reutilizables y trazabilidad con evidencias anteriores

### Trazabilidad del ciclo de software
- **AA2-EV02:** primeros módulos web con Servlets/JSP y modelo relacional inicial en MySQL.
- **AA3-EV01 y AA3-EV02:** migración a Spring Boot 3.3.5 + JPA + Thymeleaf y pruebas automatizadas/funcionales.
- **AA5-EV01:** API REST de registro e inicio de sesión (`/api/v1/auth/registro` y `/api/v1/auth/login`) con hash BCrypt, DTOs, variables de entorno y `sistema_pyp_v2.sql`.
- **AA4-EV03 (esta entrega):** componente front-end en React + Vite conectado a la API REST del backend.

### Equivalencia con los módulos propuestos en `AA4-EV02` y componentes reutilizables
| Módulo / Bloque conceptual (`AA4-EV02`) | Implementación en React (`AA4-EV03`) | Componentes reutilizables empleados |
| :--- | :--- | :--- |
| Encabezado, menú y pie institucional | Navegación adaptable por rol | `Navbar`, `Sidebar`, `Footer`, `Icons` |
| Inicio de sesión y Registro | `LoginPage`, `RegisterPage` | `FormField`, `AlertMessage`, `Footer` |
| Dashboard del Paciente | `PacienteDashboardPage` | `MetricCard`, `Sidebar`, `AlertMessage` |
| Diario de Síntomas | Sección *Mis síntomas* / *Consulta de síntomas* | `SymptomForm`, `SymptomTable`, `IntensityBadge`, `ConfirmDialog` |
| Hábitos Saludables | Sección *Mis hábitos saludables* / *Consulta de hábitos* | `HabitForm`, `HabitList`, `ConfirmDialog` |
| Alertas Preventivas | Sección *Mis alertas* (solo consulta) | `AlertsList` |
| Educación en Salud | Sección *Educación en salud* | `EducationList` |
| Perfil de Usuario | Sección *Mi perfil* | `ProfileSection` |

---

## 6. Identidad visual y diseño responsive

La hoja de estilos [sistema-pyp.css](frontend/src/styles/sistema-pyp.css) centraliza mediante variables CSS la paleta definitiva **Azul índigo y malva**:
- **Azul índigo principal (`#4F5FA8`):** acciones principales, encabezados y perfil del paciente.
- **Violeta (`#7963A6`):** identificación visual del personal de salud.
- **Rosa empolvado (`#BC91B3`) y Lavanda (`#E5DDF2`):** acentos decorativos suaves y estados activos con alto contraste de lectura.
- **Superficies:** fondo general `#F8F6FB` y tarjetas `#FFFFFF`.
- **Estados semánticos:** verde reservado exclusivamente para mensajes de éxito e indicadores positivos; rojo para errores, intensidad alta y acciones destructivas.
- **Diseño responsive:** probado en escritorio, tablet (`<= 960px`) y móvil (`<= 640px`), con menú lateral que se transforma en panel deslizable (*drawer*), grillas adaptables a una columna y tablas con desplazamiento horizontal seguro.

---

## 7. Endpoints REST utilizados por el front-end

Todas las peticiones de escritura envían `Content-Type: application/json`.

| Método | Endpoint | Propósito | Estado en el prototipo |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/registro` | Registro público de paciente (rol `PACIENTE` + BCrypt) | `AA5-EV01` (intacto) |
| `POST` | `/api/v1/auth/login` | Inicio de sesión (`200 OK` / `401 Unauthorized`) | `AA5-EV01` (intacto) |
| `GET` | `/api/v1/sintomas` | Conteo/listado general de síntomas | Existente |
| `GET` | `/api/v1/sintomas/usuario/{idUsuario}` | Historial de síntomas de un paciente | Existente |
| `POST` | `/api/v1/sintomas` | Registro de síntoma por el paciente | Existente |
| `DELETE` | `/api/v1/sintomas/{id}` | Eliminación de síntoma por el paciente | Existente |
| `GET` | `/api/v1/usuarios` | Listado de usuarios (sin contraseñas) para panel de salud | Existente |
| `GET` | `/api/v1/habitos/usuario/{idUsuario}` | Consulta de hábitos saludables de un paciente | Nuevo aditivo (`HabitoService`) |
| `POST` | `/api/v1/habitos` | Registro de hábito saludable por el paciente | Nuevo aditivo (`HabitoService`) |
| `DELETE` | `/api/v1/habitos/{id}` | Eliminación de hábito saludable por el paciente | Nuevo aditivo (`HabitoService`) |
| `GET` | `/api/v1/alertas/usuario/{idUsuario}` | Solo consulta de alertas preventivas existentes | Nuevo aditivo (`AlertaService`) |
| `GET` | `/api/v1/contenidos` | Consulta de material educativo en salud | Nuevo aditivo (`AlertaService`) |

---

## 8. Instalación y ejecución local (Backend + Front-end)

### Requisitos previos
- **Java 21**, **MySQL Server 8+** (puerto `3306`), **Node.js 20+** (probado en `v26.15.0` y `npm 11.21.3`) y **Git**.

### Paso 1 — Preparar la base de datos `sistema_pyp_v2` (no destructivo)
Ejecuta `database/sistema_pyp_v2.sql` en MySQL Workbench o por terminal (conserva intacta cualquier base anterior `sistema_pyp`):
```bash
mysql -u <tu_usuario_mysql> -p < database/sistema_pyp_v2.sql
```
*(Al iniciar Spring Boot sobre `sistema_pyp_v2` vacía, `DataInitializer` carga automáticamente los datos ficticios de prueba con contraseñas en hash BCrypt).*

### Paso 2 — Iniciar el Backend Spring Boot (Puerto `8080`)
En **Windows (PowerShell)**:
```powershell
cd pyp
$env:DB_USERNAME="tu_usuario_mysql"
$env:DB_PASSWORD="tu_password_mysql"
.\mvnw.cmd spring-boot:run
```
En **Linux / macOS**:
```bash
cd pyp
export DB_USERNAME="tu_usuario_mysql"
export DB_PASSWORD="tu_password_mysql"
./mvnw spring-boot:run
```

### Paso 3 — Instalar dependencias e iniciar el Front-end React (Puerto `5173`)
En una segunda terminal:
```powershell
cd pyp\frontend
npm.cmd install
npm.cmd run dev
```
*(En Linux/macOS o Git Bash puedes usar `npm install` y `npm run dev`).*

Una vez ambos servidores estén activos:
- **Aplicación React (AA4-EV03):** http://localhost:5173
- **Vistas Thymeleaf conservadas:** http://localhost:8080/login

---

## 9. Resultados de pruebas automatizadas y verificaciones

### Pruebas automatizadas del backend (JUnit 5 + MockMvc sobre H2)
```powershell
.\mvnw.cmd test "-Dspring.profiles.active=test"
```
- `AuthRestControllerTest`: **8/8 aprobadas** (`API-01` a `API-08`).
- `ModulosPreventivosRestControllerTest`: **4/4 aprobadas** (`MOD-01` a `MOD-04`).
- `UsuarioServiceTest`: **11/11 aprobadas** (`CP01` a `CP11`).
- **Total backend:** **23/23 pruebas exitosas (`BUILD SUCCESS`)**.

### Verificaciones del front-end React
- **Estándares de codificación (`npm.cmd run lint`):** **0 errores y 0 advertencias**.
- **Compilación de producción (`npm.cmd run build`):** exitosa (`56 modules transformed`, sin errores).

---

## 10. Limitaciones actuales y módulos pendientes

### Limitaciones del prototipo académico
- Entorno pensado únicamente para pruebas académicas locales con **datos ficticios**.
- La API REST valida credenciales con BCrypt en `/api/v1/auth/login`, pero aún no emite tokens JWT ni valida sesiones/roles en el servidor sobre `/api/v1/sintomas`, `/api/v1/habitos`, `/api/v1/alertas` o `/api/v1/usuarios`.
- La separación de vistas y el modo de solo consulta del personal de salud operan en la interfaz React y no reemplazan la autorización en el backend.
- El navegador nunca almacena contraseñas (`sessionStorage` guarda únicamente el resumen público del usuario durante la sesión).

### Módulos pendientes para futuras iteraciones
- **Registro y seguimiento de medicamentos** (tablas `medicamento` y `registro_medicamento` ya reservadas en SQL).
- **Antecedentes de salud personales y familiares** (tabla `antecedente` ya reservada en SQL).
- **Generación automática de alertas del sistema** a partir de reglas clínicas validadas.
- **Autorización efectiva por roles en el servidor** (Spring Security / tokens de sesión en todas las rutas protegidas).

---

## 11. Control de versiones (Git y GitHub)

- **Repositorio:** https://github.com/Atakk214/pyp

```bash
git clone https://github.com/Atakk214/pyp.git
cd pyp
git branch -a
git log --oneline --decorate
```

---

**Autoras:** Angie Catalina Garzón Duarte & Linyermar Miryet Altuzarra Balza  
**Programa:** Análisis y Desarrollo de Software (ADSO) — Ficha 3336045  
**Centro:** SENA Centro Minero | Regional Boyacá
