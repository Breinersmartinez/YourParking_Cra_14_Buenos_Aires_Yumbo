# Contribuir a YourParking

Gracias por contribuir. Este documento describe el entorno, las ramas, las convenciones de commit y
la verificación mínima antes de abrir un pull request.

## Antes de empezar

- Java 17 y el Maven wrapper (`backend/mvnw`).
- Node.js 20 y npm.
- PostgreSQL 17, o Docker para levantar la base local.
- Lee el [índice de documentación](./docs/README.md) y, al menos, [00-arquitectura.md](./docs/specs/00-arquitectura.md).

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

### Entorno de prueba

Para probar o tomar capturas sin tocar la base de desarrollo ni `.env`. Usa Docker, `openssl`, `htpasswd` (paquete `apache2-utils`) y Google Chrome, con las dependencias del frontend ya instaladas y los puertos 8080 y 4200 libres.

```bash
scripts/entorno-prueba.sh levantar
node scripts/capturas.mjs
scripts/entorno-prueba.sh detener
```

`levantar` crea una base desechable, arranca la API y `ng serve`, y deja un `ADMIN` y un `OPERATOR` ficticios. La clave de los dos cambia en cada arranque y queda en el archivo que indica al terminar, fuera del repositorio. `detener` borra la base.

`capturas.mjs` toma cada pantalla a 360 px y en escritorio, y avisa si una se desborda, sigue cargando o escribe errores en la consola. Admite rutas (`/admin/tarifas`), `--operador` y `--claro`. Guarda en `~/yourparking-capturas`; `CAPTURAS_DIR` lo cambia.

## Ramas y flujo

| Rama | Para qué sirve | Cómo recibe cambios |
|------|----------------|---------------------|
| `main` | Producto liberado y documentos de las fases del ciclo de vida | Solo con un PR de release armado con `scripts/prepare-release.sh` |
| `develop` | Integración: aquí se juntan las funcionalidades terminadas | Solo con PR; nunca commit directo |
| `<tipo>/BSM_<NN>_<NOMBRE>` | Una funcionalidad, corrección o tarea | La desarrolla quien la abre |

### Nombre de la rama

Formato: `<tipo>/BSM_<NN>_<NOMBRE>`

- `<tipo>`: `feat`, `fix`, `refactor`, `docs`, `test`, `chore`, `ci`, `perf` o `build` (los mismos de los commits).
- `BSM`: iniciales del autor. `<NN>`: número consecutivo de dos dígitos que no se repite; es el siguiente al más alto que aparezca en `git branch -a` y en los PR.
- `<NOMBRE>`: en MAYÚSCULAS, sin tildes, palabras separadas con `_`, hasta 5 palabras.
- Ejemplos: `feat/BSM_03_CLIENTES_Y_MOTOS`, `fix/BSM_07_ATRASO_DIA_DE_PAGO`, `docs/BSM_01_SPEC_ARQUITECTURA`.
- Expresión para comprobarlo: `^(feat|fix|refactor|docs|test|chore|ci|perf|build)/BSM_[0-9]{2,3}(_[A-Z0-9]+)+$`.

### Reglas

1. Una rama es una funcionalidad o corrección y lleva un solo PR. Un incremento del plan (I0 a I10) se reparte en varias ramas, una por tarea.
2. Se crea desde `develop` actualizada: `git switch develop && git pull && git switch -c feat/BSM_03_CLIENTES_Y_MOTOS`.
3. Es corta: se fusiona en pocos días y con un cambio que se pueda revisar de una sola vez (referencia: menos de 400 líneas sin contar pruebas ni archivos generados).
4. Nada de commits directos en `main` ni en `develop`, y nada de `push --force` en ramas compartidas.
5. Se fusiona con squash: el título del PR queda como mensaje del commit y la rama se borra al fusionar.
6. El número `BSM_<NN>` identifica el trabajo en la rama, el título del PR y la nota de `docs/decisiones.md`.
7. Los cambios en `.github/workflows/` y en la protección de ramas se hacen en su propia rama (`ci/...`) y con aprobación.

### Release

`main` solo cambia con el PR de release que arma `scripts/prepare-release.sh`. El harness de IA (`AGENTS.md`, `CLAUDE.md`, `skills/` y `.claude/`) vive solo en las ramas de desarrollo; el código del producto y los documentos de las fases (`docs/`) sí pasan a `main`. Cada release lleva una etiqueta `vMAYOR.MENOR.PARCHE`.

## Commits

Conventional Commits: `tipo(alcance): resumen`.

- Tipos: `feat`, `fix`, `docs`, `test`, `refactor`, `perf`, `build`, `ci`, `chore`, `style`, `revert`.
- Alcances: `backend`, `frontend`, `db`, `docs`, `ci`, `docker`, `release`, `skills`.
- Un commit hace una sola cosa y deja el proyecto compilando. El cuerpo explica el porqué y cita el requisito o el caso que lo pide (RF, RNF o CD).
- Evita mensajes genéricos como "cambios" o "arreglos".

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
```

Si tu cambio toca el esquema, la API o la operación, actualiza la documentación correspondiente:

- Esquema: `db/` y [DICCIONARIO_DATOS.md](./docs/DICCIONARIO_DATOS.md).
- Modelo conceptual: [MODELO_DOMINIO.md](./docs/MODELO_DOMINIO.md).
- Endpoints: [API.md](./docs/API.md).
- Despliegue y variables: [DEPLOYMENT.md](./docs/DEPLOYMENT.md).

## Pull requests

- Base: `develop`. Un objetivo por PR, completando la plantilla (`.github/PULL_REQUEST_TEMPLATE.md`).
- Título: `tipo(alcance): resumen BSM-NN`. Lo valida `pr-hygiene`: el resumen admite solo letras sin tilde, números, espacios y guion (máximo 100 caracteres), por eso en el título va `BSM-03` con guion y no `BSM_03`. Ejemplo: `feat(backend): alta de clientes con motos BSM-03`.
- PR de Dependabot: van a `develop` y se titulan `chore(alcance): bump <dependencia> from … to …`, sin `BSM-NN`, porque no salen de un encargo. `pr-hygiene` admite ese resumen. Dependabot no propone saltos de versión mayor, porque cambiar el stack es un encargo aparte.
- Descripción: el contexto, el cambio, los requisitos y casos que cubre, y la evidencia de verificación (comandos y resultado).
- Antes de pedir la fusión: CI en verde y la revisión hecha en una sesión nueva contra el criterio escrito.
- No incluyas secretos, credenciales, archivos `.env` ni datos reales.
- Si agregas una regla de negocio, incluye su prueba y actualiza la documentación.

## Documentación

- El índice canónico es [docs/README.md](./docs/README.md).
- Nombres en MAYÚSCULAS y guiones bajos, en español. La excepción es `DEPLOYMENT.md`, que conserva su
  nombre histórico porque lo referencian los scripts de despliegue.
- Usa enlaces relativos y no enlaces a archivos que no existan en `main`.
- Los documentos obsoletos se mueven a `docs/legado/`.

## Licencia

Al contribuir, aceptas que tu aporte se distribuya bajo la [Apache License 2.0](./LICENSE).
