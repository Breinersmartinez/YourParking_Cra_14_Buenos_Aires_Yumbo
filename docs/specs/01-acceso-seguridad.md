# Acceso y seguridad mínima: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** v0.5 · 2026-12-11 · spec de I1 (BSM-17) · con las respuestas del dueño (D48); la CSP nombra el `onload` del build (paso 6); citas corregidas tras la validación
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.35 y [`00-arquitectura.md`](./00-arquitectura.md) v0.4.

## 1. Resumen

Entra solo un usuario activo con token vigente; cada endpoint consulta un único punto de permisos; el login resiste fuerza bruta y producción no expone de más (RF-24, RF-32, RNF-13 a RNF-19).

## 2. Objetivos

- **AS1.** Sin token válido, `401`; sin permiso, `403` (RF-32, RN-20).
- **AS2.** Roles `ADMIN` y `OPERATOR`, y un punto de verificación que I9 conecta a la matriz (RF-24, RF-33); CS-01 a CS-06 y CS-08 en verde.

## 3. Fuera de alcance

Matriz y roles editables (RF-33, RF-34: I9); `V2` sobre el CHECK de `ROL` (D48(4)); renovar el token; WAF y límite general de tasa (D22, D23); CS-07, hasta el primer listado ordenado (D48(6)); `.github/workflows/`.

## 4. Diseño

### 4.1 Login y token

- Clave mala, usuario inexistente o desactivado: `401` «Credenciales inválidas», sin decir cuál (RF-32, RNF-11).
- JWT de 12 h, en `JWT_VENCIMIENTO_HORAS` (D48(2)); sigue en `localStorage` (D21, R15).
- El filtro descarta el token vencido, mal firmado o de un desactivado: en ruta pública sigue sin sesión, en protegida da `401` (RF-32).

### 4.2 Roles y permisos

- El enum queda en `ADMIN` y `OPERATOR`, en backend y frontend (RF-24).
- Cada endpoint llama a un solo punto, `puede(módulo, acción)`, con `VER`, `CREAR`, `ACTUALIZAR` y `ELIMINAR` (RF-33). `ADMIN` puede todo; para `OPERATOR`, una tabla fija (D48(1)):

| Módulo | `OPERATOR` |
|---|---|
| motos | `VER`, `CREAR`, `ACTUALIZAR` |
| tarifas, planes | `VER` |
| usuarios | solo su perfil (`/me` y su `PUT`) |

- Solo módulos con endpoints; cada incremento suma el suyo (RNF-28).
- `POST /api/auth/register` pide `usuarios:CREAR` y guarda el rol pedido (D44(7)); vuelve el botón «Nuevo usuario» (D44(8)).
- Sin `V2`: el CHECK de `V1` admite cinco roles hasta I9; solo el código escribe el rol (D48(4)).

### 4.3 Límite de intentos

- Solo `POST /api/auth/login` (D22). Desde el sexto fallido de una IP en 1 minuto, `429` con `Retry-After`, aun con la clave correcta, hasta cerrar la ventana. Tope en `LOGIN_INTENTOS_POR_MINUTO`, 5 por omisión (RNF-13).
- IP: la **última** entrada de `X-Forwarded-For`, o la de la conexión (R16). El filtro de Spring de 4.5 oculta esa cabecera y usa la primera entrada: el limitador la lee antes.
- Contadores en memoria con expiración y tope de 10.000 IP (salen los más viejos), sin dependencia (RNF-26).

### 4.4 CORS

- `CORS_ORIGENES`, obligatoria y sin valor por omisión: en Heroku, solo el dominio de producción, sin vistas previas (D48(3)); en local, `localhost` desde `run.sh` y el compose (RNF-15).
- Métodos `GET`, `POST`, `PUT`, `PATCH` y `OPTIONS`; cabeceras `Authorization` y `Content-Type`; expone `Retry-After`; sin credenciales; salen los cinco `@CrossOrigin("*")` (RNF-15).

### 4.5 Cabeceras

- API: `server.forward-headers-strategy=framework`, HSTS de 1 año sin `includeSubDomains` ni `preload`, y `nosniff` (RNF-17).
- `frontend/vercel.json`: `nosniff`, `Referrer-Policy` y CSP con `frame-ancestors 'none'` y `connect-src` solo hacia la API. El script del tema entra por su hash, y el `onload` que el build pone al CSS, por `'unsafe-hashes'` y su hash: sin él, el CSS no carga. `style-src` lleva `'unsafe-inline'` por los estilos de Angular (RNF-17, R15).

### 4.6 Entrada

- `spring-boot-starter-validation` y `@Valid` en cada `@RequestBody`; el error da `400` con el campo, sin traza (RNF-16).
- En los archivos tocados, las `RuntimeException` genéricas pasan a excepciones con su código (AGENTS.md).

### 4.7 Superficie en producción

- `application-prod.properties`: sin Swagger ni OpenAPI, `actuator` solo con `health` sin detalles, `show-sql=false` (RNF-19). Sale `hibernate.dialect` (BSM-06).
- El dueño pone `SPRING_PROFILES_ACTIVE=prod` en Heroku antes de la release; si falta, nada avisa: CS-08 se mira allí (D48(5)).

### 4.8 Frontend

El interceptor no manda el token a `/api/auth/login`; ante un `401` borra la sesión y lleva a `/login`. El login muestra el `401` y el `429` con los segundos de espera (RF-32, RNF-13).

## 5. Casos borde

- **Falta `CORS_ORIGENES`:** la API no arranca y el CD no la promueve (RNF-15).
- **Producción con un rol viejo:** ese usuario no entraría; antes de la release, el dueño consulta los roles (D48(4)).

## 6. Criterios de aceptación (sí o no)

En este documento:

- **CA1.** Cada pieza cita su requisito o decisión.
- **CA2.** Sin claves ni datos reales; no contradice el análisis ni `AGENTS.md`.
- **CA3.** Una página (D38, D40).

Al programar:

- **CA4.** Prueba por endpoint sin token: `401`. Un `OPERATOR` recibe `403` en `PUT /api/rates/{id}` y en `register`; un `ADMIN` pasa.
- **CA5.** Clave incorrecta, token vencido y usuario desactivado dan `401` (RNF-11).
- **CA6.** CS-01 a CS-06 y CS-08 en verde con MockMvc; CS-08 con el perfil `prod`.
- **CA7.** Pruebas unitarias del punto de verificación (cada celda de 4.2), del limitador (ventana, `Retry-After`, tope) y de la IP.
- **CA8.** Sin resultados: `@CrossOrigin`; `hasRole` o `hasAnyRole` fuera del punto; `SUPERVISOR|VIGILANTE` en `backend/src/main/java` y `frontend/src`; `@RequestBody` sin `@Valid`.
- **CA9.** `clean verify`, `lint` y `build` en verde; login y «Nuevo usuario» vistos a 360 px con emulación y en escritorio.
- **CA10.** En la vista previa del PR, `curl -sI` muestra las cabeceras de 4.5. Tras la release, en Heroku: HSTS y `nosniff`, CS-08 con `curl`, y el preflight de CS-04 desde producción y desde una vista previa.
- **CA11.** `EXPLICACION_SISTEMA.md` cuenta I1 en 900 palabras o menos; `API.md`, `DEPLOYMENT.md` y `.env.example` al día.

## 7. Decisiones

Del dueño: D48. Siguen D21 a D23, D34 y D44(7) y (8). Las de la IA, en `docs/decisiones.md`, BSM-17.
