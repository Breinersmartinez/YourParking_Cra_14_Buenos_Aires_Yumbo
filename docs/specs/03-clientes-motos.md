# Clientes y motos: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** v0.1 · 2026-12-13 · spec de la primera parte de I3 (BSM-20) · con las respuestas del dueño (D53); precios y tarifas públicas son BSM-21, y quitar las tablas viejas, BSM-22
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.39, [`01-acceso-seguridad.md`](./01-acceso-seguridad.md) v0.5 y [`00-cd-heroku.md`](./00-cd-heroku.md), 4.4.

## 1. Resumen

El cliente es una entidad propia, sin inicio de sesión, con una o más motos, cada una con su plan (RF-01 a RF-04, D1).

## 2. Objetivos

- **CM1.** Registrar a un vecino con su alias y sus motos, con o sin placa (RF-01, RF-02, D2).
- **CM2.** Guardar la historia del plan de cada moto para los cargos de I4 (RF-03, D53(5)).
- **CM3.** Desactivar sin borrar (RF-04).

## 3. Fuera de alcance

Precios (BSM-21); cargos, pagos y pago inicial (I4); días de cliente (I7); borrar tablas viejas (BSM-22, D53(1)); reactivar, que depende de los cargos de I4; `USUARIO` (D53(8)).

## 4. Diseño

### 4.1 Datos

- `V3__clientes_y_motos.sql` solo agrega tablas, y la versión anterior arranca (4.4, D53(1)). Nombres ASCII (D53(8)) y auditoría de `Auditable` (D51(2)):
  - `CLIENTE`: `ALIAS` obligatorio (80); `TELEFONO` y `NOTA` (500) opcionales; `FECHA_BAJA`, nula si está activo. Sin cédula (D53(9)).
  - `MOTO`: `ID_CLIENTE`, `PLACA` y `DESCRIPCION` opcionales y `FECHA_BAJA` (RF-02).
  - `PLAN_MOTO`: `ID_MOTO`, `TIPO` (`MENSUAL` o `POR_DIAS`, con `CHECK`) y `DESDE`, únicos por moto y fecha. Rige el de mayor `DESDE` hasta hoy (D53(5)).
- El día de pago es el día de `DESDE` del plan mensual y no se guarda (RN-02, D53(6)).
- «Hoy» sale del `Clock` de `America/Bogota` (RN-14); `app`, con permisos por omisión (D43(1)).

### 4.2 Reglas

- Teléfono: 10 dígitos de celular, como el WhatsApp (RF-01).
- La placa se guarda sin espacios, en mayúsculas, con 5 o 6 letras y números (`ABC12`, `ABC12D`). Repetida entre motos activas de clientes activos: `409` con motivo, desde el servicio (RF-02, D53(7), D43(5)).
- El alta trae una o más motos con su plan inicial, que puede empezar antes de hoy (RN-01, D53(6)).
- Un cambio de plan rige desde hoy o después (D53(3)); en la fecha de otro cambio, `409` (D53(5)).
- Un cliente de baja no recibe motos (`409`) y sus motos no cuentan como activas; la baja repetida da `409` (D53(7), RF-04).

### 4.3 API y permisos

- Capas simples (RNF-23, D32). `@Valid` en cada entrada; el `400` dice el campo (RNF-16).
- `Modulo` suma `CLIENTES`. El `OPERATOR` ve, crea y edita clientes y motos; cambiar el plan y dar de baja son del `ADMIN` (D53(2), D48(1)).

| Ruta | Permiso (D53(2)) |
|---|---|
| `GET /api/clientes` y `/{id}`, con motos y plan vigente | `CLIENTES` `VER` |
| `POST /api/clientes`, con sus motos | `CLIENTES` `CREAR` |
| `PUT /api/clientes/{id}` | `CLIENTES` `ACTUALIZAR` |
| `POST /api/clientes/{id}/motos` | `MOTOS` `CREAR` |
| `PUT /api/motos/{id}` | `MOTOS` `ACTUALIZAR` |
| `POST /api/motos/{id}/planes` | `PLANES` `ACTUALIZAR` |
| `POST /api/clientes/{id}/baja` y `/api/motos/{id}/baja` | `ELIMINAR` de su módulo |

- Salen, con aprobación, `Vehicle`, `Subscription`, su código y sus rutas; sus tablas quedan hasta BSM-22 (D53(10)).

### 4.4 Pantalla

- `/admin/clientes` es Clientes, la entrada del panel; Usuarios pasa a `/admin/usuarios` y Vehículos sale (RF-01, RF-02).
- La lista muestra alias, teléfono y motos con placa («sin placa») y plan; busca por alias y placa; los de baja, aparte (RF-04).
- El error va junto al campo, dentro del formulario, nunca detrás del fondo de una ventana (hallazgo de BSM-17).
- Plan y baja solo se ofrecen al `ADMIN`; protege el `403` (RN-20).
- Sistema de I2 y `shared/ui` (D50(9)); el boceto se aprueba en el tramo B.
- `core/utils/format.ts` pasa a `shared/formato.ts`, sin `formatDateTime` (era de Vehículos); `formatCurrency`, sin decimales ni cifra sin valor (RN-16, RNF-28).

## 5. Casos borde

- **Dos motos sin placa:** se aceptan (RF-02).
- **Placa de una moto o un cliente de baja:** se reutiliza (D53(7)).
- **Baja de la última moto:** el cliente sigue activo (RN-15).

## 6. Criterios de aceptación (sí o no)

En este documento:

- **CA1.** Cada viñeta, fila y caso borde cita su requisito o decisión.
- **CA2.** Sin datos reales; no contradice el análisis ni `AGENTS.md`.
- **CA3.** Una página (D38, D40).

Antes de programar:

- **CA4.** El dueño aprobó el boceto de Clientes a 360 px y en escritorio.
- **CA5.** El dueño aprobó `V3__clientes_y_motos.sql` y los borrados de 4.3.

Al programar:

- **CA6.** MockMvc: el `ADMIN` crea un cliente con 2 motos, una sin placa, y otro con 2 sin placa; el `GET` trae el plan vigente.
- **CA7.** Cada ruta da `401` sin token; el `OPERATOR` crea y edita, y recibe `403` al cambiar un plan y al dar de baja.
- **CA8.** `400` con el campo: alias vacío, teléfono o placa mal formados, alta sin motos, moto sin plan, cambio de plan con fecha pasada. `409`: placa repetida, cambio en la misma fecha, moto para un cliente de baja, baja repetida.
- **CA9.** En verde la prueba de 401 de todas las rutas, sin excepciones nuevas, y `PermisosTest` con `CLIENTES`; `/api/vehicles` y `/api/subscriptions` no existen.
- **CA10.** En PostgreSQL: `V3` corre sobre `V2`, el jar anterior arranca con la base migrada y `app` no borra filas (4.4, RN-10).
- **CA11.** Datos ficticios; RNF-28 (D47) sin hallazgos sin justificar.
- **CA12.** `clean verify`, `lint` y `build` en verde; pantalla vista a 360 px con emulación y en escritorio, con un `400` y un `409`.
- **CA13.** `API.md` y `DICCIONARIO_DATOS.md` al día; `EXPLICACION_SISTEMA.md` cuenta Clientes en 900 palabras o menos.

## 7. Decisiones

Del dueño: D53. Siguen D1, D2, D32, D43, D48(1), D50(9) y D51(2). Las de la IA, en `docs/decisiones.md`, BSM-20.
