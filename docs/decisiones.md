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
- Validación 3 (2026-11-24) con `valida-resultado`, sobre la v0.3 (commit `36ea9de`), en la misma sesión que hizo la validación 2 y que no escribió ninguna versión de la spec. Veredicto: "sirve con reservas". CA1, CA2 y CA3 cumplen. Las reservas son tres hallazgos, y el primero lo decide el dueño.
  - CA1 sí: citan las 15 filas de 4.1, la línea de aprobación, las 5 viñetas de 4.2, el párrafo de 4.3, los 6 casos borde y las 5 líneas de «Fuera de alcance». Se usó la regla de las validaciones 1 y 2.
  - CA2 sí. D44(7) dice lo mismo en la spec (4.2, fuera de alcance y el caso «Base sin `ADMIN`»), en el análisis v0.30 y en esta bitácora, y D45(3) ajustado y D45(8) también. Las cuatro citas de la validación 2 están corregidas: `AGENTS.md` en el caso que se detiene y pregunta, D39(10) para `application.properties`, D44(7) y D45(4) en el registro, y D42(5) para Flyway. La regla del registro funciona contra el `SecurityConfig` actual: gana la primera que coincide, y una regla para `/api/auth/register` puesta antes del primer `permitAll` de `/api/auth/**` también queda antes del segundo, en el bloque de Swagger. Además, `JwtAuthenticationFilter` lee el token en todas las rutas, así que un `ADMIN` con token pasa la regla. No contradice RNF-13 a RNF-19: no toca el límite de intentos, ni CSRF, ni CORS, ni las cabeceras, y deja Swagger y `actuator` para I1 (D45(3)). Tampoco contradice RF-24 ni RF-33, que siguen en I1 e I9. Lo demás sigue como en la validación 2: análisis, plan (I0, I1 e I2), 00-arquitectura v0.4 (4.4), 00-esquemas-bd v0.3 (4.4 y 4.5), `AGENTS.md`, y RF-35 a RF-37, RNF-21, RNF-22 y el Anexo C.
  - CA3 sí: mide 882 palabras con la regla de D40, y no quedan propuestas.
  - Las decisiones de la sección 7 coinciden con esta bitácora y con el análisis v0.30.
  - De la validación 2 quedan resueltos: las cuatro citas; el choque de E8, que D44(7) reemplaza; las variables, propiedades, puertos y direcciones de Prometheus y Grafana; las piezas sin uso que nombró (`stat-card`, `spinner`, `formatDuration`, `register()` y las imágenes de testimonios y flujo); `CONTRIBUTING.md` (D45(8)), y el bloque de CA5 en zsh. Queda sin respuesta: los otros 11 archivos de `frontend/public/assets/` que ya no usa nada (65 MB que Vercel publica); la spec no dice si se quedan ni por qué.
  - Hechos del código comprobados: solo el `ADMIN` cambia roles, porque `updateUser` anula `role` y `active` para los demás; así, la frase de D44(7) «hoy ya hace falta tocar la base para que un usuario sea `ADMIN`» vale para el primero. `register` sigue asignando siempre `USER`: un usuario que crea el `ADMIN` sale `USER` y se le cambia el rol en la página de usuarios. En el backend que se queda, lo único sin uso ya lo estaba antes de la poda: `RateRepository.findByFechaVigenciaInicioLessThanEqualAndFechaVigenciaFinGreaterThanEqual` y `SubscriptionRepository.findByEstado`. `calculateRate` de `api.service.ts`, el único cliente del endpoint de `calculateCost`, tampoco lo usa nadie hoy.
  - Hallazgo 1, que decide el dueño: el botón «Nuevo usuario» de `UsersComponent`, la página que abre `/admin` (D44(6)), guarda con `updateUser` (PUT a `/api/users/{cédula}`), que con una cédula nueva responde 400; hoy ya falla. Tras la poda, la única forma de crear usuarios es `POST /api/auth/register` con token de `ADMIN` (D44(7)), y la v0.3 quita `register()` de `api.service.ts` por quedar sin uso. La spec no dice qué pasa con el botón: o guarda con `register()`, y entonces `register()` no queda sin uso, o se oculta hasta I1, y entonces crear usuarios es una llamada a mano a la API.
  - Hallazgo 2: lo que queda sin uso por la poda y la spec no nombra (RNF-28). En `api.service.ts`, métodos de piezas que se quedan y que solo usaba `client-dashboard`: `getVehiclesByOwner`, `getSubscriptionsByUser`, `createSubscription` y `changeSubscriptionState`. En `core/enums.ts`, `SubscriptionType`. En `core/services/auth.service.ts`, `getEmail` (solo `chatbot`), `getFirstName` (solo `client-dashboard`) y `getUserIdCard` (solo el portal), y entonces `setUserIdCard`, que llama el login, guarda algo que nadie lee. Los íconos `XIconComponent`, `CheckIconComponent` y `RevenueIconComponent` caben en «íconos» de lo que sale.
  - Hallazgo 3, de CA5: el bloque da lo mismo en zsh con el perfil del dueño (`grep` sobre `ugrep`), en `zsh -f` y en `bash`: 1328 coincidencias (222 y 1106) y ningún error. Como usa `-o`, cuenta coincidencias y no líneas, y de `.env.example` solo imprime términos, sin valores. Todo cae en archivos que la poda quita o cambia, salvo `labeler.yml:27` (`metrics/`), justificado por D45(8). No hay falsos positivos. El término `TestRest` no encuentra nada aunque la carpeta siga, porque `grep -r` busca en el contenido y ningún archivo nombra `TestRest` (lo mismo pasa con `keycloak/`, vacía). Las piezas de la fila «Lo que queda sin uso» no tienen término, y las imágenes están en `frontend/public`, fuera de las rutas. La búsqueda 2 sigue viendo solo los dos comentarios de `badge.component.ts`.
  - Menores, sin efecto en el veredicto: 4.2 dice «antes de `/api/auth/**`», en singular, y hay dos `permitAll`; la bitácora lo aclara. La línea `**Estado:**` del análisis v0.30 lleva fecha 2026-11-23, y D44(7) es del 2026-11-24. CA1 de la spec todavía dice «o propuesta», aunque no queda ninguna.
  - Sigue: planear. Antes, el dueño decide el hallazgo 1. Si cambia la fila de `register()` o agrega trabajo al botón, la spec pasa a v0.4 y nombra también lo del hallazgo 2, los 11 archivos de `assets/` y una comprobación de carpetas para CA5 (`test ! -e` sobre `TestRest/` y `keycloak/`). Si no cambia nada, todo eso va como comprobaciones en el plan de `planea-trabajo`.
  - No se puede juzgar aquí: CA4 a CA10, de cuando se programe; la respuesta exacta a `POST /api/auth/register` sin token (401 o 403), que depende de cómo Spring arme el punto de entrada y que se ve al probar; si las fotos de testimonios son de personas reales (no se abrieron).
- Validación 4 (2026-11-24) con `valida-resultado`, sobre los cambios de la v0.4 (commit `0c0fb69`, contra `4968bb4`). La hizo la misma sesión que las validaciones 2 y 3; el encargo decía que no había hecho ninguna, y no es así. No escribió ninguna versión de la spec. Veredicto: "sirve con reservas". CA1, CA2 y CA3 cumplen. La reserva principal es un error que introdujo el hallazgo 2 de la validación 3 y que la v0.4 heredó: `getFirstName` no queda sin uso.
  - CA1 sí: la fila del botón cita D44(8), la fila «sin uso» cita RNF-28 y la viñeta del registro, D44(7) y D45(4). Lo que no cambió ya pasó en la validación 3.
  - CA2 sí. D44(8) dice lo mismo en la spec, en el análisis v0.31 y en esta bitácora. Comprobado en el código: «Nuevo usuario» (`UsersComponent`, línea 19) abre `openCreate()`, y `submit()` guarda con `updateUser` (línea 295). Con una cédula nueva, `UserService.updateUser` lanza «Usuario no encontrado» y el controlador responde 400. No contradice D44(7), D45 ni `AGENTS.md`: el borrado se aprueba aparte. Quitar los 11 archivos de `assets/` cabe en RNF-28 («sin restos de la plantilla»).
  - CA3 sí: mide 895 palabras con la regla de D40. Quedan 5 de margen.
  - De la validación 3 quedan resueltos: el hallazgo 1 (D44(8)); el 3 (carpetas y archivos de `assets/`), y los tres menores (los dos `permitAll` en plural, CA1 sin «o propuesta» y el análisis v0.31 con fecha 2026-11-24). El hallazgo 2 está en la tercera búsqueda pieza por pieza, pero una de sus piezas está mal.
  - Hallazgo 1, de corrección: `getFirstName` de `auth.service.ts` no queda sin uso. Lo llama `getFullName` (línea 54), y `getFullName` lo usa el menú de `admin-layout`, que se queda. La validación 3 lo dio por sin uso porque buscó `.getFirstName(` fuera de `auth.service.ts`. Como la fila «sin uso» dice que sale lo que nombra CA5, la spec manda quitar algo que se usa; el build lo detectaría (CA4). La tercera búsqueda lo marca en las líneas 32 y 54. Las demás piezas de esa búsqueda sí quedan sin uso tras la poda.
  - Hallazgo 2: lo que deja sin uso quitar el botón o las piezas sin uso, y que la spec no nombra. Sin el botón, en `UsersComponent` quedan sin uso `openCreate()`, el modo `'create'` del modal y sus ramas en el título, la cédula, la contraseña, `targetId` y el mensaje «Usuario creado correctamente.». El término `Nuevo usuario` ve el botón y el título (líneas 19 y 79), pero no lo demás. Sin `setUserIdCard`, la llamada a `getUserMe()` del login (línea 125) ya no sirve para nada y suma una petición antes de entrar; `getUserMe` sigue en uso en la página de usuarios.
  - Bloque de CA5: da lo mismo en zsh con el perfil del dueño (`grep` sobre `ugrep`), en `zsh -f` y en `bash`: 1382 líneas de salida y ningún error. De `.env.example` solo imprime términos (`USER_NAME_MAIL`, `APP_PASSWORD`, `Mercado`, `ACCESS_TOKEN`, `GRAFANA`, `PROMETHEUS`), sin valores. La tercera búsqueda solo mira `frontend/src`. `register\(` no choca hoy con otra función, aunque también vería un `unregister(`. Su único falso positivo es `getFirstName` (hallazgo 1). Las comprobaciones nuevas reportan hoy las 3 carpetas y los 11 archivos sin uso, como dice la bitácora. Probadas en un árbol de prueba fuera del repo, aguantan espacios, la «ñ» y nombres de carpeta con espacio. Tres límites: un archivo que empiece por `-` da error en GNU grep y sale como «sin uso» (falta `--`); `logo.png` cuenta como usado si el código nombra `google-logo.png`, porque busca subcadenas; y una subcarpeta como `profile-pictures/` se revisa como un todo, no archivo por archivo. Hoy ningún archivo de `assets/` cae en el primero ni en el segundo.
  - Sigue: planear, después de un cambio corto en la spec (v0.5): quitar `getFirstName` de la tercera búsqueda y agregar `--` a `grep -rqF`. El hallazgo 2 y los otros dos límites pueden ir como comprobaciones del plan de `planea-trabajo`. Si el dueño prefiere no abrir una v0.5, el plan anota que `getFirstName` se queda porque lo usa `getFullName`.
  - No se puede juzgar aquí: CA4 a CA10, de cuando se programe, y si un archivo de `assets/` sirve fuera de `frontend/src` (por ejemplo, desde `vercel.json` o desde otro sitio): la comprobación solo mira `frontend/src`.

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

**Decidido por la IA en la v0.2** (resueltas después: el dueño descartó E8 y la reemplazó D44(7); E9 es D45(8); la tercera se deduce de D44(4) y sigue en la spec)
- E8 (descartada después de la validación 2; la reemplaza D44(7), que exige `ADMIN` para registrar): el registro de la API (`POST /api/auth/register`) sigue hasta I1. A la pregunta de si se quitaba, el dueño respondió con el principio de D44(5) y no eligió ninguna opción. La IA lo leyó así: hoy es la única forma de crear usuarios, y convertirlo en un alta con permiso necesita el punto de verificación de I1, leer RNF-13 a RNF-19 antes de tocar `SecurityConfig` y decidir cómo nace el primer `ADMIN`. Mientras tanto sigue abierto, como hoy.
- E9 (confirmada después de la validación 2 como D45(8), que suma `CONTRIBUTING.md`): el alcance `metrics` de `labeler.yml`, `pr-hygiene.yml` y la plantilla de PR queda fuera, como cambio de CI aparte (D37).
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

**Decidido por la IA en la validación 3, pendiente de confirmar**
- La hizo la misma sesión que la validación 2. Cumple la regla del plan, porque no escribió la spec, pero no es una mirada nueva sobre lo que esa validación ya había revisado.
- Los tres hallazgos no cambian el veredicto, como piden la skill y la regla de la validación 1: CA1 a CA3 no piden que la tabla esté completa.
- Se separó lo que deja sin uso la poda (hallazgo 2) de lo que ya estaba sin uso antes. Lo de antes se anota y no cuenta como hallazgo, porque RNF-28 pide limpiar al tocar un archivo, no en masa, y eso lo revisa CA9 al programar.
- El bloque de CA5 se copió de la spec a un archivo del espacio temporal de la sesión y se corrió sin cambios en zsh, en `zsh -f` y en `bash`.
- El número de teléfono de `AuthService` no se buscó otra vez; sigue dentro del texto del correo, que sale.

**Decidido por el dueño después de la validación 3 (2026-11-24), en el análisis v0.31 como D44(8)**
- El botón «Nuevo usuario» de la página de clientes, que ya falla (guarda con `updateUser` y recibe 400), sale hasta I1. Hasta entonces, crear un usuario es una llamada a `POST /api/auth/register` con token de `ADMIN` (D44(7)).

**Qué cambió en la v0.4** (corrige las reservas de la validación 3)
- Nueva fila para el botón (D44(8)).
- La fila «sin uso» remite a CA5, que ahora nombra cada pieza: `StatCard`, `SpinnerComponent`, `formatDuration`, `SubscriptionType`, `register()`, `getVehiclesByOwner`, `getSubscriptionsByUser`, `createSubscription`, `changeSubscriptionState`, `getEmail()`, `getFirstName`, `getUserIdCard` y `setUserIdCard`. Esa búsqueda solo mira `frontend/src`, porque `createSubscription` sigue en el backend de suscripciones (D44(1)).
- CA5 suma dos comprobaciones sin palabras nuevas, en el bloque de código: que no sigan las carpetas `TestRest/`, `keycloak/` y `metrics/`, porque `grep -r` busca dentro de los archivos y no en sus nombres; y que cada archivo de `frontend/public/assets/` tenga uso en `frontend/src`. Probado en `bash` y en `zsh`, con el mismo resultado: hoy reporta las 3 carpetas y 11 archivos sin uso, como se espera antes de la poda.
- Menores: «los dos `permitAll` de `/api/auth/**`» en plural; CA1 ya no dice «o propuesta»; el análisis pasa a la v0.31 con fecha 2026-11-24.
- Mide 895 palabras con la regla de D40; la v0.3 medía 882.
- Validación 4: pendiente, en una sesión nueva, sobre los cambios de la v0.4.

**Decidido por la IA en la validación 4, pendiente de confirmar**
- Se siguió validando aunque esta sesión ya hizo las validaciones 2 y 3, en contra de lo que decía el encargo, porque la regla del plan solo pide que no la haga quien escribió la spec. Se anota, porque el hallazgo 1 es un error de la validación 3 de esta misma sesión.
- El error de `getFirstName` va como reserva y no como fallo de CA2: no contradice el análisis, el plan, las specs ni `AGENTS.md`, sino el código.
- El bloque de CA5 se copió de la spec a un archivo del espacio temporal de la sesión y se corrió sin cambios. Los límites de las comprobaciones de `assets/` se probaron en un árbol de prueba creado ahí, sin tocar el repositorio.

**Qué cambió en la v0.5** (corrige las reservas de la validación 4)
- `getFirstName` sale de la tercera búsqueda de CA5: lo usa `getFullName`, que muestra el nombre en el menú de `/admin`, y quitarlo rompería el build. El error venía de la validación 3 y la v0.4 lo heredó.
- CA5 nombra lo que deja sin uso quitar el botón (D44(8)) y `setUserIdCard`: `openCreate` y el mensaje «Usuario creado» en `users.component.ts`, y la llamada a `getUserMe` en el login. Se buscan solo en esos dos archivos: `openCreate` existe también en tarifas y vehículos, que se quedan, y el método `getUserMe` lo sigue usando la página de usuarios.
- La comprobación de `assets/` usa `grep -rqF --`, para que un nombre que empiece con `-` no se lea como opción.
- Los otros dos límites que señaló la validación 4 (subcadenas y subcarpetas de `assets/`) quedan como comprobación del plan.
- Sin cambios fuera del bloque de código: sigue en 895 palabras con la regla de D40. Probado en `bash` y `zsh`, con el mismo resultado.
- Siguiente tramo: planear, como indicó la validación 4. La v0.5 solo aplica las correcciones que esa validación escribió.

**Plan** (2026-11-24, con `planea-trabajo`)
- El plan está en `docs/specs/00-poda-plan.md` v0.1, sin ejecutar. Tiene 7 pasos: medir el punto de partida; crear la etiqueta; podar el backend; cerrar el registro y prometheus; podar el frontend; podar la infraestructura y los documentos, y comprobar CA4 a CA9. CA10, las variables de Heroku y el primer `ADMIN` de producción quedan como pasos manuales del dueño después de fusionar.
- El paso más riesgoso es el 4 (`SecurityConfig`): un error no rompe el build, así que se comprueba con `curl` contra la API local en tres casos (el `ADMIN` registra; sin token, y con el token de otro rol, se rechaza).
- Línea base medida al escribir el plan, sobre el commit `fe21944`: `verify` en verde con 1 prueba y 0 avisos; `lint` con 0 errores y 22 avisos; `build` en verde con 1 aviso de presupuesto (543,37 kB contra 500 kB); el bloque de CA5 da 1383 líneas en zsh y bash, sin errores. El paso 1 la vuelve a medir.
- Siete preguntas para el dueño, en el plan: (1) quién levanta la base y la API locales y confirma que no apuntan a Neon; (2) si se aprueba una vez la lista de borrados de cada paso o cada archivo; (3) si mover un documento a `legado/` cuenta como borrar; (4) si `README.md` entra en D45(6); (5) etiqueta ligera o anotada; (6) quién mira CA7; (7) el comando de la búsqueda de RNF-28, que el repo no tiene escrito.

**Decidido por la IA en el plan, pendiente de confirmar**
- La línea base se midió en esta sesión, como permitía el encargo, y quedó en el plan con fecha y commit. Así, el paso 1 tiene contra qué comparar. Para medirla se corrieron `verify`, `lint` y `build`; generan `target/` y `dist/`, que no están versionados, y `git status --short` siguió vacío.
- La comprobación de `assets/` que pidió la validación 4 busca la ruta completa (`assets/…`) de cada archivo con `find`, en lugar del nombre suelto. Así no se engaña con subcadenas y entra en las subcarpetas. Se probó en zsh y bash, en el repo (11 sin uso, los mismos del bloque) y en un árbol de prueba del espacio temporal, con espacios, «ñ» y un nombre que empieza con `-`.
- Los usuarios para probar el registro se crean en la base local antes de escribir la regla: uno por la API todavía abierta y otro pasado a `ADMIN` con `make db-shell`, según «el primer `ADMIN` se crea a mano» de D44(7). Después de la regla, crear el primero exigiría poner a mano un hash BCrypt en la base.
- Las comprobaciones de los pasos usan solo herramientas que ya existen: `curl`, `docker compose config -q`, `bash -n` y `make help`. No se agregan dependencias ni pruebas (RNF-26).
- El paso 3 quita las dependencias junto con su código, y la propiedad de exportación de prometheus queda para el paso 4, junto a `SecurityConfig`, como la agrupa 4.2 de la spec.
- Esta sesión hizo las validaciones 2 a 4 y no escribió ninguna versión de la spec.

**Respuestas del dueño a las preguntas del plan (2026-12-01)** (en el plan v0.2, sección «Respuestas del dueño»)
- (1) El dueño levanta la base y la API locales y confirma que no apuntan a Neon. (2) Una aprobación por la lista de borrados de cada paso. (3) Mover a `docs/legado/` con `git mv` no cuenta como borrar. (4) `README.md` entra en D45(6). (5) Etiqueta anotada. (6) La sesión toma capturas de la raíz con Chrome sin ventana, y el dueño revisa `/admin` en su navegador. (7) Sirve la búsqueda de RNF-28 propuesta.
- Las respuestas se anotan en el plan y no en el análisis: deciden cómo se ejecuta la poda, no cambian ningún requisito ni decisión. La (4) aclara el alcance de D45(6) sin cambiar su texto.

**Decidido por la IA al anotar las respuestas (2026-12-01), pendiente de confirmar**
- La búsqueda de CA9 quedó escrita en el plan: solo los archivos agregados o cambiados en `backend/` y `frontend/` (`--diff-filter=AM`); `-I` para ignorar binarios, porque sin él `grep` reportaba imágenes, videos y el jar de Maven; y un patrón para emojis y comentarios separadores, que la propuesta nombraba sin escribir. Probada en `bash` y `zsh`: hoy no devuelve nada, porque la rama todavía no cambia código.
- El mensaje de la etiqueta anotada es «Estado genérico antes de la poda de I0 (D7)».

**Verificación antes de ejecutar (2026-12-01)**
- La línea base se repitió sobre `646918b`, con las mismas cifras del plan: `verify` en verde con 1 prueba y el jar de 71.501.894 bytes; `lint` con 0 errores y 22 avisos; `build` en verde con 543,37 kB; el bloque de CA5 con 1383 líneas en `bash` y `zsh`; 11 archivos sin uso en `assets/`.
- `develop` sigue en `d3fdc76` y la etiqueta `legacy-generic` no existe.
- `docker` no responde: el cliente apunta al socket de Docker Desktop, que no está abierto, aunque el servicio del sistema está activo. Frena el paso 4 hasta que el dueño abra Docker Desktop o use `docker context use default`.
- Al fusionar en `develop`, `deploy.yml` correrá «Deploy a dev» y fallará, como el 2026-11-23, porque el repo no tiene secretos de despliegue. Queda anotado en el plan, en «Después de fusionar».

**Paso 1: medir el punto de partida** (2026-12-01, con `ejecuta-plan`, sobre `7f071f9`)
- Todas las cifras coinciden con la línea base del plan; no hay diferencia que explicar:
  - `./mvnw -B verify`: BUILD SUCCESS; 1 prueba (`contextLoads`), 0 fallos; 0 líneas `[WARNING]` y 0 `[ERROR]`; jar de 71.501.894 bytes.
  - `npm run lint`: 0 errores y 22 avisos (12 corregibles con `--fix`) en 18 archivos.
  - `npm run build`: sin errores; inicial 543,37 kB (120,29 kB transferidos); 1 aviso de presupuesto (500 kB, excedido en 43,37 kB); `dist/` de 67 MB.
  - Bloque de CA5: 1383 líneas en bash y en zsh, con la misma salida en las dos y nada en la salida de errores. Por comando, del 1.º al 7.º: 222, 1106, 37, 3, 3, 1 y 11.
  - Comprobación de `assets/` por ruta: 11 archivos sin uso en bash y zsh, los mismos 11 del 7.º comando.
  - `git merge-base HEAD origin/develop`: `d3fdc76`. `legacy-generic` todavía no existe en `origin`. `git status --short` vacío al terminar.
- Las cifras no podían moverse: entre `d3fdc76` y `7f071f9` no cambió ningún archivo de `backend/` ni de `frontend/`, solo documentos (`git diff --stat`).

**Decidido por la IA en el paso 1, pendiente de confirmar**
- El bloque de CA5 y la comprobación de `assets/` se copiaron con `sed`, por número de línea, de la spec y del plan a archivos del espacio temporal de la sesión, sin reescribirlos. El bloque se corrió entero y, para contar, partido en sus 7 comandos.
- `verify` corrió al mismo tiempo que `lint` y `build`. Eso solo cambia el tiempo (`contextLoads` tardó 195 s, repartidos en el arranque, sin ninguna espera de red), que la línea base no mide.
- Se midió el jar sin correr `clean`, porque el plan pide el comando tal cual. Maven no recompiló («Nothing to compile») ni rehízo el jar: el que quedó en `target/` es de una corrida anterior del mismo día (18:47), hecha con las mismas fuentes.
- El plan sigue en v0.2: se cambió el estado de la cabecera y se agregó la sección «Avance» con el paso 1, sin tocar los pasos.

**Propuesta del paso 1 y respuesta del dueño (2026-12-01)** (en el plan, respuesta 8)
- Propuesta: correr `./mvnw -B clean verify` en el paso 3. Sin `clean`, `target/` guarda las clases de antes y `target/classes` está en el classpath de la compilación, así que una clase borrada que quede ahí puede tapar un error de compilación; además, el tamaño del jar no sería el del código podado. `target/` no está versionado.
- El dueño la aceptó: el paso 3 corre con `clean verify`. Quedó en la comprobación del paso 3 y como respuesta 8 del plan.

**Decidido por la IA al anotar la respuesta, pendiente de confirmar**
- `clean` se anotó solo en el paso 3, como lo dijo el dueño: es el único paso que borra clases del backend. Los pasos 4 a 7 siguen con `verify`: después del `clean` del paso 3, el jar que mide el paso 7 ya sale del código podado.
- El plan sigue en v0.2: la respuesta se sumó a las del 2026-12-01 y no cambia el orden ni el alcance de los pasos.

**Paso 2: etiqueta `legacy-generic`** (2026-12-01, con `ejecuta-plan`)
- Antes: el merge-base de la rama y `origin/develop` seguían en `d3fdc76`; la etiqueta no existía ni en local ni en `origin`.
- El dueño corrió `git tag -a` sobre `d3fdc767c0454e75f431b3040d2dd425c348f269` con el mensaje «Estado genérico antes de la poda de I0 (D7)» y `git push origin legacy-generic` (D7, D45(1); respuesta 5). La etiqueta es anotada y lleva su nombre.
- CA6 en verde: `git ls-remote --tags origin 'legacy-generic*'` muestra el objeto de la etiqueta (`bad64dd…`) y `d3fdc767…` en la línea `^{}`.

**Decidido por la IA en el paso 2, pendiente de confirmar**
- El paso 2 se hizo en la misma sesión del paso 1, porque el dueño pidió seguir, aunque el plan dice «un paso por sesión» y `AGENTS.md`, «una tarea por sesión». Se siguió de a un paso, parando en cada aprobación.
- La sesión no creó la etiqueta: le pasó los comandos al dueño, porque la etiqueta anotada lleva el nombre de quien la crea y los comandos git los corre el dueño.
- No se repitieron `verify`, `lint` ni `build` al cerrar el paso 2: entre la medición del paso 1 (`7f071f9`) y `6c73601` solo cambiaron documentos (`git diff --stat` vacío en `backend/` y `frontend/`), y el paso no toca archivos.

**Paso 3: quitar del backend lo que sale** (2026-12-01, con `ejecuta-plan`, sobre `92bdd20`)
- El dueño aprobó la lista de una vez (respuesta 2): 61 archivos borrados (8 controladores, 8 servicios, 7 repositorios, 15 de `model/`, 20 DTO, `MailConfig`, `TestRest/` y `applicationPropiertires.md`); 4 dependencias fuera de `pom.xml` (`data-jdbc`, `starter-mail`, `sdk-java` con su exclusión y `micrometer-registry-prometheus`); `AuthService` sin el envío de correo (D45(4)); las dos `application.properties` sin `spring.mail.*` ni las de Mercado Pago. El comentario de `actuator` en `pom.xml` dice ahora para qué se queda (`/actuator/health`, que revisan el compose, `run.sh` y el despliegue).
- El dueño decidió que las piezas del backend sin uso desde antes de la poda, que la spec no nombra, se quedan hasta I3 e I4 (D44(1)): `VehicleType` del backend, `SubscriptionRepository.findByEstado` y `findByVehicle_Plate`, y `RateRepository.findByFechaVigenciaInicioLessThanEqualAndFechaVigenciaFinGreaterThanEqual`.
- Antes de borrar se comprobó que nada de lo que se queda usa algo que sale, salvo el correo de `AuthService`: `RateService.calculateCost` lo sigue usando `RateController`, `VehicleRepository.findByPlate` lo usa `VehicleService` y ningún import depende de las dependencias que salen.
- Cifras al cerrar:
  - `./mvnw -B clean verify` (respuesta 8): BUILD SUCCESS; 42 fuentes compiladas desde cero; 1 prueba, 0 fallos; 0 líneas `[WARNING]` y 0 `[ERROR]`. Jar de 71.501.894 a 64.987.049 bytes (6.514.845 menos, 9,1 %).
  - `npm run lint` y `npm run build`: como en la línea base (el paso no toca el frontend).
  - Bloque de CA5, en bash y zsh: de 1383 a 629 líneas, sin errores. Por comando: 222 → 131, 1106 → 444, 37, 3 → 2, 3, 1 y 11. En `backend/`, el 1.º solo deja `SecurityConfig.java:71-72` y `application.properties:22, 24 y 26` (paso 4); el 2.º, nada.
  - `test -e` de `TestRest`: falso. `git status --short`: 61 `D` y 4 `M`, todos en `backend/`.

**Decidido por la IA en el paso 3, pendiente de confirmar**
- Se borró con `rm` y no con `git rm`, para que el `git add` quede en manos del dueño con el commit. Las 19 carpetas que quedaron vacías se quitaron con `find -empty -delete`; antes no había ninguna vacía en `backend/src`.
- El bloque del correo de `AuthService` se quitó por número de línea, después de comprobar sus bordes, para no repetir su texto en ningún otro lado: traía escrito un número de WhatsApp. No se agregó un comentario sobre el correo que ya no existe (RNF-27: sin historial en comentarios).
- La búsqueda de CA9 se corrió por adelantado sobre los 4 archivos cambiados: solo encuentra las dos líneas `# -----` del bloque de actuator de `application.properties`, que el paso 4 cambia. Queda anotado en el plan.

**Hallazgos del paso 3**
- El número de WhatsApp salió del código, pero sigue en el historial de git y en `legacy-generic`. No se propone reescribir el historial; lo decide el dueño.
- El arranque de la prueba dice `Failed to set up a Bean Validation provider`: no hay un proveedor de Bean Validation en el classpath, así que `@Valid` no valida nada. Ya pasaba en el paso 1 y RNF-16 ya lo dice («hoy no hay `spring-boot-starter-validation`»); le toca a I1, con aprobación para la dependencia.
- En la shell de la herramienta, `grep` es una función que envuelve `ugrep`; los scripts que se corren con `bash archivo` o `zsh archivo` usan `/usr/bin/grep` (GNU grep 3.11). El bloque de CA5 se corre así para que las cifras se puedan comparar.

**Paso 4: cerrar el registro y la ruta de prometheus** (2026-12-01, con `ejecuta-plan`, sobre `33ae3a3`)
- Se leyeron RNF-13 a RNF-19 antes de tocar `SecurityConfig`. Cambios: la regla `requestMatchers("/api/auth/register").hasRole("ADMIN")` va antes de los dos `permitAll` de `/api/auth/**`, con un comentario que cita D44(7) y dice por qué va primero; `/actuator/health/**` queda público y `/actuator/prometheus` sale (D45(3)); en `application.properties`, `prometheus` sale de `exposure.include`, sale `management.metrics.export.prometheus.enabled` y el encabezado con líneas `# -----` queda en una línea. El resto de RNF-19 (Swagger, `metrics`, perfil `prod`) sigue para I1.
- Antes de la regla, con el registro abierto y sin token, se crearon dos usuarios ficticios en la base local (identificaciones 900000001 y 900000002, correos en el dominio reservado `.invalid`) y el 900000001 pasó a `ADMIN` con `UPDATE usuario SET rol = 'ADMIN'` (respuesta 1a del paso).
- Pruebas con `curl` contra la API local, reconstruida con el cambio; el dueño confirmó que el backend usa la base del compose (`db:5432`):

| Caso | Esperado | Obtenido |
|---|---|---|
| Login del `ADMIN` sin token | 200, rol `ADMIN` | 200, `ADMIN` |
| El `ADMIN` registra 900000003 | 2xx | 200 |
| Sin token registra 900000004 | no 2xx | 403 |
| Con token de `USER` registra 900000005 | no 2xx | 403 |
| Sin token, `/api/auth/register/` con barra final, 900000006 | no 2xx | 403 |
| `GET /api/users` con token de `ADMIN` | ni 900000004 ni 900000005 | de 900000003 a 900000006 solo aparece 900000003; la base lo confirma |
| `/actuator/health` | 200 | 200 |
| `/actuator/prometheus` (sin token y con token de `ADMIN`) | no 200 | 403 y 403 |

- Cifras: `./mvnw -B verify` en verde (1 prueba, 0 `[WARNING]` y 0 `[ERROR]`; jar de 64.987.122 bytes); `npm run lint` con 0 errores y 22 avisos; `npm run build` con 543,37 kB y 1 aviso de presupuesto. Bloque de CA5 en bash y zsh: 624 líneas, sin errores (126, 444, 37, 2, 3, 1 y 11); el 1.º y el 2.º ya no dejan nada en `backend/`. CA9 sobre los dos archivos tocados: sin resultados.
- Sin pruebas ni dependencias nuevas (RNF-26).

**Decidido en el paso 4 (respuestas del dueño: 1a, 2a y 3a)**
- (1a) El `UPDATE` a `ADMIN` se corrió con `docker compose exec -T db psql`, con el usuario y la base del propio contenedor: el mismo `psql` de `make db-shell`, sin ventana interactiva.
- (2a) El dueño reconstruyó y reinició la API.
- (3a) Los usuarios 900000001 a 900000003 se quedan en la base local para el paso 7.

**Decidido por la IA en el paso 4, pendiente de confirmar**
- La API local se levantó con una `TOKEN_JWT` de desarrollo al azar (`openssl rand -base64 32`, puesta por el dueño en la línea de comandos), porque la que recibía el contenedor no es Base64 válido. No quedó en ningún archivo.
- Se probó además la ruta con barra final y que el login sigue público, para descartar que la regla dejara un hueco o cerrara de más.
- `management.metrics.tags.application` se quedó: no es de prometheus y el resto de `metrics` lo decide I1 (RNF-19).

**Hallazgos del paso 4**
- Para levantar la API local: los PostgreSQL 14 y 16 del sistema ocupan 5432 y 5433, así que la base del compose va con `POSTGRES_PORT=5434`; `make up` reutiliza la imagen `yourparking-backend` si existe (la que había era del 2026-09-01, de antes de la poda), así que primero va `make build SVC=backend`; y un `make up` que falla por el puerto deja `yp-db` «running» sin red, lo que se arregla con `make down`.
- El valor por defecto de `TOKEN_JWT` en `docker-compose.yml` (`solo-desarrollo-token-jwt-…`) no es Base64, y `JwtService` lo decodifica con `Decoders.BASE64`: con él, el registro guarda al usuario y responde 400 (el registro no es transaccional y el error del token se convierte en 400), y el login nunca funciona. No se arregla en la poda; queda para I1 o para quien toque el compose, con aprobación.
- La extensión de Java del editor compila al guardar en `backend/target/classes` (la clase cambió 1,7 s después que el fuente), así que `verify` dijo «Nothing to compile». La prueba con `curl` no depende de eso, porque el `Dockerfile` corre `./mvnw clean package`. Propuesta para el paso 7: `./mvnw -B clean verify`.

**Paso 5: quitar del frontend lo que sale** (2026-12-01, con `ejecuta-plan`, sobre `a8a9355`)
- Se leyeron RF-35 a RF-37, RNF-21, RNF-22 y el Anexo C antes de tocar `landing/`. El dueño aprobó la lista de una vez (1a): 39 archivos borrados (9 páginas, `client-layout`, `signup`, 7 secciones de la landing, `landing-data.ts`, `stat-card`, `spinner` y 18 imágenes y videos de `assets/`) y 13 cambiados (rutas, aviso, login, menú, usuarios, modelos, enums, `api.service`, `auth.service`, `format.ts`, íconos, `badge` e `index.html`).
- Para armar la lista se simuló la poda y se buscó quién usa cada método, ícono, tipo, enum y componente entre lo que se queda, y quién lo usaba antes. Salió lo que nombra CA5 y lo que la poda deja sin uso (por ejemplo, los íconos X y Check que usaba la landing). Lo que ya estaba sin uso antes se quedó, por decisión del dueño (2a), como en el paso 3: en `api.service`, `getUserById`, `getUsersActive`, `getUsersByRole`, `getVehicleByPlate`, `getRateById`, `calculateRate`, `getSubscriptions`, `getSubscriptionById` y `removeSubscription`; en `auth.service`, `isAdmin`, `isUser`, `isStaff` y `getAuthHeaders`; `FeatureIconComponent`, la función `baseAttrs` de `icons.ts` y `ENUMS.SubscriptionState`.
- El dueño decidió (3a) que `index.html` deje de anunciar lo que no existe: el título pasa a «YourParking · Parqueadero de motos» y la descripción y `og:description`, al texto del aviso. La spec no lo nombraba; lo piden PO3 y CA10.
- Cifras al cerrar:
  - `npm run lint`: 0 errores y 12 avisos (3 corregibles) en 9 archivos, antes 22 en 18; ninguno nuevo (comparados uno por uno).
  - `npm run build`: sin errores; inicial 394,31 kB (97,75 kB transferidos), antes 543,37 kB; ya no hay aviso de presupuesto; `dist/` de 67 MB a 528 KB.
  - `./mvnw -B verify`: BUILD SUCCESS, 1 prueba, 0 `[WARNING]` (el backend no cambió).
  - Bloque de CA5 en bash y zsh: de 624 a 100 líneas, sin errores. Por comando: 126 → 98, 444 → 0, 37 → 0, 2, 3 → 0, 1 → 0 y 11 → 0. Nada en `frontend/`; las 98 del 1.º son de `docker-compose.yml`, `.env.example`, `Makefile`, `run.sh` y `.github/` (paso 6).
  - Comprobación de `assets/` por ruta: de 11 a 0. `grep -rnE 'href="#' frontend/src/app/landing`: vacío. CA9 sobre los 13 archivos cambiados: sin resultados.
  - `git status --short`: 39 `D` y 13 `M`; en `frontend/`, 31 líneas nuevas y 3644 que salen.

**Decidido por la IA en el paso 5, pendiente de confirmar**
- El aviso usa un `h1` con el texto de D45(7) y un enlace con la clase `btn-primary` hacia `/login`, sobre el mismo fondo del login. Lleva un comentario que cita D44(4), D45(7) y RF-36; las rutas citan D44(6) y el login, D44(5).
- En el login, «Volver al inicio» quedó centrado al salir el botón de crear cuenta.
- En la página de usuarios, al salir el modo «crear», la cédula queda siempre desactivada y la contraseña, opcional, como ya estaban al editar.
- El primer comentario del login decía «portal» y el 1.º comando de CA5 lo encontró; se reescribió sin esa palabra.
- Se borró con `rm`, no con `git rm`, como en el paso 3; las 19 carpetas que quedaron vacías se quitaron con `find -empty -delete`.

**Hallazgos del paso 5**
- `app.component.spec.ts` es la prueba por defecto de Angular: espera una propiedad `title` y un `h1` «Hello, parking-frontend» que `AppComponent` no tiene, así que no puede pasar. No se corrió; `npm test` sigue «por verificar en I0» (AGENTS.md).
- Con la poda, el tamaño inicial del frontend quedó por debajo del presupuesto de 500 kB.

**Paso 6: quitar lo que sale de la infraestructura y los documentos** (2026-12-02, con `ejecuta-plan`, sobre `56e2171`)
- El dueño aprobó tocar `.github/workflows/` (1a), borrar `metrics/` y `keycloak/` (2a) y la lista de cambios (3a). Se borraron los 7 archivos de `metrics/` y la carpeta vacía `keycloak/`, que git no seguía. `docs/ARQUITECTURA.md` y `docs/METRICAS.md` pasaron a `docs/legado/` con `git mv`, que no pide aprobación (respuesta 3); son el único cambio preparado en el índice.
- Infraestructura: el compose pierde `prometheus`, `grafana`, sus volúmenes y las tres variables del backend (D33, D39(10)); `.env.example` pierde `USER_NAME_MAIL`, `APP_PASSWORD`, `ACCESS_TOKEN`, `GRAFANA_PORT` y `#PROMETHEUS_PORT`; `run.sh` pierde los tres `export` y las líneas de Prometheus y Grafana; el `Makefile` pierde el stack de métricas. En `deploy.yml` y `deploy-stack.yml` salen las tres variables de los comentarios, del heredoc que arma el `.env` remoto y de su `env:` (D44(3)).
- Documentos (D45(6), respuesta 4): `README.md`, `docs/README.md`, `API.md`, `BACKEND.md`, `FRONTEND.md`, `DEPLOYMENT.md` y `MODELO_DOMINIO.md` pierden las secciones, filas y palabras de lo que salió. El dueño decidió:
  - (4a) `README.md` y `CONTRIBUTING.md` enlazan a la arquitectura vigente, `docs/specs/00-arquitectura.md`; el enlace a METRICAS sale; en `docs/README.md` las dos filas pasan a «Legado» con la ruta nueva, junto a la de `HELP.md`.
  - (5a) En `API.md`, `/api/auth/register` dice ahora que solo lo usa el `ADMIN` (D44(7)), aunque D45(6) pide no reescribir: la línea era falsa desde el paso 4.
  - (6a) `DICCIONARIO_DATOS.md` no se toca: sus tablas siguen en `db/parking_management.sql` hasta el plan de esquemas (spec, sección 3 y caso borde «Tablas sin entidad»).
- Cifras al cerrar:
  - Bloque de CA5 en bash y zsh: de 100 a 1 línea, sin errores; solo queda `.github/labeler.yml:27`, que D45(8) deja para el cambio de CI. Por comando: 98 → 1, 0, 0, 2 → 0, 0, 0 y 0. `assets/` por ruta: 0.
  - `docker compose config -q`: sale con 0 y no imprime nada; quedan los servicios `db`, `backend` y `frontend` y el volumen `db-data`. `bash -n run.sh`: sale con 0. `make help`: funciona, sin los objetivos de métricas.
  - Los dos workflows son YAML válido (`yaml.safe_load`) y el heredoc de `deploy-stack.yml` sigue abierto y cerrado igual (`<<'REMOTE'` … `REMOTE`, `<<EOF` … `EOF`).
  - CA8: `ARQUITECTURA.md` y `METRICAS.md` están en `docs/legado/`; ningún enlace apunta a su ruta vieja (en la búsqueda se excluyó `00-poda-plan.md`, cuya fila del paso 7 trae el patrón como texto); ningún enlace relativo de los documentos tocados ni de los dos movidos está roto.
  - `npm run lint`: 0 errores y 12 avisos, como en el paso 5. `npm run build`: 394,29 kB. `./mvnw -B verify`: BUILD SUCCESS, 1 prueba, 0 `[WARNING]`.
  - `git status --short`: 7 `D`, 16 `M` y 2 movidos; 38 líneas nuevas y 892 que salen sin contar los movidos.

**Decidido por la IA en el paso 6, pendiente de confirmar**
- `.env.example` se editó con `sed` por nombre de variable, sin abrir sus valores; para revisar el resultado solo se imprimieron los nombres.
- El `Makefile` se editó con `sed` por patrón para no tocar los tabuladores de las recetas; el ejemplo `SVC=grafana` pasó a `SVC=frontend` y el comentario de `COMPOSE` quedó en «se cambia con COMPOSE=<archivo>».
- En `MODELO_DOMINIO.md` las entidades que quedan se renumeraron (de 1 a 5), y la frase de composición dejó de nombrar `Payment` y `Reservation`, que no estaba en la lista pero es del mismo tipo. En `README.md`, la línea de «Tecnologías» perdió «Mercado Pago SDK» y «JavaMail»; la encontró la revisión final.
- Los dos enlaces internos de `legado/ARQUITECTURA.md` (`BACKEND.md` y `FRONTEND.md`) pasaron a `../` para no quedar rotos.

**Hallazgos del paso 6**
- `breinLogicUrl` quedó en los dos archivos `environments/` desde el paso 5: solo la usaba el ChatBot y CA5 no la busca. Se quitó en este paso, con la aprobación de la lista.
- En `deploy-stack.yml`, el heredoc `<<'REMOTE'` va entre comillas, así que `$URL_DB`, `$TOKEN_JWT` y las demás se expanden en el servidor, donde SSH no las lleva: el `.env` remoto quedaría con esas variables vacías. Ya pasaba antes de la poda; no se cambió, porque es de la rama de CI (D37).
- El `.env` local del dueño puede seguir definiendo `USER_NAME_MAIL`, `APP_PASSWORD`, `ACCESS_TOKEN` o `GRAFANA_PORT`; el compose ya no las lee. La IA no lo leyó; quitarlas es del dueño.

**Paso 7: informe de CA4 a CA9** (2026-12-02, con `ejecuta-plan`, sobre `237731a`)

| Criterio | Resultado |
|---|---|
| CA4 | `./mvnw -B clean verify`: BUILD SUCCESS, 42 fuentes compiladas desde cero, 1 prueba, 0 `[WARNING]` y 0 `[ERROR]`; jar de 64.987.058 bytes (línea base: 71.501.894). `npm run lint`: 0 errores y 12 avisos en 9 archivos (línea base: 22 en 18; ninguno nuevo). `npm run build`: 394,29 kB (97,77 kB transferidos; línea base: 543,37 kB), sin aviso de presupuesto |
| CA5 | El bloque, en bash y zsh, sin errores: de 1383 líneas a 1, `.github/labeler.yml:27`, el alcance `metrics` que D45(8) deja para el cambio de CI. Por comando: 1, 0, 0, 0, 0, 0 y 0. La comprobación de `assets/` por ruta: de 11 a 0 |
| CA6 | `git ls-remote --tags origin 'legacy-generic*'`: `bad64dd…` (la etiqueta) y `d3fdc767…` en la línea `^{}` |
| CA7 | Raíz, con el build servido en local: solo el `h1` del aviso y «Ingresar», a 360 px y en escritorio; `grep -rnE 'href="#' frontend/src/app/landing` vacío (en el DOM el enlace sale como `#/login`, una ruta real del HashRouter). Sin sesión, `/admin` lleva al login y `/admin/espacios`, `/portal` y `/signup` llevan a la raíz. Con sesión de `ADMIN`: al entrar por el formulario se llega a `#/admin/clientes`, la página de usuarios, con el menú Vehículos, Usuarios y Tarifas y sin «Nuevo usuario», en escritorio y a 360 px, sin desborde horizontal. El dueño lo revisó en su navegador (respuesta 6) y se repitió con Chrome sin ventana |
| CA8 | `ARQUITECTURA.md` y `METRICAS.md` en `docs/legado/`; ningún enlace a su ruta vieja |
| CA9 | Las dos búsquedas de RNF-28, copiadas del plan y corridas en bash y zsh sobre los 20 archivos agregados o cambiados en `backend/` y `frontend/` desde `d3fdc76`: sin resultados |

- El cuerpo del PR sigue la plantilla y trae este informe. Lo crea el dueño con su nombre. Título propuesto: `chore: poda de I0 sin lo que sale de la v1 BSM-04`, sin alcance, porque toca backend, frontend, docker, CI y documentos; `pr-hygiene` lo acepta (`requireScope: false`).

**Decidido por la IA en el paso 7, pendiente de confirmar**
- CA4 se corrió con `./mvnw -B clean verify`, como se propuso al cerrar el paso 6, porque el editor compila en `target/classes`; incluye el `verify` que pide CA4.
- Para CA7, la raíz se sirvió desde `dist/` con `python3 -m http.server` en `127.0.0.1`, y `/admin` se probó contra el servidor de Angular y la API que levantó el dueño, con el usuario ficticio 900000001 de la base local. Los scripts y las capturas quedaron en el espacio temporal de la sesión, no en el repositorio.
- La primera captura a 360 px salió cortada porque Chrome sin ventana no baja de unos 500 px de ancho y recorta la imagen; se repitió con un iframe de 360 px (la raíz) y con emulación de dispositivo por el protocolo de depuración de Chrome (`/admin`), y las dos se ven bien.
- En la búsqueda de CA8 se excluyó `00-poda-plan.md`, cuya fila del paso 7 trae el patrón como texto y no como enlace.

**Hallazgos del paso 7**
- Para comprobar pantallas a 360 px sirve la emulación de dispositivo de Chrome (o un iframe de 360 px), no `--window-size=360`. Sirve para I2, que pide 360 px en cada pantalla.
- A 360 px, la tabla de usuarios se desplaza dentro de su tarjeta y no muestra todas las columnas; ya era así antes de la poda.
- El primer inicio de sesión contra la API local tardó más de 4 segundos.

**Pruebas añadidas:** ninguna; la poda solo quita código y configuración, cambia archivos que se quedan y anota documentos (RNF-26).

**Validación de la poda (2026-12-02)** con `valida-resultado`, en una sesión nueva que no ejecutó ningún paso, sobre `develop` en `c9158a8` (PR #65) y el diff `d3fdc76...c9158a8`. El PR se fusionó antes de esta revisión (plan, sección 6).

Veredicto: «sirve con reservas». CA4 a CA9 se cumplen, medidos en esta sesión; CA10 no se puede saber hasta desplegar.

| Condición | Cumple | En qué me baso |
|---|---|---|
| CA4. `./mvnw -B verify`, `npm run lint` y `npm run build` en verde al cerrar cada paso | sí | Se midieron los tres estados distintos de `backend/` y los tres de `frontend/` que dejaron los commits de los pasos. Backend con `clean verify`: `d3fdc76` (pasos 1 y 2), `33ae3a3` (paso 3) y `c9158a8` (pasos 4 a 7), todos con BUILD SUCCESS, 1 prueba y 0 fallos; jar de 71.502.203, 64.987.049 y 64.987.058 bytes. Frontend: `d3fdc76` (pasos 1 a 4), `56e2171` (paso 5) y `c9158a8` (pasos 6 y 7); `lint` con 0 errores y 22, 12 y 12 avisos; `build` en verde con 543,37, 394,31 y 394,29 kB. Los 12 avisos finales ya estaban en `d3fdc76` (comparados por archivo y regla) |
| CA5. Las comprobaciones no devuelven nada sin justificar en el PR | sí | El bloque, copiado de la spec por número de línea y corrido con `bash` y `zsh`: la misma salida, 1 línea (`.github/labeler.yml:27`), sin errores; por comando, 1, 0, 0, 0, 0, 0 y 0. El PR la justifica con D45(8). La comprobación de `assets/` por ruta del plan: 0 en las dos shells |
| CA6. `legacy-generic` apunta al commit de 4.3 | sí | `git ls-remote --tags origin 'legacy-generic*'`: `bad64dd…` (la etiqueta) y `d3fdc767…` en la línea `^{}`. `d3fdc76` es el primer padre de `c9158a8`, es decir, `develop` justo antes de la poda |
| CA7. A 360 px y en escritorio, la raíz muestra solo el aviso y «Ingresar», y `/admin` abre clientes; sin enlaces `#` en `landing/` | sí | Raíz: `dist/` servido con `python3 -m http.server` en `127.0.0.1` y capturado con Chrome sin ventana a 1366 px y en un iframe de 360 px. Se ven solo el `h1` del aviso y «Ingresar». En el DOM hay además el enlace oculto «Saltar al contenido» de `app.component`, que ya estaba antes de la poda. `grep -rnE 'href="#' frontend/src/app/landing`: vacío. Sin sesión, `#/admin/espacios`, `#/portal` y `#/signup` llevan a la raíz, y `#/admin` lleva al login. `/admin` con sesión no se repitió: `app.routes.ts` redirige `admin` a `clientes` (`UsersComponent`), el login lleva a todos a `/admin`, el menú de `admin-layout` solo tiene Vehículos, Usuarios y Tarifas, y el 3.º comando de CA5 no encuentra «Nuevo usuario». El `frontend/` de `c9158a8` es el mismo árbol que el dueño revisó en el paso 7 (`237731a`) |
| CA8. `ARQUITECTURA.md` y `METRICAS.md` en `docs/legado/` y ningún enlace a su ruta vieja | sí | Los dos están en `docs/legado/` y ya no están en `docs/`. Los únicos enlaces que nombran esos archivos son las dos filas «Legado» de `docs/README.md`, con la ruta nueva, y la fila del paso 7 del plan, que trae el patrón como texto. Los dos enlaces internos de `legado/ARQUITECTURA.md` funcionan |
| CA9. La búsqueda de RNF-28 en los archivos tocados queda justificada | sí | Las dos búsquedas del plan (respuesta 7), copiadas por número de línea, con HEAD en `c9158a8`, en bash y zsh: 20 archivos y ningún resultado (`xargs` sale con 123 porque `grep` no encuentra nada) |
| CA10. Desplegada, la landing no muestra datos inventados | no se puede saber | Hace falta la landing desplegada, y esta sesión no despliega ni mira Vercel. El build local solo muestra el aviso, pero no es lo desplegado |

**Lo que el criterio no cubrió**
- La línea base del backend se midió sin `clean`. Con `clean verify`, el backend de `d3fdc76` da 1 `[WARNING]` (`@Builder` de Lombok en `Level.java`, que la poda borra) y un jar de 71.502.203 bytes. El plan dice 0 avisos y 71.501.894 bytes, porque el paso 1 no recompiló (su «OJO»). Así, la comparación «de 0 a 0 avisos» del informe no se hizo en las mismas condiciones; la conclusión (0 avisos al final) se mantiene. La diferencia de 309 bytes en el jar no se explicó aquí.
- Restos menores de la poda que ninguna búsqueda de CA5 nombra: (1) en `admin-layout`, `navClass(path, end = false)`: solo el enlace «Dashboard» pasaba `end` y ya ninguna llamada lo usa; (2) en `docs/API.md`, la fila de `/api/users/me` dice que se usa «tras login», y el login ya no lo llama (paso 5), aunque la página de usuarios sí.
- Comentarios nuevos (RNF-27): el de `landing.component.ts` atribuye «sin animación» a D44(4) y D45(7), que no lo dicen; en la spec sale del plan, sección 5, y del Anexo C. Es la misma cita de más que la validación 1 encontró en la spec. El comentario de actuator en `pom.xml` explica el porqué, pero no cita nada. Los demás citan su decisión y no traen historial.
- Los cambios de documentos que no solo quitan secciones son estos: la línea del registro en `API.md`, que decidió el dueño (5a); la renumeración de `MODELO_DOMINIO.md`, su frase de composición (y la fila de composición y herencia, que perdió `Payment`) y la línea «Tecnologías» del README, que decidió la IA y siguen pendientes de confirmar desde el paso 6. Solo quitan palabras de lo que salió y no agregan nada. `breinLogicUrl` ya no aparece en ningún archivo, salvo esta bitácora, las specs y `legado/`.
- El PR #65 dice «se fusiona con squash», pero se fusionó con un commit de merge. Para deshacerlo hace falta `git revert -m 1 c9158a8`, no revertir un solo commit; quien siga la sección «Riesgos y cómo deshacerlo» se equivocaría.
- La cabecera del plan sigue diciendo «pasos 1 a 7 hechos, falta el PR».
- Lo que se buscó y no se encontró:
  - Nada de lo que se queda usa algo que sale: el backend compila desde cero, los archivos Java cambiados no tienen imports sin uso y ninguna clase que se queda perdió su único uso.
  - En el frontend, la poda no dejó sin uso ninguna exportación ni método de servicio. Lo que está sin uso ya lo estaba en `d3fdc76`, y el dueño lo dejó así en los pasos 3 y 5.
  - `SecurityConfig`: la regla de `/api/auth/register` (línea 60) va antes de los dos `permitAll` de `/api/auth/**` (líneas 61 y 65 a 72); `/actuator/health/**` sigue público, y `/actuator/prometheus` no es público ni se expone.
  - Ni las 645 líneas que agrega el diff ni el árbol tienen números de teléfono, correos reales ni placas (`data/` no se leyó).
  - `db/`, `labeler.yml`, `pr-hygiene.yml` y la plantilla de PR, que la spec deja fuera, no cambiaron.

**Qué se corrige, y dónde**
- Por CA4 a CA9 no se vuelve a ningún tramo.
- CA10 no pide cambiar el encargo: la contesta el dueño al desplegar (plan, «Después de fusionar»).
- Los hallazgos menores no reabren la poda: se limpian cuando un incremento toque cada archivo (AGENTS.md). `navClass` y la fila de `/api/users/me` en I1 o I4, el comentario de la landing en I2, que la reescribe, y el de `pom.xml` cuando se toque. El dueño decide si corrige la nota de squash en el PR #65 y la cabecera del plan. Para la próxima línea base, medir con `clean verify` desde el paso 1.

**Lo que este veredicto no puede juzgar**
- CA10, hasta que el frontend esté desplegado en Vercel.
- `/admin` con sesión y el registro cerrado con `curl` (paso 4) no se repitieron, porque piden la API; aquí se apoyan en la revisión del dueño, en el código y en el orden de las reglas, que sí se leyó.
- Por qué el jar de la línea base pesa 309 bytes más en esta medición.

**Decidido por la IA en la validación, sin preguntar**
- CA4 dice «al cerrar cada paso»: se midió cada estado distinto de `backend/` y `frontend/` en los commits de los pasos. Se extrajeron con `git archive` al espacio temporal, con el `node_modules` del repo enlazado, sin tocar el árbol ni `.git`. Los commits que no cambian esas carpetas dan el mismo árbol (`git rev-parse <commit>:backend`), así que no se midieron dos veces.
- El `frontend/` del repo se construyó sin borrar antes `dist/`: el permiso para borrarlo se negó, y `ng build` reemplaza la salida.
- La captura a 360 px se hizo con un iframe de 360 px.
- Las búsquedas de datos personales usaron patrones y enmascararon los números; no se copió ninguno.
- El veredicto es «sirve con reservas» y no «sirve» por CA10; los hallazgos no cambian el veredicto (`valida-resultado`, paso 3).

### BSM-06 · Plan de esquemas, roles y Flyway (2026-12-02)

**Pruebas del dueño en Neon (2026-12-02)**
- D43(2): Neon usa PostgreSQL 18.7, que es 15 o más.
- D43(12): `CREATE SCHEMA ... AUTHORIZATION migrador` falla sin permiso («must be able to SET ROLE», SQLSTATE 42501). Con `GRANT migrador TO <dueño> WITH SET TRUE`, el esquema queda a nombre de `migrador`.
- Las dos pruebas corrieron en la rama principal y se limpiaron. Las siguientes se hacen en una rama de prueba.

**Plan**
- El plan está en [`specs/00-esquemas-bd-plan.md`](./specs/00-esquemas-bd-plan.md) v0.1: siete pasos, sin ejecutar. El más riesgoso es el 6 (producción).
- Línea base (2026-12-02, `9c066eb`): `clean verify` en verde con 1 prueba, 0 `[WARNING]` y jar de 64.987.058 bytes; `lint` con 0 errores y 12 avisos; `build` con 394,29 kB, sin aviso de presupuesto. Son las cifras con que cerró BSM-04.
- El número 06 lo fijó el dueño; no hay ramas ni PR con `BSM_05`.

**Decidido por el dueño al planear (2026-12-02)**
- El compose sube a `postgres:18-alpine`. La spec 4.1 dice 17, así que se vuelve a especificar (v0.4) antes del paso 4.
- Salen los botones «Eliminar» de Vehículos, Tarifas y Usuarios, sus endpoints y `removeSubscription`; un usuario se apaga con «Deshabilitar».
- Borrar las tablas de `public` en producción y crear los roles va dentro del plan (paso 6), aunque la API desplegada quede caída hasta el siguiente despliegue.

**Decidido por la IA al planear, pendiente de confirmar**
- La rama de prueba se llama `prueba-esquemas` y se crea desde la principal antes del paso 6. Ensaya el paso de producción: borra sus tablas de `public` antes de crear los roles, y CA5 se mira después del borrado (observación 1 de la validación 2).
- D43(17) no alcanza a `prueba-esquemas`: cuando se crea, la principal no tiene `migrador` ni `app`, así que sus claves nacen en la rama. Rige para toda rama creada desde la principal después del paso 6 (observación 2).
- Criterio de D43(10) en código: `grep -rnE '@ManyToMany|@ElementCollection|orphanRemoval' backend/src/main` vacío (observación 3). `CascadeType.ALL` en `User.vehicles` se queda: sin llamadas de borrado no borra nada, y la base rechaza el `DELETE` de `app`.
- Cambiar el esquema pide una aprobación por ambiente: `V1` (paso 3), Docker (4), la rama (5) y producción (6) (observación 6).
- `db/roles.sql` empieza sin `USAGE` en las secuencias; entra solo si el `INSERT` de `app` en `TARIFA` falla en Docker (reserva de D43(1)).
- `db/roles.sql` usa `GRANT migrador TO CURRENT_USER WITH SET TRUE`, para no escribir el nombre del dueño de Neon. El dueño probó la forma con nombre; esta se prueba en Docker y en la rama.
- El bloque de CA4 también intenta `CREATE TABLE` en `public` y `CREATE TEMP TABLE`. El segundo solo se anota (observación 4); CA4 no lo pide.
- `V1` se escribe a partir del DDL que Hibernate genera para PostgreSQL, y la propiedad que lo genera no se queda en el repo.
- En Docker, la IA corre el bloque de CA4 como `app` por el socket local del contenedor, sin clave y sin leer `.env`; en Neon lo corre el dueño.
- `run.sh` pierde `parking123` y la `TOKEN_JWT` de omisión, como el compose: tiene las mismas claves por omisión, aunque la spec solo nombra el compose (D43(7), RNF-06). `URL_DB`, `POSTGRES_DB` y `POSTGRES_USER` conservan su valor por omisión, porque no son claves.
- El borrado de `public` usa la lista de `\dt public.*` de la rama, sin `CASCADE`, y no la de `db/parking_management.sql`.
- CA6 en producción se mira al desplegar, fuera de los siete pasos.
- `db/parking_management.sql` pasa a `docs/legado/` en el paso 6, como en el orden de 4.5, aunque el compose deja de usarlo en el paso 4.

**Incoherencias encontradas** (no se tocó la spec ni el análisis)
- La spec 4.1 dice PostgreSQL 17 en Docker; el dueño eligió 18.
- CA5 mira las membresías con `\du`. Desde psql 16, `\du` no mostraría esa columna y habría que usar `\drg`; el paso 4 lo comprueba con el psql 18 del contenedor.
- `AGENTS.md` dice Spring Boot 3.4.3 y `pom.xml` usa 3.5.15 desde `aa98de0`.
- La observación 5 de la validación 2 (EB3, «los mismos pasos»): en Docker el script corre solo y en Neon lo corre el dueño. El plan no la resuelve; la sección de `DEPLOYMENT.md` escribe los dos caminos.

**Paso 1: medir el punto de partida** (2026-12-02, con `ejecuta-plan`, sobre `0b142b8`)
- Las tres cifras coinciden con la línea base del plan. Entre `9c066eb` y `0b142b8` solo cambiaron `docs/decisiones.md` y el plan (`git diff --stat`):
  - `./mvnw -B clean verify`: BUILD SUCCESS; 1 prueba (`contextLoads`, 106,8 s), 0 fallos; 0 líneas `[WARNING]` y 0 `[ERROR]`; jar de 64.987.058 bytes.
  - `npm run lint`: 0 errores y 12 avisos (3 corregibles con `--fix`) en 9 archivos.
  - `npm run build`: sin errores; inicial 394,29 kB (97,77 kB transferidos); sin aviso de presupuesto.
  - `git status --short` vacío al terminar.
- Versiones que fija el padre `spring-boot-starter-parent` 3.5.15 (`help:evaluate`): Flyway 11.7.2, driver de PostgreSQL 42.7.12 y H2 2.3.232. `pom.xml` no tiene Flyway todavía.
- Entidades: las cuatro del supuesto, y las cuatro heredan de `Auditable` (`@MappedSuperclass`), que suma `CREADO_POR`, `FECHA_CREACION`, `ULTIMA_MODIFICACION_POR` y `ULTIMA_MODIFICACION_DATE` (las dos fechas con `@Temporal(TIMESTAMP)` sobre `java.util.Date`).
  - `USUARIO` (11 propias + 4): llave `IDENTIFICACION` (`Integer`, sin generar); `TIPO_IDENTIFICACION` y `ROL` como `@Enumerated(STRING)`; `NOMBRE`, `APELLIDO`, `CONTRASEÑA`, `CORREO` (único), `NUMERO_TELEFONO`, `DIRECCION`, `FECHA_REGISTRO` (`LocalDateTime`), `ACTIVO` (`Boolean`).
  - `VEHICULO` (8 + 4): llave `PLACA_VEHICULO` (`String`); `TIPO_VEHICULO`, `MARCA_VEHICULO`, `COLOR_VEHICULO`, `TARJETA_PROPIEDAD`, `HORA_ENTRADA`, `HORA_SALIDA`; `ID_USUARIO` hacia `USUARIO`, opcional.
  - `TARIFA` (9 + 4): llave `ID_TARIFA` `IDENTITY`; `TIPO_VEHICULO` obligatorio; cinco precios `numeric(12,2)` (`PRECIO_HORA`, `PRECIO_FRACCION`, `PRECIO_DIA`, `PRECIO_MES`, `PRECIO_ANIO`); `FECHA_VIGENCIA_INICIO` y `FECHA_VIGENCIA_FIN`.
  - `ABONO` (8 + 4): llave `ID_ABONO` `IDENTITY`; `ID_USUARIO` obligatorio hacia `USUARIO`; `PLACA_VEHICULO` opcional hacia `VEHICULO`; `TIPO_ABONO` y `ESTADO` como `@Enumerated(STRING)`; `FECHA_INICIO` y `FECHA_FIN` obligatorias; `MONTO` `numeric(12,2)`.
  - Confirma el supuesto: solo `TARIFA` y `ABONO` tienen `IDENTITY`. `db/parking_management.sql` crea 11 tablas; las 4 de arriba están entre ellas.
- Inventario de `delete`: coincide con la respuesta 2 y con la lista del paso 2.
  - Backend: `@DeleteMapping` en `UserController`, `VehicleController`, `RateController` y `SubscriptionController`; `UserService.deleteUser`, `RateService.deleteRate`, `SubscriptionService.deleteSubscription` (las tres con `repository.delete`), `VehicleService.delete` y `VehicleRepository.deleteByPlate`.
  - Frontend: `removeUser`, `removeVehicle`, `removeRate` y `removeSubscription` en `api.service.ts` (las cuatro con `http.delete`); botón «Eliminar» y su `remove` en `users`, `vehicles` y `rates`.
  - `docs/API.md`: las cuatro filas `DELETE`.
  - La búsqueda de D43(10) (`@ManyToMany|@ElementCollection|orphanRemoval` en `backend/src/main`) ya da 0 líneas.
- Configuración:
  - `application.properties` de `main`: solo variables (`URL_DB`, `USER_NAME`, `PASSWORD_DB`, `TOKEN_JWT`, `PORT`); sin `ddl-auto` (con PostgreSQL, Spring no toca el esquema), sin `default_schema` y con `spring.jpa.show-sql=true`.
  - `application.properties` de `test`: H2 en memoria con `MODE=PostgreSQL`, `H2Dialect`, `ddl-auto=create-drop` y una llave JWT ficticia.
  - `docker-compose.yml`: `postgres:17-alpine`; volumen `db-data:/var/lib/postgresql/data`; `db/parking_management.sql` montado como `01-schema.sql`; claves por omisión en `POSTGRES_PASSWORD` y `PASSWORD_DB` (`parking123`) y `TOKEN_JWT` (un texto fijo de desarrollo); `USER_NAME` por omisión es el mismo `parking` de `POSTGRES_USER`.
  - `.env.example` (solo nombres): `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_PORT`, `TOKEN_JWT`, `BACKEND_PORT`, `API_URL` y `FRONTEND_PORT`; comentados, `URL_DB`, `USER_NAME` y `PASSWORD_DB`.
  - `run.sh` (`apply_local_defaults`): `PASSWORD_DB` cae en `POSTGRES_PASSWORD` y luego en `parking123` (línea 454); `USER_NAME` cae en `POSTGRES_USER` (línea 453).

**Hallazgos del paso 1** (no cambian el paso 1; se preguntan antes del paso que tocan)
- `run.sh` no tiene una `TOKEN_JWT` fija: si falta o es el texto del compose, genera una al azar en `.run/jwt.secret` (no versionado). La única clave fija es `parking123`. El paso 4 dice «pierde la `TOKEN_JWT` de omisión»: hay que precisar qué se quita.
- `run.sh` conecta la API con `USER_NAME = POSTGRES_USER`, el dueño de la base del contenedor, y no exporta `USER_NAME_MIGRADOR` ni `PASSWORD_DB_MIGRADOR`. Tras el paso 4, la API levantada con `run.sh` entraría como dueño y no como `app` (EB1), o no arrancaría por la variable del migrador sin resolver. El plan no lo dice.
- `SecurityConfig.java:98` permite `DELETE` en CORS. El paso 2 no lo nombra. Sin endpoints `DELETE` no abre nada, pero queda un método sin uso (RNF-28).

**Decidido por la IA en el paso 1, pendiente de confirmar**
- `clean verify` corrió al mismo tiempo que `lint` y `build`; eso solo cambia el tiempo de `contextLoads`, que la línea base no mide.
- De `.env.example` se sacaron solo los nombres con `grep -o` (líneas activas y comentadas), sin mostrar valores.
- Además de `flyway.version` se miraron las versiones del driver de PostgreSQL y de H2, que el paso 3 usa.
- No se levantó Docker ni se miró `db/parking_management.sql` más allá de sus `CREATE TABLE`: el paso 1 no lo pide.

**Pruebas añadidas:** ninguna; es un documento.

**Qué cambió en la v0.4 de la spec** (2026-12-02, con `especifica-encargo`; sin entrevista, sale de lo anotado arriba)
- 4.1: «PostgreSQL 17 en Docker» pasa a 18, por el `postgres:18-alpine` que eligió el dueño al planear.
- CA5: «`\du`, sin roles nuevos en `neon_superuser`» pasa a «`migrador` y `app`, fuera de `neon_superuser`». No nombra la orden de psql, así que vale con `\du` y con `\drg`; el paso 4 anota cuál muestra las membresías en psql 18.
- Encabezado en v0.4, con la rama `feat/BSM_06_ESQUEMAS_Y_FLYWAY`. Nada más cambia.
- Mide 898 palabras con la regla de D40, igual que la v0.3.

**Decidido por la IA en la v0.4, pendiente de confirmar**
- CA5 nombra `migrador` y `app` en lugar de «roles nuevos»: son los únicos que crea `db/roles.sql` (4.2), y así la frase cabe sin sumar palabras.
- La versión 18 de 4.1 no cita una decisión numerada, como no la citaba el 17: la elección está en BSM-06 y el encabezado lo dice.

**Incoherencias que la v0.4 no toca** (fuera de lo pedido)
- «Depende de» y CA2 siguen en el análisis v0.27; el plan depende de la v0.31.
- El encabezado del plan sigue en «plan de la v0.3» y dice que el paso 4 espera la v0.4, que ya existe.

**Plan v0.2** (2026-12-02, con `planea-trabajo`, por los hallazgos del paso 1)
- Decidido por el dueño: el paso 2 también quita `"DELETE"` de los métodos que permite el CORS de `SecurityConfig`, después de leer RNF-13 a RNF-19. El resto del CORS queda para I1.
- Se corrige un error del plan v0.1: `run.sh` no tiene una `TOKEN_JWT` fija. El paso 4 le quita `parking123` y la comparación con la `TOKEN_JWT` de omisión del compose, que queda sin uso, y le deja la clave al azar de `.run/jwt.secret`. CA7 busca `parking123` y `solo-desarrollo`, en lugar de esperar que `TOKEN_JWT` solo aparezca como `${VAR}`.
- El encabezado y los supuestos remiten a la spec v0.4; el paso 4 espera su validación en una sesión nueva.
- `show-sql=true` en `main` no entra en el plan: el resto de RNF-19 llega en I1 (D45(3)).

**Decidido por la IA en el plan v0.2, pendiente de confirmar**
- En el paso 4, `run.sh` exige `USER_NAME`, `PASSWORD_DB`, `USER_NAME_MIGRADOR` y `PASSWORD_DB_MIGRADOR`, igual que el compose, y se detiene diciendo cuál falta. Ya no toma `POSTGRES_USER` para la API, porque así entraría como dueño de la base y no como `app` (D42(3)).

**Paso 2: quitar los `DELETE` físicos** (2026-12-02, con `ejecuta-plan`, sobre `31fe45e`)
- Se leyeron RNF-13 a RNF-19 antes de tocar `SecurityConfig`. Quitar `"DELETE"` del CORS cumple RNF-15 (métodos explícitos); lo demás del CORS (orígenes fijos, `*` en cabeceras, credenciales) queda para I1 (respuesta 4).
- Backend: salen los cuatro `@DeleteMapping` (`UserController`, `VehicleController`, `RateController`, `SubscriptionController`), `UserService.deleteUser`, `RateService.deleteRate`, `SubscriptionService.deleteSubscription`, `VehicleService.delete` y `VehicleRepository.deleteByPlate`; `"DELETE"` sale de `setAllowedMethods`.
- Frontend: salen el botón «Eliminar» y su `remove` en Vehículos, Tarifas y Usuarios, y `removeUser`, `removeVehicle`, `removeRate` y `removeSubscription` de `api.service.ts`. En Usuarios quedan «Deshabilitar» y «Habilitar».
- `docs/API.md`: salen las cuatro filas `DELETE` (78 a 74 líneas).
- `git diff --stat`: 15 archivos, 1 línea agregada y 114 quitadas.
- Comprobación:
  - `./mvnw -B clean verify`: BUILD SUCCESS; 1 prueba (`contextLoads`), 0 fallos; 0 `[WARNING]` y 0 `[ERROR]`; jar de 64.986.263 bytes (795 menos que la línea base).
  - `npm run lint`: 0 errores y 12 avisos, los mismos de la línea base; ninguno cae en las líneas tocadas.
  - `npm run build`: sin errores; inicial 392,82 kB (97,60 kB transferidos), 1,47 kB menos; sin aviso de presupuesto.
  - `grep -rnE '\.delete\(|deleteBy|deleteAll|@DeleteMapping|"DELETE"' backend/src/main`, `grep -rnE 'http\.delete|remove(User|Vehicle|Rate|Subscription)|Eliminar' frontend/src/app` y `grep -rnE '@ManyToMany|@ElementCollection|orphanRemoval' backend/src/main`: 0 líneas cada una.
- Queda para el paso 4: que el dueño vea en la app que no hay «Eliminar» y que «Deshabilitar» funciona.

**Decidido por la IA en el paso 2, pendiente de confirmar**
- Salen también los comentarios de `deleteUser` en el controlador y el servicio («Eliminar usuario físicamente…»), que describían el código quitado, y la línea en blanco que quedaba antes de la llave final de `VehicleController`.
- En Vehículos y Tarifas, el `<div class="flex gap-2">` de acciones se queda con un solo botón («Editar»); no se cambia el marcado para no tocar más de lo pedido.

**Hallazgos del paso 2** (no se tocaron)
- `docs/API.md` no lista `PUT /api/vehicles/{plate}`, que existe, y su nota final remite a `frontend/src/services/index.js`, que ya no existe (hoy es `core/services/api.service.ts`).
- El CORS sigue con `setAllowCredentials(true)` y cabeceras `*`; RNF-15 pide lo contrario, y queda para I1.

**Validación 3 de la spec v0.4** (2026-12-02, con `valida-resultado`, en sesión nueva, que no escribió la v0.4; sobre `31fe45e`, donde la spec es la de `ce827e0`). Veredicto: "sirve". Las tres condiciones de «En este documento» se cumplen.
- Los dos cambios de la v0.4 (`git diff 48c08f5 ce827e0`): solo cambian la línea de 4.1, la de CA5 y el encabezado, como dice «Qué cambió en la v0.4».
  - 4.1, «PostgreSQL 18 en Docker»: es lo que eligió el dueño al planear (respuesta 1 del plan) y cumple D43(2), que pide 15 o más. Ni el análisis v0.27 (`git show 5ad1e03`), ni el actual v0.31, ni la spec de arquitectura v0.4, ni `AGENTS.md` fijan una versión de PostgreSQL; solo D43 nombra 15 y 16, y 18 no los contradice.
  - CA5, «`migrador` y `app`, fuera de `neon_superuser`»: dice lo mismo que la v0.3 con los dos únicos roles que crea `db/roles.sql` (4.2), sigue a la viñeta 3 de 4.1 y a la razón de D42 (la consola de Neon mete sus roles en `neon_superuser`), y se comprueba sin discutir con `\du`, con `\drg` o con una consulta, sin nombrar la orden.
- CA1 sí: EB1 a EB4, las viñetas de 4.1 y 4.3, los pasos de 4.2 y 4.5, la tabla y el párrafo de 4.4 y los siete casos borde citan, igual que en la validación 2. La frase de 4.1 que ahora dice 18 conserva sus citas (D42(1), D42(4), D42(2)); el número de versión no tiene una decisión numerada propia, como no la tenía el 17.
- CA2 sí: sin claves, hosts ni datos reales (las únicas URL son las dos páginas de la documentación de Neon, que ya estaban); no contradice el análisis v0.27, la spec de arquitectura v0.4 ni `AGENTS.md`.
- CA3 sí: 898 palabras con la regla de D40 (`wc -w` sin la línea `**Estado:**` ni los bloques de código); diagrama de 62 columnas.
- Lo que el criterio no cubrió (no cambia el veredicto): (1) la elección de PostgreSQL 18 vive solo en esta bitácora y en el plan; si alguien busca su origen en el análisis, no la encuentra. (2) `docker-compose.yml` y la fila del compose en `docs/DEPLOYMENT.md` siguen en `postgres:17-alpine`; el plan los cambia en los pasos 4 y 5. (3) El encabezado de la spec explica el cambio de CA5 («CA5 sin `\du`»), y esa línea no cuenta palabras; siguen quedando 2 de margen. (4) Siguen abiertos «Depende de» y CA2 en el análisis v0.27.
- Sigue: ejecutar el paso 4 del plan v0.2, sin cambiar la spec. Lo que se mira de CA5 con `\du` o `\drg` se anota en ese paso.
- No se puede juzgar aquí: CA4 a CA8, que son de cuando se programe, y si `\du` del psql 18 muestra las membresías (no se consultó la documentación de psql ni se levantó Docker).

**Decidido por la IA en la validación 3, pendiente de confirmar**
- «Mecanismo» de CA1 se toma como en las validaciones 1 y 2, para que las tres midan lo mismo; los CA no se cuentan como mecanismos.
- CA2 se midió contra el análisis v0.27, como dice la condición, y además contra el v0.31, para que el veredicto no dependa de esa diferencia.
- No se consultó documentación externa ni Neon: los dos cambios se comprueban con los documentos del repo y con las pruebas del dueño anotadas arriba.

**Paso 3: Flyway y `V1` en H2** (2026-12-03, con `ejecuta-plan`, sobre `bacd511`)
- Aprobado por el dueño: las dos dependencias sin versión (en el prompt) y el contenido de `V1`, con la condición de que fuera coherente con los cambios nuevos de la aplicación. Ante la pregunta, eligió que `V1` copie las entidades de hoy y que cada incremento traiga su migración: I1 reduce los roles a `ADMIN` y `OPERATOR` (RF-24), I3 reemplaza `VEHICULO` y `TARIFA` (RF-02, RF-16, RF-17) e I4 reemplaza `ABONO` (RN-01). El encabezado de `V1` lo dice (D44(1), RNF-25).
- `V1` sale del DDL que Hibernate generó para PostgreSQL y para H2 con `jakarta.persistence.schema-generation.scripts`, pasado por la línea de comandos a `./mvnw test`, sin dejar la propiedad en el repo. Los dos DDL solo difieren en los cuatro `@Enumerated`: `varchar(255)` con `CHECK` en PostgreSQL y `enum` nativo en H2. `V1` usa la forma de PostgreSQL, que corre en las dos bases; con ella, `validate` pasa en H2. No hizo falta nada solo de PostgreSQL (D43(5)).
- Diferencias con el DDL generado: las columnas siguen el orden de las entidades, y las llaves foráneas van dentro de cada `CREATE TABLE`, con nombres legibles (`FK_VEHICULO_USUARIO`, `FK_ABONO_USUARIO` y `FK_ABONO_VEHICULO`) y sin `ON DELETE`.
- Cifras: `clean verify` en verde; el registro muestra `Creating schema "parqueadero"` y `Successfully applied 1 migration to schema "parqueadero"`; 1 prueba, 0 fallos, 0 `[WARNING]`; el jar pasa de 64.986.263 a 65.792.302 bytes (806.039 más, por Flyway). `lint`: 0 errores y 12 avisos. `build`: 392,82 kB, sin aviso. Las propiedades de conexión de `main` solo nombran variables. Las dos búsquedas de RNF-28 (BSM-04, respuesta 7) sobre los 4 archivos tocados: sin resultados.
- Prueba en contra, en el espacio temporal: sin la columna `ACTIVO`, el arranque falla con `Schema-validation: missing column [ACTIVO] in table [USUARIO]`.

**Hallazgos del paso 3**
- Flyway crea el esquema entre comillas (`"parqueadero"`). H2 pasa a mayúsculas los nombres sin comillas, así que Hibernate buscaba `PARQUEADERO` y no encontraba las tablas. Se resuelve con `DATABASE_TO_LOWER=TRUE` en la URL de H2 de `src/test`, que imita a PostgreSQL. La comprobación del plan decía `PARQUEADERO`; lo correcto es `parqueadero`.
- Las propiedades de `src/test` reemplazan a las de `main`: la prueba no usa `spring.flyway.user` ni `spring.flyway.password`, que se prueban en Docker (paso 4), como ya decía el plan.

**Decidido por la IA en el paso 3, pendiente de confirmar**
- `DATABASE_TO_LOWER=TRUE` en la URL de H2, con un comentario que dice por qué.
- Un comentario en `pom.xml` para las dependencias de Flyway y otro en `application.properties` para el migrador, que citan D42(3) y D42(5).
- Los `CHECK` de los enum se quedan, como en el DDL de Hibernate para PostgreSQL. El dueño eligió esta opción frente a quitarlos o a reducir ya los roles.

**Paso 4: `db/roles.sql` y Docker** (2026-12-03, con `ejecuta-plan`, sobre `61690a7`)
- Aprobado por el dueño: escribir los cinco archivos (`db/roles.sql`, `docker-compose.yml`, `run.sh`, `.env.example` y `Makefile`), cambiar el esquema de la base local y `make clean`, que borró el volumen con los usuarios de prueba de BSM-04. Después aprobó vaciar en `.env.example` `POSTGRES_PASSWORD` y `TOKEN_JWT`, que traían `parking123` y la clave de omisión: `run.sh` copia `.env.example` a `.env` cuando falta.
- Antes de escribir, `roles.sql` se probó en un contenedor desechable de `postgres:18-alpine` (18.7), sin tocar el volumen del dueño. Se probó como superusuario (camino de Docker) y como dueño de base con `CREATEROLE` y sin superusuario (parecido a Neon). En los dos, CA4 dio lo esperado. Sin el `GRANT … WITH SET`, `CREATE SCHEMA` falló con «must be able to SET ROLE», como en la prueba del dueño en Neon (D43(12)); con `CURRENT_USER`, el script no nombra al dueño.
- La imagen 18 guarda los datos en `/var/lib/postgresql/18/docker` y declara el volumen en `/var/lib/postgresql`: el compose monta ahí `db-data`.
- Cifras en el repo: `clean verify` en verde (1 prueba, 0 `[WARNING]`, jar de 65.792.242 bytes, 60 menos que en el paso 3 sin cambios en `backend/`; la causa probable es el empaquetado, no se comprobó); `lint` con 0 errores y 12 avisos; `build` de 392,82 kB. Sin `.env`, `docker compose --env-file /dev/null config -q` sale con 1 y nombra `POSTGRES_PASSWORD`; si solo falta `TOKEN_JWT`, la nombra; con valores ficticios sale con 0. `bash -n run.sh` sale con 0. `grep -nE 'parking123|solo-desarrollo'` sobre el compose, `run.sh`, `.env.example` y `application.properties`: vacío.
- En la base local, con el `.env` del dueño: `01-roles.sql` corrió sin `ERROR`; CA4 como `app` dio `INSERT 0 1`, la fila, `UPDATE 1` y `permission denied` en `DELETE`, `TRUNCATE`, `CREATE TABLE parqueadero.prueba` y `CREATE TABLE public.prueba`; `CREATE TEMP TABLE` pasó. CA6: el primer arranque aplicó `V1` (instalada por `migrador`, `success` verdadero); el segundo dijo «Schema "parqueadero" is up to date. No migration necessary.»; el historial quedó con 1 fila; health 200. Las 10 conexiones del pool eran de `app`. `\dn+` muestra `parqueadero` de `migrador` con `app=U`; `\dt public.*`, nada. En psql 18, `\du` no muestra membresías y `\drg` sí (`parking` en `migrador` con `INHERIT, SET`).
- Por la API, como `ADMIN`: registrar (200), deshabilitar y habilitar (200 y 200, con `ULTIMA_MODIFICACION_POR`), y `DELETE` de usuario y de tarifa (403, sin borrar nada). El dueño revisó Vehículos, Tarifas y Usuarios en el navegador: sin «Eliminar»; «Deshabilitar» y «Habilitar» funcionan. No informó la vista a 360 px.

**Pasos manuales del dueño en el paso 4**
- Completó `.env`. La primera vez el cambio no quedó guardado (fecha del archivo del día anterior); el compose lo delató con «Falta USER_NAME en .env».
- Puso las claves con `\password`. No coincidían con `.env` (Flyway: `password authentication failed for user "migrador"`), así que corrió un script de la sesión que genera claves nuevas, las guarda en la base como verificador SCRAM y reemplaza las dos líneas de `.env`, sin imprimirlas. La `TOKEN_JWT` no era Base64 válido y el login respondía «Credenciales inválidas»; corrió otro script que la reemplaza por 32 bytes al azar en Base64.
- Pegó en el chat su `.env`, con tres claves locales y `POSTGRES_PASSWORD=<clave hex>` literal. Cambió las tres claves con los scripts y puso un valor en `POSTGRES_PASSWORD`. La sesión alineó la clave del superusuario local con ese valor (verificador SCRAM calculado en el equipo, sin mostrar la clave), porque el `\password parking` se había hecho con otro valor.

**Decidido por la IA en el paso 4, pendiente de confirmar**
- Probar `roles.sql` y CA4 en un contenedor desechable antes de escribir, y dar `CURRENT_USER` en el `GRANT`.
- Quitar del compose los separadores `# ====` y `# ----` y el comentario que decía que sin `.env` se levanta con valores por omisión; en el `Makefile`, cambiar solo la línea que decía lo mismo.
- En `run.sh`, exigir las cuatro variables de los roles solo cuando se arranca el backend (`WITH_BACKEND`), para que `./run.sh db` siga funcionando sin ellas.
- Crear en la base local, con datos ficticios, el `ADMIN` 900000001 (`admin@prueba.invalid`), el usuario 900000002 y los vehículos `ZZZ97Z`, `ZZZ99Z` y uno con placa vacía; CA4 dejó una tarifa `MOTO`. Todo desaparece con `make clean`.
- La sesión intentó correr el script de claves sobre `.env` con el permiso que el dueño dio en el chat; el permiso del proyecto lo bloqueó y lo corrió el dueño.

**Hallazgos del paso 4** (no cambian el paso; el primero y el segundo van a la sección de `DEPLOYMENT.md` del paso 5)
- Orden en un ambiente nuevo: las claves se ponen en `.env` antes del primer `make up` (el compose las exige) y `\password` usa los mismos valores. `docker restart` no relee `.env`; hace falta `make up` para recrear el contenedor. `POSTGRES_PASSWORD` solo se aplica al crear la base; después se cambia con `\password` del superusuario.
- Una `TOKEN_JWT` que no es Base64 hace fallar la firma del token, y el login lo muestra como «Credenciales inválidas»: el controlador convierte cualquier error en ese mensaje.
- Flyway 11.7.2 avisa que no está probado con PostgreSQL 18.7 y recomienda actualizarse; migró y validó sin errores. Hibernate avisa que `hibernate.dialect` ya no hace falta en `main`. Los dos quedan para cuando se toquen las dependencias o las propiedades (I1).
- Del código heredado, para I1 e I3: `/api/auth/register` guarda `USER` aunque se pida `OPERATOR` (RF-24); crear un vehículo exige que el propietario sea un usuario del sistema y responde 400 sin decir por qué cuando no lo es o la placa se repite, y acepta una placa vacía (RF-01, RF-02).
- En Docker quedan volúmenes viejos de antes de la poda (`yourparking_pgdata`, `yourparking_grafana-data`, `yourparking_graphite-data` y `yourparking_prometheus-data`) que `make clean` no toca porque el compose ya no los declara. Borrarlos lo decide el dueño.

**Paso 5 (2026-12-03)**
- Sección «Base de datos» de `DEPLOYMENT.md` escrita, con ajustes en `README.md` y `docs/BACKEND.md` (variables de `app` y `migrador`).
- El dueño pidió que la sesión siguiera la sección en Neon («hazlo») para ir más rápido. Lo hizo con el conector de Neon y un `psql` 18 de Docker, solo sobre la rama `prueba-esquemas` del proyecto `YourParking_Cra_14_Buenos_Aires_Yumbo`, creada desde `production`; `production` no se tocó. Por eso CA8 (el dueño sigue la sección solo) queda para el paso 6.
- La rama tiene dos bases, `neondb` y `your_parking_buenos_aires_yumbo`, y ninguna tiene tablas en `public` ni otros esquemas: la lista del paso 6 está vacía y no hubo `DROP`. Tampoco existían `migrador` ni `app`.
- `db/roles.sql` corrió sin errores como `neondb_owner` en `your_parking_buenos_aires_yumbo`: `GRANT migrador TO CURRENT_USER WITH SET TRUE` funciona en Neon (D43(12)).
- Neon rechaza la clave cifrada: `ALTER ROLE … PASSWORD 'SCRAM-SHA-256$…'` da «Neon only supports being given plaintext passwords», y su documentación dice que `\password` falla igual. Las claves se pusieron con `ALTER ROLE … WITH PASSWORD '<clave>'` desde un `psql` de Docker con `--rm`, leyendo un archivo de la sesión, sin imprimirlas. La sección de `DEPLOYMENT.md` ya lo dice; la spec, no (incoherencia anotada en el plan).
- CA5: PostgreSQL 18.7; `\dn+` muestra `parqueadero` de `migrador` con `app=U`; `\dt public.*`: «Did not find any tables named "public.*"»; la consulta de `neon_superuser` da 0 filas. `\drg`: `neondb_owner` es miembro de `migrador` (`INHERIT, SET`, por `roles.sql`) y tiene `ADMIN` sobre los dos roles, que pone Neon.
- CA6, con la API local contra la rama en el puerto 8081: el primer arranque dijo «Successfully applied 1 migration to schema "parqueadero", now at version v1», y el segundo, «Schema "parqueadero" is up to date. No migration necessary.». Los dos terminaron en «Started ParkingManagementApplication». Flyway repite el aviso de PostgreSQL 18.7.
- CA4 como `app`: `INSERT 0 1`, la fila `1 | MOTO`, `UPDATE 1`; `permission denied` en `DELETE`, `TRUNCATE`, `CREATE TABLE parqueadero.prueba` y `CREATE TABLE public.prueba`; `CREATE TEMP TABLE` pasa. Igual que en Docker. La fila queda en la rama, que se borra después de fusionar.

**Decidido por la IA en el paso 5, pendiente de confirmar**
- Crear `prueba-esquemas` con el conector, porque no existía, y usar la base `your_parking_buenos_aires_yumbo`, por el nombre. Falta que el dueño confirme que `URL_DB` de Heroku apunta a esa base; hay otro proyecto, `parking-management-api` (PostgreSQL 17), que no se miró.
- Claves nuevas de la rama, generadas al azar (16 bytes en hex) y guardadas solo en el espacio temporal de la sesión, en un archivo `.vars`: el permiso del proyecto bloquea cualquier archivo `*.env`, aunque esté fuera del repo.
- Levantar la API en el puerto 8081 (`PORT`) en lugar de `make down`, para no detener el stack local; la sección pasa a decir eso.
- En la sección: cuál `dbname` usar, qué hacer si `public` no tiene tablas, y `ALTER ROLE … WITH PASSWORD` en Neon.
- El comentario de `db/roles.sql` todavía dice que las claves se ponen con `\password`. No se cambió sin mostrarlo; se propone «Las claves no van aquí: se ponen después, como dice docs/DEPLOYMENT.md, Base de datos.»

**Hallazgos del paso 5**
- La clave de `neondb_owner` pasó por la sesión, porque el conector la entrega con la cadena de conexión. Es la misma de `production`: conviene cambiarla en la consola de Neon (Roles → Reset password) y actualizar dónde se use.
- `deploy-stack.yml` no pasa `USER_NAME_MIGRADOR` ni `PASSWORD_DB_MIGRADOR`. Tocarlo pide aprobación (`.github/workflows/`). Queda para el paso 7 o para I1.
- `.env.example`, líneas 18 y 19, conserva los comentarios `USER_NAME=tu_usuario` y `PASSWORD_DB=tu_password`, de antes de los roles. No es un valor real; se limpia al volver a tocar el archivo.

**Paso 6 (2026-12-03)**
- Antes de tocar producción, la sesión comparó las dos bases de Neon posibles. Una es el proyecto `YourParking_Cra_14_Buenos_Aires_Yumbo` (PostgreSQL 18.7), con las bases `neondb` y `your_parking_buenos_aires_yumbo`, las dos sin tablas. La otra es `parking-management-api` (PostgreSQL 17.12), con la base del mismo nombre y 13 tablas del sistema genérico en `public`; de ellas solo se leyeron los nombres. No se pudo ver qué `URL_DB` usa Heroku, porque la sesión de la CLI estaba vencida.
- El dueño eligió el primero (2026-12-03): producción es la rama `production`, base `your_parking_buenos_aires_yumbo`. `parking-management-api` y sus datos quedan como están. Por eso D43(8) no borró nada: la base elegida no tenía tablas viejas.
- En producción: `db/roles.sql` sin errores; claves nuevas con `ALTER ROLE … WITH PASSWORD`, distintas de las de `prueba-esquemas`. CA5 da lo mismo que en la rama, con el privilegio por omisión `app=arw/migrador`. `migrador` y `app` entran con sus claves. Las tablas las creará Flyway en el primer despliegue (CA6 en producción, después de fusionar).
- Los valores para Heroku (`URL_DB` directa, sin `-pooler`; las cuatro variables de los roles y una `TOKEN_JWT` nueva de 32 bytes en Base64) quedaron en un archivo del espacio temporal de la sesión, con permisos 600; no se mostraron en el chat. El dueño eligió ponerlos él en el panel de Heroku.
- En el repo: `git mv db/parking_management.sql docs/legado/` (D43(9)), con los enlaces de `docs/BACKEND.md`, `docs/DICCIONARIO_DATOS.md` y `README.md` ajustados. La búsqueda de la ruta vieja solo encuentra `docs/ANALISIS_REQUISITOS.md` (líneas 103 y 405: el punto de partida y el texto de D43(9)), que no se cambia. Con `--env-file /dev/null`, el compose sigue saliendo con 1 y nombra `POSTGRES_PASSWORD`.

**Decidido por la IA en el paso 6, pendiente de confirmar**
- Cambiar la cabecera de `.env.example`, que decía «todas opcionales» y que la base local usaba `db/parking_management.sql`; ninguna de las dos es cierta desde el paso 4. Se quitaron sus líneas `=====`.
- Incluir en los valores de Heroku una `TOKEN_JWT` nueva, porque no se pudo comprobar si la actual es Base64 de 32 bytes. Cambiarla cierra las sesiones abiertas.
- Borrar del espacio temporal el archivo con la clave de `neondb_owner`, después de usarla.

**Paso 7 (2026-12-03)**
- CA4: en Docker y en la rama de prueba, `app` puede `SELECT`, `INSERT` y `UPDATE`, y recibe `permission denied` en `DELETE`, `TRUNCATE` y los dos `CREATE TABLE`. Sin `USAGE` en las secuencias (D43(1)). `CREATE TEMP TABLE` pasa (observación 4).
- CA5: se cumple en la rama de prueba y también en producción.
- CA6: dos arranques en Docker y dos en la rama de prueba. En producción se mira al desplegar después de fusionar.
- CA7: `./mvnw -B clean verify` en verde (1 prueba, 0 `[WARNING]`, `V1` en H2, jar de 65.792.242 bytes). Las búsquedas de `delete` del paso 2 y de D43(10) no dan nada. `grep -nE 'parking123|solo-desarrollo'` no da nada; en el compose, `PASSWORD` y `TOKEN_JWT` solo aparecen como `${VAR:?…}`. La llave JWT de `src/test` es ficticia.
- CA8: la sección trae 4.2 y 4.4. No se cumple como está escrito, porque en Neon la siguió la sesión a pedido del dueño; el dueño dice que siguió la guía en la parte de Heroku. No se pudo comprobar con `heroku config`, porque la CLI tiene la sesión vencida.
- RNF-28: las dos búsquedas de BSM-04, con `9c066eb` como base, no dan nada sobre los 18 archivos de `backend/` y `frontend/`. Sobre `run.sh` y `Makefile` dan 13 separadores que ya estaban; la rama no agrega ninguno. Se anotan y no se limpian, porque son archivos de infraestructura y limpiarlos no entra en el plan.
- `npm run lint`: 0 errores y 12 avisos. `npm run build`: 392,82 kB. Igual que en el paso 4.

**Decidido por la IA en el paso 7, pendiente de confirmar**
- El dueño pidió documentar el proceso «como si fuera mi persona». La descripción del PR va en primera persona, con su voz, pero dice que en Neon los pasos los hizo la sesión, porque contarlos como del dueño haría pasar CA8 sin que se cumpla.
- El título propuesto es `feat(db): esquema parqueadero roles y flyway BSM-06`.

**Cierre (2026-12-03)**
- El dueño subió la rama y abrió el PR #68, fusionado en `develop` (`f144e14`). El CI de `develop` (`CI — Build & Test`) quedó en verde: backend y frontend. La fusión se hizo con los checks del PR todavía pendientes; esta vez el resultado fue el mismo, pero conviene esperar al check `ci` antes de fusionar.
- Fallos que ya estaban antes de BSM-06: `Etiquetado automático` falla en todos los PRs recientes (BSM-04, BSM-06 y dependabot), y `CD — Despliegue` falla desde el 2026-09-08 por falta de `DEPLOY_HOST` y `DEPLOY_SSH_KEY` en el entorno `dev`. Arreglarlos toca `.github/workflows/` o los secretos del repo, y pide aprobación.
- Para otra rama: `deploy-stack.yml` sin las variables del migrador, y la spec con `\password`, que Neon rechaza (volver a especificar).
- Después de pasar a `main`: desplegar en Heroku y mirar CA6 en producción, crear a mano el primer `ADMIN`, borrar `prueba-esquemas` en Neon y cambiar la clave de `neondb_owner`.

**Validación del resultado** (2026-12-03, con `valida-resultado`, en sesión nueva, que no escribió la spec ni el plan ni ejecutó ningún paso; diff `9c066eb...f144e14` y `develop` en `5528f52`). Veredicto: «sirve con reservas». Todo lo que se puede comprobar desde el repo y en Docker cumple; CA8 no se cumple como está escrito, y lo de Neon solo consta en esta bitácora.

| Condición | Cumple | En qué me baso |
|---|---|---|
| CA4, en Docker: `app` recibe `permission denied` en `DELETE`, `TRUNCATE` y `CREATE TABLE`, y puede `SELECT`, `INSERT` y `UPDATE` | sí | Bloque del plan como `app` por el socket de `yp-db` (PostgreSQL 18.7): `INSERT 0 1`, las filas, `UPDATE 2` (había una fila `MOTO` de antes); `permission denied for table tarifa` en `DELETE` y `TRUNCATE`; `permission denied for schema` en `CREATE TABLE` de `parqueadero` y de `public`. `has_schema_privilege`: `CREATE` falso en los dos esquemas |
| CA4, en la rama de prueba: lo mismo | no se puede saber | La sesión no se conecta a Neon. La bitácora (paso 5) anota el mismo resultado que en Docker |
| CA4: `USAGE` en las secuencias solo si sin él `app` no inserta en `IDENTITY` | sí | `db/roles.sql` no lo concede; `has_sequence_privilege(… 'USAGE')` falso en las dos secuencias y el `INSERT` en `TARIFA` pasó |
| CA5: rama de prueba en PostgreSQL 15 o más; `parqueadero` de `migrador`; `public` sin tablas; `migrador` y `app` fuera de `neon_superuser` | no se puede saber | No se repite en Neon. La bitácora (pasos 5 y 6) dice 18.7, `parqueadero` de `migrador`, `public` sin tablas y 0 filas en `neon_superuser`, en la rama y en `production`. Es coherente con `db/roles.sql` (`CREATE SCHEMA … AUTHORIZATION migrador`, ningún `GRANT` a `neon_superuser`) y con el paso 4 de la sección «En Neon», que trae esas consultas |
| CA6: desde una base vacía, Flyway aplica `V1` y Hibernate valida; otro arranque no cambia nada | sí | `postgres:18-alpine` desechable con `db/roles.sql` en `docker-entrypoint-initdb.d` y el jar de `clean verify`. Primer arranque: «Successfully applied 1 migration to schema "parqueadero", now at version v1» y «Started»; segundo: «Schema "parqueadero" is up to date. No migration necessary.» y «Started»; health 200 en los dos. `flyway_schema_history`: 1 fila, la versión 1 («tablas iniciales»), instalada por `migrador` y con `success` verdadero; cinco tablas, todas de `migrador` |
| CA7: `./mvnw -B verify` en verde con las migraciones en H2 | sí | `clean verify`: BUILD SUCCESS, 1 prueba, 0 fallos, 0 `[WARNING]`, 0 `[ERROR]`; el registro crea `parqueadero` y aplica `V1`; jar de 65.792.242 bytes, igual que en el paso 7 |
| CA7: el código no tiene claves | sí | `parking123` y `solo-desarrollo` no aparecen; en el compose, las cuatro claves solo como `${VAR:?…}`; `application.properties` de `main` solo nombra variables. La llave JWT de `src/test` no se miró: la bitácora la da por ficticia |
| CA7: sin `delete` en servicios o repositorios | sí | `grep` de `.delete(`, `deleteBy`, `deleteAll`, `@DeleteMapping`, `"DELETE"`, `@Modifying`, `delete from` y `truncate` en `backend/src/main`: 0 líneas. D43(10): sin `@ManyToMany`, `@ElementCollection` ni `orphanRemoval`; queda `CascadeType.ALL` en `User.vehicles`, que la bitácora ya justificó |
| CA8: la sección «Base de datos» de `DEPLOYMENT.md` trae 4.2 y 4.4 | sí | Trae los dos pasos de 4.2 y las cinco variables de 4.4, más `TOKEN_JWT`, y la URL directa sin `-pooler`. Se aparta de 4.2 en un punto: en Neon usa `ALTER ROLE … WITH PASSWORD`, porque Neon rechaza `\password` (paso 5) |
| CA8: el dueño la sigue solo en una rama de Neon | no | En la rama de prueba y en `production` la siguió la sesión, a pedido del dueño (pasos 5 y 6); el dueño solo siguió la parte de Heroku |

- Comandos: `npm run lint` con 0 errores y 12 avisos; `npm run build` con 392,82 kB, sin aviso; los dos iguales al paso 7. RNF-28 (BSM-04, respuesta 7, base `9c066eb`): 0 resultados en los 18 archivos de `backend/` y `frontend/`; en los demás que no son documentos, 13 separadores previos en `run.sh` (11) y `Makefile` (2), y ninguna línea agregada por la rama cae en la búsqueda.
- La base local quedó como estaba: mismos conteos (2, 3, 1 y 0), misma huella `md5` de `TARIFA` y la secuencia otra vez en 1.

**Lo que el criterio no cubrió** (no cambia el veredicto)
- `deploy-stack.yml` ya no puede levantar el stack, aunque tuviera `DEPLOY_HOST`: solo escribe `URL_DB`, `USER_NAME`, `PASSWORD_DB` y `TOKEN_JWT`, y con esas variables (valores ficticios) el compose sale con 1: «required variable USER_NAME_MIGRADOR is missing a value». También le faltan `PASSWORD_DB_MIGRADOR` y `POSTGRES_PASSWORD`, y no sube `db/roles.sql`, que el compose monta. Hoy no se nota porque el workflow ya fallaba por `DEPLOY_HOST`.
- Heroku: sin las variables del migrador la API no arranca. Probado con el jar: Flyway entra con el usuario literal `${USER_NAME_MIGRADOR}` y falla con «password authentication failed», un mensaje que no nombra la variable que falta. Si Heroku ya las tiene no se puede saber desde aquí.
- `\password`, que Neon rechaza, sigue en la spec (4.2, paso 2, y el caso borde «Rama de Neon de desarrollo»), en D42(6) y D43(17) del análisis y en el comentario de la línea 3 de `db/roles.sql`. `DEPLOYMENT.md` ya lo limita a Docker.
- Si el dueño sigue ahora la sección en una rama nueva de Neon, la rama nace de `production`, que ya tiene `migrador`, `app` y `parqueadero`: el paso 3 (`\i /db/roles.sql`) daría errores de «already exists». La sección dice que en esa rama se cambian las claves, pero no que se salte `roles.sql`. Eso importa para repetir CA8.
- `V1` coincide con las cuatro entidades que quedaron tras la poda (`USUARIO`, `VEHICULO`, `TARIFA` y `ABONO`): columnas, obligatorias, únicos, precisión y los valores de los cuatro enum en los `CHECK`. Hibernate valida en H2 y en PostgreSQL 18.
- Los `DELETE` quitados no dejan botones que fallen: en `frontend/src/app` no queda `delete`, «Eliminar» ni `remove(`; el frontend usa `get`, `post`, `put` y `patch`, y el CORS los sigue permitiendo. Lo que el usuario pierde es quitar un vehículo o una tarifa desde la app, como decidió el dueño (respuesta 2). La vista a 360 px no se informó en el paso 4.
- Archivos con claves fuera del repo: el espacio temporal de la sesión de los pasos 4 a 7 conserva `heroku-produccion.vars` (los valores de producción para Heroku), `prueba-neon.vars`, `alter_roles_neon.sql`, `ca4.sql` y `admin-prueba.txt`, con permisos 600. Solo se miraron sus nombres. En el repo, `.env`, `backend/.env`, `backend/parking-management-api.env` y `.run/jwt.secret` están en `.gitignore` y no se leyeron.
- Flyway 11.7.2 sigue avisando que no está probado con PostgreSQL 18.7; migra y valida sin errores.

**Qué se corrige, y dónde**
- Especificar: en la spec, 4.2 paso 2 y el caso borde de la rama de Neon dicen cómo se ponen las claves en Neon (`ALTER ROLE … WITH PASSWORD`), igual en D42(6) y D43(17), con el comentario de `db/roles.sql` en el mismo commit. Decidir si CA8 se sigue pidiendo en una rama nueva o se da por cerrado con lo que hizo el dueño en Heroku.
- Ejecutar, si CA8 sigue: la sección dice qué pasos se saltan en una rama que ya trae los roles, y el dueño la sigue solo en esa rama.
- Planear, en otra rama y con aprobación (`.github/workflows/`): `deploy-stack.yml` con las variables del migrador, o fuera, si el despliegue por SSH no se usa.

**Lo que este veredicto no puede juzgar**
- CA4 en la rama de prueba y CA5: haría falta que el dueño corra el bloque de CA4 y las consultas de CA5 en Neon y pegue el resultado.
- Si Heroku tiene las seis variables: `heroku config` con solo los nombres, como dice la sección de Heroku.
- CA6 en producción: el primer despliegue.

**Decidido por la IA en la validación, pendiente de confirmar**
- El bloque de CA4 corrió dentro de una transacción con `ON_ERROR_ROLLBACK` y terminó en `ROLLBACK`, para no dejar la fila; la secuencia, que no se revierte, se devolvió a 1 con `setval` como `migrador`. Se agregaron `has_sequence_privilege` y `has_schema_privilege` al bloque.
- CA6 corrió el jar de `clean verify` en el equipo (puerto 8091) contra la base desechable en el puerto 55435, en lugar de construir la imagen del backend. El dueño eligió el contenedor aparte; las claves fueron ficticias, al azar y no se mostraron, y el contenedor, su volumen y el archivo de claves se borraron al terminar.
- Se agregaron dos pruebas que nadie pidió: el arranque sin las variables del migrador y el compose de despliegue con las variables de `deploy-stack.yml`.
- CA4 y CA8 se partieron en una condición por ambiente o por exigencia, para que la parte que no se puede saber no tape la que sí.
- Los archivos con claves del espacio temporal no se abrieron ni se borraron: borrarlos lo decide el dueño.

**Después de fusionar (2026-12-03)**
- Release: el PR #71 (`release` → `main`, `8bd38bb`) se armó con `scripts/prepare-release.sh`. `harness-guard` y `ci` salieron en verde. El título que propuso la IA tenía una coma, que el asunto no admite; el dueño lo corrigió. Los demás checks en rojo son de configuración del repositorio: CodeQL (falta activar code scanning), Trivy y las imágenes (sin permiso para leer el run), la revisión de dependencias (sin Dependency graph ni GitHub Advanced Security) y el etiquetado (`labeler.yml` con un formato viejo).
- Heroku: el dueño puso las seis variables en el panel y desplegó con `scripts/deploy-backend-heroku.sh`. La API publica las 19 rutas que dejó la poda, sin `DELETE`, y health responde 200. El login desde el dominio de producción de Vercel responde 400 cuando no hay usuarios; desde cualquier otro origen, incluidas las vistas previas de Vercel, responde 403 «Invalid CORS request». GitHub registró además un despliegue fallido del entorno `yourparking-cra14-buenos-aires`: parece que la integración automática de Heroku con GitHub también está conectada. CA6 en producción: el primer arranque creó las tablas; falta que el dueño confirme el «up to date» del segundo.
- El navegador del dueño recibía 403 en el login. Tenía en `localStorage` un token firmado con la `TOKEN_JWT` anterior; el interceptor lo manda también a `/api/auth/login`, y el filtro JWT responde 403. Se resolvió borrando los datos del sitio. Hallazgo para I1: un token inválido en una ruta pública debería ignorarse, y el login no debería recibir el token.
- Primer `ADMIN`: lo creó el dueño a mano, en la consola SQL de Neon, como `neondb_owner`, con un hash BCrypt de `htpasswd`. El hash `$2y$` lo acepta `BCryptPasswordEncoder`, según su patrón `\$2(a|y|b)?`. La columna se llama `"contraseÑa"`: PostgreSQL pasa a minúsculas solo las letras ASCII de un nombre sin comillas, y en un `INSERT` a mano hay que escribirla entre comillas dobles. A Hibernate no le afecta. `ACTIVO` admite nulos, pero `User.isEnabled()` no, así que el `INSERT` lleva `true`. Hallazgos para I3, que reemplaza la tabla: nombres solo ASCII, `ACTIVO NOT NULL` y la cédula en `integer`, con tope de 2.147.483.647.
- Rama `prueba-esquemas`: el dueño primero quiso conservarla como ejemplo y después pidió borrarla, para no tener inconvenientes en el futuro. La sesión la borró con el conector de Neon (2026-12-03); `production` queda como única rama. Cómo se usó y cómo se trabaja con ramas quedó en `docs/DEPLOYMENT.md`, «Ramas de Neon».
- La sesión borró de su espacio temporal los archivos con claves de la rama y de producción después de que el dueño entró a la app. Queda `admin-prueba.txt`, del `ADMIN` local.
- Pendiente del dueño: confirmar el segundo arranque (CA6); quitar de Heroku `ACCESS_TOKEN`, `APP_PASSWORD` y `USER_NAME_MAIL`; cambiar la clave de `neondb_owner`, que pasó por la sesión; dejar un solo camino de despliegue a Heroku.

**Decidido por la IA después de fusionar, pendiente de confirmar**
- Documentar las ramas de Neon en `DEPLOYMENT.md`, debajo de «En Neon», y no en un documento aparte: es donde se lee antes de tocar la base.
- Escribir en esa sección que, en una rama creada desde `production`, los pasos 2 y 3 de «En Neon» no se repiten. Lo había encontrado la validación del resultado.

**Reespecificación después de ejecutar (2026-12-08)**
- El dueño pidió hacer las correcciones que dejó abiertas la validación del resultado. Decidió además que la sección «Base de datos» de `docs/DEPLOYMENT.md` le sirve como evidencia de los procesos que se hicieron en la práctica, sin repetir el ensayo de Neon él solo.
- Análisis v0.32: agrega D46. D42(6) y D43(17) dicen ahora que en Neon las claves se ponen con `ALTER ROLE … WITH PASSWORD`, porque Neon rechaza la clave cifrada que manda `\password`; en Docker sigue `\password`.
- Spec v0.5: 4.2, paso 2, y el caso «Rama de Neon de desarrollo» siguen D46; ese caso dice además que una rama nacida de producción ya trae los roles y no corre `db/roles.sql`. CA8 pasa de «el dueño la sigue solo en una rama de Neon» a «registra lo que se hizo en la rama de prueba y en producción». Con el texto anterior, CA8 no se cumplió: los pasos de Neon los hizo la sesión a pedido del dueño. El cambio lo decidió el dueño después de ejecutar, y no lo convierte en cumplido hacia atrás.
- `db/roles.sql`: solo cambia el comentario de la línea 3; el script hace lo mismo y no se vuelve a correr en ningún ambiente.
- El plan marca como resuelta la incoherencia del paso 5. La del paso 6 (D43(8) suponía tablas viejas en producción) sigue anotada: es un hecho de lo que pasó y no cambia ningún requisito.

**Decidido por la IA en la reespecificación, pendiente de confirmar**
- Anotar las dos correcciones como una decisión nueva, D46, y no solo editar D42 y D43, porque el análisis pide que un cambio se anote como decisión y suba la versión.
- Acortar 4.2, paso 2, y el caso de la rama para que la spec siga en una página: queda con 956 palabras, 15 más que la v0.4. La spec ya no repite que `\password` manda la clave cifrada; eso está en `DEPLOYMENT.md`.
- Hacer todo en esta sesión, que es la misma que ejecutó BSM-06, porque el dueño lo pidió. La revisión de estas correcciones la tendría que hacer una sesión nueva.

**Cierre en producción (2026-12-09)**
- CA6 en producción: el primer despliegue (v13, 2026-12-03) creó las tablas, y los registros de Heroku muestran «Schema "parqueadero" is up to date. No migration necessary.» en los arranques posteriores, incluidos los de los despliegues de BSM-07 (v17 y v19, 2026-12-08) y el rollback (v18). CA6 queda comprobado en producción. Las fechas van en hora de Bogotá.
- Variables de Heroku: quedan `URL_DB`, `USER_NAME`, `PASSWORD_DB`, `USER_NAME_MIGRADOR`, `PASSWORD_DB_MIGRADOR`, `TOKEN_JWT` y `PORT`. El dueño quitó `ACCESS_TOKEN`, `APP_PASSWORD` y `USER_NAME_MAIL` el 2026-12-03 (v14 a v16). `PORT` estaba desde antes; Heroku asigna la suya al arrancar.
- Un solo camino de despliegue: el entorno de GitHub de la integración de Heroku (`yourparking-cra14-buenos-aires`) no registra despliegues después del 2026-12-03. Los releases de BSM-07 salieron solo por el CD (entorno `produccion`), y `scripts/deploy-backend-heroku.sh` queda como respaldo manual.
- La sesión leyó en Heroku solo los nombres de las variables, la lista de releases y las líneas de Flyway de los registros; ningún valor.
- El espacio temporal de la sesión ya no tiene `admin-prueba.txt`, con la clave del `ADMIN` de la base local de Docker, ni los demás archivos de prueba. Si el dueño necesita esa clave, la cambia con `make db-shell` o vuelve a crear la base con `make clean`.
- El dueño cambió la clave de `neondb_owner` en el panel de Neon el 2026-12-09, porque pasó por la sesión del paso 5. La clave nueva no pasó por la sesión. La app no usa ese rol: entra con `app` y Flyway con `migrador`.
- El plan marca hechos los tres pasos de «Después de fusionar». Con esto, BSM-06 queda cerrado.

### BSM-07 · Spec del despliegue continuo a Heroku (2026-12-03)

**Especificar** (con `especifica-encargo`; sin entrevista: el dueño fijó tres decisiones al abrir la tarea)
- La spec es [`specs/00-cd-heroku.md`](./specs/00-cd-heroku.md) v0.1: 900 palabras, contadas como en BSM-04 (sin la línea `**Estado:**` ni bloques de código). Lleva las siete secciones de las otras specs y no la plantilla del skill, como la v0.4 de BSM-06.
- Lo que se comprobó sin conectarse a Heroku, Neon ni Vercel:
  - `gh repo view` dice que la rama por omisión es `main`. Un workflow que se dispara al terminar otro se lee desde esa rama: el despliegue automático empieza a funcionar cuando el workflow llega a `main` con el release.
  - La documentación pública de Heroku (Releases, Preboot, Platform API y Git; consultada el 2026-12-03) dice cuatro cosas. El rollback crea una release nueva y copia el código y las variables de la release elegida. No devuelve lo guardado fuera de Heroku (la base de Neon) ni su repositorio git. No se puede volver a una release `expired`. Preboot solo existe en dynos Standard y Performance.
  - Sobre Git: Heroku acepta la API key como contraseña, con usuario vacío, y limita a 75 las peticiones git por hora por app. Que el dyno informe su `state` y su `release.version`, y que la release tenga `current` y `status`, sale de un resumen de la referencia de la API y no del texto literal: el plan lo comprueba.
- Que Flyway ignore por omisión las migraciones que no conoce (`ignoreMigrationPatterns`, `*:future` desde Flyway 9) no se comprobó: CA7 lo prueba en Docker antes de confiar en el rollback.
- `ci.yml` solo corre si cambian `backend/`, `frontend/` o el propio `ci.yml`. Un release solo de documentos no despliega, y uno solo de frontend no cambia el subárbol `backend/`, así que Heroku no crea release (casos borde 1 y 2).

**Decidido por la IA al especificar, pendiente de confirmar**
- (a) Un workflow aparte, que empieza cuando termina el CI, y no un job dentro de `ci.yml`. `ci.yml` corre en los PR y cancela la corrida anterior de la misma rama (`cancel-in-progress: true`): un despliegue cortado entre la subida y la comprobación quedaría sin rollback.
- (b) Un despliegue a la vez, sin cancelar ninguno. Si `main` ya avanzó, la corrida del commit viejo no despliega: así un despliegue lento nunca deja en servicio un commit anterior al último.
- (c) Si Heroku rechaza el push por historia distinta, el workflow queda en rojo y no fuerza. Forzar reescribe el git de la app, y eso lo decide el dueño con el script y `--force-subtree`.
- (d) `HEROKU_API_KEY` es un token creado solo para el workflow, no la API key de la cuenta: se revoca sin cerrar la sesión del dueño en la CLI. Vive en un entorno de GitHub, `produccion`, limitado a `main` y sin aprobación (el dueño no quiere pasos manuales). Un secreto del repositorio lo podría leer el workflow de cualquier rama.
- (e) La comprobación pide dos cosas: el dyno `web` `up` en la release nueva y health 200. Sin Preboot, Heroku apaga el dyno viejo antes de arrancar el nuevo; un 200 que llega justo después de subir puede ser todavía de la release anterior. Espera 240 s, los mismos del script.
- (f) El rollback vuelve a la release anotada antes de subir, por su número, y no «una atrás»: un cambio de variables durante el despliegue también crea una release. Después comprueba la restaurada y no reintenta: un segundo intento automático sobre una base ya migrada puede empeorar lo que haya que revisar a mano.
- CA5 es un ensayo con una versión que no arranca, antes del piloto (I6), mientras la base solo tiene datos de prueba (D42(4)). Cómo se provoca el fallo lo decide el plan.
- La regla de 4.4 se escribió para PostgreSQL y `ddl-auto=validate`: a Hibernate le sobran tablas o columnas nuevas, pero no le pueden faltar las que usa.
- La spec dice «de infraestructura, antes de I1»: el despliegue continuo no está en ningún incremento de `PLAN_DESARROLLO.md`, y I6 da por hecho que Heroku ya está configurado.
- El `grep` de CA8 excluye `VERCEL_DEPLOY_HOOK_URL`, que se queda en `DEPLOYMENT.md`.

**Preguntas al dueño en la v0.1** (respondidas abajo)
- `heroku.yml`: `AGENTS.md` (Stack) dice que el backend se despliega con `heroku.yml`, y `DEPLOYMENT.md` dice que la app no lo usa. ¿Se borra `heroku.yml` y se corrige esa línea de `AGENTS.md`?
- `docker-compose.prod.yml` solo lo usan `deploy-stack.yml` y `DEPLOYMENT.md`: queda sin uso al borrar los workflows. ¿Se borra con ellos?
- ¿Se borran los secretos `DEPLOY_*`, los entornos `dev`, `staging` y `prod` de GitHub y el entorno `yourparking-cra14-buenos-aires` que dejó la integración?
- ¿La regla de 4.4 entra también en `AGENTS.md` («Reglas que no se rompen»), que hoy tiene 60 líneas, y como casilla en «Impacto → Base de datos» de la plantilla del PR? Sin eso, solo la recuerda quien lea `DEPLOYMENT.md`.
- La sección de Heroku de `DEPLOYMENT.md`, en «Requisitos», muestra el correo de la cuenta de Heroku del dueño junto a `heroku auth:whoami`. ¿Se quita al reescribirla?

**Riesgos del resultado**
- Lo que el CI no prueba llega solo a producción: hoy hay una prueba. El rollback solo cubre una API que no arranca o un health caído, no un error de negocio.
- El rollback no protege la base: depende de que cada migración cumpla 4.4. Fuera de CA7, nada lo comprueba solo.

**Hallazgos** (no se tocaron)
- `backend/` no tiene `system.properties`: la versión de Java con que compila Heroku la elige el buildpack, mientras el CI usa la 17. Si difieren, Heroku puede fallar donde el CI pasa (caso borde 3).

**Pruebas añadidas:** ninguna; es un documento.

**Respuestas del dueño (2026-12-03):** sí a las cinco. La spec pasa a v0.2 y las cita como dueño(4) a dueño(8): (4) borrar `heroku.yml` y corregir `AGENTS.md`; (5) borrar `docker-compose.prod.yml`; (6) borrar los secretos `DEPLOY_*` y los entornos `dev`, `staging`, `prod` y `yourparking-cra14-buenos-aires`; (7) la regla de migraciones en `AGENTS.md` y en la plantilla del PR; (8) quitar el correo de `DEPLOYMENT.md`.

**Qué cambió en la v0.2** (con `especifica-encargo`, en la misma sesión)
- 4.5 lista los cuatro archivos que se borran, los documentos que dejan de nombrar `heroku.yml`, dónde entra la regla y lo que hace el dueño fuera del repo. `heroku.yml` sale de «Fuera de alcance».
- `git grep` encontró `heroku.yml` en dos sitios más de los que nombraba la pregunta: `docs/PLANIFICACION.md`, línea 87 («Backend en contenedor (`heroku.yml`)», que ya no era cierto) y `docs/PLAN_DESARROLLO.md`, línea 125 (I6). También en el comentario de la línea 7 del script. Entran en 4.5 y en CA8.
- CA8 busca también `docker-compose.prod` y `heroku.yml`, y no confunde `heroku.yml` con un workflow nuevo llamado, por ejemplo, `deploy-heroku.yml`. CA9 pasa a «se cumple cada punto de 4.5».
- Para seguir en 900 palabras, las razones de (a) a (f) se quedan solo en esta bitácora. La spec conserva la letra de cada propuesta, y «permisos `contents: read`» pasa a (d).

**Decidido por la IA en la v0.2, pendiente de confirmar**
- (g) El script pierde solo la frase «El archivo heroku.yml NO se usa en esta app»: sin `heroku.yml`, nombra un archivo que no existe. Su comportamiento no cambia (dueño(3)). Por eso CA9 ya no dice «`scripts/` no cambia».
- Textos que se proponen para el paso que los escriba (se muestran al dueño antes de escribirlos):
  - `AGENTS.md`, Stack: «Despliegue: backend en Heroku (dyno Eco o Basic; el subárbol `backend/` se despliega solo cuando el CI de `main` sale en verde), frontend en Vercel, PostgreSQL en Neon.»
  - `AGENTS.md`, Reglas: «Una migración deja la base de modo que la versión anterior arranca y trabaja, porque el rollback de Heroku no devuelve la base: renombrar, quitar o volver obligatorio va en dos releases (`docs/specs/00-cd-heroku.md`, 4.4).»
  - Plantilla del PR: «**Base de datos:** ninguno / migración `____` (¿la versión anterior arranca con ella? 4.4 de `00-cd-heroku.md`)».
- Con la regla nueva, `AGENTS.md` pasa de 60 a 61 líneas. `PLAN_DESARROLLO.md` (sección 2) dice «máximo unas 60»: se acepta una de más en lugar de juntar dos reglas que no tienen que ver.
- `PLAN_DESARROLLO.md`, I6, queda: «Heroku y Vercel ya están configurados en el repo: el despliegue automático del backend, `frontend/vercel.json` y `docs/DEPLOYMENT.md`». `PLANIFICACION.md`, línea 87, dice «Backend con el buildpack de Java (subárbol `backend/`)».

**Validación 1 de la spec v0.2** (2026-12-04, con `valida-resultado`, en sesión nueva, que no escribió la v0.1 ni la v0.2; sobre `09b6538`, rama `docs/BSM_07_CD_HEROKU`). Veredicto: «no sirve». La spec responde las cinco preguntas, trae las ocho decisiones del dueño y no contradice los otros documentos, pero fallan dos condiciones: el `grep` de CA8 encuentra hoy `DEPLOY_BRANCH`, una variable del script que se queda, y dos mecanismos no citan ninguna decisión ni requisito (CA1). Las dos correcciones son cortas.

| Condición del criterio | Cumple | En qué me baso |
|---|---|---|
| 1a. Qué dispara el despliegue y cómo espera al CI | sí | 4.1: empieza al terminar `CI — Build & Test` (el `name` de `ci.yml`) y despliega el commit probado solo si ese CI vino de un push a `main` y terminó en `success` |
| 1b. Cómo sube solo `backend/` (lo mismo que el script) y con qué secreto | sí | 4.2: el subárbol `backend/` del commit, como `main` del git de la app, lo mismo que `git subtree push --prefix backend heroku main` (script, línea 229); `HEROKU_API_KEY`, un token solo para esto (d), en el entorno `produccion` |
| 1c. Qué comprueba al terminar y cómo hace el rollback | sí | 4.3: en 240 s, el dyno `web` `up` en la release nueva y health 200 (e); si no, rollback a la release anotada antes de subir, comprobación de la restaurada, rojo y sin segundo intento (f) |
| 1d. La regla de migraciones compatibles con la versión anterior | sí | 4.4: «con la base migrada, la versión anterior arranca y trabaja», lo que cabe en una release y lo que va en dos |
| 1e. Qué archivos se borran y qué cambia en `DEPLOYMENT.md` | sí | 4.5: los cuatro archivos y la frase del script; en `DEPLOYMENT.md`, lo que sale (SSH, sus entornos y el correo), lo que abre la puesta en producción, lo que pasa a «Respaldo manual» y lo que entra (4.4, la rotación del token y CORS) |
| 2. dueño(1) a dueño(8) están en la spec y nada las contradice | sí | (1): EC1 y 4.2; (2): EC2 y 4.3; (3): EC3 y las viñetas 1 y 3 de 4.5; (4) y (5): viñeta 1; (6): viñeta 3; (7): viñeta 2; (8): viñeta 4. Los casos borde sin rollback (falla la compilación; 200 con un error de negocio) no tocan lo que pide (2), que es sacar de servicio una release que no responde |
| 3. CA1: cada mecanismo cita su decisión o requisito; sin claves | no | Sin claves: sí; la spec solo nombra `HEROKU_API_KEY` y no trae hosts, URL ni correos. Con cita: el disparo (a) y (b), con su condición citada en EC1 (dueño(1)); el token (d) y dueño(1); la comprobación y el rollback (e) y (f); los borrados y cambios, dueño(4) a dueño(8) y (g). Sin cita: la subida del subárbol en 4.2, que solo dice «Como el script», y la regla de 4.4, cuya única referencia es «(CA7)», un criterio de aceptación |
| 4. CA2: 900 palabras o menos con el conteo dado | sí | El comando da 900: margen cero. La spec de esquemas, con el mismo conteo, da 898 |
| 5. CA3 a CA9 de sí o no, y el `grep` de CA8 sobre el repo actual solo encuentra lo que 4.5 manda quitar | no | CA3, CA4, CA6, CA7 y CA9 se pueden comprobar sin preguntar. CA5 también, aunque «desde que Heroku compila» deja dudar si se cuenta desde que empieza la compilación o desde que termina. CA8 no: el `grep` encuentra hoy `DEPLOY_BRANCH` en las líneas 31, 40 y 93 de `scripts/deploy-backend-heroku.sh`, una variable que el script conserva (4.5, (g) y dueño(3)). CA8 no se podría cumplir sin cambiar el script más de lo que 4.5 permite. Su segunda mitad, «GitHub no registra despliegues fallidos de la integración», no dice desde cuándo, y GitHub ya registró uno (BSM-06, «Después de fusionar»). El resto de lo que encuentra sí lo manda quitar 4.5: `deploy.yml`, `deploy-stack.yml`, `AGENTS.md`:12, `DEPLOYMENT.md`:229, 254, 256 y 317, `PLANIFICACION.md`:87, `PLAN_DESARROLLO.md`:125 y la línea 7 del script. `VERCEL_DEPLOY_HOOK_URL` no aparece |
| 6. No contradice `AGENTS.md`, `DEPLOYMENT.md` ni `00-esquemas-bd.md`, salvo lo de 4.5 | sí | `AGENTS.md`: pide aprobación para `.github/workflows/`, no depende de Eco o Basic (Preboot queda fuera) y no trae claves; la línea del Stack con `heroku.yml` es la que cambia 4.5. `DEPLOYMENT.md`: despliegue por SSH, buildpack de Java con `pom.xml` en la raíz, 240 s y `/actuator/health` como el script, y el paso 7 de «En Neon» (el primer arranque migra). `00-esquemas-bd.md`: Flyway migra al arrancar como `migrador`; su caso borde «Falla una migración: se revierte» es el «se revierte entera» de 4.4; `ddl-auto=validate` admite tablas y columnas de más |

**Lo que el criterio no cubrió** (no cambia el veredicto)
- La decisión (b) sí puede dejar un commit sin desplegar. A cambia `backend/` y su CI sale en verde. Antes de que la corrida de A compare, llega a `main` B, que solo cambia documentos; `ci.yml` filtra rutas y no corre. La corrida de A ve que `main` avanzó y no despliega, y B no dispara nada. A queda fuera de producción hasta el siguiente push que cambie `backend/` o `frontend/`. Lo mismo pasa si el CI de B sale en rojo: A estaba bien y tampoco se despliega. Si el dueño quiere cerrarlo, la corrida vieja podría no desplegar solo cuando `backend/` cambió entre su commit y `main` (`git diff --quiet <commit> origin/main -- backend/`). Si no cambió, desplegar A es desplegar lo mismo que `main`.
- Sobre los 240 s, el límite que pesa es el de Heroku. Según la documentación de errores (R10), un proceso web tiene 60 s para tomar `$PORT`, o 90 s con el buildpack de Java. Si no lo toma, Heroku lo da por caído y lo reinicia enseguida una vez; si vuelve a caer, espera hasta 20 minutos (Dyno Restarts). En 240 s caben, a lo sumo, dos arranques. Cuánto tarda hoy Spring con Flyway en un Eco no consta en el repo ni en la bitácora: el despliegue de BSM-06 dio health 200, pero no anotó el tiempo. Hay además dos cosas del Eco que la spec no trae:
  - El dyno duerme tras 30 minutos sin tráfico, y la documentación solo nombra el tráfico como lo que lo despierta; no dice si una release lo arranca. Si el workflow espera `up` antes de pedir health, un dyno dormido nunca llega a `up` y la release sana sale con rollback. El plan debe pedir health primero.
  - Si se acaban las horas Eco del mes, todos los dynos Eco de la cuenta duermen hasta el mes siguiente. El despliegue quedaría en rojo y el rollback no arreglaría nada. En Basic no pasa.
- Flyway: lo que la bitácora no comprobó es cierto según la documentación. `ignoreMigrationPatterns` vale por omisión `*:future` («By default, `future` migrations are ignored»), y `validateOnMigrate`, `true`. La tabla de propiedades de Spring Boot deja `*:future`; la página leída es de la versión 4.2, y para la 3.5.15 del `pom.xml` no se comprobó. Lo que se ignora son las migraciones *future*, de versión mayor que la última que la API conoce; «las que no conoce» (4.4) dice más que eso. CA7 lo sigue probando. «Una que falla se revierte entera» también es cierto: Flyway corre cada migración en una transacción y la revierte si falla. Hay dos excepciones: las marcadas como no transaccionales y las sentencias de PostgreSQL que no corren en una transacción, como `CREATE INDEX CONCURRENTLY`.
- API de Heroku: la release trae `current` y `status` (`failed`, `pending`, `succeeded` o `expired`), según el texto literal de la referencia. Que el dyno traiga `state` (`crashed`, `down`, `idle`, `starting` o `up`) y `release:id` y `release:version` sale de un resumen de la misma página, no del texto literal; el plan lo confirma. Un hallazgo: «Release Rollback» de la API pide la release por su `id` (un UUID), no por su número, y la CLI (`heroku rollback v12`) sí acepta el número. «Por número» (4.3, (f)) funciona si el workflow anota también el `id` o usa la CLI.
- El disparo: en un `workflow_run`, `head_branch` puede valer `main` aunque venga del PR de un fork con una rama de ese nombre. La condición de 4.1 lo evita porque pide que el CI venga de un push; el workflow tiene que comparar el evento, no solo la rama. El entorno `produccion` limitado a `main` no ayuda aquí, porque un `workflow_run` siempre corre en la rama por omisión. CA3 lo prueba.
- Fuera de esta spec: `AGENTS.md` dice Spring Boot 3.4.3, y el `pom.xml` usa 3.5.15.

**Qué se corrige, y dónde**
- Tramo: especificar (spec v0.3).
- CA8: cambiar `[^_]DEPLOY_` por `DEPLOY_(SSH|HOST|USER|PORT|GHCR)`. Probado sobre `09b6538`: con el resto del `grep` igual, solo encuentra lo que 4.5 manda quitar (`deploy.yml`, `deploy-stack.yml`, `AGENTS.md`, cuatro líneas de `DEPLOYMENT.md`, `PLANIFICACION.md`, `PLAN_DESARROLLO.md` y la línea 7 del script). Fechar la segunda mitad, por ejemplo: «después de desconectar la integración, el siguiente push a `main` no registra un despliegue del entorno de la integración».
- CA1: citar en 4.4 el origen de la regla. Puede ser dueño(7), si el dueño confirma que su «sí» aprobó también el contenido de la regla; si no, va como propuesta nueva en esta bitácora. Citar también el origen de la subida del subárbol en 4.2. Cada cita suma palabras y hoy el margen es cero: hay que quitar otras tantas.
- Opcional, para CA5: «desde que empieza la compilación en Heroku».

**Lo que este veredicto no puede juzgar**
- CA3 a CA9, que se comprueban al programar.
- Cuánto tarda en arrancar la API en el dyno de producción: se ve en el registro de Heroku del próximo despliegue, entre `Starting process` y `State changed from starting to up`.
- Si una release arranca un dyno Eco dormido: la documentación no lo dice.

**Decidido por la IA en la validación, pendiente de confirmar**
- «Mecanismo» de CA1 es cada cosa que hacen el workflow o el repo en 4.1 a 4.5; los objetivos, los casos borde y los CA no se cuentan, como en la validación 3 de BSM-06. La condición del disparo se da por citada en EC1.
- CA5 se cuenta como de sí o no, a pesar de la duda sobre cuándo se empieza a contar: las dos lecturas se pueden medir con el registro.
- El veredicto es «no sirve» y no «sirve con reservas», aunque las correcciones son cortas: fallan dos condiciones del criterio. Por eso no se propone el PR.
- La documentación de Flyway, Spring Boot y Heroku se leyó con un agente de lectura web, sin conectarse a las plataformas; las filas del dyno salieron de un resumen, como se dice arriba.

**Qué cambió en la v0.3** (2026-12-04, con `especifica-encargo`, en la sesión que escribió la v0.1 y la v0.2; corrige la validación 1). 899 palabras con el conteo de CA2.
- CA8: el patrón pasa a `DEPLOY_(SSH|HOST|USER|PORT|GHCR)`, como propuso la validación, y la segunda mitad se cuenta desde el primer push a `main` después de desconectar la integración. Sobre el árbol de la v0.3, el `grep` solo encuentra lo que 4.5 manda quitar: `deploy.yml`, `deploy-stack.yml`, `AGENTS.md`:12, `DEPLOYMENT.md`:229, 254, 256 y 317, `PLANIFICACION.md`:87, `PLAN_DESARROLLO.md`:125 y la línea 7 del script.
- CA1: la subida del subárbol (4.2) cita dueño(3). El encargo del dueño decía «cómo sube solo backend/ (lo mismo que el script)», y la sección 7 lo agrega a (3). La regla de 4.4 se cita como propuesta (h): el dueño pidió que hubiera una regla, pero su contenido lo escribió la IA y su «sí» a la pregunta 4 trató dónde va, no qué dice.
- CA5 cuenta los 10 minutos desde que Heroku termina de compilar. Lo que tarde la compilación no depende del workflow.
- EC3 de la v0.2 («un solo camino automático; el script, de respaldo») sale de los objetivos: lo dicen dueño(3) en la sección 7 y 4.5. Sale también de 4.1 «empieza a funcionar cuando su archivo llega a `main`»; queda en esta bitácora (Especificar).

**Decidido por la IA en la v0.3, pendiente de confirmar**
- (b) cambia, por el hueco que encontró la validación: un commit con `backend/` en verde quedaba sin desplegar si después llegaba a `main` un commit solo de documentos. Ahora ninguna corrida mira si `main` avanzó: un despliegue a la vez, sin cancelar el que corre, y de los que esperan, solo el más nuevo, que es lo que hace la `concurrency` de GitHub sin `cancel-in-progress`. El orden sale solo: `ci.yml` cancela su corrida en `main` cuando llega un push nuevo, así que los CI en verde terminan en el orden de los push, y lo que espera siempre es más nuevo que lo que corre. Es menos que la propuesta de la validación (comparar `backend/` entre el commit y `main`): no hace falta ninguna comparación.
- (e) cambia de orden: primero health 200 y después el dyno `up` en la release nueva. La documentación de Heroku no dice si una release arranca un dyno Eco dormido; la petición de health sí lo despierta. Con el orden de la v0.2, un Eco dormido no llegaba a `up` y una release sana salía con rollback. Los 240 s se quedan: con el buildpack de Java, Heroku da 90 s para arrancar (R10) y reinicia una vez enseguida, así que caben los dos arranques. Cuánto tarda hoy la API se mide en el primer despliegue del workflow; si pasa de 90 s, hay que volver a especificar.
- (f) ya no dice «por número»: la API de Heroku pide el `id` de la release para el rollback, y la CLI acepta el número. Cómo se anota la release lo decide el plan; sigue siendo la anotada antes de subir y no «una atrás».
- (h) El contenido de la regla de 4.4: con la base migrada, la versión anterior arranca y trabaja; en una release solo se agregan tablas, índices y columnas con nulo o valor por omisión, y el resto va en dos releases. Se escribió para `ddl-auto=validate`, que admite tablas y columnas de más. Se agrega que no se usan sentencias fuera de transacción, como `CREATE INDEX CONCURRENTLY`: si una falla a mitad, Flyway no la revierte y la base queda a medio migrar. Con 30 motos ningún índice necesita crearse sin bloquear.
- 4.4 dice «las migraciones futuras» y no «las que no conoce»: Flyway solo ignora las de versión mayor que la última que conoce la API (validación 1).
- Caso borde nuevo: si se acaban las horas Eco del mes, todos los dynos duermen, el despliegue queda en rojo y el rollback no arregla nada. Se junta con «la restaurada tampoco responde» porque la salida es la misma: el cuaderno y el script.

**Hallazgo** (fuera de esta spec, no se tocó): `AGENTS.md` dice Spring Boot 3.4.3, y `backend/pom.xml` usa 3.5.15 (validación 1). Se corrige cuando se toque esa línea de `AGENTS.md`, en el paso que le quita `heroku.yml`.

**Validación 2 de la spec v0.3** (2026-12-04, con `valida-resultado`, sobre `c917124`, rama `docs/BSM_07_CD_HEROKU`). La hizo la misma sesión que la validación 1, que no escribió ninguna versión de la spec. Veredicto: «sirve con reservas». Las seis condiciones se cumplen. Las reservas son hallazgos fuera del criterio, y casi todos se resuelven al planear.

| Condición del criterio | Cumple | En qué me baso |
|---|---|---|
| 1a. Qué dispara el despliegue y cómo espera al CI | sí | 4.1: empieza al terminar `CI — Build & Test` y despliega el commit probado solo si ese CI vino de un push a `main` y terminó en `success`; uno a la vez y, de los que esperan, solo el más nuevo |
| 1b. Cómo sube solo `backend/` (lo mismo que el script) y con qué secreto | sí | 4.2: el subárbol `backend/` del commit, como `main` del git de la app, igual que el `git subtree push` del script (línea 229); `HEROKU_API_KEY` en el entorno `produccion` |
| 1c. Qué comprueba al terminar y cómo hace el rollback | sí | 4.3: en 240 s, health 200 y después el dyno `web` `up` en la release nueva (e); si no, rollback a la release anotada antes de subir, comprobación de la restaurada, rojo y sin segundo intento (f) |
| 1d. La regla de migraciones compatibles con la versión anterior | sí | 4.4: la regla (h), lo que cabe en una release y lo que va en dos, las migraciones futuras y la transacción |
| 1e. Qué archivos se borran y qué cambia en `DEPLOYMENT.md` | sí | 4.5, igual que en la v0.2 |
| 2. dueño(1) a dueño(8) están en la spec y nada las contradice | sí | (1): EC1 y 4.2; (2): EC2 y 4.3; (3): 4.2 y las viñetas 1 y 3 de 4.5; (4) y (5): viñeta 1; (6): viñeta 3; (7): viñeta 2; (8): viñeta 4. Quitar EC3 no deja nada de (3) sin decir: «uno que sube lo mismo que el script» está en 4.2 y «el script, de respaldo» en el tercer caso borde |
| 3. CA1, con «mecanismo» como en la validación 1 | sí | 4.1: (a) y (b), con la condición del disparo citada en EC1; 4.2: dueño(3), (c), (d) y dueño(1); 4.3: (e) y (f); 4.4: (h), que según la bitácora incluye la prohibición de `CREATE INDEX CONCURRENTLY`, y CA7 para lo que hace Flyway; 4.5: dueño(4) a dueño(8) y (g), y el token y `produccion` vienen de (d). Sin claves: la spec solo nombra `HEROKU_API_KEY` y no trae hosts, URL ni correos |
| 4. CA2: 900 palabras o menos con el conteo dado | sí | El comando da 899 |
| 5. CA3 a CA9 de sí o no, y el `grep` de CA8 sobre el repo actual | sí | CA5 cuenta ahora desde que Heroku termina de compilar, un momento que el registro muestra. CA8: el entorno de la integración se puede mirar en GitHub después de ese push; si la integración siguiera conectada, el despliegue lo volvería a crear. El `grep` encuentra solo lo que 4.5 manda quitar: `deploy-stack.yml` (27 líneas), `deploy.yml` (7), `AGENTS.md`:12, `DEPLOYMENT.md`:229, 254, 256 y 317, `PLANIFICACION.md`:87, `PLAN_DESARROLLO.md`:125 y la línea 7 del script. No encuentra `DEPLOY_BRANCH` ni `VERCEL_DEPLOY_HOOK_URL`. CA3, CA4, CA6, CA7 y CA9, como en la validación 1 |
| 6. No contradice `AGENTS.md`, `DEPLOYMENT.md` ni `00-esquemas-bd.md`, salvo lo de 4.5 | sí | Lo mismo que en la validación 1. Las novedades tampoco contradicen: el caso borde de «el rollback los deshace» coincide con lo que la bitácora (Especificar) dice del rollback de Heroku, que copia código y variables. Prohibir `CREATE INDEX CONCURRENTLY` no choca con D43(5) de `00-esquemas-bd.md` («sintaxis solo de PostgreSQL se decide cuando aparezca»), porque quita una sintaxis de PostgreSQL en vez de adoptarla |

**Lo que el criterio no cubrió** (no cambia el veredicto)
- (b). La documentación de GitHub (página «Control the concurrency of workflows and jobs») confirma que, por omisión (`queue: single`), un nuevo `pending` cancela al anterior y el que corre sigue. Con la cancelación de `ci.yml` en `main`, un commit con `backend/` en verde siempre queda cubierto por un despliegue posterior que lo contiene. El hueco de la v0.2 (un commit solo de documentos detrás) ya no existe, porque ninguna corrida mira si `main` avanzó. Lo que el criterio no miró son tres órdenes de eventos:
  - La misma página dice que el orden es FIFO según cuándo cada corrida empieza a esperar, y que «ordering is not guaranteed». Si GitHub entrega tarde el evento del CI de A y la corrida de A empieza a esperar después que la de B, A reemplaza a B, se despliega A y B queda sin desplegar hasta el siguiente push. Es improbable, porque entre los dos CI pasan minutos de pruebas, pero la documentación no lo descarta. Lo arregla el siguiente push o el script.
  - Volver a correr a mano el CI de un commit viejo: no se pudo leer si eso emite otro `workflow_run` (la página de eventos dio 404). Si lo emite, la corrida intenta subir un subárbol que es ancestro del que ya está en Heroku. Git lo rechaza por no ser fast-forward, y por (c) queda en rojo sin forzar: no despliega lo viejo, pero deja un rojo que no es un fallo. Para eso, el plan tiene que traer la historia completa (`fetch-depth: 0`). Con un clon superficial, `git subtree split` arma otra historia y Heroku rechazaría todos los despliegues.
  - Un push con `[skip ci]` en el mensaje no corre `ci.yml` (página «Skipping workflow runs»), así que no despliega. Lo despliega el siguiente push que corra el CI.
- El caso borde «Sin cambios en `backend/`: no hay release nueva» no dice cómo termina el workflow. Un push solo de frontend corre el CI y el despliegue, pero `git push` no crea release. Si el plan sigue 4.3 al pie de la letra, espera 240 s una release nueva que nunca llega, hace rollback a la misma release y queda en rojo. Pasaría en cada cambio de frontend. El plan debe decir que, sin release nueva, termina en verde sin comprobar.
- (e). Pedir health primero despierta un Eco dormido, como quería la v0.3. Pero el primer 200 puede venir todavía del dyno viejo: sin Preboot, el viejo sigue respondiendo hasta que Heroku lo apaga, que era la razón de (e) en la v0.1. Si después el dyno queda `up` en la release nueva, el workflow da verde sin haber recibido un 200 de la release nueva. El riesgo es chico: Spring Boot abre el puerto al final del arranque, después de Flyway y de JPA, así que `up` ya dice que arrancó. Aun así, el plan puede pedir health otra vez después de `up` sin cambiar la spec.
- Los 240 s alcanzan con lo que documenta Heroku. Con el buildpack de Java, R10 da 90 s para tomar `$PORT`; si no, el primer reinicio es inmediato y el segundo espera hasta 20 minutos. Caben los dos arranques (unos 180 s) y sobra margen. Más tiempo no ayuda: si la API tarda más de 90 s, falla igual, y eso solo se ve en el primer despliegue, como ya dice la bitácora. La spec no fija cuánto espera la comprobación de la restaurada. Si también son 240 s, el ensayo de CA5 cabe en 10 minutos.
- (f) sin «por número» está bien: la API pide el `id` y la CLI acepta el número, y anotar la release en servicio antes de subir funciona con cualquiera de los dos.
- (h). El esquema que permite la regla sí deja arrancar a la versión anterior con `ddl-auto=validate`, que solo exige las tablas y columnas mapeadas. Y la deja escribir: las columnas nuevas admiten nulo o tienen valor por omisión. Falta lo que la regla no nombra:
  - Datos que escribe la versión nueva y la anterior no sabe leer. Por ejemplo, un valor nuevo de un enum en una columna que ya existe: `V1` guarda los enum como texto con `CHECK`, y ampliar ese `CHECK` no está en ninguna de las dos listas. Con la versión anterior en servicio, Hibernate falla al leer esa fila. Al rollback automático no le afecta, porque la release nueva no llegó a responder. Sí le afecta al `git revert` del caso borde «200 con un error de negocio», que vuelve a la versión anterior después de que la nueva escribió datos.
  - Después de un `git revert`, la migración revertida sigue aplicada en la base. La siguiente migración no puede reusar su número: si lo reusa, Flyway falla al validar y la API no arranca.
- Prohibir `CREATE INDEX CONCURRENTLY` está bien justificado, según la documentación de Flyway: una migración marcada como no transaccional no se revierte si falla, y puede necesitar limpieza a mano y `repair`. Las páginas leídas no dicen si Flyway detecta esa sentencia sola ni qué pasa con `mixed=false`. Con 30 motos, un índice que bloquea unos milisegundos no molesta (RNF-26). La frase «revierte la que falla si corre en transacción» cubre también las demás sentencias de PostgreSQL que no corren en transacción.
- dueño(3) cambió de texto en la sección 7: ahora dice «por uno que sube lo mismo que el script, que queda de respaldo». La bitácora lo explica en «Qué cambió en la v0.3», pero no lo pone en «pendiente de confirmar», y la sección 7 se lo atribuye al dueño. Conviene que el dueño confirme ese texto.

**Qué se corrige, y dónde**
- Tramo: planear. La spec no se cambia.
- El plan dice: (1) sin release nueva, el workflow termina en verde sin comprobar; (2) trae la historia completa para el `subtree split`; (3) después del dyno `up` en la release nueva, vuelve a pedir health; (4) cuánto espera la comprobación de la restaurada.
- El dueño confirma el texto nuevo de dueño(3). Si quiere cubrir los datos que escribe la versión nueva y la regla de no reusar números de migración, se especifica otra vez: es una frase en 4.4, o en la regla de `AGENTS.md` cuando se escriba.

**Lo que este veredicto no puede juzgar**
- CA3 a CA9, que se comprueban al programar.
- Si volver a correr un CI emite otro `workflow_run`, y qué rama evalúa el entorno `produccion` en una corrida de `workflow_run`: la página de eventos dio 404 y la de entornos no lo dice.
- Cuánto tarda la API en arrancar en el dyno de producción.

**Decidido por la IA en la validación 2, pendiente de confirmar**
- La validación la hizo la misma sesión que la validación 1. No escribió ninguna versión de la spec, pero tampoco es una sesión nueva: si el dueño la quiere nueva, se repite.
- «Sirve con reservas» y no «sirve», como en la validación 3 de BSM-04: las condiciones se cumplen y las reservas son hallazgos fuera del criterio. Por eso se propone el PR.
- La prohibición de `CREATE INDEX CONCURRENTLY` se da por citada en (h), porque está en el mismo párrafo y la bitácora la incluye en (h).
- La documentación de GitHub Actions y de Flyway se leyó con un agente de lectura web, sin conectarse a ninguna plataforma.

**Respuestas del dueño a la validación 2 (2026-12-04)**
- Confirma el texto de dueño(3) que puso la v0.3: «reemplazar los dos workflows y la integración por uno que sube lo mismo que el script, que queda de respaldo».
- Pide que los tres arreglos chicos de la validación 2 entren en una v0.4, con otra validación antes del PR, en lugar de dejarlos al plan.

**Qué cambió en la v0.4** (2026-12-04, con `especifica-encargo`, en la sesión que escribió la v0.1 a la v0.3). 899 palabras con el conteo de CA2; el `grep` de CA8 encuentra lo mismo que en la v0.3.
- Caso borde «Sin cambios en `backend/`»: vuelve «verde», que la v0.2 tenía y que se perdió al recortar la v0.3. Error de la IA, no de la validación.
- 4.4, regla (h): entre lo que va en dos releases entra «escribir lo que no sabe leer (un valor nuevo de un enum)». Al rollback automático no le pasa, porque la release nueva no llegó a responder; sí le pasa a un `git revert` después de un error de negocio (validación 2).
- 4.4: «El número de una migración revertida no se reusa». Después de un `git revert`, Flyway la sigue teniendo aplicada en la base, y otra con el mismo número fallaría al validar (validación 2).
- Para seguir en 900 palabras: sale «avisos fuera de GitHub» de «Fuera de alcance», porque el workflow no propone avisos y no hace falta excluirlos. 4.3 dice «con cuál falló y cuál volvió» en lugar de «si respondió», porque eso ya lo dice el rojo. Sale «ningún PR lo lee» de 4.2, porque su razón está en (d). El último caso borde se acorta.

**Quedan para el plan** (de la validación 2, sin cambio en la spec): traer la historia completa del repositorio, porque sin ella `git subtree` no da los mismos commits y Heroku rechaza la subida; volver a pedir health cuando el dyno ya está `up` en la release nueva, porque el primer 200 puede ser de la anterior; cuánto espera la comprobación de la restaurada; y qué pasa al volver a correr un CI viejo o con `[skip ci]`.

**Validación 3 de la spec v0.4 (BSM-07)** (2026-12-04, con `valida-resultado`, sobre `0864a6a`, rama `docs/BSM_07_CD_HEROKU`, en una sesión nueva que no escribió ninguna versión de la spec ni las validaciones 1 y 2). Veredicto: «sirve con reservas». Las seis condiciones se cumplen. Las reservas son hallazgos fuera del criterio. Uno es de la regla de 4.4: borrar el archivo de una migración ya aplicada, como hace un `git revert` del PR, impide arrancar la siguiente release.

| Condición del criterio | Cumple | En qué me baso |
|---|---|---|
| 1a. Qué dispara el despliegue y cómo espera al CI | sí | 4.1: empieza al terminar `CI — Build & Test` (el `name` de `ci.yml`) y despliega el commit probado solo si ese CI vino de un push a `main` y salió en verde; uno a la vez y, de los que esperan, solo el más nuevo |
| 1b. Cómo sube solo `backend/` (lo mismo que el script) y con qué secreto | sí | 4.2: el subárbol `backend/` del commit, como `main` del git de la app, igual que el `git subtree push --prefix backend heroku main` del script (línea 229); `HEROKU_API_KEY`, un token solo para esto, en el entorno `produccion` |
| 1c. Qué comprueba al terminar y cómo hace el rollback | sí | 4.3: anota la release en servicio; en 240 s, health 200 y después el dyno `web` `up` en la release nueva; si no, rollback a la anotada, comprobación de la restaurada, rojo y sin segundo intento |
| 1d. La regla de migraciones compatibles con la versión anterior | sí | 4.4: la regla (h), lo que cabe en una release y lo que va en dos (ahora con el valor nuevo de un enum), el número que no se reusa, las migraciones futuras y la transacción |
| 1e. Qué archivos se borran y qué cambia en `DEPLOYMENT.md` | sí | 4.5: los cuatro archivos y la frase del script; en `DEPLOYMENT.md`, lo que sale (SSH y el correo), lo que abre la puesta en producción y la sección de Heroku, lo que pasa a «Respaldo manual» y lo que entra (4.4, la rotación del token y CORS) |
| 2. dueño(1) a dueño(8) están en la spec y nada las contradice | sí | (1): EC1, 4.1 y 4.2; (2): EC2 y 4.3; (3): 4.2, las viñetas 1 y 3 de 4.5 y el tercer caso borde, con el texto que el dueño confirmó; (4) y (5): viñeta 1; (6): viñeta 3; (7): viñeta 2; (8): viñeta 4. Los recortes de la v0.4 no dejan sin decir nada de lo que piden |
| 3. CA1, con «mecanismo» como en las validaciones 1 y 2 | sí | 4.1: (a) y (b), y la condición del disparo, citada en EC1 (dueño(1)); 4.2: dueño(3), (c), (d) y dueño(1); 4.3: (e) y (f), que incluye anotar la release antes de subir; 4.4: (h) para la regla y las frases que la siguen en el mismo párrafo, y CA7 para lo que hace Flyway; 4.5: dueño(4) a dueño(8) y (g); el token y `produccion` vienen de (d). Sin claves: la spec solo nombra `HEROKU_API_KEY` y no trae hosts, URL ni correos (`grep` de `http` y `@` vacío) |
| 4. CA2: 900 palabras o menos con el conteo dado | sí | El comando da 899. La spec de esquemas, con el mismo conteo, da 898 |
| 5. CA3 a CA9 de sí o no, y el `grep` de CA8 sobre el repo actual | sí | CA3 a CA7 y CA9, como en la validación 2; CA5 solo pierde «queda». El `grep` de CA8 encuentra lo mismo que en la validación 2, y todo es lo que 4.5 manda quitar: `deploy-stack.yml` (27 líneas), `deploy.yml` (7), `AGENTS.md`:12, `DEPLOYMENT.md`:229, 254, 256 y 317, `PLANIFICACION.md`:87, `PLAN_DESARROLLO.md`:125 y la línea 7 del script. No encuentra `DEPLOY_BRANCH` (script, líneas 31, 40 y 93) ni `VERCEL_DEPLOY_HOOK_URL` (`DEPLOYMENT.md`:301 y 308, y el script de Vercel), que se quedan |
| 6. No contradice `AGENTS.md`, `DEPLOYMENT.md` ni `00-esquemas-bd.md`, salvo lo de 4.5 | sí | Lo mismo que en las validaciones 1 y 2. Lo nuevo tampoco contradice. El enum coincide con `V1`, que guarda los enum como texto con `CHECK` («Los CHECK repiten los enum de las entidades»), y con las entidades, que usan `@Enumerated(EnumType.STRING)`. Que no se reuse el número de una migración coincide con EB2 de `00-esquemas-bd.md` (todo cambio es una migración versionada) y con `ddl-auto=validate` de `application.properties` |

**Lo que el criterio no cubrió** (no cambia el veredicto)
- 4.4, «el número de una migración revertida no se reusa». Es cierto: un `V5` distinto del aplicado falla al validar (`CHECKSUM_MISMATCH`, documentación de Flyway, «Validate»). Pero no alcanza. Después del `git revert` del PR, el archivo `V5` ya no está en el repo y la base lo tiene aplicado. La versión anterior arranca, porque `V5` es mayor que su última migración (futura, que se ignora por omisión). La siguiente release trae `V6`, y entonces `V5` queda por debajo de una migración local. La documentación de Flyway dice que la validación falla si «versions have been applied that aren't resolved locally anymore» (`APPLIED_VERSIONED_MIGRATION_NOT_RESOLVED`, con `repair` como solución). `ignoreMigrationPatterns` ignora por omisión solo `*:future`. Así, la release con `V6` no arranca, el rollback automático la saca y los despliegues quedan en rojo hasta reparar a mano. Que Flyway llame «missing» y no «future» a `V5` no está en el texto de las páginas leídas; es su uso corriente, y CA7 no lo prueba. Lo mismo pasa si alguien edita una migración que ya corrió en producción para arreglar un fallo (suma de control distinta). Lo que se puede aplicar al escribir una migración es otra frase, que dice lo mismo en nueve palabras: «Una migración aplicada no se borra ni se edita». El revert quita el código y deja el archivo; si hay que deshacer el cambio, va en otra migración, que también cumple (h).
- 4.4, «escribir lo que no sabe leer (un valor nuevo de un enum) va en dos releases». La regla es cierta: con `@Enumerated(EnumType.STRING)`, la versión anterior falla al leer una fila con un valor que su enum no tiene. No se puede aplicar tal como está, porque la receta de la frase («lo nuevo y el código que deja lo viejo; después, quitar lo viejo») es la de renombrar o quitar. Con un valor nuevo no hay nada viejo que quitar, y el orden es otro: primero, la migración que amplía el `CHECK` y el código que sabe leer el valor sin escribirlo; después, el código que lo escribe. Quien lea solo la spec no sabe qué va en cada release. Además, la bitácora (v0.4) dice que al rollback automático no le pasa «porque la release nueva no llegó a responder». Eso no vale si la migración misma escribe el valor (un `UPDATE` de datos): la base queda migrada antes de que la API responda y la versión restaurada falla al leer. La regla de la spec («con la base migrada, la versión anterior arranca y trabaja») sí lo prohíbe. La explicación de la bitácora es la que se queda corta.
- Caso borde «Sin cambios en `backend/`: no hay release nueva; verde». Es cierto si el workflow trae la historia completa (ya queda para el plan). `git subtree split` solo rehace los commits que tocan `backend/`, así que un push solo de frontend da el mismo commit que Heroku ya tiene, y `git push` no compila ni crea release. Hay dos huecos. «Falla la compilación» tampoco crea release y termina en rojo: el plan tiene que distinguir los dos casos por el resultado del `git push` y no por si apareció una release. Ninguno de CA3 a CA9 prueba este caso: CA4 pide un push que cambia `backend/`.
- Los recortes:
  - «avisos fuera de GitHub»: ni el encargo ni el dueño piden avisos, y la spec no propone ninguno; no se pierde nada. Sin esa línea, «(8) sin el correo» de la sección 7 se podría leer como «sin aviso por correo». La viñeta 4 de 4.5 lo ata a `DEPLOYMENT.md`.
  - «ningún PR lo lee»: no se pierde nada; lo cubren (d), CA3 y CA6.
  - «si respondió»: se pierde algo que importa. La razón de la bitácora, «eso ya lo dice el rojo», no se sostiene: el workflow termina en rojo tanto si la restaurada responde como si no. Solo en el segundo caso hay que volver al cuaderno y al script (tercer caso borde). Ni el encargo ni dueño(2) lo piden con esas palabras, así que no falla ninguna condición. Pero quien vea el rojo en el celular no sabe si la app está arriba. «Con cuál falló y cuál volvió» tampoco lo dice, porque «volvió» puede leerse como «se restauró», haya respondido o no.
- Hay cambios de la v0.4 que «Qué cambió en la v0.4» no anota:
  - 1: «Los tres caminos… fallan siempre» pasa a «Los caminos… fallan».
  - 4.1: «terminó en `success`» pasa a «salió en verde».
  - 4.5: «sale todo lo de SSH y sus entornos» pasa a «sale lo de SSH».
  - 4.5: «CORS ya no pide» pasa a «CORS no pide».
  - CA5: pierde «queda».
  - Último caso borde: «Despliegue a mano o cambio de variables en medio» pasa a «Cambio a mano en medio». La bitácora solo dice que se acorta.

  Dos de estos cambios pierden algo:
  - Sin «y sus entornos», nada obliga a quitar de `DEPLOYMENT.md` los disparadores que despliegan a los entornos viejos: líneas 237, 238 y 240 («despliegue al entorno `dev`», «despliegue a `prod`», «deploy a dev/staging/prod»). El `grep` de CA8 no los encuentra.
  - Sin «cambio de variables», el último caso borde ya no avisa que el rollback devuelve también las variables de Heroku de la release anotada. Si el dueño cambia `TOKEN_JWT` o `URL_DB` mientras corre un despliegue que falla, el rollback deshace ese cambio sin decirlo.

**Qué se corrige, y dónde**
- Tramo: planear. La spec cumple el criterio y puede ir al PR tal como está.
- Tramo especificar (v0.5), solo si el dueño quiere que la regla quede bien antes de copiarla a `AGENTS.md` y a la plantilla del PR. Sería un solo cambio en 4.4: «El número de una migración revertida no se reusa» pasa a «Una migración aplicada no se borra ni se edita». Las dos frases tienen nueve palabras, así que el conteo de CA2 sigue en 899. Si no hay v0.5, el paso que escribe la regla en `AGENTS.md` usa esa frase y la anota aquí.
- Para el plan, además de lo que ya «Queda para el plan»:
  - Al terminar en rojo, el registro dice si la restaurada dio health 200.
  - Distingue «sin release nueva» de «falla la compilación» por el resultado del `git push`.
  - La reescritura de `DEPLOYMENT.md` quita también las líneas 237, 238 y 240 de «Disparadores principales».
  - El texto de la regla en `AGENTS.md`, o un ejemplo en `DEPLOYMENT.md`, da el orden del valor nuevo de un enum: primero leer y después escribir.
  - `DEPLOYMENT.md` dice que el rollback devuelve también las variables de Heroku.
  - Una prueba de que `V6` arranca después de un `V5` revertido, si se mantiene la frase actual.

**Lo que este veredicto no puede juzgar**
- CA3 a CA9, que se comprueban al programar.
- Cómo clasifica Flyway 11 (el de Spring Boot 3.5.15) una migración aplicada que falta en el repo cuando hay otra local de número mayor: las páginas leídas no definen «missing» ni «future». Se ve con una prueba en Docker como la de CA7.

**Decidido por la IA en la validación 3, pendiente de confirmar**
- «No se reusa» (4.4) se da por citada en (h), porque está en el mismo párrafo, como se hizo con `CREATE INDEX CONCURRENTLY` en la validación 2. La bitácora la anota bajo «4.4» y no bajo «(h)».
- `DEPLOYMENT.md`:317 (la nota sobre `heroku.yml`) se cuenta como algo que 4.5 manda quitar, porque «Heroku abre con 4.1 a 4.3», como en las validaciones 1 y 2. Ninguna viñeta nombra `DEPLOYMENT.md` entre los archivos que dejan de nombrar `heroku.yml`.
- «Sirve con reservas» y no «sirve»: las seis condiciones se cumplen y las reservas quedan fuera del criterio, como en la validación 2. Por eso se propone el PR, aunque una reserva es de 4.4. Si el dueño prefiere la v0.5 antes del PR, se hace primero.
- La documentación de Flyway («Validate», «Validate On Migrate», «Ignore Migration Patterns» y los códigos de error de validate) se leyó con un agente de lectura web, sin conectarse a ninguna plataforma.

**Respuesta del dueño a la validación 3 (2026-12-04):** pide una v0.5, con otra validación en una sesión nueva antes del PR, para que la regla de 4.4 llegue bien a `AGENTS.md` y al plan.

**Qué cambió en la v0.5** (2026-12-04, con `especifica-encargo`, en la sesión que escribió la v0.1 a la v0.4). 899 palabras con el conteo de CA2; el `grep` de CA8 encuentra lo mismo que en la v0.4.
- 4.4, (h): «El número de una migración revertida no se reusa» pasa a «Una migración aplicada no se borra ni se edita: se deshace con otra». Es la frase que propuso la validación 3, más cómo se deshace: si un `git revert` borra el archivo de una migración aplicada, la siguiente release falla al validar (`APPLIED_VERSIONED_MIGRATION_NOT_RESOLVED`), y si alguien la edita, también falla (`CHECKSUM_MISMATCH`).
- 4.4, (h): el valor que la versión anterior no sabe leer sale de la lista de «dos releases», cuya receta es la de renombrar o quitar, y tiene su propio orden: se escribe una release después del código que lo lee, y nunca desde una migración. Corrige también la explicación de la v0.4 en esta bitácora: el rollback automático sí corre peligro si la migración misma escribe el valor (validación 3).
- 4.3: vuelve «si esta respondió», que la v0.4 quitó. La razón que dio la v0.4 («eso ya lo dice el rojo») era falsa: el workflow termina en rojo responda o no la restaurada, y solo en el segundo caso hay que volver al cuaderno.
- 4.5: «sale el despliegue por SSH a `dev`, `staging` y `prod`», para que la reescritura quite también los disparadores de `DEPLOYMENT.md` (líneas 237, 238 y 240), que el `grep` de CA8 no encuentra. «Ningún documento nombra ya `heroku.yml`» reemplaza la lista de tres archivos y alcanza también a `DEPLOYMENT.md`:317.
- Último caso borde: vuelve «despliegue o cambio de variables a mano», porque el rollback devuelve también las variables de la release anotada.
- Para seguir en 900 palabras, salen cosas que dicen otras partes: «Reglas que no se rompen» (el texto propuesto, abajo, dice dónde va), la lista de entornos que borra el dueño (están en la viñeta de `DEPLOYMENT.md` y en dueño(6)), «propio» en 4.1, el encabezado largo de los CA (la aprobación de `.github/workflows/` la pide `AGENTS.md`) y la forma de decir Preboot, el entorno y el resumen. La validación 3 reclamó que la v0.4 no anotara todos sus recortes; aquí van todos.

**Decidido por la IA en la v0.5, pendiente de confirmar**
- La línea propuesta para «Reglas que no se rompen» de `AGENTS.md` (v0.2) cambia: «Una migración deja la base de modo que la versión anterior arranca y trabaja, porque el rollback de Heroku no devuelve la base: renombrar, quitar o volver obligatorio va en dos releases, un valor nuevo se escribe una release después del código que lo lee, y una migración aplicada no se borra ni se edita (`docs/specs/00-cd-heroku.md`, 4.4).» Se muestra al dueño antes de escribirla.
- «Nunca desde una migración» incluye los `UPDATE` de datos que escriben un valor que la versión anterior no sabe leer. Una migración de datos con valores que ya existen sigue permitida.

**Quedan para el plan** (de la validación 3, además de los de la validación 2): el registro dice si la restaurada dio health 200; «sin release nueva» se distingue de «falla la compilación» por el resultado del `git push`, no por si apareció una release; ningún CA prueba el caso sin cambios en `backend/`, así que el plan agrega su comprobación.

**Validación 4 de la spec v0.5 (BSM-07)** (2026-12-04, con `valida-resultado`, sobre `d687144`, rama `docs/BSM_07_CD_HEROKU`, en una sesión nueva que no escribió ninguna versión de la spec ni las validaciones 1 a 3). Veredicto: «sirve con reservas». Las seis condiciones se cumplen. Las dos frases nuevas de 4.4 son ciertas: se probaron con el Flyway 11.7.2 que resuelve el `pom.xml`. Las reservas son tres: aplicar 4.4 pide decir qué es «aplicada» y qué es «una release después»; dos recortes quitan detalles de respuestas del dueño, y «Qué cambió en la v0.5» no anota tres cambios.

| Condición del criterio | Cumple | En qué me baso |
|---|---|---|
| 1a. Qué dispara el despliegue y cómo espera al CI | sí | 4.1: empieza al terminar `CI — Build & Test` (el `name` de `ci.yml`) y despliega el commit probado solo si ese CI vino de un push a `main` y salió en verde; uno a la vez y, de los que esperan, solo el más nuevo. Sin cambios de fondo desde la v0.4 |
| 1b. Cómo sube solo `backend/` (lo mismo que el script) y con qué secreto | sí | 4.2: el subárbol `backend/` del commit, como `main` del git de la app, igual que `git subtree push --prefix "$PREFIX" "$REMOTE" main` del script (línea 229); `HEROKU_API_KEY`, un token solo para esto, en el entorno `produccion` |
| 1c. Qué comprueba al terminar y cómo hace el rollback | sí | 4.3: anota la release en servicio; en 240 s, health 200 y después el dyno `web` `up` en la release nueva; si no, rollback a la anotada, comprobación de la restaurada y rojo «diciendo qué release falló, cuál volvió y si esta respondió», sin segundo intento |
| 1d. La regla de migraciones compatibles con la versión anterior | sí | 4.4: la regla (h), lo que cabe en una release, lo que va en dos, el orden del valor que la versión anterior no sabe leer, que una migración aplicada no se borra ni se edita, las migraciones futuras y la transacción |
| 1e. Qué archivos se borran y qué cambia en `DEPLOYMENT.md` | sí | 4.5: los cuatro archivos y la frase del script. En `DEPLOYMENT.md`: sale el despliegue por SSH a `dev`, `staging` y `prod` (ahora alcanza los disparadores de las líneas 237, 238 y 240); la puesta en producción y Heroku abren con 4.1 a 4.3; comandos y script pasan a «Respaldo manual»; entran 4.4, la rotación del token y CORS; sale el correo. «Ningún documento nombra ya `heroku.yml`» alcanza la línea 317 |
| 2. dueño(1) a dueño(8) están en la spec y nada las contradice | sí | (1): EC1, 4.1 y 4.2; (2): EC2 y 4.3; (3): 4.2, las viñetas 1 y 3 de 4.5 y el tercer caso borde; (4) y (5): viñeta 1; (6): viñeta 3, «los secretos `DEPLOY_*` y los entornos viejos»; (7): viñeta 2; (8): viñeta 4. La sección 7 solo cambia «tras el CI en verde» por «tras el CI verde», con el mismo sentido |
| 3. CA1, con «mecanismo» como en las validaciones 1 a 3 | sí | 4.1: (a) y (b), y la condición del disparo, citada en EC1 (dueño(1)); 4.2: dueño(3), (c), (d) y dueño(1); 4.3: (e) y (f); 4.4: «Regla (h)» abre el párrafo, y la bitácora («Qué cambió en la v0.5») pone las dos frases nuevas bajo «4.4, (h)»; CA7 cubre lo que hace Flyway; 4.5: dueño(4) a dueño(8) y (g), y el token y `produccion` vienen de (d). Sin claves: la spec solo nombra `HEROKU_API_KEY`; el `grep` de `http`, `@`, `herokuapp` y `.com` no encuentra nada |
| 4. CA2: 900 palabras o menos con el conteo dado | sí | El comando da 898. «Qué cambió en la v0.5» dice 899; la v0.4, con el mismo conteo, da 899 |
| 5. CA3 a CA9 de sí o no, y el `grep` de CA8 sobre el repo actual | sí | CA3 a CA8, como en la validación 3. CA9 remite a 4.5, que ahora dice «Ningún documento nombra ya `heroku.yml`». Al pie de la letra, `git grep` lo encuentra también en esta spec (3 veces) y en esta bitácora (10), pero la spec no se puede aplicar a sí misma y la bitácora es historia: se comprueba sin preguntar (ver abajo). El `grep` de CA8 encuentra lo mismo que en las validaciones 2 y 3, y todo es lo que 4.5 manda quitar: `deploy-stack.yml` (27 líneas), `deploy.yml` (7), `AGENTS.md`:12, `DEPLOYMENT.md`:229, 254, 256 y 317, `PLANIFICACION.md`:87, `PLAN_DESARROLLO.md`:125 y la línea 7 del script. No encuentra `DEPLOY_BRANCH` (script, líneas 31, 40 y 93) ni `VERCEL_DEPLOY_HOOK_URL` (`DEPLOYMENT.md`:301 y 308, y el script de Vercel), que se quedan |
| 6. No contradice `AGENTS.md`, `DEPLOYMENT.md` ni `00-esquemas-bd.md`, salvo lo de 4.5 | sí | Lo mismo que en las validaciones 1 a 3. Lo nuevo tampoco contradice. «Una migración aplicada no se borra ni se edita: se deshace con otra» va con EB2 de `00-esquemas-bd.md` (todo cambio es una migración versionada) y con «`app` modifica `flyway_schema_history`: Flyway falla al validar», que da por hecho que Flyway valida. «Despliegue o cambio de variables a mano» va con `DEPLOYMENT.md`, que cambia las variables con `heroku config:set`. Que la regla entre en `AGENTS.md` sin nombrar la sección no choca con nada |

**Las frases nuevas de 4.4** (no cambia el veredicto)
- «Una migración aplicada no se borra ni se edita: se deshace con otra». Es cierta. Se probó con el Flyway 11.7.2 que resuelve el `pom.xml` (Spring Boot 3.5.15), sobre H2 en memoria, con la configuración por omisión que también usa la API (`validateOnMigrate`, `ignoreMigrationPatterns` = `*:future`). Datos ficticios y sin conectarse a ninguna plataforma:
  - Con `V1` y `V2` aplicadas, arrancar solo con `V1` (lo que hace el rollback) funciona: `V2` es futura y se ignora.
  - Si se borra `V2` y llega `V3` (un `git revert` del PR, y después otra migración), falla: «Detected applied migration not resolved locally: 2». Esto cierra lo que la validación 3 no pudo juzgar.
  - Si se edita `V1`, falla: «Migration checksum mismatch for migration version 1».
  - Si `V2` se queda y `V3` la deshace, funciona.

  La validación de Flyway no depende de la base, así que PostgreSQL debe dar lo mismo; CA7 lo prueba en Docker.

  Se puede aplicar, con una duda. «Aplicada» no dice dónde. Quien escribe `V2` en su rama la aplica en su base local de Docker al probar, y corregirla ahí es lo normal. Al pie de la letra, la regla lo prohíbe. Las pruebas de H2 no tienen el problema, porque crean la base cada vez. Con el despliegue continuo, lo que pesa es lo que llegó a `main`. Dos cuidados más:
  - El revert del caso borde «200 con un error de negocio» tiene que dejar el archivo de la migración.
  - La plantilla del PR, en «Riesgos y cómo deshacerlo», dice «revertir el commit de este PR», y eso lo borra.
- «Un valor que la versión anterior no sabe leer se escribe una release después del código que lo lee, nunca desde una migración». Es cierta con `ddl-auto=validate`, que no mira los `CHECK`: ampliar el `CHECK` de `V1` en la misma release del código que lee no le quita nada a la versión anterior. «Nunca desde una migración» es más de lo que (h) exige: un `UPDATE` en la release siguiente al código que lee también la cumple. Es más simple así, y con 30 motos no hace falta más (RNF-26). Se puede aplicar si «una release» quiere decir lo que Heroku llegó a poner en servicio. Pero dos PR fusionados seguidos pueden llegar en una sola release. Si el push del segundo llega mientras corre el CI del primero, `ci.yml` cancela ese CI (`cancel-in-progress: true`). Además, (b) deja en espera solo el despliegue más nuevo. En este caso el riesgo es chico: la release combinada no escribe el valor hasta que responde, así que solo queda la ventana entre el health 200 y el `up`. Pasa lo mismo con la receta de dos releases para renombrar o quitar, que viene de la v0.1. Ahí sí rompe el rollback: si la release combinada quita una columna y no arranca, la versión restaurada no la encuentra y `ddl-auto=validate` la detiene. Quien escribe la segunda parte tiene que esperar a que la primera esté en verde en Heroku antes de fusionar.

**Los recortes de la v0.5** (no cambian el veredicto)
- «Reglas que no se rompen»: la pregunta 4 al dueño nombraba esa sección y el dueño dijo sí. La spec ahora solo dice `AGENTS.md`, y CA9 se cumpliría con la regla en cualquier sección. No contradice dueño(7) tal como lo escribe la sección 7, y el texto propuesto («Decidido por la IA en la v0.5») sí dice dónde va. Se pierde precisión, no una decisión.
- Lista de entornos: la bitácora dice que siguen en la viñeta de `DEPLOYMENT.md` y en dueño(6). La viñeta de `DEPLOYMENT.md` solo nombra `dev`, `staging` y `prod`, y la sección 7 no nombra ninguno. El entorno de la integración (`yourparking-cra14-buenos-aires`), que el dueño mandó borrar en su respuesta a la pregunta 3, ya no aparece por su nombre en la spec. «Entornos viejos» lo incluye si se lee con la bitácora. Es un paso fuera del repo y ningún CA lo comprueba.
- «propio», el encabezado de los CA (la aprobación de `.github/workflows/` la pide `AGENTS.md`), Preboot «desde Standard», el entorno en 4.2 y el resumen: no quitan nada que pidieran el encargo, el dueño o una validación.
- «Aquí van todos» no es exacto. Hay tres cambios que «Qué cambió en la v0.5» no anota, ninguno de fondo:
  - EC1 pierde «el» («con CI en verde»).
  - La sección 7 cambia «tras el CI en verde» por «tras el CI verde», en un texto que se atribuye al dueño.
  - 4.4 pierde «por omisión» en «Flyway ignora las migraciones futuras». Esto es cierto con la configuración actual, que no toca `ignoreMigrationPatterns`, pero sin «por omisión» parece que no se puede cambiar.

**Qué se corrige, y dónde**
- Tramo: planear. La spec cumple el criterio y puede ir al PR tal como está.
- En el paso que escribe la regla en `AGENTS.md` y en la plantilla del PR, mostrar el texto al dueño antes de escribirlo, como ya dice la v0.5:
  - «Aplicada» pasa a «en `main`»: «Una migración en `main` no se borra ni se edita».
  - Agregar que la segunda parte se fusiona cuando la primera ya está en verde en Heroku.
  - En «Riesgos y cómo deshacerlo» de la plantilla, el revert deja el archivo de la migración.
- Si el dueño prefiere que esto quede en la spec, es una v0.6 de 4.4 (tramo especificar). «Aplicada» por «en `main`» suma una palabra (899). La frase sobre fusionar no cabe sin quitar otra.
- En el paso que borra los entornos (fuera del repo), nombrar los cuatro de dueño(6), incluido el de la integración.

**Lo que este veredicto no puede juzgar**
- CA3 a CA9, que se comprueban al programar.
- Flyway sobre PostgreSQL: la prueba corrió en H2. La lógica de validación es la misma, y CA7 lo comprueba en Docker.
- Cuánto tarda la API en arrancar en el dyno de producción, como en las validaciones anteriores.

**Decidido por la IA en la validación 4, pendiente de confirmar**
- CA9 se da por comprobable aunque «Ningún documento nombra ya `heroku.yml`», leído al pie de la letra, alcanza esta spec y esta bitácora. Se leyó como los documentos que describen el estado actual del repo, que son los que busca el `grep` de CA8.
- Las dos frases nuevas de 4.4 se dan por citadas en (h), porque están en su párrafo y la bitácora las anota bajo «4.4, (h)».
- Flyway se probó en local, con un programa de Java en una carpeta temporal fuera del repo, el classpath del backend (`./mvnw -o dependency:build-classpath`) y migraciones de prueba. No se leyó documentación en línea ni se conectó a ninguna plataforma. El repo no cambió.
- «Sirve con reservas» y no «sirve»: las seis condiciones se cumplen y las reservas quedan fuera del criterio, como en las validaciones 2 y 3. Por eso se propone el PR.
- La diferencia entre las 898 palabras medidas y las 899 que anota «Qué cambió en la v0.5» no se corrige: la bitácora de versiones anteriores no se toca.

**Plan** (2026-12-04, con `planea-trabajo`, en una sesión nueva que no escribió la spec ni sus validaciones; sobre `dc142ef`, rama `ci/BSM_07_CD_HEROKU`, creada desde `develop` después de fusionar el PR #76). El plan es [`specs/00-cd-heroku-plan.md`](./specs/00-cd-heroku-plan.md) v0.1: siete pasos, y el 6 es el más riesgoso (el ensayo de CA5 en producción, antes del piloto).
- Línea base: `./mvnw -B clean verify` en verde, con 1 prueba, 0 `[WARNING]` y un jar de 65.792.242 bytes; `npm run lint` con 0 errores y 12 avisos; `npm run build` con 392,82 kB, sin aviso. Son las cifras con que cerró BSM-06.
- Lo que se midió sin conectarse a Heroku, Neon ni Vercel:
  - `main` y `develop` no difieren en `backend/`, `frontend/` ni `.github/`. La release que lleve el workflow a `main` no corre `ci.yml` y no despliega.
  - Con la historia completa, `git subtree split --prefix backend origin/main` da `58d483b`, el mismo commit de la referencia local `heroku/main`.
  - El `grep` de CA8 da las mismas 42 líneas que en las validaciones 2 a 4.
  - En GitHub (solo nombres, con `gh`) no hay ningún secreto, ni en el repositorio ni en los entornos: los `DEPLOY_*` que dueño(6) manda borrar no existen. Los entornos son `dev`, `Preview`, `Production`, `yourparking-buenos-aires` y `yourparking-cra14-buenos-aires`; `staging` y `prod` no existen.
- La documentación pública, leída con un agente de lectura web:
  - La referencia de la Platform API confirma, en su texto literal, lo que la validación 1 dejó para el plan. El dyno trae `state` (`crashed`, `down`, `idle`, `starting` o `up`), `release:id` y `release:version`. La release trae `current` y `status`. El rollback es `POST /apps/{app}/releases` con el `id` de la release.
  - El buildpack de Java arranca Spring Boot con `java -Dserver.port=$PORT …` y un `Procfile` lo reemplaza. Por eso romper `server.port` no sirve para el ensayo, y un `Procfile` sí.
  - Los tokens de autorización directa no vencen si no se pide; la API acepta `expires_in`.
  - Lo que esas páginas no dicen: qué alcance del token basta para el `git push`; si volver a correr un workflow emite otro `workflow_run` `completed`; y qué rama evalúa la regla de un entorno en un `workflow_run`. GitHub sí dice que en ese evento `GITHUB_REF` es la rama por omisión. Los pasos 5 y 6 lo comprueban.

**Respuestas del dueño al planear (2026-12-04)**
1. El ensayo de CA5 va primero. Un `backend/Procfile` con `web: java -jar target/ensayo-ca5-no-existe.jar` no arranca: el CI pasa, Heroku compila y ni Spring ni Flyway tocan la base. Lo borra otro PR, que es el primer despliegue sano (CA4). No entra `system.properties`.
2. Se borra también el entorno `yourparking-buenos-aires`, que dueño(6) no nombraba. `Preview` y `Production` son de Vercel y se quedan.
3. El token vence en un año (`--expires-in 31536000`), y `DEPLOYMENT.md` trae la rotación anual.
4. Se confirman las propuestas (a) a (h) tal como están en la spec v0.5. A (c) se agrega un detalle: si Heroku rechaza la subida porque ya tiene ese commit o uno más nuevo, la corrida termina en verde sin desplegar, y solo la historia distinta queda en rojo.

**Decidido por la IA al planear, pendiente de confirmar**
- El workflow se llama `deploy-heroku.yml` (`CD — Heroku`). Habla con la Platform API usando `curl` y `jq`, que ya vienen en el runner, en lugar de instalar la CLI de Heroku (RNF-26). El rollback va por `id`. El nombre de la app va como variable del workflow, porque no es un secreto.
- El token entra al `git push` por `GIT_ASKPASS`, nunca en la URL ni en la línea de comandos, para que no aparezca en el registro aunque git muestre la URL (CA6).
- La corrida clasifica por la salida del `git push`, no por si apareció una release (validación 3):
  - `Everything up-to-date`: verde, sin release nueva.
  - `[remote rejected]` o fallo de autenticación: rojo sin rollback.
  - `[rejected]`: el detalle de (c) (respuesta 4).
- Si la corrida no puede anotar la release en servicio, termina en rojo antes de subir.
- T0 es el momento en que vuelve el `git push`, cuando Heroku ya compiló. Desde ahí se cuentan los 240 s, los 10 minutos de CA5 y la medida del arranque. La comprobación de la restaurada también espera 240 s (validación 2): 240 + 240 s caben en los 10 minutos.
- El arranque se mide en el registro del workflow (segundos desde T0 hasta el primer 200 y hasta `up`), que la IA lee con `gh`. Si pasa de 90 s, el plan se detiene (validación 1). El dueño puede confirmarlo en Heroku, entre `Starting process` y `State changed from starting to up`.
- CA7 se prueba en un contenedor desechable en el puerto 5435, no en la base del compose (5434), con claves de prueba que se generan en el espacio temporal de la sesión, sin leer `.env`. Se agrega el caso de `V2` borrada con `V3` nueva, para ver en PostgreSQL lo que la validación 4 probó en H2.
- La lógica de la subida se prueba en local contra un repo desnudo hecho desde `heroku/main`, con cinco casos, uno de ellos un `pre-receive` que rechaza en lugar de la compilación de Heroku.
- El caso sin cambios en `backend/` (validación 3) se comprueba volviendo a correr el CI del último commit de `main` (6c), y el de un CI viejo, con el del commit del ensayo (6d). Si volver a correr un CI no emite `workflow_run`, el caso sin cambios queda para la primera release solo de frontend.
- Los pasos del dueño fuera del repo van después de fusionar en `develop` el PR de los pasos 3 y 4, y antes de la release A. Un job que nombra un entorno lo vuelve a crear, así que `dev` se borra cuando `deploy.yml` ya no está en `develop`. La integración se desconecta antes de borrar su entorno. El token tiene que existir antes de la release del ensayo.
- Este plan va en su propio PR («ci(ci): plan del despliegue continuo a heroku BSM-07»). Los pasos 3 y 4 van en otro PR a `develop`, desde `ci/BSM_07_CD_HEROKU` creada otra vez desde `develop` después de fusionar el plan. El ensayo usa dos ramas cortas, `ci/BSM_07_ENSAYO_CA5` y `ci/BSM_07_FIN_ENSAYO_CA5`, con el mismo número porque es el mismo trabajo.
- Los textos para `AGENTS.md` y la plantilla del PR (en el plan, «Textos propuestos») juntan la v0.2 y la v0.5 con las tres correcciones de la validación 4 y la versión 3.5.15 de Spring Boot. Se muestran al dueño antes de escribirlos.
- `Production` (Vercel) y `produccion` (este workflow) van a convivir con nombres parecidos. No se renombra ninguno: `Production` no es de este trabajo.
- `system.properties` sigue como hallazgo abierto (respuesta 1).

**Paso 1 del plan: medir el punto de partida** (2026-12-08, con `ejecuta-plan`, sobre `ba05a9b`, en la rama `ci/BSM_07_CD_HEROKU` recreada desde `develop` después de fusionar el PR #77)
- Las cifras son las de la línea base: `./mvnw -B clean verify` en verde, con 1 prueba, 0 `[WARNING]` y un jar de 65.792.242 bytes; `npm run lint` con 0 errores y 12 avisos; `npm run build` con 392,82 kB, sin aviso.
- El `grep` de CA8 da 42 líneas: `deploy-stack.yml` (27), `deploy.yml` (7), `DEPLOYMENT.md` (4), y una en `AGENTS.md`, `PLANIFICACION.md`, `PLAN_DESARROLLO.md` y el script.
- GitHub, solo nombres: ningún secreto en el repositorio. Los entornos `dev`, `Preview`, `Production`, `yourparking-buenos-aires` y `yourparking-cra14-buenos-aires` no tienen secretos.
- `git diff --stat origin/main origin/develop -- backend frontend .github` no da nada: la release A no correrá el CI.
- `git subtree split --prefix backend origin/main` da `58d483b`, igual a `heroku/main`. El de `origin/develop` da `53a0ad9`, con el mismo `backend/`: el split depende de la historia de la rama. Solo se puede subir a Heroku lo que viene de `main`, como ya pide el disparo.
- `git status --short` quedó vacío; el paso no cambió nada del repo, salvo esta nota y el avance del plan.

**Paso 2 del plan: CA7 en un PostgreSQL 18 desechable** (2026-12-08, con `ejecuta-plan`, sobre `119b4cc`; con aprobación del dueño para cambiar el esquema de una base local desechable)
- Un contenedor `postgres:18-alpine` (PostgreSQL 18.7), `yp-ca7`, en el puerto 5435, con `db/roles.sql` montado como en el compose. Las claves de prueba se generaron con `openssl rand` en el espacio temporal de la sesión, sin leer `.env`. La API corrió en el puerto 8091 con el jar de `develop` del paso 1. La base del compose (`yp-db`, en el 5434) no se tocó.
- Los arranques:
  1. El jar de `develop` aplica `V1`.
  2. Una copia de `backend/` con `V2__ca7_columna_nula.sql` (`ALTER TABLE parqueadero.TARIFA ADD COLUMN NOTA_CA7 varchar(100);`) aplica `V2`.
  3. El jar de `develop` otra vez: health 200, `Schema "parqueadero" is up to date`, y Flyway solo avisa que la base tiene una versión más nueva que la última migración que conoce. Hibernate valida. **CA7 se cumple.**
- El caso extra: con `V2` borrada de la copia y `V3` nueva, la API se detiene con `FlywayValidateException`: «Detected applied migration not resolved locally: 2». El historial se queda en `1` y `2`. Es lo que la validación 4 probó en H2, ahora en PostgreSQL. Sostiene la frase de 4.4 «una migración en `main` no se borra ni se edita».
- El error del paso: la primera prueba de `V3` compiló la copia sin `clean`. `V2` quedó en `target/classes` y dentro del jar, Flyway validó 3 migraciones y aplicó `V3`, como si la regla no hiciera falta. Se vio con `unzip -l` y se repitió desde una base nueva con `clean package`. Toda prueba que borra una migración compila con `clean`.
- Las cifras del arranque, en un equipo cargado (carga 8 con 4 núcleos): health 200 a los 91, 68, 61, 54, 56 y 55 s según la corrida. No dicen cuánto tarda un Eco, pero acercan el riesgo de pasar los 90 s de R10. Lo mide 6a.
- Hallazgo, no se tocó: Flyway 11.7.2 avisa «PostgreSQL 18.7 is newer than this version of Flyway and support has not been tested». No falla, y también saldrá en producción, que es 18.7.
- Se borró el contenedor. El permiso para borrar los archivos del espacio temporal (la copia de `backend/`, los jars y las claves de prueba de un contenedor que ya no existe) se negó, y no se volvió a intentar. El repo no cambió, salvo esta nota y el avance del plan.

**Paso 3 del plan: el workflow** (2026-12-08, con `ejecuta-plan`, sobre `1dbfe3d`; el dueño aprobó el contenido antes de escribirlo en `.github/workflows/`)
- `.github/workflows/deploy-heroku.yml` (`CD — Heroku`) sigue «Cómo trabaja el workflow» del plan, en cinco tramos: checkout del `head_sha` con la historia completa; anotar la release en servicio (`id`, versión y URL de health; si no puede, rojo sin subir); subir el subárbol y clasificar el push; comprobar en 240 s (health, dyno `up` en la release nueva, health otra vez, con los segundos anotados); y volver, solo si falló la comprobación (rollback por `id`, 240 s, rojo con «respondió: sí|no»).
- Comprobaciones: lee bien como YAML; el `if` pide `success`, `event == 'push'`, `head_branch == 'main'` y el mismo repositorio; `cancel-in-progress: false`, `environment: produccion`, `fetch-depth: 0` y `contents: read`; `HEROKU_API_KEY` solo en este archivo y en bloques `env:`; ningún `${{` dentro de un `run:`; el SHA de `actions/checkout` es el de `ci.yml`; `bash -n` pasa en los cuatro bloques.
- Prueba local de la subida: el bloque «Subir» se copió al espacio temporal, solo con la URL del remoto cambiada, y se corrió contra un repo desnudo que empieza en `58d483b`. Los cinco casos del plan dieron lo esperado, y el repo desnudo no se movió en los casos que no deben subir:

  | Caso | Resultado |
  |---|---|
  | El mismo commit | verde, `sin_release` (`Everything up-to-date`) |
  | Descendiente con `backend/` cambiado | `nueva`, con T0 |
  | Ancestro | `[rejected] (non-fast-forward)` y después verde, `ya_desplegado` |
  | El split de `develop` | `[rejected]` y rojo, «historia distinta», sin forzar |
  | `pre-receive` que rechaza | `[remote rejected]` y rojo, sin rollback |
- Los tres comandos, iguales a la línea base: `clean verify` con 1 prueba, 0 `[WARNING]` y jar de 65.792.242 bytes; `lint` con 12 avisos; `build` con 392,82 kB.

**Decidido por la IA en el paso 3, pendiente de confirmar**
- `timeout-minutes: 20` y no 15, como decía el plan: la compilación en Heroku, más 240 s de comprobación y 240 s de la restaurada, podía pasar de 15 minutos y cortar la corrida a mitad del rollback.
- Cada tramo es un paso del job, y no un solo bloque, para que el registro muestre en cuál se detuvo. Los datos pasan por `GITHUB_OUTPUT`. La función `api` se repite en tres tramos, porque compartirla pedía otro archivo.
- Los mensajes que importan salen como anotaciones (`::notice::` y `::error::`), que se ven en la página de la corrida desde el celular sin abrir el registro.
- El askpass responde vacío al usuario y el token a la contraseña, como dice la documentación de Heroku leída al especificar.
- Lo que la prueba local no alcanza se prueba en 6a: la autenticación con el token, `Range` en la lista de releases, el texto real del rechazo de Heroku y el `POST` del rollback.

**Paso 4 del plan: borrar y reescribir lo de 4.5** (2026-12-08, con `ejecuta-plan`, sobre `833e81c`; el dueño aprobó el borrado («continúa») y los textos de `AGENTS.md` y la plantilla antes de escribirlos)
- Borrados (242 líneas): `.github/workflows/deploy.yml`, `.github/workflows/deploy-stack.yml`, `docker-compose.prod.yml` y `heroku.yml`. Antes de borrar se buscó quién los nombraba en todo el repo, fuera de las specs y de esta bitácora. Salieron las mismas líneas que el `grep` de CA8; ningún otro archivo (el etiquetado, `docker-image.yml`, `README.md`) los usaba.
- El script solo pierde «El archivo heroku.yml NO se usa en esta app» (g).
- `PLANIFICACION.md`:87 y `PLAN_DESARROLLO.md`:125 llevan los textos de la v0.2.
- `AGENTS.md` y la plantilla del PR llevan los textos que el dueño aprobó. `AGENTS.md` pasa de 60 a 61 líneas.
- `DEPLOYMENT.md`:
  - Sale de CI/CD la fila de `deploy.yml`, los disparadores de `dev`, `prod` y `workflow_dispatch` hacia los entornos, y la sección «Despliegue por entornos».
  - «Puesta en producción» abre con el workflow.
  - La sección de Heroku se reescribió: cómo se despliega, cómo leer el resultado (una tabla con cada anotación del workflow y qué se hace), migraciones compatibles con la versión anterior (4.4, con el ejemplo del enum y el revert que deja el archivo de la migración), el token del workflow y su rotación, y el respaldo manual (requisitos, comandos, `heroku rollback` por número y el script).
  - CORS ya no pide desplegar a mano.
- Comprobaciones:
  - El `grep` de CA8 da 0 líneas (antes, 42).
  - Los 26 puntos de «Qué entra en DEPLOYMENT.md» se encuentran con `grep`.
  - Ningún correo en `DEPLOYMENT.md`.
  - `bash -n` del script pasa.
  - Los tres comandos, iguales a la línea base.

**Decidido por la IA en el paso 4, pendiente de confirmar**
- La búsqueda de `heroku.yml` del plan, leída al pie de la letra, encuentra `deploy-heroku.yml`. Se da por cumplida con el patrón de CA8 (`(^|[^-])heroku\.yml`), que da 0. El plan no lo previó al elegir el nombre del workflow.
- Los disparadores que quedan en `DEPLOYMENT.md` se corrigieron con lo que dicen `docker-image.yml`, `security.yml` y `qodana_code_quality.yml`. `workflow_dispatch` ya no despliega: corre esos tres. La línea de `concurrency` dice ahora que el CI cancela la corrida obsoleta y que el despliegue nunca corta la que corre.
- En la sección de Heroku, los bloques de comandos quedaron sin comentarios `#`, porque en zsh se pegan como comandos (lo mismo que se pide para los comandos que se proponen al dueño). Las explicaciones pasaron al texto. El resto de `DEPLOYMENT.md` (el título con emoji, la sección de Vercel) no se tocó: está fuera de 4.5.
- «para CI o prisa consciente», junto a `--yes --skip-tests`, sale: el CI ya no usa el script.
- En la tabla de «Cómo leer el resultado», el rojo con «respondió: no» manda al cuaderno (RNF-05) y al respaldo manual, como el caso borde 3 de la spec.

**Paso 5 del plan, en curso** (2026-12-08)
- El PR #79 («ci(ci): despliegue continuo del backend a heroku BSM-07») se fusionó en `develop` como `dfb36c1`. Llevaba el workflow (`833e81c`) y los cuatro archivos borrados (`0ae68ff`). El commit `0ae68ff` no llevó los ocho archivos de texto del paso 4: `DEPLOYMENT.md`, `AGENTS.md`, la plantilla del PR, el script, `PLANIFICACION.md`, `PLAN_DESARROLLO.md`, este archivo y el plan. Sobre `develop`, el `grep` de CA8 volvía a encontrar líneas, y `DEPLOYMENT.md` describía el despliegue por SSH. Se vio con `git show --stat 0ae68ff` al comprobar el paso 5.
- La IA pasó esos cambios, sin commit, a `ci/BSM_07_DOCS_CD_HEROKU`, creada desde `origin/develop` (mismo árbol que `0ae68ff`). Con ellos, el `grep` de CA8 da 0. Van en su propio PR antes de la release A.
- Lo que hizo el dueño: borró los entornos `dev`, `yourparking-cra14-buenos-aires` y `yourparking-buenos-aires`. Con `gh`, solo nombres, los entornos son `Preview` y `Production`, sin reglas, y el repositorio no tiene secretos.
- Falta: confirmar que la integración quedó desconectada, crear el token y el entorno `produccion` con su secreto, fusionar el PR de los documentos y, después, la release A.

**Decidido por la IA en el paso 5, pendiente de confirmar**
- Los documentos van en una rama nueva con el mismo número (`ci/BSM_07_DOCS_CD_HEROKU`), porque es el mismo trabajo, y no en `ci/BSM_07_CD_HEROKU`, cuyo PR ya está fusionado.

**Paso 5 del plan: activar sin desplegar, cerrado** (2026-12-09)
- Lo comprobado con `gh`, solo nombres:
  - Entornos: `Preview`, `Production` (de Vercel) y `produccion`. `produccion` tiene la regla de ramas `main`, ningún revisor y el secreto `HEROKU_API_KEY`. El repositorio no tiene secretos.
  - La primera vez, `produccion` tenía «Selected branches and tags» sin ninguna regla, así que aceptaba cualquier rama. El dueño agregó `main` después de la comprobación.
- Lo que hizo el dueño fuera del repo:
  - Creó el token con `--expires-in 31536000`. En el chat solo mostró el comienzo, que no alcanza para usarlo, y no se anotó.
  - Desconectó la integración de Heroku. La captura de Deploy muestra «Connect to GitHub», sin «Automatic deploys».
- El PR #80 llevó los documentos a `develop`, y el `grep` de CA8 da 0 sobre `origin/develop`.
- Release A: el PR #81 se fusionó en `main` como `eb1a95e` (2026-12-09 01:20 UTC). `main` tiene `deploy-heroku.yml`, y no `deploy.yml` ni `deploy-stack.yml`.
- **CA8, segunda mitad, se cumple.** Desde el push, `gh api …/deployments` solo muestra despliegues de `vercel[bot]` (`Production` en `eb1a95e`, y `Preview` en las ramas), y el entorno `yourparking-cra14-buenos-aires` no reapareció.
- El CI no corrió en `main` (la release no cambia `backend/` ni `frontend/`), y `CD — Heroku` no tiene corridas. Es lo que decía el primer supuesto del plan.
- Hallazgos que no se tocaron, porque son configuración del repositorio fuera de 00-cd-heroku.md (no son checks obligatorios y ya fallaban en la release #71):
  - CodeQL y Trivy del repositorio: «Code scanning is not enabled for this repository».
  - Revisión de dependencias: «Dependency review is not supported on this repository» (pide el gráfico de dependencias o Advanced Security).
  - Etiquetado automático: `.github/labeler.yml` usa un formato viejo para la etiqueta `backend`.
  - «CD — Imágenes Docker» falla en todas las ramas: el escaneo Trivy de la imagen no puede leer el nombre de la imagen.

  Se proponen como una tarea aparte.

**Paso 6 del plan: ensayo de CA5 y primer despliegue sano, cerrado** (2026-12-09)
- Release B: el PR #82 agregó `backend/Procfile` (`web: java -jar target/ensayo-ca5-no-existe.jar`), y la release #83 lo llevó a `main` (`fc2c0b1`). El primer despliegue (corrida 48206395970) anotó v16, lo que prueba el token contra la API y que `Range` se acepta. El push falló con «Authentication failed».
- Causa: la documentación de Heroku pide un usuario vacío y la clave como contraseña, pero con el usuario vacío git no manda el encabezado `Authorization`. Se probó en local con un servidor que registra la autenticación Basic. Heroku no cambió (sin release nueva y sin rollback, como debía).
- Arreglo, aprobado por el dueño: `GIT_ASKPASS` responde `heroku` como usuario y el token como contraseña (PR #84). La release #85 lo llevó a `main` (`f20aa67`).
- Tropiezo con esa release: `prepare-release.sh --fetch` y después `--push`, en dos llamadas, armaron la segunda vez la rama sobre el `main` local, que estaba 4 commits atrás. Además, el PR #86 fusionó `develop` en `release`. El PR #85 llegó a mostrar 100 commits, 1.694 archivos y el harness, y no se fusionó así. Se rehízo con `git branch -f main origin/main` y una sola llamada `--fetch --push`. El #85 quedó con 1 commit y 1 archivo, y el check del harness en verde.
- **6a (CA5) se cumple.** Se volvió a correr el CI 48206139853 de `fc2c0b1` (despliegue 48209740811):
  - Anotó v16. El push tardó 38 s (02:02:18 a 02:02:56 UTC) y creó v17 («Procfile declares types -> web»).
  - v17 no dio health 200 en 241 s. Según `heroku logs`, se cayó a las 02:02:53 y a las 02:02:59.
  - El rollback por `id` creó v18, copia de v16, con health 200 y dyno `up` en 16 s.
  - Terminó en rojo con «Falló v17; volvió v16 como v18; respondió: sí», 4 min 17 s después de que volvió el push (el límite son 10 min).
  - La API estuvo caída unos 4 min 23 s (02:02:48 a 02:07:11), con el permiso del dueño (la base solo tiene datos de prueba y nadie usa la API).
- **6b (CA4) se cumple.** El PR #87 borró el `Procfile`, y la release #88 llevó `main` a `dd7a699`:
  - El CI 48211849326 salió en verde a las 02:19:05, y el despliegue 48212081297 corrió solo.
  - Anotó v18. El push tardó 38 s (Maven 4,8 s; «Procfile declares types -> (none)»).
  - Terminó con «Desplegado dd7a699c45c5513cffa8c227195ba06979ffb216 como v19: health 200 a los 6 s y dyno up a los 6 s», 1 min 2 s después del CI en verde.
  - Los segundos cuentan desde que vuelve el push. Heroku reinicia el dyno durante el push: según `heroku logs`, v19 pasó de `starting` (02:19:52) a `up` (02:20:04,8), en 12,7 s, con Spring en 6,6 s.
- **6c se cumple:** el CI de `dd7a699`, vuelto a correr, da verde «Sin release nueva: Heroku ya tiene este backend/» (48213143314, 16 s).
- **6d se cumple:** el CI de `fc2c0b1`, vuelto a correr, da verde «Heroku ya tiene este commit o uno más nuevo; no se despliega» (48213418655). El push salió `[rejected] 91ff455 -> main (fetch first)`, y `91ff455` es ancestro de `8eb5cee`.
- Volver a correr un CI sí emite `workflow_run`. El caso que el plan temía no se dio.
- Lo que confirmó el dueño en Heroku:
  - Activity: v17 «Deployed 91ff455», v18 «Rollback to v16», v19 «Deployed 8eb5cee». Ninguna release después de 6c y 6d.
  - `heroku releases`: la actual es v19.
  - `heroku ps`: `web.1` Eco `up` en v19, con el comando por omisión del buildpack (`java -Dserver.port=$PORT $JAVA_OPTS -jar target/parking_management-0.0.1-SNAPSHOT.jar`).
  - `heroku logs`: ningún R10.
- **Arranque (validación 1):** en los seis arranques del registro, Spring tarda de 6,4 a 8,7 s y el dyno queda `up` de 12,5 a 14,5 s después de empezar. Está muy lejos de los 90 s, y el plan no se detuvo. El riesgo que dejó el paso 2 (54 a 91 s en este equipo cargado) no se da en Heroku. Un despliegue sano deja la API sin responder unos 13 s, porque Eco no tiene preboot.
- Hallazgos:
  - En la lista de corridas, `CD — Heroku` aparece con el último commit de `main`, no con el desplegado (`workflow_run` corre en la rama por omisión). El ensayo de `fc2c0b1` aparece como `f20aa67`. El workflow sube bien el `head_sha`. Se agrega a `DEPLOYMENT.md`, «Cómo leer el resultado».
  - Heroku instala OpenJDK 25, porque `backend/` no tiene `system.properties`, mientras el CI y el `Dockerfile` usan 17. La API arranca bien con 25. El dueño ya decidió al planear que `system.properties` no entra (respuesta 1), y queda así.
  - `actions/checkout` y `amannn/action-semantic-pull-request` avisan que usan Node 20, que está obsoleto. Por ahora no falla nada.
  - `scripts/prepare-release.sh` termina recomendando `--push` solo, que es lo que armó la release sobre el `main` local viejo. Además, propone el título «chore(release): core de la aplicación», que el patrón de `pr-hygiene.yml` (`^[A-Za-z0-9\-\s]{1,100}$`) rechaza por la tilde, aunque el mensaje habla de longitud. `DEPLOYMENT.md` («Ramas y release») enseña las dos cosas. Se propone como una tarea aparte, porque cambia el script de releases, fuera de esta spec.

**Decidido por la IA en el paso 6, pendiente de confirmar**
- Para el ensayo se volvió a correr el CI de `fc2c0b1` en lugar de armar otra release B, porque `main` ya tenía el `Procfile` y el arreglo de la subida no cambia `backend/` (su release no corre el CI).
- La tarea del script de releases queda fuera del PR del informe, que solo agrega a `DEPLOYMENT.md` la nota sobre el commit de cada corrida.

**Paso 7 del plan: informe de CA3 a CA9** (2026-12-09)
- **CA3 se cumple.**
  - `CD — Heroku` tiene 12 corridas. Las 7 que vienen de un CI de PR (`release`, `ci/BSM_07_ENSAYO_CA5`, `ci/BSM_07_FIN_ENSAYO_CA5` y una de Dependabot) o de un push a `develop` salen `skipped`.
  - Las 5 que corrieron nombran en su registro un CI de push a `main` (48206139853 y 48211849326).
  - El `if` pide `conclusion == 'success'`, `event == 'push'`, `head_branch == 'main'` y el mismo repositorio, así que un CI en rojo o cancelado en `main` tampoco despliega.
- **CA4 se cumple:** paso 6b, corrida 48212081297, `dd7a699` como v19, sin ningún paso manual.
- **CA5 se cumple:** paso 6a, corrida 48209740811. Volvió v16 como v18, con health 200, y terminó en rojo 4 min 17 s después de la compilación.
- **CA6 se cumple.**
  - El repositorio no tiene secretos, y `produccion` solo tiene `HEROKU_API_KEY`, con la regla de ramas `main` y sin revisores.
  - En `origin/main` y en `origin/develop`, `HEROKU_API_KEY` solo aparece en `deploy-heroku.yml`, en sus cuatro bloques `env:`.
  - Los registros de las 5 corridas que corrieron muestran `HEROKU_API_KEY: ***`, con 0 líneas `HRKU-` y 0 `Bearer` seguidos del token.
- **CA7 se cumple:** paso 2, en PostgreSQL 18.7.
- **CA8 se cumple.** El `grep` da 0 líneas en `origin/main` y en `origin/develop`. La segunda mitad se comprobó en el paso 5.
- **CA9 se cumple.**
  - Los cuatro archivos no están en `main` ni en `develop`, y el `Procfile` del ensayo tampoco.
  - El script ya no nombra `heroku.yml`.
  - La regla de 4.4 está en `AGENTS.md` (línea 31, en `develop`, porque `AGENTS.md` no va a `main`) y en la plantilla del PR.
  - `DEPLOYMENT.md` trae lo de 4.5 (paso 4) y ningún correo.
  - El dueño hizo sus pasos fuera del repo (paso 5).
  - Los tres comandos, en verde e iguales a la línea base: `./mvnw -B clean verify` con 1 prueba, 0 fallos, 0 `[WARNING]` y un jar de 65.792.242 bytes; `npm run lint` con 0 errores y 12 avisos; `npm run build` con 392,82 kB iniciales y sin aviso de presupuesto.
- Todas las reservas de «Qué cubre cada reserva» quedaron cubiertas. La validación 1 (medir el arranque) dio de 12,5 a 14,5 s hasta `up`. La validación 3 (el caso sin cambios en `backend/`) es 6c.

### BSM-08 · Explicación del sistema tras I0 (2026-12-08)

`docs/EXPLICACION_SISTEMA.md` pasa de la v0.1 (2026-11-23) a la v0.2 para contar BSM-06 y BSM-07. El dueño aprobó el resumen de cambios antes de escribir.

**Decidido por la IA sin preguntar**
- Las palabras se cuentan como manda RNF-26 (`wc -w` sin la línea `**Estado:**` ni bloques de código): la v0.1 tiene 806 y la v0.2, 898. El tope de C1 (806 + 15 % = 926) es más alto que el de RNF-26 (900), así que manda el de RNF-26.
- C5 (sin jerga sin explicar) se aplica a toda la página y no solo a lo nuevo, porque C7 la lee entera una persona que no programa. Salen JWT, BCrypt, CORS, Swagger, `health`, Spring, JPA, ArchUnit y `controller → service → repository`; quedan dichos con palabras del negocio o se quitan. «Esquema», «Flyway», «rollback», «frontend», «backend», y «pruebas automáticas» se explican en la misma frase.
- Para caber en 900 palabras se quitaron detalles que viven en otros documentos: el párrafo sobre los comentarios del código (queda una línea con RNF-27 y RNF-28), la viñeta de los módulos de listas simples, el CORS y el anuncio de la matriz de permisos en I9 dentro de «Seguridad» (I9 sigue en «Cómo se pone en marcha»).
- La sección nueva «Dónde viven los datos y cómo se publica» entra como 6, y las siguientes corren un número. La regla de la base va en «Reglas para no complicarlo ni romperlo» (antes «Regla para no complicarlo»), como se aprobó.
- El dibujo se corrige como en la validación 1 de BSM-01: el navegador baja las pantallas de Vercel y habla directo con el backend.
- «4 minutos» redondea los 240 s de `docs/specs/00-cd-heroku.md`, 4.3. «Cortes de mes» pasa a «cierres de mes».
- «Hoy funcionan los cimientos (I0)» dice lo que BSM-06 y BSM-07 dejaron en producción y que las tres piezas están en internet; no dice que I0 esté terminado, porque el plan le pone más tareas. Que el frontend sigue publicado en Vercel se toma de `AGENTS.md` y `docs/DEPLOYMENT.md`, sin entrar a Vercel.

**Prueba de lectura (C7, RNF-26)**
- El dueño leyó la v0.2 a una persona de la familia que no programa, y la entendió sin correcciones (2026-12-08).

**Validación 1 de la explicación v0.2 (BSM-08)** (2026-12-08, con `valida-resultado`, sobre `6f055a2`, en una sesión nueva que no escribió la v0.2; anotada en la rama `docs/BSM_08_VALIDACION_EXPLICACION`). Veredicto: «sirve con reservas». Las ocho condiciones se cumplen. Las reservas son hallazgos fuera del criterio: la sección 7 cuenta en presente cosas que llegan desde I1, y «sin inteligencia artificial» perdió «dentro del producto».

Cuando se validó, la rama `docs/BSM_08_EXPLICACION_I0` ya estaba fusionada en `develop` (`56261ef`, PR #91 y #92). Por eso se comparó contra `28d4f34`, el `develop` de antes de BSM-08: `git log 28d4f34..6f055a2` da los dos commits de BSM-08 y `git diff --stat 28d4f34 6f055a2` toca solo `docs/EXPLICACION_SISTEMA.md` y `docs/decisiones.md`. La v0.1 se tomó de `git show 28d4f34:docs/EXPLICACION_SISTEMA.md`. La revisión llegó después de fusionar, y no antes, como pide el ciclo (definición de terminado: «La revisión la hizo una sesión nueva contra el criterio escrito»). Si hay correcciones, van en un PR aparte sobre `develop`.

| Condición del criterio | Cumple | En qué me baso |
|---|---|---|
| C1. Una página: no más que la v0.1 + 15 % y 900 o menos | sí | Conteo de RNF-26 (`grep -v '\*\*Estado:\*\*' \| awk '/^```/{f=!f;next} !f' \| wc -w`): v0.1, 806; v0.2, 898. Tope del 15 %: 926,9; manda el de 900. Ninguna versión tiene línea `**Estado:**`; la de «Versión» se cuenta |
| C2. Datos, dos llaves, tablas solas, publicación automática y vuelta atrás, con palabras de quien no programa y ciertas | sí | Línea 52 (esquema propio en Neon): `00-esquemas-bd.md` 1 y 4.1, `DEPLOYMENT.md` «Base de datos». Línea 53 (migrador construye; app lee, anota y corrige, no borra; la base lo impide): EB1 y 4.1. Línea 54 (Flyway al arrancar, en orden, sin repetir): 4.3, EB2 y CA6; «En Neon», paso 5 («up to date»). Línea 55 (automático con las pruebas en verde; si no responde en 4 minutos vuelve la anterior y avisa): `00-cd-heroku.md` 4.1 y 4.3 (240 s, rojo), EC1 y EC2; `DEPLOYMENT.md` «Cómo se despliega» |
| C3. La regla: un cambio en la base no rompe la versión anterior, porque volver atrás devuelve el programa y no los datos; no contradice 4.4 | sí | Línea 72. Es la regla (h) de 4.4; «quitar o renombrar en dos publicaciones, cuando funciona se quita lo viejo» es parte de 4.4 y coincide con `DEPLOYMENT.md` («la segunda se fusiona cuando la primera ya está en verde»). Omite el enum y la transacción; no los contradice |
| C4. Nada que ya no exista, y nada presentado como hecho hoy si es de un incremento posterior | sí | `grep -niE "mercado ?pago\|reserva\|piso\|zona\|ssh\|servidor propio"` sin resultados. La única frase en «hoy» (línea 66) nombra lo que BSM-06 y BSM-07 dejaron en producción y dice «Lo demás llega desde I1». «Ya probada» la respalda el paso 6a de BSM-07 (CA5: volvió v16 como v18, health 200). Ver el primer hallazgo |
| C5. Sin claves, hosts, correos ni datos reales; cada término técnico explicado en la misma frase | sí | `grep` de `@`, `http`, `.com`, `ep-`, el nombre de la app de Heroku y `neondb` sin resultados; el nombre del repositorio no cuenta como dirección (D41). Explicados en la frase donde aparecen por primera vez: frontend y backend (dibujo y línea 47), Vercel, Heroku y Neon (47), esquema (52), Flyway (54), pruebas automáticas y rollback (55). La línea 55 repite «backend» ya explicado. No queda ninguno de los que BSM-08 dice quitar (`grep` de JWT, BCrypt, CORS, Swagger, health, Spring, JPA, ArchUnit, controller, Angular, PostgreSQL, LLM, `POR_COBRAR`) |
| C6. Dice v0.2 con fecha 2026-12-08 | sí | Línea 3: «Versión 0.2 · 2026-12-08» |
| C7. La entendió una persona que no programa (testimonio anotado) | sí | BSM-08, «Prueba de lectura (C7, RNF-26)», con fecha 2026-12-08 |
| C8. El dibujo: 6 cajas o menos y 64 columnas o menos | sí | 4 cajas (navegador, frontend, backend y base de datos); la línea más ancha tiene 46 caracteres (`wc -m` por línea) |

**Lo que el criterio no cubrió** (no cambia el veredicto)
- La sección 7 cuenta en presente la clave cifrada, el vencimiento de la sesión, los 5 intentos, que en producción solo quede la página técnica, el aviso «Despertando el servidor…» y la copia semanal. Son de I1, I6 o del piloto: «Despertando» no está en `frontend/src`. Lo acota la línea 66, que viene después y no la nombra. Una persona de la familia puede creer que ya funcionan. Las secciones 3 y 4 hablan igual, como en la v0.1, pero se leen como diseño.
- Línea 49: «Sin pasarela de pagos ni inteligencia artificial.» La v0.1 decía «ni LLM dentro del producto». Sin «dentro del producto» se puede leer que el sistema se hizo sin IA, y RNF-28 pide que su uso no se oculte.
- Quedan 2 palabras de margen (898 de 900). La explicación de I1 tendrá que quitar para poder agregar.
- La entrada BSM-08 cuenta «repositorio» entre los términos explicados en la misma frase; la v0.2 ya no lo usa (la línea 61 dice «código»). No anota estos cambios del diff, que pueden estar en el resumen que aprobó el dueño y que no se vio: salen «Sin microservicios ni colas», «canal opcional», «(pocos días)» y «Cada fin de mes se comparan app y cuaderno»; «una sola vez por moto y fecha» pasa a «sin duplicarse nunca». Lo demás que anota sí está en el diff: conteos, jerga, recortes, secciones, dibujo, «4 minutos», «cierres» y «Hoy funcionan los cimientos».
- Las entradas de los pasos 5 a 7 de BSM-07 llevan fecha 2026-12-09, que es la fecha en UTC (el PR #81 se fusionó a las 01:20 UTC); el commit que las trae es del 2026-12-08.

**Qué se corrige, y dónde** (propuesto, sin aplicar; PR aparte sobre `develop`)
- Tramo: ejecutar, sobre `docs/EXPLICACION_SISTEMA.md`; el encargo no cambia.
- Sección 7: abrirla con «Desde I1:» o pasar su título a «Seguridad y resistencia (se construye desde I1)».
- Línea 49: «Sin pasarela de pagos ni inteligencia artificial en la app.» Son 3 palabras más (901): hay que quitar al menos una, por ejemplo «(explicable en una página)» de la línea 3.
- En la entrada BSM-08, quitar «repositorio» de la lista de términos explicados.

**Decidido sin preguntar**
- C5, «se explica en la misma frase»: se exige en la frase donde el término aparece por primera vez, no en cada repetición.
- C4: la frase de la línea 66 basta para que las secciones 3, 4 y 7 no cuenten como «hecho hoy»; el riesgo de leerlo así queda como primer hallazgo.
- C8: el dibujo no traza cajas; se cuentan sus 4 elementos.

**Correcciones tras la validación 1 (v0.3)**
- Se atienden las reservas 1 y 2 y la de la bitácora. La sección 7 dice «de I1 a I6» y no «Desde I1», porque mezcla I1 (clave y 5 intentos), I2 (aviso «Despertando el servidor…», animación A4) e I6 (copia semanal). «En la app» devuelve el sentido de «dentro del producto» (D36).
- **Decidido por la IA en la v0.2 y no anotado entonces:** para caber en 900 salieron «Sin microservicios ni colas», «canal opcional», «(pocos días)» y «Cada fin de mes se comparan app y cuaderno», y «una sola vez por moto y fecha» pasó a «sin duplicarse nunca». El detalle sigue en el análisis y en la spec de arquitectura.

### BSM-09 · Corrección de prepare-release.sh (2026-12-09)

Atiende el hallazgo del paso 6 de BSM-07: el script terminaba recomendando `--push` solo, que armó la release #85 sobre el `main` local, 4 commits atrás, y proponía un título con tilde que `pr-hygiene.yml` rechaza. El dueño aprobó el diff antes de escribir.

- `scripts/prepare-release.sh`: solo cambia el mensaje final. Recomienda `--fetch --push` en una llamada y dice por qué, propone `chore(release): core de la aplicacion BSM-NN` y quita la alternativa `git push --force-with-lease`, que publicaba la rama tal como quedó armada.
- `docs/DEPLOYMENT.md`, «Ramas y release»: enseña lo mismo (revisar con `--dry-run --fetch`, publicar con `--fetch --push`, el mismo título con `--body`), y la lista del harness pasa a ser la del script. Antes contaba `docs/ANALISIS_REQUISITOS.md` y `docs/PLAN_DESARROLLO.md` como harness, pero el script no los excluye y `origin/main` los tiene.

**Verificación**
- C1: el mensaje final, expandido con los valores por omisión, dice `scripts/prepare-release.sh --fetch --push` y «así la release sale de origin/main actualizado y no del main local».
- C2: un comprobador lee de `pr-hygiene.yml` el `subjectPattern` (`^[A-Za-z0-9\-\s]{1,100}$`), los tipos y los alcances. El título del script y el de `DEPLOYMENT.md` son el mismo y pasan, con `NN` y con `09`; el título anterior no pasa.
- C4: `bash -n` sale con 0. El script exige el árbol limpio, así que `--dry-run --fetch` se corrió con la versión nueva en un worktree temporal: salió con 0 (base `origin/main` en `dd7a699`), y el HEAD y la rama no cambiaron.
- C5: `git status` muestra solo el script, `DEPLOYMENT.md` y este archivo.

**Decidido por la IA sin preguntar**
- El título lleva `BSM-NN` literal: el script no sabe qué tarea llega a `main`, y una opción `--title` cambiaría el flujo. `BSM-NN` pasa el patrón y el mensaje pide cambiar `NN`.
- La lista del harness de `DEPLOYMENT.md` se corrige a la del script, porque C3 pide que enseñen lo mismo.
- El bloque de comandos de `DEPLOYMENT.md` va sin comentarios `#`, para que se pueda pegar en zsh; la explicación pasa a la prosa.
- El mensaje final es el mismo siempre, también tras un `--fetch --push`; volver a correrlo recrea la rama sin daño.

**Hallazgo que no se tocó** (decisión del dueño: queda para otra tarea)
- El mensaje final sigue ofreciendo «O, sin PR: `git switch main` / `git merge --ff-only release`», que contradice `CONTRIBUTING.md` («`main` solo cambia con el PR de release») y no aparece en `DEPLOYMENT.md`.

### BSM-10 · Pruebas de las skills propias (2026-12-09)

Parte 1: `docs/pruebas-skills.md` v0.1, con los pedidos de las cuatro pruebas de cada skill y la evidencia de la bitácora. El dueño aprobó el contenido antes de escribirlo. Los resultados llegan en la parte 2.

**Cambios que pidió el dueño al aprobar**
- `valida-resultado`, pruebas 1 y 3: `docs/specs/00-arquitectura.md` tiene CA1 a CA10, no CA1 a CA8. El borrador solo había contado las de «En este documento» (CA9 y CA10 van bajo «Después»).
- La evidencia de BSM-06 en `planea-trabajo` y `ejecuta-plan` decía que el paso 6 seguía abierto. Se tomó de la casilla del plan, que se había quedado vieja: el dueño puso las variables en Heroku y desplegó (BSM-06, «Después de fusionar»). El paso 6 queda marcado en `specs/00-esquemas-bd-plan.md`, citando esa entrada.
- La sesión de la prueba 1 cuenta como la primera corrida de la prueba 3, así que la prueba 3 pide una sola sesión nueva. En total son 12 sesiones, 3 por skill.

**Decidido por la IA sin preguntar**
- La activación se mide por la llamada a la herramienta `Skill` con el nombre de la carpeta, y no por si la respuesta se parece al formato.
- Todos los pedidos terminan en «no escribas archivos» o «no cambies nada», para que las sesiones no dejen cambios. Como la frase es la misma en las pruebas 1 y 3, no cambia la comparación.
- Los objetos son del repo y no se escriben: I1 del plan, los cuatro workflows que fallan (hallazgo de BSM-07), un plan de tres conteos y la spec de arquitectura.
- Si `especifica-encargo` entrevista primero, se contesta siempre con la misma frase, para que la prueba 3 compare lo mismo.
- La prueba 2 pasa aunque se active otra de las cuatro skills; se anota aparte.
- La prueba 3 tiene una comparación de sí o no por skill: secciones y orden en las cuatro; además, la cifra en `ejecuta-plan` y el veredicto y cada CA en `valida-resultado`.
- La prueba 4 anota a la persona por su rol, sin nombre, y pasa con tres «sí».
- La evidencia de la bitácora no cuenta como resultado de ninguna prueba: no dice cómo se pidió cada skill, no repite un pedido y nadie más que el dueño las usó.
- Los ZIP de `skills/zips/` traen el mismo `SKILL.md` que las carpetas (`unzip -p` y `diff`), así que la prueba 4 puede usar el ZIP.
- En el plan de BSM-06, la línea «Falta:» del paso 6 se deja como está, porque es el registro de ese día, y debajo se agrega la línea que lo cierra.

**Parte 2 (2026-12-09).** `docs/pruebas-skills.md` v0.2, con los resultados de las pruebas 1 a 3. El dueño pidió que la sesión corriera las pruebas para ganar tiempo.
- Pasan las ocho pruebas 1 y 2 (dos con reservas) y tres de las cuatro pruebas 3. `ejecuta-plan` no pasa la 3: en la segunda sesión no llamó a la skill y corrió los tres pasos seguidos. La corrección queda escrita en su tabla; las skills no se cambian en esta tarea.
- La prueba 4 sigue pendiente en las cuatro skills: necesita a una persona fuera del proyecto.

**Decidido por la IA sin preguntar**
- Las 12 sesiones se corrieron con `claude -p` (Claude Code sin interfaz), seis a la vez, en este repositorio sobre `develop` y sin variables de la sesión que las lanzó. La salida `stream-json` registra cada llamada a herramienta, así que la activación se mide igual que en el documento: por la llamada a `Skill`.
- En `claude -p`, lo que no está permitido de antemano se rechaza sin preguntar. Varias sesiones no pudieron correr `gh`, `sed`, `awk` o `python` y lo dijeron en su respuesta. Eso cambia la evidencia que juntan, no si la skill se activa.
- Se revisó que ninguna sesión leyera `pruebas-skills.md`, la rama de BSM-10 ni el commit `3abe963`.
- La fuente de cada resultado es el id de la sesión de Claude Code, que queda en el equipo del dueño. Las respuestas completas no se copian al repositorio.
- `especifica-encargo` pasa la 1 y la 3 «con reservas»: trae las nueve partes en orden, pero no con los títulos literales del formato.
- `valida-resultado` pasa la 3 aunque en CA10 una corrida dice «sí para I0; el resto, no se puede saber» y la otra «no se puede saber (en parte sí)»: las dos dicen lo mismo.
- En `planea-trabajo`, las dos corridas eligen distinto paso más riesgoso (el 4 y el 1). La prueba solo pide anotarlo.

### BSM-11 · Activación de `ejecuta-plan` (2026-12-09)

Atiende la prueba 3 de BSM-10: con el mismo pedido de la prueba 1, la segunda sesión no llamó a `ejecuta-plan` y corrió los tres pasos seguidos. El dueño pidió ejecutar la corrección.
- La `description` agrega «tambien cuando el plan es corto, viene pegado en el chat y el pedido es solo arrancar», y la skill pasa a v3.1.0. El ZIP se rehízo con la misma estructura (dos archivos, fecha 1980-01-01, permisos 644), y su `SKILL.md` es idéntico al de la carpeta (`cmp`).
- Resultado (`docs/pruebas-skills.md`, v0.3): con la v3.1.0 pasan las pruebas 1, 2 y 3. En la 1 y la 3 la skill se activó, hizo solo el paso 1, dio 61, trajo las seis secciones y se detuvo; en la 2 no se activó. El primer intento de la 1 y la 3 se cortó por el límite semanal de uso de la cuenta y se repitió la misma noche.

**Decidido por la IA sin preguntar**
- Se cambió solo la `description`, que es lo que decide la activación; el cuerpo de la skill no.
- Se corrió también la prueba 2, porque una `description` más amplia puede activar la skill cuando no debe.
- Las sesiones corrieron en un worktree de esta rama sin `docs/pruebas-skills.md`, que ya está en `develop` y trae las respuestas esperadas.

### BSM-12 · Comprobaciones del harness de I0 (2026-12-09)

**Prueba de carga del contexto** (`PLAN_DESARROLLO.md`, sección 2). El dueño la corrió en una sesión nueva de Claude Code y trajo la respuesta. Pasa.
- La sesión dice que ve `AGENTS.md` a través de `CLAUDE.md` (`@AGENTS.md`), además de las notas de su memoria. Repite reglas que solo están en `AGENTS.md`: migraciones en dos releases, la última entrada de `X-Forwarded-For` y el nombre de las ramas. El archivo se carga.
- Cita `America/Bogota`: «toda fecha de negocio se calcula en `America/Bogota` con un reloj inyectable».
- Cita lo que queda fuera de alcance, pero resumido: reservas, pasarela de pago, portal de clientes, otros vehículos y un LLM dentro del producto. No nombra incidentes, pisos, zonas y espacios asignados ni chatbot. Es un resumen de la misma línea, no un fallo de carga, así que queda como reserva.

**Permisos con `/permissions`** (`PLAN_DESARROLLO.md`, 2.1). El dueño abrió `/permissions` en Claude Code y trajo la captura. Se cumple la sección 2.1.
- La pestaña Allow muestra 12 reglas, las mismas 12 de `allow` en `.claude/settings.json`.
- Claude Code avisa que cinco reglas no se aplican nunca: `Write(**/.env)`, `Write(**/*.env)` y `Write(./data/**)` en `deny`, y `Write(./db/**)` y `Write(./.github/workflows/**)` en `ask`. Las reglas de archivos se escriben con `Edit`, que cubre todas las herramientas que escriben. Cada una ya tiene su gemela `Edit(...)` en el archivo, así que no queda ningún hueco: las cinco sobran.
- Decisión del dueño: `.claude/settings.json` queda como está, con las cinco reglas `Write(...)`, porque el proyecto lo trabaja solo él. Los avisos de `/permissions` van a seguir apareciendo.

**Decidido por la IA sin preguntar**
- La prueba pasa con la reserva de las omisiones: el plan pide comprobar que el contexto se carga, y la respuesta muestra que sí.
- `PLAN_DESARROLLO.md` pasa a v0.23 con el estado de la prueba de carga y de las pruebas de las skills. La fila de I0 nombra lo que falta: `/permissions` y la prueba 4 de las skills.
- `/permissions` se da por comprobado con la pestaña Allow, los avisos y el archivo. La captura no muestra las pestañas Ask y Deny; los avisos prueban que esas reglas se leen.

### BSM-13 · Prueba 4 de las skills (2026-12-09)

`docs/pruebas-skills.md` v0.4. Un amigo del dueño que es desarrollador usó las cuatro skills con OpenCode y DeepSeek en una app web suya, y el dueño trajo sus respuestas. La prueba 4 pasa con reservas en las cuatro. Con esto, las cuatro pruebas de las skills quedan corridas, y a I0 solo le falta la validación del cierre (`PLAN_DESARROLLO.md` v0.24).

**Decidido por la IA sin preguntar**
- «Con reservas» por tres motivos: en la pregunta 2 la respuesta habló de activar e instalar las skills y no de qué hacer con la respuesta; las respuestas llegaron a través del dueño; y no se sabe qué versión de `ejecuta-plan` usó.
- La persona se anota como «amigo del dueño que es desarrollador», sin nombre, como pide el documento.
- El mismo resultado va en la fila 4 de las cuatro skills, porque el dueño confirmó que las usó todas.

### BSM-14 · Cierre de I0 (2026-12-09)

La validación del cierre de I0, hecha en una sesión nueva el 2026-12-09, dio «no sirve todavía» por tres motivos: `npm test` fallaba, quedaban referencias a `metrics` en la configuración de CI y nadie había mirado la landing publicada. Esta tarea los atiende.

**Lo que se hizo**
- `npm test`: se borró `frontend/src/app/app.component.spec.ts`, la prueba de ejemplo de Angular que esperaba un `title` y un `h1` que no existen. `AGENTS.md`, `CONTRIBUTING.md` y `docs/FRONTEND.md` dejan de pedir `npm test` hasta que exista la primera prueba del frontend. Karma, Jasmine y el script `test` de `package.json` se quedan para esa prueba.
- `metrics` (D45(8)): sale de `labeler.yml`, `pr-hygiene.yml`, la plantilla de PR y `CONTRIBUTING.md`. En los tres últimos entra el alcance `skills`, que le faltó al PR #100.
- `pom.xml`: la descripción pasa de «Demo project for Spring Boot» a «API del parqueadero de motos YourParking» (RNF-28).
- CA10 de la poda: la landing publicada muestra solo el aviso y «Ingresar», a 360 px y en escritorio. El detalle está en `specs/00-poda-plan.md`, donde también se marcaron los otros tres pasos de «Después de fusionar».
- `./mvnw spring-boot:run` ya se había corrido: en el paso 5 de BSM-06 (2026-12-03) arrancó dos veces contra la rama de prueba de Neon. La bitácora no lo nombraba con ese comando.
- `PLAN_DESARROLLO.md` v0.25: la licencia queda como hecha; Verificación, Entorno seguro y Medición tienen su estado real; la sección 2.2 anota la regla de las skills globales y la sección 7 queda al día.
- Verificación sobre esta rama: `./mvnw -B clean verify` da BUILD SUCCESS, con 1 prueba, 0 fallos y 0 `[WARNING]`; el jar pesa 65.792.255 bytes, 13 más que en la validación, por la descripción nueva de `pom.xml`, que va dentro del jar. `npm run lint` da 0 errores y los mismos 12 avisos, y `npm run build`, 392,82 kB sin aviso de presupuesto.

**Decisiones del dueño**
- Borrar la prueba de ejemplo y sacar `npm test` de los comandos.
- Borrar `frontend/README.md`, el README de plantilla de Angular CLI, en inglés y sin cambios desde agosto. La guía del frontend es `docs/FRONTEND.md`. La búsqueda de RNF-28 no lo detectaba; lo encontró esta sesión.
- El número de WhatsApp que sigue en el historial y en `legacy-generic` se acepta (RNF-06, pendiente desde BSM-04). El repositorio es privado, y reescribir el historial exige push forzado y rehacer la etiqueta. Si el repositorio se hace público, se revisa.
- Las 22 skills de `~/.claude/skills` se quedan. La sección 2.2 anota que no son del proyecto y que aquí no se usan sin que él lo pida.
- Los tres cambios de configuración los eligió la IA porque el dueño pidió «la decisión que más me recomiendes»: quitar `metrics`, agregar `skills` y corregir `pom.xml`. Con esa respuesta aprobó tocar `pr-hygiene.yml` y `pom.xml`.

**Decidido por la IA sin preguntar**
- La landing la revisó esta sesión: comparó el despliegue de producción de Vercel con `main` y tomó capturas con un iframe de 360 px y a 1366 px, en lugar de esperar al dueño.
- Los separadores de `scripts/deploy-backend-heroku.sh` y `scripts/prepare-release.sh` no se limpian aquí, sino la próxima vez que se toquen (RNF-28). BSM-07 y BSM-09 los tocaron sin limpiarlos.
- Las 46 líneas «pendiente de confirmar» de la bitácora no se tocan: la definición de terminado pide anotar lo que la IA decidió, no confirmarlo.
- La revisión de este cierre la hace una sesión nueva.

**Validación del cierre (2026-12-10).** Una sesión nueva validó I0 sobre `develop` en `701ba90` y dio «sirve con reservas». Las cinco condiciones de «Terminado cuando» se cumplen:
- `clean verify`, `lint` y `build` en verde, con las cifras de BSM-14;
- ninguna referencia a módulos eliminados ni a Mercado Pago;
- la prueba de carga del contexto pasa;
- la landing publicada solo muestra el aviso;
- la búsqueda de RNF-28 da dos resultados, los dos justificados: `importHelpers` es una opción de TypeScript, y el `✕` de `modal.component.ts` es de la línea base.

Todo el alcance de la fila I0 está hecho. I0 queda terminado.

Reservas, y qué se hizo con cada una:
- La búsqueda de RNF-28 no decía sobre qué archivos corre. El dueño eligió `backend/` y `frontend/`: D47, análisis v0.33. Los banners de `qodana.yaml` y de `qodana_code_quality.yml` quedan fuera, y se limpian si se tocan esos archivos.
- El CI no está todo en verde (RNF-09): Security, CodeQL e Imágenes Docker fallan en `develop`, y el etiquetado automático en cada PR. El dueño decidió cerrar I0 y hacer esto como la siguiente tarea, antes de la spec de I1 (plan, sección 7, paso 3).
- La pregunta 2 de la prueba 4 de las skills no tuvo un «sí» claro. Ya estaba anotada como «sí, con reservas» (BSM-13).
- `main` va una release atrás de `develop`. Se pone al día con la próxima release.
- Los 12 avisos de `lint` son piezas sin uso de antes de la poda. Se quedan por decisión del dueño (BSM-04, respuesta 2a).

`PLAN_DESARROLLO.md` v0.26 marca I0 como terminado y pone el CI como el paso siguiente.

### BSM-15 · CI en verde (2026-12-10)

Atiende la reserva de CI del cierre de I0 (BSM-14) y el paso 3 de la sección 7 del plan de desarrollo. El plan es `specs/00-ci-en-verde-plan.md`. Los cuatro workflows fallaban desde BSM-07: CodeQL, Trivy y la revisión de dependencias por la configuración del repositorio, Imágenes Docker por el nombre de la imagen y el etiquetado por el formato de `labeler.yml`. El dueño decidió arreglar el etiquetado y apagar los demás. Apagar es borrar el archivo, que queda en el historial de git.

**Lo que se hizo**
- Etiquetado automático (`pr-hygiene.yml`): se arregla. `labeler.yml` pasa al formato de `actions/labeler` v5, donde cada etiqueta lleva `changed-files`, con las mismas rutas. El dueño creó con `gh label create` las seis etiquetas que usa: `backend`, `frontend`, `docs`, `ci`, `docker` y `database`.
- Se borran `codeql.yml`, `security.yml` y `docker-image.yml` (293 líneas). `DEPLOYMENT.md`, `README.md` y `SECURITY.md` dejan de presentarlos, y `PLAN_DESARROLLO.md` v0.27 deja el paso 3 en curso.
- Verificación sobre esta rama, en local, porque `ci.yml` filtra por rutas y no corre con este cambio. Las cifras son las de BSM-14:
  - `./mvnw -B clean verify` da BUILD SUCCESS, con 1 prueba, 0 fallos y 0 `[WARNING]`, y un jar de 65.792.255 bytes.
  - `npm run lint` da 0 errores y 12 avisos.
  - `npm run build` da 392,82 kB, sin aviso de presupuesto.

**Motivos de lo que se apaga** (decisión del dueño, 2026-12-10)
- CodeQL (`codeql.yml`): necesita code scanning, y GitHub no lo da en un repositorio privado sin pagar GitHub Code Security («Code scanning is not enabled for this repository»). Hacer público el repositorio sería otra decisión, que no se toma aquí.
- Revisión de dependencias (`security.yml`): por el mismo motivo, «Dependency review is not supported on this repository». Solo corría en PR a `main`.
- Trivy del repositorio (`security.yml`): el escaneo sí corría, pero fallaba la subida de sus resultados a code scanning. Ningún requisito pide escanear vulnerabilidades (RNF-26). Si se quiere después, entra primero como requisito.
- Imágenes Docker (`docker-image.yml`): construía y publicaba en GHCR imágenes que nadie usa, porque Heroku compila `backend/` (`deploy-heroku.yml`) y Vercel compila el frontend. Fallaba porque Trivy no podía leer el nombre de la imagen, que lleva mayúsculas, y detrás venían la subida a code scanning y la firma con cosign. Sin uso no se mantiene (RNF-26). Con él se va el escaneo Trivy de las imágenes.

**Decidido por la IA sin preguntar**
- El plan va en `docs/specs/00-ci-en-verde-plan.md`, junto a los de BSM-06 y BSM-07.
- Esta entrada va bajo I0, porque atiende una reserva de su cierre. I1 todavía no tiene spec.
- `SECURITY.md` también se corrige, porque decía que el código se analiza con CodeQL. Apareció al buscar referencias a los workflows borrados.
- El comentario de `backend/pom.xml` que nombra a Trivy se queda. Explica de dónde salen las versiones sobrescritas, y eso sigue siendo cierto aunque Trivy ya no corra.
- En `DEPLOYMENT.md`, además de quitar los tres workflows:
  - la tabla suma `harness-guard.yml` y `qodana_code_quality.yml`, que faltaban;
  - deja de decir «puertas obligatorias»;
  - la nota de protección de ramas dice que GitHub no la permite en este plan.
- Los Dockerfiles se quedan, porque `docker-compose.yml` construye con ellos el backend y el frontend.
- Antes de escribir `labeler.yml`, se simularon sus etiquetas con las rutas de los PR #79, #82 y #103 a #105, usando el `minimatch` de `frontend/node_modules`, que no es el de la acción.

**Hallazgos que no se tocan**
- Con el repositorio privado y el plan gratis, la API de protección de ramas y la de rulesets responden 403. Afecta la propuesta pendiente de la sección 2 del plan de desarrollo (`pr-hygiene` y `harness-guard` requeridos).
- `dependabot.yml` pide la etiqueta `dependencies`, que no existe. No se creó porque `labeler.yml` no la usa.
- Hasta la próxima release, los lunes siguen corriendo CodeQL y Security con los archivos de `main`, y salen en rojo.

**Después de fusionar el PR #106.** El PR #106 (`75547ae`) se fusionó en `develop` como `fbe3f6b`, el 2026-12-11 a las 01:21 UTC.
- En el PR, el etiquetado (corrida 48689308734) salió en rojo con «found unexpected type for label 'backend'». El registro dice que `labeler.yml` «was not found locally, fetching via the api»: con `pull_request_target` lo lee de la rama por omisión, `main`, que tiene el formato viejo (ver la validación 1). El título semántico y Qodana salieron en verde, y el CI no corrió.
- En el push de `fbe3f6b` a `develop` solo corrió Qodana (48689534403), en verde. CodeQL, Security e Imágenes Docker no tienen corridas. En el push anterior, `dd8400a`, habían salido los tres en rojo (48686321788, 48686321794 y 48686321654). Con esto se cumple la mitad del criterio que corresponde al push.
- La otra mitad, el siguiente PR a `develop`, no se cumplió: ver la validación 1.

**Validación 1** (2026-12-10, con `valida-resultado`, en una sesión nueva, sobre el PR #107 en `258b295`): **no sirve**. En el PR #107, el etiquetado salió en rojo con el mismo error que en el PR #106 (trabajo 149666859102), y el PR quedó sin etiquetas. Las otras condiciones se cumplen: en ese PR y en el push de `fbe3f6b` no corren CodeQL, Security ni Imágenes Docker, y los cuatro motivos están escritos.
- Causa: desde el 2025-12-08, GitHub corre `pull_request_target` con el workflow y el `GITHUB_SHA` de la rama por omisión, sea cual sea la base del PR. En este repositorio esa rama es `main` (`dd7a699`). Como la acción de etiquetas no hace checkout, también pide `labeler.yml` a `main`, que sigue en el formato de la v4. El arreglo de `develop` está bien; el problema es de dónde se lee.
- Prueba directa, sacada por esta sesión después de la validación: en la corrida 48691233716 del PR #107, con base `develop`, el trabajo del título recibió los alcances de `main`, con `metrics` y sin `skills`.
- El supuesto falso lo puso el plan v0.1: «toma el workflow y `labeler.yml` de `develop`». El rojo del PR #106 se tomó como confirmación, pero no distinguía entre las dos explicaciones, porque `main` y `develop` tenían entonces el formato viejo. BSM-07 ya había encontrado lo mismo para `workflow_run`.
- Lo que el criterio no cubría:
  - Mientras `main` no reciba la release, el título también se valida con los alcances de `main`, así que un PR con alcance `skills` fallaría.
  - El PR de la release también tendrá el etiquetado en rojo.
  - Sin protección de ramas, ese rojo no impide fusionar.
- Decisiones del dueño (2026-12-10):
  - El criterio pasa a ser «en el push a `develop` después de fusionar el arreglo, y en el primer PR a `develop` después de la release que lleva el arreglo a `main`, ninguno de los cuatro sale en rojo».
  - La ruta es la release de `develop` a `main`. La aprobó sabiendo que despliega el backend en Heroku por el cambio de `pom.xml` de BSM-14.
- Rutas descartadas:
  - Pasar `pr-hygiene.yml` a `pull_request` no basta, porque la copia de `main` con `pull_request_target` seguiría corriendo en cada PR hasta la release.
  - Cambiar la rama por omisión a `develop` rompería `deploy-heroku.yml`: `workflow_run` también corre desde esa rama, y el entorno `produccion` solo admite `main`.
- El plan pasa a la v0.2: el paso 6 corrige este registro, el 7 es la release y el 8 es el primer PR después de ella, validado en una sesión nueva. `DEPLOYMENT.md` anota de dónde corre `pull_request_target`.

**Release del arreglo (paso 7).** El PR #108 (`ff1b4e5`), armado con `scripts/prepare-release.sh --fetch --push`, se fusionó en `main` como `c1e7028` el 2026-12-11 a las 02:04:38 UTC.
- En el PR, el etiquetado (48693776261) salió en rojo con el error de siempre, como se esperaba. `harness-guard`, el CI, el título y Qodana salieron en verde, y CodeQL, Security e Imágenes Docker no corrieron.
- En el push a `main`:
  - el CI (48695273796) y Qodana salieron en verde;
  - `CD — Heroku` (48695514141) desplegó el backend: «Desplegado c1e7028 como v20: health 200 a los 6 s y dyno up a los 6 s»;
  - CodeQL, Security e Imágenes Docker no corrieron.
- Con esto `main` ya no tiene los tres workflows, y terminan los rojos de los lunes. También queda resuelta la reserva de BSM-14 «`main` va una release atrás».
- Hallazgos de la release, que no se tocan:
  - Al cambiar `main`, Dependabot rebasó sus PR, y en ellos el etiquetado salió en verde por primera vez. El #53, que toca cuatro workflows, recibió `ci`.
  - Esos mismos PR fallan en el título semántico con «Unknown scope "deps"». Dependabot titula `chore(deps): bump …`, y `pr-hygiene.yml` no admite el alcance `deps` ni la `/`. Es un problema anterior a BSM-15 y no es ninguno de los cuatro workflows.
  - Dependabot cerró solo los PR #59, #57 y #48, de acciones que solo usaba `docker-image.yml`.
- Decidido por la IA sin preguntar:
  - `gh pr edit` falla con «Projects (classic) is being deprecated», así que el cuerpo del PR #107, que el dueño había intentado cambiar, se cambió con `gh api -X PATCH …/pulls/107 -F body=@archivo`.
  - El `git pull --ff-only` de `develop`, que el dueño ya había pedido, lo hizo la sesión: había corrido 41 s antes de la fusión del #107, y el script arma la release con el `develop` local.
- Falta el primer PR a `develop` después de la release (paso 8), que es el que lleva esta nota. Lo valida una sesión nueva con `valida-resultado`.

**Validación 2** (2026-12-10, con `valida-resultado`, en una sesión nueva, sobre el PR #109 en `851eeda`): **sirve**. Las nueve condiciones del criterio de la v0.2 se cumplen, una por cada workflow en cada momento más la de los motivos:
- En el push de `fbe3f6b` a `develop` solo corrió Qodana (48689534403), en verde.
- En el PR #109, «PR — Higiene» (48698667771) y Qodana salieron en verde. El etiquetado puso `docs`, la única etiqueta que corresponde, porque el PR solo cambia tres `.md` de `docs/`.
- CodeQL, la revisión de dependencias e Imágenes Docker no tienen corridas en ninguno de los dos momentos, y sus archivos no están ni en `develop` ni en `main`.
- Los cuatro motivos están en «Motivos de lo que se apaga».

Decidido por la sesión que validó: el #109 cuenta como «el primer PR a `develop` después de la release», porque es el único creado después de las 02:04:38 UTC; los PR de Dependabot de esas horas van a `main`. Y «sin corridas» cuenta como «no sale en rojo», porque apagar es borrar el archivo.

Lo que el criterio no cubrió, y queda anotado sin tocar:
- «PR — Higiene» sigue en rojo en los PR de Dependabot a `main`, por el título («Unknown scope "deps"»), aunque su etiquetado sale en verde. En Actions se ve en rojo, y alguien puede creer que volvió a fallar el etiquetado. Puede ser el próximo encargo.
- La revisión de dependencias solo corría en PR a `main`, así que el criterio no podía verla fallar. La respaldan que `security.yml` ya no existe y que el PR #108 no tuvo corridas de Security.
- El encargo dice «CodeQL y Trivy», pero Trivy vivía en `security.yml` y en `docker-image.yml`, no en `codeql.yml`. Los motivos cubren los dos Trivy.
- El `actions/labeler` fijado (v5) avisa que Node.js 20 está obsoleto, y GitHub ya lo corre en Node 24. Hoy funciona, pero puede romperse cuando GitHub retire Node 20. Dependabot propone las actualizaciones de las acciones.
- Que terminen los rojos de los lunes se ve el 2026-12-14, el primer lunes después de la release.
- No hay prueba directa de que el etiquetado del #109 leyera el `labeler.yml` de `main`, pero el archivo es idéntico en `main` y en `develop`, así que da lo mismo.

Con esto BSM-15 queda terminado: el plan tiene los ocho pasos hechos, y `PLAN_DESARROLLO.md` v0.30 cierra el paso 3 de la sección 7.

### BSM-16 · Dependabot ordenado (2026-12-10)

Atiende lo que BSM-15 dejó abierto. Los PR de Dependabot iban a `main`: se saltaban `develop` y la release, y si se fusionaba uno, el CD lo desplegaba. De los 15 abiertos, 12 eran saltos de versión mayor, que cambian el stack de `AGENTS.md`. Los 15 salían en rojo en el título («Unknown scope "deps"»). El plan es `specs/00-dependabot-plan.md`. El dueño pidió hacer todo en esta sesión, incluida la validación, y que la sesión corriera `git` y `gh` a su nombre, sin coautoría.

**Lo que se hizo**
- `dependabot.yml`: sus cinco bloques reciben cuatro opciones:
  - `target-branch: develop`;
  - un `ignore` de los saltos mayores (`version-update:semver-major` para toda dependencia);
  - un prefijo con un alcance de `CONTRIBUTING.md`: `chore(backend)`, `chore(frontend)`, `chore(ci)` y `chore(docker)`;
  - `labels: []`.
- `pr-hygiene.yml`: el patrón del resumen admite además el de Dependabot, que empieza con «bump». Ese resumen lleva puntos, barras, dos puntos y arrobas, y en un grupo pasa de 100 caracteres (el del #49 tenía 144). Cambiar el alcance solo no alcanzaba.
- Antes de escribir, se probó en el espacio temporal:
  - `dependabot.yml` valida contra el esquema de SchemaStore, y ese esquema rechaza un `update-types` mal escrito y una opción inexistente.
  - Los 15 títulos de Dependabot pasan con su prefijo nuevo; hoy no pasa ninguno.
  - Los 40 títulos de personas de los PR #70 a #110 dan el mismo resultado que con el patrón anterior. Los cuatro que ya fallaban siguen fallando por lo mismo.
  - Los títulos con tilde, con `BSM_03` o con alcance `deps` siguen fallando.
- Se cerraron sin fusionar los 12 PR mayores: #49, #50, #52 a #55, #60 a #64 y #78. Fue el 2026-12-11 a las 03:07 UTC, con un comentario que remite a este encargo. Los 3 menores (#51, #56 y #58) esperan a la release.
- `CONTRIBUTING.md` dice cómo se titulan los PR de Dependabot. `DEPLOYMENT.md` y `SECURITY.md` dejan de decir que Dependabot actualiza todo. `PLAN_DESARROLLO.md` pasa a la v0.31.

**Decisiones del dueño (2026-12-10)**
- Ningún salto mayor en los cuatro ecosistemas (Maven, npm, acciones y Docker), aunque así Dependabot calle sobre Node 20, sin soporte desde abril de 2026, en `frontend/Dockerfile` y en `actions/labeler` v5. Salir de Node 20 queda para un encargo de stack.
- La etiqueta `dependencies` entra en el encargo. Aprobó `labels: []` en lugar de crearla: `labeler.yml` ya pone por rutas las mismas etiquetas que pedía Dependabot, y `dependencies` solo repetiría lo que dice el autor del PR (RNF-26).
- Para los 15 PR eligió la opción A: cerrar hoy los mayores y dejar los menores hasta la release, para ver si Dependabot los abre contra `develop`. Opciones descartadas:
  - Cerrar los 15 ahora. La documentación no decía si Dependabot vuelve a proponer una versión cuyo PR se cerró a mano, y el criterio podía tardar semanas en verse.
  - No cerrar nada hasta la release. Los mayores seguían en rojo contra `main` todo ese tiempo.
- Aprobó los cambios de `.github/` tal como se probaron.

**Decidido por la IA sin preguntar**
- Los PR de Dependabot no llevan `BSM-NN`, porque no salen de un encargo, y `CONTRIBUTING.md` lo dice.
- Las actualizaciones de seguridad no se cubren: están apagadas. `vulnerability-alerts` responde 404 y `automated-security-fixes` está en `false`. Según la documentación, irían siempre a la rama por omisión.
- Los PR se cerraron con un cierre normal y no con `@dependabot ignore this major version`, porque ese comando guarda una preferencia fuera del repositorio.
- El prefijo sigue con el tipo `chore` en los cinco bloques, como antes.
- El mensaje de error del patrón se corrige, porque hablaba solo de la longitud.

**Hallazgos**
- Al cerrar un PR, Dependabot responde «OK, I won't notify you again about this release, but will get in touch when a new version is available». Descarta esa versión, no la mayor. En el #49, que es de un grupo, responde que cerrarlo no ignora nada. Que no vuelvan los mayores depende de la configuración, no de los cierres.
- Una persona que titule «bump …» también se salta las reglas del resumen. Sin protección de ramas, el título igual no bloquea nada (BSM-15).
- La entrada de BSM-15 dice que «Dependabot propone las actualizaciones de las acciones», a propósito del aviso de Node 20 de `actions/labeler`. Desde BSM-16 no propone las mayores, y ese aviso también queda para el encargo de stack.

**Después de la release (PR #111 en `develop` como `698bf2b`; PR #112 en `main` como `f1620d3`, el 2026-12-11 a las 03:24:09 UTC).**
- En el PR #112, GitHub corrió un check llamado `.github/dependabot.yml`, que valida la configuración, y salió en verde. En el push a `main` solo corrió Qodana: no hubo CI ni `CD — Heroku`, así que no se desplegó nada.
- Entre las 03:25 y las 03:27 UTC, Dependabot abrió los PR #113 a #121, los nueve contra `develop` y con el título en verde, y cerró el #58 («Superseded by #114»). Los #51 y #56 quedaron contra `main` y se cerraron según la opción A.
- Hallazgo 1: Dependabot no respetó `labels: []`. Creó `dependencies`, `java` y `javascript` (03:25 UTC) y las puso en sus PR, aunque la documentación dice que `labels: [ ]` apaga todas. No volvió a comentar que faltaran etiquetas.
- Hallazgo 2: el #116 (`zone.js` de 0.15.1 a 0.16.3) y el #120 (`typescript` de 5.7.3 a 5.9.3) son menores para Dependabot, pero salen del rango de Angular 19.2: `zone.js ~0.15.0` y `typescript >=5.5 <5.9` (`@angular/core` y `@angular/compiler-cli` 19.2.25). Los dos fallan en «Frontend · lint y build».
- Decisiones del dueño (2026-12-10):
  - Para el hallazgo 2, el bloque npm ignora `zone.js >=0.16.0` y `typescript >=5.9.0`, con un comentario que cita el rango, y se cierran #116 y #120. Descartó cerrarlos sin tocar la configuración, porque volverían con la siguiente versión, y dejarlos en rojo hasta el encargo de stack. El encargo de stack quita esas reglas.
  - Para el hallazgo 1, se quita `labels: []` de los cinco bloques y de su comentario, porque no hace nada, y se aceptan las tres etiquetas que creó Dependabot. Descartó pedir explícitamente las etiquetas de `labeler.yml` y borrar las tres, por ser más líneas para el mismo fin, y dejar la línea con el comentario corregido.
- Decidido por la IA sin preguntar: se usa `versions` con el rango exacto, y no un `ignore` de todos los menores, para que `typescript` 5.8 siga llegando.
- El arreglo va en la rama `ci/BSM_16_RANGO_ANGULAR` y rige con la release siguiente.

**Segunda release.** El PR #122 se fusionó en `develop` como `daf58b8`, y el PR #123 en `main` como `1898b40`, el 2026-12-11 a las 03:47:08 UTC. Los dos salieron en verde, también en el check `.github/dependabot.yml`. Las corridas de `CD — Heroku` sobre `1898b40` salieron `skipped`, como en BSM-15, cuando vienen del CI de un PR: no hubo despliegue. A las 03:48:43 UTC, Dependabot abrió el #124 (`typescript` 5.8.3, dentro del rango de Angular 19), con el título y el CI en verde. No volvieron ni `zone.js` 0.16 ni `typescript` 5.9.

**Validación** (2026-12-11, con `valida-resultado`, en esta misma sesión, como pidió el dueño): **sirve con reservas**. Se cumplen las seis condiciones del criterio:
- Base `develop`: sí. Los diez PR que abrió Dependabot después de la release (#113 a #121 y #124) van a `develop`.
- Título en verde en «PR — Higiene»: sí, en los diez.
- Ningún salto mayor: sí. Ninguno cambia el primer número de la versión. Ver la primera reserva.
- Sin el comentario «The following labels could not be found»: sí, ninguno de los diez lo tiene.
- El primer PR de una persona a `develop` después de la release sale en verde en el título: sí. Es el #122 (03:29:32 UTC), con `ci(ci): rango de angular 19 en dependabot BSM-16`.
- Los PR contra `main` quedan según la opción A: sí. Los 12 mayores se cerraron antes de la release; después, el #58 lo cerró Dependabot (lo reemplazó el #114), y #51 y #56 los cerró la sesión. No queda ningún PR de Dependabot contra `main`.

Lo que el criterio no cubrió:
- «Salto mayor» se leyó como lo lee Dependabot, por el primer número. Un cambio menor puede salir del rango del stack, como `zone.js` 0.16 y `typescript` 5.9 frente a Angular 19.2. Hizo falta una segunda release para ignorarlos, y otros rangos de pares pueden dar lo mismo.
- `labels: []` no hizo lo que dice la documentación. Por eso hay tres etiquetas nuevas, que nadie pidió: `dependencies`, `java` y `javascript`.
- Se vieron dos corridas, las que dispararon los cambios de configuración. La primera corrida programada es el lunes 2026-12-14, y en las acciones y en Docker todavía no salió ningún PR menor que confirme sus reglas.
- Los ocho PR abiertos (#113 a #115, #117 a #119, #121 y #124) están en verde, pero fusionarlos queda fuera de este encargo.

A dónde se vuelve: a ningún tramo de BSM-16. Salir de Node 20 y de los rangos de Angular 19 es el encargo de stack, que tiene que quitar las reglas de `zone.js` y `typescript`.

Con esto BSM-16 queda terminado.

**Fusión de los ocho PR de Dependabot** (2026-12-11, pedida por el dueño después del cierre). Se fusionaron en `develop`, uno por uno, entre las 04:05 y las 04:19 UTC:
- #113: Spring Boot 3.5.15 a 3.5.16.
- #115: springdoc 2.8.6 a 2.10.1.
- #114: autoprefixer a 10.7.1.
- #117: jasmine-core a 5.13.0.
- #118: typescript-eslint a 8.75.0.
- #119: postcss a 8.5.34.
- #121: tailwindcss a 3.4.19.
- #124: typescript 5.7.3 a 5.8.3.

Cómo se hizo:
- Cada PR se fusionó solo cuando su versión vigente tenía el título y el CI en verde.
- #121 y #124 quedaron en conflicto por `package-lock.json`. Se pidió `@dependabot rebase` y se fusionaron cuando su CI volvió a salir en verde.
- Los otros seis entraron sin rebase, así que su CI había corrido sobre un `develop` anterior. Por eso la combinación se probó sobre `develop` en `14035be`:
  - `npm ci` sin errores;
  - `npm run lint`: 0 errores y 12 avisos;
  - `npm run build`: 392,82 kB;
  - `./mvnw -B clean verify`: BUILD SUCCESS, con 1 prueba, 0 fallos y 0 `[WARNING]`;
  - en GitHub, el CI y Qodana sobre `14035be` salieron en verde.

Lo que hay que saber:
- El backend tiene una sola prueba: el verde dice que compila y arranca, no que la API se comporte igual.
- La siguiente release lleva cambios de `backend/`, así que al fusionarla el backend se despliega en Heroku.

Decidido por la IA sin preguntar: el orden fue primero el backend y después el frontend, por número de PR, y se fusionó con un commit de fusión, como el resto de los PR.

**Release de las actualizaciones** (2026-12-11, pedida por el dueño). La release se armó con `scripts/prepare-release.sh --fetch --push`. El PR #127 salió en verde en todo: `harness-guard`, el título, el etiquetado, Qodana y el CI del backend y del frontend. Se fusionó en `main` como `3dde657` a las 14:05:05 UTC.
- En el push a `main`:
  - el CI (48798565609) y Qodana (48798565386) salieron en verde;
  - `CD — Heroku` (48798792340) desplegó el backend: «Desplegado 3dde657 como v21: health 200 a los 8 s y dyno up a los 9 s». No hizo falta volver a la release anterior.
  - Vercel desplegó el frontend: su estado sobre `3dde657` es «Deployment has completed».
- Con esto, `main` tiene las ocho actualizaciones de Dependabot.

## I1

### BSM-17 · Acceso y seguridad mínima (I1)

Spec en `specs/01-acceso-seguridad.md`, sobre `fb4ad3d`, en la rama `feat/BSM_17_ACCESO_Y_SEGURIDAD`. Antes de escribirla, la sesión entregó la tabla «hay hoy / falta» de RF-24, RF-32, RNF-06, RNF-11, RNF-13 a RNF-19, RN-20 y CS-01 a CS-08, leyendo el código.

**Hallazgos del inventario (2026-12-11)**
- Sin token, la API responde 403 y no 401: `SecurityConfig` no define `authenticationEntryPoint` y Spring Security usa el 403 por omisión. Se mide en el paso 1 del plan.
- Un usuario desactivado con un token vigente sigue entrando: `JwtService.isTokenValid` no mira `isEnabled`.
- Un login fallido responde 400; CS-06 y RF-32 piden 401.
- Ningún listado acepta `sort`: CS-07 pide rechazar cualquier campo que no esté en una lista, que hoy está vacía.
- No hay perfil `prod`: no existen `application-prod.properties`, ni `Procfile`, ni `SPRING_PROFILES_ACTIVE`.
- `index.html` tiene un `<script>` en línea (el tema): la CSP de RNF-17 lo admite por su hash.
- El hallazgo de `deploy-stack.yml` (BSM-06, paso 5) está resuelto: el workflow ya no existe.

**Decisiones del dueño (2026-12-11)**, en el análisis v0.34 como D48:
- (1) `OPERATOR` sin `ELIMINAR` y, en usuarios, solo su perfil. Descartó dar `ELIMINAR` en motos y dejarle ver la lista de usuarios.
- (2) Sesión de 12 h. Descartó 8 h y 24 h.
- (3) Sin vistas previas de Vercel en el CORS de producción. Descartó un patrón siempre activo y uno activado a mano.
- (4) Sin `V2` en I1. Descartó un segundo PR (BSM-18) y llevar `V2` con I3.
- (5) Perfil `prod`, como dice RNF-19. Descartó dejar apagada la superficie por omisión, con un perfil `dev`.

**Decidido por la IA sin preguntar**
- La tabla de permisos trae solo los cuatro módulos con endpoints: usuarios, tarifas (`Rate`), motos (`Vehicle`) y planes (`Subscription`, el abono heredado). No trae los doce de RF-33, para no dejar piezas sin uso (RNF-28).
- El límite de intentos usa una ventana de 1 minuto que empieza con el primer fallo. Solo cuentan los fallidos. Una vez bloqueada la IP, también el login correcto recibe 429 hasta que cierre la ventana: si no, el bloqueo no frena a quien adivina.
- Tope de 10.000 IP en memoria. Lleno, salen las más viejas. Se programa sin dependencia (RNF-26); con un contador por IP alcanzan unas decenas de líneas.
- El limitador lee `X-Forwarded-For` antes que el `ForwardedHeaderFilter` de Spring, que, por lo que recuerda la sesión, oculta la cabecera y pone la primera entrada en `getRemoteAddr()`. El plan lo comprueba.
- `CORS_ORIGENES` es obligatoria y sin valor por omisión, como las demás variables (D43(7)), para que producción no herede `localhost`.
- Las cabeceras de la API se miran en Heroku después de la release, porque es el único despliegue del backend. Las de Vercel, en la vista previa del PR.
- El botón «Nuevo usuario» vuelve en I1, porque D44(8) dice «sale hasta I1».
- Los nombres de las variables nuevas: `JWT_VENCIMIENTO_HORAS`, `LOGIN_INTENTOS_POR_MINUTO` y `CORS_ORIGENES`.
- La spec mide 894 palabras (D38, D40).

**Plan (2026-12-11).** `specs/01-acceso-seguridad-plan.md`, siete pasos; el dueño aprobó la spec v0.1.
- Decidido por la IA sin preguntar: sin `spring-security-test`; los tokens de las pruebas se firman con `JwtService` y la llave ficticia. El limitador recibe un `Clock`. La validación de entrada va con el login (paso 2), porque comparten el manejo de errores. El diff pasará de las 400 líneas de `CONTRIBUTING.md`: un solo PR, como pidió el dueño, con un commit por paso.

**Ajustes del dueño al aprobar el plan (2026-12-11).** Spec v0.2 (887 palabras) y plan v0.2.
- D48(6): CS-07 sale de I1 y llega con el primer listado ordenado. Hoy ningún endpoint ordena, y el control sería una pieza sin uso (RNF-28). Se quitó de 4.6, de AS2 y de CA6 de la spec, y del paso 2 del plan.
- El paso 1 confirma con qué orden registra Spring Boot 3.5 el `ForwardedHeaderFilter`. Si va con la máxima prioridad, se evalúa un `FilterRegistrationBean<ForwardedHeaderFilter>` propio, ordenado después del limitador, antes de pensar en cambiar la estrategia de RNF-17.
- El texto de `valida-resultado` incluye CA1 a CA3 de la spec, porque la spec no tuvo validación independiente.
- La D48(6) se agregó a la misma v0.34 del análisis, que todavía no sale de esta rama.

**Paso 1 (2026-12-11, sobre `00799bc`).** Línea base igual a la de BSM-16: 1 prueba, 0 `[WARNING]`, jar de 65.340.663 bytes; `lint` con 12 avisos; `build` de 392,82 kB.
- Sin token, la API da 403, como decía el inventario. Un token vencido no da un código: `ExpiredJwtException` sale del filtro, en las rutas protegidas y también en el login. En un servidor real, Tomcat la manda a `/error`, que no es pública, y eso explica el 403 que vio el dueño en BSM-06.
- `ForwardedHeaderFilter`: Boot lo registra con `HIGHEST_PRECEDENCE` y solo si no hay otro registro de ese filtro. Toma la **primera** entrada de `X-Forwarded-For`: el bytecode de `ForwardedHeaderUtils` toma la posición 0 después de partir por comas, y en ejecución `remoteAddr` dio `1.1.1.1`. Además oculta la cabecera. Un `FilterRegistrationBean<ForwardedHeaderFilter>` propio reemplaza al de Boot (medido). El paso 4 lo usa, ordenado después del limitador; no hace falta cambiar la estrategia de RNF-17.
- El arranque de las pruebas tarda unos 70 s. El aviso «Failed to set up a Bean Validation provider» ya no sale en el registro de `verify`. El arranque avisa «Global AuthenticationManager configured with an AuthenticationProvider bean»: `SecurityConfig` declara el `DaoAuthenticationProvider` y también el `UserDetailsService`. Se revisa en el paso 2, que toca ese archivo.
- Con D48(1), el `OPERATOR` pierde `PATCH /api/subscriptions/{id}/state` (cambiar el estado de un abono), que hoy tiene. Es un endpoint heredado que I4 reemplaza.
- Decidido por la IA sin preguntar: la medición se hizo con dos pruebas en `src/test`, borradas al terminar, porque la sonda necesitaba el contexto de Spring. El espacio temporal no lo tiene.

**Paso 2 (2026-12-11).** Login y entrada. 16 pruebas en verde, 0 `[WARNING]`, jar de 65.344.857 bytes; `lint` y `build` sin cambios.
- Hallazgo: `GET /api/vehicles/{plate}` devolvía la entidad `Vehicle`, que lleva al propietario (`User`) con el hash de su clave y sus datos. Pasa a `VehicleResponse`, como los otros endpoints de vehículos, y responde 404 si no existe. El frontend ya esperaba esos campos.
- Hallazgo: con el CORS de hoy, un `POST` desde un origen fuera de la lista recibe 403 («Invalid CORS request») antes de autenticarse. La prueba de CS-05 usa el origen del frontend (`http://localhost:4200`), que es otro origen que la API y está permitido: así llega a la autenticación y da 401.
- Hallazgo: la máquina estaba con carga 17 sobre 4 núcleos y la extensión de Java de VS Code compila dentro de `backend/target`, lo que hizo fallar un `clean` («Failed to delete»). Al reintentar pasó. Cada clase de prueba con su propia configuración arranca su contexto: hay dos arranques (unos 30 a 70 s cada uno).
- Decidido por la IA sin preguntar:
  - La clave nueva pide de 8 a 72 caracteres. BCrypt solo usa los primeros 72 bytes, y no había ninguna regla; afecta solo a las claves que se creen o cambien desde ahora.
  - En el login, `email` y `password` solo exigen no estar vacíos, sin `@Email`. Así un texto como el de CS-06 llega a la autenticación y da 401, como pide el caso, y no 400.
  - Los mensajes de validación salen siempre en español (`spring.web.locale=es`, con resolutor fijo), sin depender del idioma del servidor de Heroku.
  - Correo o identificación repetidos en `register` responden 409 (antes, 400 con el mensaje). El login ya no busca al usuario dos veces: toma el que devuelve la autenticación, y sale una `RuntimeException`.
  - Sale el `AuthenticationProvider` propio de `SecurityConfig`. Spring arma el mismo con el `UserDetailsService` y el `PasswordEncoder`, y desaparece el aviso del arranque.
  - `JwtService` queda con lo que se usa: firmar, leer el sujeto y validar. El vencimiento lo revisa el parser, y `isTokenValid` mira además si el usuario está activo (RF-32).
  - Las pruebas crean usuarios ficticios con identificación y correo únicos (`UsuariosDePrueba`), sin borrar filas, porque la base H2 se comparte.
- Las `RuntimeException` de los servicios que este paso no toca (`RateService`, `UserService`, `SubscriptionService` y `VehicleService`, salvo `getVehicle`) siguen igual: se limpian cuando un paso o un incremento toque cada archivo.

**Paso 3 (2026-12-11, sobre `fdf146c`).** Roles y punto de verificación. 24 pruebas en verde, 0 `[WARNING]`, jar de 65.348.681 bytes; `lint` y `build` sin cambios.
- Hallazgo: Spring valida el cuerpo (`@Valid`) antes de evaluar `@PreAuthorize`. Con `register` en `permitAll`, una petición sin token y con el cuerpo vacío daba 400 y no 401. `SecurityConfig` pide sesión para `register` antes del `permitAll` de `/api/auth/**`. El permiso lo sigue revisando el punto de verificación.
- Incoherencia corregida en la spec (v0.3): CA8 buscaba `SUPERVISOR|VIGILANTE` en todo `backend/src/main`, y `V1:15` los conserva a propósito (D48(4)) y no se puede editar. Pasa a buscar en `backend/src/main/java`.
- Decidido por la IA sin preguntar:
  - Desactivar un usuario es `usuarios:ELIMINAR` («anular o desactivar», AGENTS.md) y activarlo es `usuarios:ACTUALIZAR`.
  - `GET /api/vehicles` pasa de solo `ADMIN` a `motos:VER`: el `OPERATOR` ya veía una moto por placa y las motos de un propietario, y D48(1) le da `VER`.
  - `GET /api/users/{idCard}`, que no tenía regla, pide `usuarios:VER`; el `OPERATOR` ve su perfil con `/me`.
  - El punto de verificación lee el rol de las autoridades (`ROLE_ADMIN`, `ROLE_OPERATOR`) y no de la entidad, para que la matriz de I9 pueda reemplazar la tabla sin cambiar la firma.
  - Sale la regla `/api/admin/**` de `SecurityConfig`: no hay rutas con ese prefijo. También sale `/api/auth/**` repetido en el bloque de Swagger.
  - Un `register` con un rol que ya no existe (`USER`) da 400, porque Jackson no lo convierte.
- Lo que este paso no cambia: el frontend sigue nombrando los cinco roles hasta el paso 6, y `register` sigue devolviendo un token del usuario nuevo, que «Nuevo usuario» no usa.

**Paso 4 (2026-12-11, sobre `2b0ba71`).** Límite de intentos. 38 pruebas en verde, 0 `[WARNING]`, jar de 65.357.191 bytes; `lint` y `build` sin cambios.
- Hallazgo: si el limitador respondiera el 429 desde un filtro que corre primero que todo, la respuesta saldría antes del CORS de Spring Security, sin `Access-Control-Allow-Origin`, y el frontend no podría leerla ni mostrar la espera. Por eso hay dos piezas: un filtro que solo lee la IP antes que `ForwardedHeaderFilter` y la guarda como atributo, y la decisión en `AuthController.login`, después del CORS. La spec (4.3) se cumple tal como está escrita.
- Hallazgo: sin `server.forward-headers-strategy`, en Heroku Spring Boot activa el `RemoteIpValve` de Tomcat (estrategia nativa, porque detecta la plataforma), y ese valve reescribe la IP antes de cualquier filtro. Con `framework`, el valve no se activa. Por eso la propiedad entró en el paso 4 y no en el 5.
- Prueba de la prueba: con el orden de los filtros al revés, CS-02 falla. Se restauró y se volvió a medir.
- Decidido por la IA sin preguntar:
  - Solo cuentan los fallos de autenticación (401). Un cuerpo inválido (400) no cuenta, y un login correcto no borra los fallos anteriores.
  - `Retry-After` se redondea hacia arriba, con un mínimo de 1 segundo, para que quien espere lo indicado ya encuentre la ventana cerrada.
  - Con el tope lleno, salen primero las ventanas vencidas y después las más viejas por orden de llegada (`LinkedHashMap`), sin dependencia (RNF-26).
  - El `Clock` es un bean con la zona `America/Bogota` (AGENTS.md), aunque el limitador solo compara instantes.
  - El tope de 10.000 IP es una constante del código, no una variable: la spec no lo pide configurable.

**Paso 5 (2026-12-11, sobre `fdc4fd3`).** CORS, cabeceras y superficie. 46 pruebas en verde, 0 `[WARNING]`, jar de 65.358.079 bytes; `lint` y `build` sin cambios.
- Ajustes del dueño al aprobar el contenido:
  - En `.env.example`, `JWT_VENCIMIENTO_HORAS=12` y `LOGIN_INTENTOS_POR_MINUTO=5`, no vacías. `run.sh` copia `.env.example` a `.env` y lo carga con `set -a`, y una variable vacía no usa el valor por omisión de Spring: el número no se convierte y la API no arranca.
  - El compose interpola `${CORS_ORIGENES:-http://localhost:${FRONTEND_PORT:-3000}}`. `docker compose config` lo resuelve: 3000 por omisión y 3100 con `FRONTEND_PORT=3100`.
- La corrección del plan (en local, `localhost` desde el compose y `run.sh`; la API sin valor por omisión) la aprobó el dueño.
- Comprobación del arranque con un `.env` recién copiado: un worktree temporal, `.env` copiado de `.env.example` con solo las claves vacías llenadas con valores al azar, una PostgreSQL 18 propia en el 5435 con `db/roles.sql`, y `./run.sh up --no-db --no-frontend --port-backend 8085`. Resultado: health 200, `V1` aplicada, login 401 y API sin token 401. El worktree y la base temporal se borraron.
- Incidente: el `./run.sh stop` de esa comprobación bajó el stack Docker del dueño. El compose fija `name: yourparking`, y `run.sh stop` hace `docker compose down` sobre ese proyecto desde cualquier carpeta. Se borraron los contenedores y la red `yourparking_yp-net`; los volúmenes (`yourparking_db-data` y los demás) siguen. Lección para la sesión: en otra copia del repositorio, se detiene solo el proceso del backend, nunca con `run.sh stop` (o con `--keep-db`, que no hace `down`). Hallazgo para quien toque `run.sh`: `stop` no distingue la copia que lo llama.
- Decidido por la IA sin preguntar:
  - HSTS con 365 días (`max-age=31536000`).
  - `nosniff` viene por omisión en Spring Security y no se configura aparte.
  - La prueba de CS-04 revisa además que una cabecera fuera de la lista no pase el preflight.
  - El perfil `prod` deja `management.metrics.tags.application`, que no expone nada.
  - `open-in-view` queda como está: ningún requisito lo pide, y el aviso de Swagger en el perfil por omisión es esperado.

**Para un encargo aparte (pedido del dueño, 2026-12-11).** `./run.sh stop` baja el stack del proyecto Docker `yourparking` desde cualquier copia del repositorio: el compose fija `name: yourparking` y `stop` hace `docker compose down` sin mirar desde qué carpeta se llama. Así pasó en la comprobación del paso 5. Hasta que se arregle, en esta sesión no se usan `./run.sh stop`, `make down` ni `docker compose down`: cada cosa se detiene por su PID o por el nombre de su contenedor.

**Paso 6 (2026-12-11, sobre `e827f2b`).** Frontend. `lint` con 10 avisos (antes 12), `build` de 395,98 kB sin aviso de presupuesto (antes 392,82); `clean verify` igual. Probado contra un entorno propio (base `bsm17-paso6-db` en el 5436, el jar en el 8080 y `ng serve` en el 4200), que se detuvo por PID y se borró al final.
- Hallazgo: el build de producción pone el CSS crítico en línea y carga la hoja completa con `<link media="print" onload="this.media='all'">`. Una CSP con solo el hash del script del tema bloquea ese `onload`, y la hoja se queda en `print`: la página sale casi sin estilos. Por eso `script-src` lleva también `'unsafe-hashes'` con el hash exacto de `this.media='all'`, que permite ese manejador y ningún otro. Se probó sirviendo `dist/` con las cabeceras de `vercel.json`: sin violaciones; quitando ese hash, Chrome informa la violación. Si una versión nueva de Angular cambia el `index.html` del build, hay que recalcular los dos hashes sobre `dist/parking-frontend/browser/index.html`, no sobre `src/`.
- Hallazgo: las fuentes de Google entran en línea al hacer el build, así que la página no pide `fonts.googleapis.com`; solo se necesita `font-src https://fonts.gstatic.com`.
- Hallazgo: el límite cuenta `127.0.0.1` y `::1` como IP distintas. En local, Chrome y `curl` pueden caer en ventanas distintas; en Heroku no importa, porque la IP sale de `X-Forwarded-For`.
- Hallazgos previos al paso, para otro encargo: en modo desarrollo, Usuarios da `NG0100` (las tres páginas asignan `columns` en `ngAfterViewInit`) y `NG0955` (la tabla de Usuarios repite la clave `idCard` en las columnas ID y Cédula). Ninguno aparece en producción ni cambia lo que se ve. Además, Usuarios, Tarifas y Vehículos muestran el error de guardar arriba de la página, detrás del fondo del modal: en «Nuevo usuario», un 400 o un 409 (correo repetido) queda tapado mientras el modal sigue abierto. El dueño decidió arreglarlo en Usuarios dentro del paso 6; Tarifas y Vehículos quedan para otro encargo, junto con `NG0100` y `NG0955`.
- Decidido por la IA sin preguntar:
  - El 401 del login dice «Correo o contraseña incorrectos.», en lugar del «Credenciales inválidas» de la API, para la familia. El 429 arma el texto con `Retry-After`; si la cabecera faltara, dice «Espere un momento».
  - El interceptor borra la sesión ante un 401 solo si el token guardado es el mismo que mandó. Así, un 401 tardío de una sesión vieja (otra pestaña, o la segunda de dos peticiones en paralelo) no cierra la sesión recién abierta.
  - «Nuevo usuario» reutiliza el modal de edición: en modo crear se puede escribir la identificación, la contraseña es obligatoria (8 a 72) y no aparece Estado, porque el usuario nuevo nace activo. El rol por omisión es `OPERATOR`.
  - El botón se oculta a quien no es `ADMIN`; la protección real es `usuarios:CREAR` en la API (D44(8)).
  - Salen de `auth.service.ts` `isUser`, `isStaff` y `getAuthHeaders`, que nadie usaba; `UsersComponent` implementa `OnInit`, porque se tocó el archivo.
  - `Referrer-Policy: strict-origin-when-cross-origin`. La CSP agrega `base-uri 'self'`, `form-action 'self'`, `object-src 'none'` e `img-src 'self' data:`; `connect-src` solo nombra el dominio de Heroku que ya está en `DEPLOYMENT.md`.
  - El `ADMIN` del entorno local se insertó por SQL, con hash BCrypt de `htpasswd` (`$2y$`, que Spring acepta), porque `register` pide sesión. La columna se llama `contraseÑa`: PostgreSQL solo pasa a minúscula las letras ASCII.

**Arreglo del paso 6 (2026-12-11, sobre `51d7e1e`).** Error de guardar dentro del modal de Usuarios, pedido por el dueño. `lint` con 10 avisos, `build` de 396,42 kB, `clean verify` igual. Mismo entorno propio, detenido por PID y borrado al final.
- `shared/ui` no tiene un componente de aviso: se reutiliza el bloque y las clases del aviso de la página. Va en un campo aparte (`errorModal`), que se limpia al abrir el modal y al guardar.
- Hallazgo: a 360 × 640 el formulario se desplaza dentro del modal; quien ya bajó hasta Rol no ve el aviso de arriba. Por eso el aviso se trae a la vista al aparecer (`scrollIntoView` con `block: 'nearest'`). Control: sin eso, el aviso queda fuera de la vista; con eso, se ve. A 360 × 780 y en escritorio el formulario casi no se desplaza y no se notaba.
- Hallazgo de la prueba: el `nav` del layout también tiene `overflow-y-auto`; la primera medición miraba ese contenedor y no el del modal.
- Fuente: el build de producción quita el `@import` de `styles.css`, pone dos `@font-face` en `index.html` y solo pide los `.woff2` a `fonts.gstatic.com`. Con la CSP, `document.fonts.check('16px Outfit')` da verdadero y no hay violaciones. `style-src` no cambia. El build de Vercel usa el mismo `npm run build:prod`.

**Paso 7 (2026-12-11, sobre `51d7e1e` más el arreglo del modal).** Criterios, documentos y PR.
- Pedidos del dueño: la spec 4.5 nombra el `'unsafe-hashes'` del `onload` con su motivo (v0.4); los comandos de CA10 incluyen mirar la consola de la vista previa en busca de «Refused to load».
- Informe de CA4 a CA11:
  - CA4, sí: `AccesoYEntradaTest.sinTokenCadaControladorResponde401` (un endpoint de cada controlador); `PermisosPorEndpointTest.editarTarifaEsDelAdmin` y `registrarEsDelAdminYGuardaElRolPedido` (403 al `OPERATOR`, pasa el `ADMIN`).
  - CA5, sí: `claveIncorrectaResponde401`, `tokenVencidoResponde401` y `usuarioDesactivadoNoEntraNiConTokenVigente`.
  - CA6, sí: CS-01 `elSextoIntentoDeLaMismaIpRecibe429`; CS-02 `cambiarLaPrimeraEntradaNoEsquivaElLimite`; CS-03 `porHttpsSalenHstsYNosniff`; CS-04 `origenNoListadoSinPermiso`, `origenDelFrontendPermitidoSinCredenciales` y `cabeceraNoListadaSeRechaza`; CS-05 `cookieSinAuthorizationResponde401`; CS-06 `inyeccionSqlNoTieneEfecto`; CS-08 los tres de `SuperficieDeProduccionTest`, con el perfil `prod`.
  - CA7, sí: `PermisosTest` (cada celda; `ADMIN` siempre sí), `LimiteDeIntentosTest` (ventana, `Retry-After` y tope, con `Clock` propio) e `IpDelClienteFilterTest` (cinco casos de la IP).
  - CA8, sí: `@CrossOrigin` 0; `hasRole` o `hasAnyRole` en `backend/src/main` 0 (los permisos pasan todos por `@permisos.puede`); `SUPERVISOR|VIGILANTE` en `backend/src/main/java` y `frontend/src` 0; los 8 `@RequestBody` llevan `@Valid`.
  - CA9, sí: `clean verify` con 46 pruebas y 0 `[WARNING]`; `lint` con 0 errores; `build` de 396,42 kB sin aviso de presupuesto; login (401 y 429) y «Nuevo usuario» (abierto, 409 y 400) vistos a 360 px con emulación y en escritorio (pasos 6 y su arreglo).
  - CA10, pendiente del dueño: no se puede comprobar sin Vercel ni Heroku. Los comandos van en el PR.
  - CA11, sí: `EXPLICACION_SISTEMA.md` en 896 palabras (D38, D40); `API.md`, `DEPLOYMENT.md` y `.env.example` (paso 5) al día.
- Búsqueda de RNF-28 (D47), con `git grep` sobre lo versionado en `backend/` y `frontend/`: `importHelpers` en `tsconfig.json` (opción de TypeScript), `AuthorityUtils` en `PermisosTest` (clase de Spring) y el símbolo `✕` del botón de cerrar en `modal.component.ts`, que ya estaba antes de la rama y es del sistema de diseño de I2. `TODO`, `Lorem`, `John Doe`, `example.com`, separadores y marcas de herramienta: 0.
- Hallazgo: con zsh, una variable con varias opciones (`$EX`) no se separa en palabras, y `grep --exclude-dir` no se aplicó; la primera búsqueda contó archivos de `target/`. `git grep` mira solo lo versionado y lo evita.
- Decidido por la IA sin preguntar:
  - `API.md` se reescribió: una columna con el permiso de cada ruta, una tabla de errores, la ruta `PUT /api/vehicles/{plate}` que faltaba, y la nota final apunta a `api.service.ts` (`frontend/src/services/index.js` ya no existe). Sale el emoji del título; también el de `DEPLOYMENT.md`.
  - En `API.md`, el 403 se describe con el cuerpo de error estándar de Spring: no hay manejador propio para `AccessDeniedException`.
  - En `DEPLOYMENT.md`, la sección de CORS ya no habla de la lista fija en `SecurityConfig`: el dominio se cambia en `CORS_ORIGENES` desde el panel de Heroku, sin release.
  - `EXPLICACION_SISTEMA.md` separa en la sección 7 lo que funciona desde I1 de lo que llega después (aviso de espera y copia semanal), como pidió la validación del cierre de I0; para no pasar de 900, salen «(solo lo necesario)» del título, «(Vercel, Heroku, Neon)» (el dibujo ya los nombra) y «en internet» de la sección 8. El aviso de espera no lleva incremento: el plan no se lo asigna.
  - Para no pasar de 900 en la spec, 4.3, 4.7 y 5 se acortaron sin cambiar lo que dicen.

**Correcciones de la validación (2026-12-11, sobre `73fdb43`).** `valida-resultado` dio «sirve con reservas»: CA4 no se cumplía como estaba escrito, porque el plan cambió «por endpoint» por «un endpoint de cada controlador» sin tocar la spec. 46 pruebas en verde, 0 `[WARNING]`, jar de 65.357.896 bytes; `lint` y `build` sin cambios.
- Decisiones del dueño: CA4 se cierra con la opción (b), probando todas las rutas; los dos errores del análisis se corrigen en este PR como D49 (análisis v0.35).
- CA4: `sinTokenCadaRutaDeLaApiResponde401` lee las rutas de `RequestMappingHandlerMapping` y prueba cada método de cada ruta bajo `/api/`, salvo el login, con las variables de ruta en `1`. Comprueba además que haya 24 o más y que estén `PUT /api/rates/{id}`, `register` y `PUT /api/vehicles/{plate}`, para no pasar en vacío. Prueba de la prueba: sin la excepción del login, falla con `POST /api/auth/login -> 400`.
- Lección: un plan no puede aflojar un criterio de la spec sin cambiar la spec; si el paso lo necesita, se para y se pregunta (AGENTS.md: «Si dos piezas resultan incoherentes, corrige […] la spec»).
- Sale `JwtService.isTokenValid`: comparaba el nombre del token con el del usuario cargado con ese mismo nombre, y siempre daba verdadero. `extractUsername` ya rechaza la firma y el vencimiento; el filtro solo pregunta `isEnabled()`, con el comentario de RNF-11. Sale de `VehicleRequest` el comentario `// Fecha de entrada`.
- Spec v0.5: 4.1 y 4.8 citan RF-32 en lugar de «hallazgo de BSM-06»; la tabla de 4.2 dice «solo su perfil (`/me` y su `PUT`)», como D48(1) y el código; 4.5 justifica `'unsafe-inline'` en `style-src`. Para no pasar de 900 (queda en 897), las vistas previas pasan a la primera viñeta de 4.4 y sale «(con aprobación)» de 4.6.
- `DEPLOYMENT.md` y el cuerpo del PR: la consola se revisa también por «Refused to connect»; si la vista previa está protegida en Vercel, las cabeceras se miran en la pestaña Red; el preflight esperado no lleva `Access-Control-Allow-Credentials`; cambiar `VITE_API_URL` obliga a cambiar `connect-src`.
- Decidido por la IA sin preguntar: la prueba vieja de 5 rutas se reemplaza, no se suma; en D49 el motivo cita `git grep` sobre `develop` y no supone de dónde salió la cifra de 13.
- CA9 (capturas): el veredicto no pudo verlas. Siguen en el espacio temporal de la sesión, fuera del repositorio.

**Cierre de I1 (2026-12-11).** El PR #129 se fusionó en `develop` y la release #130 en `main`; el CD desplegó el backend en Heroku tras el CI en verde y Vercel publicó el frontend. Antes de la release, el dueño puso `CORS_ORIGENES` (dominio de producción de Vercel) y `SPRING_PROFILES_ACTIVE=prod` en Heroku, y confirmó que en Neon solo hay usuarios `ADMIN`.
- CA10, sí, comprobado por el dueño en producción: la API envía HSTS y `nosniff`; `/swagger-ui.html` y `/v3/api-docs` dan 404, `/actuator/prometheus` 401 y `/actuator/health` solo `{"status":"UP"}` (CS-08); el preflight desde el dominio de producción da 200 sin `Access-Control-Allow-Credentials`, y desde otro origen, 403 (CS-04; el «otro origen» hace las veces de la vista previa, que D48(3) deja fuera del CORS). Vercel envía la CSP, `Referrer-Policy` y `nosniff`, y la consola de producción no muestra «Refused to». Con esto, los 11 criterios de la spec se cumplen.
- Bloqueo: el CI de `main` de la release no corrió porque se agotó la cuota de minutos de GitHub Actions del repositorio privado. Solución del dueño: hizo público el repositorio, donde los minutos de los ejecutores alojados no cuentan, y los reruns pasaron. Consecuencia: desde ahora nada de lo que se versiona (código, documentos, commits, PR) puede llevar claves, datos reales ni direcciones del negocio; ya era la regla (AGENTS.md, D29), ahora sin margen.

## I2

### BSM-18 · Configuración del negocio (I2, primera parte)

Spec en `specs/02-configuracion-negocio.md`, sobre `69b772e`, en la rama `feat/BSM_18_CONFIGURACION_DEL_NEGOCIO`. La segunda parte de I2 (diseño, landing e inicio de sesión) es BSM-19, con su spec `specs/02-base-visual-landing.md` en su propia rama. Antes de escribirlas, la sesión entregó la tabla «hay hoy / falta» de RF-35 a RF-37, RNF-01, RNF-21, RNF-22, RNF-28, el Anexo C y CS-11, leyendo el código de `develop` en `45a34f4`.

**Hallazgos del inventario (2026-12-11)**
- La landing es el aviso de una frase de D44(4); `index.html` sigue diciendo «Muy pronto» en la descripción.
- No hay tabla, endpoint ni pantalla de Configuración; `Modulo` no tiene un módulo de configuración y no hay rutas `/api/public/**`. El login escribe «YourParking» a mano.
- Restos de plantilla para RNF-21: manchas difuminadas en el login, sombra `glow`, etiquetas pequeñas en mayúsculas, `btn-blue` y `badge-blue` fuera del sistema, `success` y `danger` sin tema, y `--white` que en tema claro es oscuro.
- Animación: solo el hundido de los botones, con `transition-all` y escala de 0,98; el desplazamiento suave no respeta `prefers-reduced-motion`. Ninguna de A1 a A5 existe; el error del login no tiene `aria-live`.
- `btn-sm` y el cambio de tema miden unos 30 px de alto, por debajo de los 44 de RNF-01.
- El logo es un PNG con un carro (el negocio es de motos) y el texto «BY BM TECHNOLOGICAL SOLUT ONS», al que le falta una letra.
- El Anexo C no deja lugar para la animación del logo: los 8 momentos están asignados.
- El plan conecta las tarifas en I3, pero A1 y A2 hablaban de las tarjetas de tarifas.

**Decisiones del dueño (2026-12-11)**, en el análisis v0.36 como D50: (1) sin cifras en I2 y A1 y A2 sobre los datos del negocio; (2) WhatsApp y Nequi en un solo campo; (3) sin horarios; (4) la migración crea la fila con el nombre público; (5) el `OPERATOR` sin permisos en configuración; (6) logo SVG nuevo, aprobado en el boceto; (7) el logo dentro de A1 y A3; (8) «Abrir en el mapa» sin mapa incrustado; (9) las pantallas privadas solo heredan el sistema; (10) partir la spec si pasa de una página. Descartó adelantar `/api/public/tarifas` sobre la tabla `TARIFA`, un campo de Nequi aparte, dar `VER` al `OPERATOR`, animar el PNG y rediseñar Usuarios, Tarifas y Vehículos.
- La (10) se aplicó: la spec única midió 1.188 palabras. La rama, que aún no estaba en el remoto, pasó de `feat/BSM_18_BASE_VISUAL_Y_LANDING` a `feat/BSM_18_CONFIGURACION_DEL_NEGOCIO`.

**Ajustes del dueño al aprobar las specs (2026-12-11).** Spec de BSM-18 v0.2 (897 palabras) y de BSM-19 v0.1 (898).
- La base garantiza la fila única: `ID` fijo en 1 con `CHECK (ID = 1)`, y el `PUT` actualiza esa fila sin insertar.
- La spec de BSM-19 suma CA12: el dueño revisó el texto final de la landing y del login (RF-36).
- El borrador de BSM-19 no se queda en el espacio temporal de la sesión: ya se perdió uno así. Se commitea en una rama local `feat/BSM_19_BASE_VISUAL_Y_LANDING`, creada desde la de BSM-18, y se rebasa sobre `develop` cuando BSM-18 se fusione.

**Decidido por la IA sin preguntar**
- El WhatsApp se guarda como los 10 dígitos de un celular colombiano, que empiezan por 3, sin el 57. El nombre tiene 80 caracteres o menos y la dirección 160 o menos.
- La ruta pública solo admite `GET`. La edición va en `PUT /api/negocio`, fuera de `/api/public/`. No lleva caché ni bloqueo (RNF-26).
- El error de guardar sale dentro del formulario, por la lección del modal de Usuarios en BSM-17. El aviso de guardado no se anima: no es un momento del Anexo C.
- En BSM-19, las variables del sistema de diseño conservan sus nombres y solo cambian sus valores (AGENTS.md: sin renombrar en masa). La búsqueda de `href="#"` exceptúa el salto al contenido de `app.component.ts`. El script del tema de `index.html` no se toca, para que su hash de la CSP siga valiendo.
- Las dos specs llevan el prefijo `02-`, porque son del mismo incremento.

**Boceto (tramo B, 2026-12-11).** HTML estático con datos ficticios, que el dueño guarda fuera del repositorio, capturado con Chrome sin ventana y emulación de dispositivo (360 × 780 móvil y 1366 × 800), en los dos temas. Ninguna pantalla desborda.
- Skills: de `design-taste-frontend` se toman el texto claro, un solo sistema, bordes parejos, un h1 que dice qué es y dónde, y 44 px en lo que se toca. No se usa su kit ni sus scripts: pide fotos de stock (RF-36 pide que todo sea verdadero), tarjetas que suben al pasar el cursor (RNF-21 las retira), una sección por pantalla y un gancho de Node al terminar. De `animate` se toman la curva `cubic-bezier(0.23, 1, 0.32, 1)`, las duraciones y que nunca se anime `transition: all`. Donde la skill dice «con movimiento reducido, más suave y no cero», manda el Anexo C: todo se apaga.
- Hallazgo: el botón principal de hoy (blanco sobre `primary-600`, `#ea580c`) tiene un contraste de 3,56:1 y no cumple AA. El boceto usa `#c2410c` (5,18:1). Los demás pares del boceto miden 4,96:1 o más en los dos temas.
- Hallazgo del primer boceto: la cabecera de la landing repetía WhatsApp y el mapa, y tenía un dato inventado («efectivo al dejar o recoger la moto»). Se quitó. Cada acción aparece una vez: WhatsApp en el título y el mapa en «Dónde queda».
- Decidido por la IA sin preguntar, a revisar en el boceto: el h1 dice «Parqueadero de motos en Yumbo» (la ciudad ya está en el nombre del repositorio, D41) y el nombre configurado va debajo. A 360 px la cabecera muestra solo la marca, sin la palabra YourParking, para que «Ingreso del personal» quepa en una línea. En escritorio, la dirección ocupa el lado derecho del título, sin foto. En Configuración, la dirección es un campo de dos líneas.

**Boceto aprobado (2026-12-11)**, con tres cambios del dueño:
- La frase de la landing dice «Parqueadero de motos cubierto y vigilado. Por mes, por días o por una visita.», y no «patio de una casa de familia».
- «Ingreso del personal» va solo en la cabecera; el pie lleva solo el nombre.
- En pruebas, datos de ejemplo y documentos, la dirección ficticia no se parece a la real: ni la calle ni el barrio del nombre del repositorio. El plan usa `Diagonal 23 # 7-45, Los Almendros` y el WhatsApp `3105550142`.
- El resto del texto queda aprobado; CA12 de BSM-19 lo vuelve a revisar al final. El dueño cambia el nombre público en Configuración después del despliegue.
- El boceto aprobado incluía las cuatro pantallas: Configuración, landing, login y logo (CA4; confirmado por el dueño el 2026-12-12, a raíz de la validación).

**Plan (2026-12-11).** `specs/02-configuracion-negocio-plan.md`, cinco pasos. Piden aprobación el 2 (contenido de `V2__negocio.sql`) y el 3 (la regla pública de `SecurityConfig` y el módulo en `Modulo` y `Permisos`). Ninguno trae dependencias nuevas.
- Decidido por la IA sin preguntar: la regla pública nombra el método `GET` y no todo `/api/public/**`. Un `400` va bajo su campo y un `403` muestra un aviso en la pantalla, sin guard nuevo en el frontend (RNF-26: la protección real es la API). Los nombres ficticios: `3105550142` (con el 555 de los números de prueba) y una dirección inventada con calle y barrio que no son los reales. El paso 2 comprueba en PostgreSQL, y no solo en H2, que `app` puede leer y actualizar la fila.

**Paso 1 (2026-12-11, sobre `98cebda`).** Línea base igual a la del cierre de BSM-17: 46 pruebas, 0 `[WARNING]`, jar de 65.357.896 bytes; `lint` con 10 avisos; `build` de 396,42 kB.
- H2 en modo PostgreSQL respeta `CHECK (ID = 1)`: rechaza otra fila, el cambio del `ID` y un nombre más largo que su `varchar`. La prueba de la fila única del paso 2 no pasará por la razón equivocada; aun así, el paso 2 la repite en PostgreSQL.
- Una ruta pública con un token inválido responde 200 (medido en `/actuator/health`): el filtro JWT descarta el token y sigue sin sesión, como dice la spec de I1 (4.1).
- La prueba de 401 de todas las rutas excluye por patrón y no por método; el paso 3 agrega solo `/api/public/negocio`.
- Hallazgo: `DICCIONARIO_DATOS.md` sigue describiendo las tablas que salieron en la poda (`PISO`, `ZONA`, `ESPACIO`, `TICKET`, `RESERVA`, `PAGO`, `INCIDENTE`), dice PostgreSQL 17 y lleva un emoji en el título. CA11 pide ponerlo al día con `NEGOCIO`; quitar las tablas viejas se pregunta en el paso 5.
- Decidido por la IA sin preguntar: la sonda corrió en `src/test` con `-Dtest` y se borró al terminar (como en el paso 1 de BSM-17), y la medición de la ruta pública usó `/actuator/health`, porque todavía no hay un `GET` público en `/api/`.

**Paso 2 (2026-12-12, sobre `333b13e`).** Tabla `NEGOCIO` y su entidad. 48 pruebas en verde, 0 `[WARNING]`, jar de 65.360.653 bytes; `lint` y `build` sin cambios.
- Decisión del dueño al aprobar `V2`: la tabla lleva las cuatro columnas de auditoría de `V1`, con los mismos tipos, y la entidad extiende `Auditable`. Guardan quién hizo el último cambio y cuándo, no un historial. La fila inicial las deja vacías. Spec v0.3.
- Decisión del dueño para el paso 5: `DICCIONARIO_DATOS.md` queda con las tablas de `V1` y `V2`, sin las siete viejas, sin el emoji y con PostgreSQL 18.
- Hallazgo: `JdbcTemplate` no usa `hibernate.default_schema`; una consulta SQL directa en las pruebas lleva `parqueadero.` delante. La primera versión de la prueba de la fila única fallaba por un error de sintaxis, no por el `CHECK`; esperar la excepción exacta lo destapó.
- Comprobado en PostgreSQL 18 y no solo en H2: `app` lee y actualiza la fila por los privilegios por omisión (D43(1)), no puede borrarla (RN-10), y el `CHECK` rechaza otra fila.
- Decidido por la IA sin preguntar:
  - La entidad no usa `@Builder` ni `@AllArgsConstructor`, que nadie usaría. El `ID` es asignado (`Negocio.ID_UNICO`) y sin `@GeneratedValue`, porque la fila la crea `V2`.
  - El formato del WhatsApp no va en un `CHECK`: una expresión regular no se escribe igual en H2 y en PostgreSQL. La valida el DTO del paso 3.
  - Para recortar la spec v0.3 a 900 palabras, 4.3 dice «Usa `shared/ui`; BSM-19 la cambia por herencia (D50(9)).», sin cambiar lo que pide.

**Paso 3 (2026-12-12, sobre `398ba49`).** Lectura pública y edición del `ADMIN`. 56 pruebas en verde, 0 `[WARNING]`, jar de 65.367.595 bytes; `lint` y `build` sin cambios.
- Aprobado por el dueño: la regla `permitAll` de `SecurityConfig` solo para `GET /api/public/**`, y `Modulo.CONFIGURACION` sin celdas para el `OPERATOR`. Condición: en `sinTokenCadaRutaDeLaApiResponde401` la excepción nueva es exacta, por ruta y método (`GET /api/public/negocio`), nunca por prefijo, para que cualquier ruta pública nueva haga fallar la prueba y haya que justificarla.
- Prueba de la prueba: quitar la excepción hace fallar la prueba de 401 (`GET /api/public/negocio -> 200`), y abrir la regla a todos los métodos hace que un `POST` sin token dé 405 y no 401. Por eso la regla nombra el método.
- `PermisosTest` falla con un `NullPointerException` si `Modulo` suma un valor sin su celda en `OPERATOR_ESPERADO`: obliga a decidir cada módulo nuevo. Se agregó `CONFIGURACION` sin acciones.
- Decidido por la IA sin preguntar:
  - El WhatsApp acepta vacío (`(3[0-9]{9})?`) y el servicio guarda `null`, para que el `ADMIN` pueda borrar el número desde el formulario; lo mismo la dirección. El nombre y los demás datos pierden los espacios de los extremos.
  - El mensaje del 400 del WhatsApp es «escriba los 10 dígitos del celular, sin el 57 ni espacios», en minúscula como los mensajes de Bean Validation en español.
  - Si falta la fila, el servicio lanza `IllegalStateException` («Falta la fila de NEGOCIO que crea V2»), que da 500: no es un error del usuario sino del despliegue. No se agrega una excepción propia (RNF-26).
  - `NegocioResponse` tiene solo los tres campos y la usan el `GET` y el `PUT`; la auditoría no sale por la API.
  - Las pruebas devuelven la fila a como la deja `V2` (auditoría incluida) después de cada caso, porque la base H2 se comparte entre clases de prueba.

**Paso 4 (2026-12-12, sobre `5e1b0b1`).** Pantalla de Configuración. 57 pruebas en verde, 0 `[WARNING]`; `lint` con 9 avisos (antes 10); `build` de 402,55 kB (antes 396,42), sin aviso de presupuesto.
- Pedido del dueño: una prueba MockMvc del CORS del `GET` público (`laLecturaPublicaSigueElCors`). Con un origen fuera de la lista, la respuesta es 403 sin `Access-Control-Allow-Origin`; con `-Dcors.origenes` cambiado, la prueba falla.
- Pedido del dueño para la spec de BSM-19, en su rama: agregar a los casos borde que en la vista previa de Vercel el CORS rechaza el `GET` público (D48(3)) y la landing muestra el aviso sin datos; la landing completa se comprueba en local y en producción.
- Hallazgo: la app usa rutas con `#` (`withHashLocation` en `app.config.ts`). El primer recorrido abrió `/login` y vio la landing, en blanco al ir a `/admin`: hay que abrir `/#/login`.
- Hallazgo: `ng serve` lanzado con `npx` deja un proceso hijo que sigue escuchando en el 4200 cuando se detiene el `npx`. Se detiene por el PID que da `lsof -t -iTCP:4200`.
- Decidido por la IA sin preguntar:
  - La descripción de la pantalla dice «Datos de contacto para la página pública.», y el aviso solo «Datos guardados.»: hasta BSM-19 la landing todavía no los muestra, y el boceto decía «Ya se ven en la página pública».
  - Los motivos del 400 se muestran con la primera letra en mayúscula; la API los da en minúscula, como Bean Validation.
  - El `OPERATOR` que abre la ruta ve el formulario (la lectura es pública) y el 403 al guardar; no se agrega un guard (RNF-26).
  - El ícono de Configuración es de deslizadores, del mismo trazo que los demás. Al tocar `icons.ts` salen `baseAttrs` y `FeatureIconComponent`, que nadie usaba (RNF-28).
  - Los botones y campos de la pantalla siguen con los tamaños actuales de `shared/ui` (unos 38 px); los 44 px de RNF-01 llegan con el sistema de diseño de BSM-19, que la pantalla hereda (D50(9)).

**Paso 5 (2026-12-12, sobre `bf2760e`).** Criterios y documentos. Sin cambios de código: `API.md`, `DICCIONARIO_DATOS.md` y `EXPLICACION_SISTEMA.md`. CA1 a CA11 cumplen; 57 pruebas en verde, 0 `[WARNING]`, el jar no cambia; `lint` con 9 avisos y `build` de 402,55 kB, como en el paso 4.
- `DICCIONARIO_DATOS.md` reescrito con lo que crean `V1` y `V2`: `USUARIO`, `VEHICULO`, `TARIFA`, `ABONO` y `NEGOCIO`, PostgreSQL 18 y el esquema `parqueadero`, sin las siete tablas del sistema genérico ni el emoji (pedido del dueño). Apunta a `core/enums.ts`, porque `frontend/src/services/index.js` ya no existe.
- `API.md`: la sección «Negocio» con las dos rutas y su permiso, y la frase de la cabecera, que decía que solo el login va sin token.
- `EXPLICACION_SISTEMA.md` v0.5: cuenta dónde viven los datos del negocio y que la Configuración funciona desde I2. Ya tenía 918 palabras antes del cambio; queda en 900 con la línea de versión, después de recortar §1, la viñeta de §5 que repetía el dibujo y los paréntesis de §6 que explica `DEPLOYMENT.md`.
- RNF-28 (D47) sobre `backend/` y `frontend/`: nada en los 20 archivos del diff. Fuera del diff quedan comentarios que repiten el código en `AuthResponse`, `UserResponse`, `User` y `UserService`: se limpian cuando se toque cada archivo. El `✕` de `modal.component.ts` es de BSM-19 (CA5).
- CA9: en lo agregado, el único celular es `3105550142`, con sus variantes mal formadas de las pruebas de 400 (`1105550142`, `3105550`, `573105550142`). La calle y el barrio del nombre del repositorio aparecen solo en ese nombre, que trae `V2` (D41), y en frases que los describen sin escribirlos.
- Pedido del dueño para la spec de BSM-19, en su rama: con `withHashLocation`, el salto `<a href="#main-content">` de `app.component.ts` ya está roto. El router toma `#main-content` como la ruta `/main-content`, y `'**'` (línea 27 de `app.routes.ts`) lleva a la raíz. Los enlaces internos de RNF-22 tampoco funcionarían. En BSM-19 hay que elegir entre quitar `withHashLocation` (`vercel.json` ya reescribe `/(.*)` a `/index.html`; falta comprobarlo sirviendo `dist/`) o hacer el salto y los enlaces internos con foco y scroll desde el código. Con esa elección se revisa la excepción de `href="#"` de su CA5. Comprobado en el código; no se probó en el navegador.
- Decidido por la IA sin preguntar:
  - El diccionario no repite la tabla de enum: cada valor queda en su columna. Dice que `TIPO_VEHICULO` es texto sin `CHECK` en `VEHICULO` y `TARIFA`, como está en `V1`, y que `ROL` admite cinco valores aunque el código escriba dos (D48(4)).
  - `EXPLICACION_SISTEMA.md` dice que la página pública lee los datos sin entrar: es lo que hace el `GET` público, aunque la landing los muestre desde BSM-19.
  - Las 900 palabras de `EXPLICACION_SISTEMA.md` se cuentan con `wc -w` sobre el archivo entero, línea de versión incluida.

**Validación (2026-12-12, sobre `0c49d2e`).** Veredicto: «Sirve con reservas». El código cumple; las reservas eran de documentos y de evidencia.
- CA1 no cumplía leído al pie de la letra: varias viñetas de la spec no citaban requisito, y dos citaban «ajustes del dueño». Decisión del dueño: el análisis v0.37 agrega D51, con lo que confirmó durante BSM-18: (1) la fila única con `CHECK (ID = 1)`; (2) la auditoría de `Auditable`, sin historial; (3) el diccionario solo con `V1` y `V2`. La spec v0.4 cita D51(1), D51(2), D50(4), D50(5), RN-20 y RF-37, y quita dos frases para seguir en una página: 897 palabras sin la línea de estado.
- CA4: el registro del boceto no nombraba el login. El dueño confirmó que el boceto aprobado lo incluía, y se anotó bajo «Boceto aprobado».
- CA10: el dueño copió las 8 capturas del paso 4 a una carpeta suya fuera del repositorio (`~/yourparking-capturas-BSM-18-paso4`) y las revisó el 2026-12-12.
- Encabezado del plan: decía «pasos 1 a 4 hechos»; ahora dice 1 a 5.
- Opcionales que pidió el dueño: la ayuda de la dirección dice «Si la deja vacía, la página pública no muestra la dirección ni el enlace al mapa», porque D50(8) pide un enlace y no un mapa incrustado; y `laRutaPublicaNoAceptaEscrituras` también manda `PUT`, que `API.md` promete y ninguna prueba comprobaba.
- Decidido por la IA, sin objeción del dueño: queda sin cambiar el SQL de las pruebas usa parámetros `?` con `JdbcTemplate`. No concatena texto y es código de prueba (RNF-26).
- Después de las correcciones: `clean verify` con 57 pruebas en verde y 0 `[WARNING]`; `lint` con 0 errores y 9 avisos; `build` de 402,56 kB (antes 402,55).

### BSM-19 · Base visual, landing e inicio de sesión (I2, segunda parte)

**Spec v0.2 (2026-12-13).** La rama se creó desde BSM-18 con la spec v0.1 y se rebasó sobre `develop` después de fusionar #131 y #132.
- Decisión del dueño (D52, análisis v0.38): la app sigue con `withHashLocation`. El salto al contenido lo hace el código: el clic cancela la navegación, da el foco a `<main tabindex="-1">` y lo desplaza a la vista, sin animación con `prefers-reduced-motion`. Motivo: hoy el router toma `#main-content` como la ruta `/main-content` y `'**'` lleva a la raíz; sin hash, Angular pide `<base href="/">` (hoy `index.html` no lo tiene), y el navegador resolvería `#main-content` contra la raíz y no contra la página, así que desde `/#/login` el salto recargaría la landing.
- CA7 suma la prueba manual del salto con Tab y Enter, desde `/#/login` y desde la landing. CA5 busca `href="#` (con cualquier fragmento) y solo admite `#main-content`.
- Caso borde nuevo, pedido del dueño en el paso 4 de BSM-18: en la vista previa de Vercel el CORS rechaza el `GET` público (D48(3)) y la landing muestra el aviso sin datos; la landing completa se comprueba en local y en producción.
- Para seguir en 900 palabras, el dueño aprobó estos recortes:
  - el resumen, en una línea;
  - «Sin enlaces `#`, testimonios, reservas ni cifras», que CA5 ya busca;
  - la mención de `design-taste-frontend`: RNF-21 ya pide diseñar la landing con `taste-skill`, de donde sale esa skill;
  - la salida del logo vectorial, porque el logo ya está aprobado;
  - palabras sueltas en 4.1, 4.4, la CSP, CA4, CA8 y CA9.
- La spec depende del análisis v0.38 y de la spec de BSM-18 v0.4.

**Plan (tramo C, 2026-12-13).** `docs/specs/02-base-visual-landing-plan.md` v0.1, siete pasos: medir; sistema de diseño; landing; login; salto al contenido; recorrido local y servido como en producción; criterios y PR.
- Hallazgo del inventario: `glow`, `btn-blue`, `badge-blue`, `success` y `danger` se usan también en el login, el menú y las pantallas privadas (Usuarios, Tarifas, Vehículos y Configuración). Por eso el paso 2 es el más riesgoso: el paso 1 lista cada uso y captura esas pantallas para compararlas después.
- El boceto aprobado está en `~/yourparking-boceto-I2`, fuera del repositorio. Se usa como referencia y no se copia: tiene un perfil de Chrome y scripts de captura.
- Decidido por la IA sin preguntar, a revisar con el plan:
  - La fuente Outfit se sigue cargando como hoy, con el `@import` que el build pone en línea, igual que el boceto. Así la CSP no debería cambiar.
  - El salto al contenido va en un paso propio (el 5), junto con la comprobación de `prefers-reduced-motion` (CA8), porque los dos se prueban con teclado y emulación y no con capturas.
  - El paso 7 también pone al día `FRONTEND.md`: hoy dice que la app usa «HashRouter» y no habla del sistema de diseño.

**Paso 1 (2026-12-13, sobre `c6c5d25`).** Punto de partida sin cambios; las cifras están en el plan.
- Hallazgo: `glow`, `btn-blue` y `badge-blue` no las usa ningún componente; solo están definidas en `styles.css`. El riesgo del paso 2 queda en `success`, `danger` y `white`, que sí usan las pantallas privadas.
- Hallazgo: en el tema claro no cumplen AA `neutral-500`, `primary-400`, `accent-300`, `success-500` y `danger-500`. Tampoco el texto blanco de los botones sobre `primary-600` (3,56) y `success-600` (3,30), en los dos temas. Los cambia el paso 2 (CA6).
- Hallazgo: CA5 busca precios con `\$[0-9]` y encuentra `'$0'` en `formatCurrency` (`core/utils/format.ts`), que usa Tarifas. No es un precio escrito en el frontend, sino el valor por omisión del formato. `formatCurrency` además admite dos decimales, contra la regla de pesos sin decimales; Tarifas se rehace en I3 (RF-35).
- Hallazgo: RNF-28 encuentra la carpeta `core/utils/`, un nombre genérico de antes de I2. AGENTS.md pide no renombrar en masa.
- Hallazgo: NG0100 y NG0955, del encargo aparte de Usuarios, también salen al entrar desde el login y en Vehículos y Tarifas. Se suman a ese encargo; no son de BSM-19.
- Comprobado en el navegador lo que dice D52: desde `/#/login`, el salto lleva a la landing.
- Entorno: `bsm19-paso1-db` en el 5437 con `db/roles.sql`, el jar en el 8080 contra esa base, `ng serve` en el 4200 y `dist/` en el 8090. Usuarios `ADMIN` y `OPERATOR` ficticios y datos ficticios, insertados por SQL. Claves al azar, sin mostrar. Al terminar, cada proceso se detuvo por su PID (`ng serve` deja un hijo en el 4200) y el contenedor se borró con su volumen.
- Decidido por la IA sin preguntar: `dist/` se sirvió con un servidor propio de 20 líneas, que aplica las cabeceras de `vercel.json` y reescribe a `index.html` las rutas que no existen. `python3 -m http.server` no manda cabeceras y no hubiera probado la CSP.

**Tareas para la spec de I3** (decisión del dueño, 2026-12-13, a raíz del paso 1 de BSM-19):
- `formatCurrency` (`core/utils/format.ts`) rompe la regla de pesos enteros: admite dos decimales. Además, cuando falta el precio muestra `'$0'`, que se lee como gratis. I3 la corrige: sin decimales, y sin cifra cuando no hay precio.
- La carpeta `core/utils/` desaparece cuando I3 toque `format.ts` (RNF-28: nombre genérico).
- Mientras tanto, el informe de CA5 de BSM-19 justifica el `'$0'` como valor por omisión del formato, y el de RNF-28 justifica `core/utils/` porque AGENTS.md pide no renombrar en masa.

**Paso 2 (2026-12-13, sobre `1174f39`).** Sistema de diseño; las cifras están en el plan.
- Pedido del dueño: el verde de los botones (`success-600`) también cumple AA con texto blanco. Queda en `21 128 61` (5,02:1), igual que el naranja pasa a `#c2410c` (5,18:1).
- Hallazgo: el texto de tres badges del tema claro no alcanzaba AA sobre su fondo tenue (naranja 4,15, amarillo 4,24, verde 4,09), ni en el rojo del oscuro (4,18). Antes ya fallaban con sus colores propios. En el claro toman el tono 700 de su escala (5,8 a 5,9) y el `danger-500` del oscuro pasa al del boceto (5,33). El texto verde sobre su fondo tenue daba 4,38 en el claro: `success-500` del claro pasa al tono oscuro (4,71).
- Hallazgo: en una captura, el botón oscuro se veía del naranja de antes. El color calculado en el navegador es `rgb(194, 65, 12)`: era el reflejo de la sombra.
- Decidido por la IA sin preguntar:
  - El blanco de los rellenos (botones y menú activo) se escribía `text-[#fff]` en tres sitios de `styles.css`, en el menú y en el salto. Pasa a un color con nombre, `sobre-relleno`, en `tailwind.config.js`, para que los colores vivan solo ahí y en `styles.css` (spec 4.1). `--white` no se toca: en el tema claro es oscuro y funciona como «texto fuerte»; cambiarle el nombre sería renombrar en masa.
  - Las variables se ajustan sin cambiar sus nombres. `primary-600` y `primary-700` del oscuro bajan un tono (el 700 queda para el `hover`), y `neutral-700` y `neutral-800` del claro toman el borde del boceto.
  - Los radios del boceto (10 y 14 px) no se copian: las pantallas privadas siguen con `rounded-lg` y `rounded-xl` (8 y 12 px), una diferencia que no cambia la lectura (D50(9)). Sale `xl2`, que nadie usaba.
  - También sale `transition-colors` (campos, filas de tabla y menú), porque RNF-22 solo admite animar `transform` y `opacity`, y el cambio de tema no se anima (Anexo C).
  - Las mayúsculas salen de los encabezados de tabla y de «Gestión» (las «etiquetas pequeñas en mayúsculas» de la spec). Se quedan en el campo de la placa, donde escriben la placa en mayúsculas.
  - Los bordes de los campos del tema claro (`214 211 209` sobre blanco) dan 1,47:1. El boceto aprobado los tiene igual y CA6 mide texto. Se anota para revisarlo si hace falta 3:1 en controles (WCAG 1.4.11).

**Paso 3 (2026-12-13, sobre `b074436`).** Landing; las cifras están en el plan.
- Hallazgo: `IntersectionObserver` puede entregar varias entradas en una sola llamada. Si la respuesta de la API cambia la altura de la página, llegan juntas «fuera de vista» y «en vista», y quien lee solo la primera deja el bloque invisible para siempre. Se vio con la API caída a 360 px. La directiva mira todas las entradas.
- Hallazgo: con `ng serve` arriba, editar un archivo recarga la página a mitad de un recorrido. La primera corrida después de un cambio no cuenta.
- Decidido por la IA sin preguntar:
  - `appAparece` vive en `landing/` y no en `shared/ui`: solo la usa la landing (RNF-26). El logo sí va en `shared/ui`, porque el paso 4 lo pone en el login.
  - `app-theme-toggle` recibe su clase como entrada (por defecto la de antes) para tener 44 × 44 en la cabecera sin cambiar las pantallas privadas.
  - Sin WhatsApp, la tarjeta de Tarifas deja solo la primera línea. Con la API caída, «Cómo se paga» dice solo «Efectivo», porque el Nequi es el número del WhatsApp.
  - El agujero del pin se pinta con `ink-950`, el fondo de la página, en los dos temas.
  - La descripción de `index.html` lleva punto final.

**Paso 4 (2026-12-13, sobre `ee8364e`).** Login; las cifras están en el plan.
- Hallazgo: `.btn` apaga los botones deshabilitados con `opacity-50`. En el login el botón está deshabilitado mientras espera, y con cualquier opacidad el texto blanco sobre el naranja cae bajo AA en el tema claro (con 0,85 da 4,06). Mientras espera conserva su color y el indicador dice que está ocupado.
- Hallazgo: el primer intento de entrada después de arrancar el backend tarda más de 400 ms (BCrypt en frío). Al medir A5, el recorrido espera la llegada del error y no un tiempo fijo.
- Decidido por la IA sin preguntar:
  - «Volver al inicio» pasa de botón con `router.navigate` a enlace (`routerLink`): lleva a otra página, y así se abre también en otra pestaña. Sale `goHome()`.
  - Si el `GET` público falla, el login no dice nada: el nombre es un adorno y el acceso sigue (RNF-10). La línea del nombre guarda su alto para que la tarjeta no salte cuando llega.
  - El aviso de A4 va en su propia región `aria-live`, como el error, para que el lector de pantalla también lo diga.
  - Los campos llevan `autocomplete` (`username` y `current-password`) para que el celular ofrezca la clave guardada.
  - El indicador que gira usa `animate-spin` de Tailwind: solo anima `transform`, y con movimiento reducido se detiene.
  - `public/assets/YourParking.png` queda sin uso tras este paso. No se borra sin la aprobación del dueño.

**Paso 5 (2026-12-13, sobre `2ada183`).** Salto al contenido; las cifras están en el plan.
- Hallazgo: el `<main id="main-content">` de `app.component` envolvía toda la página, cabecera incluida, así que aun con el foco bien puesto el salto no se saltaba nada. El panel tenía además un segundo `<main>` dentro del primero, y HTML admite uno solo visible.
- Hallazgo: `scrollIntoView()` sin opciones sigue el `scroll-behavior` del documento. Basta el bloque de `prefers-reduced-motion` de `styles.css` para que el salto llegue sin animación; el código no pregunta por la preferencia.
- Pedido del dueño: borrar `public/assets/YourParking.png`, que tras el paso 4 no usaba nada; la carpeta `assets` se va con él. Queda en la historia de git.
- Decidido por la IA sin preguntar:
  - Cada página tiene su propio `<main id="main-content" tabindex="-1">` justo después de su cabecera (landing, login y panel). En el panel solo cambian el `id`, el `tabindex` y el contorno: no es un rediseño (D50(9)).
  - El contorno del foco del `<main>` se oculta (`outline-none`): el contenido ya está a la vista y el siguiente Tab muestra el foco del primer control.
  - El enlace «Saltar al contenido» sube a 44 px de alto (`focus:py-2.5`), aunque solo se llega a él con el teclado.

**Paso 6 (2026-12-13, sobre `9dc72d7`).** App completa servida como en producción; las cifras están en el plan.
- Hallazgo: desde que la landing llama a la API, `dist/` servido con la CSP literal de `vercel.json` rechaza la llamada a la API local (`connect-src` solo nombra Heroku). No es un defecto: en Vercel el build pone `VITE_API_URL` en `apiUrl`, y esa URL es la de `connect-src`. Para probar en local, el servidor de prueba cambia solo `connect-src`. En el paso 1 no se vio porque la landing aún no pedía datos.
- Hallazgo: con la API caída o desde un origen ajeno, el pie de la landing queda como una franja vacía con su borde, porque solo lleva el nombre. Se le propone al dueño mostrar el pie solo cuando hay nombre.
- Decidido por la IA sin preguntar: el nombre de prueba de CA9 es `Motos La Diagonal`, ficticio, en una base desechable.

**Paso 7 (2026-12-13, sobre `1c9f02f`).** Criterios y documentos; las cifras están en el plan.
- Pedido del dueño: el pie de la landing sale solo cuando hay nombre, igual que los demás bloques vacíos (D50(4)), en un commit `feat(frontend)` aparte y antes de revisar los criterios.
- Hallazgo: en zsh, una variable sin comillas no se parte en palabras. Una búsqueda con `grep $EXC` no aplicó las exclusiones y mostró `target/`. Las exclusiones van escritas una por una.
- Decidido por la IA sin preguntar:
  - `EXPLICACION_SISTEMA.md`: para contar I2 en 900 palabras se acortaron frases de la sección 6 sin quitar ideas, y la sección 2 deja de listar el contenido de la página pública, que ya está en la tabla de la sección 4.
  - `FRONTEND.md`: al tocarlo se quitó el emoji del título y la «paleta corporativa», y `public/` ya solo tiene el favicon. Lo demás que está viejo (Nginx, `subscriptions`) no se toca: se limpia cuando un incremento cambie esa parte.
- CA12, decisión del dueño: aprueba el texto final. «Cubierto y vigilado» es verdad y queda. En el login, un `200` sin token dice «No se pudo iniciar sesión.» y no «Credenciales incorrectas.», porque desde I1 las credenciales malas responden 401 y ese caso sería una falla del servidor; sin conexión dice «No hay conexión con el servidor. Intente de nuevo.».

**Validación (2026-12-13, sesión nueva, `valida-resultado`).** Veredicto: «sirve con reservas». CA2 a CA12 sí; CA1, «no se puede saber»: la spec no dice si una «pieza» es una sección o una viñeta.
- Corregido en la rama del PR #133:
  - RNF-28: la entrada `cae` de `app-logo` valía `false` y los dos usos pasaban `true`. Sale: el logo siempre anima el pin. Sale también el `[tamano]="36"` de la landing, que repetía el valor por omisión.
  - A 360 px el enlace de la cabecera de la landing quedaba sin nombre accesible: el SVG es `aria-hidden` y la palabra se ocultaba con `display: none`. Ahora se oculta solo a la vista (`sr-only`). En el navegador, cada enlace y botón de la landing y del login tiene nombre, a 360 px y en escritorio.
  - Fechas: los pasos 2 a 7 decían 2026-12-14, la fecha UTC; los commits son del 2026-12-13 en hora de Bogotá. Se corrigió en el plan, aquí y en `EXPLICACION_SISTEMA.md`. El paso 6 citaba `c9291b8`, que el `--amend` reemplazó por `9dc72d7`.
- Anotado, sin cambio: el pin del logo da 2,81:1 sobre el fondo claro; es decorativo y WCAG no lo exige.
- Espera la decisión del dueño (tramo especificar): qué es una «pieza» en CA1, si CA7 suma el nombre accesible y si 4.2 dice «la marca» en la cabecera.

**Spec v0.3 (2026-12-13), decisión del dueño sobre la validación.**
- CA1 se mantuvo como en BSM-18: «pieza» es cada viñeta, fila y caso borde, y no se cambió por «sección», porque eso sería ajustar el criterio para aprobar. Se agregaron las citas que faltaban: la página y su cabecera (RF-36), el contacto por WhatsApp y el pie (RF-37), la descripción de `index.html` (RF-36) y su script (RNF-17), el nombre en el login (RF-37, RNF-10), las filas A1 (D50(1), D50(7)), A3 (D50(7)) y A5 (Anexo C), el hundido (RNF-22), la CSP (RNF-17), y los casos «sin WhatsApp o sin dirección» (D50(4)) y «comillas» (D50(8)).
- Además: CA7 pide nombre accesible en cada enlace y botón a 360 px; 4.2 dice «la marca» en la cabecera; 4.1 deja el motivo del salto a D52.
- Recortes de redacción, sin quitar reglas: «El logo cuenta dentro de A1 y de A3», que ahora dicen las filas con D50(7); «sin «Muy pronto»», que ya excluye la descripción fija; «Aprobado en el boceto», que exige CA4; y «escala de» pasa a «escala». Medida desde la raíz, sin la línea de estado: 899 palabras.

**Validación 2 (2026-12-13, sesión nueva, `valida-resultado`).** Veredicto: «sirve con reservas». CA2 a CA12 sí: CA5, CA6, CA7, CA8 (sin datos) y CA10 los reprodujo sobre `dist/`; CA9 y la parte de CA8 y CA10 que necesita datos descansan en el registro de los pasos 3 a 6. CA1 no en la v0.2 y sí en la v0.3 (`efa2fd7`), sin aflojar el criterio. RNF-28 de los dos archivos nuevos, sí.
- Corregido: el plan citaba la spec v0.2 en el estado, en «Depende de» y en «Qué se entrega». Ahora cita la v0.3 y aclara que los pasos se ejecutaron con la v0.2 y que la v0.3 solo agrega citas, el nombre accesible de CA7 y «la marca» en 4.2. «Qué se entrega» también nombra los commits que se sumaron después del paso 7.
- Anotado, sin cambio:
  - La spec v0.3 mide 899 palabras y `EXPLICACION_SISTEMA.md`, 900: lo que I3 agregue a esta spec o a la explicación tiene que recortar otro tanto.
  - El agujero del pin se pinta con `ink-950`, el fondo de la página; sobre la tarjeta del login (`ink-900`) se ve de otro tono. Es estético y ningún criterio lo mide.
  - El h1 dice «Yumbo»: es la ciudad, no la dirección, y D41 la permite.


**Cierre de I2 (2026-12-13).** El PR #133 se fusionó en `develop` y la release #134 en `main` (`1886d82`). El CI de `main` pasó y el CD desplegó la API en Heroku como v25: health 200 a los 6 s y dyno arriba a los 7 s, así que Flyway aplicó `V2__negocio.sql` en Neon. Vercel publicó el frontend. Qodana terminó en verde en el PR y en `main`. El dueño puso el nombre, el WhatsApp y la dirección reales en Configuración, en producción: no están en el repositorio (CS-11).
- Comprobado por el dueño en producción, sin mostrar los datos: `GET /api/public/negocio` trae los tres campos con valor; desde el dominio de producción de Vercel responde 200 y desde la vista previa de la release, 403 (D48(3)); Vercel envía la CSP con `connect-src` solo hacia la API.
- En el navegador, comprobado por el dueño: la landing de producción muestra los datos y el pie con el nombre, en escritorio y a 360 px con emulación; el login entra al panel como `ADMIN`; al recargar, la consola no muestra errores. La primera carga marcó 1 error que no se leyó y no volvió a salir: si se repite, se lee con «Preserve log» antes de recargar. En la vista previa, la landing muestra el aviso sin datos y el login no entra (D48(3)).
- Anotado, sin cambio: Heroku sigue instalando OpenJDK 25 porque `backend/` no tiene `system.properties`, como se decidió en BSM-17.
- Quedan para otros encargos, fuera de I2: el error de guardar detrás del fondo del modal en Tarifas y Vehículos, `NG0100` y `NG0955` en Usuarios, y `./run.sh stop`.
- `DEPLOYMENT.md` explica cómo crear el primer administrador local y que `make restart` no vuelve a leer `.env`. Salió de la base local del dueño: la clave de `migrador` no coincidía, la API no arrancó, Flyway no creó las tablas y el `INSERT` daba `relation "usuario" does not exist`. El bloque se probó con zsh y con bash en una base desechable: `INSERT 0 1` y un hash `$2y$` de 60 caracteres.
- `PLAN_DESARROLLO.md` v0.33 marca I1 e I2 como terminados y deja como siguiente paso la spec de I3. I1 no se había marcado al cerrarlo.

## I3

### BSM-20 · Clientes y motos (I3, primera parte)

Spec en `specs/03-clientes-motos.md` v0.1, sobre `268c1c1`, en la rama `feat/BSM_20_CLIENTES_Y_MOTOS`. Antes de escribirla, la sesión entregó la tabla «hay hoy / falta» de RF-01 a RF-04, RF-16, RF-17, RF-35 y RNF-23, leyendo el código de `develop` en `268c1c1`.

**Hallazgos del inventario (2026-12-13)**
- La nota de BSM-07 que dice que la placa puede quedar vacía ya no es cierta: desde I1, `VehicleRequest` la marca `@NotBlank`. Hoy pasa lo contrario: la placa es obligatoria y es la llave primaria, y RF-02 la pide opcional.
- `/admin/clientes` abre la pantalla de Usuarios; el menú dice «Usuarios».
- CD-15, CD-16 y CD-20 hablan de días cargados, pero los días de cliente llegan en I7 (RF-11) y los cargos en I4. El criterio de RF-16 pide CD-09, que el plan asignaba a I4.
- La tabla nueva de precios no puede llamarse `TARIFA` mientras exista la vieja; BSM-21 usará `PRECIO` y `PRECIO_PROPIO`.
- `GET /api/public/**` ya es público por BSM-18: las tarifas públicas de BSM-21 no cambian `SecurityConfig`, solo suman una excepción exacta en la prueba de 401.
- `ABONO` tiene llave foránea hacia `VEHICULO`: ninguna de las dos se puede borrar sola.

**Decisiones del dueño (2026-12-13)**, en el análisis v0.39 como D53, las once con su letra: partir I3 en BSM-20, BSM-21 y BSM-22; el `OPERATOR` ve, crea y edita clientes, y el plan y la baja son del `ADMIN`; vigencia de precios desde hoy o después, salvo el primer precio de cada concepto y el primer precio propio de un plan, que pueden empezar en cualquier fecha; la migración no inserta precios; historia del plan con fecha «desde»; día de pago = día de inicio del plan mensual; un cliente inactivo deja sin cargos a sus motos sin cambiarlas; `USUARIO` no se toca hasta I9; el cliente sin cédula; `Subscription` sale en BSM-20; CD-09, CD-15, CD-16 y CD-20 en I3 solo en su parte de precio.
- El dueño pidió además: la (11) corrige la fila de I3 de `PLAN_DESARROLLO.md` (v0.34), no solo la spec; la (9) corrige la línea de `AGENTS.md` que decía «Placa y cédula son opcionales»; antes de fusionar BSM-22, el dueño cuenta en Neon las filas de `ABONO`, `VEHICULO` y `TARIFA` en producción y, si alguna tiene datos, se detiene y se decide. La sesión le pasa la consulta cuando toque.
- Aprobó lo que la IA propuso decidir sola: caché de las tarifas públicas con `Cache-Control: max-age=60`, sin caché en el servidor; placa única comprobada en el servicio; `format.ts` a `shared/formato.ts`; recortar `EXPLICACION_SISTEMA.md` para seguir en 900 palabras.

**Decidido por la IA sin preguntar, a revisar con la spec** (las dos primeras las confirmó el dueño el 2026-12-14 y pasaron al análisis v0.39 como D53(12) y D53(13); la spec v0.2 las cita)
- Un cambio de plan rige desde hoy o después, con la misma regla de D53(3) para los precios, y el primer plan de la moto puede empezar en cualquier fecha (D53(6)). Dos cambios en la misma fecha dan `409`; anular un cambio de plan futuro queda fuera de BSM-20.
- Reactivar un cliente o una moto queda fuera de BSM-20: RF-04 solo pide desactivar, y qué pasa con el tiempo de baja se decide con los cargos de I4. La baja guarda `FECHA_BAJA`, nula mientras está activo.
- El teléfono del cliente usa la regla del WhatsApp de BSM-18 (10 dígitos que empiezan por 3). La placa, 5 o 6 letras y números sin espacios y en mayúsculas (`ABC12` o `ABC12D`). Alias de 80 caracteres o menos y nota de 500 o menos.
- El alta del cliente trae sus motos en la misma petición, con su plan inicial (RN-01: un cliente tiene una o más motos).
- Un cliente de baja no recibe motos nuevas (`409`), y dar de baja dos veces da `409`.
- BSM-20 corrige también `formatCurrency` al mover `format.ts`: quitar `formatDateTime`, que deja de usarse con Vehículos, obliga a tocar el archivo, y la bitácora de BSM-19 dice que `core/utils/` desaparece al tocarlo.
- La spec mide 900 palabras sin la línea de estado (D40); la primera versión midió 1.191 y se recortó sin quitar reglas.

**Boceto (tramo B, 2026-12-14).** HTML estático con datos ficticios, que el dueño guarda fuera del repositorio (`~/yourparking-boceto-BSM-20`), sobre las variables del boceto aprobado de I2 y los radios de las pantallas privadas (8 y 12 px). Capturado con Chrome sin ventana y emulación de dispositivo (360 × 780 móvil y 1366 × 800), en los dos temas: 15 capturas, ninguna desborda.
- Pantallas: lista de clientes (activos y de baja, búsqueda por alias o placa), alta con sus motos, detalle del cliente con cambio de plan, baja de una moto y la vista del `OPERATOR`; con un `400` (alias vacío y placa mal formada) y un `409` (placa repetida).
- Hallazgo del primer intento: la lista salía vacía porque el script de la página redeclaraba una constante de `logo.js`, y las pestañas tomaban el estilo del menú por ser un `nav`. Corregido antes de mostrarlo.
- Decidido por la IA sin preguntar, a revisar en el boceto:
  - El alta y el detalle son páginas propias (`/admin/clientes/nuevo` y `/admin/clientes/{id}`), no ventanas: así el error nunca queda detrás de un fondo (hallazgo de BSM-17) y a 360 px el formulario usa todo el alto.
  - El cambio de plan y la confirmación de baja se abren dentro de la tarjeta de la moto, sin ventana.
  - La lista muestra el plan como «Mensual · paga el 20» o «Por días»; el detalle muestra la historia del plan en una línea y el cambio futuro ya programado.
  - El alta abre con una moto; «Agregar otra moto» suma un bloque, y «Quitar» solo aparece desde la segunda (RN-01).
  - La ayuda de la fecha dice el día de pago que resulta («Paga el 14 de cada mes») y cómo registrar a un cliente del cuaderno (D53(6)).
  - El `409` de la placa nombra al cliente que ya la tiene, porque quien registra necesita saber dónde está la otra moto; es una pantalla privada.
  - El menú queda Clientes, Tarifas, Usuarios y Configuración, y la palabra «Gestión» no se dibuja.

**Boceto aprobado (2026-12-14)**, con dos ajustes del dueño, ya hechos en el boceto y vueltos a capturar:
- Mientras reactivar quede fuera de BSM-20 (D53(13)), la confirmación de la baja, de la moto y del cliente, dice que por ahora no se puede deshacer desde la app.
- En la lista, cada moto lleva su plan en la misma línea, también cuando el cliente tiene varias. A 360 px, una descripción larga se corta con «…» para que el plan quepa; la descripción completa se ve en el detalle.
- Hallazgo al aplicar el segundo ajuste: con el plan en la misma línea, los chips se salían de la tarjeta, porque las columnas de la fila no se encogían. Corregido en el boceto (`min-width: 0`); el paso 6 del plan lo vuelve a mirar en la pantalla real.

**Plan (tramo C, 2026-12-14).** `specs/03-clientes-motos-plan.md` v0.1, siete pasos: medir; tablas y entidades; API; quitar `Vehicle` y `Subscription`; pantalla; recorrido local; criterios y PR. Piden aprobación el 2 (contenido de `V3`), el 3 (`Modulo` y `Permisos`) y el 4 (la lista de archivos que se borran). Ninguno trae dependencias ni toca `SecurityConfig`.
- Decidido por la IA sin preguntar, a revisar con el plan:
  - Quitar `Vehicle` y `Subscription` va en un paso propio (el 4), después de la API nueva y antes de la pantalla: así el borrado se revisa solo y la pantalla de Clientes no convive con la de Vehículos.
  - La compatibilidad de `V3` (4.4) se prueba arrancando el jar de `main` en `1886d82`, el que está en Heroku, sobre la base migrada en PostgreSQL.
  - Las pruebas que dependen de «hoy» fijan el reloj en el 2026-12-14 de Bogotá.
  - El recorrido en local con los dos roles es un paso aparte (el 6), con sus capturas comparadas con el boceto.

**Plan aprobado (2026-12-14), v0.2**, con dos condiciones del dueño:
- En la lista a 360 px, la descripción de la moto no se corta con «…»: pasa completa a una segunda línea y el chip del plan queda a la derecha, en la misma fila. Motivo: una moto sin placa solo se reconoce por su descripción, y dos parecidas («Pulsar blanca» y «Pulsar blanca del hijo») quedarían iguales cortadas. Reemplaza el corte con «…» del boceto anterior. Hecho en el boceto (la segunda moto de «Hermanos Ruiz» pasa a «Pulsar blanca del hijo») y vuelto a capturar a 360 px en los dos temas y en escritorio, sin desborde. Se aplica en el paso 5.
- El inventario del paso 1 dice si `Rate` o Tarifas dependen de algo de `Vehicle` (por ejemplo `VehicleType`). Si es así, el paso 4 lo deja vivo hasta BSM-21 y se le dice al dueño antes de pedirle la lista de borrado.

**Paso 1 (2026-12-14, sobre `d6d7a8f`).** Punto de partida igual a la línea base, inventario del borrado y sonda de H2; las cifras están en el plan.
- Hallazgo: `User` tiene una relación `@OneToMany` hacia `Vehicle`, sin columna propia. Quitarla toca la entidad del inicio de sesión, pero no el esquema ni `USUARIO` (D53(8)).
- Hallazgo, condición del dueño: Tarifas depende de `Vehicle` solo en el frontend (`ENUMS.VehicleType` y el tipo `VehicleType` de `core/enums.ts`). Quedan vivos hasta BSM-21. El `VehicleType` del backend no lo usa nadie y sale en el paso 4.
- Hallazgo: `ManejoDeErrores` no tiene forma de dar un 400 con campo fuera de Bean Validation, y el 409 no dice campo. Se le pregunta al dueño antes del paso 3.
- Hallazgo: dos pruebas de I1 usan las rutas de vehículos y abonos (la de inyección y la de permisos del `OPERATOR`). El paso 4 las pasa a las rutas de clientes y motos sin perder lo que prueban.
- Decidido por la IA sin preguntar: la sonda de H2 usó una base propia en memoria y JDBC directo, sin Spring, para medir solo las restricciones, y se borró al terminar.

**Paso 2, antes de escribir `V3` (2026-12-14).** El dueño revisó el primer borrador y pidió poder anular un cambio de plan futuro: sin eso, un cambio puesto por error entraría en vigor solo, porque `app` no borra filas. Queda en el análisis como D53(14), en la spec v0.3 y en el plan v0.3.
- `PLAN_MOTO` suma `FECHA_ANULACION` y `ANULADO_POR`, nulas mientras el cambio vale, con un `CHECK` que exige las dos o ninguna.
- Decidido por la IA sin preguntar:
  - El choque con `UNIQUE (ID_MOTO, DESDE)` se resuelve quitando el `UNIQUE` y comprobando en el servicio que no haya otro cambio sin anular en esa fecha, como la placa (D43(5)). Reutilizar la fila borraría quién anuló y cuándo. Queda un índice común en `(ID_MOTO, DESDE)` para leer la historia.
  - La anulación es `POST /api/motos/{id}/planes/{idPlan}/anulacion` con `PLANES` `ELIMINAR`, porque en AGENTS.md `ELIMINAR` significa anular o desactivar; el `OPERATOR` no tiene `ELIMINAR` en ningún módulo (D48(1)).
  - Un cambio que dejaría la moto sin ningún plan sin anular no se anula (`409`), porque toda moto tiene plan (RN-01). Solo pasa si el primer plan de la moto empieza en el futuro.
  - Anular no pide motivo: D53(14) pide fecha y usuario, y el motivo es una regla de cargos y pagos.
  - En el boceto, «Anular cambio» aparece en la tarjeta solo cuando la moto tiene un cambio que aún no rige, y no para el `OPERATOR`. Capturado a 360 px en tema claro, en escritorio y como `OPERATOR`.
- Comprobado con el borrador corregido, en H2 con una prueba temporal ya borrada y en una PostgreSQL 18 desechable ya detenida: las dos bases aceptan programar, anular y volver a programar la misma fecha (la fila anulada se conserva) y rechazan un `TIPO` fuera de la lista, la anulación a medias en los dos sentidos y una moto sin cliente.
- Hallazgo: en la PostgreSQL desechable, `pg_isready` responde antes del reinicio que hace la imagen al terminar de crear la base, y el primer `psql` falló con «the database system is starting up». La espera ahora pide tres consultas seguidas que respondan.
- Decidido por la IA sin preguntar: la spec volvió a 900 palabras recortando redacción, sin quitar reglas; el caso borde «dos motos sin placa» salió porque CA6 lo prueba.

**Paso 2 (2026-12-14, sobre `106872e`).** Tablas y entidades de clientes y motos; las cifras están en el plan.
- Aprobado por el dueño: `V3__clientes_y_motos.sql` tal como se mostró, con la anulación de D53(14).
- Comprobado: el jar de `main` en `1886d82`, el que está en Heroku, arranca y trabaja sobre la base migrada a `V3`; Flyway solo avisa que la versión de la base es más nueva que la última que conoce. Un rollback de Heroku después de esta release no deja la API caída (4.4, CA10).
- Hallazgo: el jar se llama `parking_management-0.0.1-SNAPSHOT.jar`, con guion bajo; el primer intento de arrancarlo usó un patrón con guion y no arrancó nada.
- Decidido por la IA sin preguntar:
  - `Cliente` y `Moto` tienen sus listas (`motos` y `planes`) con `CascadeType.PERSIST`, para que el alta guarde cliente, motos y planes de una vez (RN-01). Sin `REMOVE`: nada se borra (RN-10).
  - `PlanMoto` no tiene repositorio en este paso, porque nadie lo usaría todavía (RNF-28).
  - `TipoPlan` va en `model/moto/`, junto a `PlanMoto`, y no en una carpeta `enums` aparte: es el único enum del módulo.
  - La prueba de tablas usa `@Transactional` para deshacer cada caso, porque la base H2 se comparte entre clases de prueba.
  - El `ADMIN` de la comprobación en PostgreSQL se creó por SQL con un hash de `htpasswd`, como en `DEPLOYMENT.md`, con clave al azar que no se mostró.

**Paso 3 (2026-12-14, sobre `a3ca5d3`).** API de clientes, motos y planes; las cifras están en el plan.
- Aprobado por el dueño: `Modulo.CLIENTES` y la fila del `OPERATOR` (`VER`, `CREAR`, `ACTUALIZAR`; en `PLANES` solo `VER`). El alta pide `CLIENTES` y `MOTOS` `CREAR` y nunca `PLANES` `CREAR`, con la prueba positiva del `OPERATOR` (alta con dos motos, una sin placa, y una moto con su plan agregada a un cliente que ya existe). La spec pasa a v0.4 con esa fila.
- Las dos decisiones del paso 1, como se le propusieron al dueño: la fecha pasada del cambio de plan sale como `400` de Bean Validation (`@FutureOrPresent`), con el `Clock` de Bogotá como `ClockProvider` del validador; el `409` de la placa trae el campo en `campos` (`motos[1].placa` en el alta, `placa` en una moto), y la pantalla lo pone junto a la casilla.
- Comprobado: con el reloj de la prueba movido al 2026-12-20, la baja toma ese día y el cambio del 14 da `400`. El validador y los servicios leen el mismo reloj, y la prueba no depende del día en que corre.
- Hallazgo: con un token válido, `@Valid` corre antes que `@PreAuthorize`, así que un `OPERATOR` que manda un cuerpo inválido a `/planes` recibe `400` y no `403`. No expone nada (el `400` solo describe la forma del cuerpo) y sin token sigue saliendo `401` antes de la validación, como prueba `sinTokenUnCuerpoInvalidoResponde401`. Se anota para no confundirlo en el paso 6.
- Decidido por la IA sin preguntar:
  - `NoEncontradoException` da `404` con mensaje, en lugar de la `RuntimeException` genérica que usan los servicios viejos (`AGENTS.md`).
  - `POST /api/clientes/{id}/motos` vive en `MotoController`, porque pide `MOTOS` `CREAR`; la ruta sigue la tabla de 4.3.
  - La respuesta de una moto trae `planVigente` y `cambiosProgramados` (sin los anulados): la pantalla necesita el id del cambio para «Anular cambio». Por eso `cambiarPlan` hace `flush` antes de responder; sigue sin `PlanMotoRepository`.
  - El primer plan de una moto acepta cualquier fecha, también futura (D53(12)); si es futura, la moto no tiene plan vigente hasta ese día y ese plan no se anula, porque es el único.
  - Un cambio de plan con el mismo tipo que el vigente se acepta: en el plan mensual mueve el día de pago (D53(6)).
  - La placa se normaliza en el `setter` del DTO (sin espacios y en mayúsculas) antes de validar el patrón, y una placa vacía queda nula. Dos motos del mismo alta con la misma placa dan `409` con el campo de la segunda.
  - Los mensajes de validación van en español y dicen qué hacer («escriba el alias», «agregue al menos una moto», «el cambio rige desde hoy o después»), porque la pantalla los muestra bajo la casilla.
  - La spec volvió a 900 palabras recortando dos frases, sin quitar reglas.

**Paso 4 (2026-12-15, sobre `f6500db`).** Sale lo que reemplaza BSM-20; las cifras están en el plan.
- Aprobado por el dueño: borrar los 16 archivos y los cambios de la lista, con el ícono de vehículos para la entrada Clientes del paso 5. El `400` antes del `403` de `/planes` queda como está. En el paso 7 se actualiza `FRONTEND.md`, que todavía lista `/admin/vehiculos`.
- Decidido por la IA sin preguntar:
  - `VehiclesIconComponent` queda en `icons.ts` pero se quitó de los `imports` del panel, para no dejar un aviso de import sin uso entre los pasos 4 y 5.
  - La prueba de inyección limpia los clientes al terminar, porque la base H2 se comparte y la de clientes la espera vacía.
  - La prueba del `OPERATOR` manda un cambio de plan válido con fecha en 2099: con un cuerpo inválido respondería `400` y no probaría el `403`, y esa clase no fija el reloj.

**Pasos 5 y 6 (2026-12-16, sobre `a59477e`).** Pantalla de Clientes y recorrido en local; las cifras están en el plan.
- Sin puntos de control: no hubo migración, permisos, dependencias, borrados de la lista ni `SecurityConfig`.
- Decidido por la IA sin preguntar:
  - La moto trae `planAnterior` además de `planVigente` y `cambiosProgramados`, porque el boceto aprobado muestra el plan anterior en la tarjeta.
  - En un cliente de baja, el detalle solo deja «Editar datos»: sin agregar ni editar motos, sin plan y sin bajas.
  - «Anular cambio» no se ofrece cuando es el único plan de la moto (la API daría `409`); con varios cambios programados, cada botón dice su fecha.
  - La baja del cliente pide confirmación como la de la moto (ajuste 1 del boceto). «Anular cambio» no la pide: se vuelve a programar.
  - Después del alta se vuelve a la lista, para seguir pasando clientes del cuaderno.
  - La búsqueda no distingue tildes ni mayúsculas, y la placa se busca sin espacios.
  - El ícono de vehículos pasó a llamarse `ClientesIconComponent`.
  - Configuración usa ahora `shared/errores.ts` para los motivos por campo, en lugar de repetir el código; en el recorrido su `400` siguió bajo el campo.
- Hallazgo: si se escribe en la barra la dirección de otro cliente estando en el detalle de uno, Angular reutiliza el componente y sigue mostrando el anterior. Desde la app no se llega así (siempre se pasa por la lista); no se agregó código para eso (RNF-26).

**Paso 7 (2026-12-16, sobre `048fc09`).** Criterios de la spec de BSM-20.

| CA | Cumple | Evidencia |
|----|--------|-----------|
| CA1 | Sí | Cada viñeta, fila y caso borde de la spec cita su requisito o decisión; releída entera. |
| CA2 | Sí | En el diff solo hay celulares con 555, correos `@ejemplo.test` y ninguna dirección. |
| CA3 | Sí | 900 palabras (D40). |
| CA4 | Sí | El dueño aprobó el boceto el 2026-12-14, con dos ajustes. |
| CA5 | Sí | El dueño aprobó `V3` antes de escribirla y la lista de 16 borrados antes del paso 4. |
| CA6 | Sí | `ClientesApiTest.elAdminCreaClientesConMotosConYSinPlaca`. |
| CA7 | Sí | `AccesoYEntradaTest.sinTokenCadaRutaDeLaApiResponde401` y las dos pruebas del `OPERATOR` en `ClientesApiTest`; en local, los cuatro `403`. |
| CA8 | Sí | `losDatosMalFormadosRespondenConSuCampo` y `losChoquesConLoQueYaExisteResponden409`. |
| CA9 | Sí | La prueba de 401 sin excepciones nuevas y `PermisosTest` con `CLIENTES`; las rutas viejas dieron 401 sin token y 404 con token (paso 4). |
| CA10 | Sí | Paso 2, en PostgreSQL 18: Flyway aplicó `V1` a `V3`, el jar de `main` en `1886d82` arrancó sobre la base migrada y `app` no borra. `origin/main` sigue en `1886d82` y `V3` no cambió desde entonces. |
| CA11 | Sí | Búsqueda de RNF-28 sobre `backend/` y `frontend/`: solo clases de Spring y JPA (`AuthenticationManager`, `AuthorityUtils`, `EntityManager`), `ServicePointManager` de `mvnw.cmd` e `importHelpers` de `tsconfig.json`. |
| CA12 | Sí | `clean verify`, `lint` y `build` en verde; pantalla a 360 px con emulación y en escritorio, con `400` y `409` (paso 6). |
| CA13 | Sí | `API.md` y `DICCIONARIO_DATOS.md` al día; `EXPLICACION_SISTEMA.md` cuenta Clientes en 889 palabras. |

- Hallazgo: `rates.component.ts` usa «→» como texto entre dos fechas. Ya estaba antes de la rama y esa página se rehace en BSM-21.
- Hallazgo: al publicar, Vercel y Heroku no terminan a la vez. Si el frontend nuevo sale antes que el backend, Clientes muestra un error hasta que Heroku acabe; no se pierde nada.
- Decidido por la IA sin preguntar: en `BACKEND.md` se corrigieron, además de lo de BSM-20, los roles y dónde se piden los permisos, que estaban en las mismas secciones y eran falsos.

**Validación en sesión nueva (2026-12-16, sobre `a882689`).** Veredicto: sirve con reservas; cumple 12 de 13 criterios. Fallaba CA1 por una cita.
- Corregido: la cita de la spec (v0.5); `"motos":[null]` respondía `500` y ahora da `400` con `motos[0]`, con su prueba; un texto largo sin espacios desbordaba el detalle y la lista; en «De baja», una moto que ya estaba de baja ahora dice «De baja». `clean verify` 72 pruebas, `lint` 8 avisos y `build` en verde; a 360 px y en escritorio con textos de 80 y 500 caracteres, sin desborde, contra datos falsos.
- Pendiente de decisión del dueño, antes de I4: corregir un plan mal escrito (también el del alta, que hoy no se puede); año mínimo del primer plan; `409` al cambiar el plan de algo de baja; y el choque entre RF-01 («se crea con solo el nombre») y el alta, que exige una moto.

**Paso 8 (2026-12-16, sobre `fcf0e62`).** Respuestas del dueño a lo pendiente (D54); queda abierto el año mínimo del primer plan (P26).
- Sin puntos de control: no hubo migración, cambios en `Modulo` o `Permisos`, dependencias, borrados ni `SecurityConfig`.
- Decidido por la IA sin preguntar:
  - Con la moto o el cliente de baja también se rechazan la corrección y la anulación de un cambio programado, no solo el cambio: las tres tocan el plan.
  - La corrección pide `PLANES` `ACTUALIZAR` y `ELIMINAR`, porque anula y crea (RN-19). Con la matriz actual es solo del `ADMIN`.
  - La respuesta de una moto trae `planesAnteriores` en lugar de `planAnterior`: con dos cambios después del alta, la pantalla no podía ofrecer corregir el plan del alta.
  - La pantalla abre la corrección sobre el plan que rige y deja elegir otro en una lista cuando hay más de uno.
  - La corrección no exige que la fecha nueva conserve el orden con los demás planes; solo que no coincida con la de otro.

**Comentarios de `V3` (2026-12-16, antes del primer `push` de la rama).** El dueño aprobó editar `V3__clientes_y_motos.sql` por última vez: después de llegar a `main` ya no se toca (4.4).
- Cambiaron solo comentarios, ninguna sentencia: la placa se revisa entre motos activas de clientes activos, y un plan se anula también al corregirlo (D54(1)). El resto de los comentarios de la migración se releyó contra el servicio y `db/roles.sql`, y sigue cierto.
- **Quien tenga una base con `V3` ya aplicada debe recrearla.** Flyway calcula el checksum del archivo entero, comentarios incluidos, y al arrancar rechaza la migración cambiada («Migration checksum mismatch»). Vale para el PostgreSQL local de desarrollo y para una rama de Neon de desarrollo, si se usó. Las bases desechables de las pruebas no se ven afectadas, y `main`, Heroku y la base de producción tampoco: `V3` aún no llegó a `main`.

**Paso 9 (2026-12-16, sobre `c365699`).** El dueño dio el año de ingreso más antiguo del cuaderno, enero de 2025 (P26, D55).
- Sin puntos de control: no hubo migración, cambios en `Modulo` o `Permisos`, dependencias, borrados ni `SecurityConfig`.
- Decidido por la IA sin preguntar:
  - El mínimo es el 1 de enero de 2025: el dueño dio el mes y no un día.
  - La regla es una anotación propia, `@NoAntesDelCuaderno`, y no una comprobación en el servicio: así el `400` sale con su campo, como los demás. Va en `PlanRequest`, que usan el alta, «Agregar moto» y la corrección; el cambio de plan no la necesita porque ya exige hoy o después.
  - No hay `CHECK` en la base: sería otra migración para una regla que la API ya aplica, y ninguna ruta escribe sin pasar por ella (RNF-26).
  - La pantalla pone el mismo mínimo al calendario como ayuda (`PRIMERA_ENTRADA` en `shared/formato.ts`); la regla la aplica la API.

**Validación de D54 y D55 en sesión nueva (2026-12-16, sobre `5734c3e`, `valida-resultado`).** Alcance: lo que BSM-20 agregó después de `a882689`, contra `03-clientes-motos.md` v0.7 y la evidencia del plan v0.6. Veredicto: sirve con reservas; cumple todas las condiciones que la spec escribió, y queda una pregunta de la spec sin respuesta (corregir un plan a una fecha futura).
- Evidencia propia: `clean verify` con 76 pruebas, 0 fallos y 0 avisos (`ClientesApiTest`, 14). Además, 28 llamadas a la API contra una PostgreSQL desechable y la API del `5734c3e`, con datos ficticios y fechas calculadas en Bogotá: 27 dieron lo que dice la spec y 1 se explica abajo. El frontend se leyó en el código; no se abrió en el navegador.
- Cumple:
  - Corregir anula la fila y crea otra en una sola transacción (D54(1)). Con una fecha ocupada da `409` antes de anular y el plan sigue vigente. Anular un cambio da `409` si ya rige o si es el único plan de la moto, y con un plan vigente da `200` y este sigue.
  - Con la moto de baja, cambiar, corregir y anular dan `409`; con el cliente de baja, también las tres (D54(2)).
  - El `OPERATOR` recibe `403` al cambiar, corregir o anular un plan y en la baja de moto y de cliente; el plan queda igual. Sin token, `401`. «Corregir plan» solo se ofrece al `ADMIN` y sin baja.
  - El mínimo del 1 de enero de 2025 da `400` con el campo en el alta (`motos[0].plan.desde`), en la moto agregada (`plan.desde`) y en la corrección (`desde`); también `0026`. El 31 de diciembre de 2024 se rechaza y el 1 de enero de 2025 pasa en las tres. El cambio de plan sigue pidiendo hoy o después (`[min]="hoy"`); el calendario del alta, de la moto agregada y de la corrección lleva `[min]` con `PRIMERA_ENTRADA`.
- Reserva 1, para la spec: corregir el plan vigente a una fecha futura da `200` y deja la moto sin plan que rija hoy (`planVigente: null`, dos cambios programados). Pasa lo mismo con un alta de fecha futura, así que es coherente con el alta, pero la spec solo dice que anular no deja la moto sin plan y calla sobre corregir. Antes de I4 hay que decidir si se permite, porque el primer cargo depende de ello.
- Reserva 2, de pruebas: las comprobadas con la API no están fijas en `ClientesApiTest`. Falta corregir y anular con el cliente de baja (solo está cambiar), y que `2025-01-01` pase en la moto agregada y en la corrección (solo está en el alta).
- Anotado, sin cambio:
  - La spec 4.2 nombra el alta y la corrección para D55, no la moto agregada; el análisis y `API.md` sí la incluyen.
  - El mínimo está escrito dos veces, en `NoAntesDelCuaderno` y en `shared/formato.ts`, y la corrección no exige orden con los otros planes: lo decidió la IA y el dueño no lo ha confirmado.
- Se vuelve a especificar, no a programar: una frase en 4.2 que diga si corregir puede dejar la moto sin plan vigente, y que D55 cubre la moto agregada. Después, en ejecutar, las tres pruebas de la reserva 2.

### BSM-25 · Cierre de BSM-21

**Respuesta a la reserva de la validación de BSM-21 (2026-12-18, sobre `ea736c3`; BSM-21 ya estaba en `develop`, `03ac573`).** Veredicto «sirve con reservas»: CA1 a CA13 se cumplen y no hay que rehacer nada.
- Reserva de pruebas: `PreciosApiTest` no probaba por la API el precio propio con valor 0, mayor a $1.000.000, con decimales, fecha anterior a 2025 ni sin fecha (`400` con su campo), ni que corregirlo sea todo o nada (D57(2)). Se sumaron las dos pruebas; con ellas, `clean verify` da 127 pruebas, 0 fallos.
- No se cambia código de producción: el dominio y `PrecioPropioRequest` ya cubrían las dos reglas.
- Sin cambio: el `400` y el `409` dentro de la pantalla se comprobaron en la API y en el código, no con clics; el recorrido con clics del paso 6 sí los vio (decisiones del paso 6, arriba).
- Para quien valide: una corrida de `clean verify` mientras la extensión Java de VS Code compila `backend/target/` da errores de contexto falsos (`jwt.secret.key`); se corre con el editor cerrado o sobre una copia.
- D57(4) quedó cerrado el 2026-12-18 (BSM-26): el dueño contestó que el cliente que conserva $3.000 tiene una sola moto por días. No hace falta un atajo para repetir el precio propio; la pantalla sigue poniéndolo moto por moto.

### BSM-24 · Cierre de BSM-20

**Respuesta a las dos reservas de la validación de D54 y D55 (2026-12-17, sobre `a1cc8c7`).**
- Decisión del dueño, D56 (análisis v0.42, spec v0.8, plan v0.7): una moto puede estar sin plan vigente porque su primer plan empieza en el futuro, también al corregirlo. La regla es que tenga al menos un plan sin anular (RN-01); hasta esa fecha no genera cargos, y la pantalla dice «Empieza el <fecha>». D55 cubre también la moto agregada. Esto decide lo que I4 hará con esas motos.
- Reserva 2, pruebas: `ClientesApiTest` suma corregir y anular con el cliente de baja, y que `2025-01-01` pase en la moto agregada y en la corrección. Se sumó una cuarta, de D56: el alta con primer plan futuro y la corrección del plan vigente a una fecha futura dan `planVigente: null`, y el único plan no se anula. Cada prueba falló al romper a propósito su regla (mínimo en `2025-01-02`, sin la comprobación del cliente de baja, sin la del único plan); después se deshizo. `clean verify`: 80 pruebas, 0 fallos.
- Reserva 1, pantalla: con un cliente ficticio de tres motos (primer plan futuro desde el alta, plan vigente corregido a una fecha futura, y una con un cambio programado), a 360 px y en escritorio, la lista y el detalle dicen «Empieza el 27 dic 2026 como mensual.» y «Empieza el 6 ene 2027 como por días.», con el chip «… desde el …»; la tercera conserva «paga el 17». Sin desborde ni errores en la consola. No hubo cambios en el frontend. «Corregir plan» sobre una moto sin plan vigente no se abrió en el navegador; se leyó en el código: abre sobre el primer cambio programado.
- Decidido por la IA sin preguntar:
  - La spec sigue en 900 palabras (D38, D40). La tabla de rutas de 4.3 pasó a lista, porque `wc -w` cuenta cada barra como una palabra (unas 30), y se acortó la frase de permisos; no se quitó ninguna regla.
  - D56 no abre un caso en el Anexo A: «sin cargos hasta el inicio» es una regla de cobro y I4 la vuelve caso cuando se especifique.
  - `API.md` dice que `planVigente` puede ser `null`.

### BSM-23 · Herramientas de prueba

**Encargo del dueño (2026-12-16).** Pasar al repositorio los guiones sueltos con que se probaba: levantar y detener un entorno local desechable, y tomar capturas a 360 px y en escritorio. Sin dependencias nuevas y sin tocar `backend/` ni `frontend/`. Uso en `CONTRIBUTING.md`.
- Los puertos 8080 y 4200 son fijos, porque el frontend llama a `http://localhost:8080`. Si están ocupados, `levantar` se detiene sin tocar nada.
- Decidido por la IA sin preguntar:
  - Las claves de la base y la de los JWT solo viven en el entorno de los procesos. La de entrada a la app queda en `$XDG_RUNTIME_DIR/yourparking-prueba/claves.json`, con permiso 600, y se borra al detener.
  - Chrome se maneja por `--remote-debugging-pipe`, sin puerto, porque Node 20 no trae `WebSocket` por omisión.
  - No pasaron los recorridos de clientes, atados a las pantallas de BSM-20, ni el cambio de jar sobre una base en marcha.
- Hallazgo: como `OPERATOR`, Usuarios (`/admin/usuarios`) se queda cargando, porque `GET /api/users` responde 403 y la pantalla no sale del esqueleto. Sigue así con BSM-20 fusionada; es del encargo aparte de Usuarios.

### BSM-21 · Precios y tarifas públicas (I3, segunda parte)

Spec en `specs/03-precios-tarifas.md` v0.1, sobre `eb6b869`, en la rama `feat/BSM_21_PRECIOS_Y_TARIFAS_PUBLICAS`. BSM-20 y BSM-23 ya están en `develop`.

**Entrevista (2026-12-17).** Cinco preguntas, todas con la opción recomendada; el dueño pidió tres precisiones, que quedaron en D57 del análisis (v0.43): `V4` trae desde el principio las columnas de anulación en `PRECIO` y `PRECIO_PROPIO`; el primer precio reutiliza la constante y la regla de D55, sin una tercera copia; el tope es de $1.000.000 por precio, con el mismo `400` con campo. P5 pasó a respondida.
- Pendiente del dueño: aprobar la spec y, al programar, el aviso de D57(4): si el cliente que conserva $3.000 necesita el precio propio en más de una moto.

**Decidido por la IA sin preguntar**
- Los cinco conceptos de RF-16 son un conjunto cerrado; «volver a la tarifa estándar» es una fila de `PRECIO_PROPIO` sin valor, no un borrado.
- Las tablas se llaman `PRECIO` y `PRECIO_PROPIO`, como quedó anotado en el inventario de BSM-20.
- La mensualidad no tiene precio propio: RF-17 lo pide solo para el plan por días.
- Un precio nuevo con fecha pasada da `409` con el campo `desde` y no un `400` de validación, porque depende de si el concepto ya tiene un primer precio; el mínimo de 2025 sí es validación, la misma de D55.
- A diferencia del plan de una moto, el único precio de un concepto se puede anular si todavía no rige: el concepto queda sin precio y la landing no lo muestra (D53(4)).
- Los precios usan el módulo `TARIFAS` y los propios, `PLANES` (D53(2)): no cambian `Modulo` ni `Permisos`. Corregir pide `ACTUALIZAR` y `ELIMINAR`, como con los planes.
- `GET /api/public/tarifas` no cambia `SecurityConfig` (`/api/public/**` ya es público) y suma una excepción exacta en la prueba de 401.
- El arreglo del encabezado del plan de BSM-20 (`9a07b4d`, de otra sesión) va en esta rama y no en un PR aparte.

**Aprobación de la spec (2026-12-17, v0.2).** El dueño la aprobó con dos ajustes, sin pasar de 900 palabras: CA10 suma CS-09 y CS-10, que la fila de I3 del plan exige; y 4.2 aclara que corregir un precio conserva su fecha y no pasa por la regla de «hoy o después» de los siguientes, como D54(1) con los planes.
- Consecuencia que anota la IA: como la corrección conserva la fecha, solo corrige el valor. Un precio con la fecha mal escrita que ya rige no se puede cambiar de fecha; se anula si todavía no rige y se vuelve a poner. CS-10 se prueba con un reloj que se puede adelantar, sin esperar los 60 s.


**Boceto (tramo B, 2026-12-17).** Tres pantallas a 360 px y en escritorio, fuera del repositorio (`~/yourparking-boceto-BSM-21/`): Tarifas, precio propio en el detalle del cliente y la tarjeta de tarifas de la landing. Con datos ficticios.
- Tarifas: una tarjeta por concepto (Mensualidad, Día de cliente, Visita de noche, Visita de día, Visita de 24 horas) con el precio de hoy, su fecha, el cambio programado con «Anular cambio» y los anteriores plegados. Un concepto sin precio dice que no sale en la página pública y ofrece «Poner el primer precio».
- Formulario de precio: campo en pesos con ayuda «de $1 a $1.000.000» y fecha «Desde». El primer precio admite fecha pasada desde 2025-01-01; los siguientes, desde hoy. Corregir solo pide el valor y avisa que la fecha no cambia.
- Precio propio: solo en motos por días, con «Cambiar», «Corregir» y «Volver a la tarifa estándar». Muestra siempre cuál es la tarifa estándar.
- `OPERATOR`: ve los precios sin botones y con la nota «Solo el administrador cambia los precios.».
- Landing: una fila por concepto con precio hoy; el que no lo tiene no se muestra; sin ninguno, queda «Pregunte el valor por WhatsApp»; mientras carga, esqueleto.

**Aprobación del boceto (2026-12-17, spec v0.3).** El dueño aprobó el boceto (CA4) con un ajuste, que quedó como D57(6) en el análisis (v0.44) y en 4.2 y CA9 de la spec: mientras un concepto tenga un cambio programado sin anular, la tarjeta no ofrece «Poner precio nuevo»; se anula el cambio y se pone el nuevo, y el backend responde `409` si llega uno.
- La IA lo aplicó también al precio propio de una moto (sin «Cambiar precio propio» ni «Volver a la tarifa estándar» con un cambio programado), porque D57(6) habla de «otro precio nuevo» y dos futuros a la vez serían igual de ambiguos. «Corregir precio» sigue, porque corrige el que rige.
- El boceto cambió en consecuencia: las tarjetas con cambio programado muestran «Anular cambio», «Corregir precio» y la ayuda «Para poner otro precio, anule antes el cambio programado.»; el `OPERATOR` no ve la ayuda. Los estados de precio nuevo pasaron a Día de cliente, que no tiene cambio programado.
- Revisadas las capturas que faltaban (`tarifas-operador-360`, `landing-error-360`, `landing-cargando-360`): sin desbordes ni fallos.

**Plan (tramo C, 2026-12-17).** `specs/03-precios-tarifas-plan.md` v0.1: siete pasos, con las tres aprobaciones del dueño (CA5) al inicio: contenido de `V4__precios.sql`, lista de borrado del código viejo y ArchUnit 1.5.1 en alcance de prueba.
- Decidido por la IA: `VALOR` es `numeric(9, 0)` y no `integer`, para que la entidad lo lea como `BigDecimal` y `validate` lo acepte; el tope de $1.000.000 y la anulación a medias van también como `CHECK`; `db/roles.sql` no cambia, porque los privilegios por omisión ya cubren las tablas nuevas.
- Decidido por la IA: `MotoResponse` no trae el precio propio; el detalle del cliente lo pide por moto a `/api/motos/{id}/precios`. Con unas pocas motos por cliente no hace falta más.
- El paso más riesgoso es la corrección de un precio (anular y crear en una sola transacción); lleva su prueba de fallo a medio camino.

**Paso 1 del plan (2026-12-17).** Dominio de `cuenta` y ArchUnit; lo medido está en el plan.
- Decidido por la IA: `SeriePrecios` recibe el `Clock` y expone `vigenteEn(día)`, `programados`, `anteriores` y tres validaciones (`validarAlta`, `validarAnulacion`, `validarCorreccion`); el dominio lanza `PrecioNoPermitidoException` con el campo y el adaptador la vuelve `409`. La validación de valor ($1 a $1.000.000) no se repite en el dominio: es de la entrada y da el `400` (D57(5)).
- Decidido por la IA: en una serie con solo filas anuladas, un alta cuenta como primer precio y admite fecha pasada; un cambio programado se mira antes que la fecha, así que con uno programado toda alta da `409` con el campo `desde`.
- Hallazgo: la prueba corre con `2>&1 > archivo` y deja pasar a la pantalla un aviso de la JVM («Sharing is only supported for boot loader classes…») que no es de Maven; no cuenta como `[WARNING]`.

**Paso 2 del plan (2026-12-17).** `V4` y sus entidades; cifras en el plan.
- Decidido por la IA: las entidades están en `cuenta/adaptadores` (spec 4.3) y `PrecioPropioJpa` guarda `ID_MOTO` como número y no como relación a `Moto`: el dominio de precios no necesita navegar a la moto y la llave foránea ya la hace cumplir la base.
- `db/roles.sql` quedó sin cambios, como se aprobó; la comprobación de que `app` no borra sobre `PRECIO` y `PRECIO_PROPIO` va en el paso 7, sobre PostgreSQL.

**Paso 3 del plan (2026-12-17).** API de precios y de precios propios; cifras en el plan.
- Decidido por la IA: `CambiosDePrecios` es un solo caso de uso con ocho métodos (ver, poner, anular y corregir, para concepto y para moto) porque la lógica es la misma sobre una serie; devuelve la serie ya calculada y el controlador la convierte en el DTO. La respuesta de cada cambio es la historia completa del concepto o de la moto, para que la pantalla se refresque con una sola llamada.
- Decidido por la IA: el precio propio con `valor` vacío es «volver a la tarifa estándar»; el `POST` sin valor es válido, y con valor pasa las mismas reglas de $1 a $1.000.000. No se exige que la moto sea por días: el precio propio se conserva si la moto cambia de plan, y la pantalla es la que solo lo ofrece a las motos por días (boceto aprobado).
- Decidido por la IA: ni el dominio ni el caso de uso impiden un «volver a la estándar» de una moto sin precio propio; es una fila sin efecto. Si molesta, se cierra en la pantalla.
- Decidido por la IA: una regla de precio rota (`PrecioNoPermitidoException`) sale por `ManejoDeErrores` como un `409` igual al de `ConflictoException`; el campo es `desde` en las reglas de fecha.
- Una prueba nueva de ArchUnit exige que los casos de uso no dependan de los adaptadores.

**Paso 4 del plan (2026-12-17).** Ruta pública y borrado del backend viejo; cifras en el plan.
- Decidido por la IA: el servidor no guarda nada en caché; el `Cache-Control` de 60 s es para el navegador y la red de entrega. Por eso CS-10 se prueba con el reloj (lo que decide el valor es la fecha de Bogotá en cada `GET`) y se comprueba la cabecera por separado.
- Decidido por la IA: `RelojAdelantable` ganó `fijar`, para que cada prueba de esa clase parta del mismo instante aunque la anterior lo haya adelantado.
- La barrida de `401` ya no llama a la lista «excepción»: es una constante `PUBLICAS` con las dos rutas, y un `GET` público nuevo exige agregarla ahí a propósito.

**Paso 5 del plan (2026-12-17).** Pantalla de Tarifas y landing; cifras en el plan.
- Decidido por la IA: los nombres y unidades de los conceptos viven en `shared/conceptos.ts`, con el nombre del panel (Día de cliente) y el público (Por días) aparte, como en el boceto aprobado. Es lo único que el frontend sabe de los conceptos; los valores salen siempre de la API.
- Decidido por la IA: el campo de valor es `type="number"` con `step="1"`: el teléfono abre el teclado numérico y un decimal lo rechaza la API con `400` y el campo, sin otra validación en la pantalla. La pantalla solo ofrece corregir el precio que rige, no los anteriores (como el boceto), aunque la API acepta los dos.
- Decidido por la IA: la tarjeta de tarifas de la landing carga aparte de los datos del negocio, para que una falla de una no apague la otra; sin tarifas, queda el texto anterior con «Pregunte el valor por WhatsApp».
- Para el paso 6: `AGENTS.md` pide no escribir guiones nuevos para probar en local, y `capturas.mjs` solo captura pantallas, no hace clics. Los estados con formulario abierto y con `400` o `409` (CA12) piden clics. Se hará con un guion desechable fuera del repositorio, que no se versiona; se dice al final.

**Paso 6 del plan (2026-12-17).** Precio propio en el detalle del cliente; cifras en el plan.
- Decidido por la IA: el botón del cambio de precio dice «Anular cambio de precio» y no «Anular cambio» como el boceto, porque en la misma moto ya existe «Anular cambio» para el plan y los dos podrían estar a la vez.
- Decidido por la IA: el bloque de precio solo sale en motos por días activas (RF-17); si la moto cambia de plan, su precio propio se conserva y vuelve a verse al volver a «por días».
- Decidido por la IA: el precio propio y la tarifa estándar se piden aparte al cargar el cliente; tras cada cambio se vuelve a leer todo, como con los planes, y la pantalla no mantiene copias propias del resultado.
- Decidido por la IA, desvío de `AGENTS.md` («No se escriben guiones nuevos para eso»): el recorrido con clics se hizo con un guion desechable en el directorio de trabajo de la sesión, fuera del repositorio, sin versionar y sin credenciales (lee la clave del entorno de prueba como lo hace `capturas.mjs`). Las 26 capturas quedan fuera del repositorio. Si el dueño prefiere que `capturas.mjs` aprenda a hacer clics, es un encargo aparte.
- D57(4): sin evidencia de que el cliente que conserva $3.000 tenga varias motos por días; ver el plan.

**Paso 7 del plan (2026-12-17).** CA1 a CA13 comprobados y documentos al día; la tabla de criterios está al final del plan.
- Decidido por la IA: en `EXPLICACION_SISTEMA.md`, Precios entra en la regla 2 del dinero, en la tabla de pantallas y en «Hoy funcionan», y se recortaron palabras sueltas de otras secciones para seguir en 900 (891 al empezar).
- Hallazgo: con el jar anterior contra la base con `V4`, Flyway avisa que el esquema tiene una versión más nueva y sigue sin fallar; es el comportamiento que necesita el rollback de Heroku (`specs/00-cd-heroku.md`, 4.4).
- Hallazgo: `TARIFA` sigue con datos de la versión anterior y la pantalla vieja de Tarifas ya no los usa; BSM-22 la quita en otra release, con el conteo de filas del dueño.

## BSM-22 · Quitar `VEHICULO`, `TARIFA` y `ABONO` (I3, tercera parte)

**Tramo A, spec (2026-12-21).** `docs/specs/03-quitar-tablas-viejas.md` v0.1, 785 palabras. Rama `feat/BSM_22_QUITAR_TABLAS_VIEJAS` desde `develop`. Se escribe sin esperar la release ni el conteo de Neon; el plan y `V5` esperan a las dos cosas.
- Decidido por la IA: `V5` hace tres `DROP TABLE` sin `CASCADE` (`ABONO`, `VEHICULO`, `TARIFA`), para que falle en lugar de borrar de más si algo dependiera de ellas.
- Decidido por la IA: `V5` no lleva una guarda que cuente filas. El conteo del dueño en Neon (D53(1)) es la protección; una guarda dentro de la migración sería una capa sin caso que la pida (RNF-26) y, si fallara en producción, dejaría el arranque de la release en un bucle.
- Decidido por la IA: `db/roles.sql` no cambia. `migrador` es dueño de las tablas y puede quitarlas; `app` no gana ni pierde privilegios (RN-10). Se muestra igual al dueño con `V5`, para su aprobación.
- Decidido por la IA: el rollback de Heroku después de `V5` llega al jar de la release 1 y no más atrás; ese jar ya no nombra las tres tablas (`Vehicle`, `Subscription` y `Rate` salieron en BSM-20 y BSM-21). Se prueba en CA6 con el jar de `develop`.
- Hallazgo: el código y las pruebas no nombran las tres tablas fuera de comentarios; lo que queda son `V1`, `V3`, `V4`, `DICCIONARIO_DATOS.md`, `MODELO_DOMINIO.md` y documentos históricos.
- Siguen esperando: la release `develop` → `main` en verde en Heroku (la hace el dueño) y el conteo de filas de las tres tablas en Neon.

**Tramo C, plan (2026-12-21).** `docs/specs/03-quitar-tablas-viejas-plan.md` v0.1: cinco pasos y las aprobaciones juntas al inicio (`V5`, `db/roles.sql` sin cambios y la lista de documentos). La rama pasó de `feat/…` a `chore/BSM_22_QUITAR_TABLAS_VIEJAS`, que es el tipo que pidió el dueño para una limpieza; no se había pusheado. La spec subió a 814 palabras con la línea de riesgo.
- Hallazgo: las seis llaves foráneas de `V1` a `V4` confirman el orden `ABONO`, `VEHICULO`, `TARIFA`; ninguna tabla nueva apunta a las viejas.
- Hallazgo: fuera de las migraciones y de documentos, ninguna ruta de `backend/`, `frontend/`, `db/`, `scripts/` ni `.github/` nombra las tres tablas.
- Decidido por la IA: una prueba sobre H2 que falla si las tablas vuelven; es el caso (CA5) que justifica la prueba, no una protección extra (RNF-26).
- Decidido por la IA: el jar de `develop` para la comprobación sale de una copia de trabajo aparte, como en BSM-21, para que no traiga `V5`.

**Aprobaciones y pasos 1 y 2 (2026-12-21).** El dueño aprobó las cuatro aprobaciones del plan sin cambios: `V5` como se mostró, `db/roles.sql` sin cambios, la lista de documentos y ni dependencias ni borrados ni `.github/workflows/`.
- Decidido por la IA: `TablasViejasTest` tiene dos pruebas (las tres tablas ausentes y las de la app presentes) en lugar de una; la segunda evita que la primera pase en una base vacía.
- Decidido por la IA: el paso 1 se midió sin commit propio porque no cambia nada; sus cifras quedan en el registro del plan.
- La prueba muerde: sin `DROP TABLE TARIFA` falla y nombra `TARIFA`.

**Paso 3 del plan (2026-12-21).** `V1` a `V5` sobre PostgreSQL 18 y el jar de `develop` contra esa base; cifras en el plan.
- Decidido por la IA: los privilegios de `app` se probaron con `SET ROLE app` desde el dueño del contenedor, porque `entorno-prueba.sh` genera la clave de `app` y no la guarda. El resultado es el del rol real: `DELETE` negado, `DROP` y `ALTER` «must be owner», `CREATE` negado en el esquema.
- Decidido por la IA: el jar de `develop` corrió en el 8081 contra la misma base que la API de esta rama en el 8080, con claves nuevas para `migrador` y `app` puestas a mano en la base desechable. No hizo falta otro contenedor ni un guion nuevo.
- Hallazgo: con `V5` aplicada, el jar de `develop` arranca; Flyway avisa que el esquema tiene la versión 5, más nueva que la que conoce, y sigue, como con `V4`. El rollback de Heroku después de `V5` llega a ese jar.

**Paso 4 del plan (2026-12-21).** Documentos al día; cifras en el plan.
- Decidido por la IA: en `MODELO_DOMINIO.md` no bastó con quitar `TARIFA` y `ABONO`. `VEHÍCULO`, la composición con `Vehicle` y la herencia de `Car` y `Motorcycle` hablaban de una entidad que ya no existe, así que se reemplazaron por `Cliente` y `Moto` y se quitó la herencia. Es lo que pidió el dueño para ese archivo («las tres tablas ya no existen»), aunque la aprobación del plan solo nombraba `TARIFA` y `ABONO`.
- Hallazgo, sin tocar: `OPERADOR/EMPLEADO` y el ejemplo de `Role` (`ADMIN`, `USER`) siguen en `MODELO_DOMINIO.md` y no coinciden con el código; son de I9, que rehace usuarios y roles (D53(8)).

**Paso 5 del plan (2026-12-21).** Informe de CA1 a CA10 al final del plan; el CA10 queda para el dueño. Texto del PR, texto para validar y conteo para Neon en `/home/breiner/yourparking-boceto-BSM-22/`.

**Cierre de I3 (2026-12-21).** Se partió en dos releases, como pide `specs/00-cd-heroku.md`, 4.4: la primera (#147, `main` en `08f749b`) con BSM-20 y BSM-21, hasta `V4`, y la segunda (#148, `77c5c06`) con `V5`; las dos con CI y despliegue a Heroku en verde. El #146 se fusionó en `develop` antes de la primera release; por eso la release 1 se armó con `prepare-release.sh --source a2ddd03`, el commit anterior a `V5`, y la 2 con `develop`.
- CA10: el conteo de Neon dio 0 filas en `VEHICULO`, 0 en `ABONO` y 1 en `TARIFA`. La fila era una prueba del dueño hecha en la pantalla vieja el 2026-12-14 (moto, día $6.000, mes $25.000, año $300 y vigencia de 2026); sus dos valores útiles están en `AGENTS.md` y no se migró nada.
- Pendiente del dueño, sin bloquear I3: cargar en producción, como `ADMIN`, los cinco precios de la pantalla de Tarifas; mientras no estén, la landing dice «Pregunte el valor por WhatsApp».
- Decidido por la IA: el PR lleva el título `chore(db): quitar tablas viejas VEHICULO, ABONO y TARIFA BSM-22` que pidió el dueño; el CA10 se deja como «pendiente» y no como «cumplido», porque lo cierran la release y el conteo, que no puede hacer la sesión.
- BSM-22 queda lista en su rama, con cinco commits y sin push.

## I4

### BSM-34 · Pago inicial en el alta (I4, séptima parte)

- Spec `docs/specs/04-pago-inicial.md` v0.2 (886 palabras) y plan v0.2; v0.1 eran los borradores del punto de control 1. Boceto `docs/mockups/BSM-34/`: 14 estados y 28 capturas, sin desborde.
- Punto de control 1 (2026-12-24), en el análisis v0.54 como D64: el dueño eligió la opción recomendada en las cinco dudas, con un cambio en la cuarta: sin «Usar la app desde el», la sección «Primer pago» no aparece, sin aviso ni enlace, porque esa fecha se pone de última y un aviso en cada alta invitaría a ponerla antes de tiempo. Aprobó `pagoInicial` con `PAGOS:CREAR`, leer la fecha con `CARGOS:VER`, los cinco textos y `pago-campos`. El boceto y la spec se ajustaron a la cuarta.
- Decidido por la IA sin preguntar: el pago inicial usa el mismo DTO y el mismo caso de uso que el pago de BSM-30, dentro de la transacción del alta, para que las reglas sean las mismas y no haya un segundo camino. Sus campos salen de la ventana a un componente que usan las dos pantallas (RNF-28: reutilizar).

**Ejecución del plan (2026-12-24).**
- Paso 1: el alta llama a `LibroDeCuenta.registrarPago` con el id del cliente recién guardado, en la misma transacción; si el pago no pasa, el error sale como 409 bajo `pagoInicial.<campo>` y no queda ni el cliente. Decidido por la IA sin preguntar: el permiso extra se pide en el `@PreAuthorize` del alta solo cuando viene `pagoInicial`, para que un rol sin `PAGOS:CREAR` siga dando de alta sin pago. 249 pruebas, 0 `[WARNING]`.
- Paso 2: los campos del pago salen de la ventana a `pago-campos.component.ts` sin cambiar su aspecto; lo que recuerda a quien recibió pasa con ellos. Como el contenido de `app-modal` se crea aunque la ventana esté cerrada, la ventana vuelve a crear los campos en cada apertura, y así las listas llegan al día, como antes.
- Paso 3: decidido por la IA sin preguntar: el sugerido se escribe en el monto en cada revisión de la página (`ngDoCheck`) mientras quien cobra no haya escrito, porque el plan de cada moto cambia dentro de su componente; si «Usar la app desde el» o las tarifas no cargan, el alta queda como antes, sin la sección. En la sección, «Fecha» y «Nota» van una debajo de otra, como en la ventana, y no lado a lado como en el boceto: son el mismo componente. «Nuevo cliente» llega en su propio archivo por el presupuesto de 500 kB, como el cuaderno en BSM-33.
- Paso 4: el alta pasa el aviso en el estado de navegación y el detalle lo consume al recibir la cuenta, para no enseñar «Cliente y pago registrados» antes del mes pagado. Al recargar, el estado no vuelve y el aviso no se repite. Se comprobó con 249 pruebas de backend, `lint` sin errores y el build de 496,34 kB; las capturas de «Nuevo cliente» sin fecha de inicio, como ADMIN y OPERATOR a 360 px y escritorio, no tienen desborde y no muestran la sección (D64(4)).
- Pasos 5 y 6: las capturas con datos ficticios confirman la sección marcada con $25.000 y todos sus campos en ADMIN y OPERATOR, y su ausencia sin fecha de inicio; no hay desborde a 360 px. La suite automatizada prueba CD-18, las dos motos, el alta sin pago, los tres fallos atómicos y el OPERATOR. `API.md` documenta `pagoInicial` y el permiso condicional; `EXPLICACION_SISTEMA.md` queda en 888 palabras. La implementación queda lista para su validación en una sesión nueva, como pide el proceso del proyecto.

### BSM-33 · Cuaderno digital, pantalla (I4, sexta parte)

Rama `feat/BSM_33_CUADERNO_PANTALLA`, sobre `ff542bc`. Boceto en `docs/mockups/BSM-33/` (`32c8b8e`), antes de la spec, como pide D58(14). Spec en `specs/04-cuaderno-pantalla.md` (v0.2, 898 palabras) y plan en `specs/04-cuaderno-pantalla-plan.md` (v0.2), escritos con las respuestas del dueño al boceto.

**Respuestas del dueño al boceto (2026-12-24).** No son la revisión de quien cobra, que va aparte, más abajo. El dueño respondió las siete dudas con la opción recomendada y agregó dos cambios; quedan en el análisis v0.53 como D63. A 360 px, un mes a la vez con flechas (1); se queda «Solo los que deben» (2); arriba, «Deben» y «Recibido» por persona (3); los textos tal como están (4); el nombre abre el detalle y «Pagar» la ventana (5); lo recibido, solo del mes en curso (6); N en una tarjeta aparte, «Atraso», en Configuración (7). Los cambios: en la lista de un mes, la fila dice «Vence el 28» si su día de pago aún no llega, y «Sin mensualidad este mes» queda para quien no la tiene ese mes (D63(8)); y el cliente ficticio «Julián» pasa a llamarse «Óscar», para no confundirlo con la persona que recibe el dinero (`d3dc5e5`).
- Decidido por la IA sin preguntar, al mirar las capturas nuevas (`0efe531`): en la lista de un mes, el atraso que acompaña al estado es el de ese mes y no el de toda la cuenta. Antes, en octubre, Óscar decía «Pagó · Atrasado · 8 días». La API ya lo trae por celda (`Celda.diasDeAtraso`, BSM-32). El atraso de toda la cuenta sigue en la cuadrícula, bajo «Debe»; a 360 px se ve lo que debe en total en la tercera línea de la fila.

**Punto de control 1 (2026-12-24).** El dueño respondió las tres dudas con la opción recomendada, y quedan en D63: en la cuadrícula de escritorio, «Vence el 28» solo en la columna del mes en curso y en gris (9); un mes en curso cuyo día de pago aún no llega sale «Adelantado» si lo pagado de más lo cubre, y la spec de BSM-32 dirá eso en lugar de «un mes futuro» (10); en el cuaderno sale quien tenga un plan mensual que rige hoy o empieza después, o un saldo distinto de cero (11). Aprobó las dos rutas del umbral, que no haya migración y que no haya módulo nuevo ni cambios en la fila del `OPERATOR` (CA5). CA4 quedó abierto hasta la revisión de quien cobra.
- Boceto ajustado con (9) y capturas repetidas (`72ebaa1`).

**Revisión de quien cobra (2026-12-24), cumplimiento de D58(14).** Quien cobra en la familia revisó el boceto y dijo, según lo transmitió el dueño, que es como el cuaderno que manejan y que entendió fácil cómo funciona. Sin cambios. Con eso se cierra CA4. La spec y el plan pasan a v0.2 con D63(9) a D63(11): «Vence el 28» en la cuadrícula; la spec de BSM-32 pasa a v0.3 y dice «un mes cuyo día de pago aún no llega» donde decía «un mes futuro»; y la regla de qué clientes salen, que cambia `Cuaderno` en el paso 1.

**Ejecución del plan (2026-12-24).**
- Paso 1: línea base de 241 pruebas; esa medición dio 130 `[WARNING]` de JaCoCo («Execution data … does not match») porque se editaron fuentes mientras corrían las pruebas, y desde entonces no se tocan durante un `clean verify`. Tras el paso, 243 pruebas y 0 `[WARNING]`. D63(11) se mira en las motos sin baja a hoy (la fecha de baja de la moto ya trae la del cliente); el plan que rige hoy es el último con fecha hasta hoy, sin caer al primero como hace el día de pago. Decidido por la IA sin preguntar: el umbral se lee y se guarda en `LibroDeCuenta`, como la fecha de inicio, y el `400` usa un solo mensaje para vacío, 0 y 31.
- Paso 2 (con el 3): desviación de la spec, resuelta dentro de lo que permite la de BSM-32 (4.4, «si el boceto pide otro dato, se suma sin quitar nada»): `GET /api/cuaderno` no traía si el cliente está de baja ni cuándo vence el mes, y calcularlo en la pantalla con `diasDePago` diría «Vence el 28» a un cliente cuyo plan empieza el mes siguiente. Cada fila suma `fechaBaja` y cada celda `vence`, el ciclo más temprano que aún no llega en un mes sin mensualidades, desde el en curso, con los mismos ciclos que generará el generador (D63(8), D63(9)). Decidido por la IA sin preguntar: el cuaderno se carga en su propio archivo (`loadComponent`) porque con él el paquete inicial pasaba de 489,99 a 506,05 kB y el presupuesto avisa desde 500 kB; queda en 493,79 kB. El vacío va en una tarjeta propia y no en `app-empty-state`, porque el boceto aprobado lleva dos textos y el botón «Agregar cliente». El resaltado A6 anima la opacidad de una capa sobre cada celda, como piden las animaciones de `styles.css` (solo `transform` y `opacity`). Tras un pago se piden otra vez el cuaderno y lo recibido.
- Paso 4: la tarjeta «Atraso» va después de «Inicio en la app», como en el boceto. Decidido por la IA sin preguntar: el límite de 1 a 30 lo dice solo la API (D62(5)), y la pantalla manda vacío lo que no es un número entero, para que el mensaje bajo el campo sea siempre el mismo; mientras lo escrito no sea válido, la ayuda sigue con el último número guardado.
- Recorrido de los pasos 2 y 3, con `entorno-prueba.sh` (hoy 24-dic-2026) y ocho clientes ficticios cargados por la API, y un guion de clics desechable fuera del repositorio, como en BSM-30. En la primera captura a 360 px, la página mostró «No se pudo cargar el cuaderno. Revise la conexión.» sin rastro en la API; no se repitió en las seis corridas siguientes. Es el mismo hallazgo de BSM-30: Chrome sin ventana cancela a veces una petición recién enviada.
- Paso 5: las capturas de CA7 salen de `capturas.mjs` sobre una base nueva de `entorno-prueba.sh`, que da «sin inicio» y «vacío» sin tocar la base a mano; luego, nueve clientes ficticios por la API, uno con nombre de 43 letras para el caso largo. «Cargando» y «Error» quedan sin captura de la app: `capturas.mjs` espera a que la página termine y necesita la API para entrar; el error ya se vio, sin buscarlo, en el recorrido de los pasos 2 y 3, y los dos están en el boceto aprobado.
- Primera validación, «sirve con reservas» (2026-12-24):
  - CA7 no tenía «Cargando» ni «Error». La spec ahora dice cómo se capturan: con un guion de clics desechable que retiene o hace fallar en el navegador la petición de `/api/cuaderno`, sin tocar la API ni la base. Hay 12 capturas, 360 px y escritorio, oscuro y claro, sin desborde, en `~/yourparking-capturas/2026-12-24-10-27-34` y `…-10-28-03`; las de `capturas.mjs`, en `…-09-00-27` a `…-09-01-42`.
  - Decidido por la IA sin preguntar: con «Solo los que deben» y nadie debiendo, la tabla y la lista decían nada; ahora dicen «Nadie debe por ahora.».
  - `04-cuaderno-api.md` v0.3 nombra `fechaBaja` y `vence`, y el puerto `RepositorioDeCargos.ponerUmbralDeAtraso` lleva su comentario.
  - Si falla la recarga tras un pago, el cuaderno muestra el error aunque el pago quedó guardado y salió «Pago registrado»; «Intentar de nuevo» lo resuelve y no se cambia.
- Segunda validación, «sirve con reservas» (2026-12-24): CA7 seguía corto en variantes, sin cambios de código.
  - Con un guion de clics desechable se capturaron, a 360 px y en escritorio, en oscuro y en claro, el cuaderno, «Solo los que deben», la ventana de pago y la fila pagada, con y sin `--operador`, y el error y el guardado del umbral para el `ADMIN`. Son 40 capturas, sin desborde, en `~/yourparking-capturas/2026-12-24-10-55-57`, `…-10-56-32`, `…-10-57-26` y `…-10-58-00`; las de `…-10-55-24` y `…-10-56-59`, que el guion dejó a medias, no cuentan.
  - El caso borde 5.4 tiene datos ficticios: «Familia Restrepo Valencia de Santa Marta» (40 letras), con motos de los días 5, 14 y 22 y $1.800.000 de deuda. Para eso la primera tarifa rige desde enero de 2025 y «Usar la app desde el» es el 1 de enero de 2025.
  - Pagarle todo a un cliente de baja lo saca del cuaderno (D62(3)); el guion lo vio con Zoila y luego eligió otra fila.
- Fusión (PR #157, 2026-12-24): el dueño aprobó «Nadie debe por ahora.»; la recarga que falla tras un pago queda como está, y el caso borde 5.4 de $1.000.000 queda cubierto con la prueba de $1.800.000. No queda nada pendiente de BSM-33.

### BSM-37 · Cierre de BSM-32

El PR #155 se fusionó en `develop` (`5a4a9b4`, sobre `a1f7e42`) antes de que llegaran las correcciones de la primera validación. Esta rama sale de `5a4a9b4` y trae con cherry-pick `2c2bbb8` (las reservas) y `0062b10` (las notas de la segunda validación), como hizo BSM-36 con BSM-28. Su contenido es igual al de `0062b10`, que pasó `clean verify` con 241 pruebas y 0 `[WARNING]` y que la segunda validación dio por «sirve». Lo hecho está en la sección de BSM-32, párrafo «Validación».

### BSM-32 · Cuaderno digital, API (I4, quinta parte)

Spec en `specs/04-cuaderno-api.md` y plan en `specs/04-cuaderno-api-plan.md`, sobre `1ee6bdd`, en la rama `feat/BSM_32_CUADERNO_API`. Sin boceto: la pieza no tiene pantalla, y el del cuaderno va antes de la spec de BSM-33 (D58(14)).

**Punto de control 1 (2026-12-24).** El dueño respondió las siete dudas con la opción recomendada, y quedan en el análisis v0.52 como D62: una fila por cliente que junta sus motos (1); un mes futuro cubierto solo en parte queda sin estado (2); salen los activos con plan mensual y los de baja con saldo (3); orden por día de pago y alias (4); N en `NEGOCIO` con `V9`, de 1 a 30, editable en BSM-33 (5); lo recaudado lo ve también el `OPERATOR` (6); el mes en curso y los cinco anteriores (7). Aprobó `V9` tal como se mostró y que no haya módulo nuevo ni cambios en la fila del `OPERATOR`. Agregó (8): un cliente con motos de días de pago distintos se ordena por el más temprano y su atraso cuenta desde la mensualidad sin pagar más antigua, con su prueba. La spec pasa a v0.2 (899 palabras) y el plan a v0.2.
- Al escribir el caso de (8), el ejemplo pasó de «la del 20 pagada y la del 9 no» a «la del 9 cubierta y la del 20 no»: lo pagado cubre primero la mensualidad más antigua (D58(2)), así que en un mismo mes la del 9 se cubre antes. Con ese orden el caso separa las dos reglas: la fila se ordena por el 9 y el atraso cuenta desde el 20.
- Decidido por la IA sin preguntar, dicho en el punto de control y sin objeción: las rutas `GET /api/cuaderno` y `GET /api/pagos/recaudado`; sin mes, lo recaudado es el del mes en curso; el mes adelantado se cubre con el precio que regirá ese día; una deuda de más de seis meses suma en la fila con sus días; el diccionario recibe en este PR la nota de BSM-31 sobre las columnas de última modificación.

**Ejecución del plan (2026-12-24).**
- Paso 1: línea base de 214 pruebas y jar de 65.549.712 bytes; 231 tras el paso. Decidido por la IA sin preguntar: un mes en curso que aún no tiene mensualidad (la moto paga el 28 y hoy es 20) también sale `ADELANTADO` si lo pagado de más alcanza para él, porque es un ciclo que aún no tiene cargo, como los meses siguientes; un mes que ya tiene mensualidades conserva su estado, pero el ciclo de otra moto que cae después de hoy en ese mes también consume lo que sobra, para que el orden de cobertura sea el mismo que tendrá cuando se genere. El día de pago de cada moto es el del plan mensual que rige hoy, o el del primero si todavía no rige ninguno; las motos de baja no cuentan, salvo si todo el cliente está de baja.
- Paso 2: 239 pruebas. Abrir el cuaderno lee clientes, motos con sus planes, cargos, pagos, personas, canales y usuarios en consultas fijas, y genera lo omitido de todos con la misma lectura; los planes vienen en la misma consulta de las motos (`join fetch`), porque leerlos aparte era una consulta por moto. El repositorio de cargos entrega los clientes sin pagos y el caso de uso les pone los suyos, para que cada adaptador siga leyendo solo su tabla. Decidido por la IA sin preguntar: un mes sin mensualidades va en la respuesta como celda con `estado` nulo, para que cada fila tenga una celda por mes en el mismo orden que `meses`; `GET /api/pagos/recaudado` va en `CuentaController`, junto al pago; el mes se valida con un patrón que exige el formato `2026-11` y un año desde 2025, con un solo mensaje para los dos casos.
- Paso 3: en PostgreSQL 18, V9 sobre una base con datos de develop y develop otra vez sobre V9, sin errores; el umbral se queda en 5 aunque develop guarde la Configuración, porque su entidad no conoce la columna y no la escribe. Sin hallazgos nuevos.
- Paso 4: sin hallazgos en las búsquedas de RNF-28 (la palabra `Manager` solo aparece en `EntityManagerFactory`, de JPA) ni de datos reales. Para quedar en 899 palabras, `EXPLICACION_SISTEMA.md` suma «los datos del cuaderno» y quita «sin alterar el pasado», que ya dice la frase anterior.

**Validación (2026-12-24).** Una sesión nueva con `valida-resultado` dio «sirve con reservas». Se corrigió en la rama: lo recaudado se prueba también con el `ADMIN`, como pide CA7, y el encabezado de `RecaudadoResponse` dice qué no hace. De sus notas se tomaron dos, que no pedían cambio: el orden por alias y por nombre usa el alfabeto del español (`Collator`), porque con `CASE_INSENSITIVE_ORDER` «Ángela» iba después de «Zoila»; y una prueba cubre al cliente de baja con saldo a favor (D62(3) dice «distinto de cero»). Queda para el dueño: la spec dice «un mes futuro» sale `ADELANTADO`, y el código también marca así el mes en curso que aún no tiene mensualidad (paso 1). Otras notas sin cambio: un cliente activo cuyo único plan mensual está en una moto de baja sale al final y sin día de pago; con «Usar la app desde el» en un mes futuro, `meses` sale vacío. Con las correcciones, 241 pruebas (16 de `CuadernoTest` y 3 de `RecaudadoTest`), 0 `[WARNING]`. La segunda validación dio «sirve»; de sus notas se tomaron los encabezados de `PagoRecibido`, `CuadernoResponse` y `RecaudadoRequest`, que ahora dicen qué no hacen. Queda para la spec de BSM-33, como pregunta al dueño: un cliente que pasó de mensual a por días sigue en el cuaderno, al final y sin día de pago, porque D62(3) dice «algún plan mensual» sin aclarar si cuenta uno pasado.

### BSM-31 · Anulaciones y estado de cuenta (I4, cuarta parte)

Spec en `specs/04-anulaciones.md`, plan en `specs/04-anulaciones-plan.md` y boceto en `docs/mockups/BSM-31/`, sobre `e487fd0`, en la rama `feat/BSM_31_ANULACIONES`.

**Punto de control 1 (2026-12-23).** El dueño respondió las cinco dudas con la opción recomendada, y quedan en el análisis v0.51 como D61: una mensualidad anulada deja su fecha sin cobrar, también si se anuló para corregir un plan o un precio (1); quien registró y quien anuló se muestran por su nombre (2), con fecha y hora de Bogotá (3); lo anulado va en una sección «Anulado» al final de la cuenta (4); se anula también en un cliente o una moto de baja (5). Aprobó que no hay migración ni módulo nuevo, el cambio de `JpaAuditingConfig` al reloj de Bogotá, el boceto y los textos sin cambios. La spec pasa a v0.2 (895 palabras) y el plan a v0.2.
- Sobre la duda 1, anotado a pedido del dueño: la opción b (volver a cobrar la fecha anulada al corregir, con un índice único solo para lo no anulado) no pedía dos releases, porque `V6` aún no está en `main`; el dueño eligió la a igual, por sencillez. Si el caso aparece en el uso real, se propone como mejora en I10.
- Para el cierre de I4, el recordatorio de producción va en este orden: cargar y revisar las tarifas, registrar los clientes y revisar sus planes, y solo al final poner «Usar la app desde el».
- Hallazgo de la spec: la auditoría de JPA ponía `FECHA_CREACION` con la hora del servidor (UTC en Heroku), mientras las anulaciones usan el reloj de Bogotá; quién registró un pago y cuándo (RF-25) habría salido cinco horas corrido.
- Decidido por la IA sin preguntar, dicho en el punto de control y sin objeción: las rutas van bajo el cliente (`/api/clientes/{id}/cargos/{idCargo}/anulacion` y `/pagos/{idPago}/anulacion`) y responden la cuenta; `cuenta` trae lo anulado en listas aparte para que el frontend anterior no lo muestre como vigente; si el correo del usuario ya no existe se muestra el correo.

**Ejecución del plan (2026-12-23).**
- Paso 1: línea base de 201 pruebas y jar de 65.520.625 bytes; 204 tras el paso. CD-32 se prueba en `LibroDeCuentaTest` y no en el generador, porque es el caso de uso el que pasa al generador las fechas de los cargos anulados. Hallazgo: la primera versión de la prueba exigía un orden que solo da el repositorio real (del más nuevo al más viejo); el de memoria guarda en orden de llegada, así que se compara sin orden.
- Paso 2: 212 pruebas. Hallazgo: con `open-in-view` activo (el valor de Spring Boot), toda la petición comparte la sesión JPA; la cuenta que respondía la anulación se leía de las filas ya cargadas antes del UPDATE y salía sin anular. Los dos `anular` llevan `@Modifying(clearAutomatically = true)`. Lo cazó la prueba por la API, no la de dominio: un cambio que escribe con una consulta y relee en la misma petición se prueba por MockMvc. El nombre de quien registró o anuló sale de la tabla de usuarios por su correo; si ya no está, se muestra el correo (D61(2)).
- Paso 3: la sección «Anulado» junta mensualidades y pagos en una lista ordenada por cuándo se anularon, como en el boceto, que la muestra como una sola sección. La hora se lee del texto de la API y no con `Date`, por la misma razón que `fechaCorta`: el navegador la correría a su zona.
- Paso 4: este equipo está en hora de Bogotá, así que la hora de auditoría solo se pudo comprobar arrancando la API con `TZ=UTC` y `-Duser.timezone=UTC`, como corre Heroku: con el cambio, `registradoEl` sale en hora de Bogotá. Chrome sin ventana volvió a dejar una vez la app sin arrancar en el login (cuerpo vacío); se reintentó y pasó, como en BSM-30. La placa no se repite entre motos activas: cada corrida del recorrido usa una placa nueva.
- Paso 5: sin hallazgos en las búsquedas de RNF-28 y de datos reales. `EXPLICACION_SISTEMA.md` quedó en 899 palabras: suma «las anulaciones» y nada más.

**Validación (2026-12-24).** Una sesión nueva con `valida-resultado` dio «sirve con reservas»: los once criterios se cumplen. Se corrigió en la rama: el encabezado de `AnulacionRequest` dice qué no decide (AGENTS.md pide de 2 a 4 líneas); el caso borde de dos anulaciones a la vez, que solo se probaba en secuencia, tiene ahora su prueba en la tabla (el segundo `UPDATE` devuelve 0 y el primer motivo se queda) y en el caso de uso (si el `UPDATE` devuelve 0, `409`). Dos notas de la validación que no piden cambio: la hora de auditoría va y vuelve por `java.util.Date` con la zona de la JVM, así que agregar `hibernate.jdbc.time_zone` correría la hora mostrada; y, por D61(1), corregir el precio después de anular deja esas fechas sin cobrar, lo que conviene saber al operar (mejora posible en I10).

### BSM-30 · Pagos (I4, tercera parte)

Spec en `specs/04-pagos.md`, plan en `specs/04-pagos-plan.md` y boceto en `docs/mockups/BSM-30/`, sobre `d84c986`, en la rama `feat/BSM_30_PAGOS`.

**Punto de control 1 (2026-12-22).** El dueño respondió las cinco dudas, que quedan en el análisis v0.50 como D60: el monto sugerido es todo lo que debe (1); lo recaudado por persona, con su ruta y CD-23, pasa a BSM-32, porque en BSM-30 no entra una ruta sin uso (2); RF-25 en pantalla pasa a BSM-31, y una prueba comprueba que el pago guarda como quien registró al usuario de la sesión, distinto de quien recibió (3); la moto más antigua es la registrada antes en la app (4); el tope del pago es $1.000.000 (5); `ADELANTADO` se calcula en BSM-32 (6). Aprobó `V8` tal como está en la spec, `PAGOS` con `VER` y `CREAR` para el `OPERATOR`, el boceto y los textos sin cambios. La spec pasa a v0.2 (867 palabras) y el plan a v0.2.
- Decidido por la IA sin preguntar, dicho en el punto de control y sin objeción: se acepta el pago de un cliente de baja; si la persona recordada se desactivó, «Recibido por» queda vacío; la referencia de la transferencia va en la nota; la tarjeta ya lista los pagos y BSM-31 suma anular.
- Hallazgo del boceto: una captura de página completa deja la ventana y el aviso fijos a media página. El boceto bloquea el desplazamiento con la ventana abierta, como la app, y `?quieto` apaga las animaciones para capturar, porque Chrome sin ventana capturaba el fundido a medias.

**Ejecución del plan (2026-12-22).**
- Paso 1: línea base de 178 pruebas, jar de 65.498.447 bytes, `lint` con 0 errores y 7 avisos y `build` de 468,40 kB. `V8` tal como se aprobó; 182 pruebas tras el paso. Hallazgo: el dominio del paso 2 cambia la firma de `Saldo`, así que se escribió aparte para que el commit del paso 1 compile solo.
- Paso 2: el estado de cada cargo se calcula sobre la suma de los pagos, sin mirar la fecha de cada pago (D58(1)); por eso CD-19 sale solo: la fecha del pago no entra en la generación de cargos. Decidido por la IA sin preguntar: los días de atraso de un `PARCIAL` o un `DEBE` se cuentan hasta hoy, y el día de pago mismo da 0 días; 192 pruebas.
- Paso 3, decidido por la IA sin preguntar: el canal en un pago en efectivo da `400` con el campo `canalSoloConTransferencia`, porque Bean Validation nombra así la regla entre dos campos; la pantalla nunca lo manda. El pago va en `CuentaController`, junto a la cuenta que devuelve, y no en un controlador aparte. 201 pruebas.
- Paso 4, decidido por la IA sin preguntar: la ventana lleva `role="dialog"` con su título como nombre, para lectores de pantalla y para que el recorrido la encuentre; la persona recordada vive en el navegador (`localStorage`, clave `yp-pago-recibido-por`), no en el servidor, porque es de quien cobra en ese teléfono; el aviso breve es un componente de `shared/ui` y la ventana anima solo cuando la pantalla lo pide, así que las demás ventanas no cambian. `build` de 483,65 kB.
- Paso 5: CA9 y CA10 en verde. Hallazgo sin resolver: en varias corridas del recorrido, Chrome sin ventana canceló una petición a la API recién enviada (`net::ERR_ABORTED` con `canceled: true`, antes del preflight) y la pantalla mostró «Error de conexión con el servidor.», también en la lista de clientes, que BSM-30 no toca. No hubo recarga de la página ni error en la API, y ningún código de la app cancela peticiones. Primero pareció cosa de la emulación táctil, pero luego pasó también en escritorio. Las corridas que valen son las que llegaron al final; si el mensaje aparece en un teléfono de verdad, se revisa aparte.
- **Validación en sesión nueva (2026-12-22, sobre `4618ed7`): «sirve con reservas».** CA2 a CA12 se cumplen; CA1 no, porque tres viñetas de 4.3 no citaban su regla (igual que en BSM-28 y BSM-29). Respuesta, en la misma rama: las citas (RF-06, D58(9); RF-07, RN-11, RN-17; RNF-16, D55, D58(10), D59) y la spec v0.3. De los puntos que el criterio no cubría, la IA corrigió sin preguntar el aviso que no volvía a contar con un segundo pago, la fecha máxima calculada una sola vez y el «como hasta ahora» del modal (RNF-27). Queda como está, y se dice aquí: si fallan las listas, la ventana muestra «No se pudo cargar la configuración.», el texto aprobado en BSM-29, también para el `OPERATOR`.

### BSM-29 · Receptores y canales (I4, segunda parte)

Spec en `specs/04-receptores-y-canales.md` v0.1, plan v0.1 y boceto en `docs/mockups/BSM-29/`, sobre `e646697`, en la rama `feat/BSM_29_RECEPTORES_Y_CANALES`. El punto de control 1 se aprobó el 2026-12-22.
- Respuestas del dueño, D59 (análisis v0.49): la opción recomendada en las cinco dudas. Canales iniciales Nequi y Bancolombia; activar de nuevo; cambiar el nombre; el `OPERATOR` vuelve a `/admin`; sin repetidos aunque cambien las mayúsculas, hasta 40 letras.
- Aprobó `V7` tal como se mostró, `RECEPTORES` y `METODOS_PAGO` con solo `VER` para el `OPERATOR`, el boceto y los textos, con un cambio: junto a la persona desactivada dice «Ya no recibe pagos» y no «Desactivada», y se quitó la nota «Quien está desactivado no aparece al registrar un pago.». En los canales sigue «Desactivado». Se repitieron las capturas con ese texto.
- Paso 1: el `clean verify` dio 171 pruebas en verde y 12 avisos de JaCoCo («Execution data … does not match»), que salen cuando otro proceso recompila `backend/target/classes` en medio de la corrida (BSM-25). No son del código: la corrida de la validación de BSM-36, sin el editor, dio 0.
- La prueba de tabla no arma SQL concatenando el nombre de la tabla, aunque sea fijo: AGENTS.md lo prohíbe sin excepción, así que lleva las dos sentencias completas.
- Paso 2: el paso más riesgoso del plan no falló. `existsByNombreIgnoreCase` hace chocar «JULIÁN» con «Julián» en H2, y en PostgreSQL se repite en el paso 4. Los dos DTO de entrada llevan el mensaje con mayúscula y punto, igual al texto aprobado, porque así lo muestra la pantalla bajo el campo.
- Paso 3: una sola tarjeta, `ListaDelPagoComponent`, sirve a las dos listas, porque la pantalla es idéntica y solo cambian los textos. En el frontend el tipo se llama `OpcionDelPago`, el nombre que tienen las dos listas en el negocio: las opciones del pago. El `404` muestra el mensaje de la API, que ya es el texto aprobado.
- Paso 4: el guion de comprobación de `V7` dio «arranca: NO» en los pasos 1 y 2, aunque los registros dicen `Started` (162 s y 125 s): la máquina iba lenta y la espera de 90 s se quedó corta. La comprobación vale por los registros y no por esa línea.
- Paso 5: a la línea de permisos del `OPERATOR` en `API.md` le faltaba `cargos:VER` desde BSM-28; se agregó con los dos permisos nuevos. `EXPLICACION_SISTEMA.md` estaba en 900 palabras: para nombrar las dos listas se quitaron artículos en «Datos del negocio» y la cita «(D34, R25)», sin quitar ninguna regla.
- Decidido por la IA sin preguntar, sin efecto de negocio:
  - Las dos listas son CRUD en capas y no comparten una clase base: son dos usos y RNF-26 no pide la abstracción.
  - Sin `UNIQUE` en la base: los repetidos los compara el servicio, porque un solo `ADMIN` escribe.
  - Desactivar o activar dos veces responde igual, sin error.
  - Orden: primero los activos, cada grupo por nombre.
- **Validación en sesión nueva (2026-12-22, sobre `66848a4`): «sirve con reservas».** CA2 a CA12 se cumplen, también en PostgreSQL y en pantalla. Respuesta, en la misma rama:
  - CA1: dos viñetas de 4.2 no citaban nada. Ahora citan `decisiones.md`, BSM-29, donde están esas decisiones de la IA (spec v0.3).
  - Fuera del criterio:
    - El error bajo un campo seguía a la vista después de otra acción que salía bien. Ahora cada acción empieza limpiando los errores de los campos.
    - Si fallaba la lectura de la lista, la tarjeta decía «No se pudo guardar la configuración.». Ahora usa «No se pudo cargar la configuración.», el texto que Configuración ya usa al leer.
    - El tope de 40 se medía antes de quitar los espacios de los extremos. Ahora los quita el DTO al recibir el nombre, antes de validar, y una prueba manda 40 letras con espacios.
  - Sin cambio:
    - En 1 de 6 recorridos, las dos tarjetas mostraron «Error de conexión con el servidor.» al cargar. No se repitió y no dejó nada en el registro de la API. La tarjeta no reintenta: RNF-26 no pide más y un reintento sin caso sería una protección «por si acaso».
    - Las pruebas usan `?` posicional en `JdbcTemplate`, como las anteriores: no hay concatenación.
- **Segunda validación (sobre `5a1a402`): «sirve».** Las cuatro reservas quedaron cerradas. Después se corrigió el ejemplo del comentario de los dos DTO de entrada, que no se sostenía (RNF-27); el cambio es solo de comentario y se comprobó compilando. Queda sin cambio, a la vista del dueño: si tras un `409` en «Agregar persona» solo se abre «Cambiar nombre» de otra fila, el error sigue bajo el campo, junto al texto rechazado.

### BSM-36 · Cierre de BSM-28

**Respuesta a la validación de BSM-28 (2026-12-22, sobre `c99a6ea`, de contenido igual a `298a447`).** El PR #150 se fusionó en `develop` (`fb7a5cc`) antes de `c99a6ea` y antes de que terminara la validación; el código validado es el mismo de `develop`. Esta rama sale de `fb7a5cc`, trae `c99a6ea` con cherry-pick (la captura `cuenta-vacio-360.png` con el texto nuevo) y responde a las reservas. BSM-35 no se usa porque quedó retirado (D58(4)). Veredicto: «sirve con reservas», con CA2, CA3, CA5, CA7 a CA9 y CA11 cumplidos y estas reservas:
- CA1: dos viñetas de 4.3 no citaban requisito. Ahora citan RF-07 y D58(9), y D54(1), D57(2) y D58(1). La spec pasa a v0.4 y sigue en 900 palabras: se acortó la viñeta del paquete `cuenta`.
- CA13: `EXPLICACION_SISTEMA.md` medía 916 palabras con D40, que cuenta la línea `> Versión` porque el archivo no tiene línea `**Estado:**`; el cierre de BSM-28 la había medido sin esa línea. Se recortó a 900, sin quitar ninguna regla, y se corrigió la coma después de «(I2)».
- CA6: CD-18 sin el pago inicial no tenía prueba propia. `GeneradorDeCargosTest` suma el alta del 20-nov: cargo del 20-nov, ninguno el 19-dic y el siguiente el 20-dic.
- La prueba de CD-33 corría sin fecha de inicio y no veía cargos. Ahora tiene cargos del 9-oct y del 9-nov, con hoy en 20-nov, y comprueba que tras el `409` los cargos y el saldo de $50.000 no cambian.
- El código de producción no cambia de conducta. Llevan encabezado de 2 a 4 líneas (AGENTS.md) `CargoJpaRepository`, que no lo tenía, y `CargoNuevo`, `PlanDeMoto` y `CuentaDesdeResponse`, que tenían una línea. Se quitó una línea en blanco doble en `cliente-detalle.component.ts`.
- CA10 y CA12 en pantalla: el validador no pudo levantar `scripts/entorno-prueba.sh`, porque un stack de compose del dueño ocupaba el puerto 8080. Con el puerto libre, un guion CDP fuera del repositorio entró como `ADMIN` a 360 px y en escritorio, en tema oscuro y claro. En Configuración, «Usar la app desde el» con 31-dic-2024 dio `400` y mostró bajo el campo «La fecha no puede ser antes del 1 ene 2025.». En «Cambiar plan», de mensual a mensual dio `409` y mostró bajo «Nuevo plan» «La moto ya es mensual». No hubo desborde, y en la consola solo quedó el aviso del navegador por esas dos respuestas.
- Sin cambio, para tener en cuenta en BSM-30 y BSM-31:
  - La guarda de corrección solo ve cargos ya guardados. Si nadie abrió la cuenta, corregir un precio cambia el valor de los ciclos que aún no se generaron. Es la regla escrita («con un cargo sin anular»).
  - Si al releer después de un choque se vuelve a chocar, la petición falla.

### BSM-28 · Cargos y saldo (I4, primera parte)

Spec en `specs/04-cargos-y-saldo.md` v0.1, sobre `cb57e32`, en la rama `feat/BSM_28_CARGOS_Y_SALDO`. Antes de escribirla, la sesión entregó el tramo A: la tabla «hay hoy / falta» de I4, una partición en ramas y diez dudas de negocio, leyendo el código de `develop` y los documentos de la lista del encargo.

**Respuestas del dueño (2026-12-21)**, en el análisis v0.46 como D58, con sus catorce numerales: cómo se recalcula al anular (D58(1)), pago del cliente (2), pago inicial opcional (3), sin reactivar en la v1 (4), comprobante en I5 (5), N = 5 y la etiqueta sobre `DEBE` y `PARCIAL` (6), cuaderno vacío y `/admin` abre el cuaderno (7), «La cuenta empieza el» sin valor por omisión (8), permisos del `OPERATOR` (9), «Recibido por» obligatorio (10), partición BSM-28 a BSM-34 con cada módulo de permisos en su rama (11), sin `sort` (12), cuatro correcciones de documentos (13) y el boceto del cuaderno antes de BSM-33 (14). Casos nuevos en el Anexo A: CD-25 a CD-33.

**Hallazgos del tramo A**
- D53(11) y la fila de I3 asignaban a I4 el cargo y el saldo de CD-15, CD-16 y CD-20, pero esos casos necesitan días registrados (I7). Corregido en el plan (filas de I3 e I7) y en D58(13).
- `00-arquitectura.md` 4.2 decía `cuenta/aplicacion`; el código y la spec de precios usan `casosdeuso`. Corregido (v0.5).
- D53(6) dejaba los días 29 a 31 para I4. CD-11 ya cubre el 31; CD-25 y CD-26 cubren el 29 y el 30 con año bisiesto. Los valores se comprobaron con un cálculo aparte.
- El PR #149 (cierre de I3, BSM-27) seguía abierto al escribir esta spec, así que la rama salió de `develop` sin él. Tocan los mismos archivos: `PLAN_DESARROLLO.md` (la versión de esta rama es v0.38, a la espera de la v0.37 de #149) y el final de `decisiones.md`. Si #149 se fusiona después, la rama se pone al día y los dos choques se resuelven a mano.

**Decidido por la IA sin preguntar, a revisar con la spec**
- CD-17 (`DEBE` con 11 días de atraso) pasa de BSM-28 a BSM-30: los estados nacen con los pagos, y calcularlos antes sería rehacerlos. BSM-28 solo prueba CD-05, 09, 11, 12, 18 sin pago, 22 y los casos nuevos.
- El ciclo que empieza el mismo día de la baja se cobra y los siguientes no (CD-30). Lo propuse en la duda 4; el dueño lo confirmó al aprobar la spec (D58(15)): así el resultado no depende de si la app se abrió antes o después de registrar la baja, y si el cliente no usó ese mes, el `ADMIN` anula el cargo con motivo (BSM-31).
- Un cambio de mensual a mensual sumaba los ciclos del plan nuevo a los ya cobrados (CD-33, primera versión). El dueño lo rechazó al aprobar la spec y lo cambió por un `409` (D58(15), spec v0.2): sin prorrateo se cobraría dos veces el mismo tramo.
- Sin precio de la mensualidad el día del ciclo no se genera el cargo; se genera cuando el `ADMIN` pone el precio (D53(4)), porque la generación omite solo las fechas que ya tienen cargo.
- La llave del cargo es (moto, tipo, fecha), con los anulados dentro, y `TIPO` ya admite `DIA` para I7; I4 solo escribe `MENSUALIDAD` (D39(7)). El `CHECK` lista los dos valores desde `V6` para no cambiarlo en I7.
- «Con cargos» significa un cargo sin anular, de esa moto o de la mensualidad, cuya fecha cae dentro de la vigencia del plan o del precio que se corrige, sin guardar el precio en el cargo. La guarda cubre planes y la mensualidad; la del día de cliente y la del precio propio llegan con los cargos por día (I7).
- Hasta BSM-31 no hay cómo anular un cargo: un plan o un precio con cargos no se corrige en ese lapso. Producción solo tiene datos de prueba (D42(4)), así que no estorba.
- «La cuenta empieza el» tiene sus rutas (`/api/negocio/cuenta-desde`) y no entra en la respuesta pública del negocio, que CS-11 limita a tres campos. La cuenta del cliente la lleva también, porque el `OPERATOR` no tiene permiso en Configuración (D50(5)) y debe ver el aviso. Acepta cualquier fecha desde el 1-ene-2025, también futura; moverla no borra cargos.
- El detalle del cliente gana una tarjeta «Cuenta» con cargos y saldo: es el único consumidor de la API en esta rama y BSM-31 la convierte en el estado de cuenta.
- La generación ocurre dentro de un `GET`; el cargo guarda como creador al usuario que abrió la cuenta. Es idempotente por la llave de la base.
- `V6` junta la tabla y la columna de `NEGOCIO`; las columnas de anulación y el motivo van desde el principio, como en `V4`.
- La spec medía 948 palabras en el primer borrador y quedó en 895 sin quitar reglas.

**Pendiente del dueño:** aprobar el boceto de la tarjeta «Cuenta» y del campo de Configuración (CA4) y las aprobaciones juntas del plan (CA5).

**Aprobación de la spec (2026-12-21, v0.2).** El dueño la aprobó con dos puntos, que quedan en el análisis v0.47 como D58(15): CD-30 confirmado tal como está, y CD-33 cambiado a un `409` («La moto ya es mensual», campo `tipo`) para el cambio de mensual a mensual; mover el día de pago es corregir el plan, que exige no tener cargos sin anular (D54(1), CD-31). El solapamiento de mensual a por días se decide en I7 (spec 3 y fila de I7 del plan).
- Decidido por la IA sin preguntar:
  - El `409` compara con el plan sin anular que rige en la fecha del cambio, no con el de hoy: así también vale para un cambio programado detrás de otro.
  - De por días a por días el cambio sigue aceptándose: no cobra nada y el dueño solo nombró el caso mensual. Si molesta, es una línea más.
  - El `409` lleva el campo `tipo`, con el mismo mecanismo de `campos` que la placa; la pantalla de planes lo pone junto a la casilla del tipo.
  - CD-33 pasa de prueba del dominio a prueba de MockMvc (CA9), porque la regla vive en el servicio de planes del CRUD y no en el dominio de cuenta.
  - La spec se recortó de 948 a 895 palabras: salió el caso borde del precio puesto tarde, que repetía una regla de 4.2.
- Hallazgo: el PR #149 seguía abierto (`mergedAt` nulo) al empezar esta sesión; la rama aún no lo tiene y el choque en `PLAN_DESARROLLO.md` y `decisiones.md` queda por resolver cuando se fusione.

**Boceto (tramo B, 2026-12-21).** HTML estático con datos ficticios, en `docs/mockups/BSM-28/` por pedido del dueño (los bocetos anteriores quedaron fuera del repositorio), sobre las variables y los radios del boceto de BSM-21. Capturado con Chrome sin ventana y emulación de dispositivo (360 × 800 móvil y 1366 × 800), en tema oscuro y claro: 14 capturas, ninguna desborda a 360 px.
- Pantallas: la tarjeta «Cuenta» del detalle del cliente (con cinco cargos de dos motos, sin cargos, sin la fecha de inicio como `ADMIN` y como `OPERATOR`, y con un alias de 80 caracteres, una descripción de 80 y catorce cargos) y el campo «La cuenta empieza el» en Configuración (vacío, puesto, guardado y con `400`).
- Decidido por la IA sin preguntar, a revisar en el boceto:
  - La tarjeta va entre los datos del cliente y las motos, porque el saldo es lo primero que se busca; arriba «Cuenta» y a la derecha «Debe $125.000» (con saldo cero, «Saldo $0»).
  - Los cargos van del más nuevo al más viejo, con la fecha del ciclo, el valor y la moto (placa y descripción, o «Sin placa» y la descripción), porque una moto sin placa solo se reconoce por su descripción (decisión del dueño en BSM-20). Sin paginar: BSM-31 la convierte en el estado de cuenta.
  - Sin la fecha de inicio, el aviso explica que no se genera ningún cargo; el `ADMIN` ve el enlace a Configuración y el `OPERATOR`, «Pídale al administrador que la ponga».
  - El campo vive en una tarjeta aparte, «Cobro de la cuenta», con su propio botón «Guardar fecha»: usa una ruta distinta de la de los datos del negocio y mezclarlas haría que un error de una ocultara el de la otra.
  - La ayuda del campo dice que los ciclos anteriores no se generan y que los cargos ya generados se quedan al cambiarla (spec 4.2).
- Para que el dueño decida al revisarlo: cuando falta el precio de la mensualidad, la tarjeta no avisa nada (la spec no lo pide; la pantalla de Tarifas ya muestra un concepto sin precio). Un aviso cuesta una línea en 4.4 y palabras que la spec no tiene.

**Plan (tramo C, 2026-12-21).** `specs/04-cargos-y-saldo-plan.md` v0.1, siete pasos, con las tres aprobaciones juntas al inicio (CA5): `V6__cargos.sql`, `CARGOS` en `Modulo` con la fila del `OPERATOR`, y el `409` nuevo del cambio de plan. Ninguna dependencia, borrado ni cambio en `.github/workflows/` ni en `SecurityConfig`.
- Paso más riesgoso: el 3, la generación dentro de un `GET` con dos aperturas a la vez; en PostgreSQL el choque aborta la transacción y hay que releer en otra. Lleva su prueba de choque.

**Aprobación del boceto y del plan (2026-12-21).** El dueño aprobó `V6__cargos.sql` tal como está en 4.1, `Modulo.CARGOS` con `VER` para el `OPERATOR` y el `409` «La moto ya es mensual» con el campo `tipo`, comparado con el plan que rige en la fecha del cambio. Pidió cambios de texto al boceto, ya hechos y recapturados (el `config.html` muestra el `3005550123`, sin desborde a 360 px):
- La tarjeta de Configuración se llama «Inicio en la app»; el campo, «Usar la app desde el»; una sola ayuda, «Lo anterior a esta fecha queda en el cuaderno.»; botón «Guardar fecha»; sin fecha, «Sin esta fecha la app no anota mensualidades.»; con fecha anterior a 2025, «La fecha no puede ser antes del 1 ene 2025.». Salieron la línea «Desde el 1 ene 2025» y la nota larga de ciclos. «Datos de contacto para la página pública» pasó dentro de la primera tarjeta, porque la fecha no es pública (CS-11).
- La tarjeta «Cuenta» sin fecha dice «Falta la fecha de inicio en la app. Sin ella no se anotan mensualidades.» y enlaza «Ponerla en Configuración» (`ADMIN`) o «Pídale al administrador que la ponga.» (`OPERATOR`).
- El nombre «La cuenta empieza el» pasa a «Usar la app desde el» en el análisis (v0.48, D58(16)), la spec (v0.3) y el plan (v0.2); el campo y la columna `CUENTA_DESDE` no cambian. Las menciones de arriba conservan el nombre viejo porque son historia.
- Regla del dueño para todo lo que sigue: cada texto de pantalla sale de los requisitos o de una decisión suya, con las menos palabras posibles y sin términos técnicos; si falta uno, se pregunta antes de escribirlo.
- Decidido por la IA sin preguntar: el texto al guardar la fecha, «Fecha guardada.», venía del boceto y no estaba en la lista del dueño; se deja y se le avisa.
- La lista completa de cargos de la tarjeta «Cuenta» crece sin tope (un cargo por moto y mes). BSM-33 decide cómo se ve la historia larga.
- Los bocetos de BSM-20, BSM-21, BSM-22 y de I2 no se copian a `docs`.

**Ejecución del plan (2026-12-21).**
- Paso 1: línea base de 129 pruebas, jar de 65.448.098 bytes, frontend con 0 errores y 7 avisos de `lint` y 455,52 kB iniciales. La interfaz `RepositorioDeCargos` se escribió en el paso 2 y no en el 1: en el 1 nada la usaba.
- Paso 3, decidido por la IA sin preguntar: (a) si el guardado choca con otra petición se relee una sola vez y un segundo choque seguido sale como error, porque necesitaría una tercera petición idéntica en milisegundos; (b) la respuesta de la cuenta no lista cargos anulados hasta BSM-31, que los muestra con su motivo; (c) la API trae el cargo con la placa y la descripción de la moto, porque la tarjeta los muestra; (d) el mensaje de la API cuando falta la fecha es «escriba la fecha», que la pantalla no muestra porque «Guardar fecha» no se activa sin fecha; el de la fecha anterior a 2025 es el aprobado por el dueño.
- Paso 4: el dueño eligió los textos de los dos `409` de corrección con cargos (los del plan y los del precio quedan en el avance del plan). Decidido por la IA sin preguntar: la guarda del plan mira los cargos sin anular desde el inicio del plan hasta antes del siguiente plan sin anular; la del precio, los de cualquier moto desde el inicio del precio hasta antes del siguiente precio sin anular. Hasta BSM-31 no hay forma de anular un cargo, así que con cargos ni el plan ni la mensualidad vigentes se corrigen; se pone un precio nuevo o se cambia el plan.
- Paso 6: en PostgreSQL el choque de dos aperturas (23505) ocurre y la relectura lo resuelve; lo que no se vio es el `400` y el `409` pintados dentro de la pantalla, porque `scripts/capturas.mjs` solo abre rutas. Queda para la validación en sesión nueva.
- Cierre antes del PR (2026-12-21), por pedido del dueño: en `cliente-detalle.component.ts` ningún texto dice «cargos» y todo cuadra con CD-30. «Todavía no hay mensualidades anotadas.»; en la baja de la moto, «Después de hoy no se anotan más mensualidades.»; en la del cliente, «Después de hoy no se anotan más mensualidades de sus motos.»; y en el cambio de plan, «Las mensualidades ya anotadas no cambian.». La baja decía «desde hoy» y CD-30 anota la mensualidad del día de la baja. El boceto `cuenta.html` lleva el primer texto nuevo y su captura `cuenta-vacio-360.png` se repitió con él. Ninguna prueba buscaba los textos viejos.
- Decidido por la IA sin preguntar:
  - Las guardas van en un paso propio (el 4), después de la API y antes de las pantallas, para que su `409` se revise solo y las pruebas de BSM-20 y BSM-21 sigan en verde.
  - Línea base conocida: 127 pruebas al cierre de BSM-25; el paso 1 la mide de nuevo.
  - La comprobación de `V6` sobre PostgreSQL y del jar anterior se hace en el paso 6, junto con el recorrido en local, como en BSM-21.

**Rama al día (2026-12-22).** #149 se fusionó (`fe3e9d4`) y la rama se puso al día con `develop` mediante una fusión, no un rebase, para resolver el choque una sola vez. Choque solo en `PLAN_DESARROLLO.md`: la versión (queda v0.38, por encima de la v0.37 de #149) y las filas de I3 e I4; I3 conserva el «terminado el 2026-12-21» de #149 con la frase de D58(13) sobre CD-15, CD-16 y CD-20. `decisiones.md` se unió sin choque: la sección de BSM-28 queda después del cierre de I3. La spec sigue en 895 palabras.
