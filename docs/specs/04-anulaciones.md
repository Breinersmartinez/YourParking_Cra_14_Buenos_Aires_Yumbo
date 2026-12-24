# Anulaciones y estado de cuenta: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** v0.2 · 2026-12-23 · aprobada en el punto de control 1 con D61 (análisis v0.51) · v0.1 era el borrador · spec de la cuarta parte de I4 (BSM-31) · cuaderno y pago inicial son BSM-32 a BSM-34
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.51, [`04-cargos-y-saldo.md`](./04-cargos-y-saldo.md) v0.4, [`04-pagos.md`](./04-pagos.md) v0.3 y [`00-cd-heroku.md`](./00-cd-heroku.md), 4.4.

## 1. Resumen

El administrador anula con motivo una mensualidad o un pago mal anotados, y la cuenta del cliente queda completa: lo que vale, lo anulado con quién, cuándo y por qué, y quién registró cada pago (RF-07, RF-08, RF-25, RN-10).

## 2. Objetivos

- **CG1.** Anular una mensualidad o un pago con motivo obligatorio, sin borrar (RF-08, RN-10, CD-08).
- **CG2.** Recalcular al anular: un pago anulado devuelve sus mensualidades a deuda y una mensualidad anulada pasa lo pagado a la siguiente o lo deja a favor (D58(1)).
- **CG3.** Mostrar quién registró cada pago y cuándo, y lo anulado con quién, cuándo y motivo (RF-07, RF-25, D60(3)).
- **CG4.** Corregir un plan o un precio una vez anuladas las mensualidades de su vigencia (D58(1), CD-31).

## 3. Fuera de alcance

Deshacer una anulación: se registra de nuevo (RN-10); que el `OPERATOR` anule (D58(9)); anular desde el cuaderno (BSM-33); lo recaudado por persona y `ADELANTADO` (BSM-32, D60(2), D60(6)); el pago del alta (BSM-34); el comprobante (I5, D58(5)); los días de cliente y de visitantes (I7).

## 4. Diseño

### 4.1 Datos

Sin migración: `CARGO` (`V6`) y `PAGO` (`V8`) ya guardan la fecha, el usuario y el motivo de la anulación, y un `CHECK` exige los tres o ninguno (RN-10).

### 4.2 Reglas

- Motivo obligatorio, hasta 200 letras, el largo de la columna (RF-08).
- Solo se anula lo que no está anulado. Anular es una sola sentencia que solo toca la fila sin anular: un doble toque o dos personas a la vez no la anulan dos veces (RNF-25, D39(8)).
- Un pago anulado no cuenta en el saldo y los demás cubren de nuevo en orden (RN-06, D58(1), CD-08).
- Una mensualidad anulada no se vuelve a generar: esa fecha queda sin cobrar (D58(1), D61(1), CD-32).
- Con las mensualidades de su vigencia anuladas, el plan o el precio se corrige; antes, `409` como hoy (D58(1), CD-31).
- Se anula también en un cliente o una moto de baja, que conservan deuda e historial (RN-15, D61(5)).
- Quien anula es el usuario de la sesión. Quien registró y quien anuló se muestran por su nombre, con fecha y hora de Bogotá (RF-25, RN-14, D61(2), D61(3)).
- La hora de registro sale del reloj de Bogotá: hoy la auditoría toma la del servidor, que en Heroku es UTC (RN-14).
- El dominio decide sin Spring ni JPA (RNF-23).

### 4.3 API

- `POST /api/clientes/{id}/cargos/{idCargo}/anulacion` (`CARGOS`, `ELIMINAR`) y `POST /api/clientes/{id}/pagos/{idPago}/anulacion` (`PAGOS`, `ELIMINAR`), con `{ motivo }`: `200` con la cuenta al día (RF-08, D58(9)). Ningún módulo nuevo; el `OPERATOR` sigue sin `ELIMINAR`. `SecurityConfig` no cambia.
- `GET /api/clientes/{id}/cuenta`: cada pago suma `registradoPor` y `registradoEl`, y llegan `cargosAnulados` y `pagosAnulados`, con `anuladoPor`, `anuladoEl` y `motivo` (RF-07, RF-25). `cargos` y `pagos` siguen sin lo anulado: el frontend anterior no lo muestra como vigente (`00-cd-heroku.md`, 4.4).
- `@Valid` en la entrada (`400`); `404` si no existe o es de otro cliente; `409` si ya está anulado (RNF-16, RN-10).

### 4.4 Pantallas

- En la tarjeta «Cuenta», cada mensualidad y cada pago tienen «Anular», solo para el `ADMIN` (D58(9)); cada pago dice quién lo registró y cuándo (RF-25).
- Ventana «Anular mensualidad» o «Anular pago», como la del pago (A7): qué se anula, «Motivo» y qué pasa después.
- Al anular, el aviso «Mensualidad anulada» o «Pago anulado» se va solo a los 4 s (A8).
- Sección «Anulado» al final de la tarjeta, atenuada, con quién, cuándo y motivo (RF-08, RF-25, D61(4)).
- La cuenta se abre con un toque desde la lista de clientes (RF-07).
- `shared/ui`; el error va bajo su campo (spec 03-clientes-motos, 4.4).

## 5. Casos borde

- **Anular el pago que dejaba saldo a favor:** el saldo baja y puede volver a deuda (CD-08, D58(1)).
- **Anular una mensualidad ya pagada:** lo pagado cubre la siguiente o queda a favor (D58(1)).
- **Dos personas anulan lo mismo a la vez:** la segunda recibe `409` (RNF-25).
- **Usuario desactivado después:** su nombre sigue en la cuenta (RN-10).

## 6. Criterios de aceptación (sí o no)

- **CA1.** Cada viñeta y caso borde cita su requisito o decisión.
- **CA2.** Sin datos reales ni contradicciones con el análisis.
- **CA3.** Una página (D38, D40).

Antes de programar:

- **CA4.** El dueño aprobó el boceto, a 360 px y en escritorio.
- **CA5.** El dueño aprobó que no hay migración ni módulo nuevo, la fila del `OPERATOR` sin cambios y los textos nuevos.

Al programar:

- **CA6.** Dominio sin Spring: CD-08, la mensualidad pagada que se anula y CD-32.
- **CA7.** MockMvc: el `ADMIN` anula una mensualidad y un pago y la cuenta cambia; el `OPERATOR` recibe `403`; `400`, `404`, `409` y `401`; CD-31 con el plan y con el precio; quién registró y quién anuló, con su hora.
- **CA8.** PostgreSQL: anular deja fecha, usuario y motivo, el jar de `develop` arranca sobre esa base y `app` no borra (RN-10).
- **CA9.** `clean verify`, `lint` y `build` en verde; 360 px y escritorio con `400` y `409`; A7 y A8 medidos.
- **CA10.** Datos ficticios; sin hallazgos RNF-28 (D47).
- **CA11.** `API.md` al día; `EXPLICACION_SISTEMA.md`, en 900 palabras.

## 7. Decisiones

Del dueño: D58, D60 y D61; siguen D39(8) y D55. De la IA: `decisiones.md`.
