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

### BSM-03 · Casos dorados confirmados (2026-11-23)

**Pasos manuales**
- El dueño revisó los casos dorados del Anexo A con la otra persona de la familia que administra el negocio. Así se cumple la verificación de la fase de análisis del plan (sección 1): «casos dorados confirmados con la familia». Lo informó el 2026-11-23; la revisión no tiene otra fecha registrada.

**Decidido por la IA, pendiente de confirmar**
- No se sube la versión del análisis: la nota del Anexo A registra una verificación y no cambia ningún requisito, regla ni caso. Así tampoco choca con la v0.26 y la v0.27 de la rama de BSM-02.
- En el análisis no se nombra el parentesco, para seguir el estilo de la sección 3 («persona de la familia»).

**Pruebas añadidas:** ninguna; es un documento.
