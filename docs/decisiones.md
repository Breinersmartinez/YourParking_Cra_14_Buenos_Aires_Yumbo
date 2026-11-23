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

**Decidido por la IA, pendiente de confirmar** (cada una en su línea de la spec, secciones 4 y 5)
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

**Incoherencias encontradas**
- D40 y D41 no llegaron a develop con el PR #44; la spec usó D42 y la v0.26 para no repetir números. Llegaron con el PR #45.
- La v0.1 ponía el nombre `parqueadero` dentro de D42(2), como si lo hubiera decidido el dueño, y no marcaba como propuestas el nombre del esquema ni el de las variables. En la v0.2 son E14 y E15, y D42(2) solo dice «esquema propio».

**Pasos manuales**
- Validación 1: pendiente.
- E12 está por probar en una rama de Neon: desde PostgreSQL 16, crear un esquema a nombre de otro rol exige poder actuar como ese rol.

**Pruebas añadidas:** ninguna; es un documento.
