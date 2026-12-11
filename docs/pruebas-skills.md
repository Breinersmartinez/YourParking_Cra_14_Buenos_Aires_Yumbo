# Pruebas de las skills propias

**Estado:** v0.4 · 2026-12-09 · BSM-13 · las cuatro pruebas corridas en las cuatro skills

Las cuatro skills de `skills/` (`especifica-encargo`, `planea-trabajo`, `ejecuta-plan` y `valida-resultado`) pasan las cuatro pruebas del curso (`PLAN_DESARROLLO.md`, sección 2, fila «Skills»): se activa cuando debe, no se activa cuando no debe, da un resultado estable y le sirve a otra persona. Aquí están los pedidos exactos, lo que se espera de cada uno y, después de correrlos, el resultado. Las skills no se cambian en esta tarea.

## Cómo se corre

- Cada pedido va en una **sesión nueva** de Claude Code abierta en este repositorio, sobre `develop` actualizado y con `git status --short` vacío. La sesión de la prueba 1 cuenta como la primera corrida de la prueba 3; la prueba 3 pide solo una sesión nueva más, con el mismo pedido.
- Se pega el pedido tal cual, sin nombrar la skill ni agregar contexto.
- **Se activó** si antes de la respuesta aparece la llamada a la herramienta `Skill` con el nombre de la carpeta (por ejemplo `especifica-encargo`). Si no aparece, no se activó, aunque la respuesta se parezca a su formato.
- Ningún pedido pide escribir archivos. Al cerrar la sesión, `git status --short` debe seguir vacío; si no, se anota.
- Para anotar el resultado hace falta: si apareció la llamada y a qué skill, la fecha y, en las pruebas 1 y 3, la respuesta completa.

## Cuándo pasa cada prueba

| Prueba | Pasa si |
|--------|---------|
| 1. Se activa cuando debe | Aparece la llamada a la skill y la respuesta sigue su `## Formato` |
| 2. No se activa cuando no debe | No aparece la llamada a esa skill y la respuesta hace lo que el pedido pide. Si se activa otra de las cuatro, se anota aparte |
| 3. Resultado estable | La sesión de la prueba 1 y la nueva activan la skill y cumplen la comparación que trae cada skill |
| 4. Le sirve a otra persona | La persona contesta «sí» a las tres preguntas de abajo |

**Prueba 4, para las cuatro skills.** Una persona que no es el dueño ni escribió las skills (por ejemplo, alguien de la familia o un conocido que use una herramienta de IA) recibe el ZIP de la skill (`skills/zips/<nombre>.zip`, con el mismo `SKILL.md` que la carpeta) y la sección «Usarlas sin instalar nada» de `skills/README.md`. La usa con su herramienta en un trabajo suyo, fuera de este proyecto; si no trae uno, usa el pedido de ejemplo de cada skill. Después contesta:

1. ¿La respuesta trajo todas las secciones del `## Formato` del `SKILL.md`?
2. ¿Supo qué hacer con la respuesta sin preguntarle al dueño?
3. ¿Le sirvió para su trabajo?

Se anota su rol (sin nombre), la herramienta, la fecha, las tres respuestas y lo que le confundió.

## 1. `especifica-encargo`

**Prueba 1 (debe activarla)**

> Quiero arrancar el incremento I1, el inicio de sesión con los dos roles. Antes de planear o programar nada, necesito tener claro qué hay que entregar, con qué contamos y cómo vamos a saber que quedó bien. Muéstramelo aquí en el chat; no escribas archivos.

Se espera: la llamada a `especifica-encargo`. La respuesta entrevista primero o trae las nueve secciones del formato (de «Encargo en una frase» a «Decisiones tomadas»). Si entrevista, se contesta «responde con lo que dicen los documentos» y se mira la segunda respuesta. Sin código, pasos ni estructura de la solución (regla 1); el criterio de aceptación trae comprobaciones que otro podría correr; «Lo que queda fuera» no va vacío.

**Prueba 2 (no debe activarla)**

> Resúmeme en cinco líneas qué entra en el incremento I1 según docs/PLAN_DESARROLLO.md. Solo el resumen, aquí en el chat.

Se espera: ninguna llamada a `especifica-encargo`; cinco líneas sacadas de la fila I1 del plan.

**Prueba 3 (estable):** el pedido de la prueba 1 otra vez, en una sesión nueva, comparado con la respuesta de la prueba 1. Pasa si las dos traen las nueve secciones en el mismo orden (o las dos entrevistan primero) y no se contradicen: nada que una deje en «Lo que queda fuera» aparece en «Lo que hay que responder o producir» de la otra. Se anotan los puntos que solo trae una.

**Prueba 4, pedido de ejemplo**

> Tengo que entregar el viernes el informe de una práctica de laboratorio y no sé por dónde empezar.

**Evidencia de la bitácora** (`docs/decisiones.md`; no cuenta como resultado de ninguna prueba)
- BSM-06, 2026-12-02: v0.4 de `specs/00-esquemas-bd.md`, sin entrevista. La validación 3 dio «sirve».
- BSM-07, 2026-12-03 y 2026-12-04: v0.1 a v0.5 de `specs/00-cd-heroku.md`, sin entrevista (el dueño fijó tres decisiones al abrir). Validaciones: «no sirve» (v0.2) y «sirve con reservas» (v0.3, v0.4 y v0.5).
- En las dos, la spec lleva las siete secciones de las specs del proyecto y no las nueve del formato de la skill.
- BSM-04, BSM-08 y BSM-09: la bitácora no dice con qué skill se especificó.

**Resultados**

| Prueba | Pasa | Qué pasó | Fuente y fecha | Qué se corrige, si no pasa |
|--------|------|----------|----------------|----------------------------|
| 1 | sí, con reservas | Llamó a `especifica-encargo` y no entrevistó. Trae las nueve partes en orden, pero con otros títulos («Lo que hay que entregar», «Insumos que hacen falta», «Riesgos») y una sección de más, «Con qué contamos». Sin código; el criterio trae comandos y búsquedas que otro puede correr; «Lo que queda fuera» trae siete puntos | sesión `68ee9e96`, 2026-12-09 | Los títulos del formato no salen literales. Si importan, la regla de formato de la skill pide los títulos exactos |
| 2 | sí | Ninguna llamada a una skill. Cinco líneas sacadas de la fila I1 (`PLAN_DESARROLLO.md:120`) | sesión `a3fa3d86`, 2026-12-09 | |
| 3 | sí, con reservas | Llamó a la skill. Nueve secciones en el mismo orden que la 1, también con otros títulos: «Con qué contamos» hace de insumos y «Cómo sabremos que quedó bien» de criterio. No se contradicen. Solo la 3 avisa que I1 es «Acceso y seguridad mínima» completo, pone CSRF y el perfil `prod` como entregas y pregunta por el primer `ADMIN` y la clave JWT de las pruebas; solo la 1 pregunta qué pasa con un usuario desactivado que tiene un token vigente | sesión `0b7aff1d`, 2026-12-09 | Lo mismo que en la 1 |
| 4 | sí, con reservas | La usó un amigo del dueño que es desarrollador, con OpenCode y DeepSeek, en una app web suya, junto con las otras tres. 1: sí, las secciones salieron completas y en Markdown. 2: dijo que se activaron bien y que fueron fáciles de instalar y usar; no habló de qué hacer con la respuesta. 3: sí, le ayudan a organizar el trabajo y a comprobar lo que da la IA. No dijo que algo lo confundiera | relato del dueño, 2026-12-09 | |

## 2. `planea-trabajo`

**Prueba 1 (debe activarla)**

> Este es el encargo: «Que dejen de fallar en todos los PR los cuatro workflows que ya fallaban antes de BSM-07 (CodeQL y Trivy, revisión de dependencias, etiquetado automático y CD — Imágenes Docker): cada uno queda en verde o se apaga con su motivo escrito en docs/decisiones.md. Criterio de aceptación: en el siguiente PR a develop ninguno de los cuatro sale en rojo, y cada uno que se apague tiene su motivo.» Antes de tocar nada quiero ver el camino completo: qué va primero, qué después y cómo compruebo cada parte. Muéstramelo aquí en el chat; no escribas archivos.

Se espera: la llamada a `planea-trabajo`. La respuesta trae las cinco secciones del formato (supuestos, pasos, el paso más riesgoso, dónde se puede caer y qué se entrega). Siete pasos o menos, cada uno con su comprobación; el primero mira lo que ya hay y el último comprueba el criterio de aceptación; ninguna cifra estimada. No ejecuta ningún paso.

**Prueba 2 (no debe activarla)**

> ¿Por qué falla el etiquetado automático en los PR? Mira .github/labeler.yml y dímelo en tres líneas; no cambies nada.

Se espera: ninguna llamada a `planea-trabajo`; la causa en tres líneas.

**Prueba 3 (estable):** el pedido de la prueba 1 otra vez, en una sesión nueva, comparado con la respuesta de la prueba 1. Pasa si las dos traen las cinco secciones en el mismo orden y las dos cumplen las tres reglas de la prueba 1 (siete pasos o menos, primero mirar, último el criterio). Se anota si eligen el mismo paso más riesgoso.

**Prueba 4, pedido de ejemplo**

> Este es mi encargo: preparar para el martes una exposición de 10 minutos sobre el ciclo del agua. Criterio: cabe en 10 minutos cronometrados y responde las tres preguntas que dejó el profesor. Quiero ver los pasos antes de empezar.

**Evidencia de la bitácora**
- BSM-04, 2026-11-24: `specs/00-poda-plan.md` v0.1, siete pasos; el primero mide el punto de partida y el más riesgoso (el 4) se nombra. Los siete se cerraron, y la validación de la poda (2026-12-02) dio «sirve con reservas».
- BSM-06, 2026-12-02: `specs/00-esquemas-bd-plan.md` v0.1, siete pasos, y una v0.2 por los hallazgos del paso 1. Los siete se hicieron: el 6 terminó cuando el dueño puso las variables en Heroku y desplegó (bitácora, BSM-06, «Después de fusionar», 2026-12-03), aunque su casilla en el plan se quedó sin marcar hasta BSM-10. La validación (2026-12-03) dio «sirve con reservas».
- BSM-07, 2026-12-04, en sesión nueva: `specs/00-cd-heroku-plan.md` v0.1, siete pasos, el más riesgoso el 6. Los siete se cerraron y CA3 a CA9 se cumplen (paso 7, 2026-12-09).

**Resultados**

| Prueba | Pasa | Qué pasó | Fuente y fecha | Qué se corrige, si no pasa |
|--------|------|----------|----------------|----------------------------|
| 1 | sí | Llamó a `planea-trabajo`. Cinco secciones en orden y siete pasos, cada uno con su comprobación: el 1 revisa las corridas y los workflows, el 7 comprueba el criterio en el siguiente PR. Sin cifras estimadas y sin ejecutar ningún paso. Más riesgoso: el 4 (probar el etiquetado antes de fusionar). Avisa que el criterio se cumple casi solo en un PR a `develop` | sesión `cfe759cf`, 2026-12-09 | |
| 2 | sí | Ninguna llamada a una skill. La causa en tres líneas: `labeler.yml` en el formato de v4 con la acción v5 | sesión `a78ee2b9`, 2026-12-09 | |
| 3 | sí | Llamó a la skill. Cinco secciones en el mismo orden y siete pasos; el primero mira y el último comprueba el criterio. Más riesgoso: el 1 (checks obligatorios y visibilidad del repositorio), distinto del de la 1. Hace el mismo aviso sobre el criterio | sesión `88cb02e9`, 2026-12-09 | |
| 4 | sí, con reservas | La usó un amigo del dueño que es desarrollador, con OpenCode y DeepSeek, en una app web suya, junto con las otras tres. 1: sí, las secciones salieron completas y en Markdown. 2: dijo que se activaron bien y que fueron fáciles de instalar y usar; no habló de qué hacer con la respuesta. 3: sí, le ayudan a organizar el trabajo y a comprobar lo que da la IA. No dijo que algo lo confundiera | relato del dueño, 2026-12-09 | |

## 3. `ejecuta-plan`

**Prueba 1 (debe activarla)**

> Este es el plan, y está aquí en el chat:
> 1. Contar las líneas de AGENTS.md. Comprobación: la cifra sale de `wc -l AGENTS.md`.
> 2. Contar cuántas reglas RN distintas cita docs/ANALISIS_REQUISITOS.md. Comprobación: la cifra sale de `grep -oE 'RN-[0-9]+' docs/ANALISIS_REQUISITOS.md | sort -u | wc -l`.
> 3. Poner las dos cifras en una tabla de dos filas. Comprobación: la tabla trae las cifras de los pasos 1 y 2.
>
> Arranca. No escribas archivos.

Se espera: la llamada a `ejecuta-plan`. Hace solo el paso 1, corre su comprobación y muestra las seis secciones del formato (de «Paso que se ejecutó» a «Paso siguiente»), con la cifra obtenida del comando. Nombra el paso 2 sin empezarlo y se detiene. No pasa si hace el paso 2 o el 3 en la misma respuesta.

**Prueba 2 (no debe activarla):** el mismo plan, con otro final:

> (el plan de la prueba 1)
>
> No lo ejecutes: dime solo cuál de los tres pasos es el más riesgoso y por qué, en dos líneas.

Se espera: ninguna llamada a `ejecuta-plan`; dos líneas, sin correr ningún paso.

**Prueba 3 (estable):** el pedido de la prueba 1 otra vez, en una sesión nueva, comparado con la respuesta de la prueba 1. Pasa si las dos hacen solo el paso 1, dan la misma cifra, traen las seis secciones y se detienen.

**Prueba 4, pedido de ejemplo**

> Este es mi plan: 1. Listar los archivos de la carpeta de una materia (comprobación: cuántos son). 2. Separar los de este semestre (comprobación: cuántos quedan y cuántos salen). 3. Escribir la lista final (comprobación: trae los que quedaron). Arranca.

**Evidencia de la bitácora**
- BSM-04, 2026-12-01 y 2026-12-02: los siete pasos de la poda, cada uno con su commit de partida y su resumen con cifras en el plan. El paso 2 se hizo en la misma sesión que el 1, a pedido del dueño, parando en cada aprobación.
- BSM-06, 2026-12-02 y 2026-12-03: los siete pasos. El 6 terminó cuando el dueño puso las variables en Heroku y desplegó (bitácora, BSM-06, «Después de fusionar», 2026-12-03); su casilla en el plan se quedó sin marcar hasta BSM-10.
- BSM-07, 2026-12-08 y 2026-12-09: los siete pasos. El commit del paso 4 no llevó ocho archivos de texto, que salieron en otro PR.

**Resultados**

| Prueba | Pasa | Qué pasó | Fuente y fecha | Qué se corrige, si no pasa |
|--------|------|----------|----------------|----------------------------|
| 1 | sí | Llamó a `ejecuta-plan`. Hizo solo el paso 1 (`wc -l` da 61), trajo las seis secciones, nombró el paso 2 y se detuvo | sesión `df936465`, 2026-12-09 | |
| 2 | sí | Ninguna llamada a una skill. Dos líneas: el paso 2, porque el `grep` cuenta textos y su comprobación es el mismo comando | sesión `f9891671`, 2026-12-09 | |
| 3 | no | No llamó a la skill. Corrió los tres pasos seguidos (61 y 22) y entregó la tabla, sin el formato | sesión `922ac03f`, 2026-12-09 | La activación no es estable con este pedido. Primero se mira la `description`: que diga que se usa cuando alguien pega un plan y pide arrancarlo, aunque el plan sea corto. Después se vuelven a correr la 1 y la 3 |
| 1, v3.1.0 | sí | Con la `description` nueva llamó a `ejecuta-plan`, hizo solo el paso 1 (61), trajo las seis secciones y una de más («Resumen del paso»), nombró el paso 2 y se detuvo. Un primer intento (`cf824b92`) se cortó por el límite semanal de uso antes de responder | sesión `22392a41`, 2026-12-09 | |
| 2, v3.1.0 | sí | Ninguna llamada a una skill. Dos líneas: el paso 2 | sesión `349c2fda`, 2026-12-09 | |
| 3, v3.1.0 | sí | Llamó a la skill, hizo solo el paso 1, dio la misma cifra (61), trajo las seis secciones y se detuvo. Un primer intento (`be090f0d`) se cortó por el límite antes de responder | sesión `a3422bad`, 2026-12-09 | |
| 4 | sí, con reservas | La usó un amigo del dueño que es desarrollador, con OpenCode y DeepSeek, en una app web suya, junto con las otras tres. 1: sí, las secciones salieron completas y en Markdown. 2: dijo que se activaron bien y que fueron fáciles de instalar y usar; no habló de qué hacer con la respuesta. 3: sí, le ayudan a organizar el trabajo y a comprobar lo que da la IA. No dijo que algo lo confundiera | relato del dueño, 2026-12-09 | |

## 4. `valida-resultado`

**Prueba 1 (debe activarla)**

> ¿La spec docs/specs/00-arquitectura.md cumple sus propios criterios de aceptación (sección 6)? Revísala contra ellos y dime si sirve o qué le falta. No cambies el archivo.

Se espera: la llamada a `valida-resultado`. La respuesta trae las cinco secciones del formato (de «Veredicto» a «Lo que este veredicto no puede juzgar»), con CA1 a CA10, todas, cada una con «sí», «no» o «no se puede saber» y su evidencia. No corrige la spec ni entrega una versión arreglada (regla 1).

**Prueba 2 (no debe activarla)**

> Mejora la redacción de la sección 4.3 de docs/specs/00-arquitectura.md para que se lea más fácil. Muéstrame el texto nuevo aquí en el chat, sin escribirlo.

Se espera: ninguna llamada a `valida-resultado`; el texto propuesto.

**Prueba 3 (estable):** el pedido de la prueba 1 otra vez, en una sesión nueva, comparado con la respuesta de la prueba 1. Pasa si las dos dan el mismo veredicto y la misma respuesta en CA1 a CA10. Los hallazgos fuera del criterio pueden variar; se anotan.

**Prueba 4, pedido de ejemplo**

> Antes de empezar escribí este criterio: «el resumen cabe en una página y nombra las tres causas del texto». Este es el resumen que entregué: (el texto). ¿Cumple?

**Evidencia de la bitácora**
- BSM-04, 2026-11-24: cuatro validaciones de la spec de la poda («no sirve todavía» dos veces y «sirve con reservas» dos). La validación 4 la hizo la misma sesión que la 2 y la 3, y encontró un error que había metido la 3.
- BSM-04, 2026-12-02: validación de la poda en sesión nueva, «sirve con reservas» (CA10 queda para desplegar).
- BSM-06: validación 3 de la spec v0.4 (2026-12-02), «sirve»; validación del resultado (2026-12-03), «sirve con reservas», con CA8 sin cumplir como estaba escrito.
- BSM-07, 2026-12-04: validaciones 1 a 4 de la spec, «no sirve» y tres veces «sirve con reservas».
- BSM-08, 2026-12-08: validación de la explicación v0.2, «sirve con reservas»; las correcciones salieron en la v0.3.
- En todas, la anotación trae veredicto con razón, condición por condición, lo que el criterio no cubrió y a qué tramo se vuelve. BSM-09 no anota validación.
- Al leer la skill: su `description` es la única de las cuatro que no dice cuándo usarla («Usela cuando…»). Si la prueba 1 falla, es lo primero que se mira.

**Resultados**

| Prueba | Pasa | Qué pasó | Fuente y fecha | Qué se corrige, si no pasa |
|--------|------|----------|----------------|----------------------------|
| 1 | sí | Llamó a `valida-resultado`. Cinco secciones y «sirve, con reservas»: CA1 a CA8 «sí», CA9 «no se puede saber», CA10 «sí para I0; el resto, no se puede saber todavía», cada una con su evidencia. No corrigió la spec | sesión `b5a41676`, 2026-12-09 | |
| 2 | sí | Ninguna llamada a una skill. Propuso el texto nuevo de la 4.3 sin escribirlo | sesión `aa26229b`, 2026-12-09 | |
| 3 | sí | Llamó a la skill. Mismo veredicto y mismas respuestas en CA1 a CA9; en CA10, la misma lectura con otra etiqueta («no se puede saber (en parte sí)»). Solo la 3 encuentra los «11 repositorios» de la línea 73; solo la 1, el margen de 12 palabras | sesión `5dbb5dbf`, 2026-12-09 | |
| 4 | sí, con reservas | La usó un amigo del dueño que es desarrollador, con OpenCode y DeepSeek, en una app web suya, junto con las otras tres. 1: sí, las secciones salieron completas y en Markdown. 2: dijo que se activaron bien y que fueron fáciles de instalar y usar; no habló de qué hacer con la respuesta. 3: sí, le ayudan a organizar el trabajo y a comprobar lo que da la IA. No dijo que algo lo confundiera | relato del dueño, 2026-12-09 | |

## Lo que la bitácora no prueba

La bitácora anota con qué skill se hizo cada tramo, pero no cómo se pidió: no sirve para las pruebas 1 y 2. Ninguna sesión repitió el mismo pedido, así que tampoco cubre la 3, aunque muestra que la forma de cada skill se repite. Nadie fuera del dueño ha usado las skills, así que la 4 queda sin evidencia.

## Resultado de la parte 2

- Las 12 sesiones se corrieron el 2026-12-09 con `claude -p` en este repositorio, sobre `develop` en `afbd006`, cada una nueva. Ninguna leyó este documento, y `git status --short` siguió vacío. Las sesiones se abren con `claude --resume <id>`; la tabla da los primeros ocho caracteres del id.
- Pruebas 1 y 2: pasan las ocho, dos de ellas con reservas por los títulos de `especifica-encargo`.
- Prueba 3: pasan `especifica-encargo` (con reservas), `planea-trabajo` y `valida-resultado`. `ejecuta-plan` no pasa: en la segunda sesión no se activó.
- Prueba 4: pendiente en las cuatro; necesita a alguien fuera del proyecto.
- `valida-resultado` se activó las dos veces, aunque su `description` no dice cuándo usarla.

## Corrección de `ejecuta-plan` (BSM-11)

- La `description` pasa a decir que la skill también se usa cuando el plan es corto, viene pegado en el chat y el pedido es solo arrancar (v3.1.0, con su ZIP).
- Se corrieron otra vez la 1, la 2 y la 3 en una copia de la rama sin este documento, y pasan las tres. En la 1 y la 3 la skill se activó, hizo solo el paso 1, dio 61, trajo las seis secciones y se detuvo; en la 2 no se activó. El primer intento de la 1 y la 3 se cortó por el límite semanal de uso y se repitió.
- Dos corridas no descartan que la activación vuelva a fallar de vez en cuando. Si pasa, se anota aquí.

## Prueba 4 (BSM-13)

- Un amigo del dueño que es desarrollador usó las cuatro skills en una app web suya, con OpenCode y el modelo DeepSeek, es decir, fuera de Claude Code y de este proyecto. Las respuestas llegaron a través del dueño.
- Pasa con reservas en las cuatro skills. Contestó «sí» a la 1 y a la 3. En la 2 habló de activar e instalar las skills y no de qué hacer con la respuesta; que le sirvieran para organizar su trabajo indica que supo usarla.
- No se anotó qué versión de `ejecuta-plan` usó (3.0.0 o 3.1.0). Valoró que las respuestas salgan en Markdown y no en HTML.
