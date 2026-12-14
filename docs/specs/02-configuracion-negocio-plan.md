# Plan de la Configuración del negocio (I2, BSM-18)

**Estado:** v0.1 · 2026-12-11 · plan de [`02-configuracion-negocio.md`](./02-configuracion-negocio.md) v0.3 · rama `feat/BSM_18_CONFIGURACION_DEL_NEGOCIO` · pasos 1 a 4 hechos
**Depende de:** [`02-configuracion-negocio.md`](./02-configuracion-negocio.md) v0.3, [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.36 (RF-37, RN-20, RNF-13 a RNF-19, RNF-23, RNF-26, CS-11, D29, D41, D43(1), D48(1) y D50) y el boceto aprobado el 2026-12-11.

Un paso por vez, con `ejecuta-plan`. Cada paso termina con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde, su casilla marcada aquí y lo aprendido en `docs/decisiones.md`, BSM-18. Después, la sesión propone el commit y el dueño lo corre: `feat(backend)` en los pasos 2 y 3, `feat(frontend)` en el 4 y `docs(docs)` en el 5. Si un paso choca con algo que la spec no dice, se detiene y pregunta; un plan no afloja un criterio de la spec sin cambiar la spec (lección de BSM-17). La IA no se conecta a Neon, Heroku ni Vercel.

## Supuestos que este plan da por ciertos

- Las pruebas corren Flyway sobre H2 en modo PostgreSQL, con `ddl-auto=validate`. Si `V2` no corre igual en H2 y en PostgreSQL, el paso 1 lo descubre antes de escribirla.
- Los permisos de `app` sobre la tabla nueva llegan por los privilegios por omisión de `db/roles.sql` (D43(1)). El paso 2 lo comprueba en una PostgreSQL desechable.
- No hace falta ninguna dependencia nueva: validación, JPA y MockMvc ya están desde I1.
- Datos ficticios en pruebas y documentos, sin parecerse a los reales (pedido del dueño, 2026-12-11): WhatsApp `3105550142`, dirección `Diagonal 23 # 7-45, Los Almendros`: ni la calle ni el barrio del nombre del repositorio. El nombre público, solo como lo trae `V2` (D41).
- Entorno local de cada comprobación: PostgreSQL desechable propia (otro nombre de contenedor y otro puerto, `db/roles.sql`, claves ficticias que no se muestran), el jar en el 8080 y `ng serve` en el 4200. Al terminar, cada proceso se detiene por su PID y el contenedor se borra con su volumen. Nunca `./run.sh stop`, `make down` ni `docker compose down`.

## Línea base

Se mide en el paso 1. La última conocida es la del cierre de BSM-17 (2026-12-11, sobre `73fdb43` más las correcciones): `clean verify` con 46 pruebas, 0 fallos y 0 `[WARNING]`, jar de 65.357.896 bytes; `lint` con 0 errores y 10 avisos; `build` de 396,42 kB.

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo | Aprobación del dueño |
|---|------|-------------|---------------------------|----------------------|
| 1 | Medir el punto de partida sin cambiar nada: los tres comandos; si H2 en modo PostgreSQL acepta `CHECK (ID = 1)`, el `INSERT` de la fila y rechaza una segunda fila (prueba temporal en `src/test`, borrada al terminar); qué responde hoy una ruta en `permitAll` con un token inválido; cómo excluye rutas la prueba de 401 de todas las rutas de `/api/`; y el formato de `DICCIONARIO_DATOS.md` y `API.md` | Cifras y hallazgos en `decisiones.md` | Las cifras de la línea base, o la diferencia explicada; `git status --short` limpio salvo los documentos de la rama. Queda anotado si H2 se comporta como PostgreSQL con el `CHECK` y la fila; si no, se pregunta antes del paso 2 | Ninguna |
| 2 | Crear la tabla y su entidad: `V2__negocio.sql` (tabla `NEGOCIO` con `ID` fijo en 1 y `CHECK (ID = 1)`, `NOMBRE` obligatorio de 80 o menos, `WHATSAPP` y `DIRECCION` opcionales, la fila con el nombre público), la entidad `Negocio` y su repositorio, sin endpoint | Datos según 4.1 | `clean verify` en verde con `validate` (la entidad coincide con la tabla). Prueba de integración: hay una sola fila, con el nombre público y lo demás vacío, y un `INSERT` con `ID = 2` lo rechaza la base. En una PostgreSQL desechable, el jar arranca, Flyway aplica `V1` y `V2`, y como `app` se puede leer y actualizar la fila (`psql`) | **Sí:** la sesión muestra el contenido de `V2__negocio.sql` antes de escribirlo |
| 3 | Abrir la lectura pública y la edición del `ADMIN`: `Modulo.CONFIGURACION` (sin celdas para el `OPERATOR`); `NegocioService` y `NegocioController` con `GET /api/public/negocio` y `PUT /api/negocio` (`@Valid`, `puede(CONFIGURACION, ACTUALIZAR)`); los DTO en `dto/negocioDTO/` (WhatsApp `^3[0-9]{9}$`, nombre de 1 a 80, dirección de 160 o menos; vacío pasa a `null`); en `SecurityConfig`, `permitAll` solo para `GET /api/public/**`. Antes de tocar `SecurityConfig` se releen RNF-13 a RNF-19 | API según 4.2 | MockMvc, CS-11: `GET` sin token da 200 con exactamente `nombre`, `whatsapp` y `direccion`; con un token inválido también da 200; `PUT` sin token da 401, con `OPERATOR` 403 y con `ADMIN` 200, y el siguiente `GET` trae el valor nuevo; `POST` y `DELETE` sobre la ruta pública dan 401 o 405. CA7: WhatsApp con `+57`, con espacios o de 7 dígitos, nombre vacío y dirección de 161 caracteres dan 400 con el campo. CA8: la prueba de 401 de todas las rutas excluye solo el login y `GET /api/public/negocio`, y su lista incluye `PUT /api/negocio`; `PermisosTest` cubre `CONFIGURACION` en los dos roles. `@RequestBody` sin `@Valid`: vacío | **Sí:** la sesión muestra la regla nueva de `SecurityConfig` y el cambio de `Modulo` y `Permisos` antes de escribirlos |
| 4 | Construir la pantalla: modelo y métodos en `api.service.ts`; `pages/configuracion/` con el formulario del boceto (nombre, «WhatsApp y Nequi», dirección en dos líneas); la ruta `/admin/configuracion`; la entrada del menú solo para el `ADMIN`; el `400` bajo su campo y el aviso de guardado arriba del formulario; un `403` muestra un aviso | Pantalla según 4.3 | `lint` sin avisos nuevos y `build` sin aviso de presupuesto, con el tamaño anotado. En el entorno local: capturas a 360 px con emulación de dispositivo y en escritorio de la pantalla cargada, con un `400` del WhatsApp y con «Datos guardados»; un `OPERATOR` ficticio no ve la entrada del menú y, si abre la ruta, ve el aviso del 403; `curl` al `GET` público trae lo guardado | Ninguna |
| 5 | Comprobar CA1 a CA11, actualizar `API.md` (las dos rutas y su permiso), `DICCIONARIO_DATOS.md` (la tabla `NEGOCIO`) y `EXPLICACION_SISTEMA.md` (900 palabras o menos); correr la búsqueda de RNF-28 sobre `backend/` y `frontend/` (D47) y la de CA9 sobre el diff (números de celular y direcciones que no sean los ficticios de este plan); proponer el PR y el texto para `valida-resultado`, con CA1 a CA3 de la spec | El informe de CA1 a CA11 en el PR y en `decisiones.md` | Cada CA con su evidencia; `git grep -nE '3[0-9]{9}'` en el diff solo con `3105550142`; en `backend/` y `frontend/`, la calle y el barrio del nombre del repositorio no aparecen fuera del nombre público de `V2` | `git push` y el PR los hace el dueño |

## Avance

- [x] 1. Medir el punto de partida sin cambiar nada
  > 2026-12-11, sobre `98cebda`. Igual a la línea base: `clean verify` con 46 pruebas, 0 fallos, 0 `[WARNING]` y jar de 65.357.896 bytes; `lint` con 0 errores y 10 avisos; `build` de 396,42 kB. `git status --short` limpio.
  > Prueba temporal, ya borrada: en H2 modo PostgreSQL, una tabla con `ID integer NOT NULL CHECK (ID = 1)` acepta la fila 1 y rechaza un `INSERT` con `ID = 2`, otra fila 1, un `UPDATE` del `ID` a 2 y un nombre de 81 caracteres en `varchar(80)`; queda una fila. `/actuator/health` con un token inválido da 200: en una ruta pública el filtro JWT sigue sin sesión.
  > La prueba de 401 de todas las rutas excluye por patrón (`patron.equals("/api/auth/login")`), sin mirar el método. El paso 3 excluye `GET /api/public/negocio`; `PUT /api/negocio` es otro patrón y queda probado.
  > OJO para el paso 5: `DICCIONARIO_DATOS.md` está desactualizado desde la poda: lista `PISO`, `ZONA`, `ESPACIO`, `TICKET`, `RESERVA`, `PAGO` e `INCIDENTE`, dice PostgreSQL 17 y su título lleva un emoji.
- [x] 2. Crear la tabla y su entidad
  > 2026-12-12, sobre `333b13e`. `V2__negocio.sql` aprobada por el dueño, con las cuatro columnas de auditoría de `V1` (decisión del dueño: guardan el último cambio, no un historial; spec v0.3). `Negocio` extiende `Auditable`, con `ID` asignado (`ID_UNICO = 1`) y sin generación; `NegocioRepository` sin consultas propias.
  > `clean verify`: 48 pruebas (2 de `NegocioTablaTest`: una sola fila con el nombre público y lo demás vacío, y la base rechaza `ID = 2`), 0 fallos, 0 `[WARNING]`; jar de 65.360.653 bytes (2.757 más). `lint` con 10 avisos y `build` de 396,42 kB, igual. 57 líneas en `main` (migración, entidad y repositorio) y 37 de pruebas.
  > Prueba de la prueba: la primera versión mandaba el `INSERT` sin esquema y falló con `BadSqlGrammarException`, no con la violación del `CHECK`; `JdbcTemplate` no usa el `default_schema` de JPA. Va con `parqueadero.NEGOCIO`.
  > PostgreSQL 18 desechable (`bsm18-paso2-db`, puerto 5437, `db/roles.sql`, claves al azar sin mostrar): el jar arrancó con Flyway aplicando `V1` y `V2` y `validate` en verde (116 s); como `app`, `SELECT` y `UPDATE` de la fila pasan, el `INSERT` con `ID = 2` lo rechaza `negocio_id_check` y el `DELETE` da «permission denied» (RN-10). El jar se detuvo por su PID y el contenedor se borró con su volumen.
- [x] 3. Abrir la lectura pública y la edición del `ADMIN`
  > 2026-12-12, sobre `398ba49`. Aprobados por el dueño: en `SecurityConfig`, `permitAll` solo para `GET /api/public/**`; `Modulo.CONFIGURACION`, y en `Permisos` solo el comentario (el `OPERATOR` no lo nombra). `NegocioController` (`GET /api/public/negocio`, `PUT /api/negocio` con `puede(CONFIGURACION, ACTUALIZAR)`), `NegocioService` y los DTO en `dto/negocioDTO/`. Condición del dueño: la prueba de 401 excluye solo `GET /api/public/negocio`, por ruta y método exactos.
  > `clean verify`: 56 pruebas (8 de `NegocioApiTest`: CS-11, token inválido en la lectura, `PUT` sin token con cuerpo válido y vacío, `OPERATOR` 403, `ADMIN` 200 con auditoría, `POST` y `DELETE` 401, siete 400 por campo, vacío a `null`, texto tal cual), 0 fallos, 0 `[WARNING]`; jar de 65.367.595 bytes. `lint` con 10 avisos y `build` de 396,42 kB, igual. `@RequestBody` sin `@Valid`: vacío. 126 líneas agregadas y 2 quitadas en `main`, más 173 de pruebas.
  > Prueba de la prueba: sin la excepción exacta, la prueba de 401 falla con `GET /api/public/negocio -> 200`; con la regla abierta a todos los métodos, el `POST` sin token da 405 y no 401. Se restauró y se volvió a correr `clean verify`.
  > OJO para el paso 4: el CORS del `GET` público desde `http://localhost:4200` no tiene prueba propia; se mira en el navegador con la pantalla.
- [x] 4. Construir la pantalla
  > 2026-12-12, sobre `5e1b0b1`. `Negocio` en `models.ts`; `getNegocio` y `updateNegocio` en `api.service.ts`; `pages/configuracion/` con el formulario del boceto; la ruta `/admin/configuracion`; la entrada del menú solo para el `ADMIN`, con un ícono nuevo en `shared/icons` (salen `baseAttrs` y `FeatureIconComponent`, sin uso). Pedido del dueño: `laLecturaPublicaSigueElCors` en `NegocioApiTest` (con `Origin` del frontend trae `Access-Control-Allow-Origin`; con otro origen, no).
  > `clean verify`: 57 pruebas, 0 fallos, 0 `[WARNING]`; jar igual (65.367.595 bytes). `lint` con 0 errores y 9 avisos (antes 10); `build` de 402,55 kB (antes 396,42) sin aviso de presupuesto. 151 líneas agregadas y 16 quitadas en el frontend, más 12 de prueba.
  > Prueba de la prueba del CORS: con `-Dcors.origenes=https://otro-origen.test`, el `GET` desde el origen del frontend da 403 y la prueba falla.
  > Entorno local (`bsm18-paso4-db` en el 5437 con `db/roles.sql`, jar en el 8080, `ng serve` en el 4200, un `ADMIN` y un `OPERATOR` ficticios por SQL, claves al azar sin mostrar). Recorrido con Chrome sin ventana y emulación de dispositivo (360 × 780 móvil y 1366 × 800), entrando por el formulario de login: el `ADMIN` ve la entrada del menú, la pantalla carga, un WhatsApp `+57 310 555` muestra el motivo bajo el campo y guardar muestra «Datos guardados»; el `OPERATOR` no ve la entrada y, al guardar en la ruta, ve «Solo el administrador puede cambiar la configuración del negocio.». Sin desborde en ninguna captura. `curl` al `GET` público trae lo guardado y el navegador lo leyó desde el 4200 (CORS). Al final, cada proceso se detuvo por su PID y el contenedor se borró con su volumen.
  > OJO: la app usa rutas con `#` (`withHashLocation`); el recorrido abre `/#/login`. El `ng serve` lanzado con `npx` deja un hijo que sigue en el 4200 al detener el `npx`: se detiene por el PID que da `lsof`.
- [x] 5. Comprobar los criterios y proponer el PR
  > 2026-12-12, sobre `bf2760e`. CA1 a CA11 cumplen. `DICCIONARIO_DATOS.md` reescrito con las tablas de `V1` y `V2` (PostgreSQL 18, sin las siete viejas ni el emoji); `API.md` con la sección «Negocio»; `EXPLICACION_SISTEMA.md` v0.5 en 900 palabras (antes 918). RNF-28 (D47): nada en los archivos del diff. CA9: el único celular es `3105550142`, con sus variantes mal formadas de las pruebas.
  > `clean verify`: 57 pruebas, 0 fallos, 0 `[WARNING]`; jar igual (65.367.595 bytes). `lint` con 0 errores y 9 avisos; `build` de 402,55 kB. Sin cambios de código.

## El paso más riesgoso

El 3, por la regla nueva de `SecurityConfig`. Es la primera ruta pública de la API. Si el patrón queda más ancho de lo debido (`/api/public/**` para cualquier método, o un `permitAll` antes de la regla de `register`), un `PUT` sin token podría llegar al controlador, y solo lo pararía el `@PreAuthorize`. Por eso la regla nombra el método `GET`, la prueba manda `PUT`, `POST` y `DELETE` sin token, y la prueba de 401 de todas las rutas solo excluye esa ruta y ese método. Si sale mal, se ve en esas pruebas antes del commit; la regla no se afloja para que pasen.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 1 | H2 no acepta el `CHECK` o lo ignora, y la prueba de la fila única pasa en H2 por la razón equivocada | La prueba temporal inserta `ID = 2` sin error; se pregunta antes de escribir `V2` |
| 2 | La entidad no coincide con la tabla (nombres en mayúscula, largo de las columnas) | `validate` falla al arrancar el contexto en `clean verify` |
| 2 | `app` no recibe los permisos porque la tabla la creó otro rol que `migrador` | En la PostgreSQL desechable, el `UPDATE` como `app` da «permission denied» |
| 3 | La validación corre antes que la autorización, y un `PUT` inválido sin token da 400 y no 401 (como `register` en BSM-17) | La prueba del `PUT` sin token falla; se pide sesión en `SecurityConfig` para `/api/negocio` |
| 3 | El CORS rechaza el `GET` público desde el origen del frontend | El preflight o el `GET` con `Origin` da 403 en MockMvc o en el navegador local |
| 4 | El `400` sale arriba de la página y no bajo el campo, o queda fuera de la vista a 360 px | La captura a 360 px con el error no lo muestra junto al campo |

## Qué se entrega al final

- La rama `feat/BSM_18_CONFIGURACION_DEL_NEGOCIO` con los commits de la spec y de este plan, uno por cada paso de 2 a 4 y uno de documentos en el 5, todos a nombre del dueño.
- `V2__negocio.sql`, la entidad, el servicio, el controlador, los DTO y la pantalla de Configuración.
- Las pruebas nuevas: integración de la tabla (fila única), CS-11, validación (CA7), las celdas de `CONFIGURACION` y la prueba de 401 de todas las rutas ajustada.
- Un PR a `develop`, `feat(backend): configuracion del negocio BSM-18`, con la plantilla y el informe de CA1 a CA11.
- El texto para validar el resultado en una sesión nueva con `valida-resultado`.
