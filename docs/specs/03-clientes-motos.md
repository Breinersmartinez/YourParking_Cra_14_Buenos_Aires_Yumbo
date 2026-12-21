# Clientes y motos: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** v0.8 · 2026-12-16 · con D56: una moto puede estar sin plan vigente porque su primer plan empieza en el futuro; la tabla de rutas pasa a lista, porque `wc -w` cuenta sus barras · con D55: el primer plan no empieza antes de enero de 2025; con D54: corregir un plan y no cambiarlo de baja; con la cita de CA1 que pidió la validación; el alta pide `CLIENTES` y `MOTOS` (paso 3 del plan); con la anulación de un cambio de plan futuro (D53(14)) · spec de la primera parte de I3 (BSM-20) · con las respuestas del dueño (D53); precios y tarifas públicas son BSM-21, y quitar las tablas viejas, BSM-22
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.42, [`01-acceso-seguridad.md`](./01-acceso-seguridad.md) v0.5 y [`00-cd-heroku.md`](./00-cd-heroku.md), 4.4.

## 1. Resumen

El cliente, sin inicio de sesión, tiene una o más motos, cada una con su plan (RF-01 a RF-04, D1).

## 2. Objetivos

- **CM1.** Registrar un vecino con sus motos, con o sin placa (RF-01, RF-02, D2).
- **CM2.** Guardar la historia del plan de cada moto, para los cargos de I4 (RF-03, D53(5)).
- **CM3.** Desactivar sin borrar (RF-04).

## 3. Fuera de alcance

Precios (BSM-21); cargos y pagos (I4); días de cliente (I7); tablas viejas (BSM-22, D53(1)); reactivar (D53(13)); `USUARIO` (D53(8)).

## 4. Diseño

### 4.1 Datos

- `V3__clientes_y_motos.sql` solo agrega tablas (4.4, D53(1)), con nombres ASCII (D53(8)) y auditoría (D51(2)):
  - `CLIENTE`: `ALIAS` obligatorio (80); `TELEFONO` y `NOTA` (500) opcionales; `FECHA_BAJA`, nula si está activo. Sin cédula (D53(9)).
  - `MOTO`: `ID_CLIENTE`, `PLACA` y `DESCRIPCION` opcionales y `FECHA_BAJA` (RF-02).
  - `PLAN_MOTO`: `ID_MOTO`, `TIPO` (`MENSUAL` o `POR_DIAS`), `DESDE` y la anulación (fecha y usuario). Rige el de mayor `DESDE` hasta hoy sin anular (D53(5), D53(14)).
- El día de pago es el de `DESDE` mensual; no se guarda (RN-02, D53(6)).
- «Hoy» es de `America/Bogota` (RN-14); `app` no borra filas (D43(1)).

### 4.2 Reglas

- Teléfono: 10 dígitos, como el WhatsApp (RF-01).
- Placa: sin espacios, en mayúsculas, 5 o 6 letras y números (`ABC12D`); repetida entre motos activas de clientes activos, `409` desde el servicio (RF-02, D53(7), D43(5)).
- El alta trae una o más motos con su plan inicial, y «Agregar moto» una; puede empezar antes de hoy, no antes del 1 de enero de 2025; igual al corregir (RN-01, D53(6), D55).
- Una moto queda sin plan vigente si su primer plan empieza en el futuro, también al corregirlo: basta un plan sin anular (RN-01). Sin cargos hasta esa fecha; la pantalla dice «Empieza el <fecha>» (D56).
- Un cambio de plan rige desde hoy o después; en la fecha de otro sin anular, `409` (D53(12)). Solo se anula uno que aún no rige y no es el único; si no, `409` (D53(14)).
- El `ADMIN` corrige un plan: anula y crea otro (D54(1)). Con cargos, lo decide I4.
- Un cliente de baja no recibe motos ni tiene motos activas (D53(7), RF-04). De baja, moto o cliente, el plan no se toca: `409` (D54(2)).

### 4.3 API y permisos

- Capas simples (RNF-23, D32). `@Valid` en cada entrada; el `400` dice el campo (RNF-16).
- `Modulo` suma `CLIENTES`. El `OPERATOR` ve, crea y edita; el plan (cambiar, corregir, anular) y las bajas, solo `ADMIN` (D53(2), D54(1), D48(1)).

Permisos (D53(2)):

- `GET /api/clientes` y `/{id}`, con motos y plan vigente: `CLIENTES` `VER`.
- `POST /api/clientes`, con sus motos: `CLIENTES` y `MOTOS` `CREAR`.
- `PUT /api/clientes/{id}`: `CLIENTES` `ACTUALIZAR`.
- `POST /api/clientes/{id}/motos`: `MOTOS` `CREAR`.
- `PUT /api/motos/{id}`: `MOTOS` `ACTUALIZAR`.
- `POST /api/motos/{id}/planes`: `PLANES` `ACTUALIZAR`.
- `POST /api/motos/{id}/planes/{idPlan}/anulacion`: `PLANES` `ELIMINAR`.
- `POST /api/motos/{id}/planes/{idPlan}/correccion`: `PLANES` `ACTUALIZAR` y `ELIMINAR`.
- `POST /api/clientes/{id}/baja` y `/api/motos/{id}/baja`: `ELIMINAR` de su módulo.

- Salen `Vehicle` y `Subscription` (D53(10)); sus tablas, hasta BSM-22, y `VehicleType`, hasta BSM-21.

### 4.4 Pantalla

- `/admin/clientes` es Clientes, la entrada del panel; Usuarios pasa a `/admin/usuarios` y Vehículos sale (RF-01, RF-02).
- Lista: alias, teléfono y motos con placa («sin placa») y plan; búsqueda por alias y placa; bajas aparte (RF-04).
- El error va junto a su campo, dentro del formulario (RNF-16).
- Cambiar, «Corregir plan», «Anular cambio» y baja solo se ofrecen al `ADMIN`; protege el `403` (RN-20, D54(1)).
- Sistema de I2 y `shared/ui` (D50(9)).

## 5. Casos borde

- **Placa de una moto o cliente de baja:** se reutiliza (D53(7)).
- **Baja de la última moto:** el cliente sigue activo (RN-15).
- **Fecha de un cambio anulado:** se vuelve a programar (D53(14)).

## 6. Criterios de aceptación (sí o no)

- **CA1.** Cada viñeta, fila y caso borde cita su requisito o decisión.
- **CA2.** Sin datos reales; no contradice el análisis ni `AGENTS.md`.
- **CA3.** Una página (D38, D40).

Antes de programar:

- **CA4.** El dueño aprobó el boceto de Clientes a 360 px y en escritorio.
- **CA5.** El dueño aprobó `V3__clientes_y_motos.sql` y los borrados de 4.3.

Al programar:

- **CA6.** MockMvc: el `ADMIN` crea un cliente con 2 motos, una sin placa, y otro con 2 sin placa; el `GET` trae el plan vigente.
- **CA7.** Cada ruta da `401` sin token; el `OPERATOR` crea y edita, y recibe `403` al cambiar, corregir o anular un plan y al dar de baja.
- **CA8.** `400` con el campo: alias vacío, teléfono o placa mal formados, sin motos o sin plan, cambio con fecha pasada, plan inicial antes de 2025. `409`: placa o fecha repetida, anular uno que ya rige, moto para cliente de baja, baja repetida, plan de algo de baja.
- **CA9.** Prueba de 401 de todas las rutas sin excepciones nuevas y `PermisosTest` con `CLIENTES`, en verde; sin `/api/vehicles` ni `/api/subscriptions`.
- **CA10.** En PostgreSQL: `V3` corre sobre `V2`, el jar anterior arranca y `app` no borra (4.4, RN-10).
- **CA11.** Datos ficticios; RNF-28 (D47) sin hallazgos.
- **CA12.** `clean verify`, `lint` y `build` en verde; pantalla a 360 px y en escritorio, con `400` y `409`.
- **CA13.** `API.md` y `DICCIONARIO_DATOS.md` al día; `EXPLICACION_SISTEMA.md` cuenta Clientes en 900 palabras.

## 7. Decisiones

Del dueño: D53 a D56; siguen D1, D2, D32, D43, D48(1), D50(9) y D51(2). Las de la IA: `decisiones.md`, BSM-20.
