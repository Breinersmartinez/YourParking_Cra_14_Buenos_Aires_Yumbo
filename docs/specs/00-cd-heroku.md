# Despliegue continuo del backend a Heroku: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** borrador v0.1 · 2026-12-03 · spec de infraestructura, antes de I1 · rama `docs/BSM_07_CD_HEROKU` (BSM-07)
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.31, [`00-esquemas-bd.md`](./00-esquemas-bd.md) v0.4 y [`DEPLOYMENT.md`](../DEPLOYMENT.md).

## 1. Resumen

Los caminos automáticos a Heroku fallan siempre: `deploy.yml` y `deploy-stack.yml` van por SSH a un servidor que no existe, y la integración con GitHub busca `pom.xml` en la raíz. Los reemplaza un solo workflow, que corre después del CI.

## 2. Objetivos

- **EC1.** `main` con el CI en verde se despliega sin paso manual; sin él, no (dueño(1)).
- **EC2.** Una release que no responde sale de servicio y se ve en rojo (dueño(2), RNF-05).
- **EC3.** Un solo camino automático; el script, de respaldo (dueño(3)).
- **EC4.** La clave de Heroku, solo en GitHub (RNF-06).

## 3. Fuera de alcance

Frontend, `docker-image.yml`, `heroku.yml`, otros ambientes, Preboot (no existe en Eco ni Basic), revertir la base, avisos fuera de GitHub, `actuator` (I1) y `ci.yml`.

## 4. Diseño

### 4.1 Qué lo dispara

Un workflow propio empieza al terminar `CI — Build & Test` y despliega el commit probado solo si ese CI vino de un push a `main` y terminó en `success`. No va en `ci.yml`, que corre en los PR y cancela su corrida anterior: un despliegue cortado antes de comprobar quedaría sin rollback (a). Uno a la vez, sin cancelar; si `main` avanzó, la corrida vieja no despliega (b). GitHub lee este workflow desde `main`: funciona cuando llega ahí.

### 4.2 Qué sube y con qué secreto

Como el script: el subárbol `backend/` del commit, como `main` del git de la app, por HTTPS. Si Heroku lo rechaza por historia distinta: rojo, sin forzar (c). El secreto `HEROKU_API_KEY`, un token propio de este uso que se revoca sin cerrar la sesión del dueño (d), vive en el entorno de GitHub `produccion`, que solo acepta `main` y no pide aprobación (dueño(1)): ningún PR lo lee. Permisos: `contents: read`.

### 4.3 Qué comprueba y cómo vuelve atrás

Antes de subir anota la release en servicio. En 240 s (los del script), el dyno `web` debe quedar `up` en la release nueva y `/actuator/health` dar 200; lo primero descarta el 200 de la anterior (e). Si no, rollback a la release anotada, por número, porque cambiar variables también crea release (f); comprueba la restaurada y termina en rojo, diciendo cuál falló, cuál volvió y si respondió, sin segundo intento. El rollback devuelve código y variables, no la base.

### 4.4 Migraciones compatibles con la versión anterior

Flyway migra al arrancar y el rollback no devuelve la base. Regla: **con la base migrada, la versión anterior arranca y trabaja.** Una release solo agrega tablas, índices y columnas con nulo o valor por omisión. Renombrar, quitar, cambiar tipos, volver obligatorio o restringir lo que escribe la versión anterior va en dos releases: lo nuevo, con código que ya no usa lo viejo, y después se quita lo viejo. Flyway ignora las migraciones que no conoce (CA7); una que falla se revierte entera.

### 4.5 Qué se borra y qué cambia

- Se borran, con aprobación, `deploy.yml` y `deploy-stack.yml`; el script no cambia.
- El dueño, fuera del repo: desconecta GitHub en Heroku (Deploy), crea el token y el entorno.
- `DEPLOYMENT.md`: sale lo de SSH (fila de `deploy.yml`, disparadores de entornos y tags, «Despliegue por entornos»); «Puesta en producción» y Heroku abren con 4.1 a 4.3 y dónde ver el resultado; comandos y script pasan a «Respaldo manual»; entran 4.4 y la rotación del token; CORS ya no pide desplegar a mano.

## 5. Casos borde

- **Solo documentos:** el CI no corre; no hay despliegue.
- **Solo frontend:** sin release nueva; verde.
- **Falla la compilación o el token:** sin release nueva; rojo, sin rollback.
- **La restaurada tampoco responde:** rojo; quedan el cuaderno (RNF-05) y el script.
- **Responde 200 con un error de negocio:** sin rollback; el arreglo es un `git revert` por PR.
- **Despliegue a mano o cambio de variables en medio:** el rollback los pierde.

## 6. Criterios de aceptación (sí o no)

En este documento:

- **CA1.** Cada mecanismo cita su decisión o requisito; sin claves.
- **CA2.** Una página (RNF-26).

Al programar, en otra rama y con aprobación (`.github/workflows/`):

- **CA3.** Un PR, o un CI en rojo o cancelado en `main`, no sube nada.
- **CA4.** Un push a `main` con CI en verde que cambia `backend/` crea una release sin paso manual; el registro, en verde, nombra commit y release.
- **CA5.** Ensayo antes del piloto con una versión que no arranca: vuelve la release anterior con health 200 y el workflow queda en rojo, en 10 minutos desde que Heroku compila.
- **CA6.** El secreto solo está en el job de despliegue y en `produccion`, limitado a `main`; el registro muestra `***`.
- **CA7.** En Docker, la versión de `main` arranca sobre una base con una migración siguiente que agrega una columna con nulo.
- **CA8.** `grep -rnE '[^_]DEPLOY_|deploy-stack' .github docs/DEPLOYMENT.md` no da nada; tras un push a `main`, GitHub no registra un despliegue fallido de la integración.
- **CA9.** `DEPLOYMENT.md` trae lo de 4.5 y no nombra SSH; `scripts/` no cambia; `./mvnw -B verify`, `npm run lint` y `npm run build` en verde.

## 7. Decisiones

Del dueño (2026-12-03): (1) desplegar sin paso manual tras el CI en verde en `main`; (2) rollback automático y rojo; (3) reemplazar los dos workflows y la integración. Propuestas (a) a (f), pendientes: `docs/decisiones.md`, BSM-07.
