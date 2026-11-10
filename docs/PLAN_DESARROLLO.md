# Plan de desarrollo: ciclo de vida y harness

**Estado:** borrador v0.7 · 2026-11-06
**Depende de:** [`ANALISIS_REQUISITOS.md`](./ANALISIS_REQUISITOS.md) (requisitos RF/RNF, reglas RN, casos dorados CD)

Este plan responde dos preguntas: **en qué orden se construye** y **cómo se trabaja con la IA sin perder el control**. Del curso ([Ingeniería de Aplicaciones con IA](https://ingenieria-aplicaciones-ia.netlify.app/)) se usa solo el harness y la forma de trabajar con la IA; no se construyen agentes.

---

## 1. Ciclo de vida aplicado

Las seis fases no se recorren una sola vez en cascada. La fase 1 se hace ahora para todo el producto; las fases 2 a 5 se repiten en **cada incremento** (sección 5), con un entregable pequeño que se puede verificar.

| Fase | Qué se hace aquí | Entregable | Quién | Cómo se verifica |
|------|------------------|------------|-------|------------------|
| 1. Análisis de requisitos | Entender el negocio real y fijar reglas y casos | `ANALISIS_REQUISITOS.md` | Dueño decide; la IA entrevista y redacta | Las preguntas P1 a P4 respondidas; casos dorados confirmados con la familia |
| 2. Diseño | Una spec por incremento: modelo, pantallas, casos borde | `docs/specs/NN-nombre.md` (7 secciones del curso) | Dueño decide; la IA propone | Dos personas leen la spec y entienden lo mismo |
| 3. Implementación | Una tarea del plan a la vez, pruebas primero para las reglas | Código en una rama por incremento | La IA escribe; el dueño revisa | Pruebas, lint y build en verde |
| 4. Pruebas | Pruebas unitarias de las reglas, de integración de la API y una prueba de recorrido de la pantalla principal | Suite con los casos dorados | La IA escribe; revisión en sesión nueva | Casos CD-xx en verde; CI en verde |
| 5. Despliegue | Piloto en paralelo con el cuaderno, luego uso real | Aplicación en producción y respaldo | Dueño | Criterio de salida del incremento I6 |
| 6. Mantenimiento | Correcciones y mejoras según lo que se aprenda | Incremento I7 en adelante | Dueño y la IA | Mismo mini-ciclo |

**Mini-ciclo de cada incremento** (el bucle del curso, con los skills que ya están en `skills/`):

1. `especifica-encargo`: convierte el pedido en un encargo con criterio de aceptación escrito antes de programar.
2. `planea-trabajo`: lo baja a 7 pasos o menos, cada uno con su comprobación.
3. `ejecuta-plan`: un paso por sesión, comprueba y se detiene.
4. `valida-resultado`: en una **sesión nueva**, contra el criterio escrito en el paso 1.
5. Si falla, se vuelve al encargo; no se parcha el resultado.

## 2. Harness

El harness es lo que rodea al modelo: qué contexto recibe, qué herramientas tiene y qué permisos. En el curso, el resultado cambia más por lo que el modelo sabe del proyecto que por el modelo.

| Componente | Decisión | Estado |
|------------|----------|--------|
| **Contexto** | `AGENTS.md` (convenio portable) con el contexto del proyecto y `CLAUDE.md` que solo lo importa (`@AGENTS.md`). Máximo unas 60 líneas; cada línea debe cambiar lo que hace la IA | Hecho |
| **Prueba de carga del contexto** | Si el nombre del archivo no coincide, la herramienta lo ignora sin avisar. En una sesión nueva pedir "¿qué reglas del proyecto ves?" y comprobar que cita `America/Bogota` y los fuera de alcance | Pendiente |
| **Permisos** | Se configuran en la herramienta, no en el prompt (ver 2.1) | Pendiente |
| **Skills** | Instalar los 4 de `skills/` en `.claude/skills/` y pasar las 4 pruebas del curso: se activa cuando debe, no se activa cuando no debe, resultado estable, le sirve a otra persona. Un skill nuevo solo a la tercera repetición de un procedimiento | Pendiente |
| **Specs** | Una por incremento en `docs/specs/`, con resumen, objetivos, fuera de alcance, diseño, casos borde, criterios de aceptación y decisiones. Spec, plan y tareas son documentos distintos | Plantilla lista en el curso |
| **Verificación** | Los casos dorados del Anexo A son pruebas automáticas. Puerta antes de cualquier commit: `./mvnw -B verify`, `npm run lint` y `npm run build` | Pendiente: hoy hay una sola prueba |
| **Revisión** | La sesión que revisa no es la que escribió | Práctica |
| **Entorno seguro** | La IA trabaja contra la base local de `docker-compose` (`make up SVC=db`), nunca contra la base de producción; no lee `.env` ni `data/`. | Pendiente |
| **Medición** | `docs/decisiones.md` por incremento: decisiones que la IA tomó sola ("¿qué decidiste que yo no te dije?"), incoherencias encontradas, pasos manuales y pruebas añadidas | Pendiente |

### 2.1 Permisos propuestos (`.claude/settings.json`)

Sigue la política del curso: leer, escribir y correr pruebas sin preguntar; borrar, instalar dependencias, commit y push con aprobación; los secretos fuera de alcance. Es una **propuesta**: aplícala tú y compruébala con `/permissions` en Claude Code.

```json
{
  "permissions": {
    "allow": [
      "Read",
      "Edit",
      "Bash(./mvnw:*)",
      "Bash(npm run lint:*)",
      "Bash(npm run build:*)",
      "Bash(npm test:*)",
      "Bash(git status:*)",
      "Bash(git diff:*)",
      "Bash(git log:*)",
      "Bash(git branch:*)"
    ],
    "ask": [
      "Bash(git commit:*)",
      "Bash(git push:*)",
      "Bash(rm:*)",
      "Bash(npm install:*)",
      "Bash(npm ci:*)",
      "Bash(docker:*)",
      "Bash(make:*)"
    ],
    "deny": [
      "Read(./.env)",
      "Read(./backend/.env)",
      "Read(./backend/parking-management-api.env)",
      "Read(./data/**)"
    ]
  }
}
```

Dos advertencias: una regla `deny` de lectura no cubre todo lo que una herramienta pueda hacer con `cat` desde la terminal, así que lo que de verdad protege es que el `.env` de producción no esté al alcance; y bloquear `data/` impide que la IA lea el Excel real. Para la carga inicial (I6) se relaja a propósito y por una sesión.

## 3. ¿Dónde va un LLM dentro del producto?

Usar IA para **construir**: sí. Poner un LLM **dentro del producto**: se pregunta componente por componente con la prueba de necesidad del curso: si se quita el modelo, ¿el componente deja de existir o solo queda más feo?

| Componente | ¿LLM? | Razón |
|------------|-------|-------|
| Cargos, saldos, aplicación de pagos | No | Reglas exactas, dinero, se necesita el mismo resultado siempre |
| Registro de pagos, días y visitantes | No | Entrada estructurada: un formulario |
| Deudores y resumen del mes | No | Una consulta a la base |
| Mensaje de cobro por WhatsApp | No | Una plantilla de texto |
| Chatbot que trae el repo | No | "¿Cuánto debe X?" es una pantalla; sin el modelo no se pierde nada |
| Leer una foto del cuaderno (manuscrita) | Candidato futuro | Entrada abierta; sin el modelo la función no existiría. Solo con revisión humana de cada línea. No está en la v1 |

## 4. Reglas de oro para trabajar con la IA en este repo

1. **Contexto antes que código:** si algo sale incoherente, se corrige `AGENTS.md` o la spec y se regenera; no se parcha la pieza.
2. **Sin plan no se ejecuta; sin verificar no se hace commit.**
3. **Una tarea por sesión.** Sesiones cortas; revisión en sesión nueva.
4. **Las reglas de cobro nacen en el Anexo A y en una prueba** antes de existir en el código.
5. **La IA no decide el negocio.** Si una duda no se responde leyendo el material (por ejemplo P1), se pregunta; si la IA la decidió sola, se anota en `docs/decisiones.md`.
6. **Datos reales fuera del repositorio y fuera del alcance de la IA.** Fixtures con nombres ficticios.

## 5. Incrementos

Cada uno termina con algo que se puede usar o comprobar. Las reglas de cobro (I3) van antes que los visitantes (I4) porque es donde duele el cuaderno.

| # | Incremento | Requisitos | Terminado cuando |
|---|------------|------------|------------------|
| **I0** | **Cimientos y poda:** `.gitignore` con `data/`, contexto, permisos, skills instalados, comandos verificados, etiqueta `legacy-generic`, quitar módulos fuera de alcance (con aprobación), decidir migraciones, alinear la licencia (el README dice MIT y el archivo `LICENSE` es Apache-2.0) | RNF-06, RNF-09 | `./mvnw -B verify`, `npm run lint` y `npm run build` pasan tras la poda; no quedan referencias a módulos eliminados (búsqueda en el código); la prueba de carga del contexto pasa |
| **I1** | **Usuarios, roles y permisos:** inicio de sesión propio con JWT, roles configurables y matriz de permisos por rol, módulo y acción administrada por el `ADMIN` | RF-24, RF-32 a RF-34 | Sin token válido la API responde 401; un rol sin un permiso recibe 403 aunque el botón esté oculto (una prueba por módulo y acción); el `ADMIN` conserva todos los permisos y no se puede editar; un cambio en la matriz rige en la siguiente petición. |
| **I2** | Clientes, motos, planes y precios (con vigencia y precio propio por plan) | RF-01 a RF-04, RF-16, RF-17 | Un administrador crea un cliente con 2 motos (una sin placa), cambia un precio con vigencia y crea un plan por días con precio propio de $3.000 que convive con la tarifa estándar de $6.000 (CD-15, CD-16 y CD-20); un rol sin permiso sobre precios recibe 403 (prueba) |
| **I3** | **Libro de cuenta:** cargos automáticos, pagos, anulaciones, estado de cuenta y "cuaderno digital"; incluye el pago inicial en el alta | RF-05 a RF-10, RF-25, RF-27, RF-28 | CD-04 a CD-09, CD-11, CD-12, CD-14, CD-17 a CD-19, CD-22 y CD-23 en verde como pruebas; la pantalla principal coincide con la calculadora sobre datos de prueba |
| **I4** | Días de cliente y visitantes | RF-11 a RF-13, RF-15 | CD-01 a CD-03, CD-10 y CD-13 en verde; cobro de visitante en 3 toques o menos (recorrido medido a mano) |
| **I5** | **Informes e impresión** (JasperReports) | RF-18, RF-19, RF-21, RF-29 a RF-31 (RF-30 si alcanza el tiempo) | El resumen del mes coincide con la suma de pagos y cobros; la lista de deudores coincide con CD-05 y CD-13; los PDF se generan dentro del contenedor de Heroku (fuentes y memoria probadas) y sus saldos coinciden con los de la pantalla |
| **I6** | Carga inicial, respaldo, despliegue (Heroku y Vercel ya están configurados en el repo: `heroku.yml`, `frontend/vercel.json` y `docs/DEPLOYMENT.md`) y **piloto en paralelo** con el cuaderno | RF-23, RF-26 | Umbral propuesto: 2 cortes de mes sin diferencias entre app y cuaderno, o con diferencias explicadas; la persona que cobra registra los pagos en la app |
| **I7** | Mejoras según lo aprendido | RF-14, RF-20, RF-22, RF-34 | Se define con los datos del piloto |

## 6. Definición de terminado (cada incremento)

- [ ] La spec del incremento existe y sus criterios de aceptación son de sí o no.
- [ ] Los casos dorados del incremento son pruebas automáticas y están en verde.
- [ ] `./mvnw -B verify`, `npm run lint` y `npm run build` en verde.
- [ ] Cada endpoint nuevo tiene una prueba de autorización: sin token responde 401 y sin el permiso de la matriz responde 403.
- [ ] La revisión la hizo una sesión nueva contra el criterio escrito (`valida-resultado`).
- [ ] `docs/decisiones.md` anota qué decidió la IA sin que se lo dijeran.
- [ ] Ninguna llave, dato real ni nombre real en el código, las pruebas o los documentos.
- [ ] La documentación afectada (`docs/`) quedó actualizada.

## 7. Siguiente paso

1. Las preguntas abiertas de la sección 12.2 de `ANALISIS_REQUISITOS.md` no bloquean I0; antes de I6 hay que responder P11 (respaldo de Neon).
2. Abrir una sesión nueva y correr I0 con el bucle: `especifica-encargo` sobre "dejar el repo listo para trabajar con IA".
3. Con I0 cerrado, escribir la spec de I1 (usuarios, roles y permisos).
