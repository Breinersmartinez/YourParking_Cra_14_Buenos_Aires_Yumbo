# Planificación: YourParking_Cra_14_Buenos_Aires_Yumbo

**Estado:** borrador v0.5 · 2026-11-23 · Etapa 1 del ciclo de vida (planificación).
**Qué responde:** qué se quiere lograr, hasta dónde se llega, con qué recursos, cuánto cuesta y si es viable técnica y económicamente.
**Relación con los otros documentos:** el detalle de reglas y requisitos está en `ANALISIS_REQUISITOS.md` y el orden de trabajo en `PLAN_DESARROLLO.md`. Este documento resume lo que hace falta para decidir si se sigue.
**Privacidad:** sin nombres reales de clientes ni de familiares, y sin datos de contacto reales (D29).

## 1. Resumen y recomendación

**Se puede hacer y vale la pena, con tres condiciones.**

1. **Aceptar el riesgo del plan gratis de Vercel y tener lista la salida (P18).** El plan Hobby de Vercel es solo para uso personal y no comercial, y esta página anuncia las tarifas de un servicio de pago. El dueño decidió seguir en Hobby por ahora porque el plan de pago no lo amerita. Si Vercel pausa la cuenta, la salida es servir el frontend desde el mismo dyno de Heroku, que no cuesta más.
2. **Validar la memoria antes de comprometer el diseño.** El dyno tiene 0,5 GB y tendrá que correr Spring Boot, JPA y JasperReports. Se mide en una prueba corta (sección 6.1).
3. **Mantener el cuaderno durante el piloto.** El éxito depende de que la persona que cobra registre en la app, no de que la app tenga más funciones (sección 6.3).

**Lo que cuesta, en una línea:** USD 0 de bolsillo mientras dure el crédito de estudiante de Heroku (USD 13 al mes, hasta finales de 2027) y Vercel siga en el plan gratis; desde 2028, unos USD 5 a 7 al mes ($16.349 a $22.889 COP). El trabajo es de 60 a 135 horas hasta el piloto, es decir, de unas 4 a 19 semanas con 2 horas al día o día por medio, con una incertidumbre alta (secciones 5 y 7).

## 2. Objetivos

### 2.1 Del negocio

| # | Objetivo | Cómo se comprueba |
|---|----------|-------------------|
| N1 | Dejar de depender de calcular a mano y de acordarse de anotar | La familia usa la app en vez del cuaderno al terminar el piloto |
| N2 | Saber en cualquier momento quién debe y cuánto | La lista de deudores coincide con el cuaderno en 2 cortes de mes seguidos |
| N3 | No dejar de cobrar por olvido | Los cargos mensuales los genera el sistema; cero cargos faltantes en el piloto |
| N4 | Cuadrar el dinero del mes entre quienes lo reciben | El total de la app coincide con el dinero contado |
| N5 | Que el costo de la herramienta sea una parte pequeña del recaudo | Costo de bolsillo en USD 0 mientras dure el crédito de estudiante; después, de USD 5 a 7 al mes (P20) |
| N6 | Cobrar más cerca de la fecha de pago, porque casi todos los clientes pagan después de ella | Días promedio de atraso y porcentaje de pagos hechos dentro de N días, medidos desde el piloto: el cuaderno solo trae el día de ingreso y no cuándo pagó cada cliente, así que no hay línea base anterior (P23) |

### 2.2 Del producto

Son los objetivos O1 a O5 de `ANALISIS_REQUISITOS.md`, sección 2: saber cuánto debe un cliente en 2 toques o menos, registrar un pago en 3 toques o menos, que ningún cargo se olvide, cuadrar la caja y cobrar a un visitante en 3 toques o menos.

### 2.3 Del proyecto

| # | Objetivo | Cómo se comprueba |
|---|----------|-------------------|
| P-1 | Construir con un harness de trabajo con IA, no a ojo | El bucle explorar, planear, ejecutar y verificar se aplica en cada incremento y `./mvnw -B verify`, `npm run lint` y `npm run build` están en verde |
| P-2 | Llegar a un piloto usable en el menor número de incrementos | Piloto abierto al terminar I6 (sección 7) |
| P-3 | No inflar el alcance | Todo requisito nuevo se evalúa contra N1 a N5 y contra su costo (sección 3.4) |

## 3. Alcance

### 3.1 Dentro, hasta el piloto (I0 a I6)

| Área | Qué incluye |
|------|-------------|
| Base | Limpieza del sistema genérico (incluido el código de Mercado Pago), permisos de trabajo con IA, `data/` fuera del repositorio, arquitectura limpia ligera en el módulo de cuenta |
| Acceso y seguridad | Inicio de sesión con JWT y dos roles fijos, límite de intentos de login, CORS por variable de entorno, HSTS y cabeceras, validación de entrada, producción sin Swagger ni métricas públicas |
| Diseño | Sistema de diseño propio, landing con datos reales, login animado y pantalla de configuración del negocio |
| Clientes | Clientes, varias motos por cliente, planes mensual y por días, precios con vigencia y precio propio por plan |
| Cobro mensual | Cargos automáticos, pagos con método y quién recibió, anulaciones con motivo, estado de cuenta, "cuaderno digital", y distinción entre atraso reciente y atraso largo |
| Informes | Lista de deudores y comprobante de pago imprimibles con JasperReports |
| Despliegue | Carga inicial desde el cuaderno, respaldo, Heroku, Vercel (o la alternativa que se decida), auditoría de seguridad de una sola vez y piloto en paralelo con el cuaderno |

### 3.2 Dentro, después del piloto (I7 a I9)

Clientes por días y visitantes, informes completos, exportación y enlace de WhatsApp con el mensaje de cobro, y matriz de permisos y roles editables por el administrador.

### 3.3 Fuera de la v1

Reservas, incidentes, pisos, zonas y espacios asignados, Mercado Pago y pagos en línea, chatbot, portal de clientes, otros tipos de vehículo, varios parqueaderos, factura electrónica de venta ante la DIAN, notificaciones por correo y un LLM dentro del producto.

### 3.4 Control de cambios

Un pedido nuevo entra solo si responde a N1 a N5. Antes de aceptarlo se anota qué incremento mueve, cuántas sesiones agrega y cuánto cuesta al mes. Lo que no cumple va a "después del piloto".

> En esta conversación el alcance creció al menos cuatro veces (informes con JasperReports, permisos por matriz, seguridad y sitio público). Se ordenó para que el piloto no se retrase: lo que no es indispensable quedó después del piloto (I7 a I9, de 14 a 22 sesiones).

## 4. Recursos

### 4.1 Personas

| Rol | Quién | Dedicación |
|-----|-------|------------|
| Dueño del producto, desarrollo y administración | El dueño | Unas 2 horas al día o día por medio, con variaciones (P19) |
| Usuaria que cobra y prueba | Una segunda persona de la familia | Ocasional; revisa el boceto del cuaderno y participa en el piloto |
| Recibe dinero, no usa la app | Una tercera persona de la familia | Solo aparece como "quién recibió" en los pagos |
| IA | Claude, usado con el harness del plan | Según las sesiones del bucle |

### 4.2 Herramientas e infraestructura

| Recurso | Uso | Estado |
|---------|-----|--------|
| Repositorio en GitHub con CI | Código, pruebas y despliegue | Existe (`./mvnw -B verify` y `npm ci`, lint y build) |
| Heroku (dyno Eco o Basic) | Backend con el buildpack de Java (subárbol `backend/`) | Existe la configuración; hoy con el crédito de estudiante de GitHub |
| Neon (PostgreSQL) | Base de datos remota | Existe |
| Vercel (plan Hobby) | Frontend del monorepo (`vercel.json`) | Existe la configuración; se mantiene por ahora (P18) |
| Docker y `make up SVC=db` | Base local de desarrollo | Existe |
| JasperReports | PDF imprimibles | Se confirma su licencia en I5 |
| Claude (Claude Code) | Desarrollo asistido | Suscripción del dueño; su costo no se cuenta aquí |
| Skills de terceros (animación, diseño, auditoría) | Ver `PLAN_DESARROLLO.md`, sección 2.2 | Se revisan antes de instalar |
| Celular y computador | Uso diario | Ya los tiene la familia |

## 5. Costos

Tipo de cambio usado: TRM de $3.269,88 COP por dólar del 10 de noviembre de 2026 ([dolar-colombia.com](https://www.dolar-colombia.com/2026-11-10)). Los precios están en dólares y cambian con la TRM.

### 5.1 Infraestructura mensual

| Componente | Precio | Notas |
|------------|--------|-------|
| Heroku Eco | USD 5 | 0,5 GB de RAM; se duerme tras 30 minutos sin tráfico ([Heroku, precios](https://www.heroku.com/pricing)) |
| Heroku Basic | USD 7 | 0,5 GB de RAM, igual que Eco; la página de precios solo indica que Eco se duerme, así que si Basic se duerme o no se confirma en la documentación de dynos de Heroku |
| Neon Free | USD 0 | 1 GB por proyecto, 100 horas de cómputo al mes, se apaga tras 5 minutos sin uso, historial de 6 horas ([Neon, precios](https://neon.com/pricing)) |
| Vercel Hobby | USD 0 | Solo uso personal y no comercial |
| Vercel Pro | USD 20 por asiento | Obligatorio para uso comercial ([Vercel, uso comercial](https://vercel.com/docs/limits/fair-use-guidelines), [precios](https://vercel.com/pricing)) |
| Dominio propio | Sin cotizar | No se necesita en la v1 (D23) |

### 5.2 Escenarios de infraestructura

| Escenario | USD al mes | COP al mes | COP al año | Cobros de $25.000 que lo cubren |
|-----------|-----------|------------|------------|---------------------------------|
| A. Eco + Neon Free + Vercel Hobby | 5 | $16.349 | $196.188 | 0,65 |
| B. Eco + Neon Free + Vercel Pro | 25 | $81.747 | $980.964 | 3,27 |
| C. Basic + Neon Free + Vercel Pro | 27 | $88.287 | $1.059.444 | 3,53 |
| D. Eco + Neon Free, frontend servido por el mismo dyno | 5 | $16.349 | $196.188 | 0,65 |

- **A es el escenario elegido por ahora (P18 y P20).** Probablemente no cumple los términos de Vercel para un sitio que anuncia un servicio de pago (Vercel pide consultar a su soporte si hay duda); el dueño asume ese riesgo.
- **D** quita Vercel y deja un solo servicio. Cuesta como A, elimina CORS entre dominios y deja una sola dirección pública. A cambio hay que cambiar el despliegue (el frontend compilado lo sirve Spring Boot) y una visita a la landing despierta el dyno.
- **B** es lo que hoy está configurado, pero ya con costo comercial.
- **Salida preparada:** si Vercel pausa la cuenta o pide el plan Pro, se pasa a D, que cuesta lo mismo que A. El monorepo y la URL de la API inyectada al compilar (`VITE_API_URL`) hacen que el cambio sea de despliegue. No se verificaron los términos de uso comercial del plan gratis de otros hospedajes (Cloudflare Pages, Netlify): sus páginas de precios no los aclaran.

**Crédito de estudiante de Heroku.** El dueño usa el programa de Heroku para estudiantes de GitHub ([Heroku, programa para estudiantes](https://www.heroku.com/github-students), [Heroku, cómo funciona el programa](https://help.heroku.com/Z3RHNRHD/how-does-the-heroku-for-github-students-program-work)):

- Da USD 13 al mes en crédito durante 24 meses, hasta USD 312 en total. Lo que no se usa en el mes se pierde.
- Cubre dynos y bases de datos de Heroku, no complementos de terceros. USD 13 alcanzan para un dyno Eco (USD 5) o Basic (USD 7).
- Pide una tarjeta registrada, que se cobra por lo que pase de USD 13.
- Al terminar los 24 meses hay que apagar los recursos o pagarlos, y no se puede volver a solicitar de inmediato.
- Las páginas del programa no aclaran si se permite el uso comercial o de producción (P22).
- El crédito del dueño termina a finales de 2027 (P22), unos 13 meses desde hoy. Con el cronograma de la sección 7, contando desde el 23 de noviembre de 2026, el piloto abriría entre finales de diciembre de 2026 y abril de 2027, y el crédito cubriría el piloto y al menos 8 meses de operación.
- Por eso el costo de bolsillo es USD 0 hasta entonces, y desde 2028 pasa a $16.349 (Eco) o $22.889 (Basic) al mes, según la TRM usada.

### 5.3 Esfuerzo de trabajo (estimación gruesa)

Una sesión es una tarea del bucle (explorar, planear, ejecutar, verificar), de unas 2 a 3 horas. **No hay datos históricos propios: la estimación puede fallar en ±50 %.**

| Incremento | Sesiones (mín. a máx.) |
|------------|------------------------|
| I0 Cimientos y poda (con la spec de arquitectura y el retiro de Mercado Pago) | 3 a 4 |
| I1 Acceso y seguridad mínima | 4 a 6 |
| I2 Base visual y landing | 4 a 6 |
| I3 Clientes, motos, planes y precios (con el test de arquitectura) | 5 a 7 |
| I4 Libro de cuenta mensual | 6 a 10 |
| I5 Deudores y recibo imprimibles | 4 a 6 |
| I6 Carga inicial, despliegue y piloto | 4 a 6 |
| **Total hasta el piloto (I0 a I6)** | **30 a 45 sesiones, de 60 a 135 horas** |
| I7 Días y visitantes | 4 a 6 |
| I8 Informes completos y aviso de cobro por WhatsApp | 5 a 8 |
| I9 Matriz de permisos | 5 a 8 |
| **Total I0 a I9** | **44 a 67 sesiones, de 88 a 201 horas** |

El libro de cuenta (I4) pesa más porque concentra las reglas de cobro: pago aplicado al cargo más antiguo, cargos que se generan al abrir la app y días de atraso.

### 5.4 Costo del trabajo propio

Las horas son del dueño y no se pagan en efectivo. Si se valoran, 60 a 135 horas hasta el piloto es el costo más grande del proyecto, mucho mayor que la infraestructura del primer año ($196.188 a $1.059.444). Por eso importa más no inflar el alcance que ahorrar unos dólares de hospedaje.

## 6. Viabilidad

### 6.1 Técnica: viable con tres validaciones tempranas

| Aspecto | Qué se sabe | Riesgo | Cómo se valida |
|---------|-------------|--------|----------------|
| Base de código | Ya hay Spring Boot 3.4.3, Java 17, Angular 19, PostgreSQL, CI y archivos de despliegue | Casi sin pruebas (`contextLoads`), sin migraciones de esquema y con módulos genéricos que sobran | I0: poda, spec de arquitectura, pruebas de las reglas desde el Anexo A y herramienta de migraciones; la estructura limpia se estrena en I3 (RNF-23 a RNF-25) |
| Complejidad del negocio | Pocas reglas, calculables en código; unas 30 motos y 2 a 3 usuarios | Bajo; el riesgo está en que las reglas de cobro salgan exactas | Casos dorados CD-01 a CD-24 con calculadora de referencia ya verificada |
| Memoria del dyno | 0,5 GB en Eco y en Basic ([Heroku, precios](https://www.heroku.com/pricing)) | Spring Boot con JPA y JasperReports puede quedarse corto | **Validación 1:** medir el uso de memoria con la imagen del contenedor y ajustar `-Xmx` antes de I5; si no cabe, subir de dyno (Standard-2X, 1 GB, USD 50) pasaría la infraestructura del escenario B de $82.000 a unos $229.000 al mes (USD 70 con Vercel Pro) y la del escenario D de $16.000 a unos $163.000 (USD 50) |
| Arranques en frío | El dyno Eco se duerme y Neon Free se apaga a los 5 minutos | Dos arranques en frío seguidos hacen lenta la primera pantalla | **Validación 2:** medir la primera carga; diseño con carga perezosa de cargos (RNF-10), esqueleto de carga y aviso "Despertando el servidor…" |
| Respaldo | Neon Free guarda solo 6 horas de historial | Un error destructivo no se podría deshacer pasado ese tiempo | **Validación 3:** exportación semanal propia (RF-26) probada con una restauración antes del piloto |
| Horas del Eco | 1.000 horas compartidas al mes ([Heroku, Eco Dyno Hours](https://devcenter.heroku.com/articles/eco-dyno-hours)) | Un dyno siempre activo gasta unas 720 | Sin riesgo si no hay otras apps Eco en la misma cuenta |
| Alojamiento del frontend | Vercel Hobby restringe el uso comercial y el dueño sigue en él (P18) | Cuenta pausada | Salida preparada: servir el frontend desde el mismo dyno (escenario D) |
| Crédito de estudiante | USD 13 al mes por 24 meses ([Heroku, programa para estudiantes](https://www.heroku.com/github-students)) | Termina y el costo pasa al dueño; el programa no aclara el uso comercial | Presupuestar desde 2028 y confirmar el uso permitido (P24) |

### 6.2 Económica: viable, con el costo del frontend como punto sensible

- El recaudo de 2025 en el Excel fue del orden de $300.000 a $370.000 al mes y la capacidad de 25 a 30 motos con mensualidad de $25.000 daría $625.000 a $750.000 al mes.
- Con el escenario D (o A), la infraestructura cuesta del 4,4 % al 5,4 % de ese recaudo. Con B, entre el 22,1 % y el 27,2 %.
- **Punto de equilibrio:** con B, la app se paga si evita dejar de cobrar unos 3,3 cobros de $25.000 al mes. Con D, si evita menos de 1.
- **Según el dueño, casi todos los clientes pagan después de su fecha y es raro que paguen el mismo día (P21).** El beneficio principal de la app no es cobrar lo que hoy se pierde sino cobrar antes, saber quién está atrasado y cuántos días, y no calcularlo a mano. No hay una cifra en pesos de lo que se deja de cobrar; se mide en el piloto con los días promedio de atraso y el porcentaje de pagos hechos dentro de N días, comparados con el cuaderno (N6, P23). Los beneficios no monetarios sí son claros: tiempo de cálculo, confianza en las cifras y no depender de una libreta.
- **Conclusión:** económicamente viable. Hoy el costo de bolsillo es USD 0 gracias al crédito de estudiante y al plan gratis de Vercel; desde 2028 pasa a $16.349 o $22.889 al mes, que el recaudo cubre con holgura. Un cambio a Vercel Pro (escenario B) sería viable pero costoso para este negocio.

### 6.3 Operativa: el riesgo real es la adopción

- El Excel falló por olvido de registrar, no por faltas técnicas. Lo que decide el éxito es que quien recibe el dinero lo anote en el momento.
- Lo que ayuda: registrar un pago en 3 toques o menos, la confirmación visible del pago (A6 del Anexo C), el cuaderno como respaldo durante el piloto y un boceto de la pantalla revisado por quien cobra antes de programarla.
- Lo que hay que medir en el piloto: cuántos pagos se anotan en el día y cuántos con retraso, y los días promedio de atraso de los clientes.
- Como casi todos pagan tarde, la lista de deudores va a estar llena casi todos los meses. Si la app marca a todos en rojo, se vuelve ruido y se deja de mirar. Por eso hace falta distinguir el atraso reciente del atraso largo (RF-38) y por eso el aviso de cobro por WhatsApp (RF-22) pasa de deseable a recomendable.

### 6.4 Legal

- La app guarda alias, teléfono opcional y placa opcional de vecinos: son datos personales y puede aplicar la Ley 1581 de 2012 (protección de datos personales). Conviene revisar con alguien que sepa qué aviso de privacidad y qué registro corresponden antes de guardar teléfonos (RNF-07). Esto no es asesoría legal.
- La factura electrónica no se necesita; se confirmó que basta el comprobante interno (D18).

## 7. Cronograma tentativo

El dueño dedica unas 2 horas al día o día por medio, con más o menos según el día (P19): entre 7 y 14 horas por semana. Con las horas de la sección 5.3:

| Dedicación | Horas por semana | Semanas hasta abrir el piloto (mín. a máx.) |
|------------|------------------|---------------------------------------------|
| 2 horas día por medio | 7 | 8,6 a 19,3 |
| 2 horas todos los días | 14 | 4,3 a 9,6 |

Es decir, entre 1 mes y 4 meses y medio. Se recalcula con las horas reales después de I1.

Después sigue el piloto: dos cortes de mes sin diferencias entre app y cuaderno, es decir, al menos unos dos meses.

| Hito | Entrega | Criterio de salida |
|------|---------|--------------------|
| H0 | Repo listo para trabajar con IA (I0) | `verify`, `lint` y `build` en verde tras la poda |
| H1 | Acceso y seguridad mínima (I1) | CS-01 a CS-08 en verde |
| H2 | Landing y login con el diseño nuevo (I2) | Aprobado por el dueño; sin datos inventados |
| H3 | Clientes y precios (I3) | CD-15, CD-16 y CD-20 en verde |
| H4 | Libro de cuenta (I4) | CD-04 a CD-09, CD-11, CD-12, CD-14, CD-17 a CD-19 y CD-22 a CD-24 en verde |
| H5 | Deudores y recibo (I5) | La lista coincide con CD-05 y CD-13 |
| **H6** | **Piloto abierto (I6)** | Carga inicial revisada uno por uno con la familia |
| H7 | Uso real | Dos cortes de mes sin diferencias |

## 8. Riesgos de planificación

| # | Riesgo | Probabilidad e impacto | Qué se hace |
|---|--------|------------------------|-------------|
| 1 | El alcance sigue creciendo | Alta, impacto alto | Control de cambios (3.4) y piloto antes de lo "bonito" |
| 2 | La adopción falla como con el Excel | Media, impacto muy alto | Sección 6.3; cuaderno en paralelo |
| 3 | Vercel Hobby pausa la cuenta por uso comercial | Media, impacto medio | Riesgo aceptado por el dueño (P18); salida a D preparada |
| 4 | El dyno no aguanta Spring Boot con JasperReports | Media, impacto medio | Validación 1 antes de I5 |
| 5 | Arranques en frío lentos molestan a quien cobra | Media, impacto medio | Validación 2; diseño de RNF-10 |
| 6 | Pérdida de datos por historial corto de Neon Free | Baja, impacto alto | Validación 3 |
| 7 | La estimación de esfuerzo se queda corta | Alta, impacto medio | Medir las primeras sesiones y recalcular después de I1 |
| 8 | Termina el crédito de estudiante de Heroku y el costo pasa al dueño | Cierta a finales de 2027, impacto bajo | Presupuestar de USD 5 a 7 al mes desde 2028 y confirmar el uso permitido (P24) |

El registro completo de riesgos está en `ANALISIS_REQUISITOS.md`, sección 11.

## 9. Supuestos

- Un solo dyno web y una sola base de datos.
- Dos o tres personas usan la app; nadie más inicia sesión.
- Los precios y límites de las plataformas son los consultados el 12 de noviembre de 2026 y pueden cambiar.
- La TRM usada es la del 10 de noviembre de 2026.
- El crédito de estudiante de Heroku (USD 13 al mes durante 24 meses) está vigente hasta finales de 2027 y cubre el dyno (P22).
- El dueño dedica unas 2 horas al día o día por medio, de 7 a 14 horas por semana, con variaciones (P19).
- Quien cobra acepta registrar en la app durante el piloto.

## 10. Decisiones

### 10.1 Respondidas por el dueño (2026-11-12)

| ID | Pregunta | Respuesta | Efecto |
|----|----------|-----------|--------|
| P18 | ¿Dónde va el frontend? | El proyecto es un monorepo; el frontend está en Vercel con el plan gratuito y por ahora no se paga el plan Pro porque no lo amerita | Escenario A; riesgo aceptado; salida a D preparada |
| P19 | ¿Cuántas horas por semana? | Unas 2 horas al día o día por medio, con más o menos según el día | De 7 a 14 horas por semana (sección 7) |
| P20 | ¿Qué tope mensual de infraestructura? | Por ahora usa el plan gratuito de estudiante de Heroku; cuando toque pasar a un plan de pago lo pensará | Sin tope fijo; USD 0 de bolsillo mientras dure el crédito |
| P21 | ¿Cuántas mensualidades se cobran tarde? | La mayoría de los clientes paga después de la fecha; es raro que paguen el mismo día | Nuevos RN-22, RF-38 y CD-24; RF-22 sube a recomendable (S) y pasa a I8 |
| P22 | ¿Cuándo termina el crédito de estudiante de Heroku? | A finales de 2027 | Cerca de 13 meses con USD 0 de bolsillo; desde 2028 pasa a USD 5 a 7 al mes |
| P23 | ¿El cuaderno trae la fecha real de pago de cada cliente? | Trae solo la fecha en que el cliente entró al parqueadero, que es su día de pago, no la fecha en que pagó | Sirve para cargar el día de pago de cada cliente (I6), pero no hay línea base de atraso: se mide desde el piloto (N6) |

### 10.2 Pendientes

| ID | Pregunta | Mi propuesta |
|----|----------|--------------|
| P24 | ¿El programa de estudiantes de Heroku permite el uso comercial de este parqueadero? Las páginas del programa no lo aclaran | Preguntarle a Heroku o revisar los términos antes del piloto; si no lo permite, pasar a un plan de pago (USD 5 a 7 al mes) |

## 11. Cierre de la etapa

La planificación se da por cerrada cuando:

- [x] P18 a P23 tienen respuesta; solo queda P24, que no bloquea.
- [x] El dueño aprobó el alcance hasta el piloto (3.1) y el orden de incrementos el 2026-11-23.
- [ ] Se acepta el cronograma de la sección 7 (de 4 a 19 semanas hasta el piloto).

Falta aceptar el cronograma; no impide empezar I0, porque el alcance ya está aprobado. P24 no bloquea el cierre; conviene resolverla antes del piloto. I0 ya cuenta con los requisitos del análisis.

## Fuentes (consultadas el 2026-11-12)

- [Heroku, precios de dynos](https://www.heroku.com/pricing)
- [Heroku, programa para estudiantes de GitHub](https://www.heroku.com/github-students)
- [Heroku, cómo funciona el programa para estudiantes](https://help.heroku.com/Z3RHNRHD/how-does-the-heroku-for-github-students-program-work)
- [Heroku, horas del dyno Eco](https://devcenter.heroku.com/articles/eco-dyno-hours)
- [Neon, precios](https://neon.com/pricing)
- [Vercel, guía de uso justo y uso comercial](https://vercel.com/docs/limits/fair-use-guidelines)
- [Vercel, precios](https://vercel.com/pricing)
- [TRM del 10 de noviembre de 2026](https://www.dolar-colombia.com/2026-11-10)
