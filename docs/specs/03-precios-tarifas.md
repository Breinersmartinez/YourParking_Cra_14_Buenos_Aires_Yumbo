# Precios y tarifas públicas: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** v0.3 · 2026-12-17 · con CS-09 y CS-10 en CA10, la fecha de una corrección y el cambio programado en 4.2, que pidió el dueño · spec de la segunda parte de I3 (BSM-21) · con las respuestas del dueño (D53, D57); clientes y motos ya están en `develop` (BSM-20) y quitar las tablas viejas es BSM-22
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.44, [`03-clientes-motos.md`](./03-clientes-motos.md) v0.8 y [`00-cd-heroku.md`](./00-cd-heroku.md), 4.4.

## 1. Resumen

Precios con vigencia, precio propio por moto y tarifas públicas salen de una fuente (RF-16, RF-17, RF-35, D25), con dominio puro (RNF-23, D32).

## 2. Objetivos

- **PT1.** Guardar cada precio con su vigencia, sin cambiar lo anterior (RF-16, RN-09).
- **PT2.** Calcular el precio de un concepto o de un día de una moto en cualquier fecha (D53(11)).
- **PT3.** Publicar el precio de hoy (RF-35).

## 3. Fuera de alcance

Cargos y pagos (I4); días de cliente (I7); quitar `TARIFA` (BSM-22, D53(1)).

## 4. Diseño

### 4.1 Datos

- `V4__precios.sql` solo agrega tablas (4.4, D53(1)), sin precios (D53(4)), con nombres ASCII (D53(8)) y auditoría (D51(2)). Las dos traen la anulación, con fecha y usuario (D57(2)):
  - `PRECIO`: concepto, `VALOR` entero y `DESDE`.
  - `PRECIO_PROPIO`: `ID_MOTO`, `VALOR` y `DESDE`; sin valor, vuelve a la tarifa estándar (RF-17).
- Rige la fila sin anular de mayor `DESDE` hasta hoy, de `America/Bogota` (RN-14); antes del primero no hay valor. `app` no borra (D43(1)).

### 4.2 Reglas

- Cinco conceptos fijos, los de RF-16; el `ADMIN` cambia sus precios, no los conceptos.
- Valor: entero de $1 a $1.000.000; si no, `400` con el campo (RN-16, D57(5)).
- El primer precio de un concepto o de una moto puede empezar antes de hoy, no antes de enero de 2025, con la regla de D55 (D53(3), D57(3)). Los siguientes rigen desde hoy o después, y en la fecha de otro sin anular, `409` con el campo `desde` (D53(3)). Con un cambio programado sin anular, otro nuevo da `409` (D57(6)).
- Se anula un precio que no rige todavía. Uno que ya rige, o pasado, lo corrige el `ADMIN`: anula la fila y crea otra con su fecha, sin «hoy o después», como con los planes (D54(1)); con cargos, lo decide I4 (D57(2)).
- La mensualidad nueva rige para todos, desde el ciclo que empiece en su fecha o después (RN-02, D57(1)).
- Un día por días cuesta el precio propio de la moto ese día o, sin él, `DIA_CLIENTE` (RF-17, D57(4)).
- De baja, moto o cliente, el precio propio no se toca: `409` (D54(2)).

### 4.3 Dominio y API

- Paquete `cuenta`: `dominio` en Java puro con el `Clock`, `casosdeuso` y `adaptadores` (RNF-23). Los casos de uso piden las filas por una interfaz del dominio: los casos dorados corren sin Spring ni base. ArchUnit falla si el dominio importa Spring, JPA o Jackson.
- Precios (`TARIFAS`) y precios propios (`PLANES`, D53(2)) tienen las mismas rutas; `Modulo` y `SecurityConfig` no cambian:
  - `GET /api/precios`, con vigente, anteriores y programados: `TARIFAS` `VER`.
  - `POST /api/precios`: `CREAR`. `POST /api/precios/{id}/anulacion`: `ELIMINAR`. `POST /api/precios/{id}/correccion`: `ACTUALIZAR` y `ELIMINAR`.
  - Lo mismo bajo `/api/motos/{id}/precios`, con `PLANES`.
  - `GET /api/public/tarifas`: sin token, solo conceptos con precio hoy, nunca el propio, `Cache-Control` de 60 s (RF-35, D25, CS-09).
- Salen `Rate`, `/api/rates` y `VehicleType` del frontend (D53(10)). `TARIFA` sigue: el jar anterior la usa (4.4).

### 4.4 Pantallas

- `/admin/tarifas`: por concepto, el precio de hoy, programados y anteriores; el `ADMIN` edita, el `OPERATOR` ve (D53(2)).
- Detalle del cliente: el precio propio de cada moto por días, con «Volver a la tarifa estándar» (RF-17).
- Landing: Tarifas lee el endpoint, con esqueleto (A2), sin cifras en el código ni conceptos sin precio (RF-35, D50(1)).
- Sistema de I2; el error va junto a su campo (RNF-16).

## 5. Casos borde

- **Concepto sin precio:** la landing no lo muestra (D53(4)).
- **Precio futuro:** no sale en la landing hasta su fecha (RF-35).
- **Fecha de un precio anulado:** se vuelve a usar (D53(3)).

## 6. Criterios de aceptación (sí o no)

- **CA1.** Cada viñeta y caso borde cita su requisito o decisión.
- **CA2.** Sin datos reales; no contradice el análisis.
- **CA3.** Una página (D40).

Antes de programar:

- **CA4.** El dueño aprobó el boceto de Tarifas, el detalle y la landing, a 360 px y en escritorio.
- **CA5.** El dueño aprobó `V4__precios.sql`, los borrados y ArchUnit.

Al programar:

- **CA6.** Dominio sin Spring: CD-09, CD-15, CD-16 y CD-20 en su parte de precio, y sin valor antes del primero.
- **CA7.** ArchUnit en verde; en rojo si el dominio importa Spring.
- **CA8.** MockMvc: el `ADMIN` pone, anula y corrige; el `OPERATOR` ve y recibe `403`; cada ruta da `401` sin token, salvo `GET /api/public/tarifas`.
- **CA9.** `400` con el campo: valor 0 o mayor a $1.000.000, primer precio antes de 2025. `409`: fecha pasada o repetida, precio nuevo con un cambio programado, anular uno que rige, propio de algo de baja.
- **CA10.** `GET /api/public/tarifas`: solo lo vigente hoy, sin el propio ni el concepto sin precio, con su `Cache-Control`; `POST`, `PUT` y `DELETE` dan `401` o `405` (CS-09). El de hoy aparece y el de mañana, al cambiar la fecha en hora de Bogotá, tras vencer la caché de 60 s (CS-10).
- **CA11.** PostgreSQL: `V4` sobre `V3`, el jar anterior arranca, `app` no borra (4.4, RN-10).
- **CA12.** `clean verify`, `lint` y `build` en verde; 360 px y escritorio, con `400` y `409`; ninguna cifra de precio en el frontend.
- **CA13.** `API.md` y `DICCIONARIO_DATOS.md` al día; `EXPLICACION_SISTEMA.md` cuenta Precios en 900 palabras.

## 7. Decisiones

Del dueño: D53 y D57; siguen D1, D25, D32, D43, D50, D51(2) y D55. De la IA: `decisiones.md`.
