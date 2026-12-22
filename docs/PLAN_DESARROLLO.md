# Plan de desarrollo: ciclo de vida y harness

**Estado:** borrador v0.39 · 2026-12-22
**Depende de:** [`ANALISIS_REQUISITOS.md`](./ANALISIS_REQUISITOS.md) (requisitos RF/RNF, reglas RN, casos dorados CD)

Este plan responde dos preguntas: **en qué orden se construye** y **cómo se trabaja con la IA sin perder el control**. Del curso ([Ingeniería de Aplicaciones con IA](https://ingenieria-aplicaciones-ia.netlify.app/)) se usa solo el harness y la forma de trabajar con la IA; no se construyen agentes.

---

## 1. Ciclo de vida aplicado

Las seis fases no se recorren una sola vez en cascada. La fase 1 se hace ahora para todo el producto; las fases 2 a 5 se repiten en **cada incremento** (sección 5), con un entregable pequeño que se puede verificar.

| Fase | Qué se hace aquí | Entregable | Quién | Cómo se verifica |
|------|------------------|------------|-------|------------------|
| 1. Análisis de requisitos | Entender el negocio real y fijar reglas y casos | `ANALISIS_REQUISITOS.md` | Dueño decide; la IA entrevista y redacta | Las preguntas P1 a P4 respondidas; casos dorados confirmados con la familia |
| 2. Diseño | Una spec por incremento: modelo, pantallas, casos borde | `docs/specs/NN-nombre.md` (7 secciones del curso) | Dueño decide; la IA propone | Dos personas leen la spec y entienden lo mismo |
| 3. Implementación | Una tarea del plan a la vez, pruebas primero para las reglas | Código en una rama por incremento | La IA escribe; el dueño revisa | Pruebas, lint y build en verde |
| 4. Pruebas | Pruebas unitarias de las reglas, de integración de la API y una prueba de recorrido de la pantalla principal | Suite con los casos dorados | La IA escribe; revisión en sesión nueva | Casos CD-xx en verde; CI en verde |
| 5. Despliegue | Piloto en paralelo con el cuaderno, luego uso real | Aplicación en producción y respaldo | Dueño | Criterio de salida del incremento I6 |
| 6. Mantenimiento | Correcciones y mejoras según lo que se aprenda | Incremento I10 en adelante | Dueño y la IA | Mismo mini-ciclo |

**Mini-ciclo de cada incremento** (el bucle del curso, con los skills que ya están en `skills/`):

1. `especifica-encargo`: convierte el pedido en un encargo con criterio de aceptación escrito antes de programar.
2. `planea-trabajo`: lo baja a 7 pasos o menos, cada uno con su comprobación.
3. `ejecuta-plan`: un paso por sesión, comprueba y se detiene.
4. `valida-resultado`: en una **sesión nueva**, contra el criterio escrito en el paso 1.
5. Si falla, se vuelve al encargo; no se parcha el resultado.

## 2. Harness

El harness es lo que rodea al modelo: qué contexto recibe, qué herramientas tiene y qué permisos. En el curso, el resultado cambia más por lo que el modelo sabe del proyecto que por el modelo.

| Componente | Decisión | Estado |
|------------|----------|--------|
| **Contexto** | `AGENTS.md` (convenio portable) con el contexto del proyecto y `CLAUDE.md` que solo lo importa (`@AGENTS.md`). Máximo unas 60 líneas (hoy 60); cada línea debe cambiar lo que hace la IA. Las reglas de un solo incremento (seguridad, landing y diseño) quedan como una línea que remite a los requisitos | Hecho |
| **Prueba de carga del contexto** | Si el nombre del archivo no coincide, la herramienta lo ignora sin avisar. En una sesión nueva pedir "¿qué reglas del proyecto ves?" y comprobar que cita `America/Bogota` y los fuera de alcance | Pasa (2026-12-09; `decisiones.md`, BSM-12) |
| **Permisos** | Se configuran en la herramienta, no en el prompt: `.claude/settings.json` (ver 2.1) | Comprobado con `/permissions` (2026-12-09; `decisiones.md`, BSM-12) |
| **Skills** | Los 4 de `skills/` se ven desde Claude Code por el enlace `.claude/skills` → `skills/`. Falta pasar las 4 pruebas del curso: se activa cuando debe, no se activa cuando no debe, resultado estable, le sirve a otra persona. Un skill nuevo solo a la tercera repetición de un procedimiento. Las skills de terceros (diseño, animación y auditoría) siguen la sección 2.2 | Enlace hecho; las cuatro pruebas pasan, algunas con reservas (`pruebas-skills.md`) |
| **Specs** | Una por incremento en `docs/specs/`, con resumen, objetivos, fuera de alcance, diseño, casos borde, criterios de aceptación y decisiones. Spec, plan y tareas son documentos distintos | Plantilla lista en el curso |
| **Verificación** | Los casos dorados del Anexo A son pruebas automáticas. Puerta antes de cualquier commit: `./mvnw -B verify`, `npm run lint` y `npm run build` | La puerta se usa desde I0. Los casos dorados llegan desde I4: hoy el backend tiene una sola prueba y el frontend ninguna |
| **Revisión** | La sesión que revisa no es la que escribió | Práctica |
| **Entorno seguro** | La IA trabaja contra la base local de `docker-compose` (`make up SVC=db`), nunca contra la base de producción; no lee `.env` ni `data/`. | En práctica desde I0, con la base local y las reglas `deny`. Única excepción: a pedido del dueño, la sesión de BSM-06 preparó la base de producción (`decisiones.md`, BSM-06) |
| **Medición** | `docs/decisiones.md` por incremento: decisiones que la IA tomó sola ("¿qué decidiste que yo no te dije?"), incoherencias encontradas, pasos manuales y pruebas añadidas | En práctica desde BSM-01 |

### 2.1 Permisos (`.claude/settings.json`)

El archivo ya existe en el repositorio y sigue la política del curso: leer y escribir en el proyecto y correr pruebas sin preguntar; borrar, instalar dependencias, commit, push y tocar `.github/workflows/` con aprobación; los secretos fuera de alcance.

- **Sin preguntar:** `./mvnw -B verify`, `./mvnw -B test`, `./mvnw spring-boot:run`, `npm run lint`, `npm run build`, `npm test` y los comandos de solo lectura de git (`status`, `diff`, `log`), más `git add` y crear una rama.
- **Con aprobación:** `git commit`, `git push`, `merge`, `rebase`, `reset`, `clean`, `rm`, `npm install`, `npm ci`, `npx`, `pip install`, cambios en `pom.xml`, `package.json`, `db/` y `.github/workflows/`.
- **Bloqueado:** leer o editar `.env`, cualquier `*.env` y `data/`, y `git push --force` o `rm -rf`.

Cuatro advertencias:

1. Una regla de lectura no cubre todo lo que se pueda hacer con `cat` desde la terminal. Por eso hay dos reglas de `Bash` para `.env` y `data/`, pero lo que de verdad protege es que el `.env` de producción no esté al alcance de la IA.
2. Bloquear `data/` impide que la IA lea el Excel real. Para la carga inicial (I6) se relaja a propósito y por una sesión.
3. El commit pide aprobación a propósito: es la puerta de "sin verificar no se hace commit".
4. Antes de usarlo, comprobar las reglas con `/permissions` en Claude Code y hacer la prueba de carga del contexto.

### 2.2 Skills de terceros (diseño, animación y auditoría)

Las tres que pediste son de GitHub con licencia MIT y ya están en `skills/` (lista en `skills/THIRD-PARTY.md`). El 2026-11-12 se quitaron las que este proyecto no usa (Swift, Expo, Apple, toasts de React y otras 9 de animación o interfaz sin uso previsto); siguen en el historial de git. Quedan 7: `security-audit`, `design-taste-frontend` y 5 de animación. Una skill no es solo texto: trae instrucciones, a veces scripts y ganchos que se ejecutan en tu computador.

| Skill | Para qué sirve | Cuándo se usa | Cuidado |
|-------|----------------|---------------|---------|
| [emilkowalski/skills](https://github.com/emilkowalski/skills) | Animaciones: curvas, duraciones, coreografía, rendimiento y revisión de animaciones existentes. | En I2 y al revisar cada pantalla. Quedan `emil-design-eng`, `animate`, `review-animations`, `choreograph` y `animation-performance` | Parte de los ejemplos son de React; al usarlas se comprueba que sirvan con CSS en Angular. Mencionan en el texto skills que ya no están (`improve-animations`, `pick-ui-library`): se ignoran |
| [Leonxlnx/taste-skill](https://github.com/Leonxlnx/taste-skill) (`design-taste-frontend`) | Diseño de sitios de empresa que no parezcan hechos con plantilla de IA: paleta, tipografías, estructura y revisión en el navegador | Solo para la landing (I2) | Está pensada para sitios de empresa, no para pantallas de gestión. Limita los efectos de scroll a sitios de software, tecnología y juegos, así que no encaja con un parqueadero. Revisada el 2026-11-12: trae un gancho `Stop` que ejecuta `scripts/gate.mjs` (Node) mientras la skill está activa, solo abre páginas locales, crea `.taste-skill/` (ya en `.gitignore`) y descarga fotos de Wikimedia y fuentes de Google Fonts. Pesa unos 38 MB |
| [cloudflare/security-audit-skill](https://github.com/cloudflare/security-audit-skill) | Auditoría de seguridad del código en fases, con subagentes en paralelo que buscan fallos y otros que intentan refutarlos. No usa servicios de Cloudflare ni es un firewall | Una sola vez, antes de abrir el piloto (I6), con los hallazgos revisados a mano | Usa subagentes y consume muchos tokens: es la única excepción puntual a "sin agentes". Lee todo el repositorio, así que las reglas `deny` de `.env` y `data/` deben estar activas. Escribe sus resultados en `~/security-audit-skill/<repo>/run-N`, fuera del repositorio. El código del proyecto solo se ejecuta en un entorno aislado y sin red |

Reglas comunes: una skill nueva se lee antes de agregarla, va solo a nivel de proyecto (sin `--global`), con la versión o el commit anotados en `skills/THIRD-PARTY.md`, y con aprobación. Una skill se activa solo en el incremento que la necesita: diseño y animación en I2, auditoría en I6. Las skills de `~/.claude/skills` son del dueño y no del proyecto: Claude Code las carga, pero aquí no se usan sin que él lo pida (decisión del dueño, 2026-12-09, BSM-14).

### 2.3 Qué pasa a `main` y qué no

| Pasa a `main` | No pasa a `main` |
|---------------|------------------|
| El código del producto, `CONTRIBUTING.md`, la plantilla de PR y los documentos de las fases del ciclo de vida: `docs/PLANIFICACION.md`, `docs/ANALISIS_REQUISITOS.md`, `docs/PLAN_DESARROLLO.md`, `docs/specs/` y `docs/decisiones.md` | El harness: `AGENTS.md`, `CLAUDE.md`, `skills/` y `.claude/` |

Así `main` muestra las fases del ciclo de vida y el harness se queda en el ambiente de desarrollo. Lo hacen cumplir `scripts/prepare-release.sh` (arma la rama `release` sin el harness) y `.github/workflows/harness-guard.yml` (falla un PR a `main` que lo incluya).

### 2.4 Flujo de contribución

El detalle está en [`CONTRIBUTING.md`](../CONTRIBUTING.md); aquí solo lo que cambia el trabajo:

- **Una rama por funcionalidad**, con el nombre `<tipo>/BSM_<NN>_<NOMBRE>` y creada desde `develop`. Un incremento (sección 5) se reparte en varias ramas, una por tarea de `planea-trabajo`; así coincide con "una tarea por sesión".
- **Un PR por rama**, con título `tipo(alcance): resumen BSM-NN` y la plantilla completa; se fusiona con squash y la rama se borra.
- **Nada directo** en `main` ni en `develop`; `main` solo cambia con el PR de release.
- **Pendiente de aprobación** (tocan `.github/` y la configuración de GitHub, así que no se aplican sin tu visto bueno): un chequeo que valide el nombre de la rama y la protección de `develop` y `main` (PR obligatorio, `pr-hygiene` y `harness-guard` requeridos, sin `push --force`, borrar la rama al fusionar). El CI ya corre en los PR hacia `develop` y `main`.

## 3. ¿Dónde va un LLM dentro del producto?

Usar IA para **construir**: sí. Poner un LLM **dentro del producto**: se pregunta componente por componente con la prueba de necesidad del curso: si se quita el modelo, ¿el componente deja de existir o solo queda más feo?

| Componente | ¿LLM? | Razón |
|------------|-------|-------|
| Cargos, saldos, aplicación de pagos | No | Reglas exactas, dinero, se necesita el mismo resultado siempre |
| Registro de pagos, días y visitantes | No | Entrada estructurada: un formulario |
| Deudores y resumen del mes | No | Una consulta a la base |
| Mensaje de cobro por WhatsApp | No | Una plantilla de texto |
| Chatbot que trae el repo | No | "¿Cuánto debe X?" es una pantalla; sin el modelo no se pierde nada |
| Leer una foto del cuaderno (manuscrita) | Candidato futuro | Entrada abierta; sin el modelo la función no existiría. Solo con revisión humana de cada línea. No está en la v1 |

## 4. Reglas de oro para trabajar con la IA en este repo

1. **Contexto antes que código:** si algo sale incoherente, se corrige `AGENTS.md` o la spec y se regenera; no se parcha la pieza.
2. **Sin plan no se ejecuta; sin verificar no se hace commit.**
3. **Una tarea por sesión.** Sesiones cortas; revisión en sesión nueva.
4. **Las reglas de cobro nacen en el Anexo A y en una prueba** antes de existir en el código.
5. **La IA no decide el negocio.** Si una duda no se responde leyendo el material (por ejemplo P25), se pregunta; si la IA la decidió sola, se anota en `docs/decisiones.md`.
6. **Datos reales fuera del repositorio y fuera del alcance de la IA.** Fixtures con nombres ficticios.

## 5. Incrementos

Cada uno termina con algo que se puede usar o comprobar. El orden busca que el piloto en paralelo con el cuaderno empiece pronto (I6): primero lo mínimo de seguridad, la base visual y la landing honesta, los clientes, el libro de cuenta mensual y los deudores con su recibo; los clientes por días, los visitantes, los informes completos y la matriz de permisos editable llegan durante o después del piloto.

| # | Incremento | Requisitos | Terminado cuando |
|---|------------|------------|------------------|
| **I0** | **Cimientos y poda** (terminado el 2026-12-10; `decisiones.md`, BSM-14): `.gitignore` con `data/`, contexto, permisos y skills comprobados (el archivo de permisos, el enlace de skills y la revisión de las skills de terceros ya están hechos; la prueba de carga, los permisos y las cuatro pruebas de las skills están comprobados), comandos verificados, etiqueta `legacy-generic`, quitar módulos fuera de alcance, el código de Mercado Pago (clases, dependencia, variables de entorno y pruebas) y la carpeta vacía `keycloak/` (con aprobación de cada borrado), escribir la spec de arquitectura de una página (`docs/specs/00-arquitectura.md`: qué módulo usa arquitectura limpia, dónde va cada capa y qué no se hace, con un diagrama de 6 cajas o menos), retirar de la landing pública los datos inventados (tarifas de carro, testimonios, reservas y carga eléctrica) y dejar un aviso mínimo hasta I2, migraciones con Flyway (D39), alinear la licencia (hecha: Apache-2.0 en `LICENSE`, el README, `package.json` y `pom.xml`) | RNF-06, RNF-09, RNF-23, RNF-28 | `./mvnw -B verify`, `npm run lint` y `npm run build` pasan tras la poda; no quedan referencias a módulos eliminados ni a Mercado Pago (búsqueda en el código); la prueba de carga del contexto pasa; la landing publicada ya no muestra datos inventados; la búsqueda de huellas de RNF-28 queda sin resultados sin justificar en el código que sobrevive a la poda |
| **I1** | **Acceso y seguridad mínima** (terminado el 2026-12-11; `decisiones.md`, BSM-17): inicio de sesión con JWT y dos roles fijos (`ADMIN` y `OPERATOR`). Los permisos salen de un solo punto de verificación (módulo + acción) que hoy lee una tabla fija en el código y en I9 leerá la matriz. Además, límite de intentos en el inicio de sesión, CORS por variable de entorno, HSTS y cabeceras, validación de entrada y superficie de producción apagada (Swagger, `actuator`, `show-sql`) | RF-24, RF-32, RNF-13 a RNF-19 | Sin token válido la API responde 401; un `OPERATOR` recibe 403 en una acción reservada al `ADMIN` (prueba); CS-01 a CS-08 en verde como pruebas; en el despliegue de prueba las cabeceras de la API y del frontend salen como en RNF-17 |
| **I2** | **Base visual y landing honesta** (terminado el 2026-12-13; `decisiones.md`, BSM-18 y BSM-19): sistema de diseño propio (variables de Tailwind y componentes de `shared/ui`) sin los elementos genéricos de plantilla de IA, reglas de animación y landing mínima con datos reales, inicio de sesión con animación y pantalla de Configuración del negocio (nombre, WhatsApp, Nequi y dirección). Las tarifas se conectan en I3 | RF-36, RF-37, RNF-21, RNF-22 | La landing no tiene enlaces `#`, testimonios ni funciones inventadas (búsqueda en el código); contraste AA y 360 px comprobados; las animaciones A1 a A5 del Anexo C funcionan y se apagan con `prefers-reduced-motion`; el nombre, el WhatsApp, el Nequi y la dirección salen de la configuración y no están escritos en el código (CS-11); el dueño aprobó el boceto antes de programar |
| **I3** | **Clientes, motos, planes y precios** (terminado el 2026-12-21; `decisiones.md`, BSM-20 a BSM-22) (con vigencia y precio propio por plan). Los precios con vigencia son la primera pieza con la estructura de dominio puro y traen el test de arquitectura (ArchUnit, con aprobación). Se parte en BSM-20 (clientes y motos), BSM-21 (precios y tarifas públicas) y BSM-22 (quitar `VEHICULO`, `TARIFA` y `ABONO`, en una release posterior) (D53(1)) | RF-01 a RF-04, RF-16, RF-17, RF-35, RNF-23 | Un administrador crea un cliente con 2 motos (una sin placa), cambia un precio con vigencia y crea un plan por días con precio propio de $3.000 que convive con la tarifa estándar de $6.000; CD-09, CD-15, CD-16 y CD-20 pasan en su parte de precio, y el valor guardado en el cargo y el saldo se prueban en I4 para la mensualidad (CD-09) y en I7 para los días de cliente (CD-15, CD-16 y CD-20; D58(13)); un `OPERATOR` recibe 403 al editar un precio (prueba); al cambiar un precio en el dashboard, la landing muestra el valor nuevo en menos de 1 minuto (CS-09 y CS-10); el test de arquitectura está en verde y la regla de vigencia de precios se prueba sin Spring ni base de datos |
| **I4** | **Libro de cuenta mensual:** cargos automáticos, pagos, anulaciones, estado de cuenta y "cuaderno digital"; incluye el pago inicial en el alta. Se parte en BSM-28 (cargos y saldo), BSM-29 (receptores y canales), BSM-30 (pagos y su aplicación), BSM-31 (anulaciones y estado de cuenta), BSM-32 (cuaderno: API), BSM-33 (cuaderno: pantalla) y BSM-34 (pago inicial en el alta) (D58(11)); reactivar no entra (D58(4)) | RF-05 a RF-10, RF-25, RF-27, RF-28, RF-38 | Antes de programar la pantalla, un boceto del cuaderno digital revisado por quien cobra. CD-04 a CD-09, CD-11, CD-12, CD-14, CD-17 a CD-19, CD-22, CD-23 y CD-24 en verde como pruebas; la pantalla principal coincide con la calculadora sobre datos de prueba; registrar un pago mensual toma 3 toques o menos (recorrido medido a mano); el resaltado, la ventana y el aviso del pago usan las animaciones A6 a A8 del Anexo C |
| **I5** | **Deudores y recibo imprimibles** (primer uso de JasperReports): lista de deudores con sus meses pendientes y comprobante de pago | RF-19, RF-29 (deudores y comprobante), RF-31 | La lista de deudores coincide con CD-05 y CD-13 y su PDF trae los mismos saldos; los PDF se generan dentro de la imagen del contenedor (`docker build`, con fuentes y memoria probadas); un pago anulado deja su comprobante marcado como anulado |
| **I6** | Carga inicial, respaldo, despliegue (Heroku y Vercel ya están configurados en el repo: el despliegue automático del backend, `frontend/vercel.json` y `docs/DEPLOYMENT.md`) y **piloto en paralelo** con el cuaderno. Antes de la carga inicial se confirma con la familia el detalle de octubre del cliente por días | RF-23, RF-26 | Umbral propuesto: 2 cortes de mes sin diferencias entre app y cuaderno en las mensualidades, o con diferencias explicadas; la persona que cobra registra los pagos mensuales en la app. Los clientes por días y los visitantes siguen en el cuaderno hasta I7. Antes de abrir el piloto se hace la auditoría de seguridad de una sola vez con la skill de Cloudflare y se revisan los hallazgos a mano |
| **I7** | Días de cliente y visitantes (durante el piloto) | RF-11 a RF-13, RF-15 | CD-01 a CD-03, CD-10 y CD-13 en verde, y el cargo y el saldo de CD-15, CD-16 y CD-20 (D58(13)); decide también el solapamiento de mensual a por días (D58(15)); cobro de visitante en 3 toques o menos (recorrido medido a mano); el cliente por días sale del cuaderno |
| **I8** | **Informes completos:** resumen del mes, estado de cuenta, pagos del período y exportación | RF-18, RF-21, RF-22, RF-29 (los demás informes), RF-30 si alcanza el tiempo | El resumen del mes coincide con la suma de pagos y cobros por concepto y por método; los saldos de cada PDF coinciden con los de la pantalla (CD-05, CD-06 y CD-13) |
| **I9** | **Matriz de permisos y roles editables** | RF-33, RF-34 | Una prueba de autorización por módulo y acción (403 sin permiso, aunque el botón esté oculto); el `ADMIN` conserva todos los permisos y no se puede editar; un cambio en la matriz rige en la siguiente petición |
| **I10** | Mejoras según lo aprendido | RF-14, RF-20 | Se define con los datos del piloto; si se hace RF-14, pasa CD-21 |

## 6. Definición de terminado (cada incremento)

- [ ] La spec del incremento existe y sus criterios de aceptación son de sí o no.
- [ ] Los casos dorados del incremento son pruebas automáticas y están en verde.
- [ ] `./mvnw -B verify`, `npm run lint` y `npm run build` en verde.
- [ ] Cada endpoint nuevo tiene una prueba de autorización: sin token responde 401 y sin el permiso de la matriz responde 403.
- [ ] Cada endpoint nuevo valida su entrada con `@Valid` y no concatena texto en SQL ni JPQL.
- [ ] La revisión la hizo una sesión nueva contra el criterio escrito (`valida-resultado`).
- [ ] `docs/decisiones.md` anota qué decidió la IA sin que se lo dijeran.
- [ ] Ninguna llave, dato real ni nombre real en el código, las pruebas o los documentos.
- [ ] Desde I3: el dominio de la cuenta no importa Spring ni JPA (test de arquitectura en verde) y no hay capas ni interfaces sin uso.
- [ ] La explicación de una página del incremento existe y la entendió una persona que no programa (RNF-26).
- [ ] El código nuevo está comentado con sentido: encabezado en cada clase del módulo de cuenta, el porqué con su `RN-xx` y `CD-xx` donde la regla no es evidente, sin código comentado (RNF-27).
- [ ] Sin huellas de plantilla (RNF-28): ninguna pieza sin uso, comentario que repita el código, emoji ni dato de ejemplo (búsqueda del criterio de RNF-28), y el dueño puede explicar cada archivo nuevo.
- [ ] La rama y el PR cumplen `CONTRIBUTING.md`: nombre `tipo/BSM_NN_NOMBRE`, título semántico con `BSM-NN`, plantilla completa y rama borrada al fusionar.
- [ ] La documentación afectada (`docs/`) quedó actualizada.

## 7. Siguiente paso

0. Cerrar la planificación (`PLANIFICACION.md`, sección 11): el alcance hasta el piloto quedó aprobado el 2026-11-23; falta aceptar el cronograma, que no impide empezar I0.
1. Las preguntas abiertas de la sección 12.2 de `ANALISIS_REQUISITOS.md` no bloquean I0; antes de I6 hay que responder P11 (respaldo de Neon).
2. I0 quedó terminado el 2026-12-10: la validación de su cierre, en una sesión nueva, dio «sirve con reservas» (`decisiones.md`, BSM-14).
3. El CI quedó en verde el 2026-12-10 (RNF-09): la validación 2, en una sesión nueva, dio «sirve» (`decisiones.md`, BSM-15; plan en `specs/00-ci-en-verde-plan.md`). El etiquetado automático se arregló, y CodeQL, la revisión de dependencias, Trivy e Imágenes Docker se apagaron, cada uno con su motivo. El título semántico de los PR de Dependabot («Unknown scope "deps"») quedó resuelto en BSM-16 el 2026-12-11, con la validación «sirve con reservas» (`decisiones.md`; plan en `specs/00-dependabot-plan.md`): sus PR van a `develop`, sin saltos de versión mayor ni versiones fuera del rango de Angular 19. Salir de Node 20, sin soporte desde abril de 2026, es un salto mayor y queda para un encargo de stack.
4. I1 quedó terminado el 2026-12-11 (`decisiones.md`, BSM-17) e I2 el 2026-12-13 (BSM-18 y BSM-19): los dos están desplegados y comprobados en producción. I3 se parte en BSM-20, BSM-21 y BSM-22 (D53(1)); BSM-20, clientes y motos, quedó en `develop` (`specs/03-clientes-motos.md`), igual que BSM-21, precios y tarifas públicas (`specs/03-precios-tarifas.md`), validada con reservas que cierra BSM-25; BSM-22, quitar las tablas viejas con `V5` (`specs/03-quitar-tablas-viejas.md`), validada con «sirve». I3 quedó terminada el 2026-12-21: salió en dos releases, la primera (#147) con `V3` y `V4` y la segunda (#148) con `V5`, las dos en verde en Heroku; antes de la segunda, el conteo de Neon dio 0 filas en `VEHICULO` y `ABONO` y 1 en `TARIFA`, una prueba de la pantalla vieja sin valor. I4 se parte en BSM-28 a BSM-34 (D58(11)): BSM-28, cargos y saldo (`specs/04-cargos-y-saldo.md`), quedó en `develop` (`fb7a5cc`), validada con reservas que cierra BSM-36.
5. Antes de programar I4, mostrar un boceto de la pantalla del cuaderno digital a quien cobra, y confirmar el detalle de octubre del cliente por días antes de la carga inicial (I6).
