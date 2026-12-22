# Plan de Cargos y saldo (I4, BSM-28)

**Estado:** v0.3 · 2026-12-21 · plan de [`04-cargos-y-saldo.md`](./04-cargos-y-saldo.md) v0.3; el dueño aprobó el boceto con sus cambios de texto (CA4) y las tres aprobaciones de abajo (CA5); los siete pasos hechos, falta la validación en sesión nueva.
**Depende de:** [`04-cargos-y-saldo.md`](./04-cargos-y-saldo.md) v0.3, [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.48 (RF-03 a RF-08, RN-02, RN-06, RN-09, RN-10, RN-14, RN-17, RNF-13 a RNF-19, RNF-23 a RNF-28, CD-05, CD-09, CD-11, CD-12, CD-18, CD-22, CD-25 a CD-33, D12, D39, D54, D56, D57, D58) y [`00-cd-heroku.md`](./00-cd-heroku.md), 4.4.

Un paso por vez, con `ejecuta-plan`. Cada paso termina con `./mvnw -B clean verify`, `npm run lint` y `npm run build` en verde (el frontend, desde el paso 5), su casilla marcada aquí y lo aprendido en `docs/decisiones.md`, BSM-28. Cada paso deja su commit, a nombre del dueño y sin firma; el `git push` y el PR los hace el dueño. Tras el «apruebo», la sesión sigue sin parar, salvo desviación, duda de negocio o comprobación que falle.

## Boceto (CA4)

Está en [`docs/mockups/BSM-28/`](../mockups/BSM-28/) (datos ficticios, capturas en `capturas/`): la tarjeta «Cuenta» del detalle del cliente (con cargos, sin cargos, sin la fecha de inicio como `ADMIN` y como `OPERATOR`, y con textos largos) y el campo «Usar la app desde el» en Configuración (vacío, guardado y con `400`), a 360 px y en escritorio, en tema oscuro y claro. Sin desborde a 360 px en ninguna captura. El dueño lo aprobó el 2026-12-21 con cambios de texto, ya aplicados y recapturados.

Textos aprobados, los únicos que escribe el paso 5; un texto que falte se pregunta antes de escribirlo:

- Configuración: tarjeta «Inicio en la app»; campo «Usar la app desde el»; ayuda «Lo anterior a esta fecha queda en el cuaderno.»; botón «Guardar fecha»; sin fecha, «Sin esta fecha la app no anota mensualidades.»; con fecha anterior a 2025, «La fecha no puede ser antes del 1 ene 2025.»; al guardar, «Fecha guardada.».
- Tarjeta «Cuenta» sin fecha: «Falta la fecha de inicio en la app. Sin ella no se anotan mensualidades.» y, según el rol, el enlace «Ponerla en Configuración» (`ADMIN`) o «Pídale al administrador que la ponga.» (`OPERATOR`).
- El subtítulo «Datos de contacto para la página pública.» va dentro de la primera tarjeta de Configuración: la fecha no es pública (CS-11).

## Aprobaciones que pide este plan (CA5)

**1. `V6__cargos.sql`.** Es el bloque de 4.1 de la spec, tal cual: una tabla `CARGO` y una columna `CUENTA_DESDE` con nulo en `NEGOCIO`. El jar anterior arranca y trabaja: no cambia nada que lea (`Negocio` no mapea la columna nueva y `validate` solo exige lo que la entidad nombra). `db/roles.sql` no cambia: los privilegios por omisión ya dan `SELECT`, `INSERT` y `UPDATE` a `app` sobre toda tabla nueva y `app` no borra (D43(1)). Decisiones de la IA en esa migración, ya anotadas en `decisiones.md`: `VALOR` como `numeric(9, 0)` igual que en `V4`, la anulación y su motivo desde el principio, y `TIPO` con `DIA` en el `CHECK` aunque I4 no lo escriba.

**2. `CARGOS` en `Modulo` y la fila del `OPERATOR` en `Permisos`.** `Modulo.CARGOS` es el único valor nuevo; el `OPERATOR` recibe `VER` y nada más (D58(9)). `SecurityConfig` no cambia: leí RNF-13 a RNF-19 y las rutas nuevas caen en `anyRequest().authenticated()` con `@PreAuthorize`; no hay cookies, CORS ni cabeceras que tocar. `PermisosTest` y la prueba de `401` de todas las rutas suman el módulo y las rutas.

**3. El `409` nuevo del cambio de plan (D58(15)).** `POST /api/motos/{id}/planes` con `MENSUAL` cuando el plan sin anular que rige en la fecha del cambio ya es `MENSUAL` responde `409` «La moto ya es mensual» con el campo `tipo`. Cambia un comportamiento de BSM-20 (hoy se acepta y mueve el día de pago). De por días a por días sigue aceptándose: no cobra nada y el dueño solo nombró el caso mensual.

Ninguna dependencia nueva, ningún borrado y nada en `.github/workflows/`.

## Supuestos que este plan da por ciertos

- El paquete es `com.example.parking_management.cuenta` con `dominio`, `casosdeuso` y `adaptadores`, como dejó BSM-21 (RNF-23). Los módulos de CRUD no se mueven. El dominio pide planes, cargos y la fecha de inicio por una interfaz suya, como `RepositorioDePrecios`, y los precios por esa misma interfaz.
- «Hoy» sale del `Clock` de `America/Bogota` (RN-14); el dominio lo recibe y las pruebas lo fijan con `RelojAdelantable`, nunca con la fecha del equipo.
- Las pruebas corren Flyway sobre H2 en modo PostgreSQL con `ddl-auto=validate`; CA10 corre sobre PostgreSQL 18 desechable con `scripts/entorno-prueba.sh` y sus claves ficticias.
- La fecha mínima de 2025 es la de D55: «Usar la app desde el» reutiliza `@NoAntesDelCuaderno`, sin otra copia (D57(3)).
- La guarda de corrección compara fechas, no guarda el precio en el cargo: «con cargos» es un cargo sin anular de esa moto, o de la mensualidad, con fecha dentro de la vigencia del plan o del precio que se corrige. Cubre planes y la mensualidad; el día de cliente y el precio propio llegan en I7.
- Datos ficticios: alias como `Hermanos Ruiz`, placas como `ABC12D`, valores de los casos dorados.
- Si un paso encuentra que hace falta algo fuera de estas aprobaciones, el paso se detiene y se pregunta.

## Línea base

Se mide en el paso 1; no se estima. La última conocida es la del cierre de BSM-25: `clean verify` con 127 pruebas, 0 fallos y 0 `[WARNING]`; después se sumó `TablasViejasTest` (BSM-22).

## Pasos

| # | Paso | Qué produce | Qué se mira al terminarlo |
|---|------|-------------|---------------------------|
| 1 | Medir el punto de partida sin cambiar nada y escribir el dominio de cargos: ciclos con tope a fin de mes, cargos, generación (plan, baja, fecha de inicio, precio del día) y saldo, con la interfaz del dominio | `cuenta/dominio/*` y pruebas sin Spring con reloj fijo | Los tres comandos con sus cifras antes y después. Pruebas: CD-05, CD-09, CD-11, CD-12 (23:30 en Bogotá no genera el ciclo del día siguiente), CD-18 sin pago, CD-22 (dormido, y dos veces no duplica), CD-25 a CD-30; sin precio ese día no hay cargo y aparece al ponerlo. ArchUnit sigue en verde |
| 2 | Crear la tabla y sus entidades: `V6__cargos.sql` aprobada, `CargoJpa`, la columna en `Negocio` y el adaptador que implementa la interfaz del dominio, sin endpoints | Datos según 4.1 | Flyway sobre H2 con `validate` en verde; prueba de tabla: guarda un cargo, rechaza el repetido (moto, tipo y fecha) también si el primero está anulado, un tipo fuera de la lista, un valor de 0 o de 1.000.001, una anulación a medias y una moto que no existe |
| 3 | Abrir la API: `Modulo.CARGOS` y la fila del `OPERATOR`; el caso de uso que genera y lee la cuenta; `GET /api/clientes/{id}/cuenta` y `GET` y `PUT /api/negocio/cuenta-desde` | Las rutas de 4.3 | MockMvc (CA7, CA8): `ADMIN` y `OPERATOR` leen la cuenta con CD-28, CD-29 y CD-30 sobre datos reales de la base; el `OPERATOR` recibe `403` al poner la fecha; `401` sin token en las tres rutas; `400` con el campo si la fecha es anterior a 2025 o falta; dos peticiones a la vez no duplican ni fallan (CA7). `PermisosTest` y la barrida de `401` con el módulo y las rutas nuevas |
| 4 | Poner las dos guardas en los servicios que ya existen: corregir un plan o un precio de la mensualidad con cargos da `409`, y cambiar de mensual a mensual da `409` con el campo `tipo` | Cambios en `MotoService` y `CambiosDePrecios` | MockMvc (CA9): CD-31 (plan y precio, con el cargo del 9-nov) da `409`; sin cargos corrige como hoy; un precio programado y un plan futuro sin cargos se anulan y corrigen como antes; CD-33 da `409` con `tipo`, el plan y los cargos quedan igual; de por días a por días se acepta. Las pruebas de BSM-20 y BSM-21 siguen en verde |
| 5 | Construir la tarjeta «Cuenta» del detalle del cliente y el campo «Usar la app desde el» de Configuración, según el boceto aprobado | `cliente-detalle.component.ts`, `configuracion.component.ts` y el servicio de la API | `lint` y `build` en verde, el tamaño del `build` contra el del paso 1; el aviso sin fecha cambia según el rol; el `400` sale junto a su casilla; sin cifras de dinero escritas en el código |
| 6 | Recorrer en local contra PostgreSQL con un `ADMIN` y un `OPERATOR` ficticios y comprobar `V6` | Capturas a 360 px y en escritorio, y el registro de CA10 | CD-28 a CD-30 vistos en pantalla con fechas movidas; un `400` y un `409` junto a su campo, sin desborde; `V6` corre sobre `V5` en PostgreSQL 18, el jar de `develop` arranca contra esa base (Flyway avisa que el esquema es más nuevo y sigue) y `app` no puede borrar en `CARGO` |
| 7 | Comprobar CA1 a CA13: `API.md` (tres rutas y el `409` nuevo), `DICCIONARIO_DATOS.md` (`CARGO` y la columna), `EXPLICACION_SISTEMA.md` (la cuenta, en 900 palabras), la búsqueda de RNF-28 sobre `backend/` y `frontend/` (D47) y la de datos reales sobre el diff; el texto del PR y el texto para validar | Documentos al día y el informe de CA | Cada criterio con su valor obtenido; la spec en 900 palabras o menos con el comando de D40; `git status` limpio |

## El paso más riesgoso

El paso 3, en la generación dentro de un `GET`: dos aperturas a la vez intentan insertar el mismo cargo, la base rechaza el segundo y, en PostgreSQL, esa transacción queda abortada y no se puede seguir leyendo en ella. Hay que repetir la lectura en una transacción nueva y devolver lo que ya guardó la otra petición, sin duplicar y sin responder `500`. Se cubre con una prueba que fuerza el choque (el repositorio de prueba inserta el cargo entre la comprobación y el guardado) y comprueba que la respuesta trae un solo cargo y el saldo correcto. Si la prueba no se puede escribir sin trucos, el paso se detiene y se vuelve a la spec (4.2) antes de seguir.

## Dónde se puede caer

| Paso | Qué puede salir mal | Cómo se nota |
|------|---------------------|--------------|
| 1 | El dominio importa algo de Spring o JPA «por comodidad», o toma la fecha del equipo | ArchUnit en rojo; una prueba cambia de resultado según la hora a la que corre |
| 1 | El tope de fin de mes se desliza (31 → 28 → 28) en lugar de volver al día de pago | CD-11, CD-25 o CD-26 fallan en el tercer ciclo |
| 2 | H2 y PostgreSQL leen distinto el `CHECK` de la anulación con dos condiciones | `validate` o la migración falla en H2, o en el paso 6 sobre PostgreSQL |
| 3 | La generación solo mira los cargos sin anular y regenera uno anulado | La prueba de CD-32 (pendiente hasta BSM-31) o una de la llave en el paso 2 falla |
| 3 | `cuentaDesde` entra en la respuesta pública del negocio | CS-11 en rojo |
| 4 | La guarda se evalúa después de anular el plan y deja la moto sin plan | La prueba de CD-31 deja el plan anulado tras el `409` |
| 4 | El `409` de mensual a mensual compara con el plan de hoy y no con el de la fecha del cambio | Un cambio programado detrás de otro pasa cuando no debía |
| 5 | El `OPERATOR` ve el enlace a Configuración en el aviso | La captura como `OPERATOR` lo muestra |
| 6 | El jar anterior no arranca porque `V6` tocó algo suyo | El arranque falla contra la base con `V6` |

## Qué se entrega al final

- La rama `feat/BSM_28_CARGOS_Y_SALDO` con un commit por paso, sin pushear.
- Un informe de CA1 a CA13 con el valor obtenido de cada uno.
- El texto del PR y el texto para validar el resultado en una sesión nueva.
- Lo que la IA decidió sin preguntar, dicho al final.

## Avance

- [x] 1. Medir el punto de partida y escribir el dominio de cargos
  > Antes: backend 129 pruebas, jar de 65.448.098 bytes; frontend `lint` 0 errores y 7 avisos, `build` de 455,52 kB iniciales (main 379,55 kB). Después: 143 pruebas (+14, todas del dominio, sin Spring), jar de 65.457.893 bytes, ArchUnit en verde; el frontend no cambió.
  > Dominio nuevo en `cuenta/dominio`: `GeneradorDeCargos` (ciclos con tope a fin de mes y cargos faltantes), `Saldo`, `Cargo`, `CargoNuevo`, `PlanDeMoto`, `MotoACobrar` y `TipoDeCargo`. Cubre CD-05, 09, 11, 12, 22, 25 a 30, sin precio y plan que cobra hasta el siguiente. CD-18 sin pago se prueba con CD-28 (ciclo desde el primer cargo); el pago llega en BSM-30.
  > Desviación pequeña: la interfaz del dominio que pide planes y cargos (`RepositorioDeCargos`) se escribe en el paso 2, junto al adaptador que la implementa; en el paso 1 nada la usaría.
- [x] 2. Crear la tabla y sus entidades
  > 143 pruebas antes, 151 después (+8 de `CargosTablaTest`): guarda y lee un cargo; rechaza el repetido aunque el primero esté anulado, un tipo fuera de la lista, valor 0 y 1.000.001, la anulación a medias (tres casos) y una moto inexistente; el adaptador trae anulados, deja fuera a otros clientes, arma la moto con sus planes sin anular y la primera baja, y lee la fecha de inicio del negocio. Jar de 65.465.304 bytes. `V6__cargos.sql` es el bloque aprobado de 4.1, sin cambios.
  > Nuevo: `RepositorioDeCargos` (dominio), `CargoJpa`, `CargoJpaRepository`, `RepositorioDeCargosJpa`, `Negocio.cuentaDesde` y `MotoRepository.findByClienteId`. Sin endpoints.
- [x] 3. Abrir la API
  > 151 pruebas antes, 164 después (+13: `LibroDeCuentaTest` 4, `CuentaApiTest` 9); `PermisosTest` y la barrida de `401` suman `CARGOS` y las tres rutas; jar de 65.478.574 bytes. CD-28, CD-29 y CD-30 pasan sobre la base por la API; cuatro aperturas a la vez dan `200` y tres cargos (en H2 chocaron y se releyó). El `OPERATOR` lee la cuenta y recibe `403` en `/api/negocio/cuenta-desde`.
  > Nuevo: `Modulo.CARGOS` y su fila `VER` del `OPERATOR`, `LibroDeCuenta` (caso de uso), `CuentaController` y tres DTO en `cuenta/adaptadores/`, `CargoRepetidoException`. `guardar` recibe la lista y es todo o nada: así el choque en PostgreSQL no deja la transacción a medias. `MotoACobrar` trae placa y descripción para la pantalla.
  > Pendiente para el paso 6: el choque real en PostgreSQL (aquí solo se probó en H2).
- [x] 4. Poner las dos guardas
  > 164 pruebas antes, 167 después (+3 en `CuentaApiTest`, más `LibroDeCuentaTest` ajustado a la interfaz); las de BSM-20 y BSM-21 siguen en verde sin tocarlas. CD-31: con el cargo del 9-nov, corregir el plan y corregir la mensualidad dan `409` y nada cambia; un plan futuro y un precio programado, sin cargos, se corrigen y se anulan como antes. CD-33: mensual a mensual da `409` con `campos.tipo`; por días a por días, por días a mensual y un mensual programado detrás de por días se aceptan; un mensual que cae sobre el mensual vigente da `409`. Jar de 65.480.544 bytes.
  > Textos de los dos `409` de corrección, preguntados al dueño: «Ya tiene mensualidades anotadas: el plan no se corrige.» y «Ya hay mensualidades anotadas con este precio: no se corrige. Ponga un precio nuevo.». `RepositorioDeCargos` suma dos preguntas de «hay cargos sin anular» y `SeriePrecios.siguienteDesde` da el fin de la vigencia de un precio.
- [x] 5. Construir las pantallas
  > `lint` 0 errores y los mismos 7 avisos de antes, ninguno en archivos tocados; `build` de 460,88 kB iniciales contra 455,52 kB (+5,36 kB, main 384,51 kB contra 379,55 kB). Sin cifras de dinero escritas en el código: el saldo y los valores salen de la API.
  > Tarjeta «Cuenta» en `cliente-detalle.component.ts` (saldo como «Debe» o «Saldo», aviso sin fecha según el rol, «Todavía no hay cargos.», lista del más nuevo al más viejo), tarjeta «Inicio en la app» en `configuracion.component.ts` con sus textos aprobados, y tres métodos en `api.service.ts`. El `409` «La moto ya es mensual» llega con el campo `tipo` y la pantalla de cambiar plan lo muestra bajo el tipo; el `409` de corrección sin campo sale arriba. Los textos de pantalla son los del boceto aprobado; «Fecha guardada.» y «Debe»/«Saldo»/«Todavía no hay cargos.» vienen del boceto y no de la lista de cambios del dueño. Falta verlo en pantalla (paso 6).
- [x] 6. Recorrer en local y comprobar `V6`
  > PostgreSQL 18 desechable. `V6` sobre `V5`: el jar de `develop` (65.448.098 bytes) arranca sobre la base vacía y deja 1 a 5; el jar nuevo arranca sobre eso y suma la 6. Con la base en 6, el jar de `develop` vuelve a arrancar (Flyway avisa «Schema "parqueadero" has a version (6) that is newer than the latest available migration (5)» y sigue) y responde el negocio y las tarifas. `app` recibe «permission denied» al borrar en `CARGO` y puede insertar y actualizar.
  > Datos ficticios con el reloj real (hoy 21-dic-2026): sin la fecha, la cuenta viene con saldo $0 y cero cargos (CD-29); con la fecha en el 1-oct, una moto del día 9 desde el 9-ene da cargos del 9-oct, 9-nov y 9-dic y saldo $75.000 (CD-28 con las fechas movidas); un cliente de baja hoy con plan del día 21 da 21-oct, 21-nov y 21-dic, el del día de la baja incluido (CD-30); ocho aperturas a la vez de una cuenta con seis cargos pendientes dieron ocho `200` y seis cargos en la base, con 23505 en el registro (el choque ocurre y se relee) y ningún `500`. `400` con el mensaje aprobado, `403` al `OPERATOR` y los tres `409` (mensual a mensual con `campos.tipo`, corregir plan y corregir mensualidad) con sus textos.
  > Capturas a 360 px y en escritorio, oscuro y claro, como `ADMIN` y `OPERATOR`, sin desborde y iguales al boceto: sin fecha, con seis cargos y la tarjeta de Configuración. No se capturó el `400` ni el `409` dentro de la pantalla: `scripts/capturas.mjs` solo abre rutas y no escribo guiones nuevos; los textos y su lugar bajo la casilla salen de la plantilla y se comprueban por la API.
- [x] 7. Comprobar CA1 a CA13
  > CA1 y CA2: cada viñeta de la spec cita su requisito o decisión; la búsqueda de placas, teléfonos y direcciones sobre el diff solo encuentra datos ficticios (`ABC12D`, `3005550123`, «Calle de ejemplo 1»). CA3: la spec mide 899 palabras con el comando de D40. CA4 y CA5: aprobados por el dueño el 2026-12-21. CA6: 14 pruebas del dominio sin Spring (CD-05, 09, 11, 12, 22, 25 a 30). CA7: ArchUnit en verde, la base rechaza el repetido (también anulado) y cuatro y ocho aperturas a la vez no duplican en H2 y en PostgreSQL. CA8: `CuentaApiTest` (`ADMIN` y `OPERATOR` leen, `403` al poner la fecha, `401`, `400` con el campo, `404`). CA9: CD-31 y CD-33 por MockMvc y sobre PostgreSQL. CA10: paso 6. CA11: sin hallazgos de RNF-28 (D47) en `backend/` ni `frontend/` (los aciertos de «todo» en comentarios en español no son marcas). CA12: `clean verify` con 167 pruebas en verde, `lint` con 0 errores y los 7 avisos de la línea base, `build` de 460,88 kB; capturas a 360 px y en escritorio. El `400` y el `409` están probados por API y contra PostgreSQL, pero no capturados dentro de la pantalla (paso 6). CA13: `API.md` (tres rutas, el `409` nuevo y las dos guardas), `DICCIONARIO_DATOS.md` (`CARGO` y la columna) y `EXPLICACION_SISTEMA.md` (v0.9, 898 palabras con el comando de D40).
  > Sin probar todavía: CD-32 (un cargo anulado no se regenera) y la corrección con el cargo ya anulado, porque anular llega en BSM-31; CD-18 con pago llega en BSM-30.
