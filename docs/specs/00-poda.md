# Poda de I0: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** borrador v0.1 · 2026-11-24 · spec de I0 · rama `chore/BSM_04_PODA` · propuestas E1 a E7 sin confirmar
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.28, [`PLAN_DESARROLLO.md`](../PLAN_DESARROLLO.md) v0.22, [`00-arquitectura.md`](./00-arquitectura.md) v0.4 y [`00-esquemas-bd.md`](./00-esquemas-bd.md) v0.3.

## 1. Resumen

Quitar lo que no pertenece a la v1, para que solo quede lo que se va a adaptar (D7, D34). Lo que se reemplaza en un incremento posterior se queda hasta entonces, salvo si depende de algo que sale (D44(1), D44(2)).

## 2. Objetivos

- **PO1.** Menos código y menos superficie: sin módulos, dependencias ni variables fuera de la v1 (D7; análisis, sección 10).
- **PO2.** La app arranca, compila y pasa sus pruebas después de cada paso (RNF-09).
- **PO3.** La landing publicada no muestra nada inventado (RF-36, RNF-21).
- **PO4.** Lo quitado se recupera con la etiqueta `legacy-generic` (D7).

## 3. Fuera de alcance

Esquemas, roles, Flyway, `db/parking_management.sql` y las tablas viejas: plan de esquemas (D43(8), D43(9)). Seguridad de I1 (RNF-13 a RNF-19), salvo la ruta de prometheus (E3). Diseño y datos reales de la landing (I2; RF-36, RF-37). Reemplazar tarifas, suscripciones, vehículos y usuarios (I3, I4). La prueba de carga del contexto, las pruebas de skills y la licencia (otras piezas de I0; plan, sección 5).

## 4. Diseño

### 4.1 Qué sale y qué se queda

| Pieza | Decisión | Por qué |
|-------|----------|---------|
| Niveles, zonas y espacios (`Level`, `Zone`, `Space`) | Sale | Patio sin espacios asignados (análisis, sección 5) |
| Reservas e incidentes | Sale | Fuera de la v1 (análisis, sección 10) |
| `Ticket` y `Payment` | Sale | Dependen de `Space`; los reemplazan `Visita` (I7) y `Pago` (I4) (D44(2)) |
| Mercado Pago: clases, DTO de `paymentsDTO`, `sdk-java` con su exclusión, propiedades | Sale | D33 |
| Correo: `MailConfig`, `starter-mail`, el envío en `AuthService`, propiedades | Sale | Análisis, sección 10; D39(13); E4 |
| Prometheus y Grafana: `micrometer-registry-prometheus`, `metrics/`, servicios y volúmenes del compose, objetivos del `Makefile` | Sale | D39(10) |
| `spring-boot-starter-data-jdbc` | Sale | D39(12) |
| `TestRest/` y `keycloak/` | Sale | D39(11), D20 |
| Portal de clientes: `client-layout`, `client-dashboard` y `chatbot` | Sale | Portal y chatbot fuera de la v1 (análisis, sección 10; D8) |
| Páginas de espacios, niveles, tickets, reservas, incidentes y pagos, con rutas, menús, íconos, tipos de `core/models.ts` y `enums.ts` y métodos de `api.service.ts` | Sale | Siguen a su módulo del backend |
| `Rate`, `Subscription`, `Vehicle`, `User` y sus páginas | Se queda | Hasta su reemplazo en I3 e I4 (D44(1)) |

Cada borrado se aprueba aparte (AGENTS.md).

### 4.2 Lo que cambia sin salir

- `AuthService` registra igual, sin correo de bienvenida (E4).
- `SecurityConfig` solo pierde `/actuator/prometheus`, y `application.properties` deja de exponer `prometheus` (E3).
- Los workflows `deploy.yml` y `deploy-stack.yml` pierden `USER_NAME_MAIL`, `APP_PASSWORD` y `ACCESS_TOKEN`, con aprobación (D44(3)).
- La raíz del sitio muestra un aviso de una frase y el botón «Ingresar», que lleva a `/login`; sin precios, contacto, testimonios, funciones ni animación (D44(4), E7; Anexo C). Salen `landing-data.ts` y las secciones de funciones, tarifas, testimonios y flujo.
- Documentos: `docs/ARQUITECTURA.md` pasa a `docs/legado/` con sus 3 enlaces (D39(9)); `docs/METRICAS.md` también (E5). En los demás se quitan las secciones de lo que salió, sin reescribir el resto (E6).

### 4.3 Antes de borrar

La etiqueta `legacy-generic` se crea sobre el último commit de `develop` anterior a la poda y se sube con aprobación (D7, E1). Spec, plan y código van en `chore/BSM_04_PODA` y un solo PR (D37, E2).

## 5. Casos borde

- **Algo que se queda usa algo que sale:** se detiene el paso y se pregunta, como con `Ticket` (D44(2)).
- **`RateService.calculateCost` queda sin `Ticket`:** se queda, porque lo usa el endpoint de tarifas hasta I3 (D44(1)).
- **Una URL vieja del frontend** (`/admin/espacios`, `/portal`): la regla `**` la lleva a la raíz.
- **Tablas sin entidad en Docker o Neon:** quedan hasta el plan de esquemas; hoy Hibernate no valida el esquema (D43(8)).
- **Variables que sobran en Heroku** (`ACCESS_TOKEN`, correo): las quita el dueño a mano después de desplegar (D44(3)).

## 6. Criterios de aceptación (sí o no)

En este documento:

- **CA1.** Cada pieza, cambio y caso borde cita su requisito, decisión o propuesta.
- **CA2.** No contradice el análisis v0.28, el plan v0.22, `00-arquitectura.md`, `00-esquemas-bd.md` ni `AGENTS.md`.
- **CA3.** Una página (RNF-26; D38, D40); cada E(n) se confirma o descarta antes de programar.

Al programar:

- **CA4.** `./mvnw -B verify`, `npm run lint` y `npm run build` en verde al cerrar cada paso.
- **CA5.** Sobre `backend/src`, `frontend/src`, `.github`, `docker-compose.yml`, `Makefile` y `backend/pom.xml`, `grep -rniE 'mercado|meli\.|ACCESS_TOKEN|spring\.mail|JavaMailSender|prometheus|grafana|keycloak|chatbot'` y `grep -rnE 'Reservation|Incident|Ticket|Payment|\bSpace\b|\bLevel\b|\bZone\b'` no devuelven nada sin justificar en el PR.
- **CA6.** `git ls-remote --tags origin legacy-generic` apunta al commit de 4.3.
- **CA7.** A 360 px y en escritorio, la raíz muestra solo la frase y «Ingresar»; no existe `landing-data.ts` ni hay enlaces `#` en `frontend/src/app/landing/`.
- **CA8.** `docs/ARQUITECTURA.md` y `docs/METRICAS.md` están en `docs/legado/` y ningún enlace apunta a su ruta vieja.
- **CA9.** La búsqueda de RNF-28 en los archivos tocados no deja resultados sin justificar (plan, sección 5).
- **CA10.** Desplegada, la landing ya no muestra datos inventados (plan, sección 5).

## 7. Decisiones

Tomadas: D7, D8, D20, D33, D34, D37, D39(9) a D39(13), D43(8), D43(9) y D44, del dueño (2026-11-23). Propuestas de la IA sin confirmar: E1 a E7, cada una en su línea; E7 es el texto del aviso: «Parqueadero de motos. Muy pronto, más información.».
