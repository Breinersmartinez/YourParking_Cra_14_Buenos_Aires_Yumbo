# Base visual y landing honesta: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** v0.3 · 2026-12-13 · spec de la segunda parte de I2 (BSM-19) · con las respuestas del dueño (D50, D52), el criterio de revisión del texto, la vista previa de Vercel, el salto al contenido y las citas y el nombre accesible que pidió la validación; la primera parte es `02-configuracion-negocio.md` (BSM-18)
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.38 y [`02-configuracion-negocio.md`](./02-configuracion-negocio.md) v0.4.

## 1. Resumen

Landing y login verdaderos, con diseño propio (RF-36, RNF-21).

## 2. Objetivos

- **BV1.** La landing, el login y el pie muestran el nombre, el WhatsApp y la dirección de `GET /api/public/negocio`, sin escribirlos en el código (RF-37, CS-11).
- **BV2.** Sin plantilla, con contraste AA, a 360 px y en escritorio (RF-36, RNF-01, RNF-21).
- **BV3.** A1 a A5 funcionan y se apagan con `prefers-reduced-motion` (RNF-22, Anexo C).

## 3. Fuera de alcance

Tarifas con cifras (RF-35: I3); horarios (D50(3)); rediseñar Usuarios, Tarifas y Vehículos (D50(9)); los encargos aparte anotados en `decisiones.md`, BSM-17.

## 4. Diseño

### 4.1 Sistema de diseño

- Colores, radios, sombras y tipografía viven solo en `styles.css` y `tailwind.config.js`. `success` y `danger` pasan a variables con tema, y salen `glow`, `btn-blue` y `badge-blue` (RNF-21).
- Las variables conservan sus nombres (AGENTS.md) y sus valores cumplen AA en los dos temas.
- Salen las manchas del login y las etiquetas pequeñas en mayúsculas. El `✕` del modal pasa a un ícono SVG de `shared/icons` (RNF-28).
- En la landing y el login, lo que se toca mide 44 px o más (RNF-01).
- Las pantallas privadas, Configuración incluida, solo heredan las variables y `shared/ui` (D50(9)).
- Sigue `withHashLocation`: el clic del salto al contenido cancela la navegación, enfoca `<main tabindex="-1">` y lo desplaza a la vista, sin animación con `prefers-reduced-motion` (RNF-22, D52).

### 4.2 Landing

- Una sola página (RF-36):
  - cabecera con la marca, el cambio de tema y «Ingreso del personal» (RF-36);
  - el contacto por WhatsApp (RF-37);
  - la dirección, con «Abrir en el mapa»: búsqueda de Google Maps, sin mapa incrustado (D50(8));
  - las formas de pago: efectivo o Nequi al mismo número (RF-36, D50(2));
  - la línea «Tarifas: pregunte por WhatsApp» (D50(1));
  - un pie con el nombre (RF-37).
- `index.html`: la descripción dice «Parqueadero de motos» (RF-36). El script del tema no cambia: su hash está en la CSP (RNF-17).

### 4.3 Logo e inicio de sesión

- Un logo SVG nuevo, en línea: la marca YP con el pin, sin el carro ni «BY BM…» (D50(6)).
- El login toma el nombre del `GET` público sin bloquear el formulario (RF-37, RNF-10).

### 4.4 Animaciones

Solo `transform` y `opacity`, con CSS e `IntersectionObserver`, sin librería (RNF-22).

| ID | En I2 |
|---|---|
| A1 | Título, logo (el pin cae sobre la P) y bloques del negocio, una vez, 500 ms `ease-out` (D50(1), D50(7)) |
| A2 | Esqueleto de los datos del negocio y fundido de 150 ms al valor real (D50(1)) |
| A3 | Tarjeta del login: fundido y subida de 8 px en 300 ms, con el pin del logo (D50(7)) |
| A4 | «Ingresar» se hunde y gira el indicador; a los 3 s dice «Despertando el servidor…» (RNF-10) |
| A5 | Error con fundido y subida de 8 px en 150 ms, anunciado con `aria-live` (Anexo C) |

- El hundido de los botones (escala 0,97 en 100 ms) solo anima `transform`: sale `transition-all` (RNF-22).
- Con `prefers-reduced-motion` se apagan animaciones, transiciones y desplazamiento suave. El cambio de tema no se anima (Anexo C).

### 4.5 CSP

No debería cambiar; si cambia, se dice y se prueba (RNF-17, CA10).

## 5. Casos borde

- **Sin WhatsApp o sin dirección:** no aparecen ese bloque, el Nequi ni «Abrir en el mapa» (D50(4)).
- **Dyno dormido o API caída:** el esqueleto (A2) y, si falla, un aviso sin datos; el acceso del personal sigue (RNF-10).
- **Dirección con comillas:** el enlace del mapa la codifica (D50(8)).
- **Vista previa de Vercel:** el CORS rechaza el `GET` (D48(3)) y sale el aviso sin datos; la landing completa se comprueba en local y en producción.

## 6. Criterios de aceptación (sí o no)

En este documento:

- **CA1.** Cada pieza cita su requisito o decisión.
- **CA2.** Sin datos reales; no contradice el análisis ni `AGENTS.md`.
- **CA3.** Una página (D38, D40).

Antes de programar:

- **CA4.** El dueño aprobó el boceto de la landing, el login, su animación y el logo SVG, a 360 px y en escritorio.

Al programar:

- **CA5.** Sin resultados en `frontend/src`: `href="#` salvo `#main-content`; precios (`\$[0-9]`); `wa.me/57[0-9]`; testimonios o reservas. El `✕` desaparece, y la búsqueda de RNF-28 (D47) queda sin resultados sin justificar.
- **CA6.** Contraste AA en los dos temas, calculado con los valores de las variables.
- **CA7.** Landing y login a 360 px con emulación y en escritorio, sin desborde y con 44 px en lo que se toca. Con Tab y Enter, desde `/#/login` y la landing, el salto enfoca `<main>` sin cambiar de ruta. A 360 px, cada enlace y cada botón tiene nombre accesible.
- **CA8.** A1 a A5 funcionan; con `prefers-reduced-motion` emulado no queda animación ni transición.
- **CA9.** En local, el nombre cambiado en Configuración se ve en la landing, el login y el pie sin reconstruir.
- **CA10.** `clean verify`, `lint` y `build` en verde; `dist/` servido con las cabeceras de `vercel.json`, sin «Refused to».
- **CA11.** `EXPLICACION_SISTEMA.md` cuenta I2 en 900 palabras o menos.
- **CA12.** El dueño revisó el texto final de la landing y del login (RF-36).

## 7. Decisiones

Del dueño: D50 y D52. Siguen D25 a D29 y D47. Las de la IA, en `docs/decisiones.md`, BSM-19.
