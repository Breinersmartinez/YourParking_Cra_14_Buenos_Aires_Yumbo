# Plan de esquemas, roles y Flyway de I0

**Estado:** v0.2 · 2026-12-02 · plan de [`00-esquemas-bd.md`](./00-esquemas-bd.md) v0.4 · rama `feat/BSM_06_ESQUEMAS_Y_FLYWAY` · los 7 pasos hechos (PR #68); corrige `run.sh` y agrega el CORS con lo que encontró el paso 1 (respuesta 4); la v0.4 ya está validada («sirve», validación 3)
**Depende de:** [`00-esquemas-bd.md`](./00-esquemas-bd.md) v0.4, [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.31 (RN-10, RNF-16, RNF-19, RNF-25, RNF-26, D39, D42 y D43), [`PLAN_DESARROLLO.md`](../PLAN_DESARROLLO.md) v0.22 y las pruebas del dueño en Neon (`docs/decisiones.md`, BSM-06).

Un paso por sesión, con `ejecuta-plan`. Cada paso termina con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde. Después, la sesión propone el commit y el dueño lo corre. Si un paso choca con algo que la spec no dice, se detiene y pregunta (AGENTS.md). La IA no se conecta a Neon: lo que pasa en Neon lo hace y lo cuenta el dueño.

## Supuestos que este plan da por ciertos

- La poda dejó cuatro entidades: `User` (`USUARIO`), `Vehicle` (`VEHICULO`), `Rate` (`TARIFA`) y `Subscription` (`ABONO`). `V1` crea esas cuatro tablas y nada más (D42(4)). Solo `TARIFA` y `ABONO` tienen llave `IDENTITY`.
- La Neon de producción solo tiene datos de prueba (D42(4)). Mientras el paso 6 y el siguiente despliegue no estén hechos, nadie usa la API desplegada: el cuaderno sigue (RNF-05).
- La spec v0.4 (`ce827e0`) ya dice PostgreSQL 18 en Docker (respuesta 1). Una sesión nueva la valida con `valida-resultado` antes del paso 4; si no sirve, el paso 4 no empieza.
- Spring Boot maneja la versión de Flyway: las dos dependencias van sin `<version>`. El padre 3.5.15 trae Flyway 11.7.2 (paso 1).

## Línea base (2026-12-02, commit `9c066eb`, medida al escribir el plan)

| Comando | Resultado |
|---|---|
| `./mvnw -B clean verify` | BUILD SUCCESS; 1 prueba (`contextLoads`), 0 fallos; 0 líneas `[WARNING]`; jar de 64.987.058 bytes |
| `npm run lint` | 0 errores y 12 avisos |
| `npm run build` | sin errores; inicial 394,29 kB; sin aviso de presupuesto |

Son las cifras con que cerró la poda (BSM-04, paso 7).

## Bloque de CA4

El paso 4 lo corre como `app` en Docker, por el socket local del contenedor (sin clave y sin leer `.env`). El paso 5 lo pega el dueño en `psql`, conectado como `app` a la rama de prueba.

```sql
SELECT current_user;
INSERT INTO parqueadero.TARIFA (TIPO_VEHICULO) VALUES ('MOTO');
SELECT ID_TARIFA, TIPO_VEHICULO FROM parqueadero.TARIFA;
UPDATE parqueadero.TARIFA SET TIPO_VEHICULO = 'MOTO' WHERE TIPO_VEHICULO = 'MOTO';
DELETE FROM parqueadero.TARIFA;
TRUNCATE parqueadero.TARIFA;
CREATE TABLE parqueadero.prueba (id int);
CREATE TABLE public.prueba (id int);
CREATE TEMP TABLE prueba_temporal (id int);
```

En Docker, con el bloque guardado como `bloque-ca4.sql` en el espacio temporal de la sesión (no se versiona):

```sh
docker exec -i yp-db sh -c 'psql -U app -d "$POSTGRES_DB"' < bloque-ca4.sql
```

Se espera: `app`; `INSERT 0 1`; la fila con su `ID_TARIFA`; `UPDATE 1`; y `permission denied` en `DELETE`, `TRUNCATE` y los dos `CREATE TABLE`. Si el `INSERT` falla con `permission denied for sequence`, `db/roles.sql` gana el `USAGE` en las secuencias y el bloque se repite desde una base vacía; si pasa, el `USAGE` no entra (D43(1)). El resultado de `CREATE TEMP TABLE` se anota sin cambiar nada: es la observación 4 de la validación 2, y CA4 no la pide.

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo | Aprobación del dueño |
|---|------|-------------|---------------------------|----------------------|
| 1 | Medir el punto de partida sin cambiar nada: los tres comandos; `docker-compose.yml`, `run.sh`, `.env.example` (solo nombres) y las dos `application.properties`; las cuatro entidades y sus columnas; los `delete` de controladores, servicios, `VehicleRepository` y `api.service.ts`; la versión de Flyway que fija el padre de Spring Boot (`./mvnw -B -q help:evaluate -Dexpression=flyway.version -DforceStdout`) | Las cifras y el inventario en `docs/decisiones.md` | Las cifras de la línea base, o la diferencia explicada; `git status --short` vacío. El inventario de `delete` coincide con el de la respuesta 2. Si algo está en rojo, el plan se detiene | Ninguna |
| 2 | Quitar los `DELETE` físicos (D42(7), respuesta 2): en el backend, los cuatro `@DeleteMapping`, `deleteUser`, `deleteRate`, `deleteSubscription`, `VehicleService.delete` y `deleteByPlate`; en el frontend, el botón «Eliminar» y su `remove` en Vehículos, Tarifas y Usuarios, y los cuatro `remove…` de `api.service.ts`; en `docs/API.md`, las cuatro filas `DELETE`; en `SecurityConfig`, `"DELETE"` sale de `setAllowedMethods`, después de leer RNF-13 a RNF-19 (respuesta 4) | Backend y frontend sin borrado físico | Los tres comandos en verde; `grep -rnE '\.delete\(\|deleteBy\|deleteAll\|@DeleteMapping\|"DELETE"' backend/src/main` vacío; `grep -rnE 'http\.delete\|remove(User\|Vehicle\|Rate\|Subscription)\|Eliminar' frontend/src/app` vacío; criterio de D43(10) (observación 3): `grep -rnE '@ManyToMany\|@ElementCollection\|orphanRemoval' backend/src/main` vacío; `lint` sin avisos nuevos | Ninguna en AGENTS.md (no se borran archivos); lo que ve el usuario ya lo decidió el dueño (respuesta 2) |
| 3 | Agregar Flyway y `V1` probados en H2: `flyway-core` y `flyway-database-postgresql` en `pom.xml`; `src/main/resources/db/migration/V1__tablas_iniciales.sql` con las cuatro tablas, escrito a partir del DDL que Hibernate genera para PostgreSQL (la propiedad que lo genera no se queda), en DDL simple que corra en H2 y PostgreSQL (D43(5)); en `main`, `spring.flyway.user` y `spring.flyway.password` con `${USER_NAME_MIGRADOR}` y `${PASSWORD_DB_MIGRADOR}`, `spring.flyway.default-schema` y `hibernate.default_schema` en `parqueadero`, `ddl-auto=validate` (D43(3), D43(4)); en `test`, el mismo esquema y `validate` en lugar de `create-drop` | Flyway y `V1`; las pruebas corren la migración | `clean verify` en verde, y su registro dice que aplicó 1 migración al esquema `PARQUEADERO` y no trae errores de validación de Hibernate; 0 `[WARNING]` nuevos; las propiedades de `main` solo nombran variables (`${…}`); se anota el tamaño nuevo del jar | Una para las dos dependencias y otra para el contenido de `V1` (cambiar el esquema), antes de escribirlo (observación 6) |
| 4 | Escribir `db/roles.sql` y probar todo en Docker: roles `migrador` y `app` con `LOGIN` sin clave; `GRANT migrador TO CURRENT_USER WITH SET TRUE` (D43(12)); `CREATE SCHEMA parqueadero AUTHORIZATION migrador`; `USAGE` en el esquema y privilegios por omisión del migrador con `SELECT`, `INSERT` y `UPDATE` en las tablas (D43(1)). En el compose: `postgres:18-alpine` con el montaje que pida esa imagen, `db/roles.sql` en lugar de `db/parking_management.sql` (D43(16)), y sin claves por omisión: `POSTGRES_PASSWORD`, `USER_NAME`, `PASSWORD_DB`, `USER_NAME_MIGRADOR`, `PASSWORD_DB_MIGRADOR` y `TOKEN_JWT` con `${VAR:?mensaje}` (D43(7)); `.env.example` gana los cuatro nombres nuevos, sin leer valores; `run.sh` pierde `parking123` (línea 454) y la comparación con la `TOKEN_JWT` de omisión del compose, que queda sin uso; conserva la `TOKEN_JWT` al azar de `.run/jwt.secret`, que no se versiona; y, como el compose, exige `USER_NAME`, `PASSWORD_DB`, `USER_NAME_MIGRADOR` y `PASSWORD_DB_MIGRADOR` y se detiene diciendo cuál falta, en lugar de conectar la API con `POSTGRES_USER` (D42(3)). El dueño corre `make clean`, levanta la base, pone `\password migrador` y `\password app` con `make db-shell`, las copia a su `.env` y levanta la API dos veces | Roles, compose y API funcionando con `app` en Docker | Sin `.env`: `env -i PATH="$PATH" HOME="$HOME" docker compose --env-file /dev/null config -q` sale con error y nombra la variable que falta; `bash -n run.sh` sale con 0 y el dueño ve que `run.sh` sin `USER_NAME` se detiene y lo dice. Con `.env`: `docker logs yp-db` muestra `01-roles.sql` sin `ERROR`; el bloque de CA4 da lo esperado y decide el `USAGE` en las secuencias; `\dn+` muestra `parqueadero` con dueño `migrador` y `\dt public.*`, nada; CA6: el primer arranque aplica `V1`, el segundo dice que no hay migración pendiente, `flyway_schema_history` tiene 1 fila con `success` en verdadero y `/actuator/health` da 200. El dueño entra a Vehículos, Tarifas y Usuarios, no ve «Eliminar» y «Deshabilitar» funciona. Se anota si `\du` del psql 18 muestra las membresías o si hace falta `\drg` (CA5) | Una para cambiar el esquema de la base local (`db/roles.sql` y compose) y para `make clean`, que borra el volumen con los usuarios de prueba de BSM-04 |
| 5 | Escribir la sección «Base de datos» de `docs/DEPLOYMENT.md` (4.2, 4.4, los pasos de Docker y de Neon, el borrado de las tablas de `public` y las consultas de CA5; ajustar ahí las tablas de variables y la fila del compose) y que el dueño la siga solo en la rama de prueba `prueba-esquemas` de Neon, creada desde la principal: `\dt public.*`, borrar esas tablas sin `CASCADE` (observación 1), correr `db/roles.sql` como dueño de la base, `\password` de los dos roles, la API local contra la rama (URL directa, sin `-pooler`) dos veces, y el bloque de CA4 como `app` | La sección de `DEPLOYMENT.md` y el informe del dueño sobre la rama | CA4 con el bloque, como en Docker; CA5: `SELECT version();` de 15 o más, `\dn+` con `parqueadero` a nombre de `migrador`, `\dt public.*` sin tablas, y `migrador` y `app` fuera de `neon_superuser` (con `\du` o `\drg`, según el paso 4); CA6: dos arranques como en Docker; CA8: el dueño no tuvo que salirse de la sección. Si tuvo que hacerlo, se corrige la sección y se repite en la rama. La lista de tablas de `\dt public.*` queda anotada para el paso 6 | Una para cambiar el esquema de la rama de prueba (borrar sus tablas de `public` y crear los roles) |
| 6 | Pasar la Neon de producción: el dueño sigue la misma sección en la rama principal: `\dt public.*` (la misma lista del paso 5), borrar esas tablas (D43(8)), `db/roles.sql`, `ALTER ROLE … WITH PASSWORD` con claves distintas a las de la rama (Neon rechaza `\password`, paso 5), y en Heroku `URL_DB` directa y las cuatro variables de 4.4. En el repo, `git mv db/parking_management.sql docs/legado/` y ajustar sus enlaces (D43(9)) | Producción con el esquema vacío y los roles; el SQL viejo en `docs/legado/` | Las consultas de CA5 en la principal dan lo mismo que en la rama; `heroku config --app yourparking-cra14-buenos-aires` muestra los nombres de 4.4 (el dueño no pega los valores); `git grep -n 'parking_management.sql' -- ':!docs/legado' ':!docs/specs' ':!docs/decisiones.md'` sin resultados | Una para borrar las tablas de `public` y crear los roles en producción, y otra para cambiar las variables de Heroku. El `git mv` no la pide; la sesión lo dice (BSM-04, respuesta 3) |
| 7 | Comprobar CA4 a CA8 uno por uno, correr la búsqueda de RNF-28 en los archivos tocados y proponer el PR a `develop` | El informe de CA4 a CA8 en el PR y en `docs/decisiones.md` | CA4: los resultados del bloque en Docker (paso 4) y en la rama (paso 5), línea por línea, y la decisión del `USAGE`. CA5: el paso 5. CA6: los dos arranques en Docker y en la rama. CA7: `clean verify` en verde con `V1` en H2; las búsquedas de `delete` y de D43(10) del paso 2, vacías; `grep -nE 'parking123|solo-desarrollo' docker-compose.yml run.sh .env.example backend/src/main/resources/application.properties` vacío, y `grep -nE 'PASSWORD|TOKEN_JWT' docker-compose.yml` solo da `${VAR:?…}` (la llave JWT de `src/test` es ficticia y se dice). CA8: la sección trae los dos pasos de 4.2 y las cinco variables de 4.4, y el informe del paso 5. RNF-28: las dos búsquedas de BSM-04 (respuesta 7), con `9c066eb` como base | `git push` de la rama |

## Avance

- [x] 1. Medir el punto de partida sin cambiar nada
  > 2026-12-02, sobre `0b142b8`. Igual a la línea base: `clean verify` con 1 prueba, 0 `[WARNING]` y jar de 64.987.058 bytes; `lint` con 0 errores y 12 avisos; `build` con 394,29 kB, sin aviso. Flyway 11.7.2 en el padre 3.5.15. El inventario de `delete` coincide con la respuesta 2. `git status --short` vacío.
  > OJO para el paso 2: CORS permite `DELETE` (`SecurityConfig.java:98`). Para el paso 4: `run.sh` no tiene `TOKEN_JWT` fija (la genera en `.run/jwt.secret`) y conecta la API con `POSTGRES_USER`, no con `app`. Detalle en `docs/decisiones.md`, BSM-06, paso 1.
  > Plan v0.2 (2026-12-02): el paso 2 agrega el CORS (respuesta 4) y el paso 4 corrige lo de `run.sh`.
- [x] 2. Quitar los `DELETE` físicos
  > 2026-12-02, sobre `31fe45e`. 15 archivos, 1 línea agregada y 114 quitadas: 4 `@DeleteMapping`, 5 métodos de servicio y repositorio, `"DELETE"` del CORS, 3 botones «Eliminar» con su `remove`, 4 `remove…` de `api.service.ts` y 4 filas de `docs/API.md`. Las tres búsquedas del paso dan 0 líneas.
  > `clean verify`: 1 prueba, 0 `[WARNING]`, jar de 64.986.263 bytes (795 menos). `lint`: 0 errores y 12 avisos, los mismos. `build`: 392,82 kB (1,47 kB menos), sin aviso.
  > Falta mirar en la app que «Eliminar» no aparece y «Deshabilitar» funciona: lo hace el dueño en el paso 4.
- [x] 3. Agregar Flyway y `V1` probados en H2
  > 2026-12-03, sobre `bacd511`. `flyway-core` y `flyway-database-postgresql` sin versión (11.7.2); `V1__tablas_iniciales.sql` de 74 líneas con `USUARIO`, `VEHICULO`, `TARIFA` y `ABONO`, igual al DDL de Hibernate para PostgreSQL. `clean verify`: Flyway crea `parqueadero` y aplica 1 migración en H2, Hibernate valida, 1 prueba, 0 `[WARNING]`, jar de 64.986.263 a 65.792.302 bytes. `lint` (12 avisos) y `build` (392,82 kB) sin cambios.
  > El esquema sale en minúsculas (`parqueadero`), no `PARQUEADERO` como decía la comprobación: la URL de H2 lleva `DATABASE_TO_LOWER=TRUE` para tratar los nombres como PostgreSQL. Los `@Enumerated` van como `varchar` con `CHECK` en las dos bases: H2 genera `enum` nativo, pero `validate` acepta el `varchar`. Una prueba sin `ACTIVO` falló con `missing column`, así que `validate` compara de verdad.
  > OJO para el paso 4: el `INSERT` del bloque de CA4 en `TARIFA` sirve tal cual (solo `TIPO_VEHICULO` es obligatoria).
- [x] 4. Escribir `db/roles.sql` y probar todo en Docker
  > 2026-12-03, sobre `61690a7`. `db/roles.sql` sin `USAGE` en las secuencias: `app` inserta en `TARIFA` sin él (D43(1)). Compose en `postgres:18-alpine` con el volumen en `/var/lib/postgresql`, `roles.sql` en `01-roles.sql` y seis variables con `${VAR:?…}`; `run.sh` exige las cuatro de los roles; `.env.example` con los cuatro nombres nuevos y sin `parking123` ni la `TOKEN_JWT` de omisión. `clean verify`, `lint` y `build` en verde (jar de 65.792.242 bytes, 12 avisos, 392,82 kB).
  > CA4 en Docker: `INSERT 0 1`, `UPDATE 1`, `permission denied` en `DELETE`, `TRUNCATE` y los dos `CREATE TABLE`; `CREATE TEMP TABLE` pasa (observación 4). CA6: el primer arranque aplica `V1` (la instala `migrador`), el segundo dice «up to date», 1 fila en el historial, health 200; las 10 conexiones de la API son de `app`. `\dn+`: `parqueadero` de `migrador`; `public` sin tablas. En psql 18, `\du` no muestra las membresías: se usa `\drg`. El dueño vio Vehículos, Tarifas y Usuarios sin «Eliminar», y «Deshabilitar» y «Habilitar» funcionan.
  > OJO para el paso 5: las claves van en `.env` antes del primer `make up` (el compose las exige) y `\password` usa los mismos valores; `docker restart` no relee `.env`, hace falta `make up`; `POSTGRES_PASSWORD` solo se aplica al crear la base; una `TOKEN_JWT` que no es Base64 hace que el login responda «Credenciales inválidas». Todo eso va en la sección de `DEPLOYMENT.md`.
- [x] 5. Escribir la sección «Base de datos» y seguirla en la rama de prueba
  > 2026-12-03, sin commit sobre `ff3fb12`. A pedido del dueño («hazlo»), la sesión siguió la sección en `prueba-esquemas` (creada desde `production`, base `your_parking_buenos_aires_yumbo`), así que CA8 queda para el paso 6, cuando el dueño la siga solo. `\dt public.*` no mostró tablas en ninguna de las dos bases: la lista para el paso 6 está vacía y no hubo `DROP`. `db/roles.sql` corrió sin errores.
  > CA5: PostgreSQL 18.7; `parqueadero` de `migrador` (`app=U`); `public` sin tablas; 0 filas de `migrador` o `app` en `neon_superuser`. CA6 con la API local en el puerto 8081: el primer arranque aplicó `V1` («Successfully applied 1 migration»), el segundo dijo «up to date». CA4 como `app`: lo mismo que en Docker (`INSERT 0 1`, `UPDATE 1`, `permission denied` en `DELETE`, `TRUNCATE` y los dos `CREATE TABLE`; `CREATE TEMP TABLE` pasa). Queda una fila `MOTO` en `TARIFA` de la rama.
  > OJO: Neon rechaza `\password` («Neon only supports being given plaintext passwords»); la sección usa `ALTER ROLE … WITH PASSWORD` en el `psql` de Docker con `--rm`. También se agregó cuál `dbname` usar, qué hacer si `public` no tiene tablas y `PORT=8081` en lugar de `make down`.
- [x] 6. Pasar la Neon de producción
  > 2026-12-03, sobre `589ef6a`. El dueño eligió como producción la rama `production` del proyecto de Neon `YourParking_Cra_14_Buenos_Aires_Yumbo`, base `your_parking_buenos_aires_yumbo` (PostgreSQL 18.7). Las 13 tablas viejas están en otro proyecto, `parking-management-api` (PostgreSQL 17.12), que no se tocó. En la elegida, `public` no tenía tablas, igual que en la rama: no hubo `DROP`. La sesión corrió `db/roles.sql` y puso claves nuevas, distintas de las de la rama, con `ALTER ROLE … WITH PASSWORD`.
  > CA5 en producción da lo mismo que en la rama: 18.7, `parqueadero` de `migrador` con `app=U`, `public` sin tablas, 0 filas en `neon_superuser`, y el privilegio por omisión `app=arw/migrador`. `migrador` y `app` entran con sus claves. En el repo, `git mv db/parking_management.sql docs/legado/`, con los enlaces de `BACKEND.md`, `DICCIONARIO_DATOS.md` y `README.md` ajustados, y la cabecera de `.env.example`, que todavía lo nombraba. La búsqueda del paso da 2 líneas del análisis (el punto de partida y el texto de D43(9)), que no se cambia.
  > Falta: el dueño copia `URL_DB`, `USER_NAME`, `PASSWORD_DB`, `USER_NAME_MIGRADOR`, `PASSWORD_DB_MIGRADOR` y `TOKEN_JWT` al panel de Heroku y comprueba los nombres. La CLI de Heroku tenía la sesión vencida, así que `heroku config` no se pudo correr. CA8 sigue sin cumplirse: la sesión hizo los pasos a pedido del dueño.
  > 2026-12-03, después de fusionar: el dueño puso las seis variables en el panel de Heroku y desplegó; health responde 200 (`docs/decisiones.md`, BSM-06, «Después de fusionar»). La casilla se marcó en BSM-10.
- [x] 7. Comprobar CA4 a CA8 y proponer el PR
  > 2026-12-03. El dueño subió la rama y abrió el PR #68, fusionado en `develop` como `f144e14`. El CI de `develop` quedó en verde (backend y frontend). La fusión se hizo antes de que terminara el CI del PR.
  > Fallaron dos workflows que ya fallaban antes de esta rama: el etiquetado automático, en todos los PRs recientes, y el despliegue a `dev`, por falta de `DEPLOY_HOST` y `DEPLOY_SSH_KEY` (desde el 2026-09-08).
  > 2026-12-03, sobre `1fa7557`. CA4, CA5 y CA6 salen de los pasos 4 a 6. CA7: `clean verify` en verde (1 prueba, 0 `[WARNING]`, `V1` aplicada en H2, jar de 65.792.242 bytes, igual que en el paso 4); las búsquedas de `delete` y de D43(10) no dan nada; `parking123` y `solo-desarrollo` no aparecen; en el compose, `PASSWORD` y `TOKEN_JWT` solo como `${VAR:?…}`. `lint`: 0 errores y 12 avisos; `build`: 392,82 kB.
  > RNF-28: las dos búsquedas de BSM-04 sobre los 18 archivos de `backend/` y `frontend/` cambiados desde `9c066eb` no dan nada. Sobre los demás archivos tocados que no son documentos, salen 13 separadores en `run.sh` y `Makefile` que ya estaban antes (`git diff` no agrega ninguno).
  > CA8 no se cumple como está escrito: en Neon la sección la siguió la sesión a pedido del dueño; el dueño siguió la parte de Heroku. La descripción del PR va en primera persona, con la voz del dueño, y dice quién hizo cada cosa.

## El paso más riesgoso

El paso 6. Es el único que no se deshace y el único en producción, y sus errores no se ven al terminarlo: una variable de Heroku mal puesta o una clave que no coincide aparecen recién al desplegar, con la API caída. Desde que se borran las tablas hasta ese despliegue, la API vieja tampoco funciona (respuesta 3).

Por eso el paso 5 lo ensaya completo en una copia de producción, con la misma sección de `DEPLOYMENT.md` y la misma lista de tablas, y el paso 6 no improvisa nada que no se haya hecho ahí. Si en la principal algo da distinto que en la rama (otra lista de tablas, un error de `db/roles.sql`), el dueño se detiene, no reintenta en la principal y se vuelve a la rama. Lo que se pierde al borrar son datos de prueba (D42(4)).

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 3 | Hibernate espera en H2 otro tipo que en PostgreSQL (por ejemplo, un `enum` nativo para `@Enumerated`), o `CONTRASEÑA` no pasa sin comillas en H2 | `contextLoads` falla con un error de validación del esquema; se decide entonces qué DDL corre en las dos (D43(5)) y se pregunta antes de escribir algo solo de PostgreSQL |
| 3 | Las propiedades de `test` reemplazan a las de `main`, así que las pruebas no prueban la configuración de `main` | Solo el paso 4 la prueba; por eso CA6 se mira en Docker |
| 4 | La imagen 18 guarda los datos en otra ruta y el volumen montado en `/var/lib/postgresql/data` queda sin uso o hace fallar el arranque | `docker logs yp-db` lo dice al primer arranque |
| 4 | `db/roles.sql` no corre porque el volumen ya tenía datos; el puerto 5432 está ocupado por el PostgreSQL del equipo | `docker logs yp-db` no muestra `01-roles.sql`; o la base no arranca. Se usa `make clean` y `POSTGRES_PORT=5434` |
| 4 | `app` no inserta en `TARIFA` por la secuencia | El `INSERT` del bloque de CA4 da `permission denied for sequence` (es la prueba de D43(1), no un error del plan) |
| 5 | `GRANT … TO CURRENT_USER WITH SET TRUE` no se comporta en Neon como el `GRANT` con nombre que probó el dueño | `CREATE SCHEMA` falla con SQLSTATE 42501, como en D43(12) |
| 5 | La rama tiene en `public` tablas que no están en `db/parking_management.sql`, o una vista que depende de ellas | `\dt public.*` muestra otra lista; el `DROP` sin `CASCADE` falla y lo dice |
| 6 | La principal cambió entre los pasos 5 y 6 | `\dt public.*` da otra lista que la del paso 5: el dueño se detiene |
| 7 | Queda un resultado sin razón en CA7 o en RNF-28 | El informe no puede justificarlo: se vuelve al paso que lo dejó |

## Respuestas del dueño (2026-12-02)

1. El compose sube a `postgres:18-alpine`, la versión mayor de Neon (18.7). La spec v0.3 dice «PostgreSQL 17 en Docker» (4.1), así que se vuelve a especificar antes del paso 4. La base local empieza de cero con `make clean`.
2. Salen los tres botones «Eliminar» (Vehículos, Tarifas y Usuarios) con sus endpoints, y `removeSubscription`, que no tiene pantalla. Un usuario se sigue apagando con «Deshabilitar» (4.5, paso 2). Hasta I3, un vehículo o una tarifa no se quitan desde la app.
3. El paso de producción va dentro del plan (paso 6), aunque la API desplegada quede caída hasta el siguiente despliegue.
4. El CORS deja de permitir `DELETE` en el paso 2, porque ya no hay endpoints que lo usen. El resto del CORS queda para I1.

## Cómo se resuelven las observaciones de la validación 2

- **(1) Tablas viejas en la rama de prueba:** la rama ensaya el paso de producción. Se borran ahí sus tablas de `public` antes de crear los roles, y CA5 se mira en la rama después del borrado (paso 5).
- **(2) Un solo nombre:** la rama de prueba se llama `prueba-esquemas` y se crea desde la principal antes del paso 6. D43(17) no la alcanza: cuando se crea, la principal no tiene `migrador` ni `app`, así que las claves de esos roles nacen en la rama con `\password`. Rige para toda rama creada desde la principal después del paso 6, también si hay que repetir el paso 5.
- **(3) Criterio en código para D43(10):** `grep -rnE '@ManyToMany|@ElementCollection|orphanRemoval' backend/src/main` vacío, en los pasos 2 y 7.
- **(6) Aprobación del paso 3 de 4.5:** cambiar el esquema pide aprobación en cada ambiente: `V1` en el paso 3, Docker en el 4, la rama en el 5 y producción en el 6.

## Incoherencias encontradas (el plan no cambia la spec)

- Resueltas en la v0.4: 4.1 decía PostgreSQL 17 en Docker (respuesta 1), y CA5 nombraba `\du`, que desde psql 16 no mostraría las membresías. Ahora CA5 dice «`migrador` y `app`, fuera de `neon_superuser`» y el paso 4 anota si sirve `\du` o `\drg`.
- Abiertas: `AGENTS.md` dice Spring Boot 3.4.3 y `pom.xml` usa 3.5.15 desde `aa98de0`; «Depende de» y CA2 de la spec citan el análisis v0.27, y este plan, la v0.31.
- Abierta, del paso 6: D43(8) supone tablas viejas en la `public` de producción, pero la base elegida estaba vacía; las tablas viejas están en otro proyecto de Neon. La búsqueda de `parking_management.sql` del paso 6 no excluye `docs/ANALISIS_REQUISITOS.md`, que la nombra con razón.
- Resuelta en la spec v0.5 y el análisis v0.32 (D46, 2026-12-08), del paso 5: la spec (4.2, paso 2, y el caso «Rama de Neon de desarrollo») pone las claves con `\password`, que Neon rechaza. `DEPLOYMENT.md` usa `ALTER ROLE … WITH PASSWORD` en Neon y `\password` en Docker; la spec se vuelve a especificar.
- El paso 1 encontró que `application.properties` de `main` trae `show-sql=true`. No entra aquí: el resto de RNF-19 llega en I1 (D45(3)).

## Después de fusionar (pasos manuales del dueño, fuera de los 7)

- Desplegar el backend en Heroku desde `main`. Ahí se mira CA6 en producción: el primer arranque aplica `V1` y el segundo no cambia nada.
  > Hecho: el primer despliegue (v13, 2026-12-03) creó las tablas, y los arranques posteriores dicen «Schema "parqueadero" is up to date» (`docs/decisiones.md`, BSM-06, «Cierre en producción»).
- Crear a mano el primer `ADMIN` de producción, porque las tablas nacen vacías (D44(7)).
  > Hecho el 2026-12-03, por el dueño en la consola SQL de Neon (BSM-06, «Después de fusionar»).
- Borrar la rama `prueba-esquemas` de Neon cuando ya no haga falta.
  > Hecho el 2026-12-03, a pedido del dueño; cómo se trabaja con ramas quedó en `docs/DEPLOYMENT.md`, «Ramas de Neon».

## Qué se entrega al final

- La rama `feat/BSM_06_ESQUEMAS_Y_FLYWAY` con un commit por cada paso de 2 a 6, a nombre del dueño. Los pasos 5 y 6 hacen commit por lo que cambian en el repo (`DEPLOYMENT.md` y el `git mv`); lo de Neon y Heroku no deja archivo.
- `db/roles.sql`, `V1__tablas_iniciales.sql`, las dos dependencias de Flyway, el compose en 18 sin claves por omisión, `run.sh` y `.env.example` ajustados, y la sección «Base de datos» de `docs/DEPLOYMENT.md`.
- Un PR a `develop` con la plantilla completa y el informe de CA4 a CA8.
- En `docs/decisiones.md`, bajo BSM-06, por cada paso: las cifras, lo que la sesión decidió sola y lo que quedó para el dueño.
