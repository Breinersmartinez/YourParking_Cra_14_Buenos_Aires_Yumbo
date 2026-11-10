# Contribuir a YourParking

Gracias por contribuir. Este documento describe el entorno, las ramas, las convenciones de commit y
la verificación mínima antes de abrir un pull request.

## Antes de empezar

- Java 17 y el Maven wrapper (`backend/mvnw`).
- Node.js 20 y npm.
- PostgreSQL 17, o Docker para levantar la base local.
- Lee el [índice de documentación](./docs/README.md) y, al menos, [ARQUITECTURA.md](./docs/ARQUITECTURA.md).

## Entorno local

La forma recomendada es el arranque en frío desde la raíz:

```bash
cp .env.example .env   # ajustar valores; nunca versionar .env
./run.sh up            # PostgreSQL + backend + frontend
./run.sh status
./run.sh stop
```

También puedes levantar cada pieza por separado:

```bash
cd backend && ./mvnw spring-boot:run
cd frontend && npm install && npm start
```

No versiones `.env`, `backend/.env` ni `data/`. No copies nombres, placas ni datos reales de
clientes a código, pruebas, issues o documentación; usa datos ficticios.

## Ramas y release

- Una rama por incremento, creada a partir de `develop` (o de la rama de desarrollo acordada).
- No hagas commit directo en `main` ni en `develop`.
- `main` recibe únicamente el core de la aplicación. El release se prepara con
  `scripts/prepare-release.sh`, que parte de `main`, copia el core de la rama de desarrollo y
  excluye el harness de IA.
- El harness de IA (`AGENTS.md`, `CLAUDE.md`, `skills/` y los documentos de especificación) vive solo
  en las ramas de desarrollo y no se publica en `main`.

## Commits

Usa Conventional Commits: `tipo(alcance): resumen`.

- Tipos: `feat`, `fix`, `docs`, `test`, `refactor`, `perf`, `build`, `ci`, `chore`.
- Alcances habituales: `backend`, `frontend`, `db`, `docs`, `ci`, `docker`, `metrics`, `release`.
- Un commit debe explicar el qué y el porqué; evita mensajes genéricos.

## Estilo y formato

El repositorio usa [`.editorconfig`](./.editorconfig) como fuente única de verdad para codificación,
saltos de línea, indentación y espacios finales. Configura tu editor para respetarlo y evita
reformatear archivos fuera del alcance de tu cambio.

- Java: 4 espacios y 120 columnas.
- TypeScript, HTML, CSS, JSON y YAML: 2 espacios.
- SQL: 4 espacios.
- Makefile: tabulaciones.
- Markdown: se conservan los espacios finales significativos.

## Verificación

Antes de abrir un PR, ejecuta y deja en verde:

```bash
cd backend && ./mvnw -B verify
cd frontend && npm run lint && npm run build
cd frontend && npm test -- --watch=false --browsers=ChromeHeadless
```

Si tu cambio toca el esquema, la API o la operación, actualiza la documentación correspondiente:

- Esquema: `db/` y [DICCIONARIO_DATOS.md](./docs/DICCIONARIO_DATOS.md).
- Modelo conceptual: [MODELO_DOMINIO.md](./docs/MODELO_DOMINIO.md).
- Endpoints: [API.md](./docs/API.md).
- Despliegue y variables: [DEPLOYMENT.md](./docs/DEPLOYMENT.md).

## Pull requests

- Un objetivo por PR, con título semántico y descripción del contexto, el cambio y la evidencia de
  verificación.
- Mantén el CI en verde y atiende los comentarios de revisión.
- No incluyas secretos, credenciales, archivos `.env` ni datos reales.
- Si agregas una regla de negocio, incluye su prueba y actualiza la documentación del core.

## Documentación

- El índice canónico es [docs/README.md](./docs/README.md).
- Nombres en MAYÚSCULAS y guiones bajos, en español. La excepción es `DEPLOYMENT.md`, que conserva su
  nombre histórico porque lo referencian los scripts de despliegue.
- Usa enlaces relativos y no enlaces a archivos que no existan en `main`.
- Los documentos obsoletos se mueven a `docs/legado/`.

## Licencia

Al contribuir, aceptas que tu aporte se distribuya bajo la [Apache License 2.0](./LICENSE).
