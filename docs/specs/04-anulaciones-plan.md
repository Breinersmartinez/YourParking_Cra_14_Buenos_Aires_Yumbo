# Plan de Anulaciones y estado de cuenta (I4, BSM-31)

**Estado:** v0.2 · 2026-12-23 · aprobado en el punto de control 1 (CA4 y CA5) con D61 · plan de [`04-anulaciones.md`](./04-anulaciones.md) v0.2
**Depende de:** [`04-anulaciones.md`](./04-anulaciones.md) v0.2, [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.51 (RF-07, RF-08, RF-25, RN-06, RN-07, RN-10, RN-14, RN-15, RN-19, RNF-13 a RNF-19, RNF-23, RNF-25 a RNF-28, D39(8), D58, D60, D61, CD-08, CD-31, CD-32, Anexo C A7 y A8) y [`00-cd-heroku.md`](./00-cd-heroku.md), 4.4.

Un paso por vez, con `ejecuta-plan`. Cada paso termina con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde, su casilla marcada aquí y lo aprendido en `docs/decisiones.md`, BSM-31, y deja su commit a nombre del dueño, sin firma. Tras el «apruebo», la sesión sigue sin parar, salvo una desviación, una duda de negocio o una comprobación que falle.

## Boceto (CA4)

Está en [`docs/mockups/BSM-31/`](../mockups/BSM-31/), con datos ficticios y 34 capturas en `capturas/`: la tarjeta «Cuenta» con «Anular» en cada mensualidad y cada pago y quién registró cada pago; las ventanas «Anular mensualidad» y «Anular pago», con el `400` bajo «Motivo» y el `409` arriba; después de anular, con el aviso y la sección «Anulado»; la misma tarjeta como `OPERATOR`, sin «Anular»; y con textos largos. A 360 px y en escritorio, en tema oscuro y claro. Ninguna captura desborda a 360 px. El dueño lo aprobó el 2026-12-23 sin cambios.

## Aprobaciones que pide este plan (CA5)

El dueño aprobó las cuatro el 2026-12-23, tal como están abajo.

**1. Sin migración.** `CARGO` y `PAGO` ya tienen `FECHA_ANULACION`, `ANULADO_POR` y `MOTIVO_ANULACION` con su `CHECK`. La base no cambia, así que el jar de `develop` arranca sobre ella.

**2. Sin módulo nuevo y la fila del `OPERATOR` sin cambios.** Anular es `CARGOS:ELIMINAR` y `PAGOS:ELIMINAR`, que hoy solo tiene el `ADMIN` (RN-19, D58(9)). `SecurityConfig` no cambia.

**3. Una configuración que cambia:** `JpaAuditingConfig` toma la hora de `FECHA_CREACION` y `ULTIMA_MODIFICACION_DATE` del reloj de Bogotá, el mismo bean `Clock` de `FiltrosConfig`, y no del servidor. Vale para todas las tablas con auditoría. Las filas ya escritas no se tocan; en producción solo hay datos de prueba (D42(4)).

**4. Los textos nuevos** (los demás ya están aprobados o salen del Anexo C):
- Tarjeta «Cuenta»: «Anular» en cada mensualidad y en cada pago (solo el `ADMIN`); debajo de cada pago, «Registró Marta Ospina · 22 dic 2026, 3:40 p. m.».
- Ventana: título «Anular mensualidad» o «Anular pago»; debajo, lo que se anula («9 nov 2026 · $25.000 · ABC12D» o «15 oct 2026 · $45.000 · Transferencia»); «Motivo»; «Cancelar» y el botón «Anular mensualidad» o «Anular pago».
- Lo que pasa después, dentro de la ventana: «Esta mensualidad deja de cobrarse y no se vuelve a anotar. Si tenía algo pagado, pasa a la siguiente o queda a favor.» o «Las mensualidades que cubría vuelven a quedar por pagar.».
- Error bajo el campo: «Escriba el motivo.» y «El motivo va hasta 200 letras.». Arriba de la ventana: «Ya está anulado.», «No existe esa mensualidad.» y «No existe ese pago.»; se reutilizan «Error de conexión con el servidor.» y «No se pudo guardar.».
- Aviso: «Mensualidad anulada» y «Pago anulado».
- Sección «Anulado», y en cada fila «Anuló Marta Ospina · 23 dic 2026, 9:15 a. m.» y «Motivo: …».

Ninguna dependencia nueva, ningún borrado y nada en `.github/workflows/`. Una sola release: nada se renombra, se quita ni se vuelve obligatorio, y la cuenta solo suma campos.

## Supuestos que este plan da por ciertos

- Anular vive en el módulo de cuenta: `LibroDeCuenta` decide con el dominio; la sentencia `UPDATE … WHERE FECHA_ANULACION IS NULL`, con parámetros con nombre, va en los repositorios JPA (RNF-16, RNF-25).
- El nombre de quien registró o anuló sale de `USUARIO` por su correo, que es lo que guarda la auditoría; si el correo ya no está, se muestra el correo.
- La ventana reutiliza `app-modal` con `movimiento` y el aviso de `shared/ui`; no hay componente nuevo de `shared/ui`.
- Datos ficticios: «Marta Ospina», «Julián», «Rosa», «Hermanos Ruiz».

## Línea base

Se mide en el paso 1; no se estima. La última conocida es la del cierre de BSM-30: `clean verify` con 201 pruebas en verde, `lint` con 0 errores y 7 avisos, y `build` de 483,47 kB.

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo |
|---|------|-------------|---------------------------|
| 1 | Medir el punto de partida y probar el dominio: anular un pago y una mensualidad pagada, y que una mensualidad anulada no se regenere | Pruebas de `cuenta/dominio` y lo que falte en el dominio | Los tres comandos con sus cifras antes y después. CA6 sin Spring: CD-08, la mensualidad pagada que pasa lo pagado a la siguiente, CD-32 en el generador; ArchUnit en verde |
| 2 | Abrir la API: anular en `LibroDeCuenta` y los repositorios, las dos rutas, la cuenta con quién registró y con lo anulado, y la hora de auditoría de Bogotá | Rutas nuevas y la cuenta ampliada | MockMvc (CA7): el `ADMIN` anula (`200`) y la cuenta cambia; `OPERATOR` `403`; `400` del motivo; `404` de lo que no existe o es de otro cliente; `409` si ya está anulado; `401`; CD-31 con plan y precio; `registradoEl` en hora de Bogotá con el servidor en UTC; `PermisosTest` y la barrida de `401` con las rutas nuevas |
| 3 | Construir en la tarjeta «Cuenta» «Anular», la ventana, el aviso, la sección «Anulado» y quién registró, según el boceto aprobado | `cliente-detalle`, la ventana de anular y el servicio de la API | `lint` y `build` en verde, con el tamaño contra el del paso 1; el `400` bajo su campo; solo los textos aprobados |
| 4 | Recorrer en local contra PostgreSQL con un `ADMIN` y un `OPERATOR` ficticios | Capturas y el registro de CA8 y CA9 | A 360 px y en escritorio, en oscuro y claro: anular una mensualidad y un pago y ver el saldo; el `400` y el `409` en pantalla; el `OPERATOR` sin «Anular»; A7 y A8 medidos en el navegador. En la base, fecha, usuario y motivo escritos; el jar de `develop` arranca sobre ella; `app` no puede borrar |
| 5 | Comprobar CA1 a CA11: `API.md`, `EXPLICACION_SISTEMA.md` (en 900 palabras con D40, línea `> Versión` incluida), la búsqueda de RNF-28 (D47) y la de datos reales sobre el diff; el texto del PR | Documentos al día y el informe de CA | Cada criterio con su valor; la spec en 900 palabras con D40; `git status` limpio |

## El paso más riesgoso

El paso 2. Anular toca filas que ya existen; si la sentencia no se limita a la fila sin anular, dos toques reescriben quién y cuándo, y si el `404` no comprueba que la fila es del cliente de la ruta, se anula lo de otro cliente. Se prueba antes de abrir la pantalla; si una prueba falla, el paso se detiene.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 1 | El estado de las mensualidades cambia al quitar una pagada | La prueba de la mensualidad pagada da otro saldo o estado |
| 2 | La hora de auditoría sigue en UTC en alguna tabla | Prueba con el reloj en Bogotá y la JVM en UTC |
| 3 | «Anular» aparece al `OPERATOR` | El recorrido del paso 4 lo ve |
| 4 | Una mensualidad anulada reaparece al abrir la cuenta | El saldo cambia al recargar |

## Qué se entrega al final

- Las dos rutas de anulación, la cuenta con quién registró y con lo anulado, la hora de auditoría de Bogotá y la tarjeta «Cuenta» con «Anular», en `feat/BSM_31_ANULACIONES`, con un commit por paso.
- `API.md`, `EXPLICACION_SISTEMA.md` y `decisiones.md` al día, y el PR hacia `develop`.

## Pasos hechos

- [x] 1. Dominio de la anulación
  > Línea base sobre `718bf97`: `clean verify` con 201 pruebas y 0 `[WARNING]`, jar de 65.520.625 bytes; el frontend no cambió desde el cierre de BSM-30 (`lint` con 0 errores y 7 avisos, `build` de 483,47 kB). `Anulacion` (quién, cuándo, motivo) reemplaza el booleano de `Cargo` y `Pago`, que siguen respondiendo `anulado()`; `Pago` suma quién lo registró y cuándo. Pruebas nuevas: CD-08, la mensualidad pagada que se anula (lo pagado cubre la siguiente o queda a favor) y CD-32 en `LibroDeCuentaTest` (abrir el 12-nov y el 10-dic no vuelve a anotar el 9-nov). ArchUnit en verde. `clean verify`: 204 pruebas, 0 `[WARNING]`, jar de 65.522.257 bytes.
- [x] 2. Abrir la API
  > Dos rutas `POST …/anulacion` (CARGOS y PAGOS `ELIMINAR`) que responden la cuenta; la cuenta suma quién registró cada pago y cuándo, y las listas `cargosAnulados` y `pagosAnulados`. La auditoría toma la hora del reloj de Bogotá. `AnulacionesApiTest` (7 pruebas: CD-08 con la hora de las 11:30 p. m., la mensualidad anulada que pasa lo pagado y no se vuelve a anotar, 403 del `OPERATOR`, 400, 404 también de otro cliente, 409 y cliente de baja) y CD-31 con lo anulado en `CuentaApiTest`; la barrida de 401 sube a 40 rutas. `PermisosTest` no cambia: el `OPERATOR` sigue igual. Primera corrida: 3 fallas, porque la cuenta de la respuesta salía sin la anulación (ver decisiones). `clean verify`: 212 pruebas, 0 `[WARNING]`, jar de 65.531.651 bytes.
- [x] 3. Pantalla
  > `AnularComponent` (ventana A7 sobre `app-modal` con `movimiento`, campo «Motivo», textos aprobados y el error bajo el campo o arriba); en la tarjeta «Cuenta», «Anular» en cada mensualidad y cada pago solo con `esAdmin`, la línea «Registró … · fecha, hora» en cada pago y la sección «Anulado» (mensualidades y pagos juntos, lo último anulado primero); avisos «Mensualidad anulada» y «Pago anulado» con el mismo `aviso-breve` del pago. `fechaYHora` en `shared/formato.ts` lee la hora de Bogotá sin pasar por `Date`. `lint`: 0 errores y 7 avisos (la línea base); `build`: 489,99 kB (antes 483,47 kB).
- [x] 4. Recorrido local contra PostgreSQL
  > Con `scripts/entorno-prueba.sh` (PostgreSQL 18) y datos ficticios. Capturas fijas de la ficha a 360 px y en escritorio, oscuro y claro: el `ADMIN` ve «Anular» en cada fila y «Registró … · fecha, hora»; el `OPERATOR` no ve «Anular». Recorrido con clics en las cuatro combinaciones: anular un pago ($5.000 → $50.000), el `400` «Escriba el motivo.» bajo el campo, el `409` «Ya está anulado.» arriba de la ventana (la mensualidad se anuló antes por la API) y anular una mensualidad pagada ($0), con la sección «Anulado»; sin desborde. A7 medido: 200 ms al abrir (`desde-abajo` a 360 px, `funde` en escritorio) y 150 ms al cerrar; A8: el aviso estuvo de 4.066 a 4.096 ms en pantalla. En la base, fecha, correo de quien anuló y motivo; `app` recibe «permission denied» al borrar en `PAGO` y `CARGO`. Con la JVM en UTC, la rama guarda la hora de Bogotá (00:05 cuando en UTC eran las 05:06); el jar de `develop` (`e487fd0`) arranca después sobre esa base, lee el mismo saldo y registra un pago; Flyway sigue en V8.
- [x] 5. Criterios y documentos
  > `API.md` con las dos rutas, el cuerpo `{ motivo }`, sus errores y los campos nuevos de la cuenta; `DICCIONARIO_DATOS.md` con la hora de Bogotá de la auditoría (y la nota de las filas anteriores) y el correo en `ANULADO_POR`; `EXPLICACION_SISTEMA.md` v0.13 en 899 palabras. Spec en 895 palabras. Sin migración nueva. Búsqueda de RNF-28 sobre lo agregado: sin hallazgos (solo «todo» dentro de «metodo»); ninguna línea Java agregada pasa de 120 caracteres. Búsqueda de datos reales (teléfonos, correos, direcciones): ninguno; los nombres son los ficticios del boceto y de las pruebas. CA1 a CA11 cumplidos (informe en el PR).
