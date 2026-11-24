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
- Validación 2 (2026-11-23) con `valida-resultado`, en sesión nueva, que no escribió la v0.2 ni la v0.3, sobre la v0.3 (commit `3e6e34d`). Veredicto: "sirve". Las tres condiciones de «En este documento» se cumplen.
  - CA1 sí: EB1 a EB4, las viñetas de 4.1 y 4.3, los pasos de 4.2 y 4.5, la tabla y el párrafo de 4.4 y los siete casos borde citan. Las tres correcciones de la validación 1 están: 4.2, paso 1, cita D43(16); 4.5, paso 3, cita D42(1), D43(1), D43(2) y D43(12); el caso «Volumen de Docker viejo» cita D43(16) y dice por qué.
  - CA2 sí: las 17 D43(n) aparecen y dicen lo que su número dice en el análisis v0.27, con sus tres condiciones: la reserva de D43(1) en 4.1 y CA4, la versión de D43(2) en 4.1 y CA5, y el pool sin suponer de D43(6) en 4.4 («se fija al medir», D39(6)). Están D42(1) a D42(7), y D42(2) ya coincide con D43(14). No contradice RN-10, RNF-16, RNF-19, RNF-25, RNF-26, D39 (4.3 dice que D42(4) corrige D39(4)), D40, D41 (el título), la spec de arquitectura v0.4 (Flyway en I0, H2 en pruebas) ni `AGENTS.md`. Sin claves, hosts ni datos reales. Hechos del código comprobados en el repo: `postgres:17-alpine` y `db/parking_management.sql` en `docker-entrypoint-initdb.d` (`docker-compose.yml`); `make clean` hace `down -v`; `URL_DB`, `USER_NAME`, `PASSWORD_DB` y `USER_NAME_MAIL` en `application.properties`; columna `ACTIVO` en `User`; `orphanRemoval` solo en `Level`, sin `@ManyToMany` ni `@ElementCollection`; `delete` físico en los servicios de vehículos, tarifas, suscripciones, pagos y usuarios, y `deleteByPlate` en `VehicleRepository`.
  - CA3 sí: 898 palabras con la regla de D40 (917 si solo se quita el código); diagrama de 62 columnas.
  - Recortes de la v0.3: ninguno quita algo que una condición necesite. CA7 encuentra los `delete` con una búsqueda, sin la lista de 4.5, paso 2; «Hoy solo `Level`» era un dato del código, no una condición; los enlaces siguen llevando a su fuente; que D42(4) corrige D39(4) sigue en 4.3. La cita de D43(12) en 4.5, paso 3, vale, pero la prueba en una rama de Neon está en la columna de razón de D43, no en el texto de la decisión.
  - Lo que el criterio no cubrió (no cambia el veredicto): (1) una rama de prueba hecha desde producción antes del paso 4 de 4.5 trae las tablas viejas de `public`, y CA5 pide `public` sin tablas; la spec no dice si se borran en la rama ni dónde se mira CA5. (2) La spec dice «rama de Neon» (4.1, CA8), «rama de prueba» (4.5, CA4, CA5) y «rama de Neon de desarrollo» (caso borde): no queda claro si D43(17) rige la rama de prueba. (3) D43(10) no tiene criterio en código: CA7 busca `delete`, no `@ManyToMany`, `@ElementCollection` ni `orphanRemoval`. (4) EB1 dice que la base rechaza el DDL de `app`, pero por omisión `PUBLIC` tiene `TEMPORARY` en la base, así que `app` podría crear tablas temporales; no borra nada guardado y RN-10 se cumple, pero la frase se lee como absoluta (por comprobar en CA4; no se consultó la documentación). (5) EB3 dice «los mismos pasos», pero en Docker el script corre solo y en Neon lo corre el administrador, y D43(12) es solo de Neon. (6) 4.5, paso 3, cambia el esquema en Docker y en la rama sin decir «con aprobación», que `AGENTS.md` pide para cambiar el esquema; se puede leer como que solo el paso 4 la necesita. (7) Quedan 2 palabras de margen: cualquier frase nueva pasa de 900.
  - Sigue: planear (`planea-trabajo` de BSM-02), sin cambiar la spec. El plan resuelve (1), (2), (3) y (6) en sus pasos y comprobaciones. Si el dueño prefiere llevar alguno a la spec, se vuelve a especificar y se recorta otra frase para no pasar de 900.
  - No se puede juzgar aquí: CA4 a CA8, que son de cuando se programe. Lo que la spec afirma de Neon (roles de consola en `neon_superuser`, conexión directa para migrar, versión de PostgreSQL, D43(12)) no se volvió a consultar ni se probó en Neon.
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
- Validación 2: hecha en sesión nueva; veredicto en «Pasos manuales».

**Decidido por la IA en la v0.3, pendiente de confirmar**
- Para caber en 900 palabras: 4.5, paso 2, ya no enumera vehículos, tarifas, suscripciones y pagos (dice «los `DELETE` físicos que sobreviven»); el caso de Hibernate pierde «Hoy solo `Level`, que sale en la poda»; los dos enlaces a Neon quedan con el rótulo «Neon»; la sección 7 ya no repite que D42(4) corrige D39(4), que sigue en 4.3.
- 4.5, paso 3, cita como fuente de las pruebas a D42(1) (Docker y rama de Neon como ambientes de desarrollo) y a D43(1), D43(2) y D43(12), que piden cada una una prueba en esos ambientes.

**Incoherencias encontradas en la v0.3**
- D42(2) en el análisis aún dice que `parqueadero` es «la propuesta E14 de la spec, sin confirmar»; D43(14) ya la confirmó. No se corrigió en esa sesión: no es una cita equivocada, y la regla de la sesión solo deja tocar el análisis para eso. Se corrigió después, antes de la validación 2: D42(2) dice ahora que el nombre lo fija D43(14). No se sube la versión del análisis, porque solo actualiza una referencia y no cambia ningún requisito.

**Decidido por la IA en la validación 2, pendiente de confirmar**
- «Mecanismo» de CA1 se toma igual que en la validación 1, para que las dos validaciones midan lo mismo.
- La cita de D43(12) en 4.5, paso 3, se acepta porque la fila de D43 en el análisis, en su columna de razón, dice que falta probarla en una rama de Neon.
- El veredicto es "sirve" y no "sirve con reservas": las siete observaciones no hacen fallar CA1, CA2 ni CA3, y la skill las pone aparte.
- No se consultó documentación externa ni Neon: ningún hallazgo nuevo lo pedía. La observación (4), sobre `TEMPORARY`, sale de lo que se sabe de los privilegios por omisión de PostgreSQL y queda para comprobar en CA4.
- La línea «Validación 2: pendiente» de «Qué cambió en la v0.3» se actualizó para remitir a «Pasos manuales».

**Decidido por el dueño después de la validación 2 (2026-11-23)**
- La rama se fusiona en `develop` solo con la spec v0.3, D42 y D43, como BSM-01. El plan y el código de esquemas van después de la poda, en una rama nueva; las observaciones 1, 2, 3 y 6 de la validación 2 se resuelven en ese plan.

### BSM-03 · Casos dorados confirmados (2026-11-23)

**Pasos manuales**
- El dueño revisó los casos dorados del Anexo A con la otra persona de la familia que administra el negocio. Así se cumple la verificación de la fase de análisis del plan (sección 1): «casos dorados confirmados con la familia». Lo informó el 2026-11-23; la revisión no tiene otra fecha registrada.

**Decidido por la IA, pendiente de confirmar**
- No se sube la versión del análisis: la nota del Anexo A registra una verificación y no cambia ningún requisito, regla ni caso. Así tampoco choca con la v0.26 y la v0.27 de la rama de BSM-02.
- En el análisis no se nombra el parentesco, para seguir el estilo de la sección 3 («persona de la familia»).

**Pruebas añadidas:** ninguna; es un documento.

### BSM-04 · Poda de I0 (2026-11-24)

**Decidido por el dueño en la entrevista (2026-11-23), en el análisis v0.28 como D44**
- (1) Tarifas, suscripciones, vehículos y usuarios se quedan hasta que su incremento los reemplace.
- (2) Tickets y pagos salen con los niveles, las zonas y los espacios. Cambia la primera respuesta, que los conservaba: el inventario mostró que `Ticket` depende de `Space` y `Payment` de `Ticket`.
- (3) Quitar las variables de correo y de Mercado Pago de los workflows va en la poda, con aprobación.
- (4) Hasta I2, la raíz muestra un aviso de una frase y el botón «Ingresar».

**Decidido por la IA y confirmado por el dueño el 2026-11-24, después de la validación 1** (en el análisis v0.29 como D45(1) a D45(7), con el mismo número)
- E1: la etiqueta `legacy-generic` va sobre el último commit de `develop` anterior a la poda, y su push se aprueba.
- E2: spec, plan y código van en `chore/BSM_04_PODA`, con un solo PR.
- E3: `SecurityConfig` solo pierde `/actuator/prometheus`; el resto de RNF-19 queda para I1.
- E4: el correo de bienvenida al registrarse sale sin reemplazo.
- E5: `docs/METRICAS.md` pasa a `docs/legado/`.
- E6: en los demás documentos solo se quitan las secciones de lo que salió, sin reescribir el resto.
- E7: el texto del aviso es «Parqueadero de motos. Muy pronto, más información.».
- Sin número E, porque se deducen del análisis y de `AGENTS.md`: el portal de clientes (`client-layout`, `client-dashboard` y `chatbot`) sale, porque el portal y el chatbot están fuera de la v1 (análisis, sección 10); `RateService.calculateCost` se queda, porque lo usa el endpoint de tarifas.

**Incoherencias encontradas**
- El borrador de la spec decía que la poda no tocaba la base como propuesta propia. Con el PR #47, D43(8) y D43(9) ya lo deciden, así que la spec cita esas decisiones y las propuestas quedaron en E1 a E7.
- La primera búsqueda de CA5 con `-i` daba por buena la clase de Tailwind `space-y-5` como si fuera `Space`. Los nombres de clase van ahora en una búsqueda sin `-i`.

**Pasos manuales**
- Validación 1 (2026-11-24) con `valida-resultado`, en sesión nueva, que no escribió la spec, sobre la v0.1 (commit `6babd5b`). Veredicto: "no sirve todavía". CA1, CA2 y CA3 fallan, y la tabla 4.1 deja fuera piezas que se quedan y usan lo que sale.
  - CA1 no: dos líneas no citan nada. La fila de páginas del frontend dice «Siguen a su módulo del backend», sin requisito ni decisión, y el caso «Una URL vieja del frontend» no cita nada. Las demás filas de 4.1, las viñetas de 4.2, el párrafo de 4.3 y los otros cuatro casos borde citan.
  - CA2 no: dos citas dicen más que su número. La fila de Prometheus y Grafana cita D39(10), que solo quita `micrometer-registry-prometheus`; quitar `metrics/`, los servicios del compose y los objetivos del `Makefile` sale del análisis, sección 5 («Quitar en I0»). El caso «Variables que sobran en Heroku» cita D44(3), que habla de los workflows y no de las variables de Heroku; quitar `ACCESS_TOKEN` lo pide D33 («variables de entorno») y el correo, el análisis, sección 10. Además, 4.2 atribuye «ni animación» a E7, que solo es el texto del aviso. Lo demás coincide con el análisis v0.28 (secciones 5 y 10, D7, D8, D20, D33, D34, D37, D39(9), (11) a (13), D43(8), D43(9), D44(1), (2) y (4)), con la fila de I0 del plan v0.22, con 00-arquitectura v0.4 (4.4: lo que se quita), con 00-esquemas-bd v0.3 (4.5, paso 1, y lo que queda fuera) y con `AGENTS.md`. RF-35 a RF-37, RNF-21, RNF-22 y el Anexo C no se contradicen: el aviso no trae precios, datos del negocio ni enlaces `#`, y el diseño queda para I2.
  - CA3 no: la página cumple (895 palabras con la regla de D40; sin bloques de código), pero E1 a E7 siguen sin confirmar.
  - E1 a E7 de la spec coinciden con los de esta bitácora. La única diferencia es la de «ni animación» en E7.
  - Hechos del código comprobados: `Ticket` tiene `Space` y `TicketService` usa `SpaceRepository` y `LevelRepository`; `Payment` tiene `Ticket`; `Rate`, `Subscription`, `Vehicle` y `User`, con sus DTO, controladores, servicios y repositorios, no importan nada que sale (`Ticket` sí importa `Vehicle`, que se queda); `RateController` llama a `RateService.calculateCost`, que además usa `TicketService`; `AuthService` solo usa el correo para la bienvenida de `register`, y fuera de él solo `MailConfig` toca `JavaMailSender`; `deploy-stack.yml` usa `USER_NAME_MAIL`, `APP_PASSWORD` y `ACCESS_TOKEN`, y `deploy.yml` solo los nombra en un comentario (línea 13); `docs/ARQUITECTURA.md` tiene 3 enlaces (`README.md`, `CONTRIBUTING.md` y `docs/README.md`) y `docs/METRICAS.md` tiene 2 (`README.md` y `docs/README.md`); existen `metrics/`, `keycloak/` (vacía), `TestRest/`, `client-layout`, `client-dashboard`, `chatbot`, las seis páginas de la fila del frontend y las secciones `features`, `pricing`, `testimonials` y `workflow`. No hay página de suscripciones: «y sus páginas» de D44(1) no tiene objeto para `Subscription`.
  - Hallazgos: lo que se queda y usa lo que sale, sin estar en la spec. (1) `pages/admin-dashboard`, que es la raíz de `/admin`, está hecha de espacios, tickets, reservas, incidentes y pagos (24 líneas en la búsqueda 2 de CA5). (2) `auth/login` manda a `/portal` a todo rol que no sea del personal, y `auth/signup` crea cuentas con rol `USER`, que no tienen otro destino que el portal. Que el registro propio se quede o salga lo decide el dueño. (3) `landing/navbar` y `landing/footer` importan `landing-data.ts`; `hero` y `footer` traen un botón «Reservar», enlaces `#`, un enlace a `/signup` y un número de WhatsApp escrito en el código, y el texto de bienvenida de `AuthService` trae otro. La spec no dice qué pasa con `hero`, `navbar` y `footer`; CA7 obliga a cambiarlos. (4) `shared/ui/badge.component.ts` tiene colores y textos para los estados de espacios, tickets, reservas, pagos e incidentes. (5) El servicio `backend` de `docker-compose.yml` pasa `USER_NAME_MAIL`, `APP_PASSWORD` y `ACCESS_TOKEN`; `.env.example` y `run.sh` también, más `GRAFANA_PORT` y las direcciones de Prometheus y Grafana; `backend/src/main/resources/applicationPropiertires.md` documenta las propiedades de correo y de Mercado Pago. (6) `.github/labeler.yml` tiene la etiqueta `metrics` para `metrics/**`, y `pr-hygiene.yml` y la plantilla de PR aceptan el alcance `metrics`; tocar `.github` pide aprobación.
  - Simulación de CA5, quitando lo que nombra la tabla 4.1: no hay falsos positivos. Todo lo que sale está en archivos que la spec quita o cambia, salvo `admin-dashboard` (24), `badge.component.ts` (2) y `applicationPropiertires.md` (10), que son restos reales que la spec no nombra. Faltan términos: `USER_NAME_MAIL` y `APP_PASSWORD` (`deploy-stack.yml`, líneas 89, 90, 107 y 108, y `docker-compose.yml`, 67 y 68, no salen); `metrics` (objetivos `up-metrics`, `down-metrics` y `logs-metrics` y `METRICS_CMD` del `Makefile`, `labeler.yml`, `pr-hygiene.yml`), que daría un falso positivo en `management.endpoints.web.exposure.include`, porque E3 deja `metrics` expuesto; y los plurales: `\bSpace\b`, `\bLevel\b` y `\bZone\b` no ven `SpacesIconComponent`, `LevelsIconComponent` ni `LevelsZonesComponent`. Las rutas en español (`espacios`, `niveles`, `reservas`, `incidentes`, `pagos`) tampoco salen. `.env.example` y `run.sh` quedan fuera de las rutas que busca.
  - Vuelve a especificar (v0.2): citar la fila de páginas del frontend (análisis, secciones 5 y 10; D44(2)) y el caso de la URL vieja; citar el análisis, sección 5, junto a D39(10); en el caso de Heroku, citar D33 y la sección 10 en lugar de D44(3), o que el dueño extienda D44(3); dar su propia fuente a «ni animación» o quitarlo de E7; agregar a 4.1 o 4.2 los seis hallazgos, con la decisión del dueño sobre `signup` y el destino de los roles que no son del personal; ampliar CA5 con `USER_NAME_MAIL`, `APP_PASSWORD`, los plurales y `.env.example` y `run.sh`, y decidir qué hacer con `metrics`; recortar para seguir bajo 900 palabras (hoy quedan 5). El dueño confirma o descarta E1 a E7.
  - No se puede juzgar aquí: CA4 a CA10, que son de cuando se programe. Tampoco si los números de WhatsApp que hay en el código son reales: no se leyó `data/` ni la Configuración del negocio, y aquí no se copian.
- Validación 2 (2026-11-24) con `valida-resultado`, en sesión nueva, que no escribió la v0.1 ni la v0.2, sobre la v0.2 (commit `b68cd2e`). Veredicto: "no sirve todavía". CA1 cumple; CA2 y CA3 fallan. La v0.2 corrige los fallos de la validación 1 y casi todos sus hallazgos; lo que falta es corto, y la parte principal la decide el dueño (E8).
  - CA1 sí: citan las 14 filas de 4.1, las 5 viñetas de 4.2, el párrafo de 4.3, los 6 casos borde y las 5 líneas de «Fuera de alcance». Se usó la regla de la validación 1; «plan, sección 5» se contó como cita (ver abajo).
  - CA2 no. (1) E8 choca con la primera frase de D44(5) («crear usuarios lo hace el `ADMIN` o el rol con permiso»): con E8, entre la poda e I1 cualquiera crea usuarios con `POST /api/auth/register`, y el caso borde y la línea de fuera de alcance citan D44(5) junto a E8 como si lo sostuviera. Con RF-24 y RF-33 no choca, porque son de I1 e I9 (plan, sección 5). Con la segunda frase de D44(5) («el login lleva a todos a `/admin`»), un `USER` creado así entra al menú de `/admin`; hoy va a `/portal`. La spec no lo dice. (2) El caso «Algo que se queda usa algo que sale: el paso se detiene y se pregunta» cita D44(2), que decide que tickets y pagos salen pero no fija ese procedimiento; la v0.1 decía «como con `Ticket`» y el recorte dejó la cita sin el ejemplo. Menores, citas que dicen más que su número: «`application.properties` deja de exponer `prometheus`» cita D45(3), que solo habla de `SecurityConfig` (lo sostiene D39(10)); «`AuthService` registra igual» cita D45(4), pero que siga registrando es E8; «Flyway» en fuera de alcance cita D43(8) y D43(9), y Flyway es D42(5) (igual en la v0.1; la validación 1 no lo marcó). Lo demás coincide: D44(1), (3), (4) y (6); D45(1), (2), (5), (6) y (7); D7, D8, D20, D33, D34, D37 y D39(9) a (13); las secciones 5 y 10 del análisis; las filas de I0, I1 e I2 del plan; 00-arquitectura v0.4 (4.4); 00-esquemas-bd v0.3 (4.4 y 4.5), y `AGENTS.md`. RF-35 a RF-37, RNF-21, RNF-22 y el Anexo C no se contradicen: el aviso no trae precios, contacto ni enlaces `#`, y la animación queda para I2.
  - CA3 no: mide 887 palabras con la regla de D40 (cumple), pero E8 y E9 siguen sin confirmar.
  - E8 y E9 de la spec coinciden con esta bitácora, salvo que la spec dice «etiquetas y plantilla de PR» y la bitácora nombra también `pr-hygiene.yml`.
  - De la validación 1 quedan resueltos: la fila de páginas, la URL vieja, Prometheus con la sección 5, Heroku con D33 y la sección 10, «sin animación», y los hallazgos 1 (`admin-dashboard`, D44(6)), 2 (`/signup` y el login, D44(5); el registro de la API pasa a E8), 3 (`navbar`, `footer` y `hero` salen con `landing/`; el número de `AuthService` está en el texto del correo, que sale con D45(4)), 4 (`badge.component.ts`) y 6 (`metrics`, E9). El 5 queda a medias: «Sus variables» cubre correo y Mercado Pago, pero ninguna fila nombra `GRAFANA_PORT` y `PROMETHEUS_PORT` de `.env.example`, las direcciones de Prometheus y Grafana de `run.sh` (2 líneas), la ayuda del `Makefile` ni `management.metrics.export.prometheus.enabled`. La búsqueda 1 sí los encuentra.
  - Hechos del código comprobados: nada del backend que se queda (`Rate`, `Subscription`, `Vehicle`, `User`, `Auth*`, `config`, `jwt`, `audit`) importa algo que sale, salvo el correo de `AuthService`, que la spec cubre. `RateService.calculateCost` no usa `Ticket` ni `TicketService`; es `TicketService` el que lo llama (corrige un hecho de la validación 1). `UserController` no tiene alta y `register` siempre asigna `USER`: el registro es hoy la única forma de crear usuarios, como dice E8, y el primer `ADMIN` necesita un paso en la base con E8 o sin él. `authGuard` solo mira si hay sesión. `/admin/clientes` es `UsersComponent`. `ddl-auto` no está fijado, así que Hibernate no valida, como dice el caso de las tablas. Los enlaces de `docs/ARQUITECTURA.md` (3) y `docs/METRICAS.md` (2) siguen igual.
  - Hallazgos nuevos. No se encontró otra pieza que se quede y use algo que sale. Sí piezas que se quedan sin uso (RNF-28) y que la spec no nombra: `shared/ui/stat-card.component.ts`, `shared/ui/spinner.component.ts` y `formatDuration` de `core/utils/format.ts` solo los usan páginas que salen; `register()` de `api.service.ts` solo lo usa `/signup`, y la spec no dice si sale con la página o se queda con E8; en `frontend/public/assets/`, las 6 fotos de `profile-pictures/` (testimonios) y la imagen de `workflow` pierden su única referencia, otros 11 archivos ya no los usa nada, y tras la poda solo `YourParking.png` tiene uso, aunque Vercel sigue publicando todo. Además, `CONTRIBUTING.md` (línea 71) acepta el alcance `metrics` y E9 no lo nombra.
  - Búsquedas de CA5 sobre el repo actual, con `bash`: la 1 da 150 líneas en 26 archivos y la 2, 799 en 67. Todas caen en archivos que 4.1 quita o que 4.1 y 4.2 cambian. Falso positivo: `getPayment_id` en `MercadoPago.java`, que sale. Sin explicación en la spec, aunque la búsqueda los ve: lo pendiente del hallazgo 5 y las propiedades de correo y Mercado Pago de `backend/src/test/resources/application.properties`, que solo cubre «propiedades» leído en sentido amplio. Faltan términos: `data-jdbc` y `TestRest`, cuyas filas no tienen búsqueda; `AdminDashboard` y `ClientDashboard`, porque sus importaciones en `app.routes.ts` escapan (el build las ve), y `metrics`: `metrics/|-metrics|METRICS_` encuentra los objetivos del `Makefile`, `METRICS_CMD` y `labeler.yml` sin tocar `management.endpoints.web.exposure.include` (probado). La búsqueda 2 solo ve los dos comentarios de `badge.component.ts`, no sus estados. En zsh, la terminal del dueño, `$R` sin comillas no se parte en palabras: la búsqueda imprime errores y ninguna línea, y eso se puede leer como limpio.
  - Vuelve a especificar (v0.3), después de que el dueño decida E8 y E9. E8: confirmarla o descartarla sabiendo que choca con D44(5) hasta I1 y que un `USER` entraría a `/admin`; si se confirma, D44(5) se amplía en el análisis (v0.30) con la excepción hasta I1, y la spec la cita en 4.2, en fuera de alcance y en el caso; si se descarta, la spec dice qué pasa con `register` y cómo se crean usuarios hasta I1. E9: si se confirma, la línea nombra `pr-hygiene.yml` y `CONTRIBUTING.md`. Citas: `AGENTS.md` (o el plan, regla 5) en el caso «Algo que se queda usa algo que sale», o volver a «como con `Ticket`»; D39(10) para `application.properties`; E8 en «registra igual»; D42(5) para Flyway. Tabla 4.1: nombrar lo pendiente del hallazgo 5 y las piezas sin uso, o decir que se quedan y por qué. CA5: que corra con `sh` o `bash`, y sumar `data-jdbc`, `TestRest`, `AdminDashboard|ClientDashboard` y `metrics/|-metrics|METRICS_`. Recortar para seguir en 900 o menos (hoy 887).
  - No se puede juzgar aquí: CA4 a CA10, de cuando se programe; si el dueño lee D44(5) como el estado tras la poda o como la meta de I1, que decide E8; si las fotos de testimonios son de personas reales (no se abrieron); el contenido de `TestRest/TestRestLoginAdmin.rest` (no se leyó; sale entero); qué ve de verdad un `USER` en `/admin` (se dedujo del código, no se ejecutó).

**Decidido por la IA en la validación 1, pendiente de confirmar**
- «Pieza, cambio y caso borde» de CA1 se toma como cada fila de 4.1, cada viñeta de 4.2, el párrafo de 4.3 y cada caso borde. Una explicación sin número de requisito, decisión, propuesta o sección del análisis no cuenta como cita.
- Las citas que dicen más que su número se cuentan en CA2, porque el encargo de la validación pone ahí esa comprobación.
- Una pieza que se queda y usa algo que sale, sin estar en la spec, va como hallazgo y no como condición, porque CA1 a CA3 no piden que la tabla esté completa.
- De `.env.example` solo se leyeron los nombres de las variables; no se abrieron `.env`, `backend/.env`, `backend/parking-management-api.env` ni `data/`.
- Los números de WhatsApp escritos en el código no se copian aquí: no se sabe si son reales.
- La simulación de CA5 se hizo con un script en el espacio temporal de la sesión, fuera del repositorio.

**Decidido por el dueño después de la validación 1 (2026-11-24), en el análisis v0.29 como D44(5) y D44(6)**
- (5) Crear usuarios lo hace el `ADMIN` o el rol con permiso de crear en el módulo usuarios (RF-33): la página `/signup` sale y el login lleva a todos a `/admin`.
- (6) El panel `admin-dashboard` sale y `/admin` abre la página de clientes hasta el cuaderno digital de I4.

**Decidido por la IA en la v0.2, pendiente de confirmar**
- E8: el registro de la API (`POST /api/auth/register`) sigue hasta I1. A la pregunta de si se quitaba, el dueño respondió con el principio de D44(5) y no eligió ninguna opción. La IA lo leyó así: hoy es la única forma de crear usuarios, y convertirlo en un alta con permiso necesita el punto de verificación de I1, leer RNF-13 a RNF-19 antes de tocar `SecurityConfig` y decidir cómo nace el primer `ADMIN`. Mientras tanto sigue abierto, como hoy.
- E9: el alcance `metrics` de `labeler.yml`, `pr-hygiene.yml` y la plantilla de PR queda fuera, como cambio de CI aparte (D37).
- `navbar`, `footer` y `hero` salen con el resto de `landing/` porque la raíz queda solo en el aviso (D44(4)). Con ellos salen los números de WhatsApp escritos en el código, sin copiarlos a ningún documento.

**Qué cambió en la v0.2** (corrige la validación 1)
- CA1: citan la fila de páginas del frontend (D44(2); análisis, secciones 5 y 10) y el caso de la URL vieja (RNF-26).
- CA2: Prometheus y Grafana citan también la sección 5 del análisis; las variables de Heroku citan D33 y la sección 10, no D44(3); «sin animación» cita el plan (I2) y el Anexo C, no la propuesta del texto del aviso.
- Se agregaron los seis hallazgos: `admin-dashboard` (D44(6)), `/signup` y el login (D44(5)), `navbar`, `footer` y `hero` (D44(4)), `badge.component.ts`, las variables en el compose, `.env.example`, `run.sh` y `applicationPropiertires.md`, y el alcance `metrics` (E9).
- CA5 pasa a dos búsquedas en un bloque de código: suma `USER_NAME_MAIL`, `APP_PASSWORD`, plurales y compuestos (`Spaces`, `LevelsZones`), rutas en español, `portal`, `signup`, `landing-data`, `.env.example` y `run.sh`, y excluye `provideZoneChangeDetection` de Angular. No suma `metrics`, para no chocar con D45(3).
- Simulada sobre lo que se queda, CA5 no devuelve nada fuera de los archivos que la poda cambia.
- Mide 887 palabras con la regla de D40; la v0.1 medía 895.
- Validación 2: pendiente, en una sesión nueva.

**Decidido por la IA en la validación 2, pendiente de confirmar**
- CA1 se midió con la regla de la validación 1, más las líneas de «Fuera de alcance», que el encargo de esta validación sumó. «Plan, sección 5» cuenta como cita: el plan es una fuente de CA2 y la cita lleva número; la regla de la validación 1 solo nombraba secciones del análisis.
- El choque de E8 con D44(5) se cuenta en CA2 y no solo en CA3: la spec ya lo afirma en 4.2, en fuera de alcance y en un caso borde, y choca con la primera frase de D44(5), se confirme E8 o no, mientras el análisis no anote la excepción.
- Las piezas que se quedan sin uso van como hallazgos aunque el encargo solo pedía las que usan algo que sale, porque RNF-28 y la fila de I0 del plan las piden.
- Las búsquedas de CA5 se corrieron con `bash` y GNU grep, con un script en el espacio temporal de la sesión, porque en la terminal de esta sesión (zsh) `grep` es una función sobre `ugrep` y `$R` no se parte en palabras.
- La búsqueda 1 imprime líneas enteras de `.env.example`, con valores: salieron vacíos o números de puerto. Aquí solo se anotan nombres. No se abrieron `.env`, `backend/.env`, `backend/parking-management-api.env` ni `data/`.
- El número de `AuthService` se ubicó por número de línea, dentro del texto del correo, sin copiarlo.

**Decidido por el dueño después de la validación 2 (2026-11-24), en el análisis v0.30**
- D44(7): desde la poda, `POST /api/auth/register` exige `ADMIN`; I1 lo cambia por el permiso de crear del módulo usuarios, y el primer `ADMIN` de cada base se crea a mano hasta entonces. Descarta la E8 de la v0.2, que lo dejaba abierto.
- D45(8): el alcance `metrics` de `labeler.yml`, `pr-hygiene.yml`, la plantilla de PR y `CONTRIBUTING.md` se cambia con CI, fuera de la poda. Es la E9 de la v0.2.
- D45(3) se ajustó: ya no dice que `SecurityConfig` «solo» pierde la ruta de prometheus, porque D44(7) también lo cambia.

**Qué cambió en la v0.3** (corrige la validación 2)
- CA2: el registro exige `ADMIN` (D44(7)) y ya no hay E8; el caso «el paso se detiene y se pregunta» cita `AGENTS.md`; `application.properties` cita D39(10); «registra sin correo» cita D44(7) y D45(4); Flyway cita D42(5).
- Antes de escribir el cambio del registro se leyeron RNF-13 a RNF-19, como pide `AGENTS.md`. La regla tiene que ir antes de los dos `permitAll` de `/api/auth/**` de `SecurityConfig`, porque gana la primera que coincide.
- Variables: la fila de Prometheus y Grafana nombra también sus puertos y direcciones en compose, `.env.example`, `run.sh` y `Makefile`, y sus propiedades.
- Piezas sin uso (RNF-28): sale una fila con `stat-card`, `spinner`, `formatDuration`, `register()` de `api.service.ts` y las imágenes de testimonios y flujo.
- CA5: el bloque ya no usa una variable de rutas, así que corre igual en `sh`, `bash` y `zsh` (probado: el mismo número de líneas y sin errores). Usa `-o` para no imprimir los valores de `.env.example`, y suma `data-jdbc`, `TestRest`, `AdminDashboard`, `ClientDashboard`, `metrics/`, `-metrics` y `METRICS_`. Mientras no se haga el cambio de CI de D45(8), `metrics/` en `labeler.yml` es una coincidencia justificada.
- CA3 ya no pide confirmar propuestas: no queda ninguna.
- Mide 882 palabras con la regla de D40; la v0.2 medía 887.
- Validación 3: pendiente, en una sesión nueva.

**Pruebas añadidas:** ninguna; es un documento.
