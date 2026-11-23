# YourParking_Cra_14_Buenos_Aires_Yumbo — el sistema en una página

> Versión 0.1 · 2026-11-23 · Cumple RNF-26 (explicable en una página). Si algo cambia en el sistema, esta página se actualiza en el mismo incremento.

## 1. Para qué sirve
Reemplaza el cuaderno del parqueadero de motos (patio de una casa en Yumbo, 25–30 motos). El cuaderno funciona porque se anota en el momento; lo que cuesta es calcular a mano cuánto debe cada cliente y acordarse de abrir cada mes. La app conserva la lógica del cuaderno y quita el cálculo y el olvido.

## 2. Quién la usa
- **Administrador:** define precios, ve quién debe, anula errores, registra pagos.
- **Operador (segunda persona de la familia):** pantalla mínima para registrar pagos y consultar saldos.
- **Clientes y visitantes:** no entran. Solo ven la página pública (nombre, tarifas, formas de pago, ubicación).

## 3. Cómo se maneja el dinero (la idea central)
Cada cliente tiene una **cuenta** con dos columnas:
- **Cargos** = lo que debe. Mensual: un cargo por mes, en su día de pago (el día que entró). Por días y visitantes: un cargo por uso.
- **Pagos** = lo que entregó. Cada pago cubre primero el cargo más antiguo.
- **Saldo** = cargos válidos − pagos válidos. Positivo debe; negativo tiene saldo a favor.

Reglas que lo hacen confiable:
1. Pagar tarde es normal: se muestra `POR_COBRAR` (pocos días) o `ATRASADO`, sin recargo. Pagar tarde no mueve el día de pago.
2. Cada cargo guarda el precio que tenía al generarse; cambiar precios no altera el pasado.
3. Nada se borra: se **anula con motivo**, y queda quién y cuándo.
4. Cada pago guarda quién lo **registró** y quién lo **recibió**.
5. El método (efectivo o transferencia, canal opcional) es solo un dato; la app no cobra por sí sola.
6. Dinero en pesos enteros; fechas de negocio en hora de Bogotá.
7. Los cargos se generan al abrir la app, una sola vez por moto y fecha (la base de datos impide duplicarlos).

## 4. Qué se ve en pantalla
| Pantalla | Para qué |
|---|---|
| Cuaderno digital | Clientes por mes con su estado; es la más usada |
| Registrar pago | Máximo 3 toques |
| Deudores y comprobante | Quién debe y recibo en PDF |
| Días y visitantes | Cobro rápido por noche, día o 24 h |
| Configuración | Precios, nombre y contacto del negocio |
| Página pública | Tarifas (salen de los mismos precios) y contacto |

## 5. Cómo está construido (3 piezas)
```
Navegador ──► Frontend Angular (Vercel) ──► Backend Spring Boot (Heroku) ──► PostgreSQL (Neon)
```
- **Un backend, un frontend, una base de datos.** Sin microservicios ni colas.
- **Módulo de cuenta** (cargos, pagos, saldo, precios): reglas en Java puro, sin Spring ni JPA, probables sin base de datos (RNF-23, vigilado con ArchUnit desde I3).
- **Módulos de CRUD** (clientes, motos, configuración): `controller → service → repository`, sin capas extra.
- **Sin pasarela de pagos ni LLM** dentro del producto.

## 6. Seguridad y resistencia (solo lo necesario)
- Login propio con JWT, contraseñas con BCrypt, límite de 5 intentos por minuto por IP.
- Dos roles; los permisos se verifican en el servidor, no solo se ocultan botones. La matriz editable llega en I9.
- Producción sin Swagger, solo `health` expuesto, CORS desde variable de entorno, entradas validadas.
- Sin claves ni datos reales en el repositorio.
- Si el servidor está dormido (plan económico), la primera pantalla muestra «Despertando el servidor…».
- Copia semanal de la base y restauración probada antes del piloto.
- Si la app falla, el cuaderno de papel sigue sirviendo.

## 7. Cómo se pone en marcha
Pasos pequeños (I0 a I10), cada uno con pruebas. Piloto **en paralelo con el cuaderno**, solo mensualidades (I0–I6). Cada fin de mes se comparan app y cuaderno; con **dos cortes seguidos sin diferencias** se deja el cuaderno. Después: clientes por días y visitantes (I7), informes (I8), matriz de permisos (I9), mejoras (I10).

## 8. Regla para no complicarlo
No se agrega protección, capa ni dependencia sin un requisito o caso (RF, RNF, CD o CS) que la pida. Si una pieza no cabe en esta página, hay que simplificar la pieza o justificar el cambio (D34, R25).

**El código se explica solo donde hace falta.** Los comentarios dicen el porqué (la regla del negocio, `RN-xx`) y dónde se prueba (`CD-xx`); no repiten lo que el código ya dice. Cada clase del módulo de cuenta abre con 2 a 4 líneas que la describen (RNF-27, D35). No hay piezas sobrantes ni comentarios de relleno: si algo no se usa o el dueño no lo sabe explicar, se quita (RNF-28, D36).

## 9. Dónde está el detalle
`docs/PLANIFICACION.md` (alcance, costos, cronograma) · `docs/ANALISIS_REQUISITOS.md` (RF, RNF, reglas, casos) · `docs/PLAN_DESARROLLO.md` (incrementos y definición de terminado) · `docs/specs/00-arquitectura.md` (se escribe en I0).
