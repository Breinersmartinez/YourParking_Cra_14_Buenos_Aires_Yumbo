# Poda de I0: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** borrador v0.5 · 2026-11-24 · spec de I0 · rama `chore/BSM_04_PODA` · corrige la validación 4; sin propuestas pendientes
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.31, [`PLAN_DESARROLLO.md`](../PLAN_DESARROLLO.md) v0.22, [`00-arquitectura.md`](./00-arquitectura.md) v0.4 y [`00-esquemas-bd.md`](./00-esquemas-bd.md) v0.3.

## 1. Resumen

Quitar lo que no es de la v1 (D7, D34); lo que se reemplaza después se queda, salvo si depende de algo que sale (D44(1), D44(2)).

## 2. Objetivos

- **PO1.** Nada fuera de la v1 (D7; análisis, sección 10).
- **PO2.** Compila y pasa las pruebas tras cada paso (RNF-09).
- **PO3.** La landing no muestra nada inventado (RF-36, RNF-21).
- **PO4.** Lo quitado se recupera con `legacy-generic` (D7).

## 3. Fuera de alcance

- La base, Flyway y `db/parking_management.sql`: plan de esquemas (D42(5), D43(8), D43(9)).
- Seguridad de I1, salvo prometheus y el registro (RNF-13 a RNF-19; D45(3), D44(7)); el alta con permiso (RF-24, RF-33).
- La landing real (I2; RF-36, RF-37) y los reemplazos de I3 e I4.
- El alcance `metrics` de `labeler.yml`, `pr-hygiene.yml`, la plantilla de PR y `CONTRIBUTING.md`: cambio de CI aparte (D37, D45(8)).
- Contexto, skills y licencia: otras piezas de I0 (plan, sección 5).

## 4. Diseño

### 4.1 Qué sale y qué se queda

| Pieza | Decisión | Por qué |
|-------|----------|---------|
| Niveles, zonas y espacios (`Level`, `Zone`, `Space`) | Sale | Patio sin espacios asignados (análisis, sección 5) |
| Reservas e incidentes | Sale | Análisis, sección 10 |
| `Ticket` y `Payment` | Sale | Dependen de `Space`; los reemplazan `Visita` (I7) y `Pago` (I4) (D44(2)) |
| Mercado Pago: clases, DTO de `paymentsDTO`, `sdk-java` con su exclusión, propiedades | Sale | D33 |
| Correo: `MailConfig`, `starter-mail`, el envío en `AuthService`, propiedades | Sale | Análisis, sección 10; D39(13); D45(4) |
| Sus variables en el compose, `.env.example` y `run.sh`, y `applicationPropiertires.md` | Sale | D33; análisis, sección 10 |
| Prometheus y Grafana: dependencia, propiedades, `metrics/` y lo suyo en compose, `.env.example`, `run.sh` y `Makefile` | Sale | Análisis, sección 5; D39(10) |
| `spring-boot-starter-data-jdbc` | Sale | D39(12) |
| `TestRest/` y `keycloak/` | Sale | D39(11), D20 |
| Portal de clientes: `client-layout`, `client-dashboard` y `chatbot` | Sale | Análisis, sección 10; D8 |
| Página `/signup` y su enlace en el login; el login lleva a todos a `/admin` | Sale | D44(5) |
| Panel `admin-dashboard`; `/admin` abre la página de clientes | Sale | D44(6) |
| Botón «Nuevo usuario», que ya falla | Sale | D44(8) |
| Páginas de lo que sale, con rutas, menús, íconos, estados de `badge.component.ts`, tipos de `core/` y métodos de `api.service.ts` | Sale | D44(2); análisis, secciones 5 y 10 |
| Lo que queda sin uso: componentes, tipos y métodos que nombra CA5, e imágenes de `assets/` | Sale | RNF-28 |
| `Rate`, `Subscription`, `Vehicle`, `User` y sus páginas | Se queda | Hasta su reemplazo en I3 e I4 (D44(1)) |

Cada borrado se aprueba aparte (AGENTS.md).

### 4.2 Lo que cambia sin salir

- `POST /api/auth/register` exige `ADMIN` (regla antes de los dos `permitAll` de `/api/auth/**`) y registra sin correo (D44(7), D45(4)).
- `SecurityConfig` pierde `/actuator/prometheus` (D45(3)); `application.properties` deja de exponer y exportar `prometheus` (D39(10)).
- `deploy.yml` y `deploy-stack.yml` pierden `USER_NAME_MAIL`, `APP_PASSWORD` y `ACCESS_TOKEN`, con aprobación (D44(3)).
- La raíz queda en un aviso y el botón «Ingresar» hacia `/login` (D44(4), D45(7)), sin animación hasta I2 (plan, sección 5; Anexo C). Sale el resto de `landing/` y `landing-data.ts` (D44(4)).
- `docs/ARQUITECTURA.md` (con sus 3 enlaces) y `docs/METRICAS.md` pasan a `docs/legado/` (D39(9), D45(5)); en los demás docs se quitan las secciones de lo que salió (D45(6)).

### 4.3 Antes de borrar

`legacy-generic` va sobre el último commit de `develop` anterior a la poda y se sube con aprobación (D7, D45(1)); todo va en `chore/BSM_04_PODA` y un PR (D37, D45(2)).

## 5. Casos borde

- **Algo que se queda usa algo que sale:** el paso se detiene y se pregunta (AGENTS.md).
- **`RateService.calculateCost` sin `Ticket`:** se queda: lo usa el endpoint de tarifas (D44(1)).
- **URL vieja** (`/admin/espacios`, `/portal`, `/signup`): la regla `**` la lleva a la raíz (RNF-26).
- **Base sin `ADMIN`:** el primero se crea a mano hasta I1 (D44(7)).
- **Tablas sin entidad:** quedan hasta el plan de esquemas; Hibernate aún no valida (D43(8)).
- **Variables que sobran en Heroku:** las quita el dueño al desplegar (D33; análisis, sección 10).

## 6. Criterios de aceptación (sí o no)

En este documento:

- **CA1.** Cada pieza, cambio y caso borde cita su requisito o decisión.
- **CA2.** No contradice el análisis v0.31, el plan v0.22, las dos specs de I0 ni `AGENTS.md`.
- **CA3.** Una página (RNF-26; D38, D40).

Al programar:

- **CA4.** `./mvnw -B verify`, `npm run lint` y `npm run build` en verde al cerrar cada paso.
- **CA5.** Las comprobaciones de abajo no devuelven nada sin justificar en el PR.
- **CA6.** `git ls-remote --tags origin legacy-generic` apunta al commit de 4.3.
- **CA7.** A 360 px y en escritorio, la raíz muestra solo el aviso y «Ingresar», y `/admin` abre clientes; sin enlaces `#` en `landing/`.
- **CA8.** `docs/ARQUITECTURA.md` y `docs/METRICAS.md` están en `docs/legado/` y ningún enlace apunta a su ruta vieja.
- **CA9.** La búsqueda de RNF-28 en los archivos tocados queda justificada (plan, sección 5).
- **CA10.** Desplegada, la landing no muestra datos inventados (plan, sección 5).

```sh
grep -rnoiE 'mercado|meli\.|ACCESS_TOKEN|USER_NAME_MAIL|APP_PASSWORD|spring\.mail|JavaMailSender|prometheus|grafana|keycloak|chatbot|portal|signup|landing-data|data-jdbc|TestRest|metrics/|-metrics|METRICS_' \
  backend/src frontend/src .github docker-compose.yml Makefile backend/pom.xml .env.example run.sh
grep -rnoE 'Reservation|Incident|Ticket|Payment|AdminDashboard|ClientDashboard|\b(Space|Level|Zone)s?\b|(Space|Level|Zone)s?[A-Z][A-Za-z]*|/(espacios|niveles|tickets|reservas|incidentes|pagos)\b' \
  backend/src frontend/src .github docker-compose.yml Makefile backend/pom.xml .env.example run.sh | grep -v 'ZoneChangeDetection'
grep -rnoE 'StatCard|SpinnerComponent|formatDuration|SubscriptionType|register\(|getVehiclesByOwner|getSubscriptionsByUser|createSubscription|changeSubscriptionState|getEmail\(|getUserIdCard|setUserIdCard|Nuevo usuario' frontend/src
for d in backend/src/main/java/com/example/parking_management/TestRest keycloak metrics; do test -e "$d" && echo "sigue: $d"; done
grep -nE 'openCreate|Usuario creado' frontend/src/app/pages/users/users.component.ts
grep -n 'getUserMe' frontend/src/app/auth/login/login.component.ts
for f in frontend/public/assets/*; do grep -rqF -- "$(basename "$f")" frontend/src || echo "sin uso: $f"; done
```

## 7. Decisiones

Tomadas: D7, D8, D20, D33, D34, D37, D39, D42, D43, D44 y D45. No quedan propuestas sin confirmar.
