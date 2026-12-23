# Plan de Pagos (I4, BSM-30)

**Estado:** v0.3 · 2026-12-23 · suma la respuesta a la validación · v0.2 aprobado en el punto de control 1 (CA4 y CA5) con D60 · plan de [`04-pagos.md`](./04-pagos.md) v0.3
**Depende de:** [`04-pagos.md`](./04-pagos.md) v0.3, [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.50 (RF-06, RF-07, RF-10, RF-27, RF-28, RN-06 a RN-12, RN-17, RNF-13 a RNF-19, RNF-23, RNF-25 a RNF-28, D14, D39(8), D55, D58, D59, D60, Anexo C A7 y A8) y [`00-cd-heroku.md`](./00-cd-heroku.md), 4.4.

Un paso por vez, con `ejecuta-plan`. Cada paso termina con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde, su casilla marcada aquí y lo aprendido en `docs/decisiones.md`, BSM-30, y deja su commit a nombre del dueño, sin firma. Tras el «apruebo», la sesión sigue sin parar, salvo una desviación, una duda de negocio o una comprobación que falle.

## Boceto (CA4)

Está en [`docs/mockups/BSM-30/`](../mockups/BSM-30/), con datos ficticios y 26 capturas en `capturas/`: la tarjeta «Cuenta» con mensualidades pagadas, en parte y sin pagar, la ventana «Registrar pago» en efectivo y en transferencia, con el `400` y el `409` bajo su campo, sin nadie que reciba (como `ADMIN` y como `OPERATOR`), después de guardar con el aviso y saldo a favor, sin pagos y con textos largos; a 360 px y en escritorio, en tema oscuro y claro. Ninguna captura desborda a 360 px. El dueño lo aprobó el 2026-12-22 sin cambios.

## Aprobaciones que pide este plan (CA5)

El dueño aprobó las tres el 2026-12-22, tal como están abajo.

**1. `V8__pagos.sql`.** Es el bloque de 4.1 de la spec: una tabla nueva y su índice. El jar anterior arranca y trabaja, porque no lee la tabla y `validate` solo revisa lo que sus entidades nombran. `db/roles.sql` no cambia: los privilegios por omisión dan a `app` `SELECT`, `INSERT` y `UPDATE`, sin `DELETE` (D43(1)).

**2. `PAGOS` en `Modulo`, y la fila del `OPERATOR` en `Permisos`:** `VER` y `CREAR`, sin `ACTUALIZAR` ni `ELIMINAR` (D58(9)). `SecurityConfig` no cambia: las rutas nuevas caen en `anyRequest().authenticated()` con `@PreAuthorize`, sin cookies, CORS ni cabeceras nuevas.

**3. Los textos nuevos** (los demás ya están aprobados o salen del Anexo C):
- Tarjeta «Cuenta»: «A favor», «Registrar pago», «Pagado», «Debe · 11 días de atraso», «Faltan $5.000 · 31 días de atraso», «1 día de atraso», «hoy es el día de pago», «Pagos», «Todavía no hay pagos.» y cada pago como «Efectivo · recibió Marta» o «Transferencia · Nequi · recibió Julián», con la nota debajo.
- Ventana: título «Registrar pago», debajo el alias y lo que debe; «Monto», «Recibido por» («Elija quién»), «Cómo pagó» con «Efectivo» y «Transferencia», «Canal» con «Sin canal», «Fecha», «Nota (opcional)», «Cancelar» y «Guardar pago».
- Sin nadie activo: «Falta quién recibe el dinero.» y «Agregarlo en Configuración» (`ADMIN`) o «Pídale al administrador que lo agregue.» (`OPERATOR`).
- Errores bajo el campo: «Escriba el monto.», «El monto va de $1 a $1.000.000.», «Elija quién recibió el dinero.», «La fecha no puede ser después de hoy.», «Esa persona ya no recibe pagos.», «Ese canal está desactivado.» y «La nota va hasta 200 letras.». Se reutiliza «La fecha no puede ser antes del 1 ene 2025.».
- Solo en la API, porque la pantalla no deja llegar a ellos: «Elija cómo pagó.», «El canal va solo con transferencia.» y «Escriba la fecha.».
- Arriba de la ventana se reutilizan «No existe ese cliente.», «No existe esa persona.», «No existe ese canal.», «Error de conexión con el servidor.» y «No se pudo guardar.».

Ninguna dependencia nueva (las animaciones de A7 y A8 son CSS), ningún borrado y nada en `.github/workflows/`. Una sola release: nada se renombra, se quita ni se vuelve obligatorio.

## Supuestos que este plan da por ciertos

- El pago vive en el módulo de cuenta: `Pago` y el cálculo de lo cubierto en `dominio`, sin Spring (RNF-23); registrar en `casosdeuso`; la tabla, el controlador y los DTO en `adaptadores`. Un puerto nuevo, `RepositorioDePagos`, como `RepositorioDePrecios`.
- Quién registró sale de `@CreatedBy` (RF-27); no hay columna aparte.
- La fecha futura y la persona o el canal desactivados son `409` con su campo, como las reglas de precios; lo que valida el DTO es `400`.
- La ventana usa `app-modal` con una entrada nueva para A7, que sale con una clase y 150 ms de espera; las otras ventanas no cambian. El aviso de A8 va en `shared/ui`, porque BSM-33 y BSM-34 lo usan.
- Datos ficticios: «Marta», «Julián», «Rosa», «Hermanos Ruiz».

## Línea base

Se mide en el paso 1; no se estima. La última conocida es la del cierre de BSM-29: `clean verify` con 178 pruebas en verde, `lint` con 0 errores y 7 avisos, y `build` de 468,40 kB.

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo |
|---|------|-------------|---------------------------|
| 1 | Medir el punto de partida y crear la tabla con su entidad: `V8` aprobada, `PagoJpa` y su repositorio, sin endpoints | Datos según 4.1 | Los tres comandos con sus cifras antes y después. Prueba de tabla (CA7): Flyway sobre H2 con `validate`; la base rechaza monto 0, canal en efectivo y pago sin persona |
| 2 | Escribir el dominio: el pago, lo que cubre cada cargo con su estado y sus días y el saldo con pagos | Clases de `cuenta/dominio` y sus pruebas | CA6 sin Spring: CD-04, 05, 06, 07, 14, 17 y 19; dos motos con la misma fecha (D58(2)); un pago anulado no cuenta; ArchUnit en verde |
| 3 | Abrir la API: `PAGOS` y la fila del `OPERATOR`, el puerto y su adaptador, registrar en `LibroDeCuenta`, la ruta del pago y la cuenta con estados y pagos | La ruta nueva y la cuenta ampliada | MockMvc (CA8): el `ADMIN` y el `OPERATOR` registran (`201`) y la cuenta cambia; `400` por cada campo; `409` con fecha futura, persona y canal desactivados, con su campo; `404` de cliente, persona y canal; el pago guarda como quien registró al usuario de la sesión, distinto de quien recibió (D60(3)); `PermisosTest` y la barrida de `401` con las rutas nuevas |
| 4 | Construir en la tarjeta «Cuenta» los estados, los pagos y la ventana según el boceto aprobado, con A7, A8 y la persona recordada | `cliente-detalle`, `modal`, el aviso y el servicio de la API | `lint` y `build` en verde, con el tamaño contra el del paso 1; el `400` y el `409` bajo su campo; solo los textos aprobados |
| 5 | Recorrer en local contra PostgreSQL con un `ADMIN` y un `OPERATOR` ficticios y comprobar `V8` | Capturas y el registro de CA9 y CA10 | A 360 px y en escritorio, en oscuro y claro: pagar en efectivo y en transferencia, parcial y con excedente; el `400` y el `409` en pantalla; toques contados desde la lista de clientes; duración de la ventana y del aviso medida en el navegador. `V8` corre sobre `V7` en PostgreSQL 18; el jar de `develop` arranca contra esa base; `app` no puede borrar en `PAGO` |
| 6 | Comprobar CA1 a CA12: `API.md`, `DICCIONARIO_DATOS.md`, `EXPLICACION_SISTEMA.md` (en 900 palabras con D40, línea `> Versión` incluida), la búsqueda de RNF-28 (D47) y la de datos reales sobre el diff; el texto del PR | Documentos al día y el informe de CA | Cada criterio con su valor; la spec en 900 palabras con D40; `git status` limpio |

## El paso más riesgoso

El paso 2. El orden de lo cubierto decide todos los estados: si una mensualidad de la moto nueva se cubre antes que la de la moto vieja de la misma fecha, o si un pago anulado sigue sumando, la cuenta y el cuaderno de BSM-32 muestran otra cosa que la calculadora. Se prueba con los casos dorados antes de abrir la API; si uno no cuadra, el paso se detiene y se revisa el caso con el dueño antes de cambiar la regla.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 1 | `validate` no reconoce `numeric(9, 0)` o el `CHECK` del canal | La prueba de tabla falla al arrancar |
| 3 | La fecha de hoy sale en UTC y no en Bogotá, y un pago a las 11 p. m. da `409` por fecha futura | Prueba con el reloj en 23:30 de Bogotá (CD-12) |
| 4 | La ventana se cierra antes de la animación de salida o queda montada | El recorrido del paso 5 la ve o no la ve |
| 5 | El monto con puntos de miles llega mal a la API | El pago queda con otro valor en la cuenta |

## Qué se entrega al final

- `V8`, el dominio del pago con sus casos dorados, la ruta del pago, la cuenta ampliada y la tarjeta «Cuenta» con la ventana del pago, en `feat/BSM_30_PAGOS`, con un commit por paso.
- `API.md`, `DICCIONARIO_DATOS.md`, `EXPLICACION_SISTEMA.md` y `decisiones.md` al día, y el PR hacia `develop`.

## Pasos hechos

- [x] 1. `V8`, `PagoJpa` y su repositorio
  > Línea base sobre `8072171`: `clean verify` con 178 pruebas y 0 `[WARNING]`, jar de 65.498.447 bytes; `lint` con 0 errores y los 7 avisos de siempre; `build` de 468,40 kB iniciales. `V8` es el bloque de 4.1 sin cambios y `validate` lo acepta en H2. `PagoTablaTest` (4): efectivo y transferencia con canal y sin canal se guardan, hasta $1.000.000; la base rechaza $0, $1.000.001, el canal en efectivo y el pago sin persona. `MetodoDePago` va en el dominio porque el cálculo y el pago lo usan. `clean verify`: 182 pruebas, 0 `[WARNING]`. El frontend no cambió.
- [x] 2. Dominio del pago
  > `Pago`, `EstadoDelMes` (`PAGADO`, `PARCIAL`, `DEBE`), `EstadoDeCuenta` con `CargoCubierto` (estado, lo que falta y días de atraso) y `Saldo` con pagos. La suma de los pagos válidos cubre los cargos válidos por fecha y, a igual fecha, por la moto de menor id (D60(4)); el resultado conserva el orden de entrada y no lista los anulados. `EstadoDeCuentaTest` (10): CD-04, 05, 06, 07, 14, 17 y 19, la misma fecha en dos motos, los anulados y el día de pago con 0 días. ArchUnit en verde. Mientras el paso 3 no conecta los pagos, `LibroDeCuenta` calcula el saldo con la lista vacía. `clean verify`: 192 pruebas, 0 `[WARNING]`.
- [x] 3. API del pago
  > `Modulo.PAGOS` con `VER` y `CREAR` para el `OPERATOR`. `RepositorioDePagos` y su adaptador, que lee la persona y el canal por su nombre de hoy (D59(3)). `LibroDeCuenta.registrarPago`: `404` de cliente, persona y canal, y `409` con su campo para fecha futura, persona o canal desactivado; guardar es una sola inserción en su transacción. `POST /api/clientes/{id}/pagos` en `CuentaController` responde `201` con la cuenta, que ahora trae estado, lo que falta y días por cargo, y los pagos válidos. `PagosApiTest` (9): CD-07 y CD-17, lo que sobra a favor y el pago anulado, quién registró (el usuario de la sesión) distinto de quien recibió (D60(3)), cada `400`, la fecha futura a las 23:30 de Bogotá (CD-12), los `409`, los `404`, el cliente de baja y el `401`. `PermisosTest` y la barrida de `401` con la ruta nueva (38). `clean verify`: 201 pruebas, 0 `[WARNING]`, jar de 65.520.625 bytes.
- [x] 4. La ventana del pago en la cuenta del cliente
  > La tarjeta «Cuenta» muestra Debe, A favor o Saldo; cada mensualidad con su estado, lo que falta y los días de atraso, y la lista de pagos con cómo pagó y quién recibió. «Registrar pago» abre la ventana del boceto: monto sugerido con puntos de miles (a la API va solo el número), «Recibido por» con las personas activas y la última recordada en el navegador, canal solo en transferencia y fecha de hoy hacia atrás hasta el 1 ene 2025. `app-modal` gana `descripcion` y `movimiento` (A7: entra en 200 ms y sale en 150 ms; las otras ventanas siguen sin movimiento) y el aviso «Pago registrado» es `app-aviso-breve` en `shared/ui` (A8: 4 s y sale en 200 ms). Solo los textos aprobados. `lint`: 0 errores y los mismos 7 avisos; `build`: 483,65 kB iniciales (+15,25 kB sobre el paso 1).
- [x] 5. Recorrido local y `V8` en PostgreSQL
  > Con `scripts/entorno-prueba.sh` (PostgreSQL 18) y clientes ficticios con dos motos, a 360 px y en escritorio, en oscuro y claro, con `ADMIN` y con `OPERATOR`: monto sugerido 200.000; el `400` («Escriba el monto.», «La fecha no puede ser antes del 1 ene 2025.», «Elija quién recibió el dinero.») y el `409` («La fecha no puede ser después de hoy.») bajo su campo; transferencia por Nequi con nota; parcial («Faltan $20.000 · 93 días de atraso»); con lo que sobra («A favor $50.000»); 3 toques desde la lista con lo sugerido y la persona recordada; sin persona activa, el aviso y «Guardar pago» apagado. A7: 200 ms de entrada (desde abajo a 360 px, fundido en escritorio) y 150 ms de salida; A8: el aviso estuvo de 4.185 a 4.196 ms. `V8` en un PostgreSQL 18 desechable: el jar de `develop` (`d84c986`) deja la base en V7 y arranca, el de la rama aplica V8 y el de `develop` arranca otra vez sobre V8 (Flyway solo avisa que la base es más nueva); `app` tiene `INSERT` y `UPDATE` en `PAGO` y su `DELETE` da «permission denied».
  > OJO: en algunas corridas Chrome sin ventana canceló una petición recién enviada (`net::ERR_ABORTED`, `canceled: true`) y la pantalla mostró «Error de conexión con el servidor.»; pasó también en la lista de clientes, que esta pieza no toca. Al repetir, pasó. Causa sin hallar.
- [x] 6. CA1 a CA12 y documentos
  > `API.md` con `POST /api/clientes/{id}/pagos`, la cuenta con estado, falta, días y pagos, y `pagos:VER` y `pagos:CREAR` del `OPERATOR`; `DICCIONARIO_DATOS.md` con `PAGO` y sus tres relaciones; `EXPLICACION_SISTEMA.md` v0.12 en 897 palabras con D40. La spec, en 867. La búsqueda de RNF-28 (D47) sobre lo que cambió en `backend/` y `frontend/` solo encuentra «TODO» dentro de `METODO` y la clase `AuthorityUtils` de Spring; datos: solo ficticios (Marta, Rosa, Hermanos Ruiz, `ABC12D`).
- [x] Respuesta a la validación (sirve con reservas)
  > CA1: las tres viñetas de 4.3 citan su regla y la spec pasa a v0.3 (876 palabras). De lo que el criterio no cubría: el aviso se muestra con `mostrar()` y vuelve a contar los 4 s si llega un segundo pago antes de irse (en pantalla, dos pagos seguidos: el aviso siguió 4.066 ms tras cerrarse la segunda ventana); la fecha máxima de la ventana se calcula al abrirla; el comentario del modal ya no habla del historial. `lint`: 0 errores y 7 avisos; `build`: 483,47 kB.
