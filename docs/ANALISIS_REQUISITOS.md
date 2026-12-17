# Análisis de requisitos: YourParking para un parqueadero familiar de motos

**Estado:** v0.42 · 2026-12-16 · **línea base de requisitos**, sujeta a que el dueño apruebe el alcance de [`PLANIFICACION.md`](./PLANIFICACION.md). Desde esta versión, un requisito nuevo o cambiado se anota como decisión en la sección 13 y sube la versión. Fase 1 del ciclo de vida (análisis de requisitos). Incorpora las respuestas del dueño a P1 a P4 (dos rondas), P8 y P10 (completas) y la ronda sobre métodos de pago, informes y permisos (P12 a P14) y los requisitos de seguridad de la aplicación, reducidos a lo necesario porque Heroku y Vercel ya aportan capas, y los de tarifas públicas sincronizadas, rediseño de la interfaz, animaciones, nombre público y datos de contacto del negocio; lo que sigue abierto está en la sección 12.2. La v0.25 agrega D40 y D41, de la validación 4 de la spec de arquitectura, la v0.26 agrega D42, de la entrevista de la spec de esquemas y roles de la base, la v0.27 agrega D43, las propuestas de esa spec que el dueño confirmó después de su validación 1, la v0.28 agrega D44, de la entrevista de la spec de la poda, la v0.29 amplía D44 con lo que encontró la validación 1 de esa spec y agrega D45, sus propuestas confirmadas, la v0.30 agrega D44(7) y D45(8), de su validación 2, la v0.31 agrega D44(8), de su validación 3, la v0.32 agrega D46, que corrige D42(6) y D43(17) con lo que encontró la ejecución de BSM-06, la v0.33 agrega D47, que fija dónde corre la búsqueda de RNF-28, la v0.34 agrega D48, de la entrevista de la spec de acceso y seguridad de I1, la v0.35 agrega D49, que corrige R16 y RNF-15 con lo que encontró la validación de BSM-17, la v0.36 agrega D50, de la entrevista de la spec de I2, la v0.37 agrega D51, lo que el dueño confirmó al ejecutar BSM-18, la v0.38 agrega D52, el salto al contenido de BSM-19, la v0.39 agrega D53, de la entrevista de las specs de I3, la v0.40 agrega D54, de las respuestas del dueño tras la validación de BSM-20, la v0.41 agrega D55, el año mínimo del primer plan, que responde P26, y la v0.42 agrega D56, qué hace I4 con una moto cuyo primer plan empieza en el futuro.
**Fuentes:** descripción del dueño, fotos del cuaderno (septiembre a noviembre de 2026), `Gestion_Parqueadero.xlsx` (enero a junio de 2025) y el código del repositorio (commit `830491a`).
**Privacidad:** este documento no usa nombres reales de clientes; se habla de "el cliente por días", "un cliente con dos motos", etc. Mantener así mientras el repositorio pueda ser público.

---

## 1. Encargo en una frase

Adaptar YourParking, hoy un sistema genérico de parqueaderos, a un parqueadero familiar de motos para que **reemplace el cuaderno**: los cargos mensuales se generan solos, un pago se registra en pocos toques y lo que debe cada cliente siempre está calculado.

## 2. Contexto y objetivos

El problema no es la falta de software sino el hábito de registrar. El Excel anterior dejó de usarse porque dependía de acordarse de anotar. El cuaderno funciona porque quien recibe el dinero lo anota en ese momento, y porque su regla es sencilla: **en blanco significa que debe**.

La app debe conservar esa regla y quitar lo que cuesta trabajo: calcular a mano cuánto debe cada uno y acordarse de abrir un mes nuevo.

| # | Objetivo | Cómo se comprueba |
|---|----------|-------------------|
| O1 | Saber cuánto debe un cliente sin calcular | Se ve en 2 toques o menos y coincide con la calculadora de referencia (Anexo A) |
| O2 | Registrar un pago sin fricción | 3 toques o menos desde la lista de clientes |
| O3 | Que ningún cargo se "olvide" | Los cargos mensuales los genera el sistema, sin intervención |
| O4 | Cuadrar la caja del mes | El total recaudado de la app coincide con el dinero contado |
| O5 | Registrar visitantes sin estorbar | Un cobro de visitante en 3 toques o menos, sin pedir datos del cliente |

**Escala del negocio:** capacidad de 25 a 30 motos (es el patio de una casa), unos 14 nombres en la hoja de noviembre del cuaderno, y un recaudo en el Excel de 2025 del orden de $300.000 a $370.000 al mes. Con esa escala el costo de hospedaje debe ser mínimo y la app debe ser simple de operar.

## 3. Actores

| Actor | Qué hace | ¿Usa la app? |
|-------|----------|--------------|
| Dueño o administrador | Usuario principal: define precios, consulta deudores y resumen del mes, corrige errores y casi siempre es quien anota los pagos, los días y los visitantes | Sí (uso principal) |
| Segunda persona de la familia (hoy quien lleva el cuaderno) | Recibe dinero y a veces anota pagos o consulta saldos | Sí, a veces; necesita una pantalla mínima (RF-24) |
| Tercera persona de la familia | Recibe dinero a veces; el dueño lo anota | No |
| Cliente vecino | Paga mensualidad o por días | No en la v1 |
| Visitante | Paga por noche, día o 24 h | No |

## 4. Cómo funciona hoy

### 4.1 Productos y precios

| Producto | Precio actual | Precio previsto | Nota |
|----------|---------------|-----------------|------|
| Mensualidad (vecinos) | $25.000 | Puede cambiar con los años | El cliente nuevo paga al ingresar; algunos pagan meses por adelantado y muchos pagan después de su fecha de pago. Puede tener varias motos |
| Cliente que paga por días | $3.000 por día | **$6.000 por día para clientes nuevos**; el cliente actual puede seguir en $3.000 por el momento (confirmado) | Caso de un cliente que dejó la mensualidad |
| Visitante, de la noche a la mañana | Hoy se cobra 1 día a $3.000 | $3.000 (confirmado) | La noche se considera 12 horas |
| Visitante, de la tarde a la noche | $3.000 | $3.000 (confirmado) | Desde las 12 pm |
| Visitante, 24 horas o varios días | No se registra | $6.000 por día (confirmado) | |

Hoy los visitantes **no se anotan**. El tipo de cobro (noche, día o 24 h) se decide "mentalmente" según a qué hora entra y sale la moto.

### 4.2 Cómo se usa el cuaderno

1. Una hoja por mes con una lista numerada de clientes.
2. Al lado de cada nombre va `= ya pagó`, o queda en blanco si no ha pagado.
3. Para el cliente por días se anotan los días del mes (`1, 2, 3`) y el total.
4. Cuando un cliente se acerca a pagar, se miran los meses en blanco, se calcula el total, se cobra y se escribe `ya pagó`.
5. Hay clientes que acumulan meses, clientes que pagan por adelantado y clientes que hacen las dos cosas.
6. A veces se olvida anotar en el cuaderno. El Excel se desactualizaba porque quien lo llevaba no estaba presente cuando se cobraba, y se ponía al día copiando del cuaderno.

### 4.3 Lo que muestra el Excel (2025)

| Hallazgo | Evidencia | Consecuencia para el diseño |
|----------|-----------|-----------------------------|
| Dejó de actualizarse | La hoja de junio no tiene ningún pago | El registro debe ser más fácil que el cuaderno, no más completo |
| El texto libre no se puede sumar ni filtrar | 7 escrituras distintas para "pagó" (`Ya pago`, `Pago`, `pago`, `Psgo`, `pago ` ...) y 7 para solo 2 métodos de pago | Estados y métodos son listas cerradas, nunca texto libre |
| Fechas y saldos manuales | En las hojas de marzo a junio casi todas las fechas de vencimiento siguen en febrero; "Deudores" se copió a mano y repite a un cliente en dos hojas | El sistema calcula fechas y saldos; nadie los escribe |
| Los precios cambian y conviven | En enero y febrero de 2025 había clientes a $20.000 y a $25.000; desde marzo todos a $25.000 | Precios con vigencia; cada cargo guarda el valor que tuvo |
| Los pagos no calzan con "una fila = un mes" | Pagos de $50.000 y de $100.000 con mensualidad de $25.000, y un pago parcial de $20.000 sin saldo anotado | Se modela una cuenta por cliente (cargos y pagos), no un estado por mes |
| Motos sin placa y clientes con varias motos | Varias filas sin placa; una misma persona con dos placas | La placa es opcional y un cliente tiene 1 o más motos |
| Tres hojas vacías | `Actualizar Hoja Deudores`, `Generador de hojas`, `Resumen Financiero` | Son las funciones que se querían y nunca se automatizaron: RF-19, RF-05 y RF-18 |

### 4.4 Lo que muestran las fotos del cuaderno (septiembre a noviembre de 2026)

- **Hay clientes sin nombre completo** ("hijo de ...", "mamá de ..."). El cliente necesita un alias libre.
- **El número junto al nombre es el día de pago del cliente** (confirmado por el dueño; además coincide con la columna `Fecha_vencimiento_pago` del Excel: días 3, 9, 17 y 24, y se repite entre clientes). La mensualidad corre de un día de pago al mismo día del mes siguiente, no por mes calendario.
- **El cliente por días** anota las fechas y el total de cada mes. Septiembre, del 4 al 30, son 27 días y $81.000, y noviembre lleva 2 días; ambos confirman $3.000 por día.
- **El acumulado es de 53 días, $159.000** (confirmado por el dueño; es lo que dice la nota de noviembre). Mi lectura de las fotos daba 42 días (27 + 13 + 2), así que probablemente leí mal octubre: si septiembre y noviembre están bien, octubre serían 24 días y no 13. Por eso el detalle de octubre no se usa como caso observado, y la carga inicial (RF-23) debe confirmar los días de cada mes. Es un buen ejemplo de lo difícil que es sumar a mano fechas sueltas.

## 5. Qué hay hoy en la app y qué hacer con cada pieza

La app actual es YourParking Community Edition: un sistema genérico (Spring Boot 3.4.3 con PostgreSQL y Angular 19) pensado para parqueaderos con pisos, zonas, espacios, tickets por minutos, reservas y pagos en línea.

| Pieza actual | Qué hace hoy | Decisión propuesta |
|--------------|--------------|--------------------|
| Autenticación JWT propia con 5 roles fijos | Login y permisos | **Adaptar:** se mantiene el inicio de sesión propio con JWT, pero los 5 roles fijos se reemplazan por roles configurables y una matriz de permisos por rol, módulo y acción en la base de la app (RF-32 y RF-33). Keycloak se descartó (D20) |
| CORS con orígenes fijos en el código, CSRF desactivado sin explicación, Swagger y métricas públicos, sin validación de entrada, sin límite de intentos en el inicio de sesión | Seguridad de la app | **Endurecer solo lo necesario** en un incremento propio antes de las funciones de negocio (RNF-13 a RNF-19, casos CS-01 a CS-08). Lo demás (WAF propio, límite de tasa general, Cloudflare) se delega en las capas de Heroku y Vercel (D23). No hay consultas con SQL concatenado: todo el acceso a datos es por Spring Data |
| Landing pública con tarifas escritas a mano en `landing-data.ts` (carro $294.000 al mes, moto $62.000 al mes), testimonios, funciones y botón "Reservar" inventados, y enlaces `#` | Landing | **Reemplazar** por una landing mínima con datos reales y tarifas leídas de la lista de precios (RF-35, RF-36). Hoy está publicada con esos datos falsos |
| `User` (la cédula es la llave primaria) | Mezcla usuarios de login y clientes | **Separar**: `Usuario` (login) y `Cliente` (vecino, sin cédula obligatoria, sin login) |
| `Vehicle` (la placa es la llave primaria) | Vehículos | **Reemplazar** por `Moto` con id propio y placa opcional |
| `Level`, `Zone`, `Space` | Pisos, zonas, espacios asignados | **Quitar** de la v1: es un patio sin espacios asignados |
| `Ticket` y `RateService.calculateCost` | Entrada y salida con cobro por minutos, hora, fracción y día | **Reemplazar** por `Visita` con precio fijo por tipo de estadía |
| `Rate` (hora, fracción, día, mes, año) | Tarifas por tipo de vehículo | **Reemplazar** por `Tarifa` por concepto con vigencia |
| `Subscription` (mensual, trimestral, anual) | Un solo periodo con monto y estado | **Reemplazar** por `Plan` más `Cargo`s generados y `Pago`s |
| `Payment` (uno por ticket; efectivo, tarjeta, app, QR) | Pago de un ticket | **Reemplazar** por `Pago` a la cuenta del cliente; método de una lista configurable (RF-28) |
| Mercado Pago, correo SMTP | Pagos en línea, notificaciones | **Fuera de la v1.** El código de Mercado Pago se quita en I0 (clases, dependencia, variables de entorno y pruebas), con aprobación (D33) |
| `Reservation`, `Incident` | Reservas, incidentes | **Fuera de la v1** |
| Chatbot | Asistente virtual | **Fuera**: no pasa la prueba de necesidad (ver `PLAN_DESARROLLO.md`) |
| Landing de marketing (hero, pricing, testimonios) | Página de presentación del producto | **Reemplazar** por login y la pantalla principal |
| Prometheus y Grafana | Métricas | **Quitar** en I0: no se necesita en la v1 (D39) |
| Pruebas | Una sola, `contextLoads` | **Insuficiente**: sin pruebas la IA no puede verificar su trabajo |
| Base de datos | Script SQL manual (`db/parking_management.sql`); no hay Flyway ni Liquibase | Migraciones con Flyway desde I0, desde cero en un esquema propio (D42) |

## 6. Reglas de negocio

| ID | Regla |
|----|-------|
| RN-01 | Un cliente tiene 1 o más motos; cada moto tiene un plan: `MENSUAL` o `POR_DIAS`. |
| RN-02 | Plan `MENSUAL`: se paga **por adelantado**. Hay un cargo por ciclo, igual al precio de la mensualidad vigente al inicio del ciclo. El ciclo va del día de pago del cliente hasta el día anterior del mismo día del mes siguiente. El cliente nuevo paga al ingresar y su día de pago es el día de ingreso. |
| RN-03 | Plan `POR_DIAS`: cada día de custodia es un cargo al precio diario del plan (RN-18). No se puede registrar dos veces el mismo día. |
| RN-04 | Visitante: se cobra al retirarse por tipo de estadía: `NOCHE` (de la noche a la mañana, $3.000), `DIA` (de la tarde a la noche, $3.000) o `24H` ($6.000 por día; varios días son `24H` por la cantidad de días). Precios confirmados por el dueño. |
| RN-05 | El tipo de estadía lo elige quien cobra; el sistema sugiere. Una estadía que mezcla tarde y noche sin completar 24 h (por ejemplo, de las 3 pm a las 7 am) se cobra como día completo (`24H`, $6.000), y quien cobra puede optar por la tarifa de $3.000. |
| RN-06 | Saldo del cliente = suma de cargos válidos − suma de pagos válidos. Positivo es deuda; negativo es saldo a favor. |
| RN-07 | Un pago cubre primero el cargo pendiente más antiguo. El excedente queda a favor y cubre los cargos futuros cuando se generen. |
| RN-08 | Se permite el pago parcial; lo que falta sigue como deuda. |
| RN-09 | Los precios tienen fecha de inicio de vigencia. Cambiar un precio no modifica los cargos ya generados. |
| RN-10 | Nada se borra: un pago o un cargo se anula con motivo, y queda quién lo hizo y cuándo. |
| RN-11 | Estado de un mes por cliente (derivado, nunca escrito a mano): `PAGADO`, `PARCIAL`, `DEBE` o `ADELANTADO`. `PARCIAL` y `DEBE` muestran los días de atraso desde el día de pago. |
| RN-12 | Métodos de pago: `EFECTIVO` y `TRANSFERENCIA`. Nequi y Bancolombia son canales de la transferencia: al registrar una transferencia se puede elegir el canal (lista configurable) y anotar una referencia. Solo se registra con qué pagó el cliente: no hay integración con pasarelas ni bancos. |
| RN-13 | La capacidad máxima del parqueadero es un parámetro (hoy entre 25 y 30). |
| RN-14 | Toda fecha de negocio ("hoy", "mes", "día de pago") se calcula en `America/Bogota`. |
| RN-15 | Un cliente o una moto inactivos no generan cargos nuevos, pero conservan deuda e historial. |
| RN-16 | Los valores son pesos colombianos enteros; nunca se usa coma flotante. |
| RN-17 | Pagar tarde es normal: el cargo existe desde el día de pago y el sistema muestra los días de atraso, sin recargo (confirmado por el dueño). Pagar un ciclo tarde no mueve el día de pago: el siguiente vencimiento sigue en el mismo día del mes. |
| RN-18 | Precio del plan `POR_DIAS`: toma la tarifa estándar vigente (hoy $6.000 por día para clientes nuevos) o un precio propio del cliente (hoy $3.000 para el cliente que ya paga por días). El administrador puede editar el precio propio con fecha de vigencia, o volver a la tarifa estándar, cuando quiera; los días ya cargados no cambian. |
| RN-19 | Un permiso es la combinación de un módulo y una acción (`VER`, `CREAR`, `ACTUALIZAR`, `ELIMINAR`). `ELIMINAR` significa anular o desactivar, nunca borrar (RN-10). El rol `ADMIN` siempre tiene todos los permisos y no se puede editar. Los demás roles los define el administrador en la matriz de permisos. |
| RN-20 | Toda autorización se verifica en el backend; ocultar un botón en la pantalla no cuenta como control. |
| RN-21 | Cada pago puede tener un comprobante con número consecutivo y único. Es un comprobante interno, no una factura electrónica de venta. |
| RN-22 | Casi todos los clientes pagan después de su fecha de pago: el atraso es lo normal y no un error. El estado `DEBE` no indica un problema por sí solo; el umbral N de RF-38 solo ayuda a priorizar a quién cobrar primero |

## 7. Requisitos funcionales

Prioridad: **M** = debe estar en la v1, **S** = debería, **C** = podría.

### Clientes y motos

| ID | P | Requisito | Criterio de aceptación (sí o no) |
|----|---|-----------|----------------------------------|
| RF-01 | M | Crear y editar clientes con un alias libre, teléfono opcional y nota | El alta pide el alias y al menos una moto (RN-01, D54(3)); teléfono y nota son opcionales; no pide cédula |
| RF-02 | M | Registrar 1 o más motos por cliente, con placa y descripción opcionales | Un cliente con 2 motos; 2 motos sin placa; una placa repetida entre motos activas se rechaza |
| RF-03 | M | Plan por moto: `MENSUAL` con día de pago, o `POR_DIAS`. Al dar de alta una moto mensual, el primer ciclo empieza en la fecha de ingreso y el primer pago se puede registrar en la misma pantalla | Cambiar de plan no altera cargos anteriores ni el saldo; el ciclo del alta empieza en la fecha de ingreso (CD-18) |
| RF-04 | M | Desactivar un cliente o una moto sin borrar historial | Un inactivo no genera cargos desde su baja y su deuda sigue en RF-19 |

### Cuenta del cliente

| ID | P | Requisito | Criterio de aceptación |
|----|---|-----------|------------------------|
| RF-05 | M | Generar automáticamente el cargo mensual al iniciar cada ciclo, sin depender de que el servidor esté despierto a una hora exacta | Con reloj simulado, 12 motos mensuales de $25.000 producen 12 cargos en su día de pago; repetir la ejecución el mismo día no duplica; si el servidor estuvo dormido, al abrir la app se generan los cargos omitidos con su fecha original (CD-22); pasa CD-11 |
| RF-06 | M | Registrar un pago a nombre del cliente (monto, fecha, método, nota), aplicado del cargo más antiguo al más nuevo | Pasan CD-05, CD-06, CD-07 y CD-14; 3 toques o menos desde la lista (recorrido medido a mano) |
| RF-07 | M | Estado de cuenta: cargos, pagos, saldo y meses que debe | El saldo es cargos − pagos; se abre en 2 toques o menos |
| RF-08 | M | Anular un pago o un cargo con motivo obligatorio | Pasa CD-08; el registro anulado sigue en el historial con usuario y fecha |
| RF-09 | M | Pantalla "cuaderno digital": clientes por meses con `PAGADO`, `PARCIAL`, `DEBE` o `ADELANTADO`, y total adeudado y días de atraso por fila | Cada celda coincide con la calculadora de referencia sobre los datos de prueba; pasa CD-17 |
| RF-10 | M | Pagar por adelantado | Pasa CD-14: los ciclos futuros aparecen `ADELANTADO` |
| RF-27 | S | Registrar quién recibió el dinero de cada pago o cobro (lista configurable de personas de la familia), además de quién lo anotó | Pasa CD-23: el resumen del mes totaliza por persona que recibió y la suma coincide con el total recaudado |
| RF-38 | S | Distinguir el atraso reciente del atraso largo: en el cuaderno digital y en la lista de deudores, un cargo vencido hace N días o menos se muestra como `POR_COBRAR` y uno vencido hace más de N como `ATRASADO`; N es configurable (propuesto: 5). Es solo de presentación: no cambia el cargo, no agrega recargo y no mueve el día de pago | Con día de pago 9 y N = 5: el 12 muestra `POR_COBRAR` con 3 días de atraso y el 20 muestra `ATRASADO` con 11 días. Pasa CD-24 |

### Por días y visitantes

| ID | P | Requisito | Criterio de aceptación |
|----|---|-----------|------------------------|
| RF-11 | M | Registrar los días de uso de una moto `POR_DIAS` con un selector de calendario de varios días | Pasan CD-01 y CD-02; no permite repetir un día |
| RF-12 | M | Total de días y monto del mes y acumulado pendiente | Pasan CD-03 y CD-13 |
| RF-13 | M | Cobro rápido de visitante: tipo (`NOCHE`, `DIA`, `24H`), cantidad de días y método; placa opcional | Pasa CD-10; 3 toques o menos; no pide datos de cliente |
| RF-14 | S | Sugerir el tipo según hora de entrada y salida cuando se registre la entrada | Pasa CD-21; las horas exactas que separan NOCHE y DIA están en la pregunta P25 de 12.2 |
| RF-15 | M | Listado de visitantes del día y del mes con total | La suma coincide con RF-18 |

### Precios

| ID | P | Requisito | Criterio de aceptación |
|----|---|-----------|------------------------|
| RF-16 | M | Lista de precios por concepto con vigencia: mensualidad, día de cliente, noche, día y 24 h | Pasa CD-09; solo el administrador edita |
| RF-17 | M | Precio propio por plan `POR_DIAS`, editable por el administrador con fecha de vigencia, o volver a la tarifa estándar | Pasan CD-15, CD-16 y CD-20: el cliente nuevo paga la tarifa estándar, el cliente con precio propio paga el suyo y un cambio de precio no altera los días ya cargados |

### Reportes

| ID | P | Requisito | Criterio de aceptación |
|----|---|-----------|------------------------|
| RF-18 | M | Resumen del mes: recaudado por concepto (mensualidad, días, visitantes) y por método; pendiente por cobrar | El recaudado es igual a la suma de pagos y cobros del mes |
| RF-19 | M | Deudores: clientes con saldo mayor a cero, ordenables por monto y días de atraso, con total | Coincide con CD-05 y CD-13; reemplaza la hoja "Deudores" del Excel; se imprime con RF-29 |
| RF-20 | C | Ocupación: motos activas frente a la capacidad configurada | Muestra "N de M" |
| RF-21 | S | Exportar clientes, cargos y pagos a CSV | El archivo abre en Excel con tildes correctas (UTF-8 con BOM) |
| RF-22 | S | Enlace de WhatsApp con el mensaje de cobro ya escrito | Abre `wa.me` con el texto; no usa una API de pago |

### Transición y operación

| ID | P | Requisito | Criterio de aceptación |
|----|---|-----------|------------------------|
| RF-23 | M | Carga inicial de clientes, motos, planes y saldos desde el cuaderno | El saldo de cada cliente en la app coincide con el cuaderno, revisado uno por uno con la familia |
| RF-24 | M | Roles iniciales `ADMIN` y `OPERATOR`; los permisos de cada rol salen de la matriz (RF-33); hasta que exista (I9) están fijos en el código, con los mismos módulos y acciones. El `OPERATOR` inicial registra clientes, pagos, días y visitantes; no edita precios ni permisos | Un `OPERATOR` recibe 403 al editar un precio y al abrir la matriz (prueba de autorización) |
| RF-25 | M | Auditoría de cada pago y anulación (usuario y fecha) | Cada registro muestra quién y cuándo |
| RF-26 | S | Copia de seguridad | Existe una exportación completa semanal o un respaldo automático de la base |

### Pagos, informes e impresión

| ID | P | Requisito | Criterio de aceptación |
|----|---|-----------|------------------------|
| RF-28 | M | Método de pago `EFECTIVO` o `TRANSFERENCIA`; en una transferencia, canal opcional de una lista configurable (Nequi, Bancolombia, otro) y referencia o nota opcional. Solo es registro | Se agrega un canal nuevo sin programar; el resumen del mes totaliza por método y por canal; no hay integración con pasarelas |
| RF-29 | M | Informes imprimibles en PDF con JasperReports: comprobante de pago, estado de cuenta del cliente, deudores con sus meses pendientes y pagos del período (por método, por persona que recibió y por concepto) | Cada informe genera un PDF que se imprime en hoja carta o A4 sin cortes; el total de deudores coincide con RF-19 y el de pagos con RF-18 |
| RF-30 | S | Informes recomendados: cuadre de caja del día por persona que recibió y por método, próximos vencimientos (7 días), pagos y cargos anulados con quién los anuló, y resumen mensual por concepto | Cada uno coincide con los totales de pantalla; el cuadre de caja pasa CD-23 |
| RF-31 | M | Comprobante de pago para el cliente que lo pida: número consecutivo y único, datos del negocio, cliente, ciclos o días cubiertos, monto, método y quién recibió | Un pago anulado deja su comprobante marcado como anulado; no hay dos comprobantes con el mismo número |

### Usuarios y permisos

| ID | P | Requisito | Criterio de aceptación |
|----|---|-----------|------------------------|
| RF-32 | M | Inicio de sesión con usuario y contraseña propios de la app; el backend entrega un JWT con vencimiento y solo acepta tokens válidos; contraseñas guardadas con hash (BCrypt), nunca en claro | Sin token válido la API responde 401; un usuario desactivado no puede entrar; un token vencido se rechaza; ninguna contraseña ni clave de firma está en el repositorio |
| RF-33 | M | Matriz de permisos administrable por el `ADMIN`: por cada rol, los módulos (clientes, motos, planes, tarifas, cargos, pagos, visitas, métodos de pago, receptores, informes, usuarios, roles) con las acciones `VER`, `CREAR`, `ACTUALIZAR` y `ELIMINAR` (anular o desactivar), y un atajo "Todos" por fila | Una prueba de autorización por módulo y acción (403 sin permiso, aunque el botón esté oculto); el `ADMIN` siempre tiene todo y no se puede editar; un cambio en la matriz rige en la siguiente petición, sin cerrar sesión; la pantalla oculta lo que el rol no puede hacer |
| RF-34 | S | Crear y desactivar roles desde la app | Un rol nuevo aparece en la matriz; un rol desactivado no puede iniciar sesión con permisos |

La pantalla de la matriz se parece a la de referencia que el dueño compartió (otra de sus apps): una fila por módulo, las columnas Ver, Crear, Actualizar y Eliminar con un interruptor por celda, y el atajo "Todos".


### Sitio público

| ID | P | Requisito | Criterio de aceptación |
|----|---|-----------|------------------------|
| RF-35 | M | Las tarifas de la landing salen de la misma lista de precios que el dueño edita en el dashboard (RF-16): un endpoint público de solo lectura, `GET /api/public/tarifas`, con el valor vigente hoy en `America/Bogota` de la mensualidad, el día de cliente a tarifa estándar y las visitas de noche, de día y de 24 h. Nunca incluye el precio propio de un cliente (RF-17). La respuesta se guarda en caché hasta 60 segundos | Al cambiar un precio en el dashboard, la landing muestra el valor nuevo en menos de 1 minuto; un precio con vigencia futura no aparece hasta esa fecha; no queda ningún precio escrito en el código del frontend; mientras llegan las tarifas se ve un esqueleto de carga y, si fallan, un aviso sin números inventados. Pasan CS-09 y CS-10 |
| RF-36 | M | Landing pública mínima: datos del negocio (RF-37: nombre, WhatsApp, Nequi y dirección), tarifas (RF-35), formas de pago (efectivo, o transferencia por Nequi al mismo número del WhatsApp) y el acceso del personal. Sin reservas, testimonios, funciones ni cifras inventadas | Todo el texto es verdadero para este negocio (revisado por el dueño); no hay enlaces `#` ni textos de ejemplo; se ve bien a 360 px |
| RF-37 | M | Datos del negocio configurables, editables por el `ADMIN` en una pantalla de Configuración: nombre público (inicialmente `YourParking_Cra_14_Buenos_Aires_Yumbo`), número de WhatsApp (que también es el Nequi donde pagan los clientes), dirección y, si se quiere, un texto corto de horarios. Un endpoint público de solo lectura, `GET /api/public/negocio`, los entrega y se usan en la landing, el inicio de sesión, el pie de página y el comprobante de pago (RF-31). El enlace de WhatsApp usa `wa.me` con el prefijo de Colombia (57) | Cambiar el nombre, el número o la dirección en la pantalla se ve en todos esos lugares sin volver a publicar el frontend; ningún dato de contacto real está escrito en el código, en las pruebas ni en los documentos (los de desarrollo son ficticios). Pasa CS-11 |

## 8. Requisitos no funcionales

| ID | Requisito | Criterio |
|----|-----------|----------|
| RNF-01 | Responsiva: se usa desde celular y desde computador; en español, con pesos sin decimales (`$25.000`) | Funciona en una pantalla de 360 px y en una de escritorio de 1280 px o más; botones de 44 px o más |
| RNF-02 | Exactitud del dinero | Sin `float` ni `double`; cada regla de cobro tiene prueba automática |
| RNF-03 | Zona horaria de negocio | Pasa CD-12; el servidor puede estar en UTC sin afectar los resultados |
| RNF-04 | Rendimiento | La pantalla principal carga en menos de 2 s con 30 motos y 3 años de datos, con el servidor despierto (el primer acceso tras un rato de inactividad puede tardar más: RNF-10) |
| RNF-05 | Continuidad | Si la app no está disponible, el cuaderno sigue sirviendo; no se exige alta disponibilidad |
| RNF-06 | Seguridad | Contraseñas con hash BCrypt y JWT con vencimiento; sin llaves ni datos reales en el repositorio; la IA no lee `.env` ni `data/`; cada endpoint verifica su permiso (RN-20); el inicio de sesión limita los intentos fallidos |
| RNF-07 | Datos personales | Solo los datos necesarios (alias, teléfono opcional, placa opcional); revisar si aplica la Ley 1581 de 2012 antes de guardar teléfonos |
| RNF-08 | Costo | Backend en Heroku (dyno Eco o Basic) y frontend en Vercel, administrados por el dueño. El dyno Eco cuesta USD 5 al mes con 1.000 horas compartidas y se duerme tras 30 minutos sin tráfico web ([Heroku, Eco Dyno Hours](https://devcenter.heroku.com/articles/eco-dyno-hours), consultado el 2026-11-06). Un solo dyno web; no se agregan complementos de pago sin decidirlo |
| RNF-09 | Mantenibilidad | CI en verde; las reglas RN-xx y los casos del Anexo A viven en pruebas, no solo en este documento |
| RNF-10 | Servidor que duerme | Ninguna regla depende de una tarea programada a hora exacta; con el dyno dormido, la primera carga muestra un indicador de espera y termina bien |
| RNF-11 | La autenticación es la de Spring Security (BCrypt y JWT estándar), sin criptografía propia; los intentos fallidos de inicio de sesión se limitan | Hay pruebas de contraseña incorrecta, token vencido y usuario desactivado; el bloqueo por intentos se prueba |
| RNF-12 | Los informes PDF salen de JasperReports alimentado con los mismos objetos que calculan los servicios; el informe no recalcula saldos con SQL propio | Los saldos de cada PDF coinciden con los de la pantalla en CD-05, CD-06 y CD-13 |
| RNF-13 | Límite de intentos en el inicio de sesión (fuerza bruta) | 5 intentos fallidos por minuto por IP y luego `429` con `Retry-After`; configurable por variable de entorno. La IP del cliente es la **última** entrada de `X-Forwarded-For`, la que agrega el router de Heroku, porque el resto de la lista no es de fiar ([Heroku, HTTP Routing](https://devcenter.heroku.com/articles/http-routing)). Contadores con expiración y tope de memoria (dyno de 0,5 GB). El resto de la API no lleva límite propio: se apoya en las capas de la plataforma (RNF-18). Pasa CS-01 y CS-02 |
| RNF-14 | CSRF | Nada que implementar: la API no tiene estado y se autentica solo con `Authorization: Bearer`, sin cookies de sesión, así que no hay ataque CSRF. La protección sigue desactivada con la razón escrita en el código (D21); si el token pasara a una cookie, se activa CSRF antes de hacer ese cambio. Pasa CS-05 |
| RNF-15 | CORS | Orígenes permitidos por variable de entorno (en producción solo el dominio del frontend, sin `localhost`), métodos y cabeceras explícitos, sin credenciales (con Bearer no hacen falta). Los cinco controladores llevaban `@CrossOrigin(origins = "*")`, que anula esta restricción; I1 los quitó (D49). Pasa CS-04 |
| RNF-16 | Protección contra inyección SQL | El acceso a datos usa solo Spring Data o consultas con parámetros con nombre; prohibido concatenar texto en SQL o JPQL; una consulta nativa necesita aprobación (la revisa `valida-resultado`). Todo DTO de entrada se valida con `@Valid` (hoy no hay `spring-boot-starter-validation`) y los campos de orden de los listados se comparan con una lista permitida. Pasa CS-06 y CS-07 |
| RNF-17 | HSTS y cabeceras | API: `server.forward-headers-strategy=framework` para que Spring sepa que la petición llegó por HTTPS tras el router de Heroku (sin eso no emite HSTS, [Spring Security, cabeceras y proxies](https://docs.spring.io/spring-security/reference/features/exploits/http.html)), con `Strict-Transport-Security` por 1 año sin `includeSubDomains` ni `preload`, y `X-Content-Type-Options: nosniff`. Frontend: Vercel ya redirige HTTP a HTTPS y envía HSTS por defecto ([Vercel, cifrado y HSTS](https://vercel.com/docs/security/encryption)); en `vercel.json` solo se agregan `nosniff`, `frame-ancestors 'none'`, `Referrer-Policy` y una política de contenido (CSP) cuyo `connect-src` permita solo el dominio de la API. Pasa CS-03 |
| RNF-18 | Firewall de aplicación y ataques volumétricos | No se agrega WAF, Cloudflare ni reglas propias en la v1: se usan las capas de la plataforma. Vercel mitiga DDoS de capas 3, 4 y 7 en todos los planes y no cobra el tráfico bloqueado ([Vercel, mitigación de DDoS](https://vercel.com/docs/vercel-firewall/ddos-mitigation)). Heroku dice tener medidas contra algunos tipos de DDoS, sin detallarlas, y recomienda protección en la app para ataques de aplicación ([Heroku, soporte](https://help.heroku.com/HCCDCDYY/does-heroku-offer-ddos-denial-of-service-mitigation)). Si hay un ataque: Attack Mode de Vercel (gratis) y bloqueo de IP; el cuaderno sigue sirviendo (RNF-05) |
| RNF-19 | Superficie expuesta en producción | Con el perfil `prod`: Swagger y OpenAPI apagados; `/actuator` solo con `health` sin detalles y sin `prometheus` ni `metrics` públicos; `show-sql=false`; errores sin traza. Pasa CS-08 |
| RNF-21 | Diseño sin elementos genéricos de plantilla de IA | Se retiran los que hoy tiene la landing: la etiqueta pequeña sobre cada título, las tarjetas con degradado, brillo y sello "Popular", las filas de tarjetas con ícono y las listas de palomitas repetidas en cada tarjeta, los testimonios con nombres y empresas inventados, los textos de relleno, los enlaces `#`, el botón "Reservar" sin reservas y las tarjetas que suben al pasar el cursor sin motivo. Un solo sistema de diseño (colores, tipografías, radios y sombras definidos en un archivo de variables de Tailwind), contraste AA, texto claro en español y 360 px como punto de partida. La landing se diseña con [Leonxlnx/taste-skill](https://github.com/Leonxlnx/taste-skill) y la aplicación privada con las reglas de esta sección; el dueño aprueba un boceto antes de programar |
| RNF-22 | Animación con criterio (valores propuestos) | Landing: aparición suave de títulos y tarjetas de tarifas al hacer scroll, una sola vez, de 400 a 600 ms con curva `ease-out`; desplazamiento suave nativo en los enlaces internos; esqueleto de carga para las tarifas. Aplicación: respuesta al toque o clic de 100 a 200 ms y entrada de ventanas y avisos en 200 ms; nada más se anima en las acciones que se repiten decenas de veces al día. Solo `transform` y `opacity`. Con `prefers-reduced-motion` todo se apaga. Sin librería nueva: CSS e `IntersectionObserver`. El mapa de momentos con animación y su tope de 8 están en el Anexo C. Se guían con [emilkowalski/skills](https://github.com/emilkowalski/skills) |
| RNF-23 | Arquitectura limpia ligera | Solo el módulo de cuenta (cargos, pagos, saldo y precios) separa dominio, casos de uso y adaptadores. El dominio es Java puro, sin Spring, JPA ni Jackson, y recibe el reloj de `America/Bogota` como dependencia. Los módulos de CRUD (clientes, motos, configuración) siguen en capas simples (`controller` → `service` → `repository`) sin mapeos extra. Sin módulos Maven separados y sin interfaces con una sola implementación sin motivo | Un test de arquitectura (ArchUnit, se aprueba al incorporarlo) falla si el dominio importa Spring, JPA o Jackson; los casos dorados CD-01 a CD-24 corren sin Spring ni base de datos |
| RNF-24 | Latencia (valores propuestos) | Con el servidor despierto, la API responde en menos de 300 ms en el percentil 95 y la pantalla principal carga en menos de 2 s (RNF-04). El cuaderno digital se carga con un número fijo de consultas, sin una por cliente, y con índices en cargos y pagos. Con el servidor dormido, el primer acceso muestra el indicador de espera (RNF-10) y se mide en la validación 2 de `PLANIFICACION.md` | Prueba que cuenta las consultas de la pantalla principal; recorrido medido con 30 motos y 3 años de datos |
| RNF-25 | Resiliencia sin alta disponibilidad | Un cargo es único por moto y fecha de ciclo, con restricción en la base, para que reintentar no duplique. Un pago y su anulación se guardan en una transacción. Tiempos de espera hacia la base y reintento solo en lecturas. Migraciones de esquema versionadas. Respaldo restaurado antes del piloto (RF-26). Si la app falla, el cuaderno sigue sirviendo (RNF-05) | Pasa CD-22 (abrir la app dos veces no duplica el cargo); una prueba intenta insertar un cargo repetido y la base lo rechaza; la restauración se prueba |
| RNF-26 | Sencillez explicable | Cada protección, capa o dependencia se justifica con un requisito o con un caso (CD-xx o CS-xx); si no hay caso, no se agrega. El sistema tiene un backend, un frontend y una base de datos, sin dependencias nuevas sin un motivo escrito. Cada incremento deja una explicación de una página (qué hace, cómo se ve, qué reglas aplica y cómo se prueba). El diagrama de arquitectura cabe en una hoja, con 6 cajas o menos y 64 columnas o menos. **Una página** son 900 palabras o menos, contadas con `wc -w` sin la línea `**Estado:**` ni los bloques de código (D38, D40) | Prueba de dos lectores: una persona de la familia lee la página del incremento y la explica con sus palabras, y quien programa explica la arquitectura con el diagrama de una hoja; `valida-resultado` revisa que no haya capas, interfaces, clases ni dependencias sin uso |
| RNF-27 | Código comentado con sentido | Los comentarios explican el **porqué** y la regla de negocio, no repiten lo que el código ya dice. Cada clase del módulo de cuenta lleva un encabezado de 2 a 4 líneas: qué hace, qué regla aplica (RN-xx) y qué no hace. Donde una regla no es evidente (saldo en orden del cargo más antiguo, día de pago anclado, hora de Bogotá, precio guardado en el cargo, cargo único por ciclo, anulación) hay un comentario corto con su razón y el caso que la prueba (CD-xx). Se escriben en español y con las palabras del negocio (cargo, pago, saldo, ciclo). No se deja código comentado ni comentarios de historial (para eso está git). Si una regla cambia, su comentario cambia en el mismo commit | Prueba de lectura: alguien que no escribió el módulo de cuenta lee solo los encabezados y explica las reglas de cobro; cada RN-xx o CD-xx citado existe; `valida-resultado` revisa que no haya comentarios desactualizados, repetidos o sin razón. No se agrega ninguna herramienta nueva (RNF-26) |
| RNF-28 | Código sin huellas de plantilla | El código, los componentes y los comentarios se leen como los escribiría una persona que conoce el negocio y respeta el estilo del archivo. **Comentarios:** solo el porqué (RNF-27); ninguno que repita el código (`// DTO para login`, `//getters and setters`), sin separadores decorativos, sin emojis y sin marcas de herramienta. **Código:** nada escrito "por si acaso" (clases, interfaces, métodos, DTO o componentes sin uso); nombres del negocio (cargo, pago, ciclo) y no genéricos (`Helper`, `Utils`, `Manager`); datos de ejemplo verosímiles y ficticios, no `John Doe`, `example.com` ni `Lorem ipsum`. **Interfaz:** sin emojis ni símbolos como íconos (se usa el sistema de diseño, RNF-21); se reutiliza `shared/ui` y no se crea un componente nuevo por pantalla; sin restos de la plantilla del CLI de Angular. El uso de IA no se oculta: queda en `docs/decisiones.md` y en los documentos de las fases, y el harness no pasa a `main` (plan, 2.3) | Búsqueda en `backend/` y `frontend/` (emojis, banners, `TODO`, `Lorem`, `John Doe`, `example.com`, `Helper`, `Utils`) sin resultados sin justificar (D47); `valida-resultado` revisa que no haya comentarios que repitan el código ni piezas sin uso; el dueño explica con sus palabras cada archivo nuevo que revisa. Línea base del 2026-11-23: 0 banners, 0 datos de ejemplo, 0 marcas de herramientas, 3 archivos con símbolos (el de testimonios sale en I2) y 118 líneas `//` en 5.050 de Java, varias que repiten el código; se limpian al tocar cada archivo, no en masa |

## 9. Modelo conceptual propuesto

```
Usuario (login)                         Tarifa (concepto, valor, vigente_desde)
                                        Configuracion (capacidad_maxima)

Cliente 1───N Moto 1───1 Plan (MENSUAL: dia_pago, desde | POR_DIAS)
   │
   ├──N Cargo  (tipo: MENSUALIDAD | DIA, fecha, valor_congelado, anulado)
   ├──N Pago   (monto, fecha, metodo, nota, anulado, usuario)
   └─ saldo = Σ cargos válidos − Σ pagos válidos   (derivado, no se guarda)

Visita (fecha, tipo: NOCHE|DIA|24H, cantidad, valor, metodo, placa?)   ← sin cliente
```

El estado de cada mes (`PAGADO`, `PARCIAL`, `DEBE`, `ADELANTADO`) se **calcula** aplicando los pagos a los cargos más antiguos; no hay tabla de aplicaciones. Si se anula un pago, el cálculo se rehace solo.

Seguridad y apoyo (en la base de la app):

```
Usuario (login, hash de contraseña, activo)  N───1  Rol (nombre, activo)
Rol  1───N  PermisoRol (modulo, ver, crear, actualizar, eliminar)
CanalTransferencia (nombre, activo)        Receptor (nombre, activo)
Comprobante (numero único y consecutivo, pago, anulado)
```

La app guarda los usuarios, sus roles y qué puede hacer cada rol. Los informes de JasperReports reciben los mismos objetos que calculan los servicios.

## 10. Fuera de alcance de la v1

Reservas, incidentes, pisos, zonas y espacios asignados, Mercado Pago y pagos en línea, chatbot, portal de clientes, otros tipos de vehículo, varios parqueaderos, factura electrónica de venta ante la DIAN (el dueño confirmó que basta el comprobante de RF-31) y notificaciones por correo.

## 11. Riesgos

| ID | Riesgo | Mitigación |
|----|--------|------------|
| R1 | Se repite la historia del Excel: nadie registra | Piloto en paralelo con el cuaderno; la persona que cobra participa en las pruebas; 3 toques por pago |
| R2 | La regla de visitantes se entiende mal | La regla quedó confirmada con ejemplos (RN-04 y RN-05); en la v1 elige quien cobra, con sugerencia |
| R3 | Datos reales en el repositorio | `data/` ignorada por git; la IA no la lee; fixtures con nombres ficticios |
| R4 | Casi sin pruebas | Las reglas se programan con pruebas primero, a partir del Anexo A |
| R5 | Cambios de esquema a mano en producción | Elegir migraciones antes del primer cambio |
| R6 | Fechas mal calculadas por zona horaria del servidor | RN-14 y CD-12 como prueba obligatoria |
| R7 | Pérdida de datos en una base gratuita | RF-26 |
| R8 | Volver a meter módulos genéricos | Lista de "fuera de alcance" en este documento y en `AGENTS.md` |
| R9 | El dinero lo reciben tres personas y casi siempre lo anota una sola: es la situación que dejó el Excel desactualizado | Durante el piloto, quien recibe dinero lo anota en el cuaderno y el dueño lo pasa a la app; cada pago guarda quién lo recibió (RF-27) para cuadrar la caja por persona; contar cuántos pagos llegan tarde a la app |
| R10 | El dyno Eco se duerme y una tarea programada no corre | RNF-10 y D12: los cargos se generan al abrir la app, con todo lo omitido |
| R11 | El inicio de sesión propio tiene fallos de seguridad (contraseñas, tokens) | Usar solo lo estándar de Spring Security (BCrypt, JWT con vencimiento), limitar intentos, pruebas de autorización por endpoint y secretos fuera del repositorio. La matriz de permisos no depende del método de inicio de sesión (D16), así que se puede cambiar a un proveedor externo más adelante |
| R12 | JasperReports en un contenedor sin fuentes del sistema y con poca memoria (dyno de 0,5 GB) puede fallar o tardar | Compilar las plantillas al construir, no al pedir el informe; instalar fuentes en la imagen; probar el PDF dentro del contenedor antes del piloto (I5) |
| R13 | El informe calcula saldos por su cuenta y no coincide con la pantalla | D15: el informe recibe los objetos que calculan los servicios; prueba que compara pantalla y PDF |
| R14 | Un ataque volumétrico o una inundación HTTP llega al dyno: gasta las 1.000 horas compartidas del Eco, lo despierta y puede dejarlo sin servicio. Heroku no detalla qué ataques mitiga y no trae WAF | Riesgo aceptado por decisión del dueño (D23): se confía en las capas de la plataforma; el cuaderno sigue sirviendo (RNF-05). Se revisa si ocurre un ataque (Cloudflare delante de la API sería la salida, pero exige un dominio propio) |
| R15 | Un XSS roba el token que el frontend guarda en `localStorage` | CSP (RNF-17), Angular sin `bypassSecurityTrust*` ni `innerHTML` sin sanear, JWT con vencimiento corto y dependencias al día. La cookie `HttpOnly` se descartó porque el frontend y la API están en dominios distintos y exigiría CSRF (D21) |
| R16 | El limitador toma la primera IP de `X-Forwarded-For`, que el cliente puede falsear, y un atacante cambia de IP en cada petición | Usar la última entrada, la que agrega el router de Heroku (RNF-13); la prueba CS-02 lo comprueba (D49) |
| R17 | El límite de intentos vive en memoria: se reinicia cuando el dyno se duerme o se reinicia | Aceptable: un atacante que reinicie el dyno no lo logra con tráfico normal, y con bcrypt cada intento ya es lento |
| R18 | La primera carga de las tarifas en la landing es lenta cuando el dyno está dormido | Esqueleto de carga y aviso si falla; la respuesta se cachea 60 s; riesgo aceptado, solo afecta a quien abre la landing |
| R19 | Las skills de terceros traen instrucciones, scripts y ganchos que se ejecutan en tu computador, y una de ellas lee todo el repositorio | Leerlas antes de instalarlas, instalarlas solo a nivel de proyecto y con la versión fijada, y tener activas las reglas `deny` de `.env` y `data/` antes de usar la auditoría (plan, sección 2.2) |
| R20 | Las animaciones cargan celulares de gama baja o molestan a quien las desactiva en su sistema | Solo `transform` y `opacity`, tope de efectos (RNF-22) y `prefers-reduced-motion` obligatorio |
| R21 | Publicar el número de WhatsApp y Nequi y la dirección exacta de la casa expone a llamadas, visitas o intentos de estafa de quien los vea | Decisión del dueño (D29). Los datos se editan o se ocultan en cualquier momento desde la Configuración, sin volver a publicar; no se guardan en el repositorio, que puede ser público |
| R22 | El sitio público anuncia las tarifas de un servicio de pago y está en el plan Hobby de Vercel, que es solo para uso no comercial: la cuenta puede pausarse o exigir el plan Pro (USD 20 al mes) | Riesgo aceptado por el dueño (P18: plan gratuito por ahora). Plan de salida: servir el frontend compilado desde el mismo dyno (escenario D), que no cuesta más; la URL de la API ya se inyecta al compilar (`VITE_API_URL`), así que el cambio es de despliegue |
| R23 | Termina el crédito de estudiante de Heroku a finales de 2027 (USD 13 al mes) y el costo pasa al dueño; las páginas del programa no aclaran el uso comercial | Presupuestar de USD 5 a 7 al mes desde 2028 y confirmar el uso permitido (P24) |
| R24 | La arquitectura limpia crece más que el problema (sobreingeniería) | Solo el módulo de cuenta (RNF-23); el test de arquitectura es la única regla automática; `valida-resultado` revisa que no haya capas ni interfaces sin uso |
| R25 | Se agrega seguridad o robustez "por si acaso" y el sistema se vuelve difícil de explicar y mantener | RNF-26: ninguna protección sin su caso; la auditoría de seguridad de I6 propone, y solo se aplica lo que cierra un riesgo real de este negocio |
| R26 | Los comentarios se desactualizan o se llenan de ruido y dejan de ser confiables | RNF-27: solo se comenta el porqué; cada comentario cita su RN-xx o CD-xx para poder buscarlo; si la regla cambia, el comentario cambia en el mismo commit y `valida-resultado` lo revisa |
| R27 | El código generado con IA conserva rasgos de plantilla (comentarios obvios, nombres genéricos, piezas sin uso) o trae partes que el dueño no sabe explicar | RNF-28: una tarea por sesión, revisión en sesión nueva, el dueño explica lo que revisa, `valida-resultado` busca piezas sin uso y la búsqueda de huellas corre en cada incremento |

## 12. Preguntas

### 12.1 Respondidas por el dueño (2026-11-06, 2026-11-12 y 2026-12-16)

| ID | Pregunta | Respuesta | Efecto |
|----|----------|-----------|--------|
| P1 | ¿Cómo se decide noche, día o 24 h? | Noche, de la noche a la mañana: $3.000. Día, de la tarde a la noche: $3.000. Por días: $6.000 por día. Una estadía que mezcla tarde y noche sin completar 24 h se cobra como día completo, con opción de la tarifa de $3.000 | RN-04, RN-05 y D5 |
| P2 | El número junto al nombre, ¿es el día de pago o de corte? | Es el día de pago | RN-02 y D9 |
| P3 | ¿Mensualidad por adelantado o vencida? ¿Hay recargo por pagar tarde? | El cliente nuevo paga al entrar; algunos pagan meses por adelantado y muchos pagan después de su fecha de pago. No hay recargos | RN-02, RN-17 y D10 |
| P4 | ¿El cliente por días paga $3.000 o $6.000? ¿Hasta cuándo el $3.000? ¿42 o 53 días? | El nuevo paga $6.000, o por el momento $3.000. No hay fecha definida para el $3.000: debe poderse editar o aplicar otra tarifa. El acumulado del cliente por días son 53 días | RN-18, RF-17, D11 y 4.4 |
| P8 | ¿Quién usará la app, desde qué dispositivo y quién recibe el dinero? | Se usa desde computador y celular. La administran el dueño y una segunda persona de la familia, mayormente el dueño. El dinero lo reciben tres personas de la familia y casi siempre lo anota el dueño; a veces lo anota la segunda persona | RNF-01, R9, RF-27, D13 y D14 |
| P10 | ¿Dónde se despliega, con qué base de datos y con qué dyno? | Backend en Heroku (dyno Eco o Basic, administrado por el dueño), frontend en Vercel y base de datos remota en Neon. La app no debe depender de si el dyno es Eco o Basic | RNF-08, RNF-10, R10 y D12 |
| P12 | ¿Dónde se aloja Keycloak y con qué presupuesto? | No se usará Keycloak: el backend va en los dynos de Heroku y Keycloak no cabe en ellos | Se descarta Keycloak (D20); el inicio de sesión sigue siendo propio con JWT; roles y matriz en la app |
| P13 | ¿Algún cliente necesita factura con validez legal? | Basta el comprobante interno; factura legal no | RF-31 y D18 confirmados |
| P14 | ¿Nequi y Bancolombia son métodos aparte de la transferencia? | No: entran en transferencia | RN-12 y RF-28: el método es efectivo o transferencia y el canal es un dato opcional de la transferencia |
| P15 | ¿Se agrega Cloudflare o un WAF delante de la API? | No: Heroku y Vercel ya aportan capas de seguridad y solo se implementa lo necesario | Se descartan Cloudflare, el límite de tasa general y las reglas propias de Vercel (D23); R14 queda aceptado |
| P16 | ¿Qué datos publica la landing? | El nombre `YourParking_Cra_14_Buenos_Aires_Yumbo`, el WhatsApp (el mismo número del Nequi donde pagan los clientes) y la dirección exacta | RF-37, D29 y R21; los valores reales se cargan en la Configuración y no en el repositorio |
| P17 | ¿Quieres alguna animación de las descartadas de vortexbird? | No: animaciones donde convenga, empezando por el inicio de sesión, sin recargar la interfaz | Anexo C con 8 momentos como tope; D27 se mantiene |
| P18 | ¿Dónde va el frontend? | El proyecto es un monorepo; el frontend está en Vercel con el plan gratuito y por ahora no se paga el plan Pro porque no lo amerita | Escenario A de `PLANIFICACION.md`; R22 aceptado; salida a D (D31) |
| P19 | ¿Cuántas horas por semana? | Unas 2 horas al día o día por medio, con más o menos según el día | De 7 a 14 horas por semana (`PLANIFICACION.md`, sección 7) |
| P20 | ¿Qué tope mensual de infraestructura? | Por ahora usa el plan gratuito de estudiante de Heroku; cuando toque pasar a un plan de pago lo pensará | Sin tope fijo; USD 0 de bolsillo mientras dure el crédito (R23) |
| P21 | ¿Cuántas mensualidades se cobran tarde? | La mayoría de los clientes paga después de la fecha; es raro que paguen el mismo día | RN-22, RF-38, CD-24 y D30; RF-22 sube a S |
| P22 | ¿Cuándo termina el crédito de estudiante de Heroku? | A finales de 2027 | R23: unos 13 meses con USD 0 de bolsillo |
| P23 | ¿El cuaderno trae la fecha real de pago de cada cliente? | Trae solo la fecha en que el cliente entró al parqueadero, que es su día de pago, no la fecha en que pagó | Sirve para cargar el día de pago (I6) pero no hay línea base de atraso; se mide desde el piloto |
| P26 | ¿Cuál es el año de ingreso más antiguo del cuaderno? | Enero de 2025 | D55 |

### 12.2 Pendientes

Ninguna bloquea un incremento. Cada una trae el **supuesto** con el que se trabaja mientras no haya respuesta.

| ID | Pregunta | Supuesto mientras tanto |
|----|----------|-------------------------|
| P25 | ¿A qué hora empieza y termina la noche, y a qué hora empieza y termina el día? Solo hace falta para la sugerencia automática (RF-14) | Sin sugerencia por reloj en la v1: elige quien cobra |
| P5 | Cuando suba la mensualidad, ¿sube para todos o se respeta el precio a los actuales? | Sube para todos desde la fecha de vigencia |
| P6 | ¿Los visitantes se anotan siempre? ¿Con placa? ¿Con hora de entrada y salida? | Cobro rápido, sin placa y sin horas |
| P7 | ¿El número del cuaderno indica además un puesto del patio? (ya se sabe que es el día de pago) | No; no hay puestos asignados |
| P9 | ¿Los clientes verán su estado de cuenta? | No en la v1; se ofrece el mensaje de WhatsApp (RF-22) |
| P24 | ¿El programa de estudiantes de Heroku permite el uso comercial de este parqueadero? Las páginas del programa no lo aclaran. Antes del piloto | Preguntarle a Heroku; si no lo permite, pasar a un plan de pago |
| P11 | ¿Qué respaldo se usa para la base de datos de Neon? Conviene responderla antes de I6 | Exportación semanal (RF-26); en I6 se revisa lo que ofrece el plan de Neon |



## 13. Decisiones tomadas

| ID | Duda | Decisión | Por qué |
|----|------|----------|---------|
| D1 | ¿Un solo modelo para usuarios y clientes? | Separar `Usuario` y `Cliente` | Los clientes no tienen cédula, correo ni login (hay clientes conocidos solo por un alias) |
| D2 | ¿La placa sigue siendo la llave? | `Moto` con id propio y placa opcional | El Excel tiene motos sin placa |
| D3 | ¿Estado por mes o cuenta con saldo? | Cuenta con saldo y aplicación del cargo más antiguo al más nuevo | Los pagos reales son acumulados, adelantados y parciales |
| D4 | ¿Quién crea el cargo del mes? | El sistema | Lo que falló fue acordarse de anotar; el cuaderno ya asume que en blanco se debe |
| D5 | ¿Cómo se decide noche, día o 24 h? | Lo elige quien cobra, con sugerencia; la estadía mixta se sugiere como 24 h | Así se hace hoy, y el dueño confirmó que una estadía mixta se cobra como día completo, con opción de la tarifa de $3.000 |
| D6 | ¿Qué pasa con los precios al cambiarlos? | Vigencia y valor congelado en cada cargo | La mensualidad va a cambiar y ya cambió entre 2025 y hoy |
| D7 | ¿Qué se hace con los módulos genéricos? | Etiquetar el estado actual como `legacy-generic` y quitarlos (con aprobación) | Menos código da mejor contexto a la IA y menos superficie de ataque; se recupera con la etiqueta |
| D8 | ¿Lleva IA dentro del producto? | No en la v1 | Prueba de necesidad: sin el modelo, ningún componente deja de existir |
| D9 | ¿Qué día ancla el ciclo mensual? | El día de pago del cliente (el día de ingreso para los nuevos) | Lo confirmó el dueño: es el número del cuaderno |
| D10 | ¿Por adelantado o vencido? | Por adelantado, con atraso informativo y sin recargo | El cliente nuevo paga al ingresar y muchos pagan después de su fecha; el dueño confirmó que no hay recargos |
| D11 | ¿Un solo precio por días? | Tarifa estándar de $6.000 y precio propio por plan, editable con vigencia | Los clientes nuevos pagan $6.000; el $3.000 del cliente actual no tiene fecha de fin definida, así que se edita cuando se decida |
| D12 | ¿Cómo se generan los cargos si el servidor duerme? | Al abrir la app y por petición, calculando todo lo que falta hasta hoy, sin duplicar | El dyno Eco se duerme tras 30 minutos sin tráfico web; una tarea programada no correría |
| D13 | ¿Quién usa la app? | Rol `ADMIN` para el dueño y `OPERATOR` para la segunda persona, con pantalla mínima | El dueño es el usuario principal y la segunda persona entra pocas veces |
| D14 | ¿Quién recibió el dinero es un usuario de la app? | No: el pago guarda `registrado_por` (usuario con login) y `recibido_por` (persona de la familia, lista configurable) | Tres personas reciben dinero y solo dos entran a la app |
| D15 | ¿De dónde sacan los datos los informes? | De los mismos objetos que calculan los servicios (JasperReports recibe esos datos), no de SQL propio | El saldo se calcula por código (cada pago cubre el cargo más antiguo); duplicarlo en SQL daría cifras distintas |
| D16 | ¿Cómo se reparten el inicio de sesión y la matriz de permisos? | La app guarda usuarios, roles y la matriz (rol × módulo × acción) y emite el JWT con Spring Security. La matriz no depende de cómo se inicie sesión | La matriz cambia con el negocio y se administra desde la app; separarla del inicio de sesión permite cambiarlo después sin rehacer permisos |
| D17 | ¿Qué significa "Eliminar" en la matriz? | Anular o desactivar | Nada se borra (RN-10) |
| D18 | ¿Factura o comprobante? | Comprobante de pago interno; el dueño confirmó que no necesita factura electrónica | No hay clientes que exijan factura legal |
| D19 | ¿Los métodos de pago son fijos? | Dos métodos, efectivo y transferencia; la transferencia lleva un canal opcional (Nequi, Bancolombia, otro) de una lista configurable. Solo registro | No hay pasarela; sirve para saber con qué pagó el cliente y para cuadrar caja; el dueño pidió que Nequi y Bancolombia entren en transferencia |
| D20 | ¿Se usa Keycloak? | No | El backend corre en dynos Eco o Basic de 0,5 GB y Keycloak pide al menos 750 MB (2 GB recomendados para producción pequeña, según su documentación); otro servicio sería más costo y operación para dos usuarios principales |
| D21 | ¿Se activa CSRF? | No, por diseño: la API es sin estado, se autentica con `Authorization: Bearer` y no usa cookies, así que el navegador no adjunta credenciales por su cuenta | Activar CSRF sin cookies agrega complejidad sin proteger nada. Si algún día se usa una cookie de sesión, se activa antes (RNF-14) |
| D22 | ¿Dónde se limita la tasa? | Solo el inicio de sesión, en la app, con un filtro sencillo con expiración y tope de memoria (se decide en la spec de I1) | La plataforma cubre el tráfico general ([Heroku, soporte](https://help.heroku.com/HCCDCDYY/does-heroku-offer-ddos-denial-of-service-mitigation)); la fuerza bruta contra el login es lo que ninguna capa de Heroku ni Vercel cubre por ti |
| D23 | ¿Cómo es el firewall de aplicación? | No se agrega: ni WAF propio, ni Cloudflare, ni reglas personalizadas de Vercel. Se usan las capas de Heroku y Vercel | El dueño pidió implementar solo lo necesario porque la plataforma ya aporta capas; Heroku no trae WAF y esto deja el riesgo R14 aceptado |
| D24 | ¿Cómo se implementa HSTS? | Desde la app, con `server.forward-headers-strategy=framework`, por 1 año, sin `includeSubDomains` ni `preload` | El dominio `herokuapp.com` no es del dueño, así que no tiene sentido cubrir subdominios ni precargarlo |
| D25 | ¿De dónde salen las tarifas de la landing? | De la lista de precios del dashboard (RF-16), por un endpoint público de solo lectura. Nunca del código del frontend ni con precios propios de clientes | Una sola fuente evita que la landing diga un precio y se cobre otro; el precio propio de un cliente es un acuerdo privado |
| D26 | ¿Qué lleva la landing? | Solo datos reales: nombre, tarifas, formas de pago y contacto. Sin reservas, testimonios ni funciones inventadas | La landing actual, ya publicada, muestra tarifas de carro y testimonios que no existen; engaña a quien la abre |
| D27 | ¿Qué animaciones de vortexbird se adoptan? | Tres ideas: la aparición suave al hacer scroll, el desplazamiento suave nativo y el respeto de `prefers-reduced-motion`. No: el campo de partículas en un `canvas`, la mascota con chat flotante, las marquesinas, los anillos giratorios, los capítulos numerados ni los contadores. Observado en la página: usa CSS e `IntersectionObserver` sin librería de animación | Un parqueadero familiar no necesita efectos de una empresa de software; los efectos gastan batería y son de los elementos genéricos que RNF-21 quiere retirar; el chatbot está fuera de alcance. Si quieres alguna de las descartadas, es P17 |
| D28 | ¿Cómo se usan las skills de terceros? | Se leen antes de instalarlas, solo a nivel de proyecto y con versión fijada. La de Taste, solo para la landing; la de Emil Kowalski, para animaciones; la de auditoría de Cloudflare, una sola vez antes del piloto | Cada una tiene un alcance distinto y la de auditoría usa subagentes y lee todo el repo (plan, sección 2.2) |
| D29 | ¿Cómo se llama el negocio en la app y dónde viven sus datos de contacto? | El nombre público es `YourParking_Cra_14_Buenos_Aires_Yumbo`. El WhatsApp (que es también el Nequi de los pagos), la dirección exacta y el nombre se guardan en la Configuración del negocio, editable por el `ADMIN`. No se escriben en el repositorio, en las pruebas ni en estos documentos | El dueño decidió publicarlos para que los vecinos encuentren y paguen. Como el repositorio puede ser público, los valores reales viven solo en la base de datos; así también se pueden cambiar sin publicar de nuevo |
| D30 | ¿Cómo se tratan los pagos tardíos? | Son lo normal, no un error: el atraso se muestra sin recargo y la app distingue el atraso reciente (`POR_COBRAR`) del largo (`ATRASADO`) con un umbral configurable | El dueño informó que casi todos pagan después de su fecha; marcar a todos en rojo sería ruido (RN-22, RF-38) |
| D31 | ¿Dónde va el frontend por ahora? | En Vercel con el plan gratuito, sin pagar Pro; el dueño asume el riesgo de R22 y la salida es el escenario D | El plan de pago no lo amerita todavía |
| D32 | ¿Qué arquitectura usa el backend? | Arquitectura limpia ligera solo en el módulo de cuenta (cargos, pagos, saldo y precios); los módulos de CRUD siguen en capas simples | El dueño pidió arquitectura limpia sin sobreingeniería, con baja latencia y buena resiliencia. Es donde está la complejidad y donde sirve probar las reglas sin Spring (RNF-23 a RNF-25, R24) |
| D33 | ¿Se conserva el código de Mercado Pago? | No: se quita en I0 (clases, dependencia, variables de entorno y pruebas), con aprobación de cada borrado | El dueño decidió quitarlo; ya estaba fuera de la v1 (sección 10) |
| D34 | ¿Cómo se equilibran robusto, seguro y limpio con sencillo de explicar? | Regla: ninguna protección, capa ni dependencia sin un caso o requisito que la justifique, y cada incremento se explica en una página | El dueño pidió que el sistema sea robusto, seguro y limpio pero sencillo de explicar; con 30 motos y 3 usuarios, la maquinaria sin motivo cuesta más de lo que protege (RNF-26, R25) |
| D35 | ¿Cómo se comenta el código? | Comentarios en español que explican el porqué, citan la regla (RN-xx) y el caso que la prueba (CD-xx); encabezado de 2 a 4 líneas en cada clase del módulo de cuenta; sin herramientas nuevas | El dueño pidió código comentado de forma sencilla, coherente y convincente. Un comentario convence cuando da la razón de negocio y dice dónde se prueba, no cuando repite el código (RNF-27, R26) |
| D36 | ¿Cómo se evitan las huellas de plantilla de IA en el código? | Una regla de estilo y revisión (RNF-28), sin herramientas nuevas y sin ocultar el uso de IA: el proceso queda documentado en `docs/decisiones.md` y en los documentos de las fases | El dueño pidió la menor cantidad de rastros de código, componentes y comentarios generados por IA. Lo que importa es que el código sea suyo, sencillo y explicable (RNF-26, RNF-27) |
| D37 | ¿Cómo se contribuye al repositorio? | Una rama por funcionalidad con el nombre `<tipo>/BSM_<NN>_<NOMBRE>`, un PR por rama con título semántico y `BSM-NN`, squash y plantilla de PR; `develop` integra y `main` solo recibe el release. Los cambios a CI y a la protección de ramas se piden aparte | El dueño pidió buenas prácticas de contribución con una rama nueva por funcionalidad. El título del PR usa guion (`BSM-03`) porque `pr-hygiene` no admite guion bajo (`CONTRIBUTING.md`, plan 2.4). El dueño aclaró que la rama oficial de desarrollo es `develop` (2026-11-23) |
| D38 | ¿Cuánto es "una página"? | 900 palabras o menos (`wc -w`, sin el encabezado de estado ni los bloques de código) y un diagrama de 64 columnas o menos | La validación de la spec de arquitectura (2026-11-23) encontró que "una página" no tenía medida y no se podía comprobar. `EXPLICACION_SISTEMA.md` mide 772 con esa misma regla; 900 deja un margen corto. La propuso la IA y el dueño la confirmó el 2026-11-23 |
| D39 | ¿Qué decisiones de arquitectura confirmó el dueño? | Trece, de `docs/specs/00-arquitectura.md`, que las cita como `D39(n)`: (1) los DTO de cuenta van en `cuenta/adaptadores` y su dominio no usa Lombok; (2) un solo puerto en cuenta, el repositorio; (3) toda consulta de saldos genera antes los cargos omitidos; (4) Flyway con una línea base del esquema actual de Neon (corregida por D42(4): sin línea base); (5) la API responde 503 si la base no responde; (6) el pool y las esperas se fijan al medir; (7) la llave del cargo es la de RNF-25 y agregar el tipo de cargo lo decide la spec de I4; (8) contra el doble toque, botón desactivado y sin llave de idempotencia para pagos; (9) `docs/ARQUITECTURA.md` pasa a `docs/legado/` en la poda y se ajustan sus enlaces; (10) se quita `micrometer-registry-prometheus`; (11) se quita `TestRest/`; (12) se quita `spring-boot-starter-data-jdbc`, que no se usa; (13) se quita `spring-boot-starter-mail`, porque el correo está fuera de la v1 | Las propuso la IA al escribir la spec y el dueño las confirmó el 2026-11-23: de la 1 a la 11 después de la validación 2, y la 12 y la 13 después de la validación 3. Siguen D32 y D34: arquitectura limpia solo en cuenta y nada sin un caso que lo pida |
| D40 | ¿Qué es el "encabezado de estado" que D38 deja fuera de la cuenta? | La línea que empieza con `**Estado:**`. El título, la línea `**Depende de:**` y el resto del texto sí cuentan; se cuenta con `wc -w` después de quitar esa línea y los bloques de código | La validación 4 de la spec de arquitectura (2026-11-23) encontró dos lecturas posibles: con esta, la spec mide 888 palabras; quitando solo el código, mide 905. La cifra de calibración de D38 no se reproduce: con esta regla, `EXPLICACION_SISTEMA.md`, que no tiene línea `**Estado:**`, mide 806 y no 772; sigue por debajo de 900. La propuso la IA y el dueño la confirmó el 2026-11-23 |
| D41 | ¿El nombre del repositorio cuenta como dato real de dirección? | No. `YourParking_Cra_14_Buenos_Aires_Yumbo` es el identificador del proyecto y puede aparecer en documentos y código. La dirección completa sigue fuera del repositorio, en la Configuración del negocio (RF-37) | El nombre ya es público, trae calle, barrio y ciudad sin número de casa, y no sale de la Configuración del negocio. Lo encontró la validación 4 de la spec de arquitectura (CA6). La propuso la IA y el dueño la confirmó el 2026-11-23 |
| D42 | ¿Cómo se separan los esquemas y los permisos de la base? | Siete, de `docs/specs/00-esquemas-bd.md`, que las cita como `D42(n)`: (1) bases separadas: desarrollo en Docker local y, si hace falta, una rama de Neon; producción en la rama principal de Neon; (2) las dos usan el mismo esquema propio, y no `public` (el nombre, `parqueadero`, lo fija D43(14)); (3) dos roles por ambiente: `migrador`, dueño del esquema, que solo usa Flyway, y `app`, con `SELECT`, `INSERT` y `UPDATE`, sin `DELETE` ni DDL; (4) la base de producción solo tiene datos de prueba y empieza de cero, sin línea base (corrige D39(4)); (5) la spec absorbe Flyway de I0, que corre al arrancar la API con las credenciales del migrador, aparte del datasource; (6) los roles se crean con un script versionado sin contraseñas y las claves se ponen desde psql y no desde la consola de Neon: con `\password` en Docker y con `ALTER ROLE … WITH PASSWORD` en Neon, que rechaza la clave cifrada (D46); (7) los `DELETE` físicos que sobreviven a la poda se quitan antes de pasar al rol `app` | El dueño respondió de la 1 a la 4 al abrir la tarea y eligió de la 5 a la 7 entre las opciones de la IA en la primera ronda de la entrevista (2026-11-23). Con `app` sin `DELETE`, la base garantiza RN-10 aunque el código falle; las tablas viejas no guardan nada real, así que una línea base no protege nada; la consola de Neon mete sus roles en `neon_superuser`, que puede borrar. Las claves de los dos roles viven en las mismas variables de Heroku: la separación protege contra errores e inyección en la app, no contra quien robe esas variables |
| D43 | ¿Qué propuestas de la spec de esquemas y roles confirmó el dueño? | Diecisiete, de `docs/specs/00-esquemas-bd.md`; la v0.2 las llama E1 a E15 y desde la v0.3 se citan como `D43(n)`, con el mismo número: (1) `app` recibe sus privilegios como privilegios por omisión del migrador, no con `GRANT` en cada migración; el `USAGE` en las secuencias se queda solo si una prueba en Docker muestra que `app` lo necesita para insertar en una columna `IDENTITY`, porque la documentación de PostgreSQL no lo dice; (2) no se revoca nada en `public`, después de comprobar en una rama de Neon que la versión es PostgreSQL 15 o más; (3) el esquema va fijo en `spring.flyway.default-schema` y `hibernate.default_schema`, sin variable; (4) `spring.jpa.hibernate.ddl-auto=validate`; (5) las pruebas corren las migraciones en H2 y la sintaxis solo de PostgreSQL se decide cuando aparezca; (6) una sola URL directa, sin el pooler de Neon, para Flyway y la API, sin suponer el tamaño del pool, que se fija al medir (D39(6)); (7) `docker-compose.yml` sin claves por omisión; (8) se borran las tablas viejas de `public` en la Neon de producción, con aprobación al ejecutarlo; (9) `db/parking_management.sql` pasa a `docs/legado/`; (10) sin `@ManyToMany`, `@ElementCollection` ni `orphanRemoval`; (11) se acepta que `app` pueda modificar `flyway_schema_history`; (12) en Neon, el script concede `migrador` al dueño de la base con `SET`, para crear el esquema a su nombre; (13) la guía de operación va en `docs/DEPLOYMENT.md`; (14) el esquema se llama `parqueadero`; (15) variables `USER_NAME_MIGRADOR` y `PASSWORD_DB_MIGRADOR`; (16) `db/roles.sql` se monta en `docker-entrypoint-initdb.d` en lugar de `db/parking_management.sql`; (17) una rama de Neon de desarrollo recibe claves nuevas con `ALTER ROLE … WITH PASSWORD` antes de usarse (D46) | Las propuso la IA al escribir la spec; la 16 y la 17 las encontró sin número la validación 1, hecha por la misma sesión que escribió la spec. El dueño las confirmó todas el 2026-11-23 como se las recomendó una revisión hecha en otra sesión, con tres condiciones: la reserva de la 1, comprobar la versión de PostgreSQL de Neon antes de la 2 y no suponer el tamaño del pool en la 6. La reserva de la 1 viene de la validación: la razón que daba la spec para `USAGE` en las secuencias no tenía fuente. La 12 se apoya en la documentación de PostgreSQL 16, que exige poder hacer `SET ROLE` al dueño del esquema nuevo y no da `SET` a quien crea un rol; falta probarla en una rama de Neon |
| D44 | ¿Qué quita la poda de I0 y qué conserva? | Ocho, de `docs/specs/00-poda.md`, que las cita como `D44(n)`: (1) tarifas (`Rate`), suscripciones (`Subscription`), vehículos (`Vehicle`) y usuarios (`User`), con sus páginas, se quedan hasta que su incremento los reemplace; (2) tickets (`Ticket`) y pagos (`Payment`) salen con los niveles, las zonas y los espacios, porque dependen de `Space`; los reemplazan `Visita` (I7) y `Pago` (I4); (3) quitar `USER_NAME_MAIL`, `APP_PASSWORD` y `ACCESS_TOKEN` de los workflows va en la poda, con aprobación; (4) hasta I2, la raíz del sitio muestra un aviso de una frase y el botón «Ingresar», sin precios, contacto, testimonios ni funciones; (5) crear usuarios lo hace el `ADMIN` o el rol con permiso de crear en el módulo usuarios (RF-33): la página `/signup` sale y el login lleva a todos a `/admin`; (6) el panel `admin-dashboard` sale y, hasta el cuaderno digital de I4, `/admin` abre la página de clientes; (7) desde la poda, `POST /api/auth/register` exige `ADMIN`; I1 lo cambia por el permiso de crear del módulo usuarios, y el primer `ADMIN` de cada base se crea a mano hasta entonces; (8) el botón «Nuevo usuario» de la página de clientes, que ya falla, sale hasta I1, y crear un usuario es una llamada a la API con token de `ADMIN` | Las respondió el dueño en la entrevista de la spec de la poda (2026-11-23). La (2) cambia la primera respuesta, que conservaba tickets y pagos: el inventario mostró que `Ticket` depende de `Space` y `Payment` de `Ticket`, y quitarlos evita cambiar código que se tira en I4 e I7. La (3) va en la poda aunque D37 pide los cambios de CI aparte, para no dejar variables de lo que salió; el dueño aprueba ese paso por separado. La (4) sigue al plan (I0: «un aviso mínimo hasta I2») sin adelantar datos de RF-36 ni RF-37. La (5) y la (6) las respondió el dueño el 2026-11-24, después de la validación 1, que encontró que el registro propio solo servía al portal y que el panel está hecho de lo que sale. La (7) la respondió el 2026-11-24, después de la validación 2: dejar el registro abierto hasta I1 contradecía la (5), y con el login nuevo quien se registrara entraría a `/admin`. Cerrarlo no agrega trabajo, porque hoy ya hace falta tocar la base para que un usuario sea `ADMIN`. La (8) la respondió el 2026-11-24, después de la validación 3: el botón guarda con `updateUser` y el backend responde 400; arreglarlo sería código que I1 rehace con el permiso del módulo usuarios, y la poda no agrega funciones (D34) |
| D45 | ¿Qué propuestas de la spec de la poda confirmó el dueño? | Ocho, de `docs/specs/00-poda.md`, que las cita como `D45(n)`: (1) la etiqueta `legacy-generic` va sobre el último commit de `develop` anterior a la poda y su push se aprueba; (2) spec, plan y código van en `chore/BSM_04_PODA`, con un solo PR; (3) `SecurityConfig` pierde `/actuator/prometheus`, además del cambio de D44(7), y el resto de RNF-19 queda para I1; (4) el correo de bienvenida al registrarse sale sin reemplazo; (5) `docs/METRICAS.md` pasa a `docs/legado/`; (6) en los demás documentos solo se quitan las secciones de lo que salió, sin reescribir el resto; (7) el texto del aviso es «Parqueadero de motos. Muy pronto, más información.»; (8) el alcance `metrics` de `labeler.yml`, `pr-hygiene.yml`, la plantilla de PR y `CONTRIBUTING.md` se cambia con CI, fuera de la poda (D37) | Las propuso la IA al escribir la spec (E1 a E7 de la v0.1) y el dueño las confirmó todas el 2026-11-24, después de la validación 1. La (8) es la E9 de la v0.2, confirmada después de la validación 2; la E8 de la v0.2 (registro abierto hasta I1) la descartó y la reemplaza D44(7) |
| D46 | ¿Qué se corrige de la spec de esquemas después de ejecutarla? | Dos, de lo que encontraron el paso 5 de BSM-06 y su validación del resultado: (1) en Neon, las claves de `migrador` y `app` se ponen con `ALTER ROLE … WITH PASSWORD` desde el `psql` de Docker con `--rm`, cuyo historial se borra al salir, porque Neon rechaza la clave cifrada que manda `\password`; corrige D42(6) y D43(17); (2) la sección «Base de datos» de `docs/DEPLOYMENT.md` queda como evidencia de los pasos que se siguieron en la rama de prueba y en producción, y no se repite con el dueño solo; CA8 pasa a comprobar ese registro | Neon responde «Neon only supports being given plaintext passwords» y su documentación lo confirma. El dueño decidió el 2026-12-08 que la guía le sirve como registro de lo hecho en la práctica; repetir el ensayo en una rama nueva exigiría saltar `db/roles.sql`, porque nacería de producción con los roles ya creados |
| D47 | ¿Sobre qué archivos corre la búsqueda de huellas de RNF-28? | Sobre `backend/` y `frontend/`, el código de la app. Los scripts, el `Makefile`, la configuración de CI y los documentos quedan fuera; en ellos se sigue limpiando al tocar cada archivo | La validación del cierre de I0 (2026-12-10) encontró que RNF-28 decía «búsqueda en el código» sin decir dónde, y que las sesiones la habían corrido de dos maneras. La línea base del 2026-11-23, la poda y las dos validaciones del cierre la midieron sobre `backend/` y `frontend/`. El dueño eligió esa opción el 2026-12-10 |
| D48 | ¿Qué decidió el dueño para la spec de acceso y seguridad de I1? | Seis, de `docs/specs/01-acceso-seguridad.md`, que las cita como `D48(n)`: (1) en la tabla fija de I1, el `OPERATOR` tiene `VER`, `CREAR` y `ACTUALIZAR` en motos y solo `VER` en tarifas y planes; no tiene `ELIMINAR` en ningún módulo, y en usuarios solo ve y edita su perfil; (2) el JWT vence a las 12 horas, configurable por variable de entorno, sin renovación automática; (3) el CORS de producción no admite las vistas previas de Vercel: solo el dominio de producción, y lo que pide sesión se prueba en local; (4) I1 no trae `V2`: el CHECK de `ROL` de `V1` sigue admitiendo los cinco roles hasta I9, que rehace los roles (RF-34); corrige lo que anuncia el encabezado de `V1`, que no se edita por estar en `main`; (5) la superficie de producción se apaga con el perfil `prod`, como dice RNF-19, y el dueño pone `SPRING_PROFILES_ACTIVE=prod` en Heroku; (6) CS-07 y la lista permitida de campos de orden de RNF-16 salen de I1 y llegan con el primer incremento que tenga un listado ordenado | Las respondió el dueño el 2026-12-11, una por una. La (1) completa RF-24, que no decía qué pasa con usuarios ni con `ELIMINAR`: desactivar y anular quedan para el `ADMIN` hasta la matriz. La (2) sigue a R15 (token en `localStorage`) y cubre un día de cobro. La (3) cierra el hallazgo de BSM-06: en una vista previa se entraría con claves reales a código sin revisar, incluidos los PR de Dependabot. La (4) sigue la regla de las dos releases (`AGENTS.md`): reducir el CHECK junto con el código rompería `register` al volver a la versión anterior, y en I9 esa columna cambia de todos modos. La (5) descartó dejar la superficie apagada por omisión; como el olvido de la variable no se nota, CS-08 se comprueba también en Heroku después de la release. La (6) la decidió el dueño al aprobar el plan: hoy ningún endpoint ordena (no hay `sort` ni `Pageable` en `backend/src/main`), y construir el control antes de que exista un listado ordenado va contra RNF-28 |
| D49 | ¿Qué corrige la validación de BSM-17 en el análisis? | Dos citas: R16 decía que CS-03 comprueba la IP de `X-Forwarded-For`, y la que la comprueba es CS-02; RNF-15 hablaba de 13 controladores con `@CrossOrigin("*")`, y en `develop` eran cinco | La validación del resultado de BSM-17 (2026-12-11) encontró las dos; CS-03 prueba HSTS y `nosniff`, y `git grep` sobre `develop` cuenta cinco `@CrossOrigin`. La propuso la IA y el dueño la confirmó el 2026-12-11 |
| D50 | ¿Qué decidió el dueño para las specs de I2? | Diez, de `docs/specs/02-configuracion-negocio.md` y `02-base-visual-landing.md`, que las citan como `D50(n)`: (1) en I2 la landing no muestra cifras: dice «Tarifas: pregunte por WhatsApp»; hasta I3, A1 anima el título y los bloques del negocio y A2 es el esqueleto de los datos del negocio; en I3 pasan a las tarifas; (2) el WhatsApp y el Nequi son un solo campo; (3) los horarios de RF-37 quedan fuera de I2; (4) la migración crea la única fila de la Configuración con el nombre público y el WhatsApp y la dirección vacíos; lo vacío no se muestra; (5) el `OPERATOR` no tiene ningún permiso en el módulo de configuración; (6) el logo que se anima es un SVG nuevo, solo la marca YP con el pin, sin el carro ni la línea «BY BM…»; el dueño lo aprueba en el boceto y, si no lo convence, trae un logo vectorial; (7) la animación del logo cuenta dentro de A1 y de A3, no como un momento nuevo del Anexo C; (8) la dirección lleva un enlace «Abrir en el mapa» a una búsqueda de Google Maps, sin mapa incrustado; (9) el sistema de diseño llega a las pantallas privadas solo por las variables y `shared/ui`; Usuarios, Tarifas y Vehículos no se rediseñan; (10) si la spec de I2 pasa de una página, se parte en BSM-18 (Configuración del negocio) y BSM-19 (diseño, landing e inicio de sesión) | Las respondió el dueño el 2026-12-11, una por una. La (1) resuelve que el plan conecta las tarifas en I3 mientras A1 y A2 hablaban de tarjetas de tarifas; adelantar el endpoint sobre la tabla `TARIFA`, que I3 reemplaza, sería código para tirar. La (2) sigue a RF-36 y RF-37. La (3) sigue a CS-11, que no los nombra. La (4) la permite D41 y evita una landing vacía en una base nueva. La (5): los datos ya son públicos por el `GET`. La (6): el PNG muestra un carro y el negocio es de motos. La (7) respeta el tope de 8 momentos. La (8) no cambia la CSP. La (9): I3 e I4 reemplazan esas pantallas. La (10) se aplicó: la spec única midió 1.188 palabras |
| D51 | ¿Qué confirmó el dueño durante la ejecución de BSM-18? | Tres, que `docs/specs/02-configuracion-negocio.md` cita como `D51(n)`: (1) `NEGOCIO` tiene una sola fila, con `ID` fijo en 1 y `CHECK (ID = 1)`; el `PUT` la actualiza y nunca inserta; (2) lleva las cuatro columnas de auditoría de `Auditable`, que guardan solo quién hizo el último cambio y cuándo, sin historial; (3) `DICCIONARIO_DATOS.md` describe solo las tablas que crean `V1` y `V2` | Las confirmó el dueño entre el 2026-12-11 y el 2026-12-12: la (1) al aprobar la spec, la (2) al aprobar `V2__negocio.sql` y la (3) al ver que el diccionario describía siete tablas que ya no existen. La validación de BSM-18 encontró que la spec las citaba como «ajustes del dueño», sin una decisión del análisis |
| D52 | ¿Cómo funciona el salto al contenido con las rutas de I2? | La app sigue con `withHashLocation`. El salto lo hace el código: el clic cancela la navegación, da el foco a `<main tabindex="-1">` y lo desplaza a la vista, sin animación con `prefers-reduced-motion`. Se prueba con Tab y Enter desde `/#/login` y desde la landing | Al cerrar BSM-18 se vio que el router toma `#main-content` como la ruta `/main-content` y `'**'` lleva a la raíz. Quitar el hash no basta: sin él, Angular pide `<base href="/">`, que resuelve `#main-content` contra la raíz. Lo decidió el dueño el 2026-12-13 |
| D53 | ¿Qué decidió el dueño para las specs de I3? | Catorce, de `docs/specs/03-clientes-motos.md` y de las specs de BSM-21 y BSM-22, que las citan como `D53(n)`: (1) I3 se parte en tres ramas, cada una con su spec: BSM-20 (clientes y motos), BSM-21 (precios con vigencia y tarifas públicas) y BSM-22 (quitar `VEHICULO`, `TARIFA` y `ABONO`); BSM-20 y BSM-21 solo agregan tablas, y BSM-22 se fusiona cuando la release que las trae ya está en verde en Heroku; antes de fusionarla, el dueño cuenta en Neon las filas de esas tres tablas en producción y, si alguna tiene datos, se detiene y se decide; (2) el `OPERATOR` ve, crea y edita clientes; el plan inicial va con el alta de la moto; cambiar el plan, el precio propio y desactivar quedan para el `ADMIN`; (3) el primer precio de cada concepto y el primer precio propio de un plan pueden empezar en cualquier fecha, también pasada; desde ahí, un precio nuevo rige desde hoy o desde una fecha futura; un precio futuro se puede anular, y uno vigente o pasado no se edita ni se borra; (4) la migración no inserta precios: el `ADMIN` los carga y, mientras un concepto no tenga precio, la landing no lo muestra; (5) el plan de cada moto guarda su historia: cada cambio lleva su fecha «desde»; (6) el día de pago es el día de la fecha de inicio del plan mensual, que puede ser pasada; los días 29 a 31 se resuelven en I4; (7) un cliente inactivo deja sin cargos a todas sus motos sin cambiarlas, y para la placa repetida solo cuentan las motos activas de clientes activos; (8) I3 no toca `USUARIO` (la cédula `integer` y la columna `CONTRASEÑA`): queda para I9, que rehace usuarios y roles (RF-34); las tablas nuevas usan nombres solo ASCII; (9) el cliente no lleva cédula: alias obligatorio, teléfono y nota opcionales; (10) `Subscription` y su API salen del código en BSM-20, junto con `Vehicle`, y la tabla `ABONO` se borra en BSM-22; (11) en I3, CD-09, CD-15, CD-16 y CD-20 se prueban solo en su parte de precio (el precio de cada fecha por la lista de días); el valor que queda guardado en el cargo y el saldo se prueban en I4; (12) el primer plan de una moto puede empezar en cualquier fecha y cada cambio posterior rige desde hoy o una fecha futura; dos cambios en la misma fecha se rechazan, y anular un cambio futuro queda fuera de BSM-20; (13) reactivar un cliente o una moto queda fuera de BSM-20: qué pasa con el tiempo de baja se decide con los cargos de I4; (14) un cambio de plan que todavía no rige se puede anular, con la fecha y el usuario que lo anuló; el que ya rige no se toca; el plan vigente ignora los anulados y la fecha de un cambio anulado se puede volver a programar; el `OPERATOR` no puede anular, igual que no puede cambiar el plan; reemplaza lo que la (12) dejaba fuera de BSM-20 | Las respondió el dueño el 2026-12-13, una por una, sobre el inventario de la spec. La (1): la spec única no cabe en una página (D38) y borrar tablas va en una release aparte (`specs/00-cd-heroku.md`, 4.4). La (2): el alta la hace quien recibe la moto, y D48(1) deja los planes en solo lectura para el `OPERATOR`. La (3): un precio con fecha pasada cambiaría los cargos omitidos que I4 aún no generó (RN-09), salvo el primero, que no reemplaza a ninguno y hace falta para los clientes registrados con fecha de inicio pasada (6). La (4): ningún precio queda escrito en el código (D25). La (5): I4 genera los cargos omitidos al abrir la app (RNF-25) y necesita saber qué plan regía en cada fecha. La (6) sigue a RN-02 y deja registrar con su día real a un cliente del cuaderno. La (7) no escribe en cascada. La (8): cambiar columnas de la tabla del inicio de sesión pide dos releases y ningún caso lo pide (RNF-26). La (9) sigue a RF-01 y D1 y corrige `AGENTS.md`, que decía «cédula opcional». La (10): el plan de la moto reemplaza a `Subscription` (sección 5) y `ABONO` tiene llave foránea hacia `VEHICULO`. La (11): los días de cliente llegan en I7 (RF-11) y los cargos en I4; corrige la fila de I3 de `PLAN_DESARROLLO.md`. La (12) y la (13) las propuso la IA al escribir la spec de BSM-20 y el dueño las confirmó el 2026-12-14: la (12) sigue a la (3), porque un cambio de plan con fecha pasada también cambiaría cargos omitidos; la (13): RF-04 solo pide desactivar. La (14) la decidió el dueño el 2026-12-14 al revisar `V3`: sin ella, un cambio futuro puesto por error entraría en vigor solo, porque `app` no borra filas (RN-10); sigue a la (3), que permite anular un precio futuro |
| D54 | ¿Qué decidió el dueño tras la validación de BSM-20? | Tres, de `docs/specs/03-clientes-motos.md`, que las cita como `D54(n)`: (1) mientras una moto no tenga cargos, el `ADMIN` puede corregir su plan, en el tipo o en la fecha, también el del alta: la fila anterior se anula y se crea otra, sin borrar; qué pasa cuando ya hay cargos se decide en la spec de I4; (2) no se cambia el plan de una moto de baja ni de una moto de un cliente de baja; (3) el alta sigue exigiendo al menos una moto (RN-01) y se corrige el texto de RF-01 | Un plan mal anotado al pasar el cuaderno no tenía arreglo. La (1) amplía D53(14), que solo dejaba anular un cambio que aún no rige. La (3) resuelve el choque entre RF-01 y RN-01 |
| D55 | ¿Desde qué fecha puede empezar el primer plan de una moto? | Desde el 1 de enero de 2025, la entrada más antigua del cuaderno, según el dueño. Vale para el plan del alta, el de una moto agregada y la corrección de un plan (D54(1)); un cambio de plan sigue rigiendo desde hoy (D53(12)) | Una fecha escrita con el año de más o de menos (`0026`, `2002`) pasaba y movería el día de pago y los cargos de I4. Responde P26. El día 1 lo puso la IA: el dueño dio el mes y no un día |
| D56 | ¿Qué pasa con una moto cuyo primer plan empieza en el futuro? | Una moto puede estar sin plan vigente porque su primer plan empieza en el futuro, también al corregirlo (D54(1)). La regla es que tenga al menos un plan sin anular (RN-01), no que rija hoy. Hasta esa fecha no genera cargos y la pantalla dice «Empieza el <fecha>». D55 cubre también la moto agregada | La validación de D54 y D55 vio que corregir el plan vigente a una fecha futura dejaba la moto sin plan que rigiera hoy, y la spec no decía si era válido; el alta ya lo permitía (D53(12)). I4 necesita saberlo para no cobrar antes del inicio y lo vuelve un caso del Anexo A cuando se especifique. Lo decidió el dueño el 2026-12-16 |

---

## Anexo A: casos dorados

Cada cifra se comprobó con una calculadora de referencia independiente, y el dueño revisó los casos con la otra persona de la familia que administra el negocio (lo informó el 2026-11-23). Estos casos pasan a ser pruebas automáticas. CD-01 a CD-03 usan el precio actual del cliente por días, $3.000. Los marcados *observado* salen del cuaderno o del Excel; los demás son sintéticos.

| ID | Caso | Resultado esperado |
|----|------|--------------------|
| CD-01 | *Observado.* Por días: del 4 al 30 de un mes, a $3.000 | 27 días, $81.000 |
| CD-02 | Por días: 1, 2, 3, 4, 5, 9, 10, 11, 12, 13, 24, 25 y 31 (caso sintético; el detalle real de octubre no está confirmado, ver 4.4) | 13 días, $39.000 |
| CD-03 | *Observado.* Por días: 1 y 2 | $6.000 |
| CD-04 | Mensual al día: cargo $25.000, pago $25.000 | Saldo $0, mes `PAGADO` |
| CD-05 | Tres cargos de $25.000 sin pagos | Saldo $75.000, tres meses `DEBE` |
| CD-06 | Debe $75.000 (3 meses) y paga $100.000 | 3 meses `PAGADO`, $25.000 a favor; al generarse el cargo siguiente de $25.000 queda `PAGADO` y el saldo es $0 |
| CD-07 | *Observado en el Excel.* Cargo $25.000 y pago $20.000 | Saldo $5.000, mes `PARCIAL` |
| CD-08 | Pago de $25.000 anulado | El saldo vuelve a $25.000 |
| CD-09 | Mensualidad de $25.000 hasta el 31-dic y $30.000 desde el 01-ene; cargos de dic y ene sin pagos | Cargo de diciembre $25.000, cargo de enero $30.000, saldo $55.000 |
| CD-10 | Visitante: `NOCHE`, `DIA`, `24H` y 3 días de `24H` | $3.000, $3.000, $6.000 y $18.000 |
| CD-11 | Día de pago 31, en 2027 | Ciclos 31-ene a 27-feb, 28-feb a 30-mar y 31-mar a 29-abr |
| CD-12 | 2026-11-06 a las 23:30 hora de Bogotá | Fecha de negocio 06-nov (en UTC ya sería 07-nov) |
| CD-13 | Una moto mensual sin pago ($25.000) y otra por días con 2 días ($6.000) | Saldo $31.000 |
| CD-14 | Ciclo actual cobrado y sin pagar; el cliente paga $75.000 con mensualidad de $25.000 | Ciclo actual `PAGADO` y $50.000 a favor; al generarse los dos ciclos siguientes quedan `PAGADO` y el saldo es $0 |
| CD-15 | Cliente nuevo por días, tarifa estándar de $6.000, 3 días | $18.000 |
| CD-16 | Cliente con precio propio de $3.000 mientras la tarifa estándar es $6.000, 2 días | $6.000 (con la tarifa estándar serían $12.000) |
| CD-17 | Ciclo con día de pago 9-nov, sin pagar, y hoy es 20-nov | Estado `DEBE` con 11 días de atraso |
| CD-18 | Alta de un cliente mensual el 20-nov con pago inicial de $25.000 | Día de pago 20; primer ciclo del 20-nov al 19-dic, `PAGADO`; el siguiente cargo se genera el 20-dic |
| CD-19 | Ciclo con día de pago 9, pagado tarde el día 20 | El siguiente vencimiento sigue siendo el 9 del mes siguiente |
| CD-20 | Plan por días con precio propio de $3.000 que el administrador cambia a $6.000 desde el 1-dic; 2 días en noviembre y 2 días en diciembre | Noviembre $6.000 y diciembre $12.000, total $18.000; los días de noviembre no cambian |
| CD-21 | Visitante de 3 pm a 7 am | El sistema sugiere `24H` ($6.000); si quien cobra elige la tarifa de $3.000, el cobro queda en $3.000 |
| CD-22 | Día de pago 9; el último cargo es del 9-oct, el servidor no corrió el 9-nov y se abre la app el 12-nov | Se genera un cargo con fecha 9-nov; abrir la app otra vez no genera otro; si la app no se abrió desde el 9-sep, se generan los dos cargos omitidos (9-oct y 9-nov); el 8-nov todavía no se genera nada |
| CD-23 | En el mes, la persona A recibe dos pagos de $25.000 y la persona B recibe uno de $50.000 | A $50.000, B $50.000 y total recaudado $100.000 |
| CD-24 | Ciclo con día de pago 9-nov, sin pagar, umbral N = 5 días; se mira el 12-nov, el 14-nov, el 15-nov y el 20-nov | 12-nov: `POR_COBRAR` con 3 días de atraso; 14-nov: `POR_COBRAR` con 5 días; 15-nov: `ATRASADO` con 6 días; 20-nov: `ATRASADO` con 11 días |


## Anexo B. Casos de seguridad (pruebas automáticas)

| ID | Escenario | Resultado esperado |
|----|-----------|--------------------|
| CS-01 | 6 inicios de sesión fallidos en 1 minuto desde la misma IP | Del sexto en adelante `429` con `Retry-After`; un inicio correcto desde otra IP no se afecta |
| CS-02 | Un cliente cambia el valor de `X-Forwarded-For` en cada petición desde la misma IP real | Cuenta como un solo cliente (la última entrada) y se limita |
| CS-03 | Petición con `X-Forwarded-Proto: https` | La respuesta trae `Strict-Transport-Security` y `nosniff` |
| CS-04 | `OPTIONS` con `Origin` no listado, y otro con el origen del frontend | El primero sin `Access-Control-Allow-Origin`; el segundo permitido y sin credenciales |
| CS-05 | `POST` con una cookie de sesión y sin `Authorization` desde otro origen | `401`: la app no autentica por cookie |
| CS-06 | Usuario `' OR '1'='1' --` en el inicio de sesión y en una búsqueda | `401` o sin filas de más; el texto se guarda tal cual y las tablas quedan intactas |
| CS-07 | Ordenar un listado por un campo no permitido (`?sort=password,asc`) | `400` |
| CS-08 | Perfil `prod`: pedir `/swagger-ui.html`, `/v3/api-docs`, `/actuator/prometheus` y `/actuator/health` | Los dos primeros `404`; el tercero `401` o `404`; el cuarto solo `{"status":"UP"}` sin detalles |
| CS-09 | `GET /api/public/tarifas` sin token, y `POST`, `PUT` o `DELETE` sobre esa ruta | El `GET` responde `200` solo con concepto y valor, sin ningún precio propio de cliente; los demás métodos responden `401` o `405` |
| CS-10 | El administrador cambia la mensualidad con vigencia de hoy, y otro cambio con vigencia de mañana | El siguiente `GET` (tras vencer la caché de 60 s) trae el valor de hoy; el de mañana aparece al cambiar la fecha en `America/Bogota` |
| CS-11 | `GET /api/public/negocio` sin token, y `PUT` sin el rol `ADMIN` | El `GET` responde `200` solo con nombre, WhatsApp y dirección, sin datos de usuarios ni de clientes; el `PUT` responde `401` o `403` |


## Anexo C. Mapa de animaciones

Regla: **8 momentos como máximo**; para agregar uno hay que quitar otro. La respuesta al toque de los botones (escala de 0,97 en 100 ms) es parte del comportamiento base y no cuenta. Todos usan solo `transform` y `opacity` y se apagan con `prefers-reduced-motion`. Duraciones propuestas, a afinar con la skill de animaciones.

| ID | Dónde | Qué se anima | Duración | Por qué ahí |
|----|-------|--------------|----------|-------------|
| A1 | Landing | Aparición del título y de las tarjetas de tarifas al llegar con el scroll, una sola vez | 500 ms, `ease-out` | Es lo primero que ve un vecino y se ve una vez |
| A2 | Landing | Esqueleto de carga de las tarifas y paso al valor real con un fundido | 150 ms | El dyno dormido tarda en responder y el vacío se nota |
| A3 | Inicio de sesión | La tarjeta del formulario entra con un fundido y una subida de 8 px, una sola vez | 300 ms, `ease-out` | Es la puerta de entrada y se ve pocas veces al día |
| A4 | Inicio de sesión | El botón "Ingresar" se hunde al presionar y muestra un indicador mientras espera; pasados 3 segundos dice "Despertando el servidor…" | 100 ms y giro continuo | Con el dyno dormido el primer ingreso puede tardar y no debe parecer que falló (RNF-10) |
| A5 | Inicio de sesión | El mensaje de error aparece con un fundido y una subida de 8 px; sin sacudir la tarjeta | 150 ms | Se ve sin distraer y se anuncia a lectores de pantalla con `aria-live` |
| A6 | Cuaderno digital | Al registrar un pago, la fila o celda que cambia de estado resalta su fondo y lo suelta | 800 ms, una sola vez | Es la confirmación de que quedó anotado, justo el olvido que hizo fallar al Excel |
| A7 | Registro y anulación de pagos | La ventana entra desde abajo en el celular y con un fundido en escritorio; sale más rápido | 200 ms entra, 150 ms sale | Orienta sobre de dónde vino y a dónde vuelve la persona |
| A8 | Avisos | El aviso "Pago registrado" entra y se va solo a los 4 segundos | 200 ms | Confirma sin pedir un clic |

En I2 la animación del logo va dentro de A1 y A3, y hasta I3 A1 y A2 se aplican a los datos del negocio (D50(1), D50(7)).

**No se anima:** el cambio entre pantallas, las filas de las tablas, las tarjetas al pasar el cursor, los totales y contadores, los menús, los avisos de ayuda ni el cambio de tema claro u oscuro. Son acciones que se repiten decenas de veces al día y la animación solo haría más lento el trabajo.
