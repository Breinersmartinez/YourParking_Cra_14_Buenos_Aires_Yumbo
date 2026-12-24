# Diccionario de datos

Las tablas que existen hoy en la base, tal como las crean las migraciones de Flyway (`backend/src/main/resources/db/migration/`).

- Motor: PostgreSQL 18, esquema `parqueadero`. El rol `migrador` es su dueño y crea las tablas; el rol `app` lee, inserta y actualiza, pero no borra (RN-10, D43).
- Las tablas y columnas se llaman como en `@Table` y `@Column`, en mayúsculas (`PhysicalNamingStrategyStandardImpl`).
- Los enum se guardan como texto (`@Enumerated(EnumType.STRING)`) y un `CHECK` repite sus valores. Espejo en el frontend: `frontend/src/app/core/enums.ts`.
- `V1` crea `USUARIO` y las tablas del sistema genérico que `V5` quitó: `VEHICULO`, `TARIFA` y `ABONO` ya no existen (D53(1), D53(10)). `V2` crea `NEGOCIO`; `V3`, las de clientes y motos; `V4`, las de precios; `V6`, la de cargos y la fecha de inicio de `NEGOCIO`; `V7`, las de quién recibe el dinero y los canales de transferencia; `V8`, la de pagos; `V9`, el umbral de atraso de `NEGOCIO`.
- Modelo del negocio y decisiones: [MODELO_DOMINIO.md](./MODELO_DOMINIO.md). El esquema del sistema anterior queda en [`legado/parking_management.sql`](./legado/parking_management.sql) solo como referencia.

## Resumen

| Tabla | Migración | Entidad | Qué guarda |
| ----- | --------- | ------- | ---------- |
| `USUARIO` | `V1` | `User` | Las personas que entran a la app. |
| `NEGOCIO` | `V2` | `Negocio` | Nombre y contacto del negocio, en una sola fila (RF-37). |
| `CLIENTE` | `V3` | `Cliente` | Vecinos y clientes por días. |
| `MOTO` | `V3` | `Moto` | Motos de cada cliente. |
| `PLAN_MOTO` | `V3` | `PlanMoto` | Historia del plan de cada moto. |
| `PRECIO` | `V4` | `PrecioJpa` | Historia del precio de cada concepto (RF-16). |
| `PRECIO_PROPIO` | `V4` | `PrecioPropioJpa` | Historia del precio propio de cada moto (RF-17). |
| `CARGO` | `V6` | `CargoJpa` | Lo que se cobra a cada moto por ciclo (RF-05). |
| `RECEPTOR` | `V7` | `Receptor` | Quién recibe el dinero de un pago (RF-27). |
| `CANAL_TRANSFERENCIA` | `V7` | `CanalTransferencia` | Canales de la transferencia (RF-28). |
| `PAGO` | `V8` | `PagoJpa` | Lo que paga cada cliente (RF-06). |

## Columnas de auditoría

Todas las tablas heredan de `Auditable` y llevan estas cuatro columnas. Guardan quién creó la fila, quién hizo el último cambio y cuándo; no son un historial. Desde BSM-31 las fechas van en hora de Bogotá; las filas escritas antes guardan la hora del servidor, que en Heroku es UTC.

| Columna | Tipo | Qué guarda |
| ------- | ---- | ---------- |
| `CREADO_POR` | varchar(255) | Correo de quien creó la fila. |
| `FECHA_CREACION` | timestamp(6) | Cuándo se creó, en hora de Bogotá aunque el servidor esté en UTC (RF-25, D61(3)). |
| `ULTIMA_MODIFICACION_POR` | varchar(255) | Correo de quien hizo el último cambio. |
| `ULTIMA_MODIFICACION_DATE` | timestamp(6) | Cuándo se hizo, también en hora de Bogotá. |

Anular un cargo o un pago escribe sus columnas de anulación con una sola sentencia y no cambia `ULTIMA_MODIFICACION_POR` ni `ULTIMA_MODIFICACION_DATE`: quién anuló y cuándo están en `ANULADO_POR` y `FECHA_ANULACION`.

Las tablas siguientes no las repiten.

## `USUARIO`

PK: `IDENTIFICACION`. El correo es el nombre de usuario del login.

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `IDENTIFICACION` | integer | No | **PK**. Número del documento. |
| `TIPO_IDENTIFICACION` | varchar(255) | No | `TI`, `CC`, `NUIP`, `CE` o `P`. |
| `NOMBRE` | varchar(255) | No | Nombre. |
| `APELLIDO` | varchar(255) | No | Apellido. |
| `CONTRASEÑA` | varchar(255) | No | Clave cifrada con BCrypt. |
| `CORREO` | varchar(255) | No | Correo, único. |
| `NUMERO_TELEFONO` | varchar(255) | Sí | Teléfono. |
| `DIRECCION` | varchar(255) | Sí | Dirección. |
| `FECHA_REGISTRO` | timestamp(6) | Sí | Cuándo se registró. |
| `ROL` | varchar(255) | No | `ADMIN` u `OPERATOR`. El `CHECK` de `V1` todavía admite cinco valores; solo el código escribe el rol (D48(4)). |
| `ACTIVO` | boolean | Sí | Si puede entrar. |

## `NEGOCIO`

Una sola fila: `CHECK (ID = 1)` impide otra, y la API solo la actualiza (D50(4)). La página pública la lee sin token y solo el `ADMIN` la cambia (CS-11). `V2` la crea con el nombre público del repositorio (D41); el WhatsApp y la dirección los escribe el `ADMIN` en la pantalla de Configuración (D29).

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `ID` | integer | No | **PK**. Siempre `1`. |
| `NOMBRE` | varchar(80) | No | Nombre que ve el público. |
| `WHATSAPP` | varchar(10) | Sí | Celular de WhatsApp y Nequi: 10 dígitos que empiezan por 3, sin el 57. La API lo valida. |
| `DIRECCION` | varchar(160) | Sí | Dirección, como la escribe el `ADMIN`. |
| `CUENTA_DESDE` | date | Sí | «Usar la app desde el» (D58(8), D58(16)): sin valor no se genera ningún cargo. `V6` la agrega nula; no sale en la lectura pública (CS-11). |
| `UMBRAL_ATRASO` | smallint | No | N de RF-38: una deuda de N días o menos es `POR_COBRAR` y una de más, `ATRASADO`; solo es una etiqueta, sin recargo. `V9` la agrega con `5`; un `CHECK` la deja entre 1 y 30 (D62(5)). Se edita en Configuración desde BSM-33; no sale en la lectura pública. |

## `CLIENTE`

PK: `ID_CLIENTE`, generada por la base. Sin cédula (D53(9)).

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `ID_CLIENTE` | bigint | No | **PK**. |
| `ALIAS` | varchar(80) | No | Como lo conocen en la casa. |
| `TELEFONO` | varchar(10) | Sí | Celular de 10 dígitos, sin el 57. La API lo valida. |
| `NOTA` | varchar(500) | Sí | Nota libre. |
| `FECHA_BAJA` | date | Sí | Desde cuándo está de baja; nula si está activo (RF-04). |

## `MOTO`

PK: `ID_MOTO`, generada por la base. Índice en `ID_CLIENTE`.

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `ID_MOTO` | bigint | No | **PK**. |
| `ID_CLIENTE` | bigint | No | **FK** a `CLIENTE.ID_CLIENTE`. |
| `PLACA` | varchar(6) | Sí | Placa sin espacios y en mayúsculas. Que no se repita entre motos activas lo comprueba la API (D43(5), D53(7)). |
| `DESCRIPCION` | varchar(80) | Sí | Para reconocerla, sobre todo sin placa. |
| `FECHA_BAJA` | date | Sí | Desde cuándo está de baja. |

## `PLAN_MOTO`

PK: `ID_PLAN_MOTO`, generada por la base. Índice en (`ID_MOTO`, `DESDE`). Rige el plan de mayor `DESDE` hasta hoy sin anular (D53(5)). Corregir un plan anula su fila y crea otra (D54(1)).

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `ID_PLAN_MOTO` | bigint | No | **PK**. |
| `ID_MOTO` | bigint | No | **FK** a `MOTO.ID_MOTO`. |
| `TIPO` | varchar(20) | No | `MENSUAL` o `POR_DIAS`, con `CHECK`. |
| `DESDE` | date | No | Desde cuándo rige; en el mensual, su día es el día de pago (RN-02). |
| `FECHA_ANULACION` | timestamp(6) | Sí | Cuándo se anuló la fila: un cambio sin empezar (D53(14)) o un plan corregido (D54(1)). |
| `ANULADO_POR` | varchar(255) | Sí | Quién lo anuló. Va con la fecha: un `CHECK` exige las dos o ninguna. |

## `PRECIO`

PK: `ID_PRECIO`, generada por la base. Índice en (`CONCEPTO`, `DESDE`). Rige la fila sin anular de mayor `DESDE` hasta hoy; antes de la primera no hay valor. Un precio nuevo no cambia lo anterior (RN-09). Que dos precios sin anular no compartan fecha, y que un cambio programado no tenga otro encima, lo comprueba la API: así la fecha de un precio anulado se puede volver a usar (D53(3), D57(6)).

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `ID_PRECIO` | bigint | No | **PK**. |
| `CONCEPTO` | varchar(20) | No | `MENSUALIDAD`, `DIA_CLIENTE`, `VISITA_NOCHE`, `VISITA_DIA` o `VISITA_24H`, con `CHECK`. |
| `VALOR` | numeric(9,0) | No | Pesos enteros, de 1 a 1.000.000; un `CHECK` lo exige (D57(5)). |
| `DESDE` | date | No | Desde cuándo rige. |
| `FECHA_ANULACION` | timestamp(6) | Sí | Cuándo se anuló: un cambio sin empezar o un precio corregido (D57(2)). |
| `ANULADO_POR` | varchar(255) | Sí | Quién lo anuló. Va con la fecha: un `CHECK` exige las dos o ninguna. |

## `PRECIO_PROPIO`

PK: `ID_PRECIO_PROPIO`, generada por la base. Índice en (`ID_MOTO`, `DESDE`). Mismas reglas de vigencia que `PRECIO`; el precio propio de una moto por días reemplaza a `DIA_CLIENTE` (RF-17, D57(4)).

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `ID_PRECIO_PROPIO` | bigint | No | **PK**. |
| `ID_MOTO` | bigint | No | **FK** a `MOTO.ID_MOTO`. |
| `VALOR` | numeric(9,0) | Sí | Pesos enteros, de 1 a 1.000.000. Vacío es «vuelve a la tarifa estándar» desde `DESDE`. |
| `DESDE` | date | No | Desde cuándo rige. |
| `FECHA_ANULACION` | timestamp(6) | Sí | Cuándo se anuló la fila. |
| `ANULADO_POR` | varchar(255) | Sí | Quién la anuló. Va con la fecha: un `CHECK` exige las dos o ninguna. |

## `CARGO`

PK: `ID_CARGO`, generada por la base. Una fila por moto, tipo y fecha de ciclo (`UNIQUE`), anuladas incluidas: reintentar no duplica (RNF-25) y un cargo anulado no se regenera (D58(1)). El valor es el de la mensualidad ese día y no cambia si el precio cambia (RN-09). `app` lee, inserta y actualiza, pero no borra (D43(1)).

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `ID_CARGO` | bigint | No | **PK**. |
| `ID_MOTO` | bigint | No | **FK** a `MOTO.ID_MOTO`. |
| `TIPO` | varchar(20) | No | `MENSUALIDAD` o `DIA`, con `CHECK`. Hoy solo se escribe `MENSUALIDAD`; `DIA` llega en I7. |
| `FECHA` | date | No | El día del ciclo que se cobra. |
| `VALOR` | numeric(9,0) | No | Pesos enteros, de 1 a 1.000.000; un `CHECK` lo exige. |
| `FECHA_ANULACION` | timestamp(6) | Sí | Cuándo se anuló, en hora de Bogotá (D61(3)). Se escribe con una sola sentencia que solo toca la fila sin anular (RNF-25). |
| `ANULADO_POR` | varchar(255) | Sí | Correo de quien lo anuló; la cuenta lo muestra con su nombre (D61(2)). |
| `MOTIVO_ANULACION` | varchar(200) | Sí | Por qué. Un `CHECK` exige fecha, usuario y motivo, o ninguno (RN-10). |

## `RECEPTOR`

PK: `ID_RECEPTOR`, generada por la base. Personas de la familia que reciben el dinero; no son usuarios de la app (RF-27, D14). No se borran: se desactivan, porque el pago apunta a su fila (RN-10). Que el nombre no se repita, sin distinguir mayúsculas, lo comprueba el servicio (D59(5)). La migración no siembra nombres: son datos reales y los pone el `ADMIN` (D29). `app` lee, inserta y actualiza, pero no borra (D43(1)).

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `ID_RECEPTOR` | bigint | No | **PK**. |
| `NOMBRE` | varchar(40) | No | Cómo se llama en la familia. |
| `ACTIVO` | boolean | No | Por omisión `TRUE`. Desactivada, no se ofrece en un pago nuevo (D59(2)). |

## `CANAL_TRANSFERENCIA`

PK: `ID_CANAL`, generada por la base. Canales opcionales de una transferencia (RF-28, RN-12, D19); el método de pago, efectivo o transferencia, es fijo y no vive aquí. Mismas reglas que `RECEPTOR`. `V7` siembra Nequi y Bancolombia (D59(1)).

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `ID_CANAL` | bigint | No | **PK**. |
| `NOMBRE` | varchar(40) | No | Nequi, Bancolombia u otro que agregue el `ADMIN`. |
| `ACTIVO` | boolean | No | Por omisión `TRUE`. |

## `PAGO`

PK: `ID_PAGO`, generada por la base. Lo que pagó un cliente; qué cargos cubre se calcula al leer, del más antiguo al más nuevo, y no se guarda (D58(1)). Quien lo registró es `CREADO_POR` y quien recibió el dinero, `ID_RECEPTOR`: no son lo mismo (RF-27, D14). `app` lee, inserta y actualiza, pero no borra (D43(1)).

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `ID_PAGO` | bigint | No | **PK**. |
| `ID_CLIENTE` | bigint | No | **FK** a `CLIENTE.ID_CLIENTE`. Índice con `FECHA`. |
| `FECHA` | date | No | El día que pagó; hoy o pasado, no antes del 1 de enero de 2025 (lo comprueba la API, D58(10)). |
| `MONTO` | numeric(9,0) | No | Pesos enteros, de 1 a 1.000.000; un `CHECK` lo exige (D60(5)). |
| `METODO` | varchar(20) | No | `EFECTIVO` o `TRANSFERENCIA`, con `CHECK` (RN-12). |
| `ID_CANAL` | bigint | Sí | **FK** a `CANAL_TRANSFERENCIA.ID_CANAL`. Opcional y solo en transferencia; un `CHECK` lo exige. |
| `ID_RECEPTOR` | bigint | No | **FK** a `RECEPTOR.ID_RECEPTOR`: quien recibió el dinero. |
| `NOTA` | varchar(200) | Sí | Nota o referencia de la transferencia (RF-28). |
| `FECHA_ANULACION` | timestamp(6) | Sí | Cuándo se anuló, en hora de Bogotá (D61(3)). Se escribe con una sola sentencia que solo toca la fila sin anular (RNF-25). |
| `ANULADO_POR` | varchar(255) | Sí | Correo de quien lo anuló; la cuenta lo muestra con su nombre (D61(2)). |
| `MOTIVO_ANULACION` | varchar(200) | Sí | Por qué. Un `CHECK` exige fecha, usuario y motivo, o ninguno (RN-10). |

## Relaciones

| Origen | Cardinalidad | Destino | Clave foránea |
| ------ | ------------ | ------- | ------------- |
| `CLIENTE` | 1 a N | `MOTO` | `MOTO.ID_CLIENTE` |
| `MOTO` | 1 a N | `PLAN_MOTO` | `PLAN_MOTO.ID_MOTO` |
| `MOTO` | 1 a N | `PRECIO_PROPIO` | `PRECIO_PROPIO.ID_MOTO` |
| `MOTO` | 1 a N | `CARGO` | `CARGO.ID_MOTO` |
| `CLIENTE` | 1 a N | `PAGO` | `PAGO.ID_CLIENTE` |
| `RECEPTOR` | 1 a N | `PAGO` | `PAGO.ID_RECEPTOR` |
| `CANAL_TRANSFERENCIA` | 1 a N | `PAGO` | `PAGO.ID_CANAL` (opcional) |

`PRECIO` y `NEGOCIO` no se relacionan con otras tablas.
