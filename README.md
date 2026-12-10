# TIF - Sistema Veterinario con JWT, RBAC y OAuth2 (GitHub y Google)

Proyecto desarrollado con **Spring Boot 3.5.0**, **Spring Security 6**, **JPA / Hibernate**, **MySQL**, **JWT (JSON Web Tokens)** y **OAuth2 Client (GitHub y Google)**. Combina la arquitectura de seguridad RBAC + JWT de `tpn8` con la autenticación OAuth2 y Form Login de `oauth2github`, adaptado íntegramente a las entidades del **DER Veterinaria**.

---

## 📋 Tabla de Contenidos

- [Tecnologías Utilizadas](#-tecnologías-utilizadas)
- [Modelo de Datos (DER Veterinaria + Seguridad RBAC)](#-modelo-de-datos-der-veterinaria--seguridad-rbac)
- [Arquitectura de Seguridad Dual (JWT + OAuth2)](#-arquitectura-de-seguridad-dual-jwt--oauth2)
- [Matriz de Control de Acceso por Endpoint](#-matriz-de-control-de-acceso-por-endpoint)
- [Usuarios y Datos Precargados (`initData`)](#-usuarios-y-datos-precargados-initdata)
- [Configuración de Variables de Entorno](#-configuración-de-variables-de-entorno)
- [Flujo de Autenticación OAuth2 con GitHub + Emisión de JWT](#-flujo-de-autenticación-oauth2-con-github--emisión-de-jwt)
- [Cómo Ejecutar el Proyecto](#-cómo-ejecutar-el-proyecto)
- [Pruebas con la Colección Bruno](#-pruebas-con-la-colección-bruno)

---

## 🛠 Tecnologías Utilizadas

- **Java 21 LTS**
- **Spring Boot 3.5.0**
- **Spring Security 6** (Dual `SecurityFilterChain`, `@EnableMethodSecurity`, JWT Stateless + OAuth2 Client + Form Login)
- **Spring Data JPA / Hibernate** + **MySQL 8**
- **Auth0 `java-jwt` 4.4.0** (Firma `HMAC256`)
- **Lombok** y **Bean Validation**
- **Maven** y **Bruno API Client**

---

## 🗄️ Modelo de Datos (DER Veterinaria + Seguridad RBAC)

### Entidades de Dominio (DER)

1. **`veterinarios`** (`Veterinario`):
   - `id` (`BIGINT` PK), `activo` (`BIT(1)`), `apellido` (`VARCHAR(100)`), `matricula` (`VARCHAR(30)` única), `nombre` (`VARCHAR(100)`), `especialidad` (`VARCHAR(100)`), `telefono` (`VARCHAR(30)`).
   - Relación `@OneToMany` hacia `Turno`.
2. **`mascotas`** (`Mascota`):
   - `id` (`BIGINT` PK), `especie` (`VARCHAR(50)`), `raza` (`VARCHAR(100)`), `nombre` (`VARCHAR(100)`), `fecha_nacimiento` (`DATE`), `dueno_nombre` (`VARCHAR(120)`), `dueno_telefono` (`VARCHAR(30)`).
   - Relación `@OneToMany` hacia `Turno` y `@OneToMany` hacia `HistoriaClinica`.
3. **`turnos`** (`Turno`):
   - `id` (`BIGINT` PK), `estado` (`ENUM`: `PENDIENTE`, `CONFIRMADO`, `ATENDIDO`, `CANCELADO`), `fecha_creacion` (`DATETIME(6)`), `fecha_hora` (`DATETIME(6)`), `motivo_consulta` (`VARCHAR(255)`).
   - Relaciones `@ManyToOne` con `Veterinario` (`veterinario_id`) y `Mascota` (`mascota_id`).
4. **`historias_clinicas`** (`HistoriaClinica`):
   - `id` (`BIGINT` PK), `alergias` (`VARCHAR(255)`), `peso` (`DOUBLE`), `vacunas` (`VARCHAR(500)`), `fecha_creacion` (`DATETIME(6)`), `observaciones` (`TEXT`).
   - Relación `@ManyToOne` con `Mascota` (`mascota_id`).

### Diagrama Relacional

```text
  ┌───────────────┐                  ┌───────────────┐                  ┌───────────────┐
  │   UserSec     │◄───(N)────(M)───►│     Role      │◄───(N)────(M)───►│  Permission   │
  └───────────────┘                  └───────────────┘                  └───────────────┘

  ┌───────────────┐ 1              N ┌───────────────┐ N              1 ┌───────────────┐
  │  Veterinario  │─────────────────►│     Turno     │◄─────────────────│    Mascota    │
  └───────────────┘                  └───────────────┘                  └───────────────┘
                                                                                │ 1
                                                                                │
                                                                                ▼ N
                                                                        ┌───────────────┐
                                                                        │HistoriaClinica│
                                                                        └───────────────┘
```

### Vinculación Lógica de Negocio

El módulo de seguridad (`users`, `roles`, `permissions`) permanece desacoplado de las tablas del dominio veterinario. Para validar que un `VETERINARIO` solo edite sus propios turnos (`PUT /api/turnos/{id}`), `TurnoService` compara el `username` del JWT contra la matrícula o el prefijo `vet.<nombre>` del veterinario asignado al turno.

---

## 🛡️ Arquitectura de Seguridad Dual (JWT + OAuth2)

`SecurityConfig` define dos cadenas de filtros ordenadas con `@Order`:

1. **Cadena API REST Stateless (`@Order(1)`, `/api/**` y `/auth/**`)**:
   - Política `SessionCreationPolicy.STATELESS`.
   - `POST /auth/login` público para emitir tokens JWT (`HMAC256`, expiración 30 minutos, emisor `VETERINARIA-SEC`).
   - Filtro `JwtTokenValidator` valida el header `Authorization: Bearer <jwt>` en cada petición.
   - Respuestas JSON estandarizadas para `401 Unauthorized` y `403 Forbidden` (sin redirecciones HTML a `/login`).
2. **Cadena Web / OAuth2 (`@Order(2)`, `/decirhola`, `/decirholasec`, `/login/**`, `/oauth2/**`, `/logout`)**:
   - Mantiene `formLogin` y `oauth2Login` con **GitHub** y **Google**.
   - Al completar el login OAuth2, `OAuth2AuthenticationSuccessHandler` busca o registra automáticamente al usuario en la tabla `users` (asignándole el rol `CLIENTE` por defecto) y devuelve en la respuesta JSON un **token JWT** listo para consumir la API REST (`/api/**`).

---

## 🔒 Matriz de Control de Acceso por Endpoint

| Endpoint | Método | Regla de Autorización | Acceso Permitido |
| :--- | :---: | :--- | :--- |
| `/decirhola` | `GET` | `permitAll()` | Público |
| `/decirholasec` | `GET` | `isAuthenticated()` | Usuario autenticado (Sesión / Form / OAuth2) |
| `/auth/login` | `POST` | `permitAll()` | Público (emite JWT) |
| `/auth/me` | `GET` | `isAuthenticated()` | Usuario autenticado con JWT |
| `/oauth2/authorization/github` | `GET` | `permitAll()` | Redirige a GitHub OAuth2 |
| `/oauth2/authorization/google` | `GET` | `permitAll()` | Redirige a Google OAuth2 |
| `/api/users/**`, `/api/roles/**`, `/api/permissions/**` | `GET, POST, PUT, DELETE` | `hasRole('ADMINISTRADOR')` | Solo Administradores |
| `/api/veterinarios`, `/api/veterinarios/activos`, `/api/veterinarios/{id}` | `GET` | `hasAnyRole('ADMINISTRADOR','VETERINARIO','RECEPCIONISTA','CLIENTE')` | Todos los roles autenticados |
| `/api/veterinarios/**` | `POST, PUT, DELETE` | `hasRole('ADMINISTRADOR')` | Solo Administradores |
| `/api/mascotas`, `/api/mascotas/{id}` | `GET` | `hasAnyRole('ADMINISTRADOR','VETERINARIO','RECEPCIONISTA','CLIENTE')` | Todos los roles autenticados |
| `/api/mascotas`, `/api/mascotas/{id}` | `POST, PUT` | `hasAnyRole('ADMINISTRADOR','RECEPCIONISTA')` | Administrador y Recepcionista |
| `/api/mascotas/{id}` | `DELETE` | `hasRole('ADMINISTRADOR')` | Solo Administradores |
| `/api/turnos`, `/api/turnos/{id}` | `GET` | `hasAnyRole('ADMINISTRADOR','VETERINARIO','RECEPCIONISTA','CLIENTE')` | Todos los roles autenticados |
| `/api/turnos` | `POST` | `hasAnyRole('ADMINISTRADOR','RECEPCIONISTA')` | Administrador y Recepcionista |
| `/api/turnos/{id}` | `PUT` | `hasAnyRole('ADMINISTRADOR','RECEPCIONISTA','VETERINARIO')` | Admin, Recepcionista o **Veterinario titular del turno** |
| `/api/turnos/{id}` | `DELETE` | `hasRole('ADMINISTRADOR')` | Solo Administradores |
| `/api/historias-clinicas/**` | `GET, POST, PUT` | `hasAnyRole('ADMINISTRADOR','VETERINARIO')` | Administrador y Veterinario (Recepcionista y Cliente **NO**) |
| `/api/historias-clinicas/{id}` | `DELETE` | `hasRole('ADMINISTRADOR')` | Solo Administradores |

---

## 👥 Usuarios y Datos Precargados (`initData`)

Al iniciar la aplicación se crean automáticamente en `tif_veterinaria`:

| Usuario | Contraseña | Rol | Permisos Principales |
| :--- | :---: | :--- | :--- |
| `admin` | `1234` | `ADMINISTRADOR` | CRUD total sobre usuarios, roles, permisos y entidades veterinarias |
| `vet.carlos` | `1234` | `VETERINARIO` | Lee todo; crea/edita historias clínicas; edita su propio turno (Turno 1) |
| `vet.maria` | `1234` | `VETERINARIO` | Lee todo; crea/edita historias clínicas; edita su propio turno (Turno 2) |
| `recep.laura` | `1234` | `RECEPCIONISTA` | Gestiona mascotas y turnos; no accede a historias clínicas ni veterinarios |
| `cliente.ana` | `1234` | `CLIENTE` | Consulta veterinarios, mascotas y turnos |

### Datos de dominio iniciales:
- **Veterinarios**: `Carlos Perez` (`MP-1001`, Clínica General) y `Maria Lopez` (`MP-1002`, Cirugía).
- **Mascotas**: `Firulais` (Perro Labrador, dueña `Ana Diaz`) y `Mishi` (Gato Siamés, dueño `Lucas Paz`).
- **Turnos**: Turno 1 (`Firulais` con `Carlos Perez`) y Turno 2 (`Mishi` con `Maria Lopez`).
- **Historias Clínicas**: Registros clínicos iniciales para `Firulais` y `Mishi`.

---

## ⚙ Configuración de Variables de Entorno

En `src/main/resources/application.properties` las credenciales sensibles se configuran mediante variables de entorno (con valores por defecto seguros para desarrollo/pruebas):

```properties
# JWT
PRIVATE_KEY=tu_clave_secreta_hmac256
USER_GENERATOR=VETERINARIA-SEC

# OAuth2 GitHub (Callback: http://localhost:8080/login/oauth2/code/github)
GH_CLIENT_ID=tu_github_client_id
GH_CLIENT_SECRET=tu_github_client_secret

# OAuth2 Google (Callback: http://localhost:8080/login/oauth2/code/google)
GOOGLE_CLIENT_ID=tu_google_client_id
GOOGLE_CLIENT_SECRET=tu_google_client_secret
```

---

## 🔄 Flujo de Autenticación OAuth2 con GitHub + Emisión de JWT

```mermaid
sequenceDiagram
    autonumber
    actor Usuario
    participant Browser as Navegador
    participant Spring as Spring Boot (localhost:8080)
    participant GitHub as GitHub OAuth2

    Usuario->>Browser: Ingresa a /oauth2/authorization/github
    Browser->>Spring: GET /oauth2/authorization/github
    Spring-->>Browser: 302 Redirect a github.com/login/oauth/authorize
    Browser->>GitHub: Usuario inicia sesion y autoriza la app
    GitHub-->>Browser: 302 Redirect a /login/oauth2/code/github?code=...
    Browser->>Spring: GET /login/oauth2/code/github
    Spring->>GitHub: Intercambia code por Access Token y obtiene perfil
    Note over Spring: OAuth2AuthenticationSuccessHandler busca o crea<br/>UserSec en MySQL con rol CLIENTE y firma un JWT
    Spring-->>Browser: 200 OK JSON { username, provider, jwt, status }
    Usuario->>Spring: GET /api/mascotas (Authorization: Bearer <jwt>)
    Spring-->>Usuario: 200 OK (Lista de mascotas)
```

---

## 🚀 Cómo Ejecutar el Proyecto

1. **Requisitos previos**:
   - Java 21 LTS instalado.
   - MySQL Server corriendo en `localhost:3306` con usuario `root` y contraseña `1234` (la base `tif_veterinaria` se crea automáticamente).
2. **Levantar la aplicación**:
   ```bash
   cd veterinaria
   ./mvnw spring-boot:run
   ```
3. **Ejecutar los tests de integración**:
   ```bash
   ./mvnw test
   ```

### Ejecutar con Docker

```bash
docker compose up --build
```

La aplicación estará en `http://localhost:8080` y MySQL en `localhost:3307`.
El procedimiento completo para Render/GitHub está documentado en
[`DEPLOYMENT.md`](./DEPLOYMENT.md).

---

## 🧪 Pruebas con la Colección Bruno

La colección se encuentra en [`bruno/`](./bruno/) configurada con el entorno [`Local.bru`](./bruno/environments/Local.bru) (`baseUrl = http://localhost:8080`):

```text
veterinaria/bruno/
├── 00-OAuth2 y Sesion/        # /decirhola, /decirholasec, Form Login, GitHub/Google OAuth2, Logout
├── 01-Autenticacion JWT/      # Login Admin, Veterinario, Recepcionista, Cliente, /auth/me y 401
├── 02-Gestion Usuarios/       # CRUD de usuarios, roles y permisos (solo ADMIN)
├── 03-Veterinarios/           # CRUD de veterinarios (DER)
├── 04-Mascotas/               # CRUD de mascotas (DER)
├── 05-Turnos/                 # CRUD de turnos + validacion de turno propio vs ajeno (DER)
├── 06-Historias Clinicas/     # CRUD de historias clinicas (solo ADMIN y VETERINARIO)
└── 07-Seguridad General/      # Peticiones sin token o con token manipulado (401 JSON)
```

### Pasos recomendados en Bruno:
1. Abrir **Bruno** -> **Open Collection** -> seleccionar `veterinaria/bruno`.
2. Elegir el entorno **Local** arriba a la derecha.
3. Ejecutar primero los 4 logins válidos en `01-Autenticacion JWT/` para guardar `{{token_admin}}`, `{{token_veterinario}}`, `{{token_recepcionista}}` y `{{token_cliente}}`.
4. Probar las carpetas `02` a `07` y los flujos de sesión/OAuth2 en `00-OAuth2 y Sesion/`.
