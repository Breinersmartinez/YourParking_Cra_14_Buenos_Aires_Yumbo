#!/usr/bin/env bash
#
# run.sh — Arranque en frío de YourParking (backend + frontend + PostgreSQL).
#
# Está pensado para que una persona (o una sesión de IA con contexto fresco)
# levante el proyecto desde cero con un solo comando, sin adivinar nada:
#
#   1. Verifica el harness: AGENTS.md / CLAUDE.md, docs y protecciones de git.
#   2. Verifica herramientas y versiones (Java 17+, Node 20+).
#   3. Prepara el entorno local sin imprimir secretos.
#   4. Levanta PostgreSQL, el backend y el frontend, y espera salud real.
#
# Uso:
#   ./run.sh [comando] [opciones]
#
# Comandos:
#   up          Arranque en frío local: DB + backend + frontend (por defecto)
#   db          Solo PostgreSQL local (docker compose)
#   docker      Stack completo con Docker Compose (db + backend + frontend)
#   stop        Detiene lo que arrancó el script y los contenedores
#   status      Muestra procesos, contenedores y salud
#   logs [svc]  Sigue logs locales (backend|frontend|all) o de docker (db)
#   doctor      Verifica herramientas, versiones y harness; no arranca nada
#   help        Muestra esta ayuda
#
# Opciones:
#   --install-deps     Instala dependencias del frontend si faltan
#   --no-db            No levanta PostgreSQL local (usa URL_DB externa)
#   --db-only          Solo PostgreSQL (equivale a `db`)
#   --no-backend       No arranca el backend
#   --no-frontend      No arranca el frontend
#   --port-backend N   Puerto local del backend (default: 8080)
#   --port-frontend N  Puerto local del frontend (default: 4200)
#   --port-db N        Puerto local de PostgreSQL (default: POSTGRES_PORT o 5432)
#   --keep-db          En `stop`, no detiene los contenedores
#   --skip-doctor      Omite las verificaciones previas
#   -y, --yes          No pedir confirmación para instalar dependencias
#   -n, --dry-run      Mostrar los comandos sin ejecutarlos
#   -h, --help         Mostrar esta ayuda
#
# Garantías:
#   - Nunca imprime el contenido de .env.
#   - El secreto JWT de desarrollo vive en .run/jwt.secret (chmod 600).
#   - .run/ se crea con permisos 700 y está ignorado por git.
#   - Si el arranque falla, detiene solo los procesos que él mismo inició.
#   - Los puertos ocupados se detectan antes de arrancar, con acción sugerida.
#   - Un segundo `up` reutiliza servicios sanos en vez de duplicarlos.
#
set -Eeuo pipefail
umask 077

# ---------------------------------------------------------------- configuración

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT"

RUN_DIR="$ROOT/.run"
BACKEND_DIR="$ROOT/backend"
FRONTEND_DIR="$ROOT/frontend"
COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.yml}"
DB_SERVICE="${DB_SERVICE:-db}"

BACKEND_PORT="${BACKEND_PORT:-8080}"
FRONTEND_PORT="${FRONTEND_PORT:-4200}"
DB_PORT=""
BACKEND_PORT_CLI=""
FRONTEND_PORT_CLI=""
DB_PORT_CLI=""
WAIT_SECONDS="${WAIT_SECONDS:-180}"

CMD="up"
LOGS_SERVICE="all"
INSTALL_DEPS=0
NO_DB=0
WITH_BACKEND=1
WITH_FRONTEND=1
KEEP_DB=0
SKIP_DOCTOR=0
ASSUME_YES=0
DRY_RUN=0

REUSE_BACKEND=0
REUSE_FRONTEND=0
DB_STARTED=0
STARTED_PIDS=()

# ---------------------------------------------------------------- utilidades

if [[ -t 1 && -z "${NO_COLOR:-}" ]]; then
  RED=$'\033[31m'; GREEN=$'\033[32m'; YELLOW=$'\033[33m'; BLUE=$'\033[34m'; RESET=$'\033[0m'
else
  RED=''; GREEN=''; YELLOW=''; BLUE=''; RESET=''
fi

info() { printf '%s==>%s %s\n' "$BLUE" "$RESET" "$*"; }
ok()   { printf '%s[ok]%s %s\n' "$GREEN" "$RESET" "$*"; }
warn() { printf '%s[aviso]%s %s\n' "$YELLOW" "$RESET" "$*" >&2; }
die()  { printf '%s[error]%s %s\n' "$RED" "$RESET" "$*" >&2; exit 1; }

have() { command -v "$1" >/dev/null 2>&1; }
is_tty() { [[ -t 0 && -t 1 ]]; }

compose() {
  if (( DRY_RUN )); then
    printf '%s[dry-run]%s docker compose %s\n' "$YELLOW" "$RESET" "$*"
    return 0
  fi
  if docker compose version >/dev/null 2>&1; then
    docker compose "$@"
  else
    docker-compose "$@"
  fi
}

usage() {
  cat <<'EOF'
run.sh — Arranque en frío de YourParking.

Uso:
  ./run.sh [comando] [opciones]

Comandos:
  up          Arranque en frío local: DB + backend + frontend (por defecto)
  db          Solo PostgreSQL local (docker compose)
  docker      Stack completo con Docker Compose (db + backend + frontend)
  stop        Detiene lo que arrancó el script y los contenedores
  status      Muestra procesos, contenedores y salud
  logs [svc]  Sigue logs locales (backend|frontend|all) o de docker (db)
  doctor      Verifica herramientas, versiones y harness; no arranca nada
  help        Muestra esta ayuda

Opciones:
  --install-deps     Instala dependencias del frontend si faltan
  --no-db            No levanta PostgreSQL local (usa URL_DB externa)
  --db-only          Solo PostgreSQL (equivale a `db`)
  --no-backend       No arranca el backend
  --no-frontend      No arranca el frontend
  --port-backend N   Puerto local del backend (default: 8080)
  --port-frontend N  Puerto local del frontend (default: 4200)
  --port-db N        Puerto local de PostgreSQL (default: POSTGRES_PORT o 5432)
  --keep-db          En `stop`, no detiene los contenedores
  --skip-doctor      Omite las verificaciones previas
  -y, --yes          No pedir confirmación para instalar dependencias
  -n, --dry-run      Mostrar los comandos sin ejecutarlos
  -h, --help         Mostrar esta ayuda
EOF
  exit 0
}

java_major() {
  java -version 2>&1 | awk -F'"' '/version/ {print $2}' | awk -F. '{print ($1 == "1" ? $2 : $1)}'
}

node_major() {
  node -v 2>/dev/null | sed 's/^v//' | cut -d. -f1
}

ensure_run_dir() {
  (( DRY_RUN )) && return 0
  mkdir -p "$RUN_DIR"
  chmod 700 "$RUN_DIR" 2>/dev/null || true
}

prepare_log() {
  local file="$1" size=0
  (( DRY_RUN )) && return 0
  [[ -f "$file" ]] || return 0
  chmod 600 "$file" 2>/dev/null || true
  size="$(stat -c '%s' "$file" 2>/dev/null || echo 0)"
  if [[ "$size" =~ ^[0-9]+$ ]] && (( size > 10485760 )); then
    mv -f "$file" "$file.1"
    ok "Log rotado: $file -> $file.1"
  fi
}

tail_log() {
  local file="$1"
  if [[ -f "$file" ]]; then
    printf -- '--- últimas líneas de %s ---\n' "$file" >&2
    tail -n 30 "$file" >&2 || true
  fi
}

port_in_use() {
  local port="$1"
  if have ss; then
    ss -ltnH "sport = :$port" 2>/dev/null | grep -q . && return 0
    return 1
  fi
  if have lsof; then
    lsof -nP -iTCP:"$port" -sTCP:LISTEN >/dev/null 2>&1 && return 0
    return 1
  fi
  (exec 3<>"/dev/tcp/127.0.0.1/$port") >/dev/null 2>&1
}

http_code() {
  local code
  code="$(curl -s -o /dev/null -w '%{http_code}' --max-time 5 "$1" 2>/dev/null || true)"
  printf '%s' "${code:-000}"
}

wait_http() {
  local url="$1" timeout="${2:-$WAIT_SECONDS}" name="${3:-servicio}"
  local pid="${4:-}" log="${5:-}"
  local deadline=$(( SECONDS + timeout )) code="000"

  info "Esperando a $name en $url (máx. ${timeout}s)..."
  while (( SECONDS < deadline )); do
    if [[ -n "$pid" ]] && ! kill -0 "$pid" 2>/dev/null; then
      warn "$name terminó antes de responder."
      tail_log "$log"
      return 1
    fi
    code="$(curl -s -o /dev/null -w '%{http_code}' --max-time 5 "$url" 2>/dev/null || true)"
    if [[ "$code" == "200" ]]; then
      ok "$name responde (HTTP 200)."
      return 0
    fi
    sleep 3
  done
  warn "$name no respondió 200 en ${timeout}s (último código: ${code:-000})."
  tail_log "$log"
  return 1
}

kill_tree() {
  local pid="$1" sig="${2:-TERM}" child
  if have pgrep; then
    for child in $(pgrep -P "$pid" 2>/dev/null || true); do
      kill_tree "$child" "$sig"
    done
  fi
  kill -"$sig" "$pid" 2>/dev/null || true
}

pid_alive() {
  local file="$1" pid
  [[ -f "$file" ]] || return 1
  pid="$(cat "$file" 2>/dev/null || true)"
  [[ "$pid" =~ ^[0-9]+$ ]] || return 1
  kill -0 "$pid" 2>/dev/null
}

# ---------------------------------------------------------------- limpieza

cleanup_on_exit() {
  local code=$?
  if (( code != 0 )) && (( ${#STARTED_PIDS[@]} > 0 )); then
    warn "Arranque fallido; deteniendo los procesos iniciados en esta ejecución."
    local pid
    for pid in "${STARTED_PIDS[@]}"; do
      kill_tree "$pid" TERM
    done
    sleep 1
    for pid in "${STARTED_PIDS[@]}"; do
      kill_tree "$pid" KILL
    done
    if (( DB_STARTED )); then
      warn "El contenedor de PostgreSQL se conserva. Para detenerlo: ./run.sh stop"
    fi
  fi
}

trap cleanup_on_exit EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

# ---------------------------------------------------------------- lock

acquire_lock() {
  (( DRY_RUN )) && return 0
  have flock || return 0
  ensure_run_dir
  exec 9>"$RUN_DIR/run.lock"
  flock -n 9 || die "Otra ejecución de run.sh está en curso ($RUN_DIR/run.lock)."
}

release_lock() {
  (( DRY_RUN )) && return 0
  have flock || return 0
  flock -u 9 2>/dev/null || true
}

# ---------------------------------------------------------------- harness

check_harness() {
  local warnings=0
  info "Harness (contexto para la IA)"

  if [[ -f "$ROOT/AGENTS.md" ]]; then
    ok "AGENTS.md presente"
  else
    warn "Falta AGENTS.md (contexto portable del proyecto)"; warnings=$((warnings + 1))
  fi

  if [[ -f "$ROOT/CLAUDE.md" ]]; then
    if grep -q '@AGENTS.md' "$ROOT/CLAUDE.md"; then
      ok "CLAUDE.md importa @AGENTS.md"
    else
      warn "CLAUDE.md existe pero no importa @AGENTS.md"; warnings=$((warnings + 1))
    fi
  else
    warn "Falta CLAUDE.md (Claude Code lo busca con ese nombre exacto)"; warnings=$((warnings + 1))
  fi

  local doc
  for doc in docs/ANALISIS_REQUISITOS.md docs/PLAN_DESARROLLO.md; do
    if [[ -f "$ROOT/$doc" ]]; then ok "$doc presente"; else warn "Falta $doc"; warnings=$((warnings + 1)); fi
  done

  if [[ -f "$ROOT/.gitignore" ]]; then
    if grep -qE '(^|/)\.env$' "$ROOT/.gitignore"; then
      ok ".gitignore protege .env"
    else
      warn ".gitignore no protege .env"; warnings=$((warnings + 1))
    fi
    if grep -qE '^data/$' "$ROOT/.gitignore"; then
      ok ".gitignore protege data/"
    else
      warn ".gitignore no protege data/"; warnings=$((warnings + 1))
    fi
    if grep -qE '^\.run/$' "$ROOT/.gitignore"; then
      ok ".gitignore protege .run/"
    else
      warn ".gitignore no protege .run/"; warnings=$((warnings + 1))
    fi
  fi

  if git ls-files --error-unmatch .env >/dev/null 2>&1; then
    warn ".env está versionado en git (no debería)"; warnings=$((warnings + 1))
  fi
  if [[ -n "$(git ls-files -- data | head -n 1)" ]]; then
    warn "Hay archivos de data/ versionados (datos reales)"; warnings=$((warnings + 1))
  fi

  if (( warnings == 0 )); then
    ok "Harness completo."
  else
    warn "Revisa los $warnings aviso(s) de harness."
  fi
  return 0
}

check_tools() {
  local errors=0
  info "Herramientas"
  local cmd
  for cmd in git curl java node npm pgrep; do
    if have "$cmd"; then ok "$cmd disponible"; else
      if [[ "$cmd" == "pgrep" ]]; then warn "Falta pgrep (limpieza de procesos menos precisa)"; else warn "Falta $cmd"; errors=$((errors + 1)); fi
    fi
  done

  if have docker; then
    if docker info >/dev/null 2>&1; then ok "docker disponible y corriendo"; else warn "docker instalado pero el daemon no responde"; fi
  else
    warn "docker no disponible (solo necesario para la DB local o el stack docker)"
  fi

  if have java; then
    local jm; jm="$(java_major)"
    if [[ "$jm" =~ ^[0-9]+$ ]] && (( jm >= 17 )); then ok "Java $jm (>= 17)"; else warn "Java $jm; se requiere 17+"; errors=$((errors + 1)); fi
  fi
  if have node; then
    local nm; nm="$(node_major)"
    if [[ "$nm" =~ ^[0-9]+$ ]] && (( nm >= 20 )); then ok "Node $nm (>= 20)"; else warn "Node $nm; se requiere 20+"; errors=$((errors + 1)); fi
  fi

  info "Proyecto"
  if [[ -x "$BACKEND_DIR/mvnw" ]]; then
    ok "backend/mvnw ejecutable"
  else
    warn "backend/mvnw no ejecutable"; errors=$((errors + 1))
  fi
  if [[ -f "$ROOT/$COMPOSE_FILE" ]]; then
    ok "$COMPOSE_FILE presente"
  else
    warn "Falta $COMPOSE_FILE"; errors=$((errors + 1))
  fi
  if [[ -f "$FRONTEND_DIR/package-lock.json" ]]; then
    ok "package-lock.json presente (npm ci)"
  else
    warn "Sin package-lock.json; se usará npm install"
  fi

  if (( errors == 0 )); then
    return 0
  fi
  return 1
}

doctor() {
  local tools_status=0
  check_tools || tools_status=$?
  echo
  check_harness
  echo
  if (( tools_status == 0 )); then
    ok "Entorno listo para arrancar."
  else
    warn "Faltan herramientas esenciales; corrige antes de arrancar."
  fi
  return "$tools_status"
}

# ---------------------------------------------------------------- entorno

ensure_env() {
  if [[ -f "$ROOT/.env" ]]; then
    ok ".env presente (no se imprime su contenido)"
    return 0
  fi
  if [[ -f "$ROOT/.env.example" ]]; then
    info "Creando .env desde .env.example..."
    if (( DRY_RUN )); then
      printf '%s[dry-run]%s cp .env.example .env\n' "$YELLOW" "$RESET"
    else
      cp "$ROOT/.env.example" "$ROOT/.env"
      chmod 600 "$ROOT/.env" 2>/dev/null || true
      ok ".env creado. Revísalo antes de usar datos reales."
    fi
  else
    warn "No hay .env ni .env.example; el backend podría no arrancar."
  fi
}

load_env() {
  if [[ -f "$ROOT/.env" ]]; then
    set -a
    # shellcheck disable=SC1091
    . "$ROOT/.env"
    set +a
  fi
}

apply_port_overrides() {
  if [[ -n "$BACKEND_PORT_CLI" ]]; then BACKEND_PORT="$BACKEND_PORT_CLI"; fi
  if [[ -n "$FRONTEND_PORT_CLI" ]]; then FRONTEND_PORT="$FRONTEND_PORT_CLI"; fi
  if [[ -n "$DB_PORT_CLI" ]]; then DB_PORT="$DB_PORT_CLI"; fi
  DB_PORT="${DB_PORT:-${POSTGRES_PORT:-5432}}"
  [[ "$BACKEND_PORT" =~ ^[0-9]+$ ]] || die "El puerto del backend debe ser numérico: $BACKEND_PORT"
  [[ "$FRONTEND_PORT" =~ ^[0-9]+$ ]] || die "El puerto del frontend debe ser numérico: $FRONTEND_PORT"
  [[ "$DB_PORT" =~ ^[0-9]+$ ]] || die "El puerto de la base debe ser numérico: $DB_PORT"
}

db_is_external() {
  [[ -n "${URL_DB:-}" && "$URL_DB" != *localhost* && "$URL_DB" != *127.0.0.1* && "$URL_DB" != *"//db:"* ]]
}

apply_local_defaults() {
  export URL_DB="${URL_DB:-jdbc:postgresql://localhost:${DB_PORT}/${POSTGRES_DB:-parking_management}?sslmode=disable}"
  export USER_NAME="${USER_NAME:-${POSTGRES_USER:-parking}}"
  export PASSWORD_DB="${PASSWORD_DB:-${POSTGRES_PASSWORD:-parking123}}"

  # Correo y pagos son opcionales, pero Spring exige que el placeholder exista.
  export USER_NAME_MAIL="${USER_NAME_MAIL:-}"
  export APP_PASSWORD="${APP_PASSWORD:-}"
  export ACCESS_TOKEN="${ACCESS_TOKEN:-}"

  local placeholder="solo-desarrollo-token-jwt-reemplazar-por-variable-TOKEN_JWT"
  if [[ -z "${TOKEN_JWT:-}" || "${TOKEN_JWT}" == "$placeholder" ]]; then
    local secret_file="$RUN_DIR/jwt.secret"
    if [[ -f "$secret_file" ]]; then
      TOKEN_JWT="$(cat "$secret_file")"
    else
      ensure_run_dir
      TOKEN_JWT="$(head -c 32 /dev/urandom | base64 | tr -d '\n')"
      if (( ! DRY_RUN )); then
        printf '%s' "$TOKEN_JWT" > "$secret_file"
        chmod 600 "$secret_file"
      fi
    fi
    export TOKEN_JWT
    warn "Usando secreto JWT de desarrollo en .run/jwt.secret (no versionado)."
  fi
}

# ---------------------------------------------------------------- puertos

db_service_running() {
  (( DRY_RUN )) && return 1
  [[ -n "$(compose -f "$COMPOSE_FILE" ps -q "$DB_SERVICE" 2>/dev/null || true)" ]]
}

preflight_ports() {
  (( DRY_RUN )) && return 0

  if (( WITH_BACKEND )) && port_in_use "$BACKEND_PORT"; then
    if [[ "$(http_code "http://localhost:${BACKEND_PORT}/actuator/health")" == "200" ]]; then
      REUSE_BACKEND=1
      info "Backend ya saludable en :$BACKEND_PORT; se reutiliza."
    else
      die "Puerto $BACKEND_PORT ocupado por otro proceso. Usa --port-backend N."
    fi
  fi

  if (( WITH_FRONTEND )) && port_in_use "$FRONTEND_PORT"; then
    if [[ "$(http_code "http://localhost:${FRONTEND_PORT}/")" == "200" ]]; then
      REUSE_FRONTEND=1
      info "Frontend ya responde en :$FRONTEND_PORT; se reutiliza."
    else
      die "Puerto $FRONTEND_PORT ocupado por otro proceso. Usa --port-frontend N."
    fi
  fi

  if (( NO_DB == 0 )) && ! db_is_external && port_in_use "$DB_PORT" && ! db_service_running; then
    die "Puerto $DB_PORT ocupado por otro proceso. Usa --port-db N."
  fi
}

# ---------------------------------------------------------------- servicios

start_db() {
  have docker || die "Docker no disponible y URL_DB apunta a localhost. Instala/inicia Docker o usa --no-db con una URL_DB externa."
  docker info >/dev/null 2>&1 || die "Docker no está corriendo. Inícialo o usa --no-db con una URL_DB externa."

  info "Levantando PostgreSQL local ($DB_SERVICE) en :$DB_PORT..."
  export POSTGRES_PORT="$DB_PORT"
  compose -f "$COMPOSE_FILE" up -d "$DB_SERVICE"
  if (( DRY_RUN )); then return 0; fi
  DB_STARTED=1

  info "Esperando a que PostgreSQL acepte conexiones..."
  local i
  for (( i = 0; i < 30; i++ )); do
    if compose -f "$COMPOSE_FILE" exec -T "$DB_SERVICE" pg_isready >/dev/null 2>&1; then
      ok "PostgreSQL listo."
      return 0
    fi
    sleep 2
  done
  die "PostgreSQL no aceptó conexiones en 60s. Revisa: docker compose logs $DB_SERVICE"
}

start_backend() {
  if (( REUSE_BACKEND )); then
    ok "Backend reutilizado en :$BACKEND_PORT."
    return 0
  fi

  ensure_run_dir
  prepare_log "$RUN_DIR/backend.log"

  local pid_file="$RUN_DIR/backend.pid"
  if pid_alive "$pid_file"; then
    warn "El backend ya está corriendo (PID $(cat "$pid_file"))."
    return 0
  fi
  (( DRY_RUN )) || rm -f "$pid_file"

  info "Arrancando backend en :$BACKEND_PORT..."
  if (( DRY_RUN )); then
    printf '%s[dry-run]%s (cd backend && PORT=%s ./mvnw spring-boot:run) > .run/backend.log 2>&1 &\n' \
      "$YELLOW" "$RESET" "$BACKEND_PORT"
    return 0
  fi

  export PORT="$BACKEND_PORT"
  ( cd "$BACKEND_DIR" && exec ./mvnw -q spring-boot:run ) >>"$RUN_DIR/backend.log" 2>&1 &
  local pid=$!
  echo "$pid" > "$pid_file"
  STARTED_PIDS+=("$pid")

  wait_http "http://localhost:${BACKEND_PORT}/actuator/health" "$WAIT_SECONDS" "backend" \
    "$pid" "$RUN_DIR/backend.log" \
    || die "El backend no arrancó. Revisa .run/backend.log"
}

ensure_frontend_deps() {
  if [[ -d "$FRONTEND_DIR/node_modules" ]]; then return 0; fi

  local install_cmd=(npm install)
  [[ -f "$FRONTEND_DIR/package-lock.json" ]] && install_cmd=(npm ci)

  if (( INSTALL_DEPS )); then
    info "Instalando dependencias del frontend (${install_cmd[*]})..."
    if (( DRY_RUN )); then
      printf '%s[dry-run]%s (cd frontend && %s)\n' "$YELLOW" "$RESET" "${install_cmd[*]}"
      return 0
    fi
    ( cd "$FRONTEND_DIR" && "${install_cmd[@]}" ) || die "Instalación de dependencias falló."
    return 0
  fi

  if is_tty && (( ! ASSUME_YES )); then
    printf '%sFaltan node_modules. ¿Ejecutar %s? [s/N] %s' "$YELLOW" "${install_cmd[*]}" "$RESET"
    read -r answer
    [[ "$answer" =~ ^[sSyY]$ ]] || die "Instala con '(cd frontend && ${install_cmd[*]})' o usa --install-deps."
    ( cd "$FRONTEND_DIR" && "${install_cmd[@]}" ) || die "Instalación de dependencias falló."
    return 0
  fi

  die "Faltan dependencias del frontend. Usa --install-deps."
}

start_frontend() {
  if (( REUSE_FRONTEND )); then
    ok "Frontend reutilizado en :$FRONTEND_PORT."
    return 0
  fi

  ensure_run_dir
  ensure_frontend_deps
  prepare_log "$RUN_DIR/frontend.log"

  local pid_file="$RUN_DIR/frontend.pid"
  if pid_alive "$pid_file"; then
    warn "El frontend ya está corriendo (PID $(cat "$pid_file"))."
    return 0
  fi
  (( DRY_RUN )) || rm -f "$pid_file"

  info "Arrancando frontend en :$FRONTEND_PORT..."
  if (( DRY_RUN )); then
    printf '%s[dry-run]%s (cd frontend && npm start -- --port %s) > .run/frontend.log 2>&1 &\n' \
      "$YELLOW" "$RESET" "$FRONTEND_PORT"
    return 0
  fi

  export NG_CLI_ANALYTICS=false
  ( cd "$FRONTEND_DIR" && exec npm start -- --port "$FRONTEND_PORT" ) >>"$RUN_DIR/frontend.log" 2>&1 &
  local pid=$!
  echo "$pid" > "$pid_file"
  STARTED_PIDS+=("$pid")

  wait_http "http://localhost:${FRONTEND_PORT}/" "$WAIT_SECONDS" "frontend" \
    "$pid" "$RUN_DIR/frontend.log" \
    || die "El frontend no arrancó. Revisa .run/frontend.log"
}

stop_pid() {
  local name="$1" pid_file pid i
  pid_file="$RUN_DIR/$name.pid"
  [[ -f "$pid_file" ]] || return 0
  pid="$(cat "$pid_file" 2>/dev/null || true)"
  [[ "$pid" =~ ^[0-9]+$ ]] || { (( DRY_RUN )) || rm -f "$pid_file"; return 0; }

  if kill -0 "$pid" 2>/dev/null; then
    info "Deteniendo $name (PID $pid)..."
    if (( ! DRY_RUN )); then
      kill_tree "$pid" TERM
      for (( i = 0; i < 20; i++ )); do
        kill -0 "$pid" 2>/dev/null || break
        sleep 0.5
      done
      if kill -0 "$pid" 2>/dev/null; then
        warn "$name no cerró a tiempo; forzando."
        kill_tree "$pid" KILL
      fi
    fi
  fi
  (( DRY_RUN )) || rm -f "$pid_file"
}

# ---------------------------------------------------------------- comandos

print_summary() {
  if (( WITH_BACKEND )); then
    printf '  Backend:   http://localhost:%s\n' "$BACKEND_PORT"
    printf '  Swagger:   http://localhost:%s/swagger-ui.html\n' "$BACKEND_PORT"
  fi
  if (( WITH_FRONTEND )); then
    printf '  Frontend:  http://localhost:%s\n' "$FRONTEND_PORT"
  fi
  printf '  Logs:      ./run.sh logs\n'
  printf '  Estado:    ./run.sh status\n'
  printf '  Detener:   ./run.sh stop\n'
}

cmd_up() {
  (( SKIP_DOCTOR )) || doctor || die "Corrige los errores del doctor (o usa --skip-doctor)."
  have curl || die "curl es necesario para las verificaciones de salud."

  ensure_env
  load_env
  apply_port_overrides
  ensure_run_dir
  apply_local_defaults
  acquire_lock

  preflight_ports

  if (( NO_DB == 0 )); then
    if db_is_external; then
      info "URL_DB externa detectada; se omite PostgreSQL local."
    else
      start_db
    fi
  else
    info "PostgreSQL local omitido (--no-db)."
  fi

  if (( WITH_BACKEND )); then start_backend; else info "Backend omitido."; fi
  if (( WITH_FRONTEND )); then start_frontend; else info "Frontend omitido."; fi

  release_lock
  echo
  if (( WITH_BACKEND || WITH_FRONTEND || DB_STARTED )); then
    ok "Arranque en frío completado."
  else
    ok "Sin servicios que arrancar."
  fi
  print_summary
}

cmd_db() {
  have docker || die "Docker no está disponible."
  ensure_env
  load_env
  apply_port_overrides
  ensure_run_dir
  acquire_lock
  start_db
  release_lock
  ok "PostgreSQL local listo en :$DB_PORT."
}

cmd_docker() {
  have docker || die "Docker no está disponible."
  docker info >/dev/null 2>&1 || die "Docker no está corriendo."
  [[ -f "$ROOT/$COMPOSE_FILE" ]] || die "Falta $COMPOSE_FILE."
  ensure_run_dir
  acquire_lock

  info "Levantando stack completo con Docker Compose..."
  compose -f "$COMPOSE_FILE" up -d --build
  if (( DRY_RUN )); then return 0; fi

  local bport fport
  bport="$(compose -f "$COMPOSE_FILE" port backend 8080 2>/dev/null | awk -F: '{print $NF}')"
  fport="$(compose -f "$COMPOSE_FILE" port frontend 80 2>/dev/null | awk -F: '{print $NF}')"
  bport="${bport:-8080}"; fport="${fport:-3000}"

  wait_http "http://localhost:${bport}/actuator/health" "$WAIT_SECONDS" "backend" \
    || die "El backend no quedó saludable; revisa: docker compose logs backend"

  release_lock
  echo
  ok "Stack Docker levantado."
  cat <<EOF
  Backend:    http://localhost:${bport}
  Swagger:    http://localhost:${bport}/swagger-ui.html
  Frontend:   http://localhost:${fport}
  Prometheus: http://localhost:9090
  Grafana:    http://localhost:3001 (admin/admin)
  Detener:    ./run.sh stop
EOF
}

cmd_stop() {
  stop_pid backend
  stop_pid frontend
  if (( KEEP_DB )); then
    warn "Contenedores conservados (--keep-db)."
  elif have docker && docker info >/dev/null 2>&1; then
    info "Deteniendo contenedores..."
    compose -f "$COMPOSE_FILE" down
  else
    info "Docker no está disponible; no hay contenedores que detener."
  fi
  ok "Detenido. Los volúmenes de datos se conservan."
}

cmd_status() {
  load_env
  apply_port_overrides

  echo "Procesos locales:"
  local svc pid_file pid
  for svc in backend frontend; do
    pid_file="$RUN_DIR/$svc.pid"
    if pid_alive "$pid_file"; then
      ok "$svc corriendo (PID $(cat "$pid_file"))"
    else
      warn "$svc detenido"
    fi
  done

  echo
  echo "Contenedores:"
  if have docker && docker info >/dev/null 2>&1; then
    compose -f "$COMPOSE_FILE" ps || true
  else
    info "Docker no disponible."
  fi

  echo
  echo "Base de datos:"
  if have docker && docker info >/dev/null 2>&1 && db_service_running; then
    if compose -f "$COMPOSE_FILE" exec -T "$DB_SERVICE" pg_isready >/dev/null 2>&1; then
      ok "db (docker) saludable"
    else
      warn "db (docker) no responde"
    fi
  else
    warn "db (docker) detenida"
  fi

  echo
  echo "Salud:"
  printf '  backend  %s -> HTTP %s\n' "http://localhost:${BACKEND_PORT}/actuator/health" "$(http_code "http://localhost:${BACKEND_PORT}/actuator/health")"
  printf '  frontend %s -> HTTP %s\n' "http://localhost:${FRONTEND_PORT}/" "$(http_code "http://localhost:${FRONTEND_PORT}/")"
}

tail_local_logs() {
  local files=() f
  for f in "$RUN_DIR/backend.log" "$RUN_DIR/frontend.log"; do
    if [[ -f "$f" ]]; then files+=("$f"); fi
  done
  if (( ${#files[@]} == 0 )); then
    info "No hay logs locales. Si usas Docker: ./run.sh logs db"
    return 0
  fi
  tail -n 50 -f "${files[@]}"
}

cmd_logs() {
  ensure_run_dir
  case "$LOGS_SERVICE" in
    db)
      have docker || die "Docker no está disponible."
      compose -f "$COMPOSE_FILE" logs -f "$DB_SERVICE"
      ;;
    backend)
      if [[ -f "$RUN_DIR/backend.log" ]]; then tail -n 50 -f "$RUN_DIR/backend.log"; else info "Aún no hay .run/backend.log"; fi
      ;;
    frontend)
      if [[ -f "$RUN_DIR/frontend.log" ]]; then tail -n 50 -f "$RUN_DIR/frontend.log"; else info "Aún no hay .run/frontend.log"; fi
      ;;
    all) tail_local_logs ;;
    *) die "Servicio de logs desconocido: $LOGS_SERVICE (backend|frontend|db|all)" ;;
  esac
}

# ---------------------------------------------------------------- argumentos

if [[ $# -gt 0 && "$1" != -* ]]; then
  CMD="$1"
  shift
fi

while [[ $# -gt 0 ]]; do
  case "$1" in
    backend|frontend|all)
      if [[ "$CMD" == "logs" ]]; then LOGS_SERVICE="$1"; shift; else die "Opción desconocida: $1 (usa --help)"; fi ;;
    db)
      if [[ "$CMD" == "logs" ]]; then LOGS_SERVICE=db; else CMD=db; fi
      shift ;;
    up|docker|stop|status|doctor|help|logs) CMD="$1"; shift ;;
    --install-deps)  INSTALL_DEPS=1; shift ;;
    --no-db)         NO_DB=1; shift ;;
    --db-only)       NO_DB=0; WITH_BACKEND=0; WITH_FRONTEND=0; shift ;;
    --no-backend)    WITH_BACKEND=0; shift ;;
    --no-frontend)   WITH_FRONTEND=0; shift ;;
    --port-backend)  BACKEND_PORT_CLI="${2:?Falta el valor de --port-backend}"; shift 2 ;;
    --port-frontend) FRONTEND_PORT_CLI="${2:?Falta el valor de --port-frontend}"; shift 2 ;;
    --port-db)       DB_PORT_CLI="${2:?Falta el valor de --port-db}"; shift 2 ;;
    --keep-db)       KEEP_DB=1; shift ;;
    --skip-doctor)   SKIP_DOCTOR=1; shift ;;
    -y|--yes)        ASSUME_YES=1; shift ;;
    -n|--dry-run)    DRY_RUN=1; shift ;;
    -h|--help)       CMD="help"; shift ;;
    *)               die "Opción desconocida: $1 (usa --help)" ;;
  esac
done

[[ "$BACKEND_PORT" =~ ^[0-9]+$ ]] || die "--port-backend debe ser numérico."
[[ "$FRONTEND_PORT" =~ ^[0-9]+$ ]] || die "--port-frontend debe ser numérico."
[[ -z "$DB_PORT" || "$DB_PORT" =~ ^[0-9]+$ ]] || die "--port-db debe ser numérico."
[[ -z "$BACKEND_PORT_CLI" || "$BACKEND_PORT_CLI" =~ ^[0-9]+$ ]] || die "--port-backend debe ser numérico."
[[ -z "$FRONTEND_PORT_CLI" || "$FRONTEND_PORT_CLI" =~ ^[0-9]+$ ]] || die "--port-frontend debe ser numérico."
[[ -z "$DB_PORT_CLI" || "$DB_PORT_CLI" =~ ^[0-9]+$ ]] || die "--port-db debe ser numérico."

# ---------------------------------------------------------------- dispatch

case "$CMD" in
  up)     cmd_up ;;
  db)     cmd_db ;;
  docker) cmd_docker ;;
  stop)   cmd_stop ;;
  status) cmd_status ;;
  logs)   cmd_logs ;;
  doctor) doctor ;;
  help)   usage ;;
  *)      die "Comando desconocido: $CMD (usa --help)" ;;
esac
