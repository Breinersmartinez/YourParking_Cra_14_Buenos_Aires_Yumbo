# ⚙️ Backend — Spring Boot

API REST de **YourParking** construida con **Spring Boot 3.5.15** (Java 17), empaquetada con Maven y localizada en la carpeta `backend/`.

---

## Estructura del paquete

```
src/main/java/com/example/parking_management/
├── ParkingManagementApplication.java   # Clase de arranque
├── audit/Auditable.java                # Entidad base auditable
├── config/
│   ├── SecurityConfig.java             # Configuración de seguridad + CORS
│   └── documentationConfig/SwaggerOpenApiConfig.java
├── controller/                         # Controladores REST
│   ├── AuthController.java
│   ├── UserController.java
│   ├── ClienteController.java
│   ├── MotoController.java
│   └── NegocioController.java
├── dto/                                # Objetos de transferencia (Request/Response)
├── cuenta/                             # Precios: dominio en Java puro, casos de uso y adaptadores (RNF-23)
│   ├── dominio/
│   ├── casosdeuso/
│   └── adaptadores/                    # Controladores, entidades JPA y DTO de precios
├── jwt/
│   ├── JwtAuthenticationFilter.java    # Filtro que valida el token por petición
│   └── JwtService.java                 # Generación/validación de JWT
├── model/                              # Entidades JPA + enums
├── repository/                         # Repositorios Spring Data JPA
└── service/                            # Lógica de negocio
```

---

## Seguridad y autenticación

- **Autenticación**: `POST /api/auth/login` devuelve un JWT firmado con la clave `TOKEN_JWT`.
- **Filtro JWT**: `JwtAuthenticationFilter` intercepta cada petición, lee la cabecera `Authorization: Bearer <token>`, lo valida y carga el usuario vía `CustomUserDetailsService`.
- **Roles**: `Role` enum → `ADMIN`, `OPERATOR`.
- **Contraseñas**: se almacenan y validan cifradas con **BCrypt**.
- **CORS**: `SecurityConfig` permite los orígenes de las aplicaciones frontend (local y producción) y los métodos `GET, POST, PUT, PATCH, DELETE, OPTIONS`, exponiendo la cabecera `Authorization`.

> El permiso de cada endpoint se pide con `@PreAuthorize` y lo decide `permiso/Permisos.java` (rol, módulo y acción).

---

## Modelo de datos

Entidades principales (paquete `model/`):

| Entidad | Descripción |
| ------- | ----------- |
| `User` | Usuario (cliente o staff) con rol y tipo de identificación. |
| `Cliente` | Vecino o cliente por días, sin inicio de sesión (RF-01). |
| `Moto` | Moto de un cliente, con placa opcional (RF-02). |
| `PlanMoto` | Plan de una moto desde una fecha; los cambios se guardan como historia (D53(5)). |
| `PrecioJpa` | Precio de un concepto desde una fecha, con anulación (RF-16). En `cuenta/adaptadores/`. |
| `PrecioPropioJpa` | Precio propio de una moto por días desde una fecha (RF-17). En `cuenta/adaptadores/`. |
| `Negocio` | Nombre y contacto del negocio, en una sola fila (RF-37). |

### Enums centrales

`Role`, `IdentificationType`, `TipoPlan`.

El frontend los replica en `core/enums.ts` y `core/models.ts`.

---

## Configuración (`application.properties`)

El backend se configura mediante **variables de entorno** (para no exponer credenciales en el repositorio):

| Propiedad | Variable de entorno | Descripción |
| --------- | ------------------- | ----------- |
| `spring.datasource.url` | `URL_DB` | URL JDBC de PostgreSQL. |
| `spring.datasource.username` | `USER_NAME` | Rol `app` de la BD. |
| `spring.datasource.password` | `PASSWORD_DB` | Clave de `app`. |
| `spring.flyway.user` | `USER_NAME_MIGRADOR` | Rol `migrador`, dueño del esquema `parqueadero`; solo para Flyway. |
| `spring.flyway.password` | `PASSWORD_DB_MIGRADOR` | Clave de `migrador`. |
| `jwt.secret.key` | `TOKEN_JWT` | Clave secreta para firmar JWT. |
| `server.port` | `PORT` | Puerto HTTP (por defecto 8080). |

Otros valores fijos: puerto del servidor `8080`, expiración del JWT `86400000` ms (24 h) y Swagger en `/swagger-ui.html`.

> ⚠️ **Seguridad:** el archivo `backend/.env` contiene credenciales reales y está **ignorado por git**. No debe subirse al repositorio. Si se filtra, rota las credenciales inmediatamente.

---

## Compilación y ejecución

```bash
cd backend
./mvnw spring-boot:run          # ejecutar en local
./mvnw -q compile               # compilar
./mvnw clean package -DskipTests   # empaquetar .jar
```

---

## Base de datos

- Motor: **PostgreSQL** (driver `org.postgresql`).
- Las tablas las crea Flyway con `src/main/resources/db/migration/` en el esquema `parqueadero`; los roles y el esquema, `db/roles.sql` (ver `docs/DEPLOYMENT.md`, «Base de datos»).
- El script del sistema anterior quedó en `docs/legado/parking_management.sql`.
- En pruebas automáticas se usa **H2** en memoria (`src/test/resources/application.properties`).
