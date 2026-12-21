# Plan de Quitar las tablas viejas (I3, BSM-22)

**Estado:** v0.1 · 2026-12-21 · plan de [`03-quitar-tablas-viejas.md`](./03-quitar-tablas-viejas.md) v0.1 · sin boceto: no hay pantalla · las aprobaciones de abajo (CA4) esperan el «apruebo» del dueño; hasta entonces no existe `V5` ni se toca `db/roles.sql`
**Depende de:** [`03-quitar-tablas-viejas.md`](./03-quitar-tablas-viejas.md), [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.45 (RN-10, RNF-26 a RNF-28, D42, D43, D53(1), D53(10)) y [`00-cd-heroku.md`](./00-cd-heroku.md), 4.4.

Un paso por vez, con `ejecuta-plan`. Cada paso termina con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde, su casilla marcada aquí y lo aprendido en `docs/decisiones.md`, BSM-22. Cada paso deja su commit, a nombre del dueño y sin firma; el `git push` y el PR los hace el dueño, y la sesión no toca Neon, Heroku ni Vercel.

## Aprobaciones que pide este plan (CA4)

Todas juntas, para un solo «apruebo». Mientras no lleguen, el paso 2 no empieza.

**1. Contenido completo de `backend/src/main/resources/db/migration/V5__quitar_tablas_viejas.sql`:**

```sql
-- Quita las tablas del sistema genérico (V1) que BSM-20 y BSM-21 dejaron sin uso (D53(1), D53(10)).
-- El jar de la release anterior ya no las nombra; el de antes de BSM-20 todavía lee TARIFA, por eso esta migración
-- se fusiona solo con esa release en verde en Heroku (specs/00-cd-heroku.md, 4.4).
-- Sin CASCADE: si algo más dependiera de ellas, la migración falla en lugar de borrar de más.
-- ABONO apunta a VEHICULO y a USUARIO; VEHICULO, a USUARIO, que se queda. Por eso ABONO va primero.

DROP TABLE ABONO;
DROP TABLE VEHICULO;
DROP TABLE TARIFA;
```

Las llaves foráneas reales de `V1` a `V4` son seis y ninguna apunta a estas tablas desde fuera: `FK_VEHICULO_USUARIO`, `FK_ABONO_USUARIO` y `FK_ABONO_VEHICULO` (`V1`), y `FK_MOTO_CLIENTE`, `FK_PLAN_MOTO_MOTO` y `FK_PRECIO_PROPIO_MOTO` (`V3` y `V4`). Con ese orden, `TARIFA` no tiene nada que la ligue.

**2. `db/roles.sql`: sin cambios.** `migrador` es dueño de las tablas y las quita; `app` sigue con `SELECT`, `INSERT` y `UPDATE` por privilegios por omisión y sin `DELETE` ni DDL (RN-10, D42(3), D43(1)). Quitar una tabla no toca ningún privilegio. El paso 3 lo comprueba con `app`.

**3. Archivos de `docs/` que se actualizan:**

- `DICCIONARIO_DATOS.md`: salen las tres tablas de la lista y de sus secciones, las tres relaciones con `VEHICULO` y `ABONO`, la frase de «siguen en la base» y la nota de que `TARIFA` no se relaciona.
- `MODELO_DOMINIO.md`: `TARIFA` y `ABONO` dejan de presentarse como parte del modelo vigente.
- `PLAN_DESARROLLO.md`: I3 pasa a terminada cuando BSM-22 está desplegada; mientras tanto, queda «en la rama».
- `decisiones.md`: la entrada de BSM-22.
- No cambian `API.md`, `BACKEND.md` ni `EXPLICACION_SISTEMA.md`: ninguno nombra las tablas (el paso 1 lo confirma con `grep`).

**4. Sin dependencias nuevas, sin borrar archivos y sin tocar `.github/workflows/`.** El único cambio de esquema es `V5`.

## Línea base

Se mide en el paso 1; no se estima. La última conocida es la de BSM-21: `clean verify` con 127 pruebas, 0 fallos, 0 `[WARNING]`.

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo |
|---|------|-------------|---------------------------|
| 1 | Medir el punto de partida sin cambiar nada: `clean verify`, `lint` y `build`; buscar las tres tablas y sus clases viejas en `backend/`, `frontend/`, `db/`, `scripts/`, `.github/` y `docs/` | Cifras de la línea base y la lista de lo que nombra las tablas | Solo `V1`, `V3` y `V4` (comentarios) y los documentos de 3 las nombran; ninguna entidad, consulta ni ruta |
| 2 | Escribir `V5` aprobada y una prueba que falle si las tablas vuelven: sobre H2, con `V1` a `V5` aplicadas, `information_schema` no lista `VEHICULO`, `TARIFA` ni `ABONO` y sí `USUARIO`, `CLIENTE`, `MOTO`, `PLAN_MOTO`, `PRECIO`, `PRECIO_PROPIO` y `NEGOCIO` | `V5__quitar_tablas_viejas.sql` y su prueba | `clean verify` en verde, con una prueba más que la línea base y sin `[WARNING]` nuevos; la prueba en rojo si se quita una línea de `V5` |
| 3 | Comprobar sobre PostgreSQL 18 desechable con `scripts/entorno-prueba.sh`, sin guiones nuevos: `V1` a `V5`; con `app`, `DELETE`, `DROP` y `ALTER` rechazados; el jar de `develop` (copia de trabajo aparte, sin esta rama) contra esa base: `health` `UP`, inicio de sesión, `GET /api/clientes` y `GET /api/precios` en `200` | Las cifras de CA5 a CA7 | Las tres tablas ausentes y las demás con sus filas; `app` rechazado en los tres; el jar arranca y responde; solo se apaga lo que se levantó, por su PID |
| 4 | Poner los documentos al día (aprobación 3) | Los cuatro archivos de `docs/` | `grep` de las tres tablas en `docs/` solo da `legado/`, `decisiones.md`, specs y planes históricos y el análisis; `EXPLICACION_SISTEMA.md` sigue en 900 palabras |
| 5 | Cerrar: informe de CA1 a CA10, texto del PR y texto para validar en una sesión nueva, fuera del repositorio | `/home/breiner/yourparking-boceto-BSM-22/` con `pr-BSM-22.md`, `valida-BSM-22.md` y los tres comandos del conteo para Neon | Cada CA con su valor obtenido; el PR con título `chore(db): quitar tablas viejas VEHICULO, ABONO y TARIFA BSM-22` |

## El paso más riesgoso

El paso 3, el jar de `develop` contra la base con `V5`. Es la única prueba de que el rollback de Heroku sirve después de esta migración (4.1 de la spec). Si el jar no arranca porque algo todavía nombra una de las tablas, `V5` no se fusiona: se vuelve al paso 1 y se busca qué la usa. No se arregla quitando la migración a medias.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 1 | Algo fuera de las migraciones nombra una tabla | El `grep` da una ruta que no es de las esperadas |
| 2 | H2 acepta lo que PostgreSQL rechaza, o la prueba pasa aunque `V5` falte | `V5` falla en el paso 3; la prueba sigue en verde al quitar una línea de `V5` |
| 3 | El jar de `develop` toma `V5` de esta rama por error | El jar trae `V5` en su carpeta de migraciones, no solo `V1` a `V4` |
| 3 | Queda un proceso o contenedor de la prueba encendido | `ps` y `docker ps` muestran algo que esta sesión levantó |
| 4 | Un documento queda con una relación a una tabla que ya no existe | El `grep` del paso 4 da una ruta inesperada |

## Qué se entrega al final

- La rama `chore/BSM_22_QUITAR_TABLAS_VIEJAS` con un commit por paso, sin pushear.
- Un informe de CA1 a CA10 con el valor obtenido de cada uno; CA10 queda para el dueño.
- El texto del PR, el texto para validar en una sesión nueva y los tres comandos del conteo para pegar en Neon, sin comentarios.
- Lo que la IA decidió sin preguntar, dicho al final.
- Pendiente del dueño, antes de fusionar: la release de `develop` a `main` en verde en Heroku y el conteo de filas en Neon (CA10).

## Registro de pasos

- [x] 1. Punto de partida. `clean verify`: 127 pruebas, 0 fallos, 0 `[WARNING]`, jar de 65.447.448 bytes. `lint`: 0 errores y 7 avisos. `build`: 455,52 kB. El `grep` de las tres tablas da solo `V1`, `V3` y `V4` (comentarios) y documentos.
- [x] 2. `V5` y `TablasViejasTest`. `clean verify`: 129 pruebas (dos nuevas), 0 fallos, 0 `[WARNING]`. Quitando `DROP TABLE TARIFA` de `V5`, la prueba falla y nombra `TARIFA`; con `V5` restaurada, en verde. El frontend no cambió: `lint` y `build` quedan como en el paso 1.
  > Pasaron dos pruebas y no una (las que nombra el plan: que las tres ya no estén y que las de la app sigan).
- [x] 3. PostgreSQL 18 desechable con `scripts/entorno-prueba.sh`. Flyway aplicó `V1` a `V5`, todas con éxito. Tablas del esquema: `cliente`, `moto`, `negocio`, `plan_moto`, `precio`, `precio_propio`, `usuario` y `flyway_schema_history`; `vehiculo`, `tarifa` y `abono` ya no existen. `USUARIO` conservó sus 2 filas. Con `SET ROLE app`: `DELETE` dio «permission denied for table»; `DROP TABLE` y `ALTER TABLE`, «must be owner of table»; `CREATE TABLE`, «permission denied for schema»; `SELECT` y `UPDATE`, bien.
  > El jar de `develop` (a2ddd03, 65.447.448 bytes, sin `V5` en su carpeta de migraciones, construido en una copia de trabajo aparte) arrancó contra esa base en 63 s: `health` `UP`, inicio de sesión, `GET /api/clientes`, `GET /api/precios` y `GET /api/public/tarifas` en `200`. Flyway avisó que el esquema está en la versión 5, más nueva que la última que conoce, y siguió: es el comportamiento que necesita el rollback (4.4). Se apagó por su PID (30902) y `detener` quitó la API, el frontend y el contenedor; sin puertos 8080, 8081 ni 4200 abiertos, sin contenedores y con la copia de trabajo quitada.
  > Se usó `SET ROLE app` desde el dueño del contenedor para probar privilegios, en vez de abrir una sesión con la clave de `app`, porque `entorno-prueba.sh` no guarda esa clave. Los privilegios son los mismos. Para arrancar el jar de `develop` se pusieron claves nuevas a `migrador` y `app` en esa base desechable.
- [x] 4. Documentos. `DICCIONARIO_DATOS.md`: salen las secciones `VEHICULO`, `TARIFA` y `ABONO`, sus tres filas del resumen, las tres relaciones y la frase de «siguen en la base» (54 líneas menos). `MODELO_DOMINIO.md`: las entidades 2, 3 y 5 pasan a `CLIENTE`, `MOTO`, `PLAN_MOTO` y `PRECIO`/`PRECIO_PROPIO`, las relaciones son las de `V3` y `V4`, la composición habla de `Cliente` y `Moto` y sale la sección de herencia de `Vehicle` con su fila de la tabla. `PLAN_DESARROLLO.md` v0.36: BSM-22 «hecha en su rama» hasta el despliegue. `grep` de las tres tablas en `docs/`, sin `legado/`, `decisiones.md`, el análisis ni las specs: solo la fila de I3 de `PLAN_DESARROLLO.md` (el nombre del encargo) y la frase nueva del diccionario. `API.md`, `BACKEND.md`, `FRONTEND.md`, `DEPLOYMENT.md`, `README.md` y `EXPLICACION_SISTEMA.md` no las nombran; esta última sigue en 900 palabras.
  > `MODELO_DOMINIO.md` traía también `Vehicle`, `Car` y `Motorcycle`; salieron con la tabla `VEHICULO`, porque sin ella no tenían ejemplo que explicar. Quedan sin tocar la entidad `OPERADOR/EMPLEADO` y el ejemplo de `Role` con `USER`, que ya estaban desfasados antes de BSM-22 y son de I9.
- [x] 5. Cierre. Informe de criterios abajo; texto del PR, texto para validar y los tres comandos del conteo para Neon, fuera del repositorio.

## Informe de criterios

| CA | Qué se miró | Valor obtenido | Cuadra |
|----|-------------|----------------|--------|
| 1 | Cada viñeta y caso borde de la spec cita requisito o decisión | Leída de punta a punta: todas citan D53(1), D53(10), D42, D43, RN-10, RNF-26 o 4.4 | sí |
| 2 | Sin datos reales ni contradicciones con el análisis | `git diff develop`: ocho archivos, ningún `.env` ni `data/`, sin claves ni correos; las claves del entorno de prueba se generaron y se desecharon | sí |
| 3 | Una página (D40) | 814 palabras de 900 | sí |
| 4 | El dueño aprobó `V5` y que `db/roles.sql` no cambia | «Apruebo … V5 tal como la mostraste … db/roles.sql sin cambios» (2026-12-21) | sí |
| 5 | `V1` a `V5` sobre PostgreSQL 18; las tres tablas ausentes; las de la app con sus filas | 5 migraciones con éxito; `vehiculo`, `tarifa` y `abono` ausentes; `cliente`, `moto`, `negocio`, `plan_moto`, `precio`, `precio_propio` y `usuario` presentes, `usuario` con sus 2 filas | sí |
| 6 | El jar de `develop` arranca con `V5` | Arrancó en 63 s: `health` `UP`, inicio de sesión, `/api/clientes`, `/api/precios` y `/api/public/tarifas` en `200` | sí |
| 7 | `app` no borra ni altera | `DELETE`: permission denied; `DROP` y `ALTER`: must be owner; `CREATE`: permission denied for schema | sí |
| 8 | `clean verify`, `lint` y `build` | 129 pruebas (127 + 2), 0 fallos, 0 `[WARNING]`; jar de 65.448.098 bytes (65.447.448 en la línea base); `lint` 0 errores y 7 avisos; `build` 455,52 kB | sí |
| 9 | Ninguna referencia fuera de migraciones viejas, decisiones y documentos históricos | `grep` de las tres tablas y de `Vehicle`, `Subscription` y `Rate` en `backend/src`, `frontend/src`, `db`, `scripts` y `.github`: solo `V1`, `V3`, `V4`, `V5` y `TablasViejasTest` | sí |
| 10 | El dueño confirmó la release en verde y entregó el conteo de Neon | Pendiente del dueño; no se toca Neon ni Heroku desde la sesión | pendiente |
