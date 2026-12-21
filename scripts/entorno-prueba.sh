#!/usr/bin/env bash
#
# Entorno de prueba local, aparte del de desarrollo: PostgreSQL desechable con db/roles.sql,
# la API en el 8080 y ng serve en el 4200. Las claves se generan en cada arranque, no se
# muestran y quedan fuera del repositorio. No usa .env, docker compose ni run.sh, y
# `detener` solo toca lo que `levantar` creó.
#
# Uso: scripts/entorno-prueba.sh levantar | detener
#
set -euo pipefail
umask 077

RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ESTADO="${XDG_RUNTIME_DIR:-/tmp}/yourparking-prueba"
CONTENEDOR=yp-prueba-db
BASE=parking_management
DUENO=parking

falla() { echo "error: $*" >&2; exit 1; }

# Junto al PID se anota cuándo arrancó: si el sistema reutiliza el número, el proceso ajeno no se toca.
inicio_de() { sed 's/.*) //' "/proc/$1/stat" 2>/dev/null | awk '{print $20}'; }
anotar() { echo "$2 $(inicio_de "$2")" >"$ESTADO/$1.pid"; }
vivo() {
  local pid inicio
  [[ -f "$ESTADO/$1.pid" ]] || return 1
  read -r pid inicio <"$ESTADO/$1.pid"
  [[ -n "$inicio" && "$(inicio_de "$pid")" == "$inicio" ]]
}

hay_contenedor() {
  [[ -n "$(docker ps -aq --filter "name=^${CONTENEDOR}\$" --filter label=yourparking.prueba)" ]]
}

sql() { docker exec -i "$CONTENEDOR" psql -q -U "$DUENO" -d "$BASE" -v ON_ERROR_STOP=1; }

detener_proceso() {
  local pid
  if vivo "$1"; then
    read -r pid _ <"$ESTADO/$1.pid"
    kill "$pid"
    for _ in $(seq 30); do
      vivo "$1" || break
      sleep 1
    done
    ! vivo "$1" || falla "$1 (PID $pid) sigue vivo; revísalo a mano."
    echo "$1 detenido (PID $pid)."
  fi
  rm -f "$ESTADO/$1.pid"
}

detener() {
  detener_proceso web
  detener_proceso api
  if hay_contenedor; then
    docker rm -f -v "$CONTENEDOR" >/dev/null
    echo "Base desechada (contenedor $CONTENEDOR)."
  fi
  rm -f "$ESTADO/claves.json"
}

esperar() {
  local nombre=$1 url=$2
  for _ in $(seq 120); do
    curl -fs -o /dev/null --max-time 5 "$url" && return 0
    vivo "$nombre" || break
    sleep 1
  done
  falla "$nombre no respondió en $url; ver $ESTADO/$nombre.log"
}

levantar() {
  local herramienta puerto puerto_db clave_migrador clave_app clave_ui hash

  for herramienta in docker java openssl htpasswd curl ss setsid; do
    command -v "$herramienta" >/dev/null || falla "falta $herramienta."
  done
  [[ -x "$RAIZ/frontend/node_modules/.bin/ng" ]] || falla "faltan las dependencias del frontend: (cd frontend && npm ci)"

  mkdir -p "$ESTADO"
  [[ -O "$ESTADO" ]] || falla "$ESTADO es de otro usuario."
  chmod 700 "$ESTADO"
  if vivo api || vivo web || hay_contenedor; then
    falla "ya hay un entorno de prueba; primero: scripts/entorno-prueba.sh detener"
  fi
  for puerto in 8080 4200; do
    [[ -z "$(ss -ltnH "sport = :$puerto")" ]] || falla "el puerto $puerto está ocupado (ss -ltnp 'sport = :$puerto' dice por quién)."
  done

  # La copia del jar evita que otra compilación lo cambie debajo de la API en marcha.
  echo "Compilando la API..."
  (cd "$RAIZ/backend" && ./mvnw -B -q clean package -DskipTests) >"$ESTADO/compilacion.log" 2>&1 ||
    falla "la API no compiló; ver $ESTADO/compilacion.log"
  cp "$RAIZ"/backend/target/*.jar "$ESTADO/api.jar"

  trap 'detener; echo "Los registros quedan en $ESTADO" >&2' EXIT

  echo "Creando la base..."
  POSTGRES_PASSWORD="$(openssl rand -hex 16)" docker run -d --name "$CONTENEDOR" --label yourparking.prueba \
    -e POSTGRES_PASSWORD -e POSTGRES_USER="$DUENO" -e POSTGRES_DB="$BASE" -p 127.0.0.1::5432 \
    --tmpfs /var/lib/postgresql -v "$RAIZ/db/roles.sql:/docker-entrypoint-initdb.d/01-roles.sql:ro" \
    postgres:18-alpine >/dev/null
  # Por TCP: el servidor temporal de la inicialización solo escucha en el socket.
  for _ in $(seq 60); do
    docker exec "$CONTENEDOR" pg_isready -q -h 127.0.0.1 && break
    sleep 1
  done
  if ! docker exec "$CONTENEDOR" pg_isready -q -h 127.0.0.1; then
    docker logs "$CONTENEDOR" >"$ESTADO/db.log" 2>&1
    falla "PostgreSQL no arrancó; ver $ESTADO/db.log"
  fi
  puerto_db="$(docker port "$CONTENEDOR" 5432/tcp | head -n 1)"
  puerto_db="${puerto_db##*:}"

  clave_migrador="$(openssl rand -hex 16)"
  clave_app="$(openssl rand -hex 16)"
  sql <<SQL
ALTER ROLE migrador PASSWORD '$clave_migrador';
ALTER ROLE app PASSWORD '$clave_app';
SQL

  echo "Arrancando la API..."
  (
    cd "$ESTADO"
    unset SPRING_PROFILES_ACTIVE
    URL_DB="jdbc:postgresql://127.0.0.1:$puerto_db/$BASE?sslmode=disable" \
      USER_NAME=app PASSWORD_DB="$clave_app" \
      USER_NAME_MIGRADOR=migrador PASSWORD_DB_MIGRADOR="$clave_migrador" \
      TOKEN_JWT="$(openssl rand -base64 32)" CORS_ORIGENES=http://localhost:4200 \
      SERVER_ADDRESS=127.0.0.1 PORT=8080 \
      exec setsid java -jar api.jar
  ) </dev/null >"$ESTADO/api.log" 2>&1 &
  anotar api $!
  esperar api http://localhost:8080/actuator/health

  # Las tablas ya existen: Flyway migró al arrancar. Personas ficticias, una por rol.
  clave_ui="$(openssl rand -hex 16)"
  hash="$(printf '%s' "$clave_ui" | htpasswd -niBC 10 x | cut -d: -f2)"
  sql <<SQL
SET search_path TO parqueadero;
INSERT INTO USUARIO (IDENTIFICACION, TIPO_IDENTIFICACION, NOMBRE, APELLIDO, CONTRASEÑA, CORREO, ROL, ACTIVO, FECHA_REGISTRO)
VALUES (900000001, 'CC', 'Marta', 'Ospina', '$hash', 'admin@parqueadero.test', 'ADMIN', true, now()),
       (900000002, 'CC', 'Julián', 'Cardona', '$hash', 'operador@parqueadero.test', 'OPERATOR', true, now());
SQL
  printf '{"clave":"%s","admin":"admin@parqueadero.test","operador":"operador@parqueadero.test"}\n' \
    "$clave_ui" >"$ESTADO/claves.json"

  echo "Arrancando el frontend..."
  (cd "$RAIZ/frontend" && NG_CLI_ANALYTICS=false exec setsid node_modules/.bin/ng serve --port 4200) \
    </dev/null >"$ESTADO/web.log" 2>&1 &
  anotar web $!
  esperar web http://localhost:4200/

  trap - EXIT
  echo "Listo: http://localhost:4200"
  echo "Entran admin@parqueadero.test y operador@parqueadero.test; la clave está en $ESTADO/claves.json"
}

case "${1:-}" in
  levantar) levantar ;;
  detener) detener ;;
  *) falla "uso: scripts/entorno-prueba.sh levantar | detener" ;;
esac
