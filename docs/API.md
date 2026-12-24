# Referencia de la API REST

Base URL (local): `http://localhost:8080`

Todas las rutas, salvo el login y las de `/api/public/` con `GET`, requieren la cabecera:

```
Authorization: Bearer <jwt>
```

Formato de cuerpo y respuestas: `application/json`.

## Acceso

- **Token:** lo da el login y vence a las `JWT_VENCIMIENTO_HORAS` (12 por omisión, D48(2)). Un token vencido, mal firmado o de un usuario desactivado responde `401`.
- **Permisos:** cada ruta pide un permiso `módulo:acción` (columna «Permiso»). `ADMIN` los tiene todos; `OPERATOR` tiene `clientes:VER`, `clientes:CREAR`, `clientes:ACTUALIZAR`, `motos:VER`, `motos:CREAR`, `motos:ACTUALIZAR`, `tarifas:VER`, `planes:VER`, `cargos:VER`, `receptores:VER`, `metodos_pago:VER`, `pagos:VER` y `pagos:CREAR` (D48(1), D53(2), D58(9)). Sin el permiso, `403`.
- **CORS:** solo los orígenes de `CORS_ORIGENES`, sin cookies. Las vistas previas de Vercel no están en la lista (D48(3)).

## Errores

| Código | Cuándo | Cuerpo |
| ------ | ------ | ------ |
| 400 | Un dato no pasa la validación o el cuerpo no se puede leer | `{ "message": "Datos inválidos", "campos": { "<campo>": "<motivo>" } }` |
| 401 | Sin token, token no válido o credenciales incorrectas | `{ "message": "Credenciales inválidas" }` en el login; vacío en las demás rutas |
| 403 | El usuario no tiene el permiso de la ruta | El error estándar de Spring (`status`, `error`, `path`), sin traza |
| 404 | El cliente, la moto o el plan del id no existe | `{ "message": "No existe ese cliente." }` |
| 409 | El dato choca con uno que ya existe (correo, identificación o placa repetidos) o con el estado del registro | `{ "message": "<motivo>" }`; si es de una casilla, además `"campos": { "<campo>": "<motivo>" }` |
| 429 | Desde el sexto login fallido de una IP en un minuto (RNF-13) | `{ "message": "Demasiados intentos. Espere N segundos." }` y la cabecera `Retry-After` con los segundos |

## Autenticación

| Método | Endpoint | Permiso | Descripción |
| ------ | -------- | ------- | ----------- |
| POST | `/api/auth/login` | ninguno | Inicia sesión con `{ email, password }`. Devuelve token y datos del usuario. Cuenta para el límite de intentos. |
| POST | `/api/auth/register` | `usuarios:CREAR` | Registra un usuario con el rol pedido, `ADMIN` u `OPERATOR` (D44(7)). Clave de 8 a 72 caracteres. |

## Usuarios

| Método | Endpoint | Permiso | Descripción |
| ------ | -------- | ------- | ----------- |
| GET | `/api/users` | `usuarios:VER` | Lista todos los usuarios. |
| GET | `/api/users/me` | sesión | Datos del usuario autenticado. |
| GET | `/api/users/{idCard}` | `usuarios:VER` | Obtiene un usuario por documento. |
| GET | `/api/users/active` | `usuarios:VER` | Lista usuarios activos. |
| GET | `/api/users/role/{role}` | `usuarios:VER` | Lista usuarios por rol (`ADMIN`, `OPERATOR`). |
| PUT | `/api/users/{idCard}` | `usuarios:ACTUALIZAR`, o el propio usuario | Actualiza un usuario. Quien edita su propio perfil sin el permiso no cambia su rol ni su estado. |
| PATCH | `/api/users/{idCard}/activate` | `usuarios:ACTUALIZAR` | Activa un usuario. |
| PATCH | `/api/users/{idCard}/deactivate` | `usuarios:ELIMINAR` | Desactiva un usuario. |

## Clientes, motos y planes

| Método | Endpoint | Permiso | Descripción |
| ------ | -------- | ------- | ----------- |
| GET | `/api/clientes` | `clientes:VER` | Todos los clientes, activos y de baja, por alias, con sus motos. |
| GET | `/api/clientes/{id}` | `clientes:VER` | Un cliente con sus motos. |
| POST | `/api/clientes` | `clientes:CREAR` y `motos:CREAR`; con `pagoInicial`, también `pagos:CREAR` | Alta: `{ alias, telefono, nota, motos: [{ placa, descripcion, plan: { tipo, desde } }], pagoInicial? }`. Una o más motos. Responde `201`. |
| PUT | `/api/clientes/{id}` | `clientes:ACTUALIZAR` | Cambia `alias`, `telefono` y `nota`. |
| POST | `/api/clientes/{id}/baja` | `clientes:ELIMINAR` | Da de baja al cliente desde hoy. No se borra nada. |
| POST | `/api/clientes/{id}/motos` | `motos:CREAR` | Agrega una moto con su plan inicial. Responde `201`. |
| PUT | `/api/motos/{id}` | `motos:ACTUALIZAR` | Cambia `placa` y `descripcion`. |
| POST | `/api/motos/{id}/baja` | `motos:ELIMINAR` | Da de baja la moto desde hoy. |
| POST | `/api/motos/{id}/planes` | `planes:ACTUALIZAR` | Cambia el plan: `{ tipo, desde }`, con `desde` de hoy en adelante. |
| POST | `/api/motos/{id}/planes/{idPlan}/anulacion` | `planes:ELIMINAR` | Anula un cambio que todavía no rige. |
| POST | `/api/motos/{id}/planes/{idPlan}/correccion` | `planes:ACTUALIZAR` y `planes:ELIMINAR` | Corrige un plan mal anotado: `{ tipo, desde }`, con fecha desde el 1 de enero de 2025. Anula la fila y crea otra. |

- **Cliente:** `alias` obligatorio, hasta 80 caracteres; `telefono`, 10 dígitos que empiezan por 3, opcional; `nota`, hasta 500.
- **Moto:** `placa` opcional, 5 o 6 letras y números; se guarda sin espacios y en mayúsculas y no se repite entre motos activas de clientes activos. `descripcion`, hasta 80.
- **Plan:** `tipo` es `MENSUAL` o `POR_DIAS`. El primer plan, también al corregirlo, acepta cualquier fecha desde el 1 de enero de 2025 (D55); antes, `400`. En una moto de baja, o de un cliente de baja, cambiar, corregir o anular un plan responde `409`. Cambiar a `MENSUAL` una moto que ya es mensual en la fecha del cambio responde `409` «La moto ya es mensual» con el campo `tipo`; el día de pago se mueve corrigiendo el plan (D58(15)). Corregir un plan con cargos sin anular en su vigencia responde `409` (D58(1)).
- **Respuesta de una moto:** `{ id, placa, descripcion, fechaBaja, planVigente, planesAnteriores, cambiosProgramados }`; cada plan es `{ id, tipo, desde }`. `planesAnteriores` va del más antiguo al más reciente. Los anulados no salen. `planVigente` es `null` mientras el primer plan empieza en el futuro (D56): ese plan sale en `cambiosProgramados`. «Hoy» es el de Bogotá.

## Precios y tarifas

Precios de los cinco conceptos y precio propio de una moto (RF-16, RF-17). Todo cambio responde con la historia ya calculada. «Hoy» es el de Bogotá.

| Método | Endpoint | Permiso | Descripción |
| ------ | -------- | ------- | ----------- |
| GET | `/api/precios` | `tarifas:VER` | Los cinco conceptos, en orden, cada uno con `vigente`, `programados` y `anteriores`. |
| POST | `/api/precios` | `tarifas:CREAR` | Pone un precio: `{ concepto, valor, desde }`. |
| POST | `/api/precios/{id}/anulacion` | `tarifas:ELIMINAR` | Anula un precio que todavía no rige. |
| POST | `/api/precios/{id}/correccion` | `tarifas:ACTUALIZAR` y `tarifas:ELIMINAR` | Corrige el valor de un precio que rige o pasó: `{ valor }`. Anula la fila y crea otra con la misma fecha. |
| GET | `/api/motos/{id}/precios` | `planes:VER` | Precio propio de la moto: `vigente`, `programados` y `anteriores`. |
| POST | `/api/motos/{id}/precios` | `planes:CREAR` | Pone un precio propio: `{ valor, desde }`. Sin `valor`, la moto vuelve a la tarifa estándar desde `desde`. |
| POST | `/api/motos/{id}/precios/{idPrecio}/anulacion` | `planes:ELIMINAR` | Anula un cambio que todavía no rige. |
| POST | `/api/motos/{id}/precios/{idPrecio}/correccion` | `planes:ACTUALIZAR` y `planes:ELIMINAR` | Corrige el valor: `{ valor }`. |
| GET | `/api/public/tarifas` | ninguno | `[{ concepto, valor }]` con el precio de hoy, solo de los conceptos que ya tienen uno y nunca un precio propio (RF-35, CS-09). Sin token. `Cache-Control: max-age=60, public`. |

- **Conceptos:** `MENSUALIDAD`, `DIA_CLIENTE`, `VISITA_NOCHE`, `VISITA_DIA` y `VISITA_24H`.
- **Valor:** entero de $1 a $1.000.000; si no, `400` con el campo `valor` (D57(5)). `desde` no puede ser anterior al 1 de enero de 2025; si no, `400` con el campo `desde` (D55).
- **Fecha:** el primer precio de un concepto o de una moto admite cualquier fecha desde 2025. Los siguientes, de hoy en adelante; si no, `409` con el campo `desde`, igual que si ya hay un precio sin anular en esa fecha. Un precio anulado libera su fecha.
- **Cambio programado:** con uno sin anular, otro precio nuevo responde `409` con el campo `desde`: se anula y se pone el nuevo (D57(6)).
- **Anular y corregir:** solo se anula un precio que no rige todavía; uno que rige o ya pasó se corrige, y la fila nueva conserva su fecha (D57(2)). Lo contrario responde `409`, y también corregir una mensualidad con cargos sin anular en su vigencia (D58(1)). Un precio de otra moto o inexistente responde `404`.
- **Baja:** con la moto o su cliente de baja, poner, anular y corregir su precio propio responde `409` (D54(2)).
- **Respuesta:** `/api/precios` trae `{ concepto, vigente, programados, anteriores }` por concepto; la del precio propio, lo mismo sin `concepto`. Cada precio es `{ id, valor, desde }`; `vigente` es `null` si no hay y, en el propio, de `valor` nulo si la moto volvió a la estándar. `anteriores` va del más reciente al más antiguo. Los anulados no salen.

## Negocio

| Método | Endpoint | Permiso | Descripción |
| ------ | -------- | ------- | ----------- |
| GET | `/api/public/negocio` | ninguno | Devuelve `{ nombre, whatsapp, direccion }` para la página pública (RF-37, CS-11). Sin token; un token vencido no cambia la respuesta. Los dos últimos pueden venir en `null`. |
| PUT | `/api/negocio` | `configuracion:ACTUALIZAR` | Cambia los tres datos y devuelve lo guardado. `nombre` obligatorio, hasta 80 caracteres; `whatsapp`, 10 dígitos que empiezan por 3, sin el 57; `direccion`, hasta 160. Un texto vacío se guarda como `null`. Solo el `ADMIN` (D50(5)). |
| GET | `/api/negocio/cuenta-desde` | `cargos:VER` | Devuelve `{ cuentaDesde }`, la fecha desde la que la app anota mensualidades, o `null` si el `ADMIN` no la ha puesto (D58(8), D58(16), D64(4)). No sale en `/api/public/negocio` (CS-11). |
| PUT | `/api/negocio/cuenta-desde` | `configuracion:ACTUALIZAR` | Pone la fecha: `{ cuentaDesde }`, obligatoria y no anterior al 1 de enero de 2025; si no, `400` con el campo `cuentaDesde` (D55). Mover la fecha no borra los cargos ya generados (RN-10). |
| GET | `/api/negocio/umbral-atraso` | `configuracion:VER` | Devuelve `{ umbral }`, los días después del día de pago en que el cuaderno dice `POR_COBRAR` antes de `ATRASADO`; la base trae 5 (RF-38, D62(5)). |
| PUT | `/api/negocio/umbral-atraso` | `configuracion:ACTUALIZAR` | Cambia `{ umbral }`, entero de 1 a 30; si falta o se sale, `400` con `campos.umbral` «Escriba un número de días de 1 a 30.». Solo cambia la etiqueta: no cobra nada (D63(7)). |

Sobre `/api/public/negocio` y `/api/public/tarifas`, `POST`, `PUT` y `DELETE` piden sesión y responden `401` sin token.

## Rutas técnicas

- `GET /actuator/health`: pública; con el perfil `prod`, sin detalles.
- Swagger (`/swagger-ui.html`) y OpenAPI (`/v3/api-docs`): solo fuera de producción. Con el perfil `prod` responden `404` (RNF-19).

> Los endpoints que usa el frontend están en `frontend/src/app/core/services/api.service.ts`. Si se agrega uno, se actualizan ese archivo y esta referencia a la vez.

## Cuenta del cliente

Cargos, pagos y saldo de un cliente (RF-05, RF-06, RN-06, RN-07). Pedir la cuenta genera antes los cargos mensuales que se omitieron hasta hoy, sin duplicar aunque dos peticiones lleguen a la vez (CD-22); «hoy» es el de Bogotá.

| Método | Endpoint | Permiso | Descripción |
| ------ | -------- | ------- | ----------- |
| GET | `/api/clientes/{id}/cuenta` | `cargos:VER` | `{ cuentaDesde, saldo, cargos, pagos, cargosAnulados, pagosAnulados }`. Cliente inexistente: `404`. |
| POST | `/api/clientes/{id}/pagos` | `pagos:CREAR` | Registra un pago y responde `201` con la cuenta ya al día. |
| POST | `/api/clientes/{id}/cargos/{idCargo}/anulacion` | `cargos:ELIMINAR` | Anula una mensualidad con `{ motivo }` y responde `200` con la cuenta ya al día. |
| POST | `/api/clientes/{id}/pagos/{idPago}/anulacion` | `pagos:ELIMINAR` | Anula un pago con `{ motivo }` y responde `200` con la cuenta ya al día. |

- **Respuesta:** `cuentaDesde` es `null` mientras no esté la fecha de inicio: sin ella no hay cargos (CD-29). `saldo` es cargos válidos − pagos válidos, en pesos enteros; negativo es lo que queda a favor. Cada cargo es `{ id, fecha, valor, idMoto, placa, descripcion, estado, falta, diasDeAtraso }`, del más nuevo al más viejo; `valor` es el de la mensualidad ese día (RN-09). La suma de los pagos cubre los cargos del más antiguo al más nuevo y, a igual fecha, primero el de la moto registrada antes (D58(2), D60(4)); `estado` es `PAGADO`, `PARCIAL` o `DEBE`, y los dos últimos traen lo que `falta` y los días desde la fecha del cargo hasta hoy (RN-11, RN-17). Cada pago es `{ id, fecha, monto, metodo, canal, recibio, nota, registradoPor, registradoEl }`, del más nuevo al más viejo; `canal` y `recibio` son los nombres de hoy (D59(3)). `registradoPor` es el nombre y apellido del usuario que lo registró, o su correo si ese usuario ya no está, y `registradoEl` la fecha y hora de Bogotá, como `2026-12-22T15:40:00` (RF-25, D61(2), D61(3)). `cargos`, `pagos` y `saldo` no cuentan lo anulado (RN-10), que sale en `cargosAnulados` y `pagosAnulados`, del más nuevo al más viejo: los mismos campos, sin `estado`, `falta` ni `diasDeAtraso` en los cargos, más `anuladoPor`, `anuladoEl` y `motivo`, con la misma regla del nombre y la hora.
- **Pago:** `{ monto, fecha, metodo, idCanal, idReceptor, nota }`. `monto` en pesos enteros de 1 a 1.000.000 (D60(5)); `fecha` no anterior al 1 de enero de 2025; `metodo` es `EFECTIVO` o `TRANSFERENCIA`; `idCanal` es opcional y solo en transferencia; `idReceptor` es obligatorio; `nota` hasta 200 caracteres. Si no, `400` con su campo (el canal en efectivo sale en `canalSoloConTransferencia`). Fecha futura, persona o canal desactivado: `409` con el campo `fecha`, `idReceptor` o `idCanal`. Persona o canal inexistente: `404`. Quien registró el pago es el usuario de la sesión (RF-27).
- **Primer pago:** `pagoInicial` en el alta es opcional y lleva el mismo objeto de pago. Cliente, motos, mensualidades y pago se guardan juntos; si el pago no pasa, no queda ninguno. Sus errores salen bajo `pagoInicial.<campo>`; con él la ruta pide `pagos:CREAR` (D58(3), D58(9), RNF-25).
- **Anulación:** `{ motivo }`, obligatorio y hasta 200 caracteres sin contar los espacios de los lados; si no, `400` con el campo `motivo`. Quien anula es el usuario de la sesión, con fecha y hora de Bogotá; nada se borra (RN-10). Mensualidad o pago inexistente, o de otro cliente: `404` («No existe esa mensualidad.», «No existe ese pago.»). Ya anulado, también si dos anulan a la vez: `409` «Ya está anulado.» (RNF-25). Se anula también en un cliente de baja (D61(5)). Lo pagado se reparte otra vez sobre lo que queda (D58(1)): anular un pago deja por pagar lo que cubría (CD-08); anular una mensualidad pasa lo pagado a la siguiente o lo deja a favor, y esa fecha no se vuelve a anotar (D61(1), CD-32). Sin mensualidades sin anular, el plan y el precio se pueden corregir (CD-31).
- **Permisos:** el `OPERATOR` tiene `cargos:VER`, `pagos:VER` y `pagos:CREAR`: registra pagos y no los anula: las dos rutas de anulación le responden `403` (D58(9)).

## Cuaderno digital y lo recaudado

La cuadrícula de todos los clientes por mes (RF-09, D62) y lo recaudado del mes por quien recibió el dinero (RF-27). Pedir el cuaderno genera antes lo omitido de todos los clientes, como la cuenta, sin duplicar aunque dos peticiones lleguen a la vez (CD-22), y con las mismas consultas para 3 que para 30 clientes (RNF-24).

| Método | Endpoint | Permiso | Descripción |
| ------ | -------- | ------- | ----------- |
| GET | `/api/cuaderno` | `cargos:VER` | `{ cuentaDesde, umbral, meses, filas }`. |
| GET | `/api/pagos/recaudado?mes=2026-11` | `pagos:VER` | `{ mes, total, porPersona }`. Sin `mes`, el de hoy en Bogotá. |

- **Meses:** `meses` va como `["2026-06", …]`: el mes en curso de Bogotá y los cinco anteriores, ninguno antes del mes de `cuentaDesde`, más los siguientes mientras alguna fila tenga uno `ADELANTADO` (D62(7)). Sin `cuentaDesde`, `meses` va vacío y no se genera nada (CD-29). `umbral` es N, los días entre `POR_COBRAR` y `ATRASADO` (RF-38, D62(5)).
- **Filas:** una por cliente: quien tiene, en una moto activa, un plan mensual que rige hoy o empieza después, y cualquiera con saldo distinto de cero, aunque haya pasado a por días o esté de baja (D62(3), D63(11)); ordenadas por su día de pago más temprano y por alias (D62(4), D62(8)). Cada fila es `{ idCliente, alias, fechaBaja, diasDePago, saldo, diasDeAtraso, atraso, celdas }`: `fechaBaja` es `null` si el cliente sigue; `diasDePago` son los días de sus motos, de menor a mayor; `saldo` como en la cuenta, negativo a favor; `diasDeAtraso` y `atraso` son de la mensualidad sin pagar más antigua de cualquier moto, aunque quede fuera de los meses, y `atraso` es `null` si no debe nada.
- **Celdas:** una por mes, en el orden de `meses`: `{ estado, falta, diasDeAtraso, atraso, vence }`. `PAGADO` si todas las mensualidades del mes están cubiertas, `DEBE` si ninguna tiene nada cubierto y `PARCIAL` en otro caso (D62(1)); `ADELANTADO` si el mes aún no tiene mensualidades, aunque sea el en curso y su día de pago no haya llegado, y lo pagado de más alcanza para todas, con el precio que regirá ese día (D62(2), D63(10), CD-14); lo que no alcanza para un mes entero queda a favor. `DEBE` y `PARCIAL` traen lo que `falta` y los días desde su mensualidad sin cubrir más antigua, con `atraso` `POR_COBRAR` (N días o menos) o `ATRASADO` (más); es una etiqueta, sin recargo. Un mes sin mensualidades va con `estado` `null` y, desde el en curso, `vence` con el primer día de pago que aún no llega en ese mes, o `null` si no tiene (D63(8), D63(9)); en las demás celdas `vence` va `null`.
- **Recaudado:** `total` y `porPersona`, `[{ idReceptor, nombre, total }]` por nombre, suman los pagos sin anular con fecha en el mes; el nombre es el de hoy (D59(3)) y quien no recibió nada no sale (CD-23). `mes` mal escrito o anterior a `2025-01`: `400` con el campo `mes` (D55).
- **Permisos:** el `OPERATOR` lee los dos (D58(9), D62(6)).

## Quién recibe el dinero y canales de transferencia

Las dos listas que ofrece el pago de BSM-30: personas de la familia que reciben el dinero (RF-27, D14) y canales de la transferencia (RF-28, RN-12). Las dos rutas siguen las mismas reglas (D59).

| Método | Endpoint | Permiso | Descripción |
| ------ | -------- | ------- | ----------- |
| GET | `/api/receptores` | `receptores:VER` | La lista: `[{ id, nombre, activo }]`, primero los activos y cada grupo por nombre. |
| POST | `/api/receptores` | `receptores:CREAR` | Agrega `{ nombre }`; `201` con la persona, activa. |
| PUT | `/api/receptores/{id}` | `receptores:ACTUALIZAR` | Cambia el nombre `{ nombre }`; el nuevo se ve también en los pagos anteriores (D59(3)). |
| POST | `/api/receptores/{id}/desactivacion` | `receptores:ELIMINAR` | La desactiva: deja de ofrecerse en un pago nuevo y no se borra (RN-10). Repetirla no da error. |
| POST | `/api/receptores/{id}/activacion` | `receptores:ACTUALIZAR` | La vuelve a activar (D59(2)). Repetirla no da error. |
| GET | `/api/canales` | `metodos_pago:VER` | La lista de canales, con la misma forma y orden. La base trae Nequi y Bancolombia (D59(1)). |
| POST | `/api/canales` | `metodos_pago:CREAR` | Agrega un canal sin programar (RF-28); `201`. |
| PUT | `/api/canales/{id}` | `metodos_pago:ACTUALIZAR` | Cambia el nombre. |
| POST | `/api/canales/{id}/desactivacion` | `metodos_pago:ELIMINAR` | Lo desactiva, sin borrarlo. |
| POST | `/api/canales/{id}/activacion` | `metodos_pago:ACTUALIZAR` | Lo vuelve a activar. |

- **Nombre:** obligatorio, hasta 40 caracteres, sin los espacios de los extremos. Vacío: `400` con `campos.nombre` «Escriba el nombre.»; más largo: «El nombre va hasta 40 letras.».
- **Repetido:** el mismo nombre en su lista, activo o no y sin distinguir mayúsculas, da `409` «Ya está en la lista.» con el campo `nombre` (D59(5)). Cambiar el nombre a sí mismo con otra mayúscula se acepta.
- **No existe:** `404` «No existe esa persona.» o «No existe ese canal.».
- **Permisos:** el `OPERATOR` solo lee las dos listas (D58(9)).
