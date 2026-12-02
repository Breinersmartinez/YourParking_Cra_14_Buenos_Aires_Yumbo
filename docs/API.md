# 🌐 Referencia de la API REST

Base URL (local): `http://localhost:8080`

Todas las rutas protegidas requieren la cabecera:

```
Authorization: Bearer <jwt>
```

Formato de cuerpo y respuestas: `application/json`.

---

## Autenticación

| Método | Endpoint | Descripción |
| ------ | -------- | ----------- |
| POST | `/api/auth/login` | Inicia sesión con `{ email, password }`. Devuelve token + datos de usuario. |
| POST | `/api/auth/register` | Registra un usuario; solo lo usa el `ADMIN` (D44(7)). |

---

## Usuarios

| Método | Endpoint | Descripción |
| ------ | -------- | ----------- |
| GET | `/api/users` | Lista todos los usuarios. |
| GET | `/api/users/me` | Datos del usuario autenticado (se usa para obtener `idCard` tras login). |
| GET | `/api/users/{idCard}` | Obtiene un usuario por documento. |
| GET | `/api/users/active` | Lista usuarios activos. |
| GET | `/api/users/role/{role}` | Lista usuarios por rol (`ADMIN`, `OPERATOR`, `SUPERVISOR`, `VIGILANTE`, `USER`). |
| PUT | `/api/users/{idCard}` | Actualiza un usuario. |
| DELETE | `/api/users/{idCard}` | Elimina un usuario. |
| PATCH | `/api/users/{idCard}/activate` | Activa un usuario. |
| PATCH | `/api/users/{idCard}/deactivate` | Desactiva un usuario. |

---

## Vehículos

| Método | Endpoint | Descripción |
| ------ | -------- | ----------- |
| GET | `/api/vehicles` | Lista vehículos. |
| GET | `/api/vehicles/{plate}` | Obtiene por placa. |
| GET | `/api/vehicles/owner/{idCard}` | Vehículos de un propietario. |
| POST | `/api/vehicles` | Registra un vehículo. |
| DELETE | `/api/vehicles/{plate}` | Elimina un vehículo. |

---

## Tarifas

| Método | Endpoint | Descripción |
| ------ | -------- | ----------- |
| GET | `/api/rates` | Lista tarifas. |
| GET | `/api/rates/{id}` | Obtiene una tarifa. |
| GET | `/api/rates/calculate?tipoVehiculo=&entry=&exit=` | Calcula el costo según tipo y horario. |
| POST | `/api/rates` | Crea una tarifa. |
| PUT | `/api/rates/{id}` | Actualiza una tarifa. |
| DELETE | `/api/rates/{id}` | Elimina una tarifa. |

---

## Suscripciones (Abonos)

| Método | Endpoint | Descripción |
| ------ | -------- | ----------- |
| GET | `/api/subscriptions` | Lista suscripciones. |
| GET | `/api/subscriptions/{id}` | Obtiene una suscripción. |
| GET | `/api/subscriptions/user/{idCard}` | Suscripciones de un usuario. |
| POST | `/api/subscriptions` | Crea una suscripción. |
| PATCH | `/api/subscriptions/{id}/state?estado={estado}` | Cambia el estado (`ACTIVO`, `VENCIDO`, `CANCELADO`). |
| DELETE | `/api/subscriptions/{id}` | Elimina una suscripción. |

---

> **Nota:** esta referencia replica los endpoints declarados en `frontend/src/services/index.js`. Si se agrega un endpoint nuevo, conviene actualizar ese archivo y esta documentación a la vez.
