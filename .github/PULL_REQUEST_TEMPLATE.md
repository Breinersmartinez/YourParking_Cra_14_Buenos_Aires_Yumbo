<!--
Título del PR: tipo(alcance): resumen BSM-NN
- Tipos: feat, fix, perf, refactor, test, build, ci, chore, docs, style, revert.
- Alcances: backend, frontend, docs, ci, docker, db, metrics, release.
- El resumen lleva solo letras sin tilde, números, espacios y guion (máximo 100 caracteres).
- BSM-NN va con guion; la rama sí usa guion bajo (tipo/BSM_NN_NOMBRE).
Ejemplo: feat(backend): alta de clientes con motos BSM-03
Borra los comentarios y las secciones que no apliquen, o escribe "No aplica".
-->

## Contexto

<!-- ¿Qué problema resuelve o qué necesidad cubre? Dos o tres frases, con las palabras del negocio. -->

Rama: `tipo/BSM_NN_NOMBRE` · Incremento: I_

## Qué cambia

<!-- Lista corta de lo que hace este PR. -->

-

**Fuera de alcance** (queda para otra rama):

-

## Requisitos y casos

<!-- Los que este PR cumple. Cada regla de cobro nueva o cambiada debe tener su caso y su prueba. -->

- Requisitos: RF-__, RNF-__, RN-__
- Casos: CD-__, CS-__

## Cómo se comprobó

Automático:

- [ ] `./mvnw -B verify` en verde
- [ ] `npm run lint` y `npm run build` en verde
- [ ] Casos dorados del incremento como pruebas en verde

Manual (pasos para reproducirlo):

1.

Pantallas nuevas o cambiadas: adjunta captura a 360 px y a escritorio.

## Impacto

- **Base de datos:** ninguno / migración `____` (¿la versión anterior arranca con ella?, 4.4 de `docs/specs/00-cd-heroku.md`; si es la segunda de dos releases, ¿la primera ya está en verde en Heroku?)
- **API:** endpoints nuevos o cambiados y el permiso que exige cada uno (módulo + acción)
- **Configuración:** variables de entorno nuevas o cambiadas
- **Dependencias:** ninguna / `____` (necesita aprobación)
- **Despliegue:** nada especial / pasos antes o después de fusionar

## Seguridad y datos

- [ ] Cada endpoint nuevo tiene prueba de autorización (401 sin token, 403 sin permiso) y valida su entrada con `@Valid`
- [ ] Sin llaves, contraseñas ni datos reales (nombres, placas, teléfono, dirección)
- [ ] Dinero con `BigDecimal` y fechas de negocio en `America/Bogota` (si el PR toca cargos, pagos o ciclos)

## Calidad del código

- [ ] Sin piezas sin uso, comentarios que repitan el código, emojis ni datos de ejemplo
- [ ] Los comentarios explican el porqué y citan su `RN-xx` o `CD-xx`
- [ ] Puedo explicar con mis palabras cada archivo nuevo

## Revisión y decisiones

- [ ] Revisado en una sesión nueva contra el criterio escrito
- [ ] `docs/decisiones.md` anota lo que la IA decidió sin que se lo dijeran
- [ ] `docs/` al día (spec, API, esquema o despliegue, según lo que cambie)

## Riesgos y cómo deshacerlo

<!-- ¿Qué puede salir mal? Si falla en producción: revertir el commit de este PR (se fusiona con squash), dejando el archivo de la migración si la hay: una migración en `main` no se borra ni se edita, se deshace con otra (4.4 de `docs/specs/00-cd-heroku.md`). -->

## Notas para quien revisa

<!-- Dónde mirar primero, partes sin probar, preguntas abiertas. -->
