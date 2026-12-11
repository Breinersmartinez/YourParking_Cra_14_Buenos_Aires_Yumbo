# Plan de Dependabot ordenado

**Estado:** v0.2 · 2026-12-10 · ramas `ci/BSM_16_DEPENDABOT` (pasos 1 a 3, PR #111), `release` (paso 5, PR #112) y `ci/BSM_16_RANGO_ANGULAR` (arreglo del paso 6) · los siete pasos hechos; la validación dio «sirve con reservas». La v0.2 agrega al paso 6 el arreglo de dos hallazgos de la primera corrida de Dependabot
**Depende de:** [`PLAN_DESARROLLO.md`](../PLAN_DESARROLLO.md) (sección 7, paso 3), `docs/decisiones.md` (BSM-15, validación 2) y [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) (RNF-09 y RNF-26).

Encargo: desde la release que lo lleve a `main`, Dependabot abre sus PR contra `develop`, con un título que pasa «PR — Higiene», sin saltos de versión mayor en ninguno de sus cuatro ecosistemas (Maven, npm, acciones y Docker) y sin pedir etiquetas que no existen. Además, el dueño recibe opciones para los 15 PR que hoy apuntan a `main`.

Criterio de aceptación. Se comprueba después de la release, en la primera corrida de Dependabot:
- cada PR nuevo tiene base `develop`;
- su título sale en verde en «PR — Higiene»;
- ninguno sube una versión mayor;
- ninguno trae el comentario «The following labels could not be found»;
- el primer PR de una persona a `develop` después de la release sigue en verde en el título;
- los PR contra `main` quedan como diga la opción que elija el dueño.

Fuera de alcance: los saltos mayores (incluido salir de Node 20), fusionar PR de Dependabot, las alertas de seguridad, la frecuencia y los grupos, la rama por omisión y la protección de ramas.

El dueño pidió hacer todo en esta sesión, incluida la validación (2026-12-10). Tocar `.github/` y cerrar PR pide su aprobación.

## Supuestos que este plan da por ciertos

- Dependabot lee su configuración de `main`, y `pull_request_target` corre con el workflow de `main` (BSM-15, validación 1). Nada de este cambio rige antes de la release, y un verde en `develop` antes de ella no prueba nada.
- Las alertas y las actualizaciones de seguridad están apagadas: `vulnerability-alerts` responde 404 y `automated-security-fixes` está en `false` (2026-12-10). Todo PR de Dependabot es de actualización de versión, y `target-branch` cubre solo ese tipo.
- Según la documentación de Dependabot, cambiar `target-branch` dispara una revisión. Si no la dispara, la primera corrida es el lunes siguiente a la release.
- La release no despliega. Entre `main` y `develop` no hay cambios en `backend/` ni en `frontend/`, y `ci.yml` filtra por esas rutas. Sin CI en `main`, `CD — Heroku` no corre.
- La documentación no dice qué hace Dependabot con los PR abiertos contra `main` cuando cambia `target-branch`, ni cuando se cierra uno a mano. Se ve en el paso 6.

## Pasos

- [x] 1. Mirar lo que hay: la configuración, los 15 PR, los documentos que tratan el tema y lo que dice la documentación de Dependabot.
  Comprobación: 15 PR abiertos contra `main` (12 mayores y 3 menores); `dependabot.yml` y `pr-hygiene.yml` iguales en `main` y en `develop`; la etiqueta `dependencies` no existe.
  > 2026-12-10, sobre `db0484b`:
  > - Mayores: #49 (Spring Boot 4.2), #50 (`setup-java` 6), #52 (springdoc 3), #53 (`checkout` 7), #54 (`@angular/forms` 22), #55 (`setup-node` 7), #60 (`upload-artifact` 7), #61 (`@eslint/js` 10), #62 (`angular-eslint` 22), #63 (`@angular/core` 22), #64 (`@angular/common` 22) y #78 (imagen `node` 25).
  > - Menores: #51 (`qodana-action` 2026.3), #56 (`tslib` 2.9.1) y #58 (`autoprefixer` 10.7.0).
  > - Los 15 fallan en el título por el alcance `deps`. Además, su resumen lleva puntos, barras, dos puntos y arrobas, que el patrón de hoy no admite, y el del #49 pasa de 100 caracteres.
  > - Tratan el tema `CONTRIBUTING.md` (título de los PR), `DEPLOYMENT.md` (líneas 34 y 234), `SECURITY.md:31` y `PLAN_DESARROLLO.md` (sección 7, paso 3).
  > - Documentación de Dependabot: «`target-branch`» solo cubre las actualizaciones de versión. Con «`labels: [ ]`» se apagan todas las etiquetas, también las que Dependabot pone por omisión. Dependabot agrega los dos puntos después de un prefijo que termina en paréntesis.
- [x] 2. Probar en el espacio temporal los cambios de `dependabot.yml` y `pr-hygiene.yml`, mostrárselos al dueño con las opciones para los 15 PR, y obtener su «apruebo» y su elección.
  Comprobación:
  - `dependabot.yml` valida contra el esquema público de SchemaStore, y ese esquema rechaza un `update-types` mal escrito.
  - Con el patrón nuevo pasan los 15 títulos de Dependabot, cada uno con su prefijo nuevo.
  - Los títulos de las personas en los PR #70 a #110 dan el mismo resultado que con el patrón de hoy.
  - Los títulos con tilde, con `BSM_03` o con alcance `deps` siguen fallando.
  > 2026-12-10. Las cuatro comprobaciones se cumplen:
  > - El esquema valida los cinco bloques y rechaza `update-types: ["semver-major"]` y `target_branch`.
  > - Pasan 15 de 15 títulos de Dependabot; con el patrón de hoy no pasa ninguno.
  > - Los 40 títulos de personas dan el mismo resultado con los dos patrones. Los cuatro que ya fallaban siguen fallando por lo mismo: tres tienen un punto en «v0.2» y uno se llama «Develop».
  > - Los negativos fallan.
  >
  > El dueño aprobó los dos archivos y la opción A (cerrar hoy los 12 mayores y esperar con los 3 menores), y pidió que la sesión corra `git` y `gh` a su nombre, sin coautoría.
- [x] 3. Escribir los dos archivos de `.github/` y los documentos, y aplicar a los PR abiertos la parte de la opción que corresponde a antes de la release.
  Comprobación:
  - Los dos archivos son iguales byte a byte a los aprobados.
  - `git status` muestra solo los archivos de la tarea.
  - `./mvnw -B clean verify`, `npm run lint` y `npm run build` salen en verde en local.
  - `gh pr list` muestra lo que dice la opción.
  > 2026-12-10. Las cuatro comprobaciones se cumplen:
  > - `cmp` no encuentra diferencias con los archivos aprobados.
  > - `git status` muestra 7 archivos cambiados más este plan.
  > - `clean verify`: BUILD SUCCESS, con 1 prueba, 0 fallos, 0 `[WARNING]` y un jar de 65.792.255 bytes. `lint`: 0 errores y 12 avisos. `build`: 392,82 kB. Son las mismas cifras de BSM-15.
  > - Los 12 mayores se cerraron el 2026-12-11 a las 03:07 UTC, y quedan abiertos contra `main` solo #51, #56 y #58.
  >
  > Al cerrarlos, Dependabot respondió «OK, I won't notify you again about this release»: descarta esa versión, no la mayor.
- [x] 4. Abrir el PR `ci(ci): dependabot a develop sin saltos mayores BSM-16` a `develop` y fusionarlo.
  Comprobación: en el PR salen en verde el título, el etiquetado (`ci` y `docs`) y Qodana; el CI no corre.
  > El PR #111 (`056641e`) salió en verde en el título, el etiquetado (`ci` y `docs`) y Qodana. El CI no corrió. Se fusionó en `develop` como `698bf2b` el 2026-12-11 a las 03:17:52 UTC.
- [x] 5. Armar la release con `scripts/prepare-release.sh --fetch --push` y fusionar su PR en `main`.
  Comprobación:
  - `git show origin/main:.github/dependabot.yml` es igual a `develop`.
  - El push a `main` no tiene corrida de `CD — Heroku` que despliegue.
  > El PR #112 salió en verde en `harness-guard`, el título, el etiquetado y Qodana, y también en un check `.github/dependabot.yml` con el que GitHub valida la configuración. Se fusionó como `f1620d3` el 2026-12-11 a las 03:24:09 UTC. `main` y `develop` tienen iguales los dos archivos. En el push solo corrió Qodana: la última corrida de `CD — Heroku` sigue siendo la de `c1e7028`.
- [x] 6. Observar la primera corrida de Dependabot después de la release, y cerrar lo que quede contra `main` según la opción.
  Comprobación: `gh pr list --author app/dependabot --state all --json number,baseRefName,title,state` muestra los PR nuevos y el estado de los 15.
  > Entre las 03:25 y las 03:27 UTC, Dependabot abrió los PR #113 a #121, los nueve contra `develop` y con el título en verde, y cerró el #58 («Superseded by #114»). Se cerraron #51 y #56, que quedaban contra `main`.
  > OJO, dos hallazgos:
  > - Dependabot no respetó `labels: []`: creó `dependencies`, `java` y `javascript`, y las puso en sus PR.
  > - El #116 (`zone.js` 0.16) y el #120 (`typescript` 5.9) son menores para Dependabot, pero salen del rango de Angular 19.2 y fallan en el CI del frontend.
  >
  > El dueño decidió ignorar en el bloque npm `zone.js >=0.16.0` y `typescript >=5.9.0`, cerrar #116 y #120, y quitar `labels: []`. El arreglo va en `ci/BSM_16_RANGO_ANGULAR`, con su PR a `develop` y otra release. Se comprueba con la corrida que dispare esa release: no vuelven `zone.js` 0.16 ni `typescript` 5.9.
  > El PR #122 (`daf58b8`) y la release #123 (`1898b40`, 03:47:08 UTC) salieron en verde. A las 03:48:43 UTC llegó el #124 (`typescript` 5.8.3), con el CI en verde, y no volvieron ni 0.16 ni 5.9.
- [x] 7. Comprobar el criterio de aceptación condición por condición (`valida-resultado`) y registrarlo en `decisiones.md` y en `PLAN_DESARROLLO.md`, en un PR a `develop`.
  Comprobación: cada condición tiene su evidencia (número de PR o de corrida), y el título de ese PR, que es el primero de una persona después de la release, sale en verde.
  > 2026-12-11: «sirve con reservas». Se cumplen las seis condiciones; las reservas y la evidencia están en `decisiones.md`, BSM-16. El primer PR de una persona después de la release fue el #122, con el título en verde.

## El paso más riesgoso

El 5. Hasta la release nada se puede probar con GitHub de verdad: las pruebas del paso 2 imitan las reglas, no las corren. Si `dependabot.yml` tiene un error que el esquema no ve, Dependabot puede dejar de abrir PR sin avisar en ningún PR. Para eso está la validación contra el esquema y la prueba de que el esquema rechaza un error. Si algo sale mal, el arreglo pide otra rama `ci/…`, otro PR a `develop` y otra release.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 2 | El patrón deja pasar o rechaza títulos de personas que antes daban otro resultado | La prueba muestra una línea «CAMBIA» |
| 5 | La release lleva algo de `backend/` y despliega | Aparece una corrida de `CD — Heroku` con «Desplegado» |
| 6 | Dependabot no abre ningún PR contra `develop` porque ya tiene abierto uno igual contra `main` | Ningún PR nuevo pasadas unas horas de la release; los menores siguen contra `main` |
| 6 | Dependabot no reconoce la regla de mayores en Docker o en las acciones | Un PR nuevo con un salto mayor, por ejemplo `node` 25 |
| 6 | Esa semana no hay versiones menores nuevas y no hay PR que mirar | Ningún PR nuevo y ningún error en la página de Dependabot; se mira la corrida siguiente |

## Qué se entrega al final

- `dependabot.yml`, con `target-branch`, `ignore` de los mayores y el prefijo por ecosistema en sus cinco bloques, más el rango de Angular 19 en el de npm, y `pr-hygiene.yml`, con el patrón del resumen. Los dos están en `develop` y en `main`.
- Los 15 PR atendidos según la opción elegida.
- `CONTRIBUTING.md`, `DEPLOYMENT.md`, `SECURITY.md` y `PLAN_DESARROLLO.md` al día.
- La entrada BSM-16 en `decisiones.md`, con la validación condición por condición.
