# Documentación — YourParking

Índice canónico de la documentación del core. El harness de IA no forma parte de este índice: vive
solo en las ramas de desarrollo y se excluye de `main` con `scripts/prepare-release.sh`.

> **Alcance:** backend, frontend, datos y operación.
> **Audiencia:** desarrollo, operaciones y mantenimiento.

## Estado del proyecto

YourParking — Community Edition es un monorepo con:

- **Backend:** API REST con Spring Boot 3.5.15 (Java 17), Spring Security + JWT, Spring Data JPA y
  PostgreSQL.
- **Frontend:** SPA Angular 19 con Tailwind CSS 3.
- **Operación:** Docker Compose, GitHub Actions, Prometheus y Grafana.

## Índice

| Área | Documento | Contenido | Estado |
| ---- | --------- | --------- | ------ |
| Visión general | [ARQUITECTURA.md](./ARQUITECTURA.md) | Componentes, stack y flujo de autenticación. | Vigente |
| Backend | [BACKEND.md](./BACKEND.md) | Estructura, seguridad, configuración y modelo de datos. | Vigente |
| API | [API.md](./API.md) | Endpoints REST, autenticación y códigos de respuesta. | Vigente |
| Frontend | [FRONTEND.md](./FRONTEND.md) | Estructura, rutas, servicios y variables de entorno. | Vigente |
| Datos | [DICCIONARIO_DATOS.md](./DICCIONARIO_DATOS.md) | Tablas, columnas, tipos y relaciones. | Vigente |
| Dominio | [MODELO_DOMINIO.md](./MODELO_DOMINIO.md) | Entidades, relaciones y decisiones de modelado. | Vigente |
| Operación | [DEPLOYMENT.md](./DEPLOYMENT.md) | Docker, CI/CD, release y variables de entorno. | Vigente |
| Observabilidad | [METRICAS.md](./METRICAS.md) | Actuator, Prometheus, Grafana y alertas. | Vigente |
| Legado | [legado/HELP.md](./legado/HELP.md) | Boilerplate de Spring Initializr; no refleja la versión actual. | Legado |

## Organización

- `docs/` se mantiene **plano** para los documentos vigentes. El volumen actual y la convivencia con
  el harness no justifican subcarpetas.
- Los documentos obsoletos se aíslan en `docs/legado/`.
- Nombres en MAYÚSCULAS y guiones bajos, en español. `DEPLOYMENT.md` conserva su nombre histórico
  porque lo referencian los scripts de despliegue y el harness.
- Un único índice canónico: este archivo. El [README raíz](../README.md) enlaza aquí y no duplica la
  tabla.
- Enlaces relativos; sin rutas absolutas ni enlaces a archivos que no existen en `main`.
- Sin secretos, credenciales ni datos reales de clientes.

## Inicio rápido

### Todo el stack

Desde la raíz del repositorio:

```bash
cp .env.example .env   # ajustar valores; nunca versionar .env
./run.sh up            # PostgreSQL + backend + frontend
./run.sh status
./run.sh stop
```

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

API: `http://localhost:8080` · Swagger: `http://localhost:8080/swagger-ui.html`.

### Frontend

```bash
cd frontend
npm install
npm start
```

App: `http://localhost:4200`.

Variables, Docker y despliegue en [DEPLOYMENT.md](./DEPLOYMENT.md).

## Contribución y seguridad

- [CONTRIBUTING.md](../CONTRIBUTING.md): entorno, ramas, commits, pruebas y pull requests.
- [SECURITY.md](../SECURITY.md): reporte de vulnerabilidades y manejo de secretos.
