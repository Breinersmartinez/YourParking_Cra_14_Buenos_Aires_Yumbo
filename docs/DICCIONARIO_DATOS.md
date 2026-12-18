# Diccionario de datos

Las tablas que existen hoy en la base, tal como las crean las migraciones de Flyway (`backend/src/main/resources/db/migration/`).

- Motor: PostgreSQL 18, esquema `parqueadero`. El rol `migrador` es su dueño y crea las tablas; el rol `app` lee, inserta y actualiza, pero no borra (RN-10, D43).
- Las tablas y columnas se llaman como en `@Table` y `@Column`, en mayúsculas (`PhysicalNamingStrategyStandardImpl`).
- Los enum se guardan como texto (`@Enumerated(EnumType.STRING)`) y un `CHECK` repite sus valores. Espejo en el frontend: `frontend/src/app/core/enums.ts`.
- `V1` deja las tablas del sistema genérico que quedaron tras la poda de I0. `V3` crea las de clientes y motos y `V4`, las de precios. `VEHICULO`, `ABONO` y `TARIFA` ya no tienen entidad ni rutas, pero siguen en la base para que la versión anterior arranque; BSM-22 las quita junto con `TARIFA` (D53(1), D53(10)).
- Modelo del negocio y decisiones: [MODELO_DOMINIO.md](./MODELO_DOMINIO.md). El esquema del sistema anterior queda en [`legado/parking_management.sql`](./legado/parking_management.sql) solo como referencia.

## Resumen

| Tabla | Migración | Entidad | Qué guarda |
| ----- | --------- | ------- | ---------- |
| `USUARIO` | `V1` | `User` | Las personas que entran a la app. |
| `VEHICULO` | `V1` | ninguna | Vehículos del sistema anterior; sin uso. |
| `TARIFA` | `V1` | ninguna | Tarifas del sistema anterior; sin uso. |
| `ABONO` | `V1` | ninguna | Abonos del sistema anterior; sin uso. |
| `NEGOCIO` | `V2` | `Negocio` | Nombre y contacto del negocio, en una sola fila (RF-37). |
| `CLIENTE` | `V3` | `Cliente` | Vecinos y clientes por días. |
| `MOTO` | `V3` | `Moto` | Motos de cada cliente. |
| `PLAN_MOTO` | `V3` | `PlanMoto` | Historia del plan de cada moto. |
| `PRECIO` | `V4` | `PrecioJpa` | Historia del precio de cada concepto (RF-16). |
| `PRECIO_PROPIO` | `V4` | `PrecioPropioJpa` | Historia del precio propio de cada moto (RF-17). |

## Columnas de auditoría

Todas las tablas heredan de `Auditable` y llevan estas cuatro columnas. Guardan quién creó la fila, quién hizo el último cambio y cuándo; no son un historial.

| Columna | Tipo | Qué guarda |
| ------- | ---- | ---------- |
| `CREADO_POR` | varchar(255) | Correo de quien creó la fila. |
| `FECHA_CREACION` | timestamp(6) | Cuándo se creó. |
| `ULTIMA_MODIFICACION_POR` | varchar(255) | Correo de quien hizo el último cambio. |
| `ULTIMA_MODIFICACION_DATE` | timestamp(6) | Cuándo se hizo. |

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

## `VEHICULO`

PK: `PLACA_VEHICULO`.

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `PLACA_VEHICULO` | varchar(255) | No | **PK**. Placa. |
| `TIPO_VEHICULO` | varchar(255) | Sí | Tipo, como texto y sin `CHECK`. |
| `MARCA_VEHICULO` | varchar(255) | Sí | Marca. |
| `COLOR_VEHICULO` | varchar(255) | Sí | Color. |
| `TARJETA_PROPIEDAD` | varchar(255) | Sí | Tarjeta de propiedad. |
| `HORA_ENTRADA` | timestamp(6) | Sí | Entrada. |
| `HORA_SALIDA` | timestamp(6) | Sí | Salida. |
| `ID_USUARIO` | integer | Sí | **FK** a `USUARIO.IDENTIFICACION`. Dueño. |

## `TARIFA`

PK: `ID_TARIFA`, generada por la base.

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `ID_TARIFA` | bigint | No | **PK**. |
| `TIPO_VEHICULO` | varchar(255) | No | Tipo, como texto y sin `CHECK`. |
| `PRECIO_HORA` | numeric(12,2) | Sí | Precio por hora. |
| `PRECIO_FRACCION` | numeric(12,2) | Sí | Precio por fracción. |
| `PRECIO_DIA` | numeric(12,2) | Sí | Precio por día. |
| `PRECIO_MES` | numeric(12,2) | Sí | Precio por mes. |
| `PRECIO_ANIO` | numeric(12,2) | Sí | Precio por año. |
| `FECHA_VIGENCIA_INICIO` | date | Sí | Desde cuándo vale. |
| `FECHA_VIGENCIA_FIN` | date | Sí | Hasta cuándo vale. |

## `ABONO`

PK: `ID_ABONO`, generada por la base.

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `ID_ABONO` | bigint | No | **PK**. |
| `ID_USUARIO` | integer | No | **FK** a `USUARIO.IDENTIFICACION`. |
| `PLACA_VEHICULO` | varchar(255) | Sí | **FK** a `VEHICULO.PLACA_VEHICULO`. |
| `TIPO_ABONO` | varchar(255) | No | `MENSUAL`, `TRIMESTRAL` o `ANUAL`. |
| `FECHA_INICIO` | date | No | Inicio. |
| `FECHA_FIN` | date | No | Fin. |
| `MONTO` | numeric(12,2) | Sí | Valor. |
| `ESTADO` | varchar(255) | No | `ACTIVO`, `VENCIDO` o `CANCELADO`. |

## `NEGOCIO`

Una sola fila: `CHECK (ID = 1)` impide otra, y la API solo la actualiza (D50(4)). La página pública la lee sin token y solo el `ADMIN` la cambia (CS-11). `V2` la crea con el nombre público del repositorio (D41); el WhatsApp y la dirección los escribe el `ADMIN` en la pantalla de Configuración (D29).

| Columna | Tipo | Nulo | Qué guarda |
| ------- | ---- | ---- | ---------- |
| `ID` | integer | No | **PK**. Siempre `1`. |
| `NOMBRE` | varchar(80) | No | Nombre que ve el público. |
| `WHATSAPP` | varchar(10) | Sí | Celular de WhatsApp y Nequi: 10 dígitos que empiezan por 3, sin el 57. La API lo valida. |
| `DIRECCION` | varchar(160) | Sí | Dirección, como la escribe el `ADMIN`. |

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

## Relaciones

| Origen | Cardinalidad | Destino | Clave foránea |
| ------ | ------------ | ------- | ------------- |
| `USUARIO` | 1 a N | `VEHICULO` | `VEHICULO.ID_USUARIO` |
| `USUARIO` | 1 a N | `ABONO` | `ABONO.ID_USUARIO` |
| `VEHICULO` | 1 a N | `ABONO` | `ABONO.PLACA_VEHICULO` |
| `CLIENTE` | 1 a N | `MOTO` | `MOTO.ID_CLIENTE` |
| `MOTO` | 1 a N | `PLAN_MOTO` | `PLAN_MOTO.ID_MOTO` |
| `MOTO` | 1 a N | `PRECIO_PROPIO` | `PRECIO_PROPIO.ID_MOTO` |

`TARIFA`, `PRECIO` y `NEGOCIO` no se relacionan con otras tablas.
