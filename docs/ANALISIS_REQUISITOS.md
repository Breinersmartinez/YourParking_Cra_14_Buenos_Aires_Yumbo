# Análisis de requisitos: YourParking para un parqueadero familiar de motos

**Estado:** borrador v0.7 · 2026-11-06 · Fase 1 del ciclo de vida (análisis de requisitos). Incorpora las respuestas del dueño a P1 a P4 (dos rondas), P8 y P10 (completas) y la ronda sobre métodos de pago, informes y permisos (P12 a P14); lo que sigue abierto está en la sección 12.2.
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
| `User` (la cédula es la llave primaria) | Mezcla usuarios de login y clientes | **Separar**: `Usuario` (login) y `Cliente` (vecino, sin cédula obligatoria, sin login) |
| `Vehicle` (la placa es la llave primaria) | Vehículos | **Reemplazar** por `Moto` con id propio y placa opcional |
| `Level`, `Zone`, `Space` | Pisos, zonas, espacios asignados | **Quitar** de la v1: es un patio sin espacios asignados |
| `Ticket` y `RateService.calculateCost` | Entrada y salida con cobro por minutos, hora, fracción y día | **Reemplazar** por `Visita` con precio fijo por tipo de estadía |
| `Rate` (hora, fracción, día, mes, año) | Tarifas por tipo de vehículo | **Reemplazar** por `Tarifa` por concepto con vigencia |
| `Subscription` (mensual, trimestral, anual) | Un solo periodo con monto y estado | **Reemplazar** por `Plan` más `Cargo`s generados y `Pago`s |
| `Payment` (uno por ticket; efectivo, tarjeta, app, QR) | Pago de un ticket | **Reemplazar** por `Pago` a la cuenta del cliente; método de una lista configurable (RF-28) |
| Mercado Pago, correo SMTP | Pagos en línea, notificaciones | **Fuera de la v1** |
| `Reservation`, `Incident` | Reservas, incidentes | **Fuera de la v1** |
| Chatbot | Asistente virtual | **Fuera**: no pasa la prueba de necesidad (ver `PLAN_DESARROLLO.md`) |
| Landing de marketing (hero, pricing, testimonios) | Página de presentación del producto | **Reemplazar** por login y la pantalla principal |
| Prometheus y Grafana | Métricas | Opcional; no necesario en la v1 |
| Pruebas | Una sola, `contextLoads` | **Insuficiente**: sin pruebas la IA no puede verificar su trabajo |
| Base de datos | Script SQL manual (`db/parking_management.sql`); no hay Flyway ni Liquibase | Decidir una herramienta de migraciones antes de cambiar el esquema |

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

## 7. Requisitos funcionales

Prioridad: **M** = debe estar en la v1, **S** = debería, **C** = podría.

### Clientes y motos

| ID | P | Requisito | Criterio de aceptación (sí o no) |
|----|---|-----------|----------------------------------|
| RF-01 | M | Crear y editar clientes con un alias libre, teléfono opcional y nota | Se crea con solo el nombre; no pide cédula |
| RF-02 | M | Registrar 1 o más motos por cliente, con placa y descripción opcionales | Un cliente con 2 motos; 2 motos sin placa; una placa repetida entre motos activas se rechaza |
| RF-03 | M | Plan por moto: `MENSUAL` con día de pago, o `POR_DIAS`. Al dar de alta una moto mensual, el primer ciclo empieza en la fecha de ingreso y el primer pago se puede registrar en la misma pantalla | Cambiar de plan no altera cargos anteriores ni el saldo; el ciclo del alta empieza en la fecha de ingreso (CD-18) |
| RF-04 | M | Desactivar un cliente o una moto sin borrar historial | Un inactivo no genera cargos desde su baja y su deuda sigue en RF-19 |

### Cuenta del cliente

| ID | P | Requisito | Criterio de aceptación |
|----|---|-----------|------------------------|
| RF-05 | M | Generar automáticamente el cargo mensual al iniciar cada ciclo, sin depender de que el servidor esté despierto a una hora exacta | Con reloj simulado, 12 motos mensuales de $25.000 producen 12 cargos en su día de pago; repetir la ejecución el mismo día no duplica; si el servidor estuvo dormido, al abrir la app se generan los cargos omitidos con su fecha original (CD-22); pasa CD-11 |
| RF-06 | M | Registrar un pago a nombre del cliente (monto, fecha, método, nota), aplicado del cargo más antiguo al más nuevo | Pasan CD-05, CD-06, CD-07 y CD-14; 3 toques o menos desde la lista |
| RF-07 | M | Estado de cuenta: cargos, pagos, saldo y meses que debe | El saldo es cargos − pagos; se abre en 2 toques o menos |
| RF-08 | M | Anular un pago o un cargo con motivo obligatorio | Pasa CD-08; el registro anulado sigue en el historial con usuario y fecha |
| RF-09 | M | Pantalla "cuaderno digital": clientes por meses con `PAGADO`, `PARCIAL`, `DEBE` o `ADELANTADO`, y total adeudado y días de atraso por fila | Cada celda coincide con la calculadora de referencia sobre los datos de prueba; pasa CD-17 |
| RF-10 | M | Pagar por adelantado | Pasa CD-14: los ciclos futuros aparecen `ADELANTADO` |
| RF-27 | S | Registrar quién recibió el dinero de cada pago o cobro (lista configurable de personas de la familia), además de quién lo anotó | Pasa CD-23: el resumen del mes totaliza por persona que recibió y la suma coincide con el total recaudado |

### Por días y visitantes

| ID | P | Requisito | Criterio de aceptación |
|----|---|-----------|------------------------|
| RF-11 | M | Registrar los días de uso de una moto `POR_DIAS` con un selector de calendario de varios días | Pasan CD-01 y CD-02; no permite repetir un día |
| RF-12 | M | Total de días y monto del mes y acumulado pendiente | Pasan CD-03 y CD-13 |
| RF-13 | M | Cobro rápido de visitante: tipo (`NOCHE`, `DIA`, `24H`), cantidad de días y método; placa opcional | Pasa CD-10; 3 toques o menos; no pide datos de cliente |
| RF-14 | S | Sugerir el tipo según hora de entrada y salida cuando se registre la entrada | Pasa CD-21; las horas exactas que separan NOCHE y DIA están en la pregunta P1 de 12.2 |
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
| RF-22 | C | Enlace de WhatsApp con el mensaje de cobro ya escrito | Abre `wa.me` con el texto; no usa una API de pago |

### Transición y operación

| ID | P | Requisito | Criterio de aceptación |
|----|---|-----------|------------------------|
| RF-23 | M | Carga inicial de clientes, motos, planes y saldos desde el cuaderno | El saldo de cada cliente en la app coincide con el cuaderno, revisado uno por uno con la familia |
| RF-24 | M | Roles iniciales `ADMIN` y `OPERATOR`; los permisos de cada rol salen de la matriz (RF-33). El `OPERATOR` inicial registra clientes, pagos, días y visitantes; no edita precios ni permisos | Un `OPERATOR` recibe 403 al editar un precio y al abrir la matriz (prueba de autorización) |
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

## 12. Preguntas

### 12.1 Respondidas por el dueño (2026-11-06)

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

### 12.2 Pendientes

Ninguna bloquea un incremento. Cada una trae el **supuesto** con el que se trabaja mientras no haya respuesta.

| ID | Pregunta | Supuesto mientras tanto |
|----|----------|-------------------------|
| P1 | ¿A qué hora empieza y termina la noche, y a qué hora empieza y termina el día? Solo hace falta para la sugerencia automática (RF-14) | Sin sugerencia por reloj en la v1: elige quien cobra |
| P5 | Cuando suba la mensualidad, ¿sube para todos o se respeta el precio a los actuales? | Sube para todos desde la fecha de vigencia |
| P6 | ¿Los visitantes se anotan siempre? ¿Con placa? ¿Con hora de entrada y salida? | Cobro rápido, sin placa y sin horas |
| P7 | ¿El número del cuaderno indica además un puesto del patio? (ya se sabe que es el día de pago) | No; no hay puestos asignados |
| P9 | ¿Los clientes verán su estado de cuenta? | No en la v1; se ofrece el mensaje de WhatsApp (RF-22) |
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

---

## Anexo A: casos dorados

Cada cifra se comprobó con una calculadora de referencia independiente. Estos casos pasan a ser pruebas automáticas. CD-01 a CD-03 usan el precio actual del cliente por días, $3.000. Los marcados *observado* salen del cuaderno o del Excel; los demás son sintéticos.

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
