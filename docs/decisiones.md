# Decisiones del trabajo con IA

Por incremento y por rama (`BSM-NN`): lo que la IA decidió sin que se lo dijeran, las incoherencias encontradas, los pasos manuales y las pruebas añadidas (`PLAN_DESARROLLO.md`, sección 2). Una decisión que el dueño confirma pasa al análisis como `Dxx`.

## I0

### BSM-01 · Spec de arquitectura (2026-11-23)

**Decidido por la IA y confirmado por el dueño el 2026-11-23**
- La medida de "una página": 900 palabras y diagrama de 64 columnas (D38).
- Las trece decisiones de D39, que la spec cita como `D39(n)`; entre ellas, que los DTO de cuenta van en `cuenta/adaptadores/`. La 12 y la 13 (quitar `data-jdbc` y `starter-mail`) se confirmaron después de la validación 3.

**Incoherencias que encontró la validación 1 y se corrigieron en la v0.2**
- El diagrama ponía a Vercel entre el navegador y la API; el navegador llama la API directamente.
- La llave del cargo no era la de RNF-25 y el caso de CD-11 estaba mal descrito (este último salió de la spec: va en la de I4).
- Los criterios ubicaban todos los casos dorados en I3 e I4; el plan los reparte hasta I8 y CD-21 en I10.
- La prueba de dos lectores no coincidía con RNF-26.
- Generar cargos solo al abrir el cuaderno contradecía D12.
- `AGENTS.md` pedía los DTO en `dto/` y, a la vez, adaptadores en cuenta.
- El ejemplo de rama de `CONTRIBUTING.md` usaba otro número para esta spec.
- La spec no decía qué pasaba con `docs/ARQUITECTURA.md`.
- Varias decisiones nuevas no estaban marcadas como propuestas.

**Incoherencias que encontró la validación 2 y se corrigieron en la v0.3**
- La spec daba D38 por tomada antes de que el dueño la confirmara.
- El puerto único de cuenta y el traslado de `docs/ARQUITECTURA.md` no estaban marcados como decisiones.
- El encabezado de la spec contenía una decisión.
- Faltaban los informes PDF (D15) y la medición de memoria del dyno.

**Incoherencias que encontró la validación 3 y se corrigieron en la v0.4**
- Quitar `spring-boot-starter-data-jdbc` no estaba en D39; ahora es D39(12), y quitar `starter-mail` es D39(13).
- CA7 falló en las tres vueltas porque había que contar las decisiones de memoria; ahora cada una cita `D39(n)` y se comprueba con grep.
- Citas imprecisas: el límite de login (RNF-13), módulos Maven e interfaces (RNF-23), consultas fijas solo en el cuaderno (RNF-24) y springdoc apagado en `prod` (RNF-19).
- La rama de la spec salió de `develop` antes de fusionar BSM-00, así que no tenía el análisis, el plan, el harness ni la regla de `.gitignore` para `data/`. Se resuelve fusionando BSM-00 en `develop` y luego `develop` en esta rama.

**Corrección del dueño**
- La rama oficial de desarrollo es `develop`, no `develop_BSMartinez`. Se corrigió en `AGENTS.md`, `CONTRIBUTING.md`, el plan, D37, `docs/DEPLOYMENT.md` y `scripts/prepare-release.sh`.

**Pasos manuales**
- Validación 1 en sesión nueva con `valida-resultado`: "no sirve todavía" (fallaron CA2, CA4, CA5 y CA7).
- Validación 2: "no sirve todavía" (fallaron CA5 y CA7).
- Validación 3: "no sirve" (falló CA7).
- Validación 4 (2026-11-23), en una sesión que no escribió la spec: "sirve"; CA1 a CA8 cumplen (63 columnas, 6 cajas, D39(1) a D39(13) citadas, 888 palabras).

**Decidido por la IA en la validación 4 y confirmado por el dueño el 2026-11-23** (pasan al análisis v0.25 como D40 y D41)
- Para CA8, "encabezado de estado" de D38 es la línea `**Estado:**`: sin código ni esa línea, la spec mide 888 palabras; si solo se quitan los bloques de código, mide 905 y no cabe. La cifra de calibración de D38 (772 en `EXPLICACION_SISTEMA.md`) no se reproduce: con la misma regla da 806.
- Para CA6, el nombre del repositorio en el título (`Cra_14_Buenos_Aires_Yumbo`) no se tomó como dirección real: es el identificador del proyecto, no trae número de casa y no sale de la Configuración del negocio.

**Pruebas añadidas:** ninguna; es un documento.

### BSM-02 · Esquemas y roles de la base (2026-11-23)

**Decidido por el dueño**
- D42: bases separadas con el mismo esquema propio, dos roles (`migrador` y `app`), producción desde cero, Flyway dentro de esta spec, roles creados con script y `\password`, Flyway al arrancar con el migrador, y `DELETE` físicos fuera antes de pasar a `app`. Corrige D39(4).

**Decidido por la IA y confirmado por el dueño después de la validación 1 (D43)** (cada una en su línea de la spec, secciones 4 a 6)
- E1: `app` recibe sus privilegios como privilegios por omisión del migrador, no con `GRANT` en cada migración, para que las migraciones corran también en H2.
- E2: no se revoca nada en `public`; desde PostgreSQL 15, `PUBLIC` no puede crear en él.
- E3: el esquema va fijo en `spring.flyway.default-schema` y `hibernate.default_schema`, sin variable.
- E4: `spring.jpa.hibernate.ddl-auto=validate`.
- E5: las pruebas corren las migraciones en H2; la sintaxis solo de PostgreSQL se decide cuando aparezca.
- E6: una sola URL directa (sin el pooler de Neon) para Flyway y la API.
- E7: `docker-compose.yml` sin claves por omisión.
- E8: borrar las tablas viejas de `public` en la Neon de producción, con aprobación.
- E9: `db/parking_management.sql` pasa a `docs/legado/`.
- E10: sin `@ManyToMany`, `@ElementCollection` ni `orphanRemoval`, porque Hibernate borra filas al cambiar esas colecciones.
- E11: se acepta que `app` pueda modificar `flyway_schema_history`.
- E12: en Neon, el script le permite al dueño de la base actuar como `migrador` para crear el esquema a su nombre.
- E13: la guía de operación va en `docs/DEPLOYMENT.md`, sin archivo nuevo.
- E14: el esquema se llama `parqueadero`.
- E15: variables `USER_NAME_MIGRADOR` y `PASSWORD_DB_MIGRADOR`, en el estilo de `USER_NAME_MAIL`.

- E16: `db/roles.sql` se monta en `docker-entrypoint-initdb.d` en lugar de `db/parking_management.sql` (la validación 1 lo encontró sin número).
- E17: una rama de Neon de desarrollo recibe claves nuevas con `\password` antes de usarse (ídem).
- El dueño confirmó las diecisiete "como recomiendas" (2026-11-23). La IA lo leyó así: E1 a E15 tal como están, más E16 y E17, y E1 con la reserva de la validación (el `USAGE` en las secuencias se queda solo si la prueba en Docker muestra que hace falta). En el análisis son D43(1) a D43(17), con el mismo número.
- Esa primera lectura dejó fuera dos condiciones de la recomendación que el dueño confirmó: E2 se aplica después de comprobar en una rama de Neon que la versión es PostgreSQL 15 o más, y E6 no supone un pool pequeño, porque D39(6) lo fija al medir. Se agregaron a D43(2) y D43(6) sin cambiar la versión del análisis, porque corrigen cómo se anotó lo que el dueño confirmó y no cambian ningún requisito.

**Incoherencias encontradas**
- D40 y D41 no llegaron a develop con el PR #44; la spec usó D42 y la v0.26 para no repetir números. Llegaron con el PR #45.
- La v0.1 ponía el nombre `parqueadero` dentro de D42(2), como si lo hubiera decidido el dueño, y no marcaba como propuestas el nombre del esquema ni el de las variables. En la v0.2 son E14 y E15, y D42(2) solo dice «esquema propio».

**Pasos manuales**
- Validación 1 (2026-11-23) con `valida-resultado`, **hecha por la misma sesión que escribió la spec**, a pedido del dueño; no cuenta como la revisión en sesión nueva de la definición de terminado (plan, sección 6). Veredicto sobre la v0.2: "no sirve todavía".
  - CA1 no: tres mecanismos sin cita (4.2, paso 1; 4.5, paso 3; el caso «Volumen de Docker viejo»), y el caso «Rama de Neon de desarrollo» cita D42(1) para cambiar las claves, cosa que D42(1) no dice. Montar `db/roles.sql` en `docker-entrypoint-initdb.d` es una decisión de la IA sin número `E(n)`.
  - CA2 sí: sin claves, hosts ni datos reales; no se encontró contradicción con el análisis v0.26, la spec de arquitectura v0.4 ni `AGENTS.md`. Los hechos sobre el código se comprobaron en el repo.
  - CA3 no: la página cumple (896 palabras con la regla de D38 y D40; diagrama de 62 columnas), pero E1 a E15 siguen sin confirmar.
  - Coinciden E1 a E15 entre la spec y esta bitácora, y D42(1) a D42(7) existen en el análisis.
  - (a) USAGE en la secuencia de una columna IDENTITY: la documentación de PostgreSQL no lo dice. `CREATE TABLE` (v16) solo dice que la columna toma valores de una secuencia implícita; `GRANT` (v16) dice que los permisos de tabla no se extienden a las secuencias "including sequences tied to `SERIAL` columns", sin mencionar IDENTITY; la página de columnas IDENTITY (v17) no habla de privilegios. Consultado el 2026-11-23 en postgresql.org/docs/16/sql-createtable.html, /16/sql-grant.html y /17/ddl-identity-columns.html. La razón que da la spec («las llaves `IDENTITY` las usan») queda sin fuente; se resuelve con una prueba en Docker.
  - (b) `CREATE SCHEMA ... AUTHORIZATION otro_rol` en PostgreSQL 16: "To create a schema owned by another role, you must be able to `SET ROLE` to that role", además del privilegio `CREATE` en la base (postgresql.org/docs/16/sql-createschema.html). Quien crea un rol con `CREATEROLE` recibe `ADMIN OPTION` implícito, y `createrole_self_grant` viene vacío, así que no recibe `SET` (postgresql.org/docs/16/runtime-config-client.html). Neon no documenta otra cosa (neon.com/docs/manage/roles). Todo consultado el 2026-11-23. E12 es necesaria: el script tiene que conceder `migrador` al dueño de la base con `SET`.
  - Vuelve a especificar (v0.3): citar 4.2 (paso 1), 4.5 (paso 3) y el caso del volumen de Docker; dar número a la decisión de montar `db/roles.sql` y al cambio de claves en una rama de Neon; justificar con una fuente o quitar `USAGE` en las secuencias; recortar para seguir bajo 900 palabras. El dueño confirma o descarta E1 a E15.
- E12 está por probar en una rama de Neon: desde PostgreSQL 16, crear un esquema a nombre de otro rol exige poder actuar como ese rol.
- En la misma rama de Neon: comprobar que la versión es PostgreSQL 15 o más (D43(2)).
- Pendiente para I6, con P11: restaurar un respaldo en una base nueva exige crear antes los roles con `db/roles.sql`. No entra en esta spec.

**Decidido por la IA en la validación 1, pendiente de confirmar**
- Se toma como «mecanismo» de CA1 cada paso numerado de 4.2 y 4.5, cada viñeta de la sección 4 y cada caso borde; el diagrama y la tabla de variables no se cuentan aparte porque sus viñetas y su encabezado ya citan.
- La documentación se consultó con un subagente de lectura web, no con las herramientas de Neon, y sin conectarse a ninguna base.

**Qué cambió en la v0.3** (2026-11-23; sin entrevista, todo sale de D42 y D43)
- Cada `E(n)` pasa a `D43(n)` con el mismo número; las 17 aparecen en la spec. El resumen cita D43(14), y el encabezado de la tabla de variables, D43(15).
- 4.2, paso 1, cita D43(16) por el montaje en `docker-entrypoint-initdb.d`. 4.5, paso 3, cita D42(1), D43(1), D43(2) y D43(12). El caso «Volumen de Docker viejo» cita D43(16) y dice por qué: `db/roles.sql` solo corre con el volumen vacío. El caso «Rama de Neon de desarrollo» cita D43(17).
- D43(1): 4.1 deja `USAGE` en las secuencias sujeto a CA4, y CA4 agrega la prueba en Docker de un `INSERT` de `app` en una columna `IDENTITY` sin ese permiso.
- D43(2): 4.1 remite a CA5, y CA5 agrega comprobar que la rama de prueba de Neon es PostgreSQL 15 o más.
- D43(6): sale «un dyno con un pool pequeño no necesita pooler»; 4.4 dice que el pool se fija al medir (D39(6)).
- Encabezado en v0.3, sin la nota de nombres en propuesta; CA2 y «Depende de» pasan al análisis v0.27; CA3 queda en «Una página (RNF-26)», porque ya no hay propuestas por confirmar; la sección 7 dice «Tomadas: D42 y D43».
- Mide 898 palabras con la regla de D40 (`wc -w` sin la línea `**Estado:**` ni los bloques de código); el diagrama sigue en 62 columnas.
- Validación 2: pendiente, en sesión nueva.

**Decidido por la IA en la v0.3, pendiente de confirmar**
- Para caber en 900 palabras: 4.5, paso 2, ya no enumera vehículos, tarifas, suscripciones y pagos (dice «los `DELETE` físicos que sobreviven»); el caso de Hibernate pierde «Hoy solo `Level`, que sale en la poda»; los dos enlaces a Neon quedan con el rótulo «Neon»; la sección 7 ya no repite que D42(4) corrige D39(4), que sigue en 4.3.
- 4.5, paso 3, cita como fuente de las pruebas a D42(1) (Docker y rama de Neon como ambientes de desarrollo) y a D43(1), D43(2) y D43(12), que piden cada una una prueba en esos ambientes.

**Incoherencias encontradas en la v0.3**
- D42(2) en el análisis aún dice que `parqueadero` es «la propuesta E14 de la spec, sin confirmar»; D43(14) ya la confirmó. No se corrigió en esa sesión: no es una cita equivocada, y la regla de la sesión solo deja tocar el análisis para eso. Se corrigió después, antes de la validación 2: D42(2) dice ahora que el nombre lo fija D43(14). No se sube la versión del análisis, porque solo actualiza una referencia y no cambia ningún requisito.

**Pruebas añadidas:** ninguna; es un documento.
