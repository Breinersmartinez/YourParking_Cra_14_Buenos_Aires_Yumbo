# Plan del CI en verde

**Estado:** v0.2 · 2026-12-10 · ramas `ci/BSM_15_CI_EN_VERDE` (pasos 1 a 4, PR #106), `docs/BSM_15_VERIFICACION_CI` (pasos 5 y 6, PR #107), `release` (paso 7, PR #108), `docs/BSM_15_RELEASE_CI` (paso 8, PR #109) y `docs/BSM_15_VALIDACION_CI` (registro de la validación 2) · los ocho pasos hechos; la validación 2 dio «sirve». La v0.2 rehace el plan desde el paso 6, después de la validación 1 («no sirve»), con el criterio que cambió el dueño
**Depende de:** [`PLAN_DESARROLLO.md`](../PLAN_DESARROLLO.md) (sección 7, paso 3), `docs/decisiones.md` (BSM-07, hallazgos del paso 5; BSM-14, reservas del cierre) y [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) (RNF-09 y RNF-26).

Encargo: que dejen de fallar los cuatro workflows que fallan desde BSM-07 (CodeQL y Trivy, revisión de dependencias, etiquetado automático y CD — Imágenes Docker). Cada uno queda en verde o se apaga con su motivo escrito en `docs/decisiones.md`. Criterio de aceptación, como lo cambió el dueño después de la validación 1: en el push a `develop` después de fusionar el arreglo, y en el primer PR a `develop` después de la release que lleva el arreglo a `main`, ninguno de los cuatro sale en rojo, y cada uno que se apague tiene su motivo. El criterio de la v0.1 decía «en el siguiente PR a `develop`», y ese PR no podía salir en verde (segundo supuesto).

Se hace un paso por vez, con `ejecuta-plan`. La sesión propone los comandos `git` y `gh label create`, y el dueño los corre.

## Supuestos que este plan da por ciertos

- El repositorio sigue privado y sin GitHub Code Security, así que no hay code scanning ni revisión de dependencias.
- `pr-hygiene.yml` corre con `pull_request_target`, y GitHub corre ese evento en todo PR con el workflow de la rama por omisión (`main`), sea cual sea la base del PR. Es un cambio de GitHub del 2025-12-08. Como la acción de etiquetas no hace checkout, de `main` lee también `labeler.yml`. El arreglo rige desde la release que lo lleva a `main`. Hasta entonces, el etiquetado sale en rojo en todo PR, incluido el de la release.
  - Prueba: en el PR #107, con base `develop`, el trabajo del título recibió los alcances de `main` (con `metrics` y sin `skills`).
  - La v0.1 suponía que se leían de `develop`. Era falso, y lo encontró la validación 1.
- La revisión de dependencias solo corría en PR a `main`, así que el criterio no la ve en `develop`. Se comprueba con que `security.yml` ya no existe.
- El PR #105 se fusionó antes: `develop` está en `dd8400a` (comprobado al empezar el paso 3).
- `ci.yml` filtra por rutas (`backend/**`, `frontend/**` y el propio `ci.yml`), y este cambio no toca ninguna. El CI no corre en el PR, así que `./mvnw -B clean verify`, `npm run lint` y `npm run build` se corren en local.

## Pasos

- [x] 1. Leer la causa de cada falla y cuándo corre cada workflow.
  > Corridas del push de `701ba90` a `develop`: 48472485721 (CodeQL), 48472485731 (Security) y 48472485825 (Imágenes Docker). Del PR #105: 48685522989 (etiquetado).
  > - CodeQL y la subida del SARIF de Trivy: «Code scanning is not enabled for this repository». El repositorio es privado.
  > - Revisión de dependencias: solo corre en PR a `main`, con «Dependency review is not supported on this repository» (BSM-07).
  > - Etiquetado: «found unexpected type for label 'backend'». `labeler.yml` está en el formato de la v4 y la acción es la v5.
  > - Imágenes Docker: la imagen se publica, pero Trivy no puede leer el nombre porque lleva mayúsculas. `ghcr.io` solo aparece en `docker-image.yml`: nadie usa las imágenes.
- [x] 2. Acordar con el dueño qué se arregla y qué se apaga.
  > El dueño decidió el 2026-12-10:
  > - Se arregla el etiquetado, reescribiendo `labeler.yml`.
  > - Se apagan CodeQL, la revisión de dependencias, Imágenes Docker y Trivy, borrando `codeql.yml`, `docker-image.yml` y `security.yml` completo.
  > - Motivo de Trivy: ningún requisito pide escanear vulnerabilidades (RNF-26). Si se quiere después, entra primero como requisito.
  >
  > Pidió además los comandos `gh label create` (paso 3) y poner al día `README.md:121` (paso 4). Quitó el paso de probar Trivy en la rama, porque Trivy se apaga.
- [x] 3. Mostrar los cambios de `.github/` y los comandos `gh label create`, y escribirlos después del «apruebo».
  Comprobación:
  - `labeler.yml` carga como YAML, y cada etiqueta es una lista con `changed-files`.
  - Las rutas de un PR de ejemplo dan las etiquetas esperadas.
  - `grep -rnE "codeql|upload-sarif|dependency-review|trivy|ghcr" .github` no da nada.
  - `gh label list` muestra `backend`, `frontend`, `docs`, `ci`, `docker` y `database`.
  > Escrito el 2026-12-10, con el «apruebo» del dueño, sobre `dd8400a`.
  > - `git diff --stat` da 4 archivos, 22 líneas agregadas y 305 quitadas. `labeler.yml` pasa de 24 a 34 líneas, con las mismas rutas. Se borran `codeql.yml` (65), `docker-image.yml` (160) y `security.yml` (68), y `.github/workflows/` pasa de 8 archivos a 5.
  > - `labeler.yml` es igual byte a byte al aprobado. Carga como YAML, y sus 6 etiquetas tienen `changed-files`. Los 5 workflows que quedan cargan.
  > - Antes de escribir, en el espacio temporal, se simularon las etiquetas con las rutas de los PR #79, #82 y #103 a #105, con el `minimatch` de `frontend/node_modules`. Cada PR recibe las etiquetas de lo que cambió, y este PR recibiría `docs` y `ci`.
  > - El `grep` sobre `.github` no da nada (sale con 1). Ningún archivo de `.github`, `scripts` ni el `Makefile` nombra los workflows borrados.
  > - El dueño creó las etiquetas con `gh label create`, y `gh label list` muestra las 6 (`backend`, `frontend`, `docs`, `ci`, `docker` y `database`), cada una con su color y su descripción.
- [x] 4. Escribir la entrada BSM-15 en `decisiones.md`, con un párrafo de motivo por cada workflow apagado, y poner al día `DEPLOYMENT.md` (tabla de workflows, disparadores y checks recomendados), el paso 3 de `PLAN_DESARROLLO.md`, `README.md:121` y `SECURITY.md:31`.
  Comprobación:
  - Cada uno de los cuatro tiene su motivo en `decisiones.md`.
  - `git grep -nE "codeql|CodeQL|docker-image|security\.yml|Trivy|Dependency Review|GHCR"` fuera de `decisiones.md`, `docs/legado/` y las specs cerradas solo da lo que se justifica.
  > OJO: `SECURITY.md:31` («se analizan con CodeQL y Qodana») salió al buscar referencias al empezar el paso 3; el plan no lo tenía.
  > Propuesta: `backend/pom.xml:38` se queda como está. Explica por qué existen esas versiones sobrescritas, y eso sigue siendo cierto aunque Trivy ya no corra.
  >
  > Escrito el 2026-12-10: 5 archivos, 47 líneas agregadas y 17 quitadas.
  > - `decisiones.md`: entrada BSM-15 de 30 líneas, con un párrafo de motivo para cada uno de los cuatro (CodeQL, revisión de dependencias, Trivy e Imágenes Docker). Las decisiones que tomó la IA sin preguntar y los hallazgos que no se tocan van en la misma entrada.
  > - `DEPLOYMENT.md`: la tabla pierde los tres workflows y suma `harness-guard.yml` y `qodana_code_quality.yml`, que faltaban. Los disparadores pasan de 6 líneas a 5, ya sin imágenes, `tag v*` ni la corrida semanal. «Seguridad del pipeline» pierde la firma con cosign y dice que GitHub no permite protección de ramas en este plan.
  > - `README.md:121` y `SECURITY.md:31`: una línea cada uno. `PLAN_DESARROLLO.md`: pasa a v0.27, con el paso 3 en curso.
  > - El `git grep` deja 3 líneas, las tres justificadas: el comentario de `pom.xml:38`, la nota de apagados de `DEPLOYMENT.md:236` y el estado de `PLAN_DESARROLLO.md:153`. Las specs de BSM-07 y `pruebas-skills.md` son registros de tareas cerradas y no se tocan.
  > - El análisis no cambia de versión: ningún requisito es nuevo ni cambia. RNF-09 sigue igual, y Trivy nunca fue un requisito.
- [x] 5. Abrir el PR `ci(ci): ci en verde BSM-15` a `develop`, fusionarlo y revisar las corridas del push a `develop`.
  Comprobación:
  - Antes del commit, `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde, en local.
  - En el push, CodeQL, Security e Imágenes Docker no tienen corridas, ni en verde ni en rojo.
  - En el PR, el etiquetado sale en rojo con «found unexpected type for label 'backend'», como se espera.
  > Antes del commit, el 2026-12-10, con las mismas cifras de BSM-14 (anotadas en `decisiones.md`, BSM-15):
  > - `clean verify`: BUILD SUCCESS, con 1 prueba, 0 fallos, 0 `[WARNING]` y un jar de 65.792.255 bytes.
  > - `lint`: 0 errores y 12 avisos.
  > - `build`: 392,82 kB.
  >
  > `git status` muestra solo los 10 archivos de la tarea: 9 cambiados (73 líneas agregadas y 322 quitadas) más este plan.
  >
  > El PR #106 (`75547ae`) se fusionó en `develop` como `fbe3f6b` el 2026-12-11 a las 01:21 UTC. Las tres condiciones se cumplen:
  > - En el PR, el etiquetado (corrida 48689308734) sale en rojo. El registro dice «The configuration file … was not found locally, fetching via the api» y luego «found unexpected type for label 'backend'»: `pull_request_target` pide `labeler.yml` a la rama por omisión, `main`, que tiene el formato viejo (segundo supuesto). El título semántico y Qodana (48689308751) salen en verde, y el CI no corre.
  > - En el push de `fbe3f6b` solo corre Qodana (48689534403), y sale en verde. CodeQL, Security e Imágenes Docker no tienen corridas. En el push anterior (`dd8400a`) habían salido los tres en rojo: 48686321788, 48686321794 y 48686321654.
  > - `develop` queda con 5 workflows y con `labeler.yml` en el formato de la v5.
  >
  > El cierre del paso 5 y el paso 6 van en la rama `docs/BSM_15_VERIFICACION_CI`.
- [x] 6. Corregir el registro en la rama del PR #107 antes de fusionarlo. Se corrige:
  - en este plan, el criterio, el segundo supuesto, las notas del paso 5 y «Dónde se puede caer»;
  - en BSM-15 de `decisiones.md`, las líneas que dan la causa equivocada, y se agrega la validación 1;
  - en `DEPLOYMENT.md`, una línea sobre de dónde corre `pull_request_target`;
  - el paso 3 de `PLAN_DESARROLLO.md`.

  Comprobación:
  - `grep -nE "rama base|debe salir en verde y poner"` sobre este plan y BSM-15 no da nada.
  - El criterio nuevo está en el encabezado.
  - `DEPLOYMENT.md` dice desde qué rama corre `pull_request_target`.
  > Viene del paso 6 de la v0.1: abrir el siguiente PR a `develop` y validarlo en una sesión nueva. Se abrió el PR #107 (`258b295`), y la validación 1 dio «no sirve». En ese PR, el etiquetado salió en rojo con el mismo error, porque corre desde `main`. El dueño cambió el criterio y aprobó la ruta de la release (`decisiones.md`, BSM-15).
  >
  > Corregido el 2026-12-10, sobre `258b295`:
  > - En este plan: el criterio, el segundo supuesto (con la prueba de los alcances), las notas del paso 5 (`main` en lugar de «la rama base», y `dd8400a` como push anterior), los pasos 6 a 8 y «Dónde se puede caer», con dos filas nuevas para la release.
  > - En BSM-15: las tres líneas de «Después de fusionar el PR #106», y la validación 1, con su causa, su prueba, las decisiones del dueño y las rutas descartadas.
  > - En `DEPLOYMENT.md`, un párrafo sobre `pull_request_target`. `PLAN_DESARROLLO.md` pasa a la v0.28, con el paso 3 esperando la release.
  > - Comprobación: el `grep` solo encuentra la línea de esta comprobación, que cita el patrón. El criterio nuevo está en el encabezado, y `DEPLOYMENT.md:246` dice que `pull_request_target` corre desde `main`.
- [x] 7. Llevar `develop` a `main` con `scripts/prepare-release.sh --fetch --push`, en una sola llamada (BSM-09), abrir el PR de la release y, cuando el dueño lo fusione, revisar las corridas.
  Comprobación en el PR de la release:
  - El etiquetado sale en rojo, como se espera, porque todavía lee el `labeler.yml` de `main`.
  - `harness-guard` sale en verde.
  - No hay corridas de CodeQL, Security ni Imágenes Docker.

  Comprobación en el push a `main`:
  - No hay corridas de esos tres.
  - El CI y `CD — Heroku` salen en verde. La release despliega el backend por el cambio de `pom.xml` de BSM-14, y el dueño lo aprobó.
  > Bloqueado un rato: al empezar el paso, el PR #107 seguía abierto. Después, el `develop` local quedó atrás porque el `pull` corrió 41 s antes de la fusión (reflog), y el script arma la release con el `develop` local. La sesión hizo el `git pull --ff-only`, y `develop` quedó en `d999cea`, con el paso 6.
  >
  > El ensayo en seco (`--fetch -n`) tomó `origin/main` (`dd7a699`) como base y `develop` (`d999cea`) como fuente. Daba 26 archivos, 820 líneas agregadas y 488 quitadas, sin harness. Fuera de `docs/`, `backend/pom.xml` solo cambia la descripción y `db/roles.sql` una línea de comentario, y no hay migraciones.
  >
  > PR #108 (`ff1b4e5`), con el mismo diff y 0 archivos del harness. Las tres condiciones se cumplen:
  > - El etiquetado (48693776261) sale en rojo con «found unexpected type for label 'backend'», porque lee el `labeler.yml` de `main`.
  > - `harness-guard` (48693775723), el CI (48693775798), el título y Qodana salen en verde.
  > - No hay corridas de CodeQL, Security ni Imágenes Docker.
  >
  > Se fusionó como `c1e7028` el 2026-12-11 a las 02:04:38 UTC. En ese push:
  > - el CI (48695273796) y Qodana (48695273731) salen en verde;
  > - `CD — Heroku` (48695514141) sale en verde: «Desplegado c1e7028 como v20: health 200 a los 6 s y dyno up a los 6 s»;
  > - CodeQL, Security e Imágenes Docker no tienen corridas.
  >
  > Lo que pasó al cambiar `main`:
  > - Dependabot rebasó sus PR, y en ellos el etiquetado salió en verde por primera vez. El #53, que toca cuatro workflows, recibió `ci`.
  > - Esos PR fallan en el título semántico («Unknown scope "deps"»), un problema anterior que no es de los cuatro.
  > - Dependabot cerró solo los PR #59, #57 y #48, de acciones que solo usaba `docker-image.yml`.
- [x] 8. Abrir el primer PR a `develop` después de la release y validarlo contra el criterio, en una sesión nueva, con `valida-resultado`.
  Comprobación:
  - El etiquetado sale en verde y pone las etiquetas que corresponden a las rutas del PR.
  - Ninguno de los cuatro sale en rojo en ese PR ni en el push del paso 5.
  - Cada uno de los apagados tiene su motivo.
  > Este PR es el de la rama `docs/BSM_15_RELEASE_CI`, que lleva las notas del paso 7. Con el `labeler.yml` de `main`, la simulación le da `docs`.
  >
  > PR #109 (`851eeda`). «PR — Higiene» (48698667771) y Qodana (48698667991) salen en verde:
  > - El etiquetado no da errores en el registro, y `github-actions[bot]` puso `docs`, la única etiqueta que corresponde.
  > - El título corrió con los alcances del `main` nuevo (con `skills` y sin `metrics`).
  > - No hay corridas de CodeQL, Security ni Imágenes Docker.
  >
  > La validación 2 (2026-12-10, sesión nueva, `valida-resultado`) dio **«sirve»**: las nueve condiciones del criterio se cumplen (`decisiones.md`, BSM-15). El primer lunes sin los tres workflows en `main` es el 2026-12-14, y se mira ese día en Actions.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|---|---|---|
| 3 y 8 | El etiquetado no se puede probar antes de la release, porque corre desde `main` | Un error en el formato nuevo aparece recién en el PR del paso 8. Se arregla con otro PR y otra release |
| 5 a 7 | Los lunes, `schedule` corre CodeQL y Security con los archivos de `main` | Corridas en rojo con el evento `schedule` en `main` hasta la release del paso 7. No entran en el criterio, pero se ven en Actions |
| 5 a 7 | Un push a `main` antes de la release vuelve a correr Imágenes Docker con el archivo viejo | Una corrida en rojo de «CD — Imágenes Docker» en `main`. Termina con la release del paso 7 |
| 7 | El PR de la release trae el harness | `harness-guard` en rojo. Se rehace la rama `release` con el script |
| 7 | El CI de `main` falla, o la release nueva de Heroku no responde | `CD — Heroku` en rojo, y el workflow vuelve a la release anterior (BSM-07). Se para y se mira antes del paso 8 |
