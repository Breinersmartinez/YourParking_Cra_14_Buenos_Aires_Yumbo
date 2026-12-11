#!/usr/bin/env bash
#
# prepare-release.sh — Arma la rama `release` con solo el core de la aplicación.
#
# El harness de IA (AGENTS.md, CLAUDE.md, skills/ y .claude/) vive solo en las
# ramas de desarrollo. `main` recibe el core de la app y los documentos de las
# fases del ciclo de vida (docs/), pero no el harness.
# Este script reconstruye `release` a partir de `main` con el árbol de la rama
# de desarrollo, elimina el harness y deja un commit listo para el PR a `main`.
#
# Uso:
#   scripts/prepare-release.sh [opciones]
#
# Opciones:
#   -s, --source RAMA      Rama de desarrollo (default: develop)
#   -b, --base RAMA        Rama base del release (default: main)
#   -r, --release RAMA     Rama de release a crear (default: release)
#       --fetch            Usar origin/<base> como base y actualizarlo antes
#       --push             Publicar la rama de release en origin al terminar
#
# La rama de release es desechable: se recrea desde --base en cada ejecución.
# Si ya existe en origin, --push la actualiza con --force-with-lease.
#   -n, --dry-run          Mostrar lo que haría sin cambiar de rama
#   -h, --help             Mostrar esta ayuda
#
# Variables de entorno equivalentes:
#   RELEASE_SOURCE, RELEASE_BASE, RELEASE_BRANCH, RELEASE_REMOTE
#
# Nota: el script exige un árbol de trabajo limpio (sin cambios ni archivos sin
# versionar) porque reconstruye el árbol completo de la rama de release.
#
set -euo pipefail

SOURCE="${RELEASE_SOURCE:-develop}"
BASE="${RELEASE_BASE:-main}"
RELEASE="${RELEASE_BRANCH:-release}"
REMOTE="${RELEASE_REMOTE:-origin}"

FETCH=0
PUSH=0
DRY_RUN=0

# Rutas que nunca deben llegar a main.
HARNESS_PATHS=(
  "AGENTS.md"
  "CLAUDE.md"
  "skills"
  ".claude"
)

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
prepare-release.sh — Arma la rama `release` con solo el core de la aplicación.

Uso:
  scripts/prepare-release.sh [opciones]

Opciones:
  -s, --source RAMA      Rama de desarrollo (default: develop)
  -b, --base RAMA        Rama base del release (default: main)
  -r, --release RAMA     Rama de release a crear (default: release)
      --fetch            Usar origin/<base> como base y actualizarlo antes
      --push             Publicar la rama de release en origin al terminar
  -n, --dry-run          Mostrar lo que haría sin cambiar de rama
  -h, --help             Mostrar esta ayuda

Variables de entorno equivalentes:
  RELEASE_SOURCE, RELEASE_BASE, RELEASE_BRANCH, RELEASE_REMOTE

Harness excluido del release:
  AGENTS.md, CLAUDE.md, skills/, .claude/
EOF
  exit 0
}

# ---------------------------------------------------------------- argumentos

while [[ $# -gt 0 ]]; do
  case "$1" in
    -s|--source)   SOURCE="${2:?Falta el valor de --source}"; shift 2 ;;
    -b|--base)     BASE="${2:?Falta el valor de --base}"; shift 2 ;;
    -r|--release)  RELEASE="${2:?Falta el valor de --release}"; shift 2 ;;
    --fetch)       FETCH=1; shift ;;
    --push)        PUSH=1; shift ;;
    -n|--dry-run)  DRY_RUN=1; shift ;;
    -h|--help)     usage ;;
    *)             die "Opción desconocida: $1 (usa --help)" ;;
  esac
done

# ---------------------------------------------------------------- contexto

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(git -C "$SCRIPT_DIR" rev-parse --show-toplevel 2>/dev/null)" \
  || die "El script debe vivir dentro de un repositorio git."
cd "$REPO_ROOT"

command -v git >/dev/null 2>&1 || die "Falta el comando 'git' en el PATH."

[[ "$SOURCE" != "$BASE" ]] || die "--source y --base no pueden ser la misma rama."
[[ "$RELEASE" != "$BASE" ]] || die "--release y --base no pueden ser la misma rama."

DIRTY="$(git status --porcelain)"
if [[ -n "$DIRTY" ]]; then
  printf '%s\n' "$DIRTY" >&2
  die "El árbol de trabajo no está limpio. Haz commit o guarda los cambios antes de preparar el release."
fi

if (( FETCH )); then
  info "Actualizando '$BASE' desde '$REMOTE'..."
  git fetch --no-tags "$REMOTE" "$BASE" \
    || die "No pude actualizar '$BASE' desde '$REMOTE'."
  BASE_REF="$REMOTE/$BASE"
else
  BASE_REF="$BASE"
fi

git rev-parse --verify --quiet "$SOURCE^{commit}" >/dev/null \
  || die "No existe la rama de desarrollo '$SOURCE'."
git rev-parse --verify --quiet "$BASE_REF^{commit}" >/dev/null \
  || die "No existe la rama base '$BASE_REF'."

# ---------------------------------------------------------------- preview

if (( DRY_RUN )); then
  info "Dry-run: no se cambia de rama."
  printf '  base:    %s (%s)\n' "$BASE_REF" "$(git rev-parse --short "$BASE_REF")"
  printf '  source:  %s (%s)\n' "$SOURCE" "$(git rev-parse --short "$SOURCE")"
  printf '  release: %s\n' "$RELEASE"
  printf '  harness excluido:\n'
  printf '    - %s\n' "${HARNESS_PATHS[@]}"
  exit 0
fi

# ---------------------------------------------------------------- release

info "Creando '$RELEASE' desde '$BASE_REF'..."
git switch -C "$RELEASE" "$BASE_REF"

info "Reconstruyendo el árbol desde '$SOURCE'..."
git rm -r -q -f --ignore-unmatch -- .
git checkout "$SOURCE" -- .

info "Eliminando el harness de IA..."
for path in "${HARNESS_PATHS[@]}"; do
  git rm -r -q -f --ignore-unmatch -- "$path" 2>/dev/null || true
done

REMAINING="$(git ls-files -- "${HARNESS_PATHS[@]}")"
if [[ -n "$REMAINING" ]]; then
  printf '%s\n' "$REMAINING" >&2
  die "Quedaron archivos de harness en '$RELEASE'; revisa HARNESS_PATHS."
fi

if git diff --cached --quiet && git diff --quiet; then
  ok "No hay diferencias con '$BASE_REF'; '$RELEASE' queda igual."
else
  git commit -q -m "chore(release): core de la aplicación desde $SOURCE (sin harness de IA)"
  ok "Commit creado: $(git rev-parse --short HEAD)"
fi

if (( PUSH )); then
  info "Publicando '$RELEASE' en '$REMOTE'..."
  git push --force-with-lease -u "$REMOTE" "$RELEASE"
  ok "Rama '$RELEASE' publicada."
fi

# ---------------------------------------------------------------- siguiente

cat <<EOF

Siguiente paso:
  scripts/prepare-release.sh --fetch --push
  gh pr create --base $BASE --head $RELEASE \\
    --title "chore(release): core de la aplicacion BSM-NN" \\
    --body "Release generado con scripts/prepare-release.sh; sin harness de IA."

--fetch y --push van en la misma llamada: así la release sale de $REMOTE/$BASE
actualizado y no del $BASE local. Cambia NN por el número de la tarea; el título
no lleva tildes ni comas (pr-hygiene.yml).

O, sin PR:
  git switch $BASE
  git merge --ff-only $RELEASE
EOF
