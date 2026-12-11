# YourParking — Community Edition

Sistema de gestión de parqueaderos de código abierto. Incluye una **API REST** (Spring Boot) y una **aplicación web** (Angular 19) con una interfaz de administración completa.

<a href="#">
  <img alt="Spring Boot" src="https://img.shields.io/badge/Spring%20Boot-3.5.15-6DB33F?logo=spring&logoColor=white" />
  <img alt="Java" src="https://img.shields.io/badge/Java-17-007396?logo=openjdk&logoColor=white" />
  <img alt="Angular" src="https://img.shields.io/badge/Angular-19-DD0031?logo=angular&logoColor=white" />
  <img alt="Tailwind" src="https://img.shields.io/badge/Tailwind%20CSS-3-06B6D4?logo=tailwindcss&logoColor=white" />
  <img alt="PostgreSQL" src="https://img.shields.io/badge/PostgreSQL-17-336791?logo=postgresql&logoColor=white" />
  <img alt="License" src="https://img.shields.io/badge/License-Apache_2.0-blue.svg" />
</a>

---

##  Características

- **Autenticación y roles**: Spring Security + JWT con roles (`ADMIN`, `OPERATOR`, `SUPERVISOR`, `VIGILANTE`, `USER`). Contraseñas cifradas con BCrypt.
- **Gestión del parqueadero**: vehículos.
- **Facturación y tarifas**: precios configurables por tipo de vehículo y período, con cálculo automático.
- **Panel de administración**: CRUD completo de todas las entidades.
- **Documentación**: Swagger UI automática y API REST completa.

---

##  Estructura del monorepo

```
.
├── backend/       # API Spring Boot (Java 17, Maven)
├── frontend/      # SPA Angular 19 + Tailwind CSS (servida por Nginx)
├── db/            # Roles y esquema de la base (roles.sql)
├── scripts/       # Despliegue y preparación de release
├── docs/          # Documentación (índice en docs/README.md)
├── run.sh         # Arranque local en frío
└── .github/       # CI/CD (GitHub Actions)
```

---

##  Documentación

El índice canónico está en [`docs/README.md`](./docs/README.md). Accesos directos:

- **Arquitectura y desarrollo:** [ARQUITECTURA](./docs/specs/00-arquitectura.md) · [BACKEND](./docs/BACKEND.md) · [FRONTEND](./docs/FRONTEND.md) · [API](./docs/API.md)
- **Datos y dominio:** [DICCIONARIO_DATOS](./docs/DICCIONARIO_DATOS.md) · [MODELO_DOMINIO](./docs/MODELO_DOMINIO.md)
- **Operación:** [DEPLOYMENT](./docs/DEPLOYMENT.md)
- **Contribución y seguridad:** [CONTRIBUTING](./CONTRIBUTING.md) · [SECURITY](./SECURITY.md)

---

##  Inicio rápido

### Requisitos previos

- **Backend**: Java 17+, Maven 3.6+ (o `./mvnw`), PostgreSQL.
- **Frontend**: Node 20+, npm (Angular CLI).

La forma más rápida es el arranque en frío desde la raíz:

```bash
cp .env.example .env   # ajustar valores; nunca versionar .env
./run.sh up            # PostgreSQL + backend + frontend
```

También puedes levantar cada pieza por separado:

### Backend

```bash
cd backend
# Configura las variables de entorno (ver docs/DEPLOYMENT.md)
./mvnw spring-boot:run
```

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### Frontend

```bash
cd frontend
npm install
npm start
```

- App: `http://localhost:4200` (dev server de Angular; consume la API vía `apiUrl`)

---

##  Variables de entorno

### Backend (`docs/BACKEND.md`)

| Variable | Descripción |
| -------- | ----------- |
| `URL_DB` | URL JDBC de PostgreSQL |
| `USER_NAME`, `PASSWORD_DB` | Rol `app` de la base y su clave (con él trabaja la API) |
| `USER_NAME_MIGRADOR`, `PASSWORD_DB_MIGRADOR` | Rol `migrador` y su clave (solo Flyway; ver `docs/DEPLOYMENT.md`, «Base de datos») |
| `TOKEN_JWT` | Clave secreta para firmar JWT |
| `PORT` | Puerto HTTP (default 8080) |

### Frontend (`docs/FRONTEND.md`)

| Variable | Descripción |
| -------- | ----------- |
| `API_URL` | Build-arg del frontend en Docker: URL base de la API (`http://localhost:8080` en local) |

>  **Seguridad:** las credenciales reales viven en archivos `.env` **ignorados por git**. Nunca las subas al repositorio; si se filtran, rótalas.

---

##  Docker

```bash
cd backend
docker build -t parking-management-api .
docker run -p 8080:8080 parking-management-api
```

La imagen sirve para correr el backend en local. En producción no se usan imágenes: Heroku compila `backend/` y Vercel compila el frontend ([`docs/DEPLOYMENT.md`](./docs/DEPLOYMENT.md)).

---

##  Tecnologías

**Backend:** Spring Boot 3.5.15 · Spring Security + JWT · Spring Data JPA · PostgreSQL · SpringDoc OpenAPI · Lombok.

**Frontend:** Angular 19 · Angular CLI · TypeScript · Tailwind CSS 3 · RxJS · Nginx.

---

##  Autor

**Breiner Martínez**

- GitHub: [@Breynersmartinez](https://github.com/Breynersmartinez)
- Portfolio: https://my-portfolio-tau-green-52.vercel.app

---

##  Licencia

El proyecto se distribuye bajo la [Apache License 2.0](./LICENSE).
