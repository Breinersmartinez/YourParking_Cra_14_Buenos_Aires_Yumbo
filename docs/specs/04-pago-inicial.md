# Pago inicial en el alta: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** v0.2 · 2026-12-24 · aprobada en el punto de control 1 con D64 (análisis v0.54): sin «Usar la app desde el», la sección no aparece · v0.1 era el borrador · spec de la séptima y última parte de I4 (BSM-34)
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.54, [`03-clientes-motos.md`](./03-clientes-motos.md), [`04-cargos-y-saldo.md`](./04-cargos-y-saldo.md) v0.4, [`04-pagos.md`](./04-pagos.md) v0.3 y el boceto [`docs/mockups/BSM-34/`](../mockups/BSM-34/README.md).

## 1. Resumen

En el alta de un cliente con moto mensual, quien cobra registra en la misma pantalla el primer pago, con un monto sugerido editable. Cliente, mensualidades y pago se guardan juntos o nada (RF-03, RN-02, D58(3), CD-18).

## 2. Objetivos

- **CG1.** El primer pago desde «Nuevo cliente» (RF-03, D58(3)).
- **CG2.** Sugerir el monto y dejarlo cambiar (D58(3)).
- **CG3.** Todo o nada: un error en el pago no deja el cliente guardado sin pago (D58(3), RNF-25).

## 3. Fuera de alcance

El pago de los días y de los visitantes (I7); reactivar a un cliente (D58(4)); el comprobante (I5, D58(5)); cambiar la ventana del pago de BSM-30, salvo sacar sus campos a un componente; pruebas del frontend (AGENTS.md).

## 4. Diseño

### 4.1 Datos

Sin migración: el pago es una fila de `PAGO` (`V8`) y las mensualidades, de `CARGO`.

### 4.2 Reglas

- **Cuándo se ofrece.** Si alguna moto del alta es mensual y «Usar la app desde el» está puesta (D58(8)). Sin esa fecha no aparece, sin aviso (D64(4)); sin moto mensual tampoco, porque los días llegan en I7 (D64(5)).
- **Monto sugerido.** Una mensualidad por cada moto mensual, al precio vigente de hoy: $25.000 con una moto y $50.000 con dos (RN-02, CD-18, D64(1)). Se puede cambiar, de $1 a $1.000.000 (D60(5)).
- **Campos.** Los de la ventana del pago: «Recibido por», que recuerda al último elegido, «Cómo pagó», canal solo en transferencia, fecha de hoy por omisión y nota (D58(10), D59).
- **Todo o nada.** Cliente, motos, planes, sus mensualidades hasta hoy y el pago van en una transacción; si el pago no pasa, el cliente tampoco (D58(3), RNF-25).
- **A qué se aplica.** Cubre la mensualidad más antigua y lo que sobra queda a favor (RN-07, D58(2)). Con «Empieza el» de hoy y $25.000, el primer mes queda pagado (CD-18).
- **Casilla.** «Registrar el primer pago» aparece marcada, porque la mensualidad es por adelantado; desmarcada, el alta va sin pago (RN-02, D64(2)).
- **Al guardar.** Abre el detalle del cliente con «Cliente y pago registrados» o «Cliente registrado» (A8, D64(3)).
- **Textos.** Sección «Primer pago», casilla «Registrar el primer pago», ayuda «Sugerido: una mensualidad por cada moto mensual.».

### 4.3 API

- `POST /api/clientes` suma `pagoInicial`, opcional, con los campos y las reglas de `POST /api/clientes/{id}/pagos`, y `@Valid` (D58(3), D58(10)).
- Con `pagoInicial`, pide además `PAGOS:CREAR`, que hoy tienen los dos roles (D58(9)). Sin módulo nuevo ni cambios en `SecurityConfig`.
- `GET /api/negocio/cuenta-desde` pasa de `CONFIGURACION:VER` a `CARGOS:VER`: el `OPERATOR` ya la ve en el cuaderno; ponerla sigue siendo del `ADMIN` (D58(9), D64(4)).
- Los errores del pago van bajo `pagoInicial.<campo>`: `400` del formato y `409` de la fecha futura y de la persona o el canal desactivado (D55, D59).
- `201` con el cliente, como hoy.

### 4.4 Pantallas

- «Primer pago» va al final de «Nuevo cliente», a 360 px y en escritorio (RNF-21).
- Los campos del pago salen a `pago-campos.component.ts`, que usan la ventana de BSM-30 y esta sección; la ventana no cambia de aspecto.
- El monto sugerido se recalcula al agregar o quitar una moto o cambiar su plan, mientras quien cobra no lo haya escrito.

## 5. Casos borde

- **Nadie activo en «Recibido por»:** el mensaje de la ventana; con la casilla marcada no se guarda (D58(10)).
- **«Empieza el» pasado:** las mensualidades desde ahí (o desde «Usar la app desde el») se generan al guardar (RN-07, D58(8)).
- **«Empieza el» futuro:** el pago queda a favor y cubre la mensualidad cuando llegue (RN-07, CD-14).
- **Placa repetida o error en un campo del pago:** no se guarda nada; el error va bajo su campo (D58(3)).
- **Sin precio de la mensualidad:** sin sugerido; el monto queda vacío.

## 6. Criterios de aceptación (sí o no)

- **CA1.** Cada viñeta y caso borde cita su requisito o decisión.
- **CA2.** Sin datos reales ni contradicciones con el análisis.
- **CA3.** Una página (D38, D40).

Antes de programar:

- **CA4.** El dueño respondió las dudas (D64) y el boceto quedó con su cambio, a 360 px y en escritorio.
- **CA5.** El dueño aprobó `pagoInicial` con `PAGOS:CREAR`, leer la fecha con `CARGOS:VER`, sin migración ni módulo nuevo, los textos y `pago-campos`.

Al programar:

- **CA6.** MockMvc: CD-18 con el alta del 20-nov y $25.000: el primer mes `PAGADO` y ningún cargo nuevo hasta el 20-dic; dos motos y $50.000; sin `pagoInicial`, como hoy.
- **CA7.** Todo o nada: con una persona desactivada, una fecha futura o un monto de 0, la respuesta trae el campo `pagoInicial.<campo>` y no quedan cliente, motos, mensualidades ni pago.
- **CA8.** El `ADMIN` y el `OPERATOR` dan de alta con pago; `401` sin sesión en la barrida.
- **CA9.** Capturas con `scripts/capturas.mjs` y un guion de clics, a 360 px y en escritorio, oscuro y claro, sin desborde; recorrido con `scripts/entorno-prueba.sh`: el alta con pago abre el detalle con el mes pagado, como `ADMIN` y como `OPERATOR`.
- **CA10.** `clean verify`, `lint` y `build` en verde; datos ficticios; sin hallazgos RNF-28 (D47).
- **CA11.** `API.md` al día; `EXPLICACION_SISTEMA.md`, en 900 palabras.

## 7. Decisiones

Del dueño: D58, D59, D60 y D64. De la IA: `decisiones.md`.
