# Plan del pago inicial en el alta (I4, BSM-34)

**Estado:** v0.3 · 2026-12-24 · los seis pasos hechos; falta la validación en sesión nueva · plan de [`04-pago-inicial.md`](./04-pago-inicial.md) v0.2
**Depende de:** [`04-pago-inicial.md`](./04-pago-inicial.md) v0.2, [`04-pagos.md`](./04-pagos.md) v0.3, [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.54 (RF-03, RF-06, RN-02, RN-07, RN-17, RNF-21, RNF-25 a RNF-28, D58, D59, D60, D64, CD-14, CD-18, Anexo C: A8) y el boceto [`docs/mockups/BSM-34/`](../mockups/BSM-34/README.md).

Un paso por vez, con `ejecuta-plan`. Cada paso termina con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde, su casilla marcada aquí y lo aprendido en `docs/decisiones.md`, BSM-34, y deja su commit a nombre del dueño, sin firma. Tras el «apruebo», la sesión sigue sin parar, salvo una desviación, una duda de negocio o una comprobación que falle.

## Boceto

`docs/mockups/BSM-34/alta.html`, con las respuestas del dueño (D64): sin «Usar la app desde el», la sección no aparece. 14 estados y 28 capturas a 360 px y en escritorio, sin desborde.

## Aprobaciones (CA5)

El dueño aprobó las tres el 2026-12-24, con los cinco textos nuevos y `pago-campos.component.ts`.

**1. `pagoInicial` en `POST /api/clientes`.** `AltaClienteRequest` suma `@Valid PagoRequest pagoInicial`, opcional; es el mismo DTO de `POST /api/clientes/{id}/pagos`, con sus reglas y mensajes. `ClienteService.crear` guarda el cliente y, si viene el pago, lo registra con `LibroDeCuenta` en la misma transacción: si el pago falla, no queda nada (D58(3)). Un error del caso de uso (fecha futura, persona o canal desactivado) sale como `409` bajo `pagoInicial.<campo>`.

**2. Un permiso más en la misma ruta.** `@PreAuthorize` pide, además de `CLIENTES:CREAR` y `MOTOS:CREAR`, `PAGOS:CREAR` cuando llega `pagoInicial`. Hoy lo tienen los dos roles; la fila del `OPERATOR` no cambia.

**3. Leer la fecha con `CARGOS:VER`.** Para que el alta sepa si falta «Usar la app desde el» y no muestre la sección (D64(4)), `GET /api/negocio/cuenta-desde` pasa de `CONFIGURACION:VER` a `CARGOS:VER`: el `OPERATOR` ya ve esa fecha en `GET /api/cuaderno` (D58(9)). Poner la fecha sigue siendo del `ADMIN`.

Sin migración, sin módulo nuevo, sin cambios en `SecurityConfig`, ninguna dependencia nueva, ningún borrado y nada en `.github/workflows/`.

## Supuestos que este plan da por ciertos

- El pago inicial es un pago como los de BSM-30: `LibroDeCuenta.registrarPago` ya genera las mensualidades omitidas antes de calcular, y los repositorios de la cuenta se unen a la transacción del alta.
- El monto sugerido sale en la pantalla del precio vigente de `GET /api/precios` (`TARIFAS:VER`, que tienen los dos roles) por el número de motos mensuales; no es un saldo y no se recalcula nada.
- Los campos del pago salen de la ventana de BSM-30 a `pago-campos.component.ts`; la ventana se ve igual.
- Datos ficticios: «Familia Mora», «Marta», «Julián».

## Línea base

Se mide en el paso 1; no se estima. La última conocida es la del cierre de BSM-33: `clean verify` con 244 pruebas y 0 `[WARNING]`, `lint` con 0 errores y 7 avisos, y `build` de 496,61 kB.

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo |
|---|------|-------------|---------------------------|
| 1 | Medir el punto de partida y recibir `pagoInicial` en el alta | El campo, la transacción única, el prefijo de los errores, el permiso y sus pruebas; leer la fecha con `CARGOS:VER` | Los tres comandos antes y después. CA6: CD-18 (alta del 20-nov con $25.000: el mes `PAGADO` y ningún cargo hasta el 20-dic), dos motos con $50.000 y el alta sin pago como hoy. CA7: persona desactivada, fecha futura y monto 0 traen `pagoInicial.<campo>` y no dejan cliente, motos, mensualidades ni pago. CA8: el `OPERATOR` da de alta con pago y lee la fecha |
| 2 | Sacar los campos del pago de la ventana a `pago-campos.component.ts` | El componente y la ventana que lo usa | `lint` y `build`; la ventana del cliente y la del cuaderno registran un pago igual que antes, con la misma captura |
| 3 | Poner la sección «Primer pago» en «Nuevo cliente» | La casilla, el sugerido, los avisos y el envío con `pagoInicial` | Con `entorno-prueba.sh`: el sugerido cambia con las motos; el error de un campo del pago queda bajo él; sin moto mensual o sin la fecha no hay sección |
| 4 | Abrir el detalle tras guardar, con el aviso | La navegación y `app-aviso-breve` | El alta con pago abre el detalle con el mes «Pagado» y «Cliente y pago registrados» |
| 5 | Tomar las capturas y hacer el recorrido | Las capturas de CA9, fuera del repositorio, y el registro del recorrido | Los estados del boceto, a 360 px y en escritorio, oscuro y claro, con y sin `--operador`, sin desborde |
| 6 | Comprobar CA1 a CA11: `API.md`, `EXPLICACION_SISTEMA.md` (en 900 palabras), la búsqueda de RNF-28 y la de datos reales; el texto del PR | Documentos al día y el informe de CA | Cada criterio con su valor; la spec en 900 palabras; `git status` limpio |

## El paso más riesgoso

El paso 1. Que el pago y el alta se deshagan juntos depende de que ningún repositorio de la cuenta abra su propia transacción; CA7 lo prueba contando filas después de cada error. Si alguno la abre, el paso se detiene.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 1 | El pago falla y el cliente queda guardado | CA7: las filas de `CLIENTE`, `MOTO`, `CARGO` y `PAGO` después del error |
| 1 | El error sale como `fecha` y no como `pagoInicial.fecha`, lejos de su campo | CA7 lee el nombre del campo |
| 2 | La ventana del pago cambia de aspecto o deja de recordar a quien recibió | La captura de la ventana antes y después y el recorrido del cuaderno |
| 3 | El sugerido no cambia al quitar una moto | El recorrido con dos motos |

## Qué se entrega al final

- `pagoInicial` en el alta, la sección «Primer pago» y el componente de los campos del pago, en `feat/BSM_34_PAGO_INICIAL_ALTA`, con un commit por paso.
- `API.md`, `EXPLICACION_SISTEMA.md` y `decisiones.md` al día, y el PR hacia `develop`.

## Pasos hechos

- [x] 1. `pagoInicial` en el alta
  > Línea base: 244 pruebas, 0 `[WARNING]`, jar de 65.570.959 bytes; `lint` con 0 errores y 7 avisos; `build` de 496,61 kB. Tras el paso: 249 pruebas, 0 `[WARNING]`, jar de 65.571.569 bytes. `PagoInicialApiTest` (5) prueba CD-18 con una y dos motos, el alta sin pago, todo o nada con la persona inactiva, la fecha futura y el monto 0, y el alta con pago del `OPERATOR`; `CuentaApiTest` dice ahora que el `OPERATOR` lee la fecha y no la pone.
- [x] 2. `pago-campos.component.ts`
  > La ventana del pago usa `app-pago-campos`; `lint` con 0 errores y 7 avisos, `build` de 498,24 kB. Con `entorno-prueba.sh`, ocho clientes ficticios y un guion de clics desechable, como `ADMIN` y como `OPERATOR`, en oscuro y en claro: la ventana se ve igual que en BSM-33, trae lo que debe, recuerda a quien recibió, borra el canal al reabrir, muestra «La fecha no puede ser después de hoy.» bajo la fecha y registra desde el cuaderno y desde el detalle, sin desborde.
  > OJO: lo que va dentro de `app-modal` se crea con la página aunque la ventana esté cerrada; por eso los campos van en un `@for` que cambia en cada apertura. Leer el componente hijo con `@ViewChild` en la plantilla dio NG0100: el hijo avisa con `hayQuienRecibe`.
- [x] 3. Sección «Primer pago»
  > `lint` con 0 errores y 7 avisos; `build` de 496,16 kB más 6,04 kB de «Nuevo cliente», que llega en su propio archivo porque con la sección el paquete inicial pasaba los 500 kB (501,02 kB). Con clics: la sección abre marcada con $25.000 y «Sugerido: una mensualidad por cada moto mensual.»; con dos motos mensuales, $50.000; con una por días, $25.000; con las dos por días, desaparece. Desmarcada, sin campos. Con el monto vacío, «Escriba el monto.» bajo el campo, «Revise el campo marcado.» y la página no cambia. Con $25.000 por Nequi, abre el detalle con el primer mes «Pagado» y saldo $0.
- [x] 4. Detalle con el aviso
  > Tras el alta, la navegación pasa el aviso una sola vez al detalle. El detalle lo muestra al recibir la cuenta, por lo que la primera mensualidad ya llega como «Pagado». `clean verify` dio 249 pruebas, `lint` 0 errores y 7 avisos existentes, y `build` 496,34 kB iniciales.
- [x] 5. Capturas y recorrido
  > Con `scripts/entorno-prueba.sh` y datos ficticios: sin fecha de inicio, la sección no aparece para ADMIN ni OPERATOR, en oscuro y claro, móvil y escritorio; con fecha, tarifa y «Marta», aparece marcada con $25.000 y sus campos para los dos roles, sin desborde a 360 px. El recorrido anotado en el paso 3 cubre el alta por Nequi y llega al detalle con el primer mes «Pagado» y saldo $0.
- [x] 6. CA1 a CA11 y documentos
  > CA1 a CA5: spec de 886 palabras con las citas y D64 aprobado. CA6 a CA8: `PagoInicialApiTest` (5), incluido CD-18, todo o nada, ambos roles y lectura del inicio; la suite suma 249 pruebas. CA9: paso 5. CA10: `clean verify`, `lint` sin errores y sus 7 avisos existentes, y `build` de 496,34 kB; búsquedas en `backend/` y `frontend/` sin huellas nuevas de RNF-28 ni datos reales. CA11: `API.md` y `EXPLICACION_SISTEMA.md` v0.16 (888 palabras) al día.
