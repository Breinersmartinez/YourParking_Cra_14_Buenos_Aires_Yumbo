# Skills de terceros

Estas skills se incorporaron desde repositorios públicos y conservan su licencia original. Solo se dejan las que este proyecto usa: auditoría de seguridad antes del piloto (I6), diseño de la landing (I2) y animaciones (Anexo C del análisis). Las demás de los mismos repositorios (Swift, Expo, Apple, toasts de React y otras de animación o interfaz sin uso previsto) se quitaron el 2026-11-12 y siguen en el historial de git. Cada una
vive en `skills/<nombre>/` con su `SKILL.md` y sus archivos de apoyo (`references/`, `assets/`,
`scripts/`, `library/`), igual que las skills del bucle.

| Skill | Origen | Autor | Licencia |
|-------|--------|-------|----------|
| `security-audit` | https://github.com/cloudflare/security-audit-skill | Cloudflare, Inc. | MIT |
| `design-taste-frontend` | https://github.com/Leonxlnx/taste-skill | Leonxlnx | MIT |
| `animate` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `animation-performance` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `choreograph` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `emil-design-eng` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `review-animations` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |

Los textos completos de las licencias están en `licenses/`.

## Notas de uso

- `security-audit` usa los validadores `validate-findings.cjs` y `validate-coverage-ledger.cjs`, que
  requieren Node.js. Una auditoría completa además necesita un sandbox del sistema operativo para
  ejecutar código del objetivo; sin él, los hallazgos quedan como `needs_validation`.
- `design-taste-frontend` incluye ~38 MB de assets (fotos, efectos, componentes) y scripts `.mjs`
  que se ejecutan con Node.js.
- `review-animations` trae `disable-model-invocation: true`: solo se activa cuando se invoca explícitamente.
- `design-taste-frontend` trae un hook `Stop` que ejecuta `scripts/gate.mjs` mientras la skill está activa y crea `.taste-skill/` en el proyecto (ignorada en `.gitignore`). Se usa solo en la landing (I2). Descarga fotos de Wikimedia y fuentes de Google Fonts al usarla.
- Las skills `animate`, `animation-performance`, `choreograph` y `emil-design-eng` mencionan en el texto otras skills de Emil Kowalski que ya no están (`improve-animations`, `pick-ui-library`); se ignoran esas menciones.
