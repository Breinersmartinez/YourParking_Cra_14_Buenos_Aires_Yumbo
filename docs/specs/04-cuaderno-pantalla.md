# Cuaderno digital, pantalla: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** v0.2 · 2026-12-24 · aprobada en el punto de control 1 con D63 (análisis v0.53), con el boceto revisado por quien cobra (D58(14)) · v0.1 era el borrador · spec de la sexta parte de I4 (BSM-33) · el pago inicial del alta es BSM-34
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.53, [`04-cuaderno-api.md`](./04-cuaderno-api.md) v0.3, [`04-pagos.md`](./04-pagos.md) v0.3 y el boceto [`docs/mockups/BSM-33/`](../mockups/BSM-33/README.md).

## 1. Resumen

`/admin` abre el cuaderno: cada cliente con sus meses, lo que debe y su atraso, y el pago desde la fila; arriba, cuánto deben y lo recibido en el mes (RF-09, RF-10, RF-27, RF-38, D58(7)).

## 2. Objetivos

- **CG1.** `/admin` abre el cuaderno, primero en el menú (D58(7)).
- **CG2.** Cuadrícula en escritorio; un mes a la vez a 360 px (RF-09, D63(1)).
- **CG3.** Pagar desde la fila en dos toques (RF-06, D60(1), A6 a A8).
- **CG4.** Lo que deben y lo recibido en el mes (RF-27, D63(3), D63(6)).
- **CG5.** El `ADMIN` cambia N (RF-38, D63(7)).

## 3. Fuera de alcance

Deudores y comprobante (I5, D58(5)); lo recibido en otros meses (informes, D63(6)); días y visitantes (I7); el pago del alta (BSM-34); pruebas del frontend (AGENTS.md).

## 4. Diseño

### 4.1 Datos

Sin migración: `UMBRAL_ATRASO` llegó con `V9` (D62(5)).

### 4.2 Reglas

- **Lo calcula la API.** Estados, montos y atrasos llegan de `GET /api/cuaderno` y `GET /api/pagos/recaudado`, sin recalcular saldos (RN-11, RNF-23). «Deben» suma los saldos mayores que cero de las filas y cuenta esos clientes (D63(3)).
- **Escritorio.** Una columna por mes y el nombre fijo al deslizar; el mes en curso, marcado y con «Vence el 28» en gris si el día de pago aún no llega. Al final, «Debe» con el atraso de la fila y «Pagar» (RF-09, D62(8), D63(9)).
- **360 px.** Un mes a la vez con flechas, desde el en curso, dentro de los meses de la API (D63(1)). Cada fila dice el estado y el atraso de ese mes, «Vence el 28» si su día de pago aún no llega, o «Sin mensualidad este mes»; debajo, su día de pago y lo que debe en total (D63(8)).
- **Textos.** En cada mes, «Pagó», «Debe», «Falta $10.000», «Adelantado» o vacío; el atraso, «Por cobrar · 5 días», «Atrasado · 42 días» o «Por cobrar · hoy»; junto al filtro, «Atrasado: más de 5 días», N de la API (D63(4), RF-38).
- **Filtro.** «Todos» o «Solo los que deben», las filas con saldo mayor que cero; si no hay, «Nadie debe por ahora.» (D63(2)).
- **Pagar.** «Pagar» abre la ventana de BSM-30 con lo que debe. Al guardar se recargan el cuaderno y lo recibido, la fila resalta una vez y sale «Pago registrado» (RF-06, D60(1), A6 a A8). Con `prefers-reduced-motion`, sin animación (RNF-22). El nombre abre el detalle del cliente (D63(5)).
- **Estados.** Sin «Usar la app desde el», un aviso con el enlace a Configuración para el `ADMIN`; el `OPERATOR`, que la pida al administrador (D58(8), CD-29). Sin filas: «Todavía no hay clientes con mensualidad.» y «Agregar cliente» (D58(7)). Al cargar, un esqueleto. Error: «No se pudo cargar el cuaderno. Revise la conexión.» e «Intentar de nuevo» (D63(4)).
- **Atraso en Configuración.** Una tarjeta «Atraso», solo para el `ADMIN`, con «Días antes de «Atrasado»» (de 1 a 30), la ayuda del boceto (no cobra nada de más) y el error bajo el campo (D63(7), RNF-16, RN-17).

### 4.3 API

- `GET /api/negocio/umbral-atraso` (`CONFIGURACION`, `VER`): `{ umbral }`.
- `PUT /api/negocio/umbral-atraso` (`CONFIGURACION`, `ACTUALIZAR`): `{ umbral }`, entero de 1 a 30; si no, `400` con el campo `umbral` y «Escriba un número de días de 1 a 30.» (D62(5), RNF-16).
- `GET /api/cuaderno` suma `fechaBaja` en la fila y `vence` en la celda (D63(8)); sin saldo, quien pasó a por días ya no sale (D63(11)). Sin módulo nuevo ni cambios en `SecurityConfig`: el `OPERATOR` ya ve el cuaderno y paga, sin Configuración (D58(9), D50(5)).

### 4.4 Pantallas

Las del boceto con D63: `/admin/cuaderno` y la tarjeta «Atraso» en `/admin/configuracion`, a 360 px y en escritorio (RNF-21).

## 5. Casos borde

- **Motos de días 9 y 20, la del 9 cubierta, hoy 20:** «Falta $25.000 · Por cobrar · hoy», ordenada por el 9 (D62(8)).
- **Paga el 28, hoy es 20:** «Vence el 28» (D63(8)).
- **De baja con deuda:** «De baja», lo que debe y sin «Vence» (D62(3)).
- **Nombre de 40 letras, tres días y $1.000.000:** cabe a 360 px (RNF-21).

## 6. Criterios de aceptación (sí o no)

- **CA1.** Cada viñeta y caso borde cita su requisito o decisión.
- **CA2.** Sin datos reales ni contradicciones con el análisis.
- **CA3.** Una página (D38, D40).

Antes de programar:

- **CA4.** El dueño respondió las dudas (D63) y quien cobra revisó el boceto (D58(14)).
- **CA5.** El dueño aprobó las rutas del umbral, sin migración, módulo nuevo ni cambios al `OPERATOR`.

Al programar:

- **CA6.** `CuadernoTest`: quien pasó a por días sale solo si tiene saldo (D63(11)). MockMvc: el `ADMIN` lee y cambia el umbral y el cuaderno lo usa; el `OPERATOR` recibe `403`; 0 y 31 dan `400` con `umbral`; `401` en la barrida.
- **CA7.** Capturas de los estados del boceto, a 360 px y en escritorio, oscuro y claro, sin desborde: con `scripts/capturas.mjs`, y «Cargando» y «Error» con un guion de clics.
- **CA8.** Con `scripts/entorno-prueba.sh`, `/admin` abre el cuaderno y pagar desde una fila cambia su mes y lo recibido.
- **CA9.** `clean verify`, `lint` y `build` en verde.
- **CA10.** Datos ficticios; sin hallazgos RNF-28 (D47).
- **CA11.** `API.md` al día; `EXPLICACION_SISTEMA.md`, en 900 palabras.

## 7. Decisiones

Del dueño: D58, D60, D62 y D63. De la IA: `decisiones.md`.
