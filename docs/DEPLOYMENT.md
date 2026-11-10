# 🚀 Despliegue

Guía de contenedorización, CI/CD y variables de entorno de **YourParking**.

---

## Ramas y release

El harness de IA (`AGENTS.md`, `CLAUDE.md`, `skills/`, `docs/ANALISIS_REQUISITOS.md` y
`docs/PLAN_DESARROLLO.md`) vive solo en las ramas de desarrollo. `main` debe contener únicamente el
core de la aplicación.

Para publicar cambios a `main`, con el árbol de trabajo limpio:

```bash
# Crea/actualiza la rama release desde main con el core de develop_BSMartinez
scripts/prepare-release.sh

# Parte de origin/main actualizado y/o publica la rama release
scripts/prepare-release.sh --fetch
scripts/prepare-release.sh --push
```

La rama `release` es desechable: se recrea desde `main` en cada ejecución y `--push` la actualiza en
`origin` con `--force-with-lease`. El script parte de `main`, copia el árbol de la rama de
desarrollo, elimina el harness y deja un commit con solo el core. Después se abre el PR `release` → `main`:

```bash
gh pr create --base main --head release \
  --title "chore(release): core de la aplicación"
```

El check `Guard — Harness fuera de main` falla si un PR a `main` toca las rutas del harness; márcalo
como requerido en la protección de `main`. No hagas `git merge develop_BSMartinez` directo a `main`:
metería el harness.

---

## Backend

### Dockerfile (multi-stage)

El `backend/Dockerfile` construye la imagen en dos etapas:

1. **Builder** (`eclipse-temurin:17-jdk`): compila el proyecto con `./mvnw clean package -DskipTests`.
2. **Runtime** (`eclipse-temurin:17-jre`): instala `curl` (para healthchecks), copia el `.jar` generado y lo ejecuta.

```bash
cd backend
docker build -t parking-management-api .
docker run -p 8080:8080 parking-management-api
```

> La imagen se construye con **contexto `./backend`**; asegúrate de ejecutar `docker build` desde `backend/` (o usar `-f backend/Dockerfile -f` con el contexto correcto, como hace el CI).

### Variables de entorno del backend

Definidas en el contenedor (ver `application.properties` y `docs/BACKEND.md`):

| Variable | Descripción |
| -------- | ----------- |
| `URL_DB` | URL JDBC de PostgreSQL. |
| `USER_NAME` | Usuario de la BD. |
| `PASSWORD_DB` | Contraseña de la BD. |
| `TOKEN_JWT` | Clave secreta para firmar JWT. |
| `USER_NAME_MAIL` / `APP_PASSWORD` | Credenciales SMTP (correo transaccional). |
| `ACCESS_TOKEN` | Token de Mercado Pago. |
| `PORT` | Puerto del servidor (default 8080). |

---

## Frontend

Build de producción y previsualización:

```bash
cd frontend
npm install
npm run build        # genera dist/parking-frontend/browser
```
Variables del frontend: en Angular no hay `.env` en runtime; la URL de la API se inyecta en el build de producción — en Docker vía el build-arg `API_URL` y en Vercel vía la variable de entorno `VITE_API_URL` (`frontend/src/environments/environment.prod.ts`).

| Variable | Descripción |
| -------- | ----------- |
| `API_URL` | Build-arg del frontend en Docker (producción: apuntar al backend desplegado). |
| `VITE_API_URL` | Variable de Vercel con la URL del backend (inyectada por `frontend/vercel.json` en el build). |
| `breinLogicUrl` | Endpoint del ChatBot (opcional, `frontend/src/environments`). |

---

## Stack completo — Docker Compose + Makefile

En la raíz del repo hay un `docker-compose.yml` que levanta **todo el proyecto** en un solo comando:

| Servicio | Imagen / build | Puertos (default) |
| -------- | -------------- | ----------------- |
| `db` | `postgres:17-alpine` (inicializada con `db/parking_management.sql`) | `5432` |
| `backend` | `backend/Dockerfile` (Spring Boot, Java 17) | `8080` |
| `frontend` | `frontend/Dockerfile` (Angular 19 servido con Nginx) | `3000` |
| `prometheus` | `prom/prometheus` | `9090` |
| `grafana` | `grafana/grafana` | `3001` (admin/admin) |

**Integración con Make:** el `Makefile` automatiza el ciclo de vida de los contenedores.

```bash
make help            # lista todos los comandos
make up              # levanta el stack completo
make up SVC=backend  # levanta solo un servicio
make build           # construye las imágenes
make logs SVC=db     # logs en vivo de un servicio
make restart         # reinicia los contenedores
make ps              # estado de los contenedores
make down            # detiene (conserva volúmenes)
make clean           # detiene y borra volúmenes (¡pierde datos!)
make db-shell        # abre psql en el contenedor de la BD

# Stack de métricas standalone (backend corriendo fuera de contenedores)
make up-metrics      # solo Prometheus + Grafana
```

**Configuración (`docker-compose.yml`):**

- Por defecto el stack usa la **PostgreSQL local** del compose (`parking`/`parking123`, BD `parking_management`).
- Para apuntar a una BD externa (p. ej. Neon) o definir credenciales reales, copia `.env.example` a `.env` en la raíz del repo y ajusta `URL_DB`, `USER_NAME`, `PASSWORD_DB`, `TOKEN_JWT`, etc.
- El frontend se construye con el build-arg `API_URL` (default `http://localhost:8080`); lo cambia la variable `API_URL` del `.env` raíz.
- Prometheus (config para el stack en red: `metrics/prometheus/prometheus.compose.yml`) hace scraping de `backend:8080/actuator/prometheus`.

---

## CI/CD — GitHub Actions

Pipelines bajo `.github/workflows/` (puertas obligatorias en ramas estables):

| Workflow | Propósito |
| -------- | --------- |
| `ci.yml` | **CI:** compila y testea backend (Maven + JaCoCo) y frontend (lint + build) en PRs y pushes. Job `required` como status check único. |
| `docker-image.yml` | **CD de imágenes:** build de `backend`/`frontend` (matrix) con Docker Buildx, etiquetas automáticas (sha/develop/latest/semver), **SBOM + SLSA provenance**, escaneo **Trivy** y firma **cosign keyless (OIDC)**. Publica en GHCR. |
| `codeql.yml` | Análisis estático **CodeQL** (Java + JavaScript), con consultas *security-and-quality*, en PRs y semanal. |
| `security.yml` | **Dependency Review** (bloquea PRs con vulns altas) y escaneo **Trivy** del repositorio (semanal). |
| `deploy.yml` | **CD de despliegue:** orquesta entornos protegidos `dev`/`staging`/`prod` (`deploy-stack.yml` reutilizable, SSH + docker compose contra imágenes de GHCR). |
| `pr-hygiene.yml` | **Controles de PR:** título con **Conventional Commits** y etiquetado automático por rutas (`labeler.yml`). |
| `dependabot.yml` | Actualizaciones automáticas de dependencias (Maven, npm, GitHub Actions, Docker). |

### Disparadores principales

- **PR / push a `main`/`develop`** → `ci.yml`, y `docker-image.yml` en PR construye solo para verificar (sin publicar).
- **push a `main`** → imagen `latest` en GHCR.
- **push a `develop`** → imagen `develop` y despliegue al entorno `dev`.
- **tag `v*`** → imágenes semver (p. ej. `v1.2.3`) + despliegue a `prod`.
- **semanal** → CodeQL y Trivy (seguridad continua).
- **`workflow_dispatch`** → ejecución manual (build, deploy a dev/staging/prod).

### Seguridad del pipeline

- Actions **pineadas a SHA** completos (inmutabilidad/supply-chain).
- Permisos por workflow con **mínimo privilegio** (`contents: read`, etc.).
- `concurrency` para cancelar ejecuciones obsoletas en la misma rama.
- Firma de imágenes con **cosign keyless** vía OIDC (`id-token: write`).
- Reglas de protección de rama recomendadas: `ci` (job `required`), CodeQL, Dependency Review y PR con título semántico como checks obligatorios.

### Despliegue por entornos

El flujo de despliegue (SSH) espera estos secretos (repo o por entorno):

`DEPLOY_SSH_KEY`, `DEPLOY_HOST`, `DEPLOY_USER`, `DEPLOY_PORT`, `DEPLOY_GHCR_USER`, `DEPLOY_GHCR_PAT` y opcionalmente `URL_DB`, `USER_NAME`, `PASSWORD_DB`, `TOKEN_JWT`, `USER_NAME_MAIL`, `APP_PASSWORD`, `ACCESS_TOKEN`.

En el servidor se suben `docker-compose.yml` + `docker-compose.prod.yml` (que hace pull de las imágenes GHCR) y un `.env` generado desde los secretos. Luego ejecuta `docker compose ... up -d --no-build`.

---

## Puesta en producción (resumen)

1. Desplegar el **backend** en cualquier proveedor compatible con Docker (Render, Railway, Fly.io, un VPS, etc.) pasando las variables de entorno.
2. Crear/actualizar la base **PostgreSQL** y apuntar `URL_DB`.
3. Construir y servir el **frontend** como estático (Vercel, Netlify, GitHub Pages, S3 + CDN).
4. Configurar la URL del backend apuntando al dominio del backend desplegado — en Docker el build-arg `API_URL`, en Vercel la variable `VITE_API_URL` — y habilitar el **CORS** del backend para ese dominio.

---

## Despliegue del frontend en Vercel

El frontend Angular está preparado para Vercel con un `frontend/vercel.json` (build command, output y rewrites SPA).

> **Importante:** Vercel solo aloja el **frontend estático**. El backend (Spring Boot/Java) y PostgreSQL **no** corren en Vercel; despliégalos en otro proveedor (Render, Railway, Fly.io, un VPS o Docker) y apunta `API_URL` a su dominio.

### Configuración recomendada en el dashboard de Vercel

1. **Importar** el repositorio (Vercel detecta el monorepo).
2. **Root Directory** → `frontend/` (para que use el `vercel.json` y el `package.json` del frontend).
3. **Framework Preset** → `Angular` (detectado por `vercel.json`).
4. **Variable de entorno** → `VITE_API_URL` con el dominio del backend desplegado, p. ej. `https://mi-backend.railway.app`.

El `buildCommand` de `vercel.json` inyecta `VITE_API_URL` en `src/environments/environment.prod.ts` (mismo mecanismo `sed` que usa el Dockerfile) y luego ejecuta el build de producción de Angular.

### Qué hace `frontend/vercel.json`

- `framework: "angular"` y `outputDirectory: "dist/parking-frontend/browser"`.
- `installCommand: "npm ci"` (instalación reproducible con el lockfile).
- `buildCommand`: sustituye `apiUrl` con `${VITE_API_URL}` y ejecuta `npm run build:prod`.
- `rewrites: /(.*) → /index.html`: fallback SPA (defensivo; con HashRouter las rutas internas ya caen en `index.html`).

> `VITE_API_URL` debe estar definida **siempre** en Vercel: no hay fallback a localhost. Si falta, el build queda con `apiUrl` vacío y las llamadas a la API fallan de forma visible.

### Script opcional (`scripts/deploy-frontend-vercel.sh`)

Vercel despliega solo al hacer push a la rama conectada, así que el script no
es necesario en el flujo normal. Sirve para disparar un **Deploy Hook**
(recomendado, sin instalar nada) o usar la CLI de Vercel:

```bash
# Con un Deploy Hook de Vercel
VERCEL_DEPLOY_HOOK_URL='https://api.vercel.com/v1/integrations/deploy/...' \
  scripts/deploy-frontend-vercel.sh

# Con la CLI de Vercel (si está instalada y autenticada)
scripts/deploy-frontend-vercel.sh --cli

# Verificar la URL pública tras desplegar
scripts/deploy-frontend-vercel.sh --hook "$VERCEL_DEPLOY_HOOK_URL" --url https://tu-app.vercel.app
```

---

## Despliegue del backend en Heroku

La app de Heroku **`yourparking-cra14-buenos-aires`** usa el **Java buildpack** (no container stack): espera el `pom.xml` del backend en la raíz. Por eso se despliega empujando un **subtree** `backend/` al remote de Heroku.

> ⚠️ Aunque existe `heroku.yml` en el repo, la app NO lo usa. No cambies el stack a container ni intentes `git push` de la rama completa a Heroku: falla porque la raíz no tiene `pom.xml`.

### Requisitos

- CLI de Heroku instalado y autenticado:
  ```bash
  heroku login
  heroku auth:whoami     # debe mostrar breiner.martinez@campusucc.edu.co
  ```
- Remote `heroku` configurado (un solo `main` local apuntando al backend):
  ```bash
  git remote add heroku https://git.heroku.com/yourparking-cra14-buenos-aires.git
  ```

### Comandos de despliegue

```bash
# 1. Estar en main con lo último
git checkout main
git pull origin main

# 2. Desplegar el backend (subtree) a Heroku
git subtree push --prefix backend heroku main

# 3. Verificar
heroku releases --app yourparking-cra14-buenos-aires   # aparece una nueva release
heroku ps --app yourparking-cra14-buenos-aires         # web.1 debe estar "up"
curl -s https://yourparking-cra14-buenos-aires-3c3e9934c0ef.herokuapp.com/actuator/health
```

### Script automatizado (`scripts/deploy-backend-heroku.sh`)

Automatiza el flujo anterior: valida el entorno, corre las pruebas, hace el
`git subtree push` y verifica el health check.

```bash
# Despliegue normal (pide confirmación y corre ./mvnw -B verify)
scripts/deploy-backend-heroku.sh

# Sin confirmación ni pruebas (para CI o prisa consciente)
scripts/deploy-backend-heroku.sh --yes --skip-tests

# Ver qué haría, sin desplegar
scripts/deploy-backend-heroku.sh --dry-run
```

Opciones útiles: `--app`, `--branch`, `--remote`, `--prefix`,
`--health-url`, `--wait`, `--allow-dirty`, `--force-subtree`, `--add-remote`.
No gestiona secretos: las variables de configuración siguen administrándose
con `heroku config:set`.

### Variables de entorno en Heroku

Configuradas una sola vez (no se borran al re-desplegar):

```bash
heroku config:set \
  URL_DB='jdbc:postgresql://<host>:5432/<db>?sslmode=require' \
  USER_NAME='<usuario_db>' \
  PASSWORD_DB='<password_db>' \
  TOKEN_JWT='<clave_256_bits> ' \
  USER_NAME_MAIL='<correo_remitente>' \
  APP_PASSWORD='<clave_app_gmail>' \
  ACCESS_TOKEN='<token_mercado_pago>' \
  --app yourparking-cra14-buenos-aires
```

Ver en caliente: `heroku config --app yourparking-cra14-buenos-aires`.

### CORS para el frontend de Vercel

El origen permitido del backend está en `backend/src/main/java/com/example/parking_management/config/SecurityConfig.java` (`corsConfigurationSource`). Al cambiar el dominio de Vercel hay que:

1. Actualizar la lista `setAllowedOrigins(...)` con el dominio nuevo.
2. Commit + merge, y re-desplegar con `git subtree push --prefix backend heroku main`.
3. Probar el preflight desde la consola del navegador o con curl:
   ```bash
   curl -si -X OPTIONS https://yourparking-cra14-buenos-aires-3c3e9934c0ef.herokuapp.com/api/auth/login \
     -H "Origin: https://<dominio-vercel>" -H "Access-Control-Request-Method: POST" \
     -H "Access-Control-Request-Headers: content-type,authorization" | grep -i access-control
   ```
   Debe responder `Access-Control-Allow-Origin: https://<dominio-vercel>`.

> El origen actual configurado es `https://your-parking-cra-14-buenos-aires-yu.vercel.app`. Verifícalo antes de desplegar si el dominio cambió.

---

## Buenas prácticas de seguridad

- **Nunca** commitear credenciales reales (`.env`, `parking-management-api.env`, tokens). Están ignorados por `.gitignore`.
- Rotar contraseñas/tokens si alguna vez se exponen en un commit o log.
- En producción, usar secretos del proveedor (variables de entorno cifradas) y **no** versionar archivos `.env`.
- Usar HTTPS en producción.
