# Referencia de la API REST

Base URL (local): `http://localhost:8080`

Todas las rutas, salvo el login y las de `/api/public/` con `GET`, requieren la cabecera:

```
Authorization: Bearer <jwt>
```

Formato de cuerpo y respuestas: `application/json`.

## Acceso

- **Token:** lo da el login y vence a las `JWT_VENCIMIENTO_HORAS` (12 por omisión, D48(2)). Un token vencido, mal firmado o de un usuario desactivado responde `401`.
- **Permisos:** cada ruta pide un permiso `módulo:acción` (columna «Permiso»). `ADMIN` los tiene todos; `OPERATOR` tiene `motos:VER`, `motos:CREAR`, `motos:ACTUALIZAR`, `tarifas:VER` y `planes:VER` (D48(1)). Sin el permiso, `403`.
- **CORS:** solo los orígenes de `CORS_ORIGENES`, sin cookies. Las vistas previas de Vercel no están en la lista (D48(3)).

## Errores

| Código | Cuándo | Cuerpo |
| ------ | ------ | ------ |
| 400 | Un dato no pasa la validación o el cuerpo no se puede leer | `{ "message": "Datos inválidos", "campos": { "<campo>": "<motivo>" } }` |
| 401 | Sin token, token no válido o credenciales incorrectas | `{ "message": "Credenciales inválidas" }` en el login; vacío en las demás rutas |
| 403 | El usuario no tiene el permiso de la ruta | El error estándar de Spring (`status`, `error`, `path`), sin traza |
| 409 | El correo o la identificación ya están registrados | `{ "message": "El email ya está registrado" }` |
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

## Vehículos

| Método | Endpoint | Permiso | Descripción |
| ------ | -------- | ------- | ----------- |
| GET | `/api/vehicles` | `motos:VER` | Lista vehículos. |
| GET | `/api/vehicles/{plate}` | `motos:VER` | Obtiene por placa; `404` si no existe. |
| GET | `/api/vehicles/owner/{idCard}` | `motos:VER` | Vehículos de un propietario. |
| POST | `/api/vehicles` | `motos:CREAR` | Registra un vehículo. |
| PUT | `/api/vehicles/{plate}` | `motos:ACTUALIZAR` | Actualiza un vehículo. |

## Tarifas

| Método | Endpoint | Permiso | Descripción |
| ------ | -------- | ------- | ----------- |
| GET | `/api/rates` | `tarifas:VER` | Lista tarifas. |
| GET | `/api/rates/{id}` | `tarifas:VER` | Obtiene una tarifa. |
| GET | `/api/rates/calculate?tipoVehiculo=&entry=&exit=` | `tarifas:VER` | Calcula el costo según tipo y horario. |
| POST | `/api/rates` | `tarifas:CREAR` | Crea una tarifa. |
| PUT | `/api/rates/{id}` | `tarifas:ACTUALIZAR` | Actualiza una tarifa. |

## Suscripciones (planes)

| Método | Endpoint | Permiso | Descripción |
| ------ | -------- | ------- | ----------- |
| GET | `/api/subscriptions` | `planes:VER` | Lista suscripciones. |
| GET | `/api/subscriptions/{id}` | `planes:VER` | Obtiene una suscripción. |
| GET | `/api/subscriptions/user/{idCard}` | `planes:VER` | Suscripciones de un usuario. |
| POST | `/api/subscriptions` | `planes:CREAR` | Crea una suscripción. |
| PATCH | `/api/subscriptions/{id}/state?estado={estado}` | `planes:ACTUALIZAR` | Cambia el estado (`ACTIVO`, `VENCIDO`, `CANCELADO`). |

## Negocio

| Método | Endpoint | Permiso | Descripción |
| ------ | -------- | ------- | ----------- |
| GET | `/api/public/negocio` | ninguno | Devuelve `{ nombre, whatsapp, direccion }` para la página pública (RF-37, CS-11). Sin token; un token vencido no cambia la respuesta. Los dos últimos pueden venir en `null`. |
| PUT | `/api/negocio` | `configuracion:ACTUALIZAR` | Cambia los tres datos y devuelve lo guardado. `nombre` obligatorio, hasta 80 caracteres; `whatsapp`, 10 dígitos que empiezan por 3, sin el 57; `direccion`, hasta 160. Un texto vacío se guarda como `null`. Solo el `ADMIN` (D50(5)). |

Sobre `/api/public/negocio`, `POST`, `PUT` y `DELETE` piden sesión y responden `401` sin token.

## Rutas técnicas

- `GET /actuator/health`: pública; con el perfil `prod`, sin detalles.
- Swagger (`/swagger-ui.html`) y OpenAPI (`/v3/api-docs`): solo fuera de producción. Con el perfil `prod` responden `404` (RNF-19).

> Los endpoints que usa el frontend están en `frontend/src/app/core/services/api.service.ts`. Si se agrega uno, se actualizan ese archivo y esta referencia a la vez.
