# Plan del despliegue continuo del backend a Heroku

**Estado:** v0.1 · 2026-12-04 · plan de [`00-cd-heroku.md`](./00-cd-heroku.md) v0.5 (validación 4: «sirve con reservas») · rama `ci/BSM_07_CD_HEROKU` · los siete pasos hechos (2026-12-09)
**Depende de:** [`00-cd-heroku.md`](./00-cd-heroku.md) v0.5, `docs/decisiones.md` (BSM-07: dueño(1) a dueño(8), propuestas (a) a (h) y validaciones 1 a 4), [`DEPLOYMENT.md`](../DEPLOYMENT.md), [`00-esquemas-bd.md`](./00-esquemas-bd.md) v0.4 y [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.31 (RNF-05, RNF-06 y RNF-26).

Se hace un paso por sesión, con `ejecuta-plan`. Los pasos que cambian el repo terminan con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde. Después, la sesión propone el commit y el dueño lo corre. Si un paso choca con algo que la spec no dice, la sesión se detiene y pregunta (AGENTS.md).

El workflow solo corre desde `main`, porque `workflow_run` lee la rama por omisión, y `main` solo cambia con el PR de release que arma `scripts/prepare-release.sh`. Por eso los pasos 1 a 4 se hacen en el repo, y los pasos 5 y 6 esperan releases que fusiona el dueño. La IA no se conecta a Heroku, Neon ni Vercel. Lee con `gh` el registro de GitHub Actions y los nombres de secretos y entornos, nunca sus valores. Lo que pasa en Heroku lo mira y lo cuenta el dueño.

## Supuestos que este plan da por ciertos

- `main` (`8bd38bb`) y `develop` (`dc142ef`) no difieren en `backend/`, `frontend/` ni `.github/`. La release que lleva el workflow a `main` no corre `ci.yml` y no despliega nada. El primer despliegue es la release del ensayo (paso 6).
- La Neon de producción solo tiene datos de prueba, y nadie usa la API hasta el piloto (I6): el cuaderno sigue (RNF-05, D42(4)). El dueño lo confirma antes del paso 6.
- Con la historia completa, `git subtree split --prefix backend origin/main` da `58d483b`, el mismo commit de la referencia local `heroku/main` (medido al planear). La subida del workflow es fast-forward.
- La referencia de la Platform API (leída el 2026-12-04) dice, en su texto literal, que el dyno trae `state` (`crashed`, `down`, `idle`, `starting` o `up`), `release:id` y `release:version`, y que la release trae `current` y `status`. El rollback es `POST /apps/{app}/releases` con el `id` (UUID) de la release. El buildpack de Java arranca Spring Boot con `java -Dserver.port=$PORT -jar target/<app>.jar` si no hay `Procfile`, y una línea `web:` de un `Procfile` lo reemplaza.
- `jq` y `curl` vienen en `ubuntu-latest`. El workflow no instala nada, ni siquiera la CLI de Heroku.
- `workflow_run` corre con `GITHUB_REF` en la rama por omisión, así que la regla «solo `main`» del entorno `produccion` lo deja pasar. La primera corrida lo confirma (ver «Dónde se puede caer»).

## Línea base (2026-12-04, commit `dc142ef`, medida al escribir el plan)

| Comando o lectura | Resultado |
|---|---|
| `./mvnw -B clean verify` | BUILD SUCCESS; 1 prueba (`contextLoads`), 0 fallos; 0 líneas `[WARNING]`; jar de 65.792.242 bytes |
| `npm run lint` | 0 errores y 12 avisos |
| `npm run build` | sin errores; inicial 392,82 kB; sin aviso de presupuesto |
| `grep` de CA8 | 42 líneas: `deploy-stack.yml` (27), `deploy.yml` (7), `DEPLOYMENT.md` (4), `AGENTS.md`, `PLANIFICACION.md`, `PLAN_DESARROLLO.md` y el script (1 cada uno) |
| Secretos y entornos de GitHub (solo nombres) | Ningún secreto en el repositorio ni en los entornos. Entornos: `dev`, `Preview`, `Production`, `yourparking-buenos-aires` y `yourparking-cra14-buenos-aires`. No existen `staging` ni `prod` |

Son las cifras con que cerró BSM-06 (paso 7).

## Cómo trabaja el workflow

Es lo que escribe el paso 3, en `.github/workflows/deploy-heroku.yml`, con `name: CD — Heroku`. El nombre no lo encuentra el `grep` de CA8 (`[^-]heroku\.yml`).

1. **Disparo (4.1).** `workflow_run` de `CI — Build & Test`, con `types: [completed]`. El job corre solo si `conclusion == 'success'`, `event == 'push'`, `head_branch == 'main'` y `head_repository.full_name == github.repository`: compara el evento y no solo la rama (validación 1). Lleva `concurrency` con `group: despliegue-heroku` y `cancel-in-progress: false` (b), `permissions: contents: read`, `environment: produccion` (d) y `timeout-minutes: 15`.
2. **Checkout.** Del `head_sha`, con `fetch-depth: 0` (validación 2) y `persist-credentials: false`, con la misma acción y el mismo SHA que `ci.yml`.
3. **Anota la release en servicio (4.3).** `GET /apps/{app}/releases` con `Range: version ..; order=desc, max=10`, y se queda con la que trae `current: true`. Guarda su `id` y su `version`. Si no puede anotarla, termina en rojo antes de subir.
4. **Sube (4.2).** `git subtree split --prefix backend <head_sha>` y `git push` de ese commit a `main` del git de la app. El token entra por `GIT_ASKPASS`, nunca en la URL ni en la línea de comandos (CA6). Clasifica por el resultado del `git push`, no por si apareció una release (validación 3):
   - Sale con 0 y `Everything up-to-date`: verde, «sin release nueva» (caso borde 1).
   - Sale con 0 en cualquier otro caso: hay release nueva. Anota T0, el momento en que vuelve el push (Heroku ya compiló), y sigue en 5.
   - `[remote rejected]` o fallo de autenticación: rojo sin rollback, «falla la compilación o el token» (caso borde 2).
   - `[rejected]` (`non-fast-forward` o `fetch first`): trae el `main` de Heroku. Si el commit ya está en esa historia (un CI viejo que se vuelve a correr), verde: «Heroku ya tiene este commit o uno más nuevo» (respuesta 4). Si no, rojo sin forzar (c).
5. **Comprueba la release nueva vN, en 240 s desde T0 (e).** Primero health 200 en `/actuator/health`, que despierta un Eco dormido. Después, todos los dynos `web` `up` con `release.version` = N. Al final, health 200 otra vez, porque el primer 200 pudo venir de la release anterior (validación 2). En verde, el registro dice el commit, vN y los segundos desde T0 hasta el primer 200 y hasta `up` (CA4, y la medida del arranque de la validación 1).
6. **Si no pasa, hace rollback (f).** `POST /apps/{app}/releases` con el `id` anotado. La restaurada sale como vR. Durante 240 s más, espera health 200 y el dyno `up` en vR. Termina en rojo, sin segundo intento, con «falló vN; volvió vA como vR; respondió: sí» o «no» (4.3, validación 3).

La URL de health sale del `web_url` de `GET /apps/{app}` más `/actuator/health`, como en el script. El nombre de la app va como variable del workflow: no es un secreto y ya está en `DEPLOYMENT.md`. Las peticiones llevan `Accept: application/vnd.heroku+json; version=3` y `Authorization: Bearer` con el token.

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo | Aprobación del dueño |
|---|------|-------------|---------------------------|----------------------|
| 1 | Medir el punto de partida sin cambiar nada: los tres comandos, el `grep` de CA8, los nombres de secretos y entornos con `gh` (`gh secret list`, `gh api repos/{owner}/{repo}/environments`), `git diff --stat origin/main origin/develop -- backend frontend .github`, y `git subtree split --prefix backend origin/main` contra `heroku/main` | Las cifras y el inventario en `docs/decisiones.md` | Las cifras de la línea base, o la diferencia explicada; el `grep` da las mismas 42 líneas; el split es igual a `heroku/main` o lo tiene como ancestro; `git status --short` vacío. Si `develop` ya cambió `backend/` o `frontend/` respecto de `main`, la release A sí corre el CI y despliega: se anota, y el paso 5 la comprueba como CA4 | Ninguna |
| 2 | Probar CA7 en un PostgreSQL 18 desechable (contenedor `yp-ca7` en el puerto 5435, no la base del compose), con claves de prueba generadas en el espacio temporal de la sesión y sin leer `.env`: `db/roles.sql`; arranque 1 con el jar de `develop` (aplica `V1`); arranque 2 con una copia de `backend/` en el espacio temporal que agrega `V2__ca7_columna_nula.sql` (`ALTER TABLE parqueadero.TARIFA ADD COLUMN NOTA_CA7 varchar(100);`); arranque 3 otra vez con el jar de `develop`. Después, en la copia: `V2` fuera y `V3` nueva | El informe de CA7 en `docs/decisiones.md`; ningún archivo del repo cambia | Arranque 3: `/actuator/health` da 200, Flyway no da error de validación y Hibernate tampoco (`validate`); `flyway_schema_history` tiene 2 filas con `success`. Con `V2` fuera y `V3` nueva, el arranque falla con «applied migration not resolved locally» (lo de la validación 4, ahora en PostgreSQL). Se borran el contenedor y la copia; `git status --short` vacío. Si el arranque 3 falla, el plan se detiene: 4.4 no protege el rollback y se vuelve a especificar | Una: cambiar el esquema de una base local desechable |
| 3 | Escribir `.github/workflows/deploy-heroku.yml` como dice «Cómo trabaja el workflow», mostrando el contenido antes de escribirlo | El workflow | `python3 -c 'import yaml…'` lo lee sin error; `grep` encuentra las cuatro condiciones del disparo, `cancel-in-progress: false`, `environment: produccion`, `fetch-depth: 0` y `contents: read`; `secrets.HEROKU_API_KEY` aparece solo en este archivo y solo en un `env:`; ningún `${{ secrets` dentro de un `run:`; el SHA de `actions/checkout` es el de `ci.yml`; `bash -n` de cada bloque `run:`. Prueba local de la subida (bloque copiado al espacio temporal, contra un repo desnudo hecho desde `heroku/main`), con los cinco casos: descendiente (release nueva), el mismo commit (verde «sin release nueva»), un ancestro (verde «ya tiene uno más nuevo»), historia distinta (rojo sin forzar) y un `pre-receive` que rechaza (rojo «falla la compilación»). Los tres comandos en verde | Una: tocar `.github/workflows/` (AGENTS.md; CONTRIBUTING, regla 7) |
| 4 | Borrar y reescribir lo de 4.5: `git rm` de `deploy.yml`, `deploy-stack.yml`, `docker-compose.prod.yml` y `heroku.yml`; la frase de las líneas 7 y 8 del script (g); `DEPLOYMENT.md` según «Qué entra en DEPLOYMENT.md»; `AGENTS.md`, la plantilla del PR, `PLANIFICACION.md`:87 y `PLAN_DESARROLLO.md`:125 con los «Textos propuestos». Al terminar, la sesión propone el PR a `develop` con los pasos 3 y 4 | Los archivos borrados y los documentos al día | El `grep` de CA8 no da nada; `git grep -n 'heroku\.yml' -- ':!docs/specs' ':!docs/decisiones.md'` tampoco (como leyó la validación 4); `AGENTS.md` dice `Spring Boot 3.5.15` y tiene 61 líneas; el `git diff` del script solo cambia comentarios y `bash -n` pasa; cada punto de «Qué entra en DEPLOYMENT.md» se encuentra con `grep`; ningún correo en `DEPLOYMENT.md`. Los tres comandos en verde | Una para borrar los cuatro archivos y otra para los textos de `AGENTS.md` y la plantilla, que se muestran antes de escribirlos; `git push` |
| 5 | Activar sin desplegar: con el PR fusionado en `develop`, el dueño hace lo de «Pasos del dueño fuera del repo» y fusiona la release A (`prepare-release.sh`) en `main` | El workflow en `main`, el entorno `produccion` con su secreto y la integración desconectada | Con `gh`, solo nombres: `produccion` existe, con la regla de ramas `main` y sin revisores; `gh secret list --env produccion` da `HEROKU_API_KEY`; `gh secret list` del repositorio no da nada; los entornos son `Preview`, `Production` y `produccion`. Después del push de la release A, `gh api repos/{owner}/{repo}/deployments` no trae ningún despliegue al entorno de la integración con fecha posterior y ese entorno no reaparece (CA8, segunda mitad). Si `ci.yml` no corrió, `deploy-heroku` tampoco | Lo hace el dueño, incluido el PR de release |
| 6 | **Ensayar CA5 y hacer el primer despliegue sano** (respuesta 1). 6a: un PR a `develop` (rama `ci/BSM_07_ENSAYO_CA5`) agrega `backend/Procfile` con `web: java -jar target/ensayo-ca5-no-existe.jar`, y la release B lo lleva a `main`. 6b: otro PR (rama `ci/BSM_07_FIN_ENSAYO_CA5`) borra el `Procfile`, y la release C lo lleva a `main`. 6c: el dueño vuelve a correr el CI del commit de C. 6d: el dueño vuelve a correr el CI del commit de B | Los registros de las cuatro corridas y el informe del dueño sobre las releases de Heroku | 6a (CA5): rojo con «falló vN; volvió vA como vR; respondió: sí», en 10 minutos o menos desde que vuelve el push hasta que termina la corrida, según las horas del registro. 6b (CA4): verde, con el commit, la release y los segundos hasta el 200 y hasta `up`. 6c: verde «sin release nueva»; si no aparece una corrida de `deploy-heroku`, volver a correr un CI no emite `workflow_run`: se anota, y el caso sin cambios se mira en la primera release solo de frontend. 6d: verde «ya tiene uno más nuevo», sin release. En 6a y 6b, si pasan más de 90 s desde T0 hasta `up` (en la restaurada o en C), el plan se detiene y se vuelve a especificar (validación 1). El dueño confirma en Heroku la lista vN, vR y la release de C, y no ve ninguna después de 6c y 6d | Que la base solo tiene datos de prueba; cada PR, cada release y cada push; borrar el `Procfile`; cada CI que se vuelve a correr, porque dispara el despliegue |
| 7 | Comprobar CA3 a CA9 uno por uno y las reservas de «Qué cubre cada reserva», y proponer el PR del informe a `develop` | El informe en `docs/decisiones.md` y en el «Avance» de este plan | CA3: `gh run list --workflow deploy-heroku.yml` muestra `skipped` en todas las corridas de un CI de PR o de `develop`, y el `if` pide las cuatro condiciones (un CI en rojo o cancelado en `main` cae en la misma condición). CA4: 6b. CA5: 6a. CA6: lo del paso 5, `***` en el bloque `env` del registro y `gh run view --log \| grep -c 'HRKU-'` en 0. CA7: el paso 2. CA8: los pasos 4 y 5. CA9: cada punto de 4.5 (archivos, documentos, pasos del dueño y `DEPLOYMENT.md`) y los tres comandos en verde | `git push` |

## Avance

- [x] 1. Medir el punto de partida sin cambiar nada
  > 2026-12-08, sobre `ba05a9b` (`develop` con el plan, PR #77). Igual a la línea base: `clean verify` con 1 prueba, 0 `[WARNING]` y un jar de 65.792.242 bytes; `lint` con 0 errores y 12 avisos; `build` con 392,82 kB, sin aviso. El `grep` de CA8 da las mismas 42 líneas. En GitHub sigue sin haber secretos, y los entornos son los mismos cinco. `main` y `develop` no difieren en `backend/`, `frontend/` ni `.github/`. El split de `origin/main` da `58d483b`, igual a `heroku/main`. `git status --short` vacío.
  > OJO para los pasos 3 y 6: el split de `origin/develop` da otro commit (`53a0ad9`), aunque `backend/` sea idéntico. El split depende de la historia de la rama, no solo del árbol. Solo coincide con Heroku el de `main`, así que el workflow nunca debe subir un commit de otra rama (lo asegura la condición `head_branch == 'main'`). La prueba local del paso 3 se arma desde `heroku/main` y commits de `main`.
- [x] 2. Probar CA7 en un PostgreSQL 18 desechable
  > 2026-12-08, sobre `119b4cc`, con el jar de `develop` del paso 1 y `postgres:18-alpine` (18.7) en `yp-ca7`:5435. CA7 se cumple. La versión de `develop` arranca sobre la base con `V2` (`NOTA_CA7 varchar(100)` con nulo): health 200, Flyway solo avisa (`has a version (2) that is newer than the latest available migration`) y Hibernate valida. `flyway_schema_history` queda con 2 filas en `true`. Con `V2` borrada y `V3` nueva, la API no arranca: «Detected applied migration not resolved locally: 2», y `V3` no se aplica. Es lo de la validación 4, ahora en PostgreSQL. Se borró el contenedor, y `git status --short` quedó vacío.
  > La primera prueba de `V3` salió mal porque compilé la copia sin `clean`: `V2` seguía en `target/classes`, Flyway validó 3 migraciones y aplicó `V3`. Se repitió desde una base nueva con `clean package`. Toda prueba con migraciones borradas compila con `clean`.
  > OJO para el paso 6: en este equipo, cargado (carga 8 con 4 núcleos y el stack del compose arriba), Spring tardó 54 a 91 s en dar health. Un Eco es más lento que este equipo, así que el umbral de 90 s hasta `up` puede no cumplirse. Lo dirá la medida de 6a; si pasa de 90 s, el plan se detiene, como ya dice. Flyway 11.7.2 avisa también que PostgreSQL 18.7 es más nuevo de lo que soporta. No falla, y no entra aquí.
- [x] 3. Escribir el workflow
  > 2026-12-08, sobre `1dbfe3d`, con el contenido aprobado por el dueño. `.github/workflows/deploy-heroku.yml` (`CD — Heroku`), con cinco tramos: checkout, anotar, subir, comprobar y volver. Lee bien como YAML; el `if` pide las cuatro condiciones; trae `cancel-in-progress: false`, `environment: produccion`, `fetch-depth: 0` y `contents: read`; `HEROKU_API_KEY` solo aparece en este archivo y en bloques `env:`, sin `${{` dentro de un `run:`; el `actions/checkout` es el SHA de `ci.yml`; `bash -n` pasa en los cuatro bloques.
  > Prueba local de la subida, contra un repo desnudo que empieza en `58d483b`, como Heroku. El mismo commit da «sin release nueva»; un descendiente, release nueva; un ancestro, «ya tiene uno más nuevo»; el split de `develop`, rojo sin forzar («historia distinta»); un `pre-receive` que rechaza, rojo sin rollback. En los tres últimos, el `main` del repo desnudo no se movió. El archivo de `GIT_ASKPASS` guarda el nombre de la variable, no el valor.
  > Los tres comandos, en verde e iguales a la línea base: 1 prueba, 0 `[WARNING]`, jar de 65.792.242 bytes; 12 avisos de lint; 392,82 kB.
  > Cambio respecto del plan: `timeout-minutes` es 20 y no 15, porque una compilación de varios minutos en Heroku, más 240 s de comprobación y 240 s de la restaurada, podía cortar la corrida a mitad del rollback. OJO para el paso 6: lo que no se probó en local (la autenticación con el token, `Range` en la lista de releases, el texto real del rechazo de Heroku y el `POST` del rollback) lo prueba 6a.
- [x] 4. Borrar y reescribir lo de 4.5
  > 2026-12-08, sobre `833e81c`. Se borraron `deploy.yml`, `deploy-stack.yml`, `docker-compose.prod.yml` y `heroku.yml` (242 líneas). El script pierde la frase sobre `heroku.yml` (2 líneas por 1, solo comentario; `bash -n` pasa). `PLANIFICACION.md`:87 y `PLAN_DESARROLLO.md`:125 llevan los textos del plan. `AGENTS.md` (Spring Boot 3.5.15, la línea del despliegue y la regla de 4.4 después de «Acceso a datos») y la plantilla del PR (Base de datos, y Riesgos y cómo deshacerlo) llevan los textos que el dueño aprobó. `AGENTS.md` pasa de 60 a 61 líneas. `DEPLOYMENT.md`: 85 líneas agregadas y 52 quitadas en los seis archivos de texto, casi todas aquí.
  > El `grep` de CA8 da 0 líneas (antes, 42). Los 26 puntos de «Qué entra en DEPLOYMENT.md» se encuentran con `grep`: lo que sale da 0 y lo que entra, 1 o más; no queda ningún correo. Los tres comandos, iguales a la línea base: 1 prueba, 0 `[WARNING]`, jar de 65.792.242 bytes; 12 avisos; 392,82 kB.
  > La búsqueda `git grep -n 'heroku\.yml'` del plan, al pie de la letra, encuentra cuatro líneas de `DEPLOYMENT.md` que nombran `deploy-heroku.yml`. Con el patrón de CA8 (`(^|[^-])heroku\.yml`), da 0: ningún documento vigente nombra el archivo borrado.
  > Al reescribir la sección de Heroku, los bloques de comandos quedaron sin comentarios `#`, que en zsh se pegan como comandos. Las explicaciones pasaron al texto.
- [x] 5. Activar sin desplegar
  > 2026-12-08. El PR #79 se fusionó en `develop` (`dfb36c1`) solo con el workflow y los cuatro archivos borrados. Los textos del paso 4 y las notas de los pasos 3 y 4 quedaron fuera del commit, así que van en otro PR desde `ci/BSM_07_DOCS_CD_HEROKU`, antes de la release A. Sin él, `main` recibiría el `DEPLOYMENT.md` del despliegue por SSH.
  > Hecho por el dueño: los entornos son `Preview` y `Production` (`gh api …/environments`), y `gh secret list` del repositorio no da nada. Falta confirmar la integración desconectada, el token y `produccion`.
  > 2026-12-09. Con `gh`, solo nombres: `produccion` tiene la regla `main` (branch), ningún revisor y el secreto `HEROKU_API_KEY`; el repositorio no tiene secretos. El dueño creó el token con vencimiento de un año y mostró que la integración de Heroku está desconectada (Deploy dice «Connect to GitHub», sin «Automatic deploys»). El PR #80 llevó los documentos a `develop` (CA8 en 0 sobre `origin/develop`). La release A es el PR #81, fusionado en `main` como `eb1a95e`: `deploy-heroku.yml` está en `main`, y `deploy.yml` y `deploy-stack.yml` ya no.
  > CA8, segunda mitad: después del push a `main`, los únicos despliegues son de Vercel (`Production`, `eb1a95e`), y el entorno de la integración no reapareció. El CI no corrió en `main`, porque la release no cambia `backend/` ni `frontend/`, así que `CD — Heroku` no tiene corridas: lo esperado.
  > OJO: los checks que fallan en la release (CodeQL, Trivy, revisión de dependencias, etiquetado) y «CD — Imágenes Docker» en `main` ya fallaban antes de BSM-07 y no son obligatorios. Son configuración del repositorio, fuera de esta spec (ver la bitácora).
- [x] 6. Ensayar CA5 y hacer el primer despliegue sano
  > 2026-12-09. La release B (PR #83, `fc2c0b1`) llevó el `Procfile` roto. Su primer despliegue (corrida 48206395970) anotó v16, lo que prueba que el token sirve para la API y que `Range` se acepta, pero el push falló con «Authentication failed»: con el usuario vacío, git no manda credenciales. Heroku no cambió. Se arregló con el usuario `heroku` en `GIT_ASKPASS` (PR #84, release #85, `main` en `f20aa67`).
  > 6a (CA5) se cumple: se volvió a correr el CI 48206139853 de `fc2c0b1` (despliegue 48209740811). Push de 38 s, v17 sin health 200 en 241 s, rollback a v18 (copia de v16) con health 200 y dyno `up` en 16 s, y rojo «Falló v17; volvió v16 como v18; respondió: sí». Pasaron 4 min 17 s desde que volvió el push hasta el final. La API estuvo caída unos 4 min 23 s (02:02:48 a 02:07:11 UTC, según `heroku logs`), con el permiso del dueño.
  > 6b (CA4) se cumple: el PR #87 y la release #88 llevaron `main` a `dd7a699`. Su CI (48211849326) salió en verde, y el despliegue (48212081297) corrió solo: «Desplegado dd7a699… como v19: health 200 a los 6 s y dyno up a los 6 s». Del CI en verde al final pasó 1 min 2 s. Según `heroku logs`, v19 pasó de `starting` a `up` en 12,7 s, con Spring en 6,6 s.
  > 6c y 6d se cumplen: el CI de `dd7a699` vuelto a correr da verde «Sin release nueva» (48213143314); el de `fc2c0b1` da verde «Heroku ya tiene este commit o uno más nuevo» (48213418655, con `[rejected] … (fetch first)`). Volver a correr un CI sí emite `workflow_run`. El dueño confirmó en Heroku v17 (`91ff455`), v18 (rollback a v16) y v19 (`8eb5cee`), ninguna release después de 6c y 6d, y el dyno web `up` en v19 con el comando por omisión del buildpack.
  > El arranque no se acerca a los 90 s: en todos los arranques del registro, Spring tarda de 6,4 a 8,7 s y el dyno queda `up` de 12,5 a 14,5 s después de empezar (seis arranques). El riesgo del paso 2 (54 a 91 s en este equipo cargado) no se da en Heroku. Un despliegue sano deja la API sin responder unos 13 s, porque Eco no tiene preboot.
  > OJO: en la lista de corridas, `CD — Heroku` aparece con el último commit de `main`, no con el desplegado (el ensayo de `fc2c0b1` aparece como `f20aa67`). Va a `DEPLOYMENT.md`, «Cómo leer el resultado». Heroku instala OpenJDK 25, porque no hay `system.properties`, y el CI prueba con 17. Arranca bien, y el dueño ya decidió al planear que `system.properties` no entra (respuesta 1).
- [x] 7. Comprobar CA3 a CA9 y proponer el PR del informe
  > 2026-12-09. De CA3 a CA9, todos se cumplen (el informe está en `docs/decisiones.md`). CA3: de 12 corridas de `CD — Heroku`, las 7 de un CI de PR o de `develop` salen `skipped`; las 5 que corren vienen de un CI de push a `main`. CA6: el secreto solo está en `produccion` (regla `main`) y en los cuatro `env:` del workflow; los registros de las 5 corridas dan `HEROKU_API_KEY: ***` y 0 líneas con `HRKU-`. CA8: el `grep` da 0 en `origin/main` y en `origin/develop`. CA9: los tres comandos en verde e iguales a la línea base (ver la bitácora).
  > El arreglo de la release (llamar a `--fetch` y `--push` por separado arma la rama sobre el `main` local, y el título que propone el script no pasa el check de título) queda como tarea aparte, porque toca `scripts/prepare-release.sh`, que está fuera de esta spec.

## El paso más riesgoso

El paso 6. Es el primer contacto del workflow con Heroku, y su primera corrida recorre el camino difícil: subir, ver fallar, hacer el rollback y comprobar la restaurada. Ni el token, ni el `Range` de la API, ni el `POST` del rollback se pueden probar antes sin conectarse, y la release B deja la API caída a propósito.

Lo que lo hace aceptable: antes del piloto nadie usa la API y la base solo tiene datos de prueba. El `Procfile` roto no arranca Spring, así que Flyway no toca la base y no hay nada que la versión anterior no sepa leer. El paso 3 probó en local todas las ramas de la subida. Si el workflow anota mal la release o el rollback falla, la corrida queda en rojo y el dueño vuelve a la release anotada con `heroku rollback vA` o con el script, como en el caso borde 3. El plan se detiene: no se hacen 6b a 6d hasta entender el fallo. Un token sin permiso falla en el `git push`, antes de crear una release, y no cambia nada.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 2 | La copia de `backend/` no compila sin red, o el puerto 5435 está ocupado | `./mvnw -o` falla o el contenedor no arranca: se usa otro puerto o se compila con red |
| 3 | La prueba local no alcanza lo que solo hace Heroku: la autenticación, los encabezados de la API y el texto real del rechazo de una compilación | Solo lo prueba el paso 6; si el texto de Heroku no es `[remote rejected]`, la clasificación cae en «rojo sin rollback», que no deja nada a medias |
| 5 | La regla de ramas de `produccion` no deja pasar un `workflow_run` | La primera corrida termina antes de subir con un error del entorno: no se despliega nada; se corrige la regla y se vuelve a correr |
| 5 | La integración sigue conectada | Aparece un despliegue al entorno de la integración después del push de la release A |
| 6 | `Range` u `order=desc` no se aceptan en la lista de releases | La corrida no anota la release y termina en rojo antes de subir |
| 6 | La API sana tarda más de 90 s en arrancar, o la restaurada no responde en 240 s | En el registro: más de 90 s hasta `up`, o «respondió: no». El plan se detiene y se vuelve a especificar; el dueño usa `heroku rollback` o el script |
| 6 | Se acaban las horas Eco del mes | Todo da rojo y el rollback no arregla nada (caso borde 3): se espera al mes siguiente o se pasa a Basic |
| 6 | Volver a correr un CI no emite `workflow_run` | 6c y 6d no crean ninguna corrida de `deploy-heroku`: se anota, y el caso sin cambios queda para la primera release solo de frontend |
| 7 | Queda un CA sin evidencia | El informe no puede citar una corrida ni una salida: se vuelve al paso que la debía dejar |

## Respuestas del dueño (2026-12-04)

1. El ensayo va primero. La release B lleva un `backend/Procfile` que no arranca (CA5), y la comprobación de la restaurada mide cuánto tarda en arrancar la API sana. La release C borra el `Procfile` (CA4). No entra `system.properties`.
2. Se borra también el entorno `yourparking-buenos-aires`, que dueño(6) no nombraba. `Preview` y `Production` son de Vercel y se quedan.
3. El token vence en un año (`--expires-in 31536000`), y `DEPLOYMENT.md` trae la rotación anual.
4. Se confirman (a) a (h) como están en la spec v0.5. A (c) se agrega un detalle: si Heroku ya tiene el commit o uno más nuevo, la corrida termina en verde sin desplegar, y solo la historia distinta queda en rojo.

## Pasos del dueño fuera del repo

Van después de fusionar en `develop` el PR de los pasos 3 y 4, y antes de la release A. El orden importa por tres razones:
- Un job que nombra un entorno lo vuelve a crear. `dev` se borra cuando `deploy.yml` ya no está en `develop`.
- La integración vuelve a crear su entorno, así que primero se desconecta y después se borra el entorno.
- El token tiene que existir antes de la release B.

| Qué hace el dueño | Cómo se comprueba sin que la IA se conecte |
|---|---|
| En Heroku, Deploy → GitHub → Disconnect | Paso 5: el push de la release A no registra despliegues al entorno de la integración (CA8) |
| En GitHub, borrar los entornos `dev`, `yourparking-cra14-buenos-aires` y `yourparking-buenos-aires`. Los secretos `DEPLOY_*` no existen (línea base): no hay nada que borrar | `gh api repos/{owner}/{repo}/environments` da `Preview`, `Production` y `produccion`; `gh secret list` no da nada |
| Crear el token: `heroku authorizations:create --description "GitHub Actions: despliegue continuo" --expires-in 31536000`. El valor solo se pega en el secreto del entorno | El dueño dice que `heroku authorizations` lo muestra con esa descripción y su vencimiento, sin pegar el valor. El push de 6a prueba que sirve |
| Crear el entorno `produccion`: Deployment branches → Selected branches → `main`, sin revisores, con el secreto `HEROKU_API_KEY` | Paso 5, con `gh` |

## Textos propuestos

Se muestran al dueño antes de escribirlos (paso 4). Recogen la v0.2 y la v0.5 de la bitácora, las tres correcciones de la validación 4 y la versión de Spring Boot.

- `AGENTS.md`, Stack, línea 9: «Java 17, Spring Boot 3.5.15, Spring Security con JWT, …». La versión es la del `pom.xml`.
- `AGENTS.md`, Stack, línea 12: «Base local: `make up SVC=db`. Despliegue: backend en Heroku (dyno Eco o Basic; el subárbol `backend/` se despliega solo cuando el CI de `main` sale en verde), frontend en Vercel, PostgreSQL en Neon. Nada debe depender de si el dyno es Eco o Basic.»
- `AGENTS.md`, «Reglas que no se rompen», una línea nueva: «Una migración deja la base de modo que la versión anterior arranca y trabaja, porque el rollback de Heroku no devuelve la base: renombrar, quitar o volver obligatorio va en dos releases, y la segunda se fusiona cuando la primera ya está en verde en Heroku; un valor nuevo se escribe una release después del código que lo lee; una migración en `main` no se borra ni se edita: se deshace con otra (`docs/specs/00-cd-heroku.md`, 4.4).»
- Plantilla del PR, Impacto: «**Base de datos:** ninguno / migración `____` (¿la versión anterior arranca con ella?, 4.4 de `docs/specs/00-cd-heroku.md`; si es la segunda de dos releases, ¿la primera ya está en verde en Heroku?)».
- Plantilla del PR, «Riesgos y cómo deshacerlo»: «¿Qué puede salir mal? Si falla en producción: revertir el commit de este PR (se fusiona con squash), dejando el archivo de la migración si la hay: una migración en `main` no se borra ni se edita, se deshace con otra (4.4 de `docs/specs/00-cd-heroku.md`).»
- `PLANIFICACION.md`:87: «Backend con el buildpack de Java (subárbol `backend/`)».
- `PLAN_DESARROLLO.md`:125 (I6): «Heroku y Vercel ya están configurados en el repo: el despliegue automático del backend, `frontend/vercel.json` y `docs/DEPLOYMENT.md`».
- Script, líneas 7 y 8: «`git subtree push` (ver docs/DEPLOYMENT.md).», sin la frase sobre `heroku.yml`.

## Qué entra en DEPLOYMENT.md

Viene de la viñeta 4 de 4.5, más lo que dejaron las validaciones 3 y 4:
- Salen la fila de `deploy.yml`, los disparadores de las líneas 237, 238 y 240, la sección «Despliegue por entornos» (SSH, `DEPLOY_*` y `docker-compose.prod.yml`), la nota de la línea 317 y el correo de la línea 324.
- Entra la fila de `deploy-heroku.yml`, con su disparador.
- «Puesta en producción» y la sección de Heroku abren con 4.1 a 4.3 y con cómo leer el registro: el verde con su release, «sin release nueva», «ya tiene uno más nuevo», y el rojo con lo que falló, lo que volvió y si respondió.
- El rollback devuelve también las variables de Heroku de la release anotada (último caso borde).
- Un push con `[skip ci]` no despliega: lo despliega el siguiente push que corra el CI. Volver a correr un CI viejo no despliega lo viejo.
- Los comandos y el script pasan a «Respaldo manual», con `heroku rollback vNN` por número.
- Entra 4.4 con dos ejemplos. Primero, el orden de un valor nuevo de un enum: primero el `CHECK` y el código que lo lee, y una release después, el que lo escribe. Segundo, el caso «200 con un error de negocio»: `git revert` por PR, dejando el archivo de la migración.
- La rotación anual del token: cómo crear uno nuevo, reemplazar el secreto y revocar el anterior. Un token vencido deja el despliegue en rojo, sin rollback.
- Las horas Eco agotadas.
- El paso 2 de CORS ya no pide desplegar a mano: basta fusionar y llevar a `main`.

## Qué cubre cada reserva

| De dónde | Qué pide | Dónde se cumple |
|---|---|---|
| Validación 1 | El dyno informa su estado y su release | Leído en la referencia de la API al planear (Supuestos); la primera corrida lo usa (6a) |
| Validación 1 | El rollback por API pide el `id`; la CLI, el número | Workflow, punto 3 y 6: anota `id` y `version` y hace el rollback por `id`; `DEPLOYMENT.md` da el número para la CLI |
| Validación 1 | Medir el arranque; si pasa de 90 s, volver a especificar | Paso 6, 6a y 6b |
| Validación 1 | El disparo compara el evento | Workflow, punto 1; paso 3 (`grep`) y CA3 (paso 7) |
| Validación 2 | La historia completa | `fetch-depth: 0` (paso 3); split igual a `heroku/main` (paso 1) |
| Validación 2 | Health otra vez con el dyno `up` en la release nueva | Workflow, punto 5 |
| Validación 2 | Cuánto espera la comprobación de la restaurada | 240 s (workflow, punto 6); 240 + 240 s caben en los 10 minutos de CA5 |
| Validación 2 | Un CI viejo que se vuelve a correr, o `[skip ci]` | Workflow, punto 4 (respuesta 4); 6c y 6d; `DEPLOYMENT.md` |
| Validación 3 | El registro dice si la restaurada dio 200 | Workflow, punto 6; 6a |
| Validación 3 | «Sin release nueva» frente a «falla la compilación», por el resultado del push | Workflow, punto 4; prueba local del paso 3 |
| Validación 3 | El caso sin cambios en `backend/`, que ningún CA prueba | 6c |
| Validación 3 | Disparadores de las líneas 237, 238 y 240, el orden del enum y el rollback de variables | «Qué entra en DEPLOYMENT.md» (paso 4) |
| Validación 4 | «En `main`», la segunda release después del verde, el revert que deja la migración (en la plantilla y en el caso borde) | «Textos propuestos» y «Qué entra en DEPLOYMENT.md» (paso 4) |
| Validación 4 | Nombrar los entornos de dueño(6), incluido el de la integración | «Pasos del dueño fuera del repo» (y `yourparking-buenos-aires`, respuesta 2) |
| Dueño | Spring Boot 3.5.15 en `AGENTS.md` | «Textos propuestos» (paso 4) |
| Dueño | Pasos fuera del repo, y cuándo y cómo se comprueban | «Pasos del dueño fuera del repo»; paso 5 |
| Encargo | CA5 antes del piloto, con datos de prueba; cómo se provoca y cómo se deshace | Paso 6, 6a y 6b |

## Qué se entrega al final

- En la rama de ejecución, el workflow `deploy-heroku.yml`, los cuatro archivos borrados, la frase del script y los documentos de 4.5, en un commit por paso (3 y 4), a nombre del dueño, con un PR a `develop`.
- Dos PR chicos para el ensayo (agregar y borrar el `Procfile`), y las releases A, B y C en `main`, que fusiona el dueño.
- Los registros de GitHub Actions de 6a a 6d, citados en el informe.
- En `docs/decisiones.md`, bajo BSM-07, por cada paso: las cifras, lo que la sesión decidió sola y lo que quedó para el dueño, y el informe de CA3 a CA9 con un PR a `develop`.
