# Despliegue

Guía de contenedorización, CI/CD y variables de entorno de **YourParking**.

---

## Ramas y release

El harness de IA (`AGENTS.md`, `CLAUDE.md`, `skills/` y `.claude/`) vive solo en las ramas de
desarrollo. `main` recibe el core de la aplicación y los documentos de las fases (`docs/`), pero no
el harness.

Para publicar cambios a `main`, con el árbol de trabajo limpio, primero se mira qué haría el script y
después se arma y publica la rama `release` en una sola llamada:

```bash
scripts/prepare-release.sh --dry-run --fetch
scripts/prepare-release.sh --fetch --push
```

`--fetch` trae `origin/main` y arma la release sobre él. Sin `--fetch`, la arma sobre el `main` local,
que puede estar atrás y meter en el PR commits que `main` ya tiene. Por eso `--fetch` y `--push` van
juntos: en dos llamadas, la segunda vuelve a armar la rama sin `--fetch`. La rama `release` es
desechable: se recrea en cada ejecución y `--push` la actualiza en `origin` con
`--force-with-lease`. El script copia el árbol de la rama de desarrollo, elimina el harness y deja un
commit con solo el core. Después se abre el PR `release` → `main`:

```bash
gh pr create --base main --head release \
  --title "chore(release): core de la aplicacion BSM-NN" \
  --body "Release generado con scripts/prepare-release.sh; sin harness de IA."
```

`NN` es el número de la tarea que llega a `main`. `pr-hygiene.yml` solo admite en el resumen letras
sin tilde, números, espacios y guion, salvo el resumen «bump …» de Dependabot.

El check `Guard — Harness fuera de main` falla si un PR a `main` toca las rutas del harness; márcalo
como requerido en la protección de `main`. No hagas `git merge develop` directo a `main`:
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
| `URL_DB` | URL JDBC de PostgreSQL (conexión directa). |
| `USER_NAME`, `PASSWORD_DB` | Rol `app` y su clave: con él trabaja la API. |
| `USER_NAME_MIGRADOR`, `PASSWORD_DB_MIGRADOR` | Rol `migrador` y su clave: solo para Flyway al arrancar. |
| `TOKEN_JWT` | Clave para firmar JWT, en Base64 de 32 bytes o más. |
| `CORS_ORIGENES` | Orígenes del frontend permitidos, separados por coma. Obligatoria y sin valor por omisión: si falta, la API no arranca (RNF-15). En local la ponen `run.sh` y el compose (`http://localhost:<FRONTEND_PORT>`). |
| `JWT_VENCIMIENTO_HORAS` | Horas de vida del token (12 por omisión, D48(2)). |
| `LOGIN_INTENTOS_POR_MINUTO` | Logins fallidos por IP y minuto antes del `429` (5 por omisión, RNF-13). |
| `SPRING_PROFILES_ACTIVE` | `prod` en Heroku: apaga Swagger y OpenAPI, deja `actuator` solo con `health` sin detalles y `show-sql=false` (RNF-19, D48(5)). En local no se pone. |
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

---

## Stack completo — Docker Compose + Makefile

En la raíz del repo hay un `docker-compose.yml` que levanta **todo el proyecto** en un solo comando:

| Servicio | Imagen / build | Puertos (default) |
| -------- | -------------- | ----------------- |
| `db` | `postgres:18-alpine` (roles y esquema con `db/roles.sql`, ver «Base de datos») | `5432` |
| `backend` | `backend/Dockerfile` (Spring Boot, Java 17) | `8080` |
| `frontend` | `frontend/Dockerfile` (Angular 19 servido con Nginx) | `3000` |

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
```

**Configuración (`docker-compose.yml`):**

- El compose no trae claves: sin `.env` (o con una clave vacía) se detiene y dice cuál falta. La primera vez se sigue «Base de datos», abajo.
- Por omisión, la API usa la PostgreSQL local del compose (`URL_DB` apunta a `db:5432`); para otra base, `URL_DB` en `.env`.
- El frontend se construye con el build-arg `API_URL` (default `http://localhost:8080`); lo cambia la variable `API_URL` del `.env` raíz.

---

## Base de datos

Cada ambiente tiene su base, con el mismo esquema `parqueadero` y dos roles (D42): `migrador`, dueño del esquema, que solo usa Flyway al arrancar la API, y `app`, con el que la API lee, inserta y actualiza, sin poder borrar ni cambiar tablas (RN-10). Las tablas las crea Flyway con `backend/src/main/resources/db/migration/`; nadie las crea a mano.

### Variables

| Variable (Heroku y `.env`) | Valor |
| -------- | ----- |
| `URL_DB` | Conexión directa, en formato JDBC y sin usuario ni clave. En Neon: `jdbc:postgresql://<host sin -pooler>/<base>?sslmode=require` |
| `USER_NAME`, `PASSWORD_DB` | `app` y su clave |
| `USER_NAME_MIGRADOR`, `PASSWORD_DB_MIGRADOR` | `migrador` y su clave |
| `TOKEN_JWT` | Clave para firmar los JWT, en Base64 de 32 bytes o más |

Cada clave se genera con `openssl rand -hex 16` (la de JWT, con `openssl rand -base64 32`) y es distinta en cada ambiente. Las claves no se pegan en chats, issues ni commits.

### Cómo se crean los roles (una vez por ambiente)

1. Como dueño de la base, con el esquema vacío, se corre `db/roles.sql`: crea `migrador` y `app` sin clave, el esquema y los privilegios.
2. Las claves, las mismas que están en `.env` o en Heroku. En Docker, en `psql`, `\password migrador` y `\password app`: la clave se escribe dos veces, viaja cifrada y no queda en el historial. En Neon, `\password` falla con `Neon only supports being given plaintext passwords`, porque Neon solo recibe la clave en claro ([Neon](https://neon.com/docs/manage/roles)); allá va `ALTER ROLE … WITH PASSWORD` desde el `psql` de Docker con `--rm`, cuyo historial se borra al salir.

### En Docker (desarrollo)

1. En `.env` (nombres en `.env.example`): `POSTGRES_PASSWORD`, `USER_NAME=app`, `PASSWORD_DB`, `USER_NAME_MIGRADOR=migrador`, `PASSWORD_DB_MIGRADOR` y `TOKEN_JWT`. Si el puerto 5432 está ocupado, `POSTGRES_PORT`. Se comprueba sin mostrar valores:
   ```bash
   docker compose config -q; echo $?
   ```
   Tiene que dar `0`.
2. `db/roles.sql` corre solo, pero únicamente con el volumen vacío. Si hay una base de antes, `make clean` la borra con sus datos.
   ```bash
   make clean
   make up SVC=db
   docker logs yp-db 2>&1 | grep -E '01-roles.sql|ERROR'
   ```
   Tiene que aparecer `01-roles.sql` y ningún `ERROR`.
3. `make db-shell`, y dentro `\password migrador`, `\password app` y `\q`, con los valores de `.env`.
4. `make build` y `make up`. En el primer arranque, `make logs SVC=backend` muestra `Successfully applied N migrations to schema "parqueadero"`, con N igual al número de archivos de `backend/src/main/resources/db/migration/`.
5. Crear el primer administrador (abajo).

Cuidado:
- Después de cambiar `.env`, `make up` (recrea el contenedor); `make restart` y `docker restart` siguen con los valores viejos.
- `POSTGRES_PASSWORD` solo se usa al crear la base; para cambiarla después, `\password` del superusuario con el valor nuevo.
- `password authentication failed for user "migrador"` (o `"app"`): la clave de `\password` no es la de `.env`. La API no arranca, Flyway no crea las tablas y cualquier consulta da `relation "usuario" does not exist`. Se repite `\password` y se recrea la API con `docker compose up -d --force-recreate backend`.
- Si el login responde «Credenciales inválidas» con la clave correcta, la `TOKEN_JWT` no es Base64 válido.

### El primer administrador (desarrollo)

Flyway crea las tablas pero ningún usuario, y en la app solo un `ADMIN` crea usuarios. El primero se inserta a mano, con la API ya arrancada (las tablas existen). La clave va cifrada con BCrypt, como la guarda Spring; `htpasswd` viene en el paquete `apache2-utils`. Se escribe sin que se vea y no queda en el historial:

```bash
printf 'Clave: '; read -rs CLAVE; echo
HASH=$(htpasswd -nbBC 10 x "$CLAVE" | cut -d: -f2); unset CLAVE
docker compose exec -T db psql -U parking -d parking_management -v ON_ERROR_STOP=1 <<SQL
SET search_path TO parqueadero;
INSERT INTO USUARIO (IDENTIFICACION, TIPO_IDENTIFICACION, NOMBRE, APELLIDO, CONTRASEÑA, CORREO, ROL, ACTIVO, FECHA_REGISTRO)
VALUES (900000001, 'CC', 'Marta', 'Ospina', '$HASH', 'admin@parqueadero.test', 'ADMIN', true, now());
SQL
unset HASH
```

Tiene que responder `INSERT 0 1`. Se entra con `admin@parqueadero.test` y esa clave; los demás usuarios, incluido el `OPERATOR`, se crean desde Usuarios. Los datos del ejemplo son ficticios. Si `.env` cambia `POSTGRES_USER` o `POSTGRES_DB`, se cambian `-U` y `-d`.

### En Neon

Primero en una rama de prueba (`prueba-esquemas`), y solo cuando todo da lo esperado, en la rama principal (producción), con aprobación. La rama de prueba se crea en la consola de Neon desde la principal y trae sus tablas viejas: así ensaya exactamente lo que se hará en producción. Una rama creada después de pasar producción copia también las claves de `migrador` y `app`: se cambian con `ALTER ROLE … WITH PASSWORD` antes de usarla (D43(17)).

1. Conectarse como dueño de la base, con el `psql` 18 de Docker, desde la raíz del repo. Los datos salen de la cadena directa de la rama en la consola de Neon; la clave la pide `psql`. El proyecto tiene dos bases, `neondb` y `your_parking_buenos_aires_yumbo`: `dbname` es la misma de `URL_DB`.
   ```bash
   docker run --rm -it -v "$PWD/db:/db:ro" postgres:18-alpine psql "host=<host sin -pooler> dbname=<base> user=<dueño> sslmode=require"
   ```
2. Ver y borrar las tablas viejas de `public` (D43(8)). Se anota la lista; en producción tiene que ser la misma que en la rama de prueba. Sin `CASCADE`: si algo depende de ellas, falla y lo dice. Si `\dt public.*` dice `Did not find any tables named "public.*"`, no hay nada que borrar (así estaba producción el 2026-12-03).
   ```sql
   \dt public.*
   DROP TABLE public.<tabla1>, public.<tabla2>;
   ```
3. Crear los roles y sus claves, cada una en lugar de su `<clave …>`:
   ```sql
   \i /db/roles.sql
   ALTER ROLE migrador WITH PASSWORD '<clave de migrador>';
   ALTER ROLE app WITH PASSWORD '<clave de app>';
   ```
4. Comprobar (CA5): versión 15 o más; `parqueadero` a nombre de `migrador`; `public` sin tablas; `migrador` y `app` fuera de `neon_superuser` (la consulta no devuelve filas). En `psql` 18, las membresías se ven con `\drg`, no con `\du`.
   ```sql
   SELECT version();
   \dn+
   \dt public.*
   SELECT r.rolname FROM pg_auth_members m JOIN pg_roles r ON r.oid = m.member JOIN pg_roles g ON g.oid = m.roleid WHERE g.rolname = 'neon_superuser' AND r.rolname IN ('migrador', 'app');
   ```
5. En la rama de prueba, levantar la API local contra ella dos veces. Las variables de la tabla, más `PORT=8081` para no chocar con el backend de Docker, van en `prueba-neon.env`, en la raíz (git lo ignora), y se cargan en una terminal nueva que después se cierra:
   ```bash
   set -a; . ./prueba-neon.env; set +a
   cd backend && ./mvnw spring-boot:run
   ```
   El primer arranque dice `Successfully applied 1 migration to schema "parqueadero"`; se detiene con Ctrl+C y el segundo dice `Schema "parqueadero" is up to date. No migration necessary.`
6. En la rama de prueba, conectarse como `app` (`user=app` en el paso 1) y pegar el bloque de CA4 de `docs/specs/00-esquemas-bd-plan.md`: `INSERT`, `SELECT` y `UPDATE` funcionan; `DELETE`, `TRUNCATE` y `CREATE TABLE` dan `permission denied`. En producción no se corre, porque deja una fila de prueba.
7. En producción, las variables de la tabla van en Heroku (sección «Variables de entorno en Heroku») y la API se despliega después: el primer arranque aplica las migraciones.

### Ramas de Neon

Una rama es una copia de la base tomada en un momento dado: trae el esquema, los datos, los roles y sus claves. Desde que se crea, la rama y su origen van por separado, y lo que se hace en una no toca la otra. Sirve para ensayar en una copia lo que después se hará en producción.

Cómo se usó en BSM-06 (2026-12-03):
1. Se creó `prueba-esquemas` desde `production`, antes de tocar producción.
2. En la rama se siguió «En Neon»: `roles.sql`, las claves, la API local dos veces y el bloque de CA4. Ahí apareció que Neon rechaza `\password`, y la sección se corrigió antes de pasar a producción.
3. Con la rama dando lo esperado, se repitieron los pasos 1 a 4 en `production`, con claves distintas.
4. Después de desplegar, la rama se borró.

Cómo se trabaja con una rama:
- **Crear:** en la consola, Branches → New branch, con `production` como padre. La rama tiene su propio host (`ep-…`), así que cambian `URL_DB` y la conexión de `psql`; la base y los nombres de los roles son los mismos.
- **Claves:** la rama copia las de su padre, incluida la de `neondb_owner`. Antes de usarla, se cambian las de `app` y `migrador` con `ALTER ROLE … WITH PASSWORD` (D43(17)), y la del dueño desde Roles → Reset password, en la rama.
- **Roles que ya existen:** una rama creada desde `production` ya trae `migrador`, `app` y `parqueadero`. Los pasos 2 y 3 de «En Neon» no se repiten, porque `roles.sql` daría `already exists`; se empieza por las claves.
- **Datos reales:** la rama trae los datos de producción del momento en que se crea. No se comparte, y la IA no se conecta a ella.
- **Reset from parent:** vuelve a copiar el padre y borra lo que se hizo en la rama.
- **Borrar:** Branches → la rama → Delete, cuando ya no haga falta. Borrar una rama no toca a su padre. La rama por omisión (`production`) no se puede borrar.

---

## CI/CD — GitHub Actions

Pipelines bajo `.github/workflows/`:

| Workflow | Propósito |
| -------- | --------- |
| `ci.yml` | **CI:** compila y testea backend (Maven + JaCoCo) y frontend (lint + build) en los PRs y pushes que cambian `backend/` o `frontend/`. Job `required` como status check único. |
| `deploy-heroku.yml` | **CD del backend:** cuando el CI de un push a `main` sale en verde, sube el subárbol `backend/` a Heroku, lo comprueba y, si no responde, vuelve a la release anterior (ver «Despliegue del backend en Heroku»). |
| `pr-hygiene.yml` | **Controles de PR:** título con **Conventional Commits** y etiquetado automático por rutas (`labeler.yml`). |
| `harness-guard.yml` | Falla un PR a `main` que incluya el harness (`PLAN_DESARROLLO.md`, sección 2.3). |
| `qodana_code_quality.yml` | Análisis de calidad del código con **Qodana** en los PRs y en los pushes a `main`/`develop`. |
| `dependabot.yml` | Actualizaciones menores y de parche de dependencias (Maven, npm, GitHub Actions, Docker), en PR a `develop`. No propone saltos mayores: cambiar el stack es un encargo aparte. |

CodeQL (`codeql.yml`), la revisión de dependencias y Trivy (`security.yml`) y la CD de imágenes Docker (`docker-image.yml`) se apagaron en BSM-15. Los motivos están en `docs/decisiones.md`.

### Disparadores principales

- **PR** → `pr-hygiene.yml` y Qodana. En PR a `main`, también `harness-guard.yml`.
- **PR o push a `main`/`develop`** → `ci.yml`, si cambian `backend/`, `frontend/` o el propio `ci.yml`.
- **push a `main`/`develop`** → Qodana.
- **push a `main`** → si el CI sale en verde, `deploy-heroku.yml` despliega el backend.
- **`workflow_dispatch`** → ejecución manual de `qodana_code_quality.yml`.

`pr-hygiene.yml` usa `pull_request_target`. GitHub corre ese evento en todo PR, también en los PR a `develop`, con el workflow de la rama por omisión, `main`. Como la acción de etiquetas no hace checkout, de `main` lee también `labeler.yml`. Un cambio a cualquiera de los dos rige desde la release que lo lleva a `main`, igual que con `deploy-heroku.yml`, que se dispara con `workflow_run` (`decisiones.md`, BSM-15). Lo mismo pasa con `dependabot.yml`: Dependabot lo lee de `main` (BSM-16).

### Seguridad del pipeline

- Actions **pineadas a SHA** completos (inmutabilidad/supply-chain).
- Permisos por workflow con **mínimo privilegio** (`contents: read`, etc.).
- `concurrency`: el CI cancela la corrida obsoleta de la misma rama; el despliegue nunca corta la que corre.
- Reglas de protección de rama recomendadas: `ci` (job `required`) y PR con título semántico como checks obligatorios. Con el repositorio privado y el plan gratis, GitHub no las permite (la API de protección de ramas y la de rulesets responden 403), así que hoy ningún check es obligatorio.

---

## Puesta en producción (resumen)

1. El **backend** se despliega solo en Heroku: cuando el CI de un push a `main` sale en verde, `deploy-heroku.yml` sube `backend/`, comprueba health y el dyno, y si la release nueva no responde vuelve a la anterior y termina en rojo. El resultado se lee en la anotación de la corrida (ver «Despliegue del backend en Heroku»). Las variables de entorno se ponen una vez en Heroku.
2. Crear los roles y el esquema de la base **PostgreSQL** como dice «Base de datos» y apuntar `URL_DB`; las tablas las crea Flyway al arrancar.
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
- `headers` (RNF-17): `X-Content-Type-Options: nosniff`, `Referrer-Policy: strict-origin-when-cross-origin` y una CSP con `frame-ancestors 'none'` y `connect-src` solo hacia el dominio de Heroku. `script-src` permite dos hashes: el del script del tema de `index.html` y, con `'unsafe-hashes'`, el del `onload="this.media='all'"` que el build pone a la hoja de estilos; sin ese, el CSS no carga. Las fuentes vienen incrustadas en el build y solo se piden los archivos a `fonts.gstatic.com`.

> Si cambian el script del tema, el dominio de Heroku o la versión de Angular, se recalculan los hashes sobre el `index.html` del build, no sobre `src/`: `npm run build:prod` y, por cada `<script>` en línea y el `onload`, `printf '%s' "<contenido>" | openssl dgst -sha256 -binary | base64`. Después se mira la consola de la vista previa: no debe aparecer «Refused to» (ni «to load», ni «to execute», ni «to connect»). Si la vista previa está protegida en Vercel, `curl` recibe la página de acceso de Vercel y no estas cabeceras: se miran en la pestaña Red del navegador, ya con la sesión de Vercel abierta.

> `connect-src` nombra el dominio de la API. Si cambia `VITE_API_URL`, se cambia también `connect-src` en `vercel.json`, en el mismo PR: si no, el navegador bloquea cada llamada con «Refused to connect».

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

La app de Heroku **`yourparking-cra14-buenos-aires`** usa el buildpack de Java, que espera el `pom.xml` en la raíz. Por eso se sube solo el subárbol `backend/`. Lo hace el workflow `deploy-heroku.yml` (`docs/specs/00-cd-heroku.md`, 4.1 a 4.3); el script queda de respaldo manual.

### Cómo se despliega

1. Cuando el CI (`CI — Build & Test`) de un push a `main` sale en verde, empieza `CD — Heroku`. Un PR, un push a otra rama o un CI en rojo o cancelado no despliegan nada. Corre un despliegue a la vez, sin cortar el que corre; de los que esperan, solo sigue el más nuevo.
2. Anota la release en servicio y sube el subárbol `backend/` del commit probado como `main` del git de la app. Heroku compila durante el push.
3. En 240 s: health 200 en `/actuator/health`, el dyno `web` `up` en la release nueva y health 200 otra vez.
4. Si no, vuelve a la release anotada (rollback), espera hasta 240 s a que responda y termina en rojo. No hay segundo intento.

Un push que no cambia `backend/` (solo frontend, por ejemplo) termina en verde sin release nueva. Un push con `[skip ci]` en el mensaje no corre el CI y no despliega: lo despliega el siguiente push que corra el CI, porque siempre sube todo `backend/`. Volver a correr el CI de un commit viejo no despliega lo viejo.

### Cómo leer el resultado

El resultado sale como anotación en la página de la corrida (Actions → CD — Heroku). En la lista de corridas, cada una aparece con el último commit de `main` y no con el que desplegó, porque `workflow_run` corre sobre la rama por omisión. El commit desplegado y el CI que lo probó están en la primera línea del tramo «Anotar la release en servicio» («Commit …, probado por …») y en la anotación «Desplegado …».

| Anotación | Qué pasó | Qué se hace |
| --------- | -------- | ----------- |
| «Desplegado … como vN: health 200 a los … s y dyno up a los … s» | La release nueva está en servicio | Nada |
| «Sin release nueva: Heroku ya tiene este backend/» | El commit no cambia `backend/` | Nada |
| «Heroku ya tiene este commit o uno más nuevo» | Se volvió a correr un CI viejo | Nada |
| «Falló vN; volvió vA como vR; respondió: sí» | La release nueva no respondió; la anterior está en servicio | Leer `heroku logs` y corregir por PR |
| «Falló vN; volvió vA como vR; respondió: no» | Tampoco responde la anterior | Volver al cuaderno (RNF-05), leer `heroku logs` y seguir «Respaldo manual» |
| «Falló la subida (compilación en Heroku o token)» | No hay release nueva; nada cambió | Leer el error del push en el registro; si es el token, ver «Token del workflow» |
| «Heroku rechazó la subida por historia distinta» | El git de la app tiene commits que `main` no tiene | Decidirlo a mano, con el script y `--force-subtree` |
| «No se pudo anotar la release en servicio» | La API de Heroku no respondió; no se subió nada | Volver a correr la corrida |

El rollback copia el código **y las variables** de la release anotada: un cambio de variables hecho mientras corría un despliegue que falló se pierde y hay que repetirlo. No devuelve la base de Neon; por eso las migraciones siguen la regla de abajo.

Si se acaban las horas Eco del mes, todos los dynos Eco de la cuenta duermen hasta el mes siguiente: los despliegues quedan en rojo y el rollback no lo arregla. Se sigue con el cuaderno, o se pasa el dyno a Basic.

### Migraciones compatibles con la versión anterior

Con la base migrada, la versión anterior arranca y trabaja, porque el rollback no devuelve la base (`docs/specs/00-cd-heroku.md`, 4.4):

- Una release solo agrega tablas, índices y columnas con nulo o con valor por omisión.
- Renombrar, quitar, cambiar un tipo, volver obligatoria una columna o restringir lo que escribe la versión anterior va en dos releases: primero lo nuevo y el código que deja lo viejo; después, quitar lo viejo. La segunda se fusiona cuando la primera ya está en verde en Heroku.
- Un valor que la versión anterior no sabe leer se escribe una release después del código que lo lee, nunca desde una migración. Con un valor nuevo de un enum: en la primera release, la migración que amplía el `CHECK` y el código que sabe leer el valor sin escribirlo; en la segunda, el código que lo escribe.
- Una migración en `main` no se borra ni se edita: se deshace con otra. Si una release responde 200 pero trae un error de negocio, no hay rollback automático: se hace `git revert` por PR **dejando el archivo de la migración**, y si hay que deshacer el cambio en la base, va en una migración nueva. Borrar o editar una migración aplicada hace fallar la validación de Flyway, y la siguiente release no arranca.
- Ninguna sentencia que no corra en una transacción, como `CREATE INDEX CONCURRENTLY`: si falla a mitad, Flyway no la revierte.

### Token del workflow

`HEROKU_API_KEY` es un token creado solo para el workflow, no la API key de la cuenta: se revoca sin cerrar la sesión de la CLI. Vive en el entorno `produccion` de GitHub (Settings → Environments), limitado a `main` y sin revisores (RNF-06). Vence al año: con el token vencido o revocado, el despliegue queda en rojo en la subida, sin release ni rollback.

Para rotarlo, cada año o si se expone:

1. Crear uno nuevo. El valor solo se pega en el paso 2, nunca en un chat, un issue ni un commit.
   ```bash
   heroku authorizations:create --description "GitHub Actions: despliegue continuo" --expires-in 31536000
   ```
2. En GitHub, entorno `produccion` → `HEROKU_API_KEY` → actualizar el valor.
3. Revocar el anterior: `heroku authorizations` muestra su id, y `heroku authorizations:revoke <id>` lo revoca.

### Respaldo manual

Solo para cuando el workflow no puede: horas Eco agotadas, GitHub caído o historia distinta.

Requisitos: la CLI de Heroku autenticada (`heroku login`; `heroku auth:whoami` muestra la cuenta) y el remote `heroku`:

```bash
git remote add heroku https://git.heroku.com/yourparking-cra14-buenos-aires.git
```

Desplegar desde `main` actualizado y verificar: `heroku releases` muestra la release nueva, `heroku ps` muestra `web.1` en `up` y health responde 200.

```bash
git checkout main
git pull origin main
git subtree push --prefix backend heroku main
heroku releases --app yourparking-cra14-buenos-aires
heroku ps --app yourparking-cra14-buenos-aires
curl -s https://yourparking-cra14-buenos-aires-3c3e9934c0ef.herokuapp.com/actuator/health
```

Volver a una release: la CLI acepta su número. Como el workflow, no devuelve la base.

```bash
heroku releases --app yourparking-cra14-buenos-aires
heroku rollback v12 --app yourparking-cra14-buenos-aires
```

El script `scripts/deploy-backend-heroku.sh` hace lo mismo que la subida manual: valida el entorno, corre las pruebas, hace el `git subtree push` y verifica health. `--yes --skip-tests` omite la confirmación y las pruebas; `--dry-run` muestra qué haría sin desplegar.

```bash
scripts/deploy-backend-heroku.sh
scripts/deploy-backend-heroku.sh --yes --skip-tests
scripts/deploy-backend-heroku.sh --dry-run
```

Opciones útiles: `--app`, `--branch`, `--remote`, `--prefix`,
`--health-url`, `--wait`, `--allow-dirty`, `--force-subtree`, `--add-remote`.
No gestiona secretos: las variables de configuración siguen administrándose
con `heroku config:set`.

### Variables de entorno en Heroku

Configuradas una sola vez (no se borran al re-desplegar). Son las de «Base de datos»: `URL_DB` (cadena directa de Neon, sin `-pooler`), `USER_NAME=app`, `PASSWORD_DB`, `USER_NAME_MIGRADOR=migrador`, `PASSWORD_DB_MIGRADOR` y `TOKEN_JWT`. Desde I1 también `CORS_ORIGENES` (el dominio de producción de Vercel) y `SPRING_PROFILES_ACTIVE=prod`; `JWT_VENCIMIENTO_HORAS` y `LOGIN_INTENTOS_POR_MINUTO` solo si se quiere otro valor. Las dos obligatorias van antes de la release que las lee: sin `CORS_ORIGENES` la API no arranca y el despliegue no se promueve; sin `prod`, nada avisa y Swagger queda abierto. Se ponen en el panel de Heroku (Settings → Config Vars), para que las claves no queden en el historial de la terminal.

Ver solo los nombres: `heroku config --app yourparking-cra14-buenos-aires --json | python3 -c 'import json,sys; print(*json.load(sys.stdin))'`.

### CORS para el frontend de Vercel

El origen permitido sale de `CORS_ORIGENES` (RNF-15): solo el dominio de producción de Vercel, hoy `https://your-parking-cra-14-buenos-aires-yu.vercel.app`. Las vistas previas de Vercel quedan fuera a propósito (D48(3)): en una vista previa, el login falla por CORS. Para cambiar el dominio:

1. Cambiar `CORS_ORIGENES` en el panel de Heroku (Settings → Config Vars). Heroku reinicia el dyno; no hace falta release.
2. Probar el preflight:
   ```bash
   curl -si -X OPTIONS https://yourparking-cra14-buenos-aires-3c3e9934c0ef.herokuapp.com/api/auth/login -H "Origin: https://<dominio-vercel>" -H "Access-Control-Request-Method: POST" -H "Access-Control-Request-Headers: content-type,authorization" | grep -i access-control
   ```
   Debe responder `Access-Control-Allow-Origin: https://<dominio-vercel>` y `Access-Control-Expose-Headers: Retry-After`, sin `Access-Control-Allow-Credentials` (CS-04). Desde un origen fuera de la lista, `403` sin esa cabecera.

---

## Buenas prácticas de seguridad

- **Nunca** commitear credenciales reales (`.env`, `parking-management-api.env`, tokens). Están ignorados por `.gitignore`.
- Rotar contraseñas/tokens si alguna vez se exponen en un commit o log.
- En producción, usar secretos del proveedor (variables de entorno cifradas) y **no** versionar archivos `.env`.
- Usar HTTPS en producción.
