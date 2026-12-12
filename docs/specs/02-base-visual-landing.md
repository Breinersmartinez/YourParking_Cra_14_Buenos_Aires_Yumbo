# Base visual y landing honesta: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** v0.1 · 2026-12-11 · spec de la segunda parte de I2 (BSM-19) · con las respuestas del dueño (D50) y el criterio de revisión del texto (ajuste del dueño); la primera parte es `02-configuracion-negocio.md` (BSM-18)
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.36 y [`02-configuracion-negocio.md`](./02-configuracion-negocio.md) v0.2.

## 1. Resumen

Landing verdadera con los datos de Configuración, sistema de diseño propio, logo SVG y animaciones A1 a A5 (RF-36, RF-37, RNF-21, RNF-22).

## 2. Objetivos

- **BV1.** La landing, el login y el pie muestran el nombre, el WhatsApp y la dirección de `GET /api/public/negocio`, sin escribirlos en el código (RF-37, CS-11).
- **BV2.** Sin elementos de plantilla, con contraste AA, a 360 px y en escritorio (RF-36, RNF-01, RNF-21).
- **BV3.** A1 a A5 funcionan y se apagan con `prefers-reduced-motion` (RNF-22, Anexo C).

## 3. Fuera de alcance

Tarifas con cifras (RF-35: I3); horarios (D50(3)); rediseñar Usuarios, Tarifas y Vehículos (D50(9)); los encargos aparte anotados en `decisiones.md`, BSM-17.

## 4. Diseño

### 4.1 Sistema de diseño

- Los colores, radios, sombras y la tipografía se definen solo en `styles.css` y `tailwind.config.js`. `success` y `danger` pasan a variables con tema, y salen `glow`, `btn-blue` y `badge-blue` (RNF-21).
- Las variables conservan sus nombres (AGENTS.md: sin renombrar en masa). Los valores se ajustan hasta cumplir AA en los dos temas.
- Salen las manchas difuminadas del login y las etiquetas pequeñas en mayúsculas. El `✕` del modal pasa a un ícono SVG de `shared/icons` (RNF-28).
- En la landing y el login, lo que se toca mide 44 px o más (RNF-01).
- Las pantallas privadas, Configuración incluida, solo heredan las variables y `shared/ui` (D50(9)).

### 4.2 Landing

- Una sola página:
  - cabecera con el logo, el nombre, el cambio de tema y «Ingreso del personal»;
  - el contacto por WhatsApp;
  - la dirección, con «Abrir en el mapa»: una búsqueda de Google Maps con la dirección codificada, sin mapa incrustado (D50(8));
  - las formas de pago: efectivo o Nequi al mismo número (RF-36, D50(2));
  - la línea «Tarifas: pregunte por WhatsApp» (D50(1));
  - un pie con el nombre.
- Sin enlaces `#`, testimonios, reservas ni cifras. Se diseña con `design-taste-frontend`, por debajo de RNF-26.
- `index.html`: la descripción dice «Parqueadero de motos», sin «Muy pronto». El script del tema no cambia, para que su hash de la CSP siga valiendo.

### 4.3 Logo e inicio de sesión

- Un logo SVG nuevo, en línea: la marca YP con el pin, sin el carro ni «BY BM…». Lo aprueba el dueño en el boceto; si no lo convence, él trae un logo vectorial (D50(6)).
- El login toma el nombre del `GET` público sin bloquear el formulario.

### 4.4 Animaciones

Solo `transform` y `opacity`, con CSS e `IntersectionObserver`, sin librería (RNF-22). El logo cuenta dentro de A1 y de A3 (D50(7)).

| ID | En I2 |
|---|---|
| A1 | Título, logo (el pin cae sobre la P) y bloques del negocio, una vez, 500 ms `ease-out` |
| A2 | Esqueleto de los datos del negocio y fundido de 150 ms al valor real (D50(1)) |
| A3 | Tarjeta del login: fundido y subida de 8 px en 300 ms, con el pin del logo |
| A4 | «Ingresar» se hunde y gira el indicador; a los 3 s dice «Despertando el servidor…» (RNF-10) |
| A5 | Error con fundido y subida de 8 px en 150 ms, anunciado con `aria-live` |

- El hundido de los botones (escala de 0,97 en 100 ms) solo anima `transform`: sale `transition-all`.
- Con `prefers-reduced-motion` se apagan las animaciones, las transiciones y el desplazamiento suave. El cambio de tema no se anima (Anexo C).

### 4.5 CSP

No se espera cambiarla (SVG en línea, misma fuente y `connect-src`); si cambia, se dice y se prueba (CA10).

## 5. Casos borde

- **Sin WhatsApp o sin dirección:** no aparecen ese bloque, el Nequi ni «Abrir en el mapa».
- **Dyno dormido o API caída:** el esqueleto (A2) y, si falla, un aviso sin datos inventados; el acceso del personal sigue (RNF-10).
- **Dirección con comillas:** el enlace del mapa la codifica.

## 6. Criterios de aceptación (sí o no)

En este documento:

- **CA1.** Cada pieza cita su requisito o decisión.
- **CA2.** Sin datos reales; no contradice el análisis ni `AGENTS.md`.
- **CA3.** Una página (D38, D40).

Antes de programar:

- **CA4.** El dueño aprobó el boceto de la landing y del login con su animación, a 360 px y en escritorio, con el logo SVG.

Al programar:

- **CA5.** Sin resultados en `frontend/src`: `href="#"` salvo el salto al contenido; precios (`\$[0-9]`); `wa.me/57[0-9]`; testimonios o reservas. El `✕` desaparece, y la búsqueda de RNF-28 (D47) queda sin resultados sin justificar.
- **CA6.** Contraste AA en los dos temas, calculado con los valores de las variables.
- **CA7.** Landing y login a 360 px con emulación y en escritorio, sin desborde y con 44 px en lo que se toca.
- **CA8.** A1 a A5 vistas funcionando; con `prefers-reduced-motion` emulado no queda ninguna animación ni transición.
- **CA9.** En local, cambiar el nombre en Configuración cambia la landing, el login y el pie sin reconstruir el frontend.
- **CA10.** `clean verify`, `lint` y `build` en verde; `dist/` servido con las cabeceras de `vercel.json`, sin «Refused to».
- **CA11.** `EXPLICACION_SISTEMA.md` cuenta I2 en 900 palabras o menos.
- **CA12.** El dueño revisó el texto final de la landing y del login (RF-36).

## 7. Decisiones

Del dueño: D50. Siguen D25 a D29 y D47. Las de la IA, en `docs/decisiones.md`, BSM-19.
