# Arquitectura: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** borrador v0.5 · 2026-12-21 · spec de I0 · rama `docs/BSM_01_SPEC_ARQUITECTURA` · la carpeta de los casos de uso es `casosdeuso`, como en el código (D58(13)) · corrige la validación 3
**Depende de:** [`ANALISIS_REQUISITOS.md`](../ANALISIS_REQUISITOS.md) v0.24 y [`PLAN_DESARROLLO.md`](../PLAN_DESARROLLO.md) v0.22.

## 1. Resumen

Tres piezas: frontend, API y base de datos (P10). En la API, solo el módulo de cuenta (cargos, pagos, saldo y precios), que tiene las reglas de dinero, usa arquitectura limpia ligera; clientes, motos y configuración van en capas simples (D32). El detalle, en la spec de cada incremento.

## 2. Objetivos

- **AR1.** Las reglas de dinero se prueban sin Spring ni base de datos (RNF-23).
- **AR2.** Con el servidor despierto, API en menos de 300 ms (p95) y pantalla principal en menos de 2 s; valores propuestos (RNF-24).
- **AR3.** Abrir la app otra vez no duplica cargos (RNF-25).
- **AR4.** Solo la seguridad necesaria, verificada en el backend; diseño en la spec de I1 (RNF-13 a RNF-19, RN-20).
- **AR5.** Se explica con el dibujo y nada sobra (RNF-26, RNF-28).

## 3. Fuera de alcance

Microservicios, colas y caché distribuida (RNF-26); módulos Maven, mapeos entre capas en los CRUD e interfaces de una sola implementación sin motivo (RNF-23); Keycloak (D20), WAF (D23), Mercado Pago (D33) y LLM (D8); correo, reservas e incidentes (análisis, sección 10); alta disponibilidad (RNF-05); idempotencia de pagos (D34, D39(8)).

## 4. Diseño

### 4.1 Las seis cajas

```
Navegador ── descarga la app ──► ┌──────────────────┐
    │                            │ 1. Frontend      │
    │ HTTPS + JWT                │ Angular · Vercel │
    │                            │ P18 · D31        │
    ▼                            └──────────────────┘
┌─────────────────────────────────────────────────────────────┐
│ 2. API · Spring Boot en Heroku · P10 · RNF-08               │
│ ┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐ │
│ │ 3. Cuenta       │ │ 4. CRUD         │ │ 5. Seguridad    │ │
│ │ cargos, pagos,  │ │ clientes, motos │ │ JWT y permisos  │ │
│ │ saldo, precios  │ │ configuración   │ │ RF-32 · RN-20   │ │
│ │ D32 · RNF-23    │ │ D32 · RNF-26    │ │ límite: RNF-13  │ │
│ └─────────────────┘ └─────────────────┘ └─────────────────┘ │
└──────────────────────────────┬──────────────────────────────┘
                               ▼
                     ┌───────────────────┐
                     │ 6. Base de datos  │
                     │ PostgreSQL · Neon │
                     │ P10 · RNF-25      │
                     └───────────────────┘
```

Vercel solo entrega la app; el navegador llama la API directamente (RNF-17).

### 4.2 Módulo de cuenta

- `cuenta/dominio`: solo el JDK, sin Spring, JPA ni Jackson (RNF-23) ni Lombok (D39(1)); recibe el reloj de `America/Bogota` (RN-14).
- `cuenta/casosdeuso`: casos de uso y un solo puerto, el repositorio, porque la base es la única frontera real (RNF-23, D39(2)).
- `cuenta/adaptadores`: controlador, DTO con `@Valid` (RNF-16, D39(1)) y persistencia JPA (D32).
- Saldo y estado se calculan; no se guarda qué pago cubrió cada cargo (RN-06; análisis, sección 9).
- Los informes PDF reciben los objetos que calcula la cuenta y no recalculan saldos; su lugar se fija en la spec de I5 (D15, RNF-12).
- ArchUnit vigila la regla desde I3 (RNF-23). El resto del backend conserva sus capas sin renombrar en masa; `TestRest/` sale en la poda (D7, D39(11)).

### 4.3 Latencia y resiliencia

- Saldos en código, número fijo de consultas en el cuaderno digital e índices en cargos y pagos (RNF-24, D15).
- Caché de 60 s en las tarifas públicas (RF-35) y aviso «Despertando el servidor…» (RNF-10).
- Los cargos omitidos se generan antes de mostrar saldos (D12, D39(3)).
- Cargo único por moto y fecha de ciclo, con restricción en la base (RNF-25, D39(7)).
- Pago y anulación en una transacción, y reintento solo en lecturas (RNF-25).
- La espera de conexión cubre el despertar de Neon, que se apaga tras 5 minutos sin uso (`PLANIFICACION.md`, 5.1); su valor se mide (RNF-25, D39(6)).
- Migraciones versionadas (R5) y respaldo semanal restaurado antes del piloto (RF-26).
- La memoria del dyno (0,5 GB) se mide antes de I5 (RNF-08; `PLANIFICACION.md`, 6.1).

### 4.4 Dependencias del backend (con aprobación)

- **Quitar en I0:** `sdk-java` con su exclusión de `maven-javadoc-plugin` (D33), `spring-boot-starter-mail` (análisis, sección 10; D39(13)), `micrometer-registry-prometheus` (RNF-19, D39(10)) y `spring-boot-starter-data-jdbc`, sin uso: los 11 repositorios son JPA (D39(12)).
- **Agregar:** Flyway en I0 (R5, D39(4)), `spring-boot-starter-validation` en I1 (RNF-16), ArchUnit en I3 (RNF-23) y JasperReports en I5 (RNF-12).
- **Conservar:** web, security, data-jpa, postgresql y jjwt (RF-32, P10); actuator solo con `health` y springdoc apagado en `prod` (RNF-19); test, h2 y jacoco (RNF-09); Lombok fuera del dominio (D39(1)).

## 5. Casos borde

- **Dyno y base dormidos:** aviso de espera; si la carga falla, recargar no duplica cargos (RNF-10, RNF-25).
- **Dos pestañas generan cargos a la vez:** la base rechaza el duplicado (RNF-25, CD-22).
- **Entrar directo a deudores o a un PDF:** antes se generan los cargos omitidos (D12, D39(3)).
- **La base no responde:** 503 con mensaje claro, sin escrituras a medias (RNF-25, D39(5)).
- **Doble toque al pagar:** el botón se desactiva mientras envía; un duplicado se anula (RN-10, D39(8)).

## 6. Criterios de aceptación (sí o no)

En este documento:

- **CA1.** Diagrama de seis cajas o menos y 64 columnas o menos.
- **CA2.** Cada caja, objetivo, regla, mecanismo, dependencia y caso borde cita en su línea su requisito, pregunta (P) o decisión.
- **CA3.** Dice qué módulo usa arquitectura limpia, cuáles no y su regla de dependencia.
- **CA4.** Los mecanismos son concretos y los valores sin medir lo dicen.
- **CA5.** Lo que no se hace está escrito y nada contradice el análisis v0.24, el plan v0.22 ni `AGENTS.md`.
- **CA6.** Sin nombres, teléfonos ni direcciones reales.
- **CA7.** Cada decisión propia de esta spec cita su número `D39(n)`, y cada número citado existe en D39.
- **CA8.** Cabe en una página según la medida de RNF-26.

Después:

- **CA9.** Antes de cerrar I0, quien programa explica el diagrama y alguien de la familia explica `EXPLICACION_SISTEMA.md` (RNF-26).
- **CA10.** En código: poda sin Mercado Pago ni correo (I0), test de arquitectura (I3), consultas fijas y cargo repetido rechazado (I4), y casos dorados según la sección 5 del plan (hasta I8; CD-21 en I10).

## 7. Decisiones

Tomadas: D7, D8, D12, D15, D20, D23 y D32 a D39. D39 recoge las trece decisiones de esta spec, confirmadas por el dueño el 2026-11-23; entre ellas, `docs/ARQUITECTURA.md` pasa a `docs/legado/` en la poda, con sus tres enlaces (D39(9)). No quedan propuestas pendientes.
