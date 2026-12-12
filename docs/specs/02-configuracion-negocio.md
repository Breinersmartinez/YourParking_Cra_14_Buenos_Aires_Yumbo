# Configuración del negocio: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** v0.3 · 2026-12-12 · spec de la primera parte de I2 (BSM-18) · con las respuestas del dueño (D50), la fila única garantizada por la base y las columnas de auditoría (ajustes del dueño); la segunda parte, diseño, landing e inicio de sesión, es `02-base-visual-landing.md` (BSM-19)
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.36 y [`01-acceso-seguridad.md`](./01-acceso-seguridad.md) v0.5.

## 1. Resumen

El `ADMIN` edita en una pantalla el nombre, el WhatsApp y la dirección del negocio, y un endpoint público los entrega sin token, para que la landing de BSM-19 no los tenga escritos en el código (RF-37, CS-11).

## 2. Objetivos

- **CN1.** Los datos de contacto viven solo en la base y se cambian sin publicar el frontend (RF-37, D29).
- **CN2.** Leerlos es público y cambiarlos es solo del `ADMIN`, por el punto `puede()` de I1 (RN-20, CS-11).

## 3. Fuera de alcance

La landing, el login, el pie de página, el sistema de diseño y las animaciones (BSM-19); los horarios (D50(3)); un campo de Nequi aparte (D50(2)); el comprobante (RF-31: I5); las tarifas públicas (RF-35: I3).

## 4. Diseño

### 4.1 Datos

- `V2__negocio.sql` crea la tabla `NEGOCIO`, de una sola fila, que garantiza la base: `ID` fijo en 1 con `CHECK (ID = 1)`. El `PUT` actualiza esa fila y nunca inserta:
  - `NOMBRE`, obligatorio y de 80 caracteres o menos;
  - `WHATSAPP`, opcional: los 10 dígitos de un celular colombiano, que empiezan por 3;
  - `DIRECCION`, opcional y de 160 caracteres o menos;
  - las cuatro columnas de auditoría (`Auditable`): solo quién hizo el último cambio y cuándo, sin historial.
- La migración inserta la fila con el nombre público `YourParking_Cra_14_Buenos_Aires_Yumbo` y lo demás vacío (D41, D50(4)). La versión anterior no la lee: el rollback de Heroku no se rompe (AGENTS.md).
- `app` recibe sus permisos por los privilegios por omisión de `db/roles.sql`, sin `GRANT` en la migración (D43(1)).
- El WhatsApp es también el Nequi de los pagos: un solo campo (D50(2)). El enlace se arma como `https://wa.me/57<número>` (RF-37).

### 4.2 API

- Capas simples: `controller`, `service` y `repository`, sin mapeos extra (RNF-23).
- `GET /api/public/negocio`, sin token, responde solo `nombre`, `whatsapp` y `direccion`, sin datos de usuarios ni de clientes (CS-11). Es la primera ruta de `/api/public/**`. La regla de `SecurityConfig` admite solo `GET`, y antes de tocarla se releen RNF-13 a RNF-19. El CORS no cambia: la landing está en el mismo origen que ya admite `CORS_ORIGENES`.
- `PUT /api/negocio` lleva `@Valid` y `puede(CONFIGURACION, ACTUALIZAR)`. `Modulo` suma `CONFIGURACION`, y la tabla del `OPERATOR` no lo nombra: no tiene ningún permiso ahí (D50(5), D48(1)). Un `400` dice el campo, como en I1 (RNF-16).
- Sin caché: el cambio se ve sin publicar de nuevo (RF-37) y es una sola fila (RNF-26).

### 4.3 Pantalla

- `/admin/configuracion`, con su entrada en el menú solo para el `ADMIN`. La protección real es el `403` de la API.
- Un formulario con nombre, WhatsApp y dirección, cargado desde el `GET`.
- El error de guardar sale dentro del formulario, junto al campo, y no detrás de nada (lección del modal de Usuarios en BSM-17). Al guardar, un aviso corto confirma el cambio, sin animación propia: el Anexo C no la tiene.
- Usa `shared/ui`; BSM-19 la cambia por herencia (D50(9)).
- El dueño aprueba su boceto en el tramo B, junto con el de la landing y el del login.

## 5. Casos borde

- **WhatsApp vacío o dirección vacía:** se guardan como vacíos y el `GET` los devuelve en `null`. Lo que se oculta lo decide la landing de BSM-19.
- **WhatsApp con espacios, con `+57` o de 7 dígitos:** `400` con el campo. La pantalla explica el formato («10 dígitos, sin el 57»).
- **Texto con `<script>` o comillas:** se guarda tal cual, porque la consulta va con parámetros (RNF-16), y Angular lo muestra sin interpretarlo.
- **Token inválido en el `GET` público:** sigue sin sesión y responde `200` (spec de I1, 4.1).
- **Dos `ADMIN` guardan a la vez:** gana el último. Sin bloqueo: una fila y tres usuarios (RNF-26).

## 6. Criterios de aceptación (sí o no)

En este documento:

- **CA1.** Cada pieza cita su requisito o decisión.
- **CA2.** Sin datos reales; no contradice el análisis ni `AGENTS.md`.
- **CA3.** Una página (D38, D40).

Antes de programar:

- **CA4.** El dueño aprobó el boceto de Configuración a 360 px y en escritorio, junto con el de la landing y el del login.
- **CA5.** El dueño aprobó el contenido de `V2__negocio.sql`.

Al programar:

- **CA6.** CS-11 con MockMvc: el `GET` sin token da `200` con solo los tres campos; el `PUT` da `401` sin token y `403` con `OPERATOR`; el `ADMIN` guarda y el siguiente `GET` trae el valor nuevo; `POST` y `DELETE` sobre la ruta pública dan `401` o `405`.
- **CA7.** Un WhatsApp mal formado, un nombre vacío y una dirección de más de 160 caracteres dan `400` con el campo.
- **CA8.** La prueba de `401` de todas las rutas de `/api/` sigue en verde, cubre `PUT /api/negocio` y excluye solo el login y `GET /api/public/negocio`. La prueba unitaria de `Permisos` cubre `CONFIGURACION`.
- **CA9.** Las pruebas usan datos ficticios; `git grep` no encuentra en el diff un número de celular ni una dirección que no sean de prueba.
- **CA10.** `clean verify`, `lint` y `build` en verde; la pantalla vista a 360 px con emulación de dispositivo y en escritorio, con el `400` y el guardado.
- **CA11.** `API.md` y `DICCIONARIO_DATOS.md` al día; `EXPLICACION_SISTEMA.md` cuenta la Configuración en 900 palabras o menos.

## 7. Decisiones

Del dueño: D50. Siguen D29, D41, D43(1) y D48(1). Las de la IA, en `docs/decisiones.md`, BSM-18.
