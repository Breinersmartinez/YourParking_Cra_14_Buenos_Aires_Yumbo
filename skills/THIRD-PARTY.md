# Skills de terceros

Estas skills se incorporaron desde repositorios públicos y conservan su licencia original. Cada una
vive en `skills/<nombre>/` con su `SKILL.md` y sus archivos de apoyo (`references/`, `assets/`,
`scripts/`, `library/`), igual que las skills del bucle.

| Skill | Origen | Autor | Licencia |
|-------|--------|-------|----------|
| `security-audit` | https://github.com/cloudflare/security-audit-skill | Cloudflare, Inc. | MIT |
| `design-taste-frontend` | https://github.com/Leonxlnx/taste-skill | Leonxlnx | MIT |
| `animate` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `animate-expo` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `animation-performance` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `animation-vocabulary` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `apple-design` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `ask-sonner` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `break-ui` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `choreograph` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `emil-design-eng` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `find-animation-opportunities` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `gestures` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `improve-animations` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `mobile-native` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `pick-ui-library` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `prototype` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `remove-animations` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `review-animations` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |
| `write-swift` | https://github.com/emilkowalski/skills | Emil Kowalski | MIT |

Los textos completos de las licencias están en `licenses/`.

## Notas de uso

- `security-audit` usa los validadores `validate-findings.cjs` y `validate-coverage-ledger.cjs`, que
  requieren Node.js. Una auditoría completa además necesita un sandbox del sistema operativo para
  ejecutar código del objetivo; sin él, los hallazgos quedan como `needs_validation`.
- `design-taste-frontend` incluye ~38 MB de assets (fotos, efectos, componentes) y scripts `.mjs`
  que se ejecutan con Node.js.
- Varias skills de Emil Kowalski (`pick-ui-library`, `prototype`, `review-animations`) traen
  `disable-model-invocation: true`: solo se activan cuando se invocan explícitamente.
