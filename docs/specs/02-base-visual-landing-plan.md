# Plan de la base visual, la landing y el inicio de sesión (I2, BSM-19)

**Estado:** v0.1 · 2026-12-13 · plan de [`02-base-visual-landing.md`](./02-base-visual-landing.md) v0.2 · rama `feat/BSM_19_BASE_VISUAL_Y_LANDING` · pasos 1 a 3 hechos
**Depende de:** [`02-base-visual-landing.md`](./02-base-visual-landing.md) v0.2, [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.38 (RF-36, RF-37, RNF-01, RNF-10, RNF-21, RNF-22, RNF-26 a RNF-28, Anexo C, D47, D48(3), D50 y D52), la Configuración del negocio de BSM-18 y el boceto aprobado el 2026-12-11.

Un paso por vez, con `ejecuta-plan`. Cada paso termina con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde, su casilla marcada aquí y lo aprendido en `docs/decisiones.md`, BSM-19. Después, la sesión propone el commit y el dueño lo corre: `feat(frontend)` en los pasos 2 a 6 y `docs(docs)` en el 1 y el 7, sin firma y sin push.

## Supuestos que este plan da por ciertos

- El backend no cambia: la landing y el login leen `GET /api/public/negocio`, que ya existe y ya sigue el CORS (BSM-18). Si un paso necesita tocar el backend, se para y se pregunta.
- No hace falta ninguna dependencia nueva: CSS, `IntersectionObserver` y los componentes de Angular alcanzan (RNF-22). Si hiciera falta una, se pide aprobación antes.
- La fuente Outfit se sigue cargando como hoy (el `@import` de `styles.css`, que el build pone en línea), así que la CSP de `vercel.json` no debería cambiar. Si cambia, se dice y se prueba sirviendo `dist/` con esas cabeceras (spec 4.5).
- El boceto de `~/yourparking-boceto-I2` (fuera del repositorio) es la referencia de colores, tamaños, textos y animaciones. Se lee, no se copia: su `chrome-prof/` y sus scripts no entran al repositorio. CA4 ya se cumplió el 2026-12-11.
- Datos ficticios en pruebas, capturas y documentos: WhatsApp `3105550142`, dirección `Diagonal 23 # 7-45, Los Almendros`. El nombre público, solo como lo trae `V2` (D41).
- Entorno local de cada comprobación con datos: PostgreSQL desechable propia (otro nombre de contenedor y otro puerto, `db/roles.sql`, claves ficticias que no se muestran), el jar en el 8080 y `ng serve` en el 4200. Al terminar, cada proceso se detiene por su PID y el contenedor se borra con su volumen. Nunca `./run.sh stop`, `make down` ni `docker compose down`.
- Capturas a 360 × 780 con emulación de dispositivo y a 1366 × 800, en los dos temas, guardadas fuera del repositorio.

## Línea base

Se mide en el paso 1. La última conocida es la de `develop` al fusionar #132 (`ca8fe8a`): `clean verify` con 57 pruebas, 0 fallos y 0 `[WARNING]`, jar de 65.367.595 bytes; `lint` con 0 errores y 9 avisos; `build` de 402,56 kB.

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo | Aprobación del dueño |
|---|------|-------------|---------------------------|----------------------|
| 1 | Medir el punto de partida sin cambiar nada: los tres comandos; las búsquedas de CA5 (`href="#`, `\$[0-9]`, `wa.me/57[0-9]`, testimonios, reservas, `✕`) y la de RNF-28 (D47); dónde se usan `glow`, `btn-blue`, `badge-blue`, `success`, `danger`, `--white`, `transition-all` y las etiquetas en mayúsculas; el contraste de cada par de variables en los dos temas; `dist/` servido con las cabeceras de `vercel.json`; y el salto al contenido con Tab y Enter desde `/#/login` | Cifras de partida en este plan, con la lista de usos de cada clase que sale | Las cifras quedan anotadas; el salto lleva hoy a la landing (el defecto que D52 corrige); `dist/` sin «Refused to» | No |
| 2 | Rehacer el sistema de diseño en `styles.css` y `tailwind.config.js`: los valores del boceto con los nombres actuales de las variables; `success` y `danger` con tema; el botón principal en `#c2410c`; salen `glow`, `btn-blue`, `badge-blue` y `transition-all` (el hundido solo con `transform`); `prefers-reduced-motion` apaga animaciones, transiciones y desplazamiento suave; el `✕` del modal pasa a un ícono de `shared/icons` | Un solo sistema de diseño (spec 4.1) | Contraste AA de cada par en los dos temas, calculado con los valores de las variables (CA6); Usuarios, Tarifas, Vehículos y Configuración a 360 px y en escritorio sin desborde ni piezas sin estilo, comparadas con las capturas del paso 1; las búsquedas de clases que salen, vacías | No |
| 3 | Construir la landing: el logo SVG en línea como componente; la cabecera con nombre, tema e «Ingreso del personal»; WhatsApp, dirección con «Abrir en el mapa», formas de pago, «Tarifas: pregunte por WhatsApp» y el pie, desde el `GET` público; el esqueleto (A2) y el aviso si falla; A1 con `IntersectionObserver`; la descripción de `index.html` | La landing de la spec 4.2 y 4.3 | Capturas a 360 px y en escritorio con datos, sin WhatsApp ni dirección, con la API caída y con una dirección con comillas (casos borde); 44 px en lo que se toca; A1 y A2 vistas; las búsquedas de CA5 sin resultados en `landing/` | No |
| 4 | Rehacer el login: el nombre del `GET` sin bloquear el formulario; sin manchas difuminadas; A3 con el pin del logo, A4 con «Despertando el servidor…» a los 3 s y A5 con `aria-live`; 44 px en lo que se toca | El login de la spec 4.3 y 4.4 | Capturas a 360 px y en escritorio, con error y con la API lenta (A4 a los 3 s); el login funciona aunque falle el `GET` público; entrar como `ADMIN` sigue llevando a `/#/admin` | No |
| 5 | Hacer el salto al contenido desde el código (D52): el clic cancela la navegación, enfoca `<main tabindex="-1">` y lo desplaza a la vista, sin animación con `prefers-reduced-motion` | El salto de la spec 4.1 | Con Tab y Enter, desde `/#/login` y desde la landing, el foco queda en `<main>` y la ruta no cambia (CA7); con `prefers-reduced-motion` emulado no queda ninguna animación ni transición en la landing ni en el login (CA8) | No |
| 6 | Comprobar la app completa en local y servida como en producción: cambiar el nombre en Configuración y verlo en la landing, el login y el pie sin reconstruir (CA9); `dist/` con las cabeceras de `vercel.json`; un origen fuera de `CORS_ORIGENES` muestra el aviso sin datos (vista previa de Vercel, D48(3)) | El recorrido de CA9 y CA10 con sus capturas | Sin «Refused to» en la consola; el nombre nuevo aparece en los tres lugares; con otro origen, el aviso sin datos | Si cambia la CSP de `vercel.json`, se le muestra antes |
| 7 | Comprobar CA1 a CA12: actualizar `EXPLICACION_SISTEMA.md` (I2 en 900 palabras o menos, CA11) y `FRONTEND.md` (sistema de diseño y salto al contenido); correr las búsquedas de CA5 y de RNF-28 (D47) sobre `frontend/src`; entregar el texto final de la landing y del login para CA12; proponer el PR y el texto para `valida-resultado` | Informe de CA1 a CA12, documentos al día, el PR y el texto de la validación | Cada criterio con su evidencia; las búsquedas sin resultados sin justificar; CA12 con el visto del dueño | CA12: el dueño revisa el texto final |

## Avance

- [x] 1. Medir el punto de partida sin cambiar nada
  > 2026-12-13, sobre `c6c5d25`. Igual a la línea base: `clean verify` con 57 pruebas, 0 fallos, 0 `[WARNING]` y jar de 65.367.595 bytes; `lint` con 0 errores y 9 avisos; `build` de 402,56 kB. `git status --short` limpio.
  > Búsquedas de CA5 en `frontend/src`: `href="#`, 1 (el salto de `app.component.ts`); `\$[0-9]`, 1 (`'$0'` de `formatCurrency` en `core/utils/format.ts`, que usa Tarifas); `wa.me/57`, testimonios y reservas, 0; `✕`, 1 (`modal.component.ts`). RNF-28 (D47): la carpeta `core/utils/` (nombre genérico, de antes de I2), «todos» en un comentario del login (falso positivo de `TODO`) y el `✕`.
  > Usos: `glow`, `btn-blue` y `badge-blue` solo están definidas en `styles.css`; ningún componente las usa. `success`, 12 usos en 5 archivos; `danger`, 20 en 7; `white`, 13 en 9; `transition-all`, 1 (`.btn`); `uppercase`, 3 (encabezados de tabla, el menú y Vehículos).
  > Contraste sobre `ink-950` e `ink-900`: en el tema oscuro todo pasa AA salvo `neutral-500` (4,12 y 3,82). En el claro fallan `neutral-500` (2,41), `primary-400` (3,41), `accent-300` (1,84), `success-500` (2,18) y `danger-500` (3,60); los badges tienen color propio en claro. El texto blanco de los botones da 3,56 sobre `primary-600` y 3,30 sobre `success-600`, en los dos temas.
  > `dist/` servido con las cabeceras y la reescritura de `vercel.json`, a 360 px y en escritorio: 0 «Refused to», las hojas en `all`. Salto: Tab enfoca «Saltar al contenido»; Enter desde `/#/login` lleva a `#/` (la landing) con el foco en `BODY`, y desde la landing deja el foco en `BODY`. Es el defecto que corrige D52.
  > 28 capturas (landing, login, Usuarios, Vehículos, Tarifas, Configuración y el modal; a 360 px y en escritorio; en los dos temas), sin desborde, fuera del repositorio. Consola de desarrollo: NG0100 y NG0955 al entrar desde el login y en Usuarios, Vehículos y Tarifas; Configuración, ninguno. Es la línea base del paso 2: no puede sumar errores.
- [x] 2. Rehacer el sistema de diseño
  > 2026-12-14, sobre `1174f39`. `styles.css`: `success` y `danger` pasan a variables con tema (solo los tonos 500, 600 y 700, los únicos en uso); `primary-600` es `#c2410c` en los dos temas; se ajustan `neutral-500`, el `neutral-400` del claro (el del boceto), `primary-400` y `accent-300` del claro, y los bordes del claro (`neutral-700` y `neutral-800`, el del boceto). Salen `glow` y `--shadow-glow`, `btn-blue`, `badge-blue`, el radio `xl2` (sin uso), `transition-all` y `transition-colors`, y las mayúsculas de los encabezados de tabla y de «Gestión». El hundido anima solo `transform` (0,97 en 100 ms, curva del boceto) y `prefers-reduced-motion` apaga animaciones, transiciones y desplazamiento suave. El `✕` del modal es `app-icon-cerrar`. El blanco de los rellenos es `text-sobre-relleno`, definido en `tailwind.config.js`.
  > CA6: 66 pares (cada color de texto en uso sobre los dos fondos, el blanco sobre los seis rellenos y cada badge sobre su fondo tenue), calculados con los valores de `styles.css`: 0 bajo 4,5; mínimo 4,83 en oscuro y 4,71 en claro. El blanco da 5,18 sobre el naranja y 5,02 sobre el verde.
  > `clean verify`: 57 pruebas, 0 `[WARNING]`, jar igual. `lint` con 0 errores y 9 avisos; `build` de 401,75 kB (antes 402,56). Búsquedas: `glow`, `btn-blue`, `badge-blue`, `tracking-wider`, `transition-all` y `✕`, 0 en `frontend/src` y en el CSS compilado.
  > 28 capturas nuevas comparadas con las del paso 1: sin desborde, sin piezas sin estilo. Consola de desarrollo por pantalla: 4, 12, 1, 1 y 0 errores (antes 4, 12, 7, 1 y 0), los mismos NG0100 y NG0955. En el navegador, los botones primarios y el menú activo dan `rgb(194, 65, 12)` con texto blanco en los dos temas; con movimiento reducido emulado, el botón queda con `transition-property: none` y el desplazamiento en `auto`.
- [x] 3. Construir la landing
  > 2026-12-14, sobre `b074436`. El logo es `app-logo` en `shared/ui` (SVG en línea; el pin cae y la sombra crece una vez al cargar). La landing pide `GET /api/public/negocio` y pinta el nombre, «Escribir por WhatsApp», «Dónde queda» con «Abrir en el mapa», «Cómo se paga» (efectivo y Nequi), «Tarifas» con «pregunte por WhatsApp» y el pie. Mientras carga muestra esqueletos (A2) y los valores llegan con un fundido de 150 ms; si la API falla, un aviso con `role="status"`. A1 es la directiva `appAparece` (en `landing/`), con un `IntersectionObserver` que muestra cada bloque una vez. La descripción de `index.html` es «Parqueadero de motos.». El botón de tema recibe su clase para medir 44 px en la cabecera.
  > Casos, a 360 px y en escritorio, en los dos temas: con datos, sin WhatsApp ni dirección, con la API caída (`Network.setBlockedURLs`), cargando (el `GET` retenido) y con la dirección `Pasaje "El Mirador" 4'B # 12-03 & Torre 2`. En todos: sin desborde, 0 errores de consola, todo lo que se toca en 44 × 44 o más. Sin WhatsApp ni dirección no salen el botón, «Dónde queda», el Nequi ni la línea de Tarifas. El `href` del mapa lleva la dirección codificada (`%22`, `%23`, `%26`). Cargando: al llegar los datos se suma `funde` y no se repite `aparece`; nada salta. 23 capturas, fuera del repositorio.
  > Defecto hallado y corregido: con la API caída, a 360 px, la tarjeta de Tarifas quedaba invisible en una de cada dos o tres cargas. La directiva leía solo la primera entrada del observador y el navegador entregaba juntas «fuera» y «dentro». Ahora basta con que una diga que se ve: 12 de 12 cargas con los cuatro bloques visibles.
  > CA5 en `landing/` y en el logo: `href="#`, `\$[0-9]`, `wa.me/57[0-9]`, testimonios, reservas y los datos ficticios, 0. `clean verify`: 57 pruebas, 0 `[WARNING]`, jar de 65.367.595 bytes; `lint` con 0 errores y 9 avisos (ninguno en archivos de este paso); `build` de 410,88 kB (antes 401,75).
- [ ] 4. Rehacer el login
- [ ] 5. Hacer el salto al contenido desde el código
- [ ] 6. Comprobar la app completa en local y servida como en producción
- [ ] 7. Comprobar los criterios y proponer el PR

## El paso más riesgoso

El 2, porque toca todas las pantallas. `glow`, `btn-blue`, `badge-blue`, `success` y `danger` se usan también en Usuarios, Tarifas, Vehículos, Configuración, el menú y el login, que D50(9) deja fuera de rediseño: solo heredan. Si una clase sale sin reemplazo o un valor nuevo baja el contraste en el tema claro, una pantalla privada queda sin estilo o ilegible, y nadie lo ve hasta usarla. Por eso el paso 1 lista cada uso y captura esas pantallas, y el paso 2 las vuelve a capturar y compara. Si algo no tiene un equivalente claro en el sistema nuevo, se para y se pregunta; no se inventa una variante.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 1 | El build de producción no pone en línea la fuente o el CSS crítico como en BSM-17, y la CSP ya bloquea algo hoy | «Refused to» en la consola al servir `dist/` con las cabeceras, antes de cambiar nada |
| 2 | Un par de colores pasa AA en el tema oscuro y no en el claro, o al revés | El cálculo de contraste da menos de 4,5:1 en un tema |
| 2 | Quitar `transition-all` deja sin transición algo que la necesitaba, o el bloque de `prefers-reduced-motion` no alcanza a una animación de Angular | Con la preferencia emulada, `getAnimations()` no queda vacío o una transición sigue durando más de 0 |
| 3 | `IntersectionObserver` dispara A1 antes de que lleguen los datos, y el fundido de A2 se ve encima | En la captura del instante de carga el bloque aparece dos veces o salta |
| 3 | La dirección con comillas rompe el enlace del mapa | El `href` de «Abrir en el mapa» no lleva la dirección codificada |
| 4 | A4 dice «Despertando el servidor…» aunque la API responda rápido, o no lo dice con la API lenta | Con un retraso simulado mayor y menor de 3 s, el texto aparece solo en el primero |
| 5 | El clic del salto cancela la navegación pero el foco no llega a `<main>` en algún navegador | `document.activeElement` no es `<main>` después de Enter |
| 6 | El CORS del entorno local admite el origen de prueba y no se ve el aviso | El `GET` desde el otro origen responde con datos |

## Qué se entrega al final

- La rama `feat/BSM_19_BASE_VISUAL_Y_LANDING` con la spec v0.2, este plan y un commit por cada paso de 2 a 6, más uno de documentos en el 7, todos a nombre del dueño.
- `styles.css` y `tailwind.config.js` con un solo sistema de diseño, la landing nueva, el login nuevo, el logo SVG, el ícono que reemplaza el `✕` y el salto al contenido de D52.
- Capturas a 360 px y en escritorio, en los dos temas, fuera del repositorio.
- `EXPLICACION_SISTEMA.md` y `FRONTEND.md` al día.
- Un PR a `develop`, `feat(frontend): base visual landing e inicio de sesion BSM-19`, con la plantilla y el informe de CA1 a CA12.
- El texto para validar el resultado en una sesión nueva con `valida-resultado`.
