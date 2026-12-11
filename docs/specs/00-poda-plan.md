# Plan de la poda de I0

**Estado:** v0.2 · 2026-12-01 · plan de [`00-poda.md`](./00-poda.md) v0.5 · rama `chore/BSM_04_PODA` · pasos 1 a 7 hechos; PR #65 fusionado en `develop` el 2026-12-02; validado: sirve con reservas (PR #66); con las respuestas del dueño
**Depende de:** [`00-poda.md`](./00-poda.md) v0.5, [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.31 (D44, D45, RNF-13 a RNF-19 y RNF-28) y [`PLAN_DESARROLLO.md`](../PLAN_DESARROLLO.md) v0.22.

Un paso por sesión, con `ejecuta-plan`. Cada paso termina con `./mvnw -B verify`, `npm run lint` y `npm run build` en verde (CA4). Después, la sesión propone el commit y el dueño lo corre. Si un paso choca con algo que la spec no dice, se detiene y pregunta (AGENTS.md).

## Supuestos que este plan da por ciertos

- `d3fdc76` es el último commit de `develop` anterior a la poda y el merge-base de la rama. Si `develop` avanzó, el paso 2 se detiene.
- Nada del backend que se queda importa algo que sale, salvo el correo de `AuthService` (validaciones 2 y 3).
- Probar el registro necesita la API corriendo contra la base local de Docker, nunca contra Neon (plan, 2: entorno seguro). La IA no lee `.env`, así que no puede saber a qué base apunta: lo confirma el dueño antes del paso 4 (respuesta 1).
- La línea base de abajo es la del commit `fe21944`. El paso 1 la vuelve a medir; si cambia, se explica antes de seguir.

## Línea base (2026-11-24, commit `fe21944`, medida al escribir el plan)

| Comando | Resultado |
|---|---|
| `./mvnw -B verify` | BUILD SUCCESS; 1 prueba (`contextLoads`), 0 fallos; 0 líneas `[WARNING]`; jar de 71.501.894 bytes |
| `npm run lint` | 0 errores y 22 avisos (12 corregibles con `--fix`) en 18 archivos |
| `npm run build` | sin errores; inicial 543,37 kB (120,29 kB transferidos); 1 aviso de presupuesto (500 kB, excedido en 43,37 kB); `dist/` de 67 MB |
| Bloque de CA5, en zsh y en bash | 1383 líneas en las dos y ningún error. Por comando del bloque, del 1.º al 7.º: 222, 1106, 37, 3, 3, 1 y 11 |
| Comprobación de `assets/` por ruta (abajo) | 11 archivos sin uso, los mismos que el 7.º comando del bloque |

Repetida el 2026-12-01 sobre `646918b`, antes de ejecutar: las mismas cifras en los tres comandos, en el bloque de CA5 y en `assets/`.

Comprobación de `assets/` que pidió la validación 4. Busca la ruta completa (`assets/…`), así que no se engaña con subcadenas (`logo.png` contra `google-logo.png`), y revisa cada archivo de las subcarpetas. Probada en zsh y bash con espacios, «ñ» y nombres que empiezan con `-`:

```sh
find frontend/public/assets -type f -print | while IFS= read -r f; do
  grep -rqF -- "${f#frontend/public/}" frontend/src || echo "sin uso: $f"
done
```

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo | Aprobación del dueño |
|---|------|-------------|---------------------------|----------------------|
| 1 | Medir el punto de partida sin cambiar nada: correr los tres comandos, el bloque de CA5, la comprobación de `assets/` y `git merge-base HEAD origin/develop` | Las cifras de la línea base en `docs/decisiones.md` | Las mismas cifras de la tabla, o la diferencia explicada; merge-base `d3fdc76`; `git status --short` vacío. Si algo está en rojo, el plan se detiene y se pregunta | Ninguna |
| 2 | Crear la etiqueta anotada `legacy-generic` sobre `d3fdc76`, con el mensaje «Estado genérico antes de la poda de I0 (D7)», y subirla (D7, D45(1); respuesta 5) | La etiqueta en `origin` | CA6: `git ls-remote --tags origin 'legacy-generic*'` muestra `d3fdc76…`, directo o en la línea `^{}` | `git push` de la etiqueta |
| 3 | Quitar del backend lo que sale: niveles, zonas, espacios, reservas, incidentes, tickets, pagos, Mercado Pago, `MailConfig`, el correo de `AuthService` (D45(4)), `TestRest/`, `applicationPropiertires.md`, sus propiedades en `main` y `test`, y las dependencias `sdk-java` con su exclusión, `starter-mail`, `micrometer-registry-prometheus` y `data-jdbc` (4.1) | Backend sin esas piezas | CA4 en verde, con `./mvnw -B clean verify` (respuesta 8); los comandos 1.º y 2.º del bloque sin resultados en `backend/`, salvo `SecurityConfig` y `application.properties` (paso 4); `test -e` de `TestRest` falso | Una aprobación para la lista de borrados y dependencias del paso (respuesta 2) |
| 4 | Cerrar el registro y la ruta de prometheus (4.2): leer RNF-13 a RNF-19; con la API aún abierta, crear en la base local dos usuarios de prueba con datos ficticios y pasar uno a `ADMIN` con `make db-shell` (D44(7)); después, escribir la regla de `/api/auth/register` antes de los dos `permitAll` de `/api/auth/**`, quitar `/actuator/prometheus` y dejar de exponer y exportar `prometheus` | `SecurityConfig` y `application.properties` cambiados | CA4 en verde y, con `curl` contra la API local: el `ADMIN` registra (2xx); sin token, y con el token del otro usuario, se rechaza (no 2xx) y el usuario no aparece en `GET /api/users`; `/actuator/health` responde 200 y `/actuator/prometheus` no. Sin pruebas ni dependencias nuevas (RNF-26) | Ninguna en AGENTS.md; el dueño levanta la base y la API locales y confirma que no apuntan a Neon (respuesta 1) |
| 5 | Quitar del frontend lo que sale: páginas, rutas, menús e íconos de lo que sale, portal, `/signup` y su enlace, `admin-dashboard` (con `/admin` abriendo clientes, D44(6)), el botón «Nuevo usuario» (D44(8)), lo que queda sin uso (3.º comando del bloque, `openCreate`, «Usuario creado» y `getUserMe` del login), estados de `badge`, tipos de `core/`, métodos de `api.service.ts`, el resto de `landing/` y `landing-data.ts`, y las imágenes sin uso; la raíz queda en el aviso de D45(7) y «Ingresar» | Frontend podado | CA4 en verde; los comandos 1.º, 2.º, 3.º, 5.º, 6.º y 7.º del bloque sin resultados en `frontend/`; la comprobación de `assets/` por ruta sin resultados | Una aprobación para la lista de borrados del paso (respuesta 2) |
| 6 | Quitar lo que sale de compose, `.env.example` (por nombre de variable, sin leer valores), `run.sh` y `Makefile`; borrar `metrics/` y `keycloak/`; quitar las tres variables de `deploy.yml` y `deploy-stack.yml` (D44(3)); mover `docs/ARQUITECTURA.md` y `docs/METRICAS.md` a `docs/legado/`, ajustar sus enlaces y quitar de los demás documentos, `README.md` incluido, las secciones de lo que salió (D39(9), D45(5), D45(6); respuesta 4) | Infraestructura y documentos sin lo que sale | CA4 en verde; `docker compose config -q` sale con 0 (no imprime valores); `bash -n run.sh` sale con 0; `make help` funciona; el bloque entero solo deja `.github/labeler.yml:27` (D45(8)); CA8 | Una aprobación para tocar `.github/workflows/` y otra para la lista de borrados (`metrics/` y `keycloak/`). Mover a `docs/legado/` con `git mv` no pide aprobación; la sesión lo dice (respuesta 3) |
| 7 | Comprobar CA4 a CA9 uno por uno y proponer el PR a `develop` | El informe de CA4 a CA9 en el PR y en `docs/decisiones.md` | CA4: los tres comandos en verde, comparados con la línea base. CA5: el bloque y la comprobación de `assets/` por ruta, cada resultado que quede justificado en el PR. CA6: como en el paso 2. CA7: capturas de la raíz a 360 px y en escritorio con `google-chrome --headless`, y el dueño revisa `/admin` en su navegador porque pide iniciar sesión (respuesta 6); `grep -rnE 'href="#' frontend/src/app/landing` vacío. CA8: los dos archivos en `docs/legado/` y ningún enlace `](…ARQUITECTURA.md)` ni `](…METRICAS.md)` fuera de `legado`. CA9: la búsqueda de RNF-28 de abajo (respuesta 7) | `git push` de la rama |

## Avance

- [x] 1. Medir el punto de partida sin cambiar nada (2026-12-01, sobre `7f071f9`)
  > Las mismas cifras de la línea base: `verify` en verde con 1 prueba, 0 `[WARNING]` y el jar de 71.501.894 bytes; `lint` con 0 errores y 22 avisos en 18 archivos; `build` con 543,37 kB y 1 aviso de presupuesto; `dist/` de 67 MB.
  > Bloque de CA5: 1383 líneas en bash y zsh, sin errores (222, 1106, 37, 3, 3, 1 y 11); 11 sin uso en `assets/`, los del 7.º comando; merge-base `d3fdc76`; `git status --short` vacío.
  > OJO: sin `clean`, Maven no recompiló ni rehízo el jar (es el de las 18:47, de las mismas fuentes). Por eso el paso 3 corre con `clean` (respuesta 8).
- [x] 2. Crear la etiqueta anotada `legacy-generic` sobre `d3fdc76` y subirla (2026-12-01)
  > Antes: merge-base y `origin/develop` en `d3fdc76`, sin etiqueta local ni en `origin`. El dueño creó y subió la etiqueta con su nombre y el mensaje «Estado genérico antes de la poda de I0 (D7)».
  > CA6: `git ls-remote --tags origin 'legacy-generic*'` da `bad64dd…` (la etiqueta) y `d3fdc767…` en la línea `^{}`. Sin commit, como dice el plan.
- [x] 3. Quitar del backend lo que sale (2026-12-01, sobre `92bdd20`)
  > 61 archivos borrados y 4 cambiados (`pom.xml` sin 4 dependencias, `AuthService` sin correo y las dos `application.properties`); quedan 42 fuentes en `main`. `clean verify` en verde con 1 prueba y 0 `[WARNING]`; jar de 71.501.894 a 64.987.049 bytes; `lint` y `build` como en la línea base.
  > Bloque de CA5: de 1383 a 629 líneas (131, 444, 37, 2, 3, 1 y 11); en `backend/` solo quedan `SecurityConfig:71-72` y el bloque de actuator de `application.properties` (paso 4); `test -e` de `TestRest` falso.
  > OJO para el paso 4: el bloque de actuator de `application.properties` tiene dos líneas `# -----` que la búsqueda de CA9 encuentra; se quitan al cambiar ese bloque.
- [x] 4. Cerrar el registro y la ruta de prometheus (2026-12-01, sobre `33ae3a3`)
  > `/api/auth/register` exige `ADMIN` antes de los dos `permitAll` (D44(7)); `/actuator/prometheus` ya no es público ni se expone. `verify` en verde (1 prueba, 0 `[WARNING]`); `lint` y `build` como en la línea base; CA5 en 624 líneas (126, 444, 37, 2, 3, 1 y 11), nada en `backend/`; CA9 sin resultados en los archivos tocados.
  > Con `curl` contra la API local (base del compose, confirmada por el dueño): el `ADMIN` registra (200); sin token, con token de `USER` y con barra final, 403, y no aparecen en `GET /api/users`; `/actuator/health` 200 y `/actuator/prometheus` 403.
  > OJO para el paso 7: la API local pide `POSTGRES_PORT=5434`, `make build` antes de `make up` y una `TOKEN_JWT` en Base64 válido; y conviene `clean verify`, porque el editor compila en `target/classes` (ver `docs/decisiones.md`, paso 4).
- [x] 5. Quitar del frontend lo que sale (2026-12-01, sobre `a8a9355`)
  > 39 archivos borrados (21 de código y 18 de `assets/`, 66 MB) y 13 cambiados; la raíz queda en el aviso de D45(7) con «Ingresar», `/admin` redirige a clientes y el login lleva a todos a `/admin`. `lint`: de 22 a 12 avisos, ninguno nuevo; `build`: de 543,37 a 394,31 kB, sin aviso de presupuesto; `dist/` de 67 MB a 528 KB; `verify` en verde.
  > Bloque de CA5: de 624 a 100 líneas (98, 0, 0, 2, 0, 0 y 0), nada en `frontend/`; `assets/` por ruta y `href="#` en `landing/` sin resultados. Lo que queda es del paso 6: el 1.º comando en compose, `.env.example`, `Makefile`, `run.sh` y `.github/`, y el 4.º con `keycloak` y `metrics`.
- [x] 6. Quitar lo que sale de la infraestructura y los documentos (2026-12-02, sobre `56e2171`)
  > `metrics/` (7 archivos) y `keycloak/` (vacía) borrados; `ARQUITECTURA.md` y `METRICAS.md` movidos a `docs/legado/` con `git mv`; 16 archivos cambiados (compose, `.env.example`, `run.sh`, `Makefile`, los dos workflows, `breinLogicUrl` de los dos `environments/`, 7 documentos y `CONTRIBUTING.md`). `lint`, `build` (394,29 kB) y `verify` en verde.
  > El bloque de CA5 deja solo `.github/labeler.yml:27` (D45(8)); `docker compose config -q` sale con 0 sin imprimir nada; `bash -n run.sh` sale con 0; `make help` funciona; CA8: los dos documentos en `docs/legado/` y ningún enlace a la ruta vieja.
- [x] 7. Comprobar CA4 a CA9 y proponer el PR a `develop` (2026-12-02, sobre `237731a`)
  > CA4 a CA9 en verde: `clean verify` (jar de 71.501.894 a 64.987.058 bytes), `lint` (22 a 12 avisos) y `build` (543,37 a 394,29 kB); CA5 de 1383 líneas a 1 (`labeler.yml:27`, D45(8)); CA6 en `d3fdc76`; CA7 con capturas de la raíz y de `/admin` a 360 px y en escritorio, y la revisión del dueño; CA8; CA9 sin resultados en los 20 archivos.
  > El informe está en `docs/decisiones.md` (paso 7) y en el cuerpo del PR, que el dueño crea con su nombre. Quedan fuera de los 7 pasos la revisión en una sesión nueva y los pasos de «Después de fusionar».

## El paso más riesgoso

El paso 4. Es el único que cambia la seguridad de producción, y un error no rompe el build: si la regla queda después del primer `permitAll`, el registro sigue abierto y CA4 sale en verde igual. Por eso se comprueba con `curl` en los tres casos, no con el build.

Además, para probarlo hace falta la API corriendo, y si corre contra Neon crearía usuarios en producción. Los usuarios de prueba se crean antes de escribir la regla: después, el primer `ADMIN` solo se crea a mano en la base.

Si algún caso falla, el cambio de `SecurityConfig` se revierte antes del commit y se pregunta.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 2 | `develop` avanzó o la etiqueta ya existe | El merge-base no es `d3fdc76`, o `git tag` falla |
| 3 | Algo que se queda usa algo que sale (por ejemplo, el constructor de `AuthService` con `JavaMailSender`) | `verify` falla en compilación o en `contextLoads` |
| 4 | La regla queda en el lugar equivocado o se crean usuarios en la base que no es; Docker no responde | El caso «sin token» da 2xx; o el dueño no confirmó la base local; o `docker info` falla, porque el cliente apunta a Docker Desktop y no está abierto (el 2026-12-01 pasaba): se abre Docker Desktop o se usa `docker context use default` |
| 5 | La raíz queda en blanco o `/admin` no abre clientes; se borra algo que se usa | `npm run build` falla, o CA7 lo muestra |
| 6 | Un `heredoc` de `deploy-stack.yml` queda mal cerrado; el compose deja de ser válido | El diff del workflow lo muestra; `docker compose config -q` sale con error |
| 7 | Quedan resultados sin razón en CA5 o en la búsqueda de RNF-28 | El informe no puede justificarlos: se vuelve al paso que los dejó |

## Respuestas del dueño (2026-12-01)

1. El dueño levanta la base y la API locales para los pasos 4 y 7 y confirma que no apuntan a Neon. La IA no lee `.env`.
2. Se aprueba una vez la lista de borrados de cada paso, no archivo por archivo.
3. Mover un documento a `docs/legado/` con `git mv` no cuenta como borrar: el contenido sigue en el repo. La sesión lo dice, sin pedir aprobación aparte.
4. `README.md` entra en «los demás documentos» de D45(6).
5. La etiqueta es anotada, con el mensaje del paso 2.
6. CA7: la sesión toma capturas de la raíz con `google-chrome --headless`, y el dueño revisa `/admin` en su navegador, porque pide iniciar sesión.
7. CA9 usa la búsqueda de RNF-28 propuesta, escrita así. Solo mira los archivos que la poda agrega o cambia en `backend/` y `frontend/` (`--diff-filter=AM`), ignora los binarios (`-I`) y busca, además de los términos de RNF-28, emojis y comentarios separadores. Cada resultado que quede se justifica en el PR:

```sh
git diff --name-only --diff-filter=AM d3fdc76...HEAD -- backend frontend | xargs -r -d '\n' grep -nIE 'TODO|Lorem|John Doe|example\.com|Helper|Utils'
git diff --name-only --diff-filter=AM d3fdc76...HEAD -- backend frontend | xargs -r -d '\n' grep -nIP '[\x{1F300}-\x{1FAFF}\x{2600}-\x{27BF}]|^\s*(//|/\*|\*|#|<!--)\s*[=*#~-]{5,}'
```

8. El paso 3 corre `./mvnw -B clean verify` en lugar de `verify` (propuesta del paso 1). Sin `clean`, una clase borrada puede quedar en `target/classes`, que entra al compilar, y tapar un error de compilación; además, el jar no sería el del código podado.

## Después de fusionar (pasos manuales del dueño, fuera de los 7)

- Quitar de Heroku las variables que sobran (`USER_NAME_MAIL`, `APP_PASSWORD` y `ACCESS_TOKEN`) después de desplegar (caso borde; D33).
  > Hecho el 2026-12-03 por el dueño: releases v14 a v16 de Heroku (`decisiones.md`, BSM-06, «Cierre en producción»).
- CA10: con el frontend desplegado en Vercel, mirar que la landing no muestre datos inventados.
  > Hecho el 2026-12-09 (BSM-14): el despliegue de producción de Vercel es `dd7a699`, la punta de `main`, con el mismo `frontend/` que `develop`. A 360 px y en escritorio muestra solo «Parqueadero de motos. Muy pronto, más información.» y el botón «Ingresar»; el título y las descripciones de la página dicen lo mismo.
- Crear a mano el primer `ADMIN` de la base de producción, si hace falta antes de I1 (D44(7)).
  > Hecho el 2026-12-03 por el dueño, en la consola SQL de Neon (BSM-06, «Después de fusionar»).
- Al fusionar en `develop`, `deploy.yml` corre «Deploy a dev» porque la poda toca `backend/` y `frontend/`. Fallará como el 2026-11-23, porque el repo no tiene secretos de despliegue; no despliega nada ni toca Heroku. Se arregla en la rama de CI, fuera de la poda (D37).
  > `deploy.yml` salió el 2026-12-08 en `0ae68ff` (BSM-07), que lo reemplaza por el despliegue continuo a Heroku.

## Qué se entrega al final

- La rama `chore/BSM_04_PODA` con un commit por cada paso de 3 a 6, a nombre del dueño. El paso 2 no hace commit: crea la etiqueta.
- La etiqueta `legacy-generic` en `origin`.
- Un PR a `develop` con la plantilla completa y el informe de CA4 a CA9.
- En `docs/decisiones.md`, bajo BSM-04, por cada paso: la línea base o las cifras del paso, lo que la sesión decidió sola y lo que quedó para el dueño.
