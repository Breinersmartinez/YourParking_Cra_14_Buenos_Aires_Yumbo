#!/usr/bin/env bash
#
# deploy-backend-heroku.sh — Despliegue del backend (Spring Boot) a Heroku.
#
# La app de Heroku usa el Java buildpack y espera el pom.xml en la raíz del
# repositorio remoto. Por eso se publica únicamente el subárbol backend/ con
# `git subtree push`. El archivo heroku.yml NO se usa en esta app
# (ver docs/DEPLOYMENT.md).
#
# Uso:
#   scripts/deploy-backend-heroku.sh [opciones]
#
# Opciones:
#   -a, --app NOMBRE       App de Heroku (default: yourparking-cra14-buenos-aires)
#   -b, --branch RAMA      Rama local a desplegar (default: main)
#   -r, --remote NOMBRE    Remote git de Heroku (default: heroku)
#   -p, --prefix DIR       Subárbol a desplegar (default: backend)
#       --health-url URL   URL del health check (si no, se resuelve con Heroku)
#       --health-path PATH Ruta del health check (default: /actuator/health)
#       --wait SEGUNDOS    Espera máxima del health check (default: 240)
#       --skip-tests       No ejecutar ./mvnw -B verify antes de desplegar
#       --allow-dirty      Permitir cambios sin commitear en el subárbol
#       --allow-branch     Permitir desplegar desde una rama distinta a --branch
#       --force-subtree    Si el push es rechazado, reintentar con split + push --force
#       --add-remote       Crear el remote de Heroku si no existe
#   -y, --yes              No pedir confirmación
#   -n, --dry-run          Mostrar los comandos sin ejecutarlos
#   -h, --help             Mostrar esta ayuda
#
# Variables de entorno equivalentes:
#   HEROKU_APP, DEPLOY_BRANCH, HEROKU_REMOTE, BACKEND_PREFIX,
#   HEALTH_URL, HEALTH_PATH, WAIT_SECONDS
#
# Nota: este script NO gestiona secretos. Las variables de configuración de
# Heroku (URL_DB, TOKEN_JWT, etc.) se administran aparte con `heroku config:set`.
#
set -euo pipefail

APP_NAME="${HEROKU_APP:-yourparking-cra14-buenos-aires}"
BRANCH="${DEPLOY_BRANCH:-main}"
REMOTE="${HEROKU_REMOTE:-heroku}"
PREFIX="${BACKEND_PREFIX:-backend}"
HEALTH_URL="${HEALTH_URL:-}"
HEALTH_PATH="${HEALTH_PATH:-/actuator/health}"
WAIT_SECONDS="${WAIT_SECONDS:-240}"

RUN_TESTS=1
ALLOW_DIRTY=0
ALLOW_BRANCH=0
FORCE_SUBTREE=0
ADD_REMOTE=0
ASSUME_YES=0
DRY_RUN=0

# ---------------------------------------------------------------- utilidades

if [[ -t 1 && -z "${NO_COLOR:-}" ]]; then
  RED=$'\033[31m'; GREEN=$'\033[32m'; YELLOW=$'\033[33m'; BLUE=$'\033[34m'; RESET=$'\033[0m'
else
  RED=''; GREEN=''; YELLOW=''; BLUE=''; RESET=''
fi

info()  { printf '%s==>%s %s\n' "$BLUE" "$RESET" "$*"; }
ok()    { printf '%s[ok]%s %s\n' "$GREEN" "$RESET" "$*"; }
warn()  { printf '%s[aviso]%s %s\n' "$YELLOW" "$RESET" "$*" >&2; }
die()   { printf '%s[error]%s %s\n' "$RED" "$RESET" "$*" >&2; exit 1; }

usage() {
  cat <<'EOF'
deploy-backend-heroku.sh — Despliegue del backend (Spring Boot) a Heroku.

Uso:
  scripts/deploy-backend-heroku.sh [opciones]

Opciones:
  -a, --app NOMBRE       App de Heroku (default: yourparking-cra14-buenos-aires)
  -b, --branch RAMA      Rama local a desplegar (default: main)
  -r, --remote NOMBRE    Remote git de Heroku (default: heroku)
  -p, --prefix DIR       Subárbol a desplegar (default: backend)
      --health-url URL   URL del health check (si no, se resuelve con Heroku)
      --health-path PATH Ruta del health check (default: /actuator/health)
      --wait SEGUNDOS    Espera máxima del health check (default: 240)
      --skip-tests       No ejecutar ./mvnw -B verify antes de desplegar
      --allow-dirty      Permitir cambios sin commitear en el subárbol
      --allow-branch     Permitir desplegar desde una rama distinta a --branch
      --force-subtree    Si el push es rechazado, reintentar con split + push --force
      --add-remote       Crear el remote de Heroku si no existe
  -y, --yes              No pedir confirmación
  -n, --dry-run          Mostrar los comandos sin ejecutarlos
  -h, --help             Mostrar esta ayuda

Variables de entorno equivalentes:
  HEROKU_APP, DEPLOY_BRANCH, HEROKU_REMOTE, BACKEND_PREFIX,
  HEALTH_URL, HEALTH_PATH, WAIT_SECONDS

Nota: este script NO gestiona secretos. Las variables de configuración de
Heroku (URL_DB, TOKEN_JWT, etc.) se administran aparte con `heroku config:set`.
EOF
  exit 0
}

run() {
  if (( DRY_RUN )); then
    printf '%s[dry-run]%s %s\n' "$YELLOW" "$RESET" "$*"
  else
    "$@"
  fi
}

# ---------------------------------------------------------------- argumentos

while [[ $# -gt 0 ]]; do
  case "$1" in
    -a|--app)          APP_NAME="${2:?Falta el valor de --app}"; shift 2 ;;
    -b|--branch)       BRANCH="${2:?Falta el valor de --branch}"; shift 2 ;;
    -r|--remote)       REMOTE="${2:?Falta el valor de --remote}"; shift 2 ;;
    -p|--prefix)       PREFIX="${2:?Falta el valor de --prefix}"; shift 2 ;;
    --health-url)      HEALTH_URL="${2:?Falta el valor de --health-url}"; shift 2 ;;
    --health-path)     HEALTH_PATH="${2:?Falta el valor de --health-path}"; shift 2 ;;
    --wait)            WAIT_SECONDS="${2:?Falta el valor de --wait}"; shift 2 ;;
    --skip-tests)      RUN_TESTS=0; shift ;;
    --allow-dirty)     ALLOW_DIRTY=1; shift ;;
    --allow-branch)    ALLOW_BRANCH=1; shift ;;
    --force-subtree)   FORCE_SUBTREE=1; shift ;;
    --add-remote)      ADD_REMOTE=1; shift ;;
    -y|--yes)          ASSUME_YES=1; shift ;;
    -n|--dry-run)      DRY_RUN=1; shift ;;
    -h|--help)         usage ;;
    *)                 die "Opción desconocida: $1 (usa --help)" ;;
  esac
done

[[ "$WAIT_SECONDS" =~ ^[0-9]+$ ]] || die "--wait debe ser un número entero de segundos."

# ---------------------------------------------------------------- contexto

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(git -C "$SCRIPT_DIR" rev-parse --show-toplevel 2>/dev/null)" \
  || die "El script debe vivir dentro de un repositorio git."
cd "$REPO_ROOT"

for cmd in git heroku curl; do
  command -v "$cmd" >/dev/null 2>&1 || die "Falta el comando '$cmd' en el PATH."
done

[[ -d "$PREFIX" ]] || die "No existe el directorio '$PREFIX' en $REPO_ROOT."
[[ -f "$PREFIX/pom.xml" ]] || die "No encuentro '$PREFIX/pom.xml'; ¿es el subárbol correcto?"

CURRENT_BRANCH="$(git rev-parse --abbrev-ref HEAD)"
if [[ "$CURRENT_BRANCH" != "$BRANCH" ]]; then
  if (( ALLOW_BRANCH )); then
    warn "Estás en '$CURRENT_BRANCH' y no en '$BRANCH'; se desplegará el HEAD actual."
  else
    die "Estás en '$CURRENT_BRANCH'. Cambia a '$BRANCH' o usa --allow-branch."
  fi
fi

if ! git show-ref --verify --quiet "refs/heads/$BRANCH"; then
  die "La rama local '$BRANCH' no existe."
fi

DIRTY="$(git status --porcelain -- "$PREFIX")"
if [[ -n "$DIRTY" ]]; then
  if (( ALLOW_DIRTY )); then
    warn "Hay cambios sin commitear en '$PREFIX'; NO se incluirán en el despliegue."
  else
    printf '%s\n' "$DIRTY" >&2
    die "Hay cambios sin commitear en '$PREFIX'. Haz commit o usa --allow-dirty."
  fi
fi

# ---------------------------------------------------------------- Heroku

info "Comprobando autenticación de Heroku..."
if ! HEROKU_USER="$(heroku auth:whoami 2>/dev/null)"; then
  die "No hay sesión de Heroku. Ejecuta 'heroku login' primero."
fi
ok "Sesión de Heroku: $HEROKU_USER"

if git remote get-url "$REMOTE" >/dev/null 2>&1; then
  REMOTE_URL="$(git remote get-url "$REMOTE")"
else
  REMOTE_URL="https://git.heroku.com/${APP_NAME}.git"
  if (( ADD_REMOTE )); then
    run git remote add "$REMOTE" "$REMOTE_URL"
    ok "Remote '$REMOTE' creado: $REMOTE_URL"
  else
    die "No existe el remote '$REMOTE'. Añádelo con: git remote add $REMOTE $REMOTE_URL  (o usa --add-remote)"
  fi
fi
ok "Remote '$REMOTE': $REMOTE_URL"

info "Comprobando acceso a la app '$APP_NAME'..."
if ! heroku apps:info -a "$APP_NAME" >/dev/null 2>&1; then
  die "No tienes acceso a la app '$APP_NAME' o no existe. Revisa --app / HEROKU_APP."
fi
ok "App '$APP_NAME' accesible."

# ---------------------------------------------------------------- pruebas

if (( RUN_TESTS )); then
  if (( DRY_RUN )); then
    run bash -c "cd '$PREFIX' && ./mvnw -B verify"
  else
    info "Ejecutando pruebas del backend (./mvnw -B verify)..."
    ( cd "$PREFIX" && ./mvnw -B verify )
    ok "Pruebas del backend en verde."
  fi
else
  warn "Pruebas omitidas (--skip-tests)."
fi

# ---------------------------------------------------------------- confirmar

if (( ! ASSUME_YES && ! DRY_RUN )); then
  printf '%s¿Desplegar el subárbol "%s" de la rama "%s" a Heroku app "%s"? [s/N] %s' \
    "$YELLOW" "$PREFIX" "$CURRENT_BRANCH" "$APP_NAME" "$RESET"
  read -r answer
  [[ "$answer" =~ ^[sSyY]$ ]] || { info "Cancelado."; exit 0; }
fi

# ---------------------------------------------------------------- desplegar

info "Publicando '$PREFIX' en '$REMOTE' (rama main)..."
if (( DRY_RUN )); then
  printf '%s[dry-run]%s git subtree push --prefix %s %s main\n' "$YELLOW" "$RESET" "$PREFIX" "$REMOTE"
else
  set +e
  PUSH_OUTPUT="$(git subtree push --prefix "$PREFIX" "$REMOTE" main 2>&1)"
  PUSH_STATUS=$?
  set -e

  if (( PUSH_STATUS == 0 )); then
    printf '%s\n' "$PUSH_OUTPUT"
    if grep -qiE 'everything up-to-date|nothing to push' <<<"$PUSH_OUTPUT"; then
      warn "No había cambios nuevos que publicar."
    else
      ok "Push a Heroku completado."
    fi
  else
    printf '%s\n' "$PUSH_OUTPUT" >&2
    if grep -qiE 'non-fast-forward|fetch first|tip of your current branch is behind|rejected' <<<"$PUSH_OUTPUT"; then
      if (( FORCE_SUBTREE )); then
        warn "Push rechazado (no fast-forward). Reintentando con split + push --force..."
        SPLIT_COMMIT="$(git subtree split --prefix "$PREFIX" HEAD)"
        git push "$REMOTE" "${SPLIT_COMMIT}:main" --force
        ok "Push forzado a Heroku completado."
      else
        die "El push fue rechazado porque el remoto tiene historia que no está en local.
Revisa con: git fetch $REMOTE
Si estás seguro de sobrescribir, reintenta con --force-subtree."
      fi
    else
      die "Falló 'git subtree push'. Revisa el mensaje anterior."
    fi
  fi
fi

# ---------------------------------------------------------------- health

if (( DRY_RUN )); then
  info "Dry-run: se omiten health check y verificación de release."
  exit 0
fi

if [[ -z "$HEALTH_URL" ]]; then
  APP_JSON="$(heroku apps:info -a "$APP_NAME" --json 2>/dev/null || true)"
  WEB_URL="$(printf '%s' "$APP_JSON" \
    | grep -oE '"web_url"[[:space:]]*:[[:space:]]*"[^"]+"' \
    | head -n1 \
    | sed -E 's/.*:[[:space:]]*"([^"]+)"/\1/')"
  if [[ -z "$WEB_URL" ]]; then
    WEB_URL="https://${APP_NAME}.herokuapp.com"
    warn "No pude leer web_url de Heroku; uso $WEB_URL"
  fi
  HEALTH_URL="${WEB_URL%/}${HEALTH_PATH}"
fi

info "Esperando health check: $HEALTH_URL (máx. ${WAIT_SECONDS}s)..."
HEALTHY=0
LAST_CODE="000"
DEADLINE=$(( SECONDS + WAIT_SECONDS ))
while (( SECONDS < DEADLINE )); do
  LAST_CODE="$(curl -s -o /dev/null -w '%{http_code}' --max-time 10 "$HEALTH_URL" 2>/dev/null || true)"
  if [[ "$LAST_CODE" == "200" ]]; then
    HEALTHY=1
    break
  fi
  printf '  ... HTTP %s; reintentando en 5s\n' "$LAST_CODE"
  sleep 5
done

if (( HEALTHY )); then
  ok "Backend saludable (HTTP 200)."
else
  warn "El backend no respondió 200 en ${WAIT_SECONDS}s (último código: $LAST_CODE)."
  info "Últimas releases:"
  heroku releases -a "$APP_NAME" | head -n 5 || true
  info "Estado de dynos:"
  heroku ps -a "$APP_NAME" || true
  info "Logs recientes:"
  heroku logs -n 60 -a "$APP_NAME" || true
  die "El despliegue se publicó pero el health check falló."
fi

info "Últimas releases:"
heroku releases -a "$APP_NAME" | head -n 5 || true
info "Estado de dynos:"
heroku ps -a "$APP_NAME" || true

ok "Despliegue del backend finalizado: $APP_NAME"
