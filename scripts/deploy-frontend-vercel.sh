#!/usr/bin/env bash
#
# deploy-frontend-vercel.sh — Disparo opcional del despliegue del frontend en Vercel.
#
# Vercel despliega automáticamente al hacer push a la rama conectada, así que
# este script NO es necesario para el flujo normal. Sirve para:
#   1. Disparar un Deploy Hook de Vercel (sin instalar nada), o
#   2. Desplegar con la CLI de Vercel si está instalada y autenticada.
#
# Uso:
#   scripts/deploy-frontend-vercel.sh [opciones]
#
# Opciones:
#   --hook URL        Deploy Hook de Vercel (o variable VERCEL_DEPLOY_HOOK_URL)
#   --cli             Forzar el uso de la CLI de Vercel
#   --dir DIR         Directorio del frontend (default: frontend)
#   --url URL         URL pública a verificar tras el despliegue (opcional)
#   --wait SEGUNDOS   Espera máxima de la verificación (default: 120)
#   -y, --yes         No pedir confirmación para la CLI
#   -n, --dry-run     Mostrar lo que haría sin ejecutarlo
#   -h, --help        Mostrar esta ayuda
#
# Variables de entorno:
#   VERCEL_DEPLOY_HOOK_URL, VERCEL_PROD_URL, FRONTEND_DIR
#
# Importante: VITE_API_URL debe estar definida en el proyecto de Vercel; si
# falta, el build queda con apiUrl vacío (ver docs/DEPLOYMENT.md).
#
set -euo pipefail

HOOK_URL="${VERCEL_DEPLOY_HOOK_URL:-}"
VERIFY_URL="${VERCEL_PROD_URL:-}"
FRONTEND_DIR="${FRONTEND_DIR:-frontend}"
WAIT_SECONDS="${WAIT_SECONDS:-120}"
FORCE_CLI=0
ASSUME_YES=0
DRY_RUN=0

if [[ -t 1 && -z "${NO_COLOR:-}" ]]; then
  RED=$'\033[31m'; GREEN=$'\033[32m'; YELLOW=$'\033[33m'; BLUE=$'\033[34m'; RESET=$'\033[0m'
else
  RED=''; GREEN=''; YELLOW=''; BLUE=''; RESET=''
fi

info() { printf '%s==>%s %s\n' "$BLUE" "$RESET" "$*"; }
ok()   { printf '%s[ok]%s %s\n' "$GREEN" "$RESET" "$*"; }
warn() { printf '%s[aviso]%s %s\n' "$YELLOW" "$RESET" "$*" >&2; }
die()  { printf '%s[error]%s %s\n' "$RED" "$RESET" "$*" >&2; exit 1; }

usage() {
  cat <<'EOF'
deploy-frontend-vercel.sh — Disparo opcional del despliegue del frontend en Vercel.

Vercel despliega automáticamente al hacer push a la rama conectada, así que
este script NO es necesario para el flujo normal. Sirve para:
  1. Disparar un Deploy Hook de Vercel (sin instalar nada), o
  2. Desplegar con la CLI de Vercel si está instalada y autenticada.

Uso:
  scripts/deploy-frontend-vercel.sh [opciones]

Opciones:
  --hook URL        Deploy Hook de Vercel (o variable VERCEL_DEPLOY_HOOK_URL)
  --cli             Forzar el uso de la CLI de Vercel
  --dir DIR         Directorio del frontend (default: frontend)
  --url URL         URL pública a verificar tras el despliegue (opcional)
  --wait SEGUNDOS   Espera máxima de la verificación (default: 120)
  -y, --yes         No pedir confirmación para la CLI
  -n, --dry-run     Mostrar lo que haría sin ejecutarlo
  -h, --help        Mostrar esta ayuda

Variables de entorno:
  VERCEL_DEPLOY_HOOK_URL, VERCEL_PROD_URL, FRONTEND_DIR

Importante: VITE_API_URL debe estar definida en el proyecto de Vercel; si
falta, el build queda con apiUrl vacío (ver docs/DEPLOYMENT.md).
EOF
  exit 0
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --hook)      HOOK_URL="${2:?Falta el valor de --hook}"; shift 2 ;;
    --cli)       FORCE_CLI=1; shift ;;
    --dir)       FRONTEND_DIR="${2:?Falta el valor de --dir}"; shift 2 ;;
    --url)       VERIFY_URL="${2:?Falta el valor de --url}"; shift 2 ;;
    --wait)      WAIT_SECONDS="${2:?Falta el valor de --wait}"; shift 2 ;;
    -y|--yes)    ASSUME_YES=1; shift ;;
    -n|--dry-run) DRY_RUN=1; shift ;;
    -h|--help)   usage ;;
    *)           die "Opción desconocida: $1 (usa --help)" ;;
  esac
done

[[ "$WAIT_SECONDS" =~ ^[0-9]+$ ]] || die "--wait debe ser un número entero de segundos."

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(git -C "$SCRIPT_DIR" rev-parse --show-toplevel 2>/dev/null)" \
  || die "El script debe vivir dentro de un repositorio git."
cd "$REPO_ROOT"
[[ -d "$FRONTEND_DIR" ]] || die "No existe el directorio '$FRONTEND_DIR'."

warn "Recuerda: Vercel despliega solo al hacer push a la rama conectada."
warn "Verifica que VITE_API_URL esté definida en el proyecto de Vercel."

trigger_hook() {
  info "Disparando Deploy Hook de Vercel..."
  if (( DRY_RUN )); then
    printf '%s[dry-run]%s curl -fsS -X POST %s\n' "$YELLOW" "$RESET" "$HOOK_URL"
    return 0
  fi
  local code
  code="$(curl -sS -o /dev/null -w '%{http_code}' -X POST "$HOOK_URL")" \
    || die "No se pudo contactar el Deploy Hook."
  case "$code" in
    200|201|202) ok "Deploy Hook aceptado (HTTP $code)." ;;
    *) die "El Deploy Hook respondió HTTP $code." ;;
  esac
}

deploy_with_cli() {
  command -v vercel >/dev/null 2>&1 || die "La CLI de Vercel no está instalada (npm i -g vercel)."
  info "Desplegando con la CLI de Vercel en '$FRONTEND_DIR'..."
  local args=(--prod)
  (( ASSUME_YES )) && args+=(--yes)
  if (( DRY_RUN )); then
    printf '%s[dry-run]%s (cd %s && vercel %s)\n' \
      "$YELLOW" "$RESET" "$FRONTEND_DIR" "${args[*]}"
    return 0
  fi
  ( cd "$FRONTEND_DIR" && vercel "${args[@]}" )
  ok "Despliegue con la CLI completado."
}

verify_url() {
  [[ -n "$VERIFY_URL" ]] || { warn "Sin --url/VERCEL_PROD_URL; se omite la verificación."; return 0; }
  info "Verificando $VERIFY_URL (máx. ${WAIT_SECONDS}s)..."
  if (( DRY_RUN )); then
    printf '%s[dry-run]%s curl -s -o /dev/null -w %%{http_code} %s\n' "$YELLOW" "$RESET" "$VERIFY_URL"
    return 0
  fi
  local code="000" deadline=$(( SECONDS + WAIT_SECONDS ))
  while (( SECONDS < deadline )); do
    code="$(curl -s -o /dev/null -w '%{http_code}' --max-time 10 "$VERIFY_URL" 2>/dev/null || true)"
    [[ "$code" == "200" ]] && { ok "Frontend responde HTTP 200."; return 0; }
    printf '  ... HTTP %s; reintentando en 5s\n' "$code"
    sleep 5
  done
  die "El frontend no respondió 200 en ${WAIT_SECONDS}s (último código: $code)."
}

if [[ -n "$HOOK_URL" ]]; then
  trigger_hook
elif (( FORCE_CLI )); then
  deploy_with_cli
elif command -v vercel >/dev/null 2>&1; then
  deploy_with_cli
else
  info "No hay Deploy Hook ni CLI de Vercel. No se hace nada:"
  info "haz push a la rama conectada y Vercel desplegará automáticamente."
  exit 0
fi

verify_url
ok "Proceso de despliegue del frontend finalizado."
