# Cuaderno digital, API: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** v0.3 · 2026-12-24 · aprobada en el punto de control 1 con D62 (análisis v0.52) · v0.3 precisa `ADELANTADO` y qué clientes salen con D63(10) y D63(11), y suma `fechaBaja` y `vence` (D63(8)), de BSM-33 · v0.1 era el borrador · spec de la quinta parte de I4 (BSM-32) · la pantalla del cuaderno y el pago inicial son BSM-33 y BSM-34
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.52, [`04-cargos-y-saldo.md`](./04-cargos-y-saldo.md) v0.4, [`04-pagos.md`](./04-pagos.md) v0.3, [`04-anulaciones.md`](./04-anulaciones.md) v0.2 y [`00-cd-heroku.md`](./00-cd-heroku.md), 4.4.

## 1. Resumen

La API arma el cuaderno digital: cada cliente con sus meses en `PAGADO`, `PARCIAL`, `DEBE` o `ADELANTADO`, lo que debe y su atraso (RF-09, RF-10, RF-38, RN-11), y lo recaudado en el mes por quien recibió el dinero (RF-27, CD-23).

## 2. Objetivos

- **CG1.** Clientes por meses, con el estado de cada mes calculado (RF-09, RN-11, CD-17).
- **CG2.** Los meses cubiertos por adelantado salen `ADELANTADO` (RF-10, D60(6), CD-14).
- **CG3.** Cada deuda lleva `POR_COBRAR` o `ATRASADO` según el umbral N (RF-38, D58(6), CD-24).
- **CG4.** Lo recaudado en un mes, por persona y en total (RF-27, D60(2), CD-23).
- **CG5.** Un número fijo de consultas (RNF-24).

## 3. Fuera de alcance

La pantalla del cuaderno, que `/admin` lo abra y editar N (BSM-33, D58(7), D58(14)); la lista de deudores y el comprobante (I5, D58(5)); los días de cliente y de visitantes (I7); el pago del alta (BSM-34).

## 4. Diseño

### 4.1 Datos

`V9` agrega a `NEGOCIO` la columna `UMBRAL_ATRASO`, entera, obligatoria, con valor 5 y entre 1 y 30 (D58(6), D62(5)). La versión anterior trabaja sobre ella: basta una release (`00-cd-heroku.md`, 4.4).

### 4.2 Reglas

- **Meses.** El mes en curso de Bogotá y los cinco anteriores, ninguno antes del mes de «Usar la app desde el», más los siguientes mientras algún cliente tenga uno `ADELANTADO` (D58(7), D62(7), RN-14).
- **Una fila por cliente.** Cada celda junta las mensualidades de sus motos con fecha en ese mes: `PAGADO` si todas están cubiertas, `DEBE` si ninguna tiene nada cubierto y `PARCIAL` en otro caso (RN-11, D58(2), D62(1)). Un mes sin mensualidades queda vacío.
- **`ADELANTADO`.** Lo pagado cubre como en la cuenta, por fecha y moto, sin lo anulado (D58(1), D60(4), RN-10). Lo que sobra cubre en orden los ciclos sin cargo, con el precio que regirá ese día (RN-02, RN-09). Un mes cuyo día de pago aún no llega sale `ADELANTADO` si queda cubierto del todo; lo que no alcanza sigue a favor (RN-07, D62(2), D63(10), CD-14).
- **Atraso.** Cada mes `DEBE` o `PARCIAL` lleva los días desde su mensualidad más antigua sin cubrir: `POR_COBRAR` si son N o menos, `ATRASADO` si son más. La fila los cuenta desde su mensualidad sin pagar más antigua, de cualquier moto y aunque quede fuera de los meses (RF-38, RN-17, D62(8), CD-24). Sin recargo.
- **Qué clientes.** Quien tiene, en una moto activa, un plan mensual que rige hoy o después, y quien tenga saldo distinto de cero (RN-15, D62(3), D63(11)). Por su día de pago más temprano y alias, como el cuaderno (D62(4), D62(8)).
- **Abrir genera.** Pedir el cuaderno genera lo omitido de todos los clientes, sin duplicar con dos peticiones a la vez (RF-05, CD-22, RNF-25). Sin fecha de inicio no genera nada (D58(8), CD-29).
- **Recaudado.** Los pagos válidos con fecha en el mes, sumados por quien recibió, con su nombre de hoy, y el total (RF-27, D59(3), CD-23).
- El dominio calcula sin Spring ni JPA (RNF-23).

### 4.3 API

- `GET /api/cuaderno` (`CARGOS`, `VER`): `{ cuentaDesde, umbral, meses, filas }`. Cada fila: `idCliente`, `alias`, `fechaBaja`, `diasDePago`, `saldo`, `diasDeAtraso`, `atraso` y una celda por mes con `estado`, `falta`, `diasDeAtraso`, `atraso` y `vence` (RF-09, D63(8)).
- `GET /api/pagos/recaudado?mes=2026-11` (`PAGOS`, `VER`, D62(6)): `{ mes, total, porPersona }`, con `idReceptor`, `nombre` y `total` de quien recibió algo. Sin `mes`, el de hoy en Bogotá; mal escrito o antes de enero de 2025, `400` con el campo `mes` (D55, RNF-16).
- Sin módulo nuevo ni cambios en `SecurityConfig`: el `OPERATOR` ya tiene los dos permisos (D58(9)).
- Todo se lee de una vez, sin una consulta por cliente (RNF-24).

### 4.4 Pantallas

Ninguna. Si el boceto de BSM-33 pide otro dato, se suma allá sin quitar nada (D58(14)).

## 5. Casos borde

- **Motos con días de pago 9 y 20, la del 9 cubierta y la del 20 no:** el mes queda `PARCIAL`; la fila se ordena por el 9 y su atraso cuenta desde el 20 (D58(2), D62(1), D62(8)).
- **Lo pagado de más no alcanza para un mes:** queda a favor (RN-07, D62(2)).
- **Hoy es el día de pago y no ha pagado:** `DEBE` con 0 días y `POR_COBRAR` (RN-17).

## 6. Criterios de aceptación (sí o no)

- **CA1.** Cada viñeta y caso borde cita su requisito o decisión.
- **CA2.** Sin datos reales ni contradicciones con el análisis.
- **CA3.** Una página (D38, D40).

Antes de programar:

- **CA4.** El dueño respondió las dudas del punto de control 1 (D62).
- **CA5.** El dueño aprobó `V9`, que no hay módulo nuevo y la fila del `OPERATOR` sin cambios.

Al programar:

- **CA6.** Dominio sin Spring: CD-04, CD-05, CD-14, CD-17, CD-23, CD-24 y los casos borde.
- **CA7.** MockMvc: el cuaderno y lo recaudado con `ADMIN` y `OPERATOR`; `400` del mes; `401`; abrir dos veces no duplica; las consultas no crecen al pasar de 3 a 30 clientes.
- **CA8.** PostgreSQL: `V9` corre sobre `V8`, el jar de `develop` arranca sobre `V9` y `app` no borra (RN-10).
- **CA9.** `clean verify`, `lint` y `build` en verde.
- **CA10.** Datos ficticios; sin hallazgos RNF-28 (D47).
- **CA11.** `API.md` y `DICCIONARIO_DATOS.md` al día; `EXPLICACION_SISTEMA.md`, en 900 palabras.

## 7. Decisiones

Del dueño: D58, D60, D61 y D62; siguen D55 y D57. De la IA: `decisiones.md`.
