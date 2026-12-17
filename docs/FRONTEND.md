# Frontend — Angular 19

SPA de **YourParking** construida con **Angular 19**, **Angular CLI**, **TypeScript** y **Tailwind CSS**, con el sistema de diseño que se describe abajo. Se sirve estáticamente con **Nginx** y usa **HashRouter**.

---

## Comandos

```bash
cd frontend
npm install              # instalar dependencias
npm start                # servidor de desarrollo (puerto 4200)
npm run build            # build (configuración production por defecto)
npm run build:prod       # build de producción (ng build --configuration production)
```

Ejecuta `npx ng build` o `npx ng serve` si no tienes el CLI de Angular global.

---

## Estructura

```
frontend/
├── angular.json                 # Configuración de Angular CLI (build, fileReplacements)
├── tsconfig*.json               # Configuración de TypeScript
├── public/                      # favicon
└── src/
    ├── index.html               # Punto de entrada
    ├── main.ts                  # Bootstrap de la aplicación
    ├── styles.css               # Utilities y componentes CSS (Tailwind)
    ├── environments/            # Configuración por entorno (apiUrl)
    │   ├── environment.ts
    │   └── environment.prod.ts
    └── app/
        ├── app.config.ts        # Providers de la app (router con HashRouter, HTTP)
        ├── app.routes.ts        # Sistema de rutas
        ├── landing/             # Landing pública y directiva appAparece
        ├── auth/                # login
        ├── layouts/             # AdminLayoutComponent
        ├── pages/               # Páginas del panel admin
        ├── core/                # Servicios, guards, interceptors, modelos y enums
        │   ├── services/api.service.ts   # Cliente API centralizado
        │   ├── services/auth.service.ts  # Sesión y autenticación
        │   ├── services/auth.interceptor.ts  # Inyecta el JWT en cada request
        │   ├── guards/auth.guard.ts      # Guard de autenticación
        │   └── models.ts / enums.ts
        └── shared/              # UI reutilizable, iconos, formato.ts (moneda y fechas) y errores.ts
```

---

## Sistema de rutas (`app.routes.ts`)

Usa **HashRouter** (configurado en `app.config.ts` con `withHashLocation()`). El guard `authGuard` protege las rutas autenticadas y redirige a `/login` si no hay sesión.

| Ruta | Componente | Acceso |
| ---- | ---------- | ------ |
| `/` | `LandingComponent` | Público |
| `/login` | `LoginComponent` | Público |
| `/admin` | `AdminLayoutComponent` → redirige a `/admin/clientes` | Autenticado |
| `/admin/clientes` | `ClientesComponent` | Autenticado |
| `/admin/clientes/nuevo` | `ClienteNuevoComponent` | Autenticado |
| `/admin/clientes/:id` | `ClienteDetalleComponent` | Autenticado; plan y bajas solo se ofrecen al `ADMIN` |
| `/admin/tarifas` | `RatesComponent` | Autenticado |
| `/admin/usuarios` | `UsersComponent` | Autenticado |
| `/admin/configuracion` | `ConfiguracionComponent` | Autenticado; guardar exige el permiso en el backend |
| `**` | Redirige a `/` | — |

---

## Sistema de diseño

- Colores, radios, sombras y tipografía viven solo en `src/styles.css` y `tailwind.config.js` (RNF-21). `styles.css` define variables CSS: tema oscuro en `:root` y claro en `:root[data-theme='light']`; Tailwind nombra esas variables. Los nombres no cambian; sus valores cumplen AA en los dos temas. En el tema claro `--white` es oscuro: es el «texto fuerte». El blanco sobre botones y rellenos es `text-sobre-relleno`.
- Clases de `styles.css`: `.btn-*`, `.card`, `.input`, `.label`, `.badge-*`. En la landing y el login, lo que se toca mide 44 px o más (RNF-01).
- Logo: `shared/ui/logo.component.ts` (`app-logo`), SVG en línea; con `cae`, el pin cae sobre la P (D50(6)).
- Animaciones (RNF-22, Anexo C): solo `transform` y `opacity`, en CSS. A1: `.aparece` con la directiva `appAparece` (`IntersectionObserver`, una vez); A2: `.esqueleto` y `.funde`; A3 y A5: `.sube` y `.sube-rapido`; el hundido de `.btn` (escala 0,97 en 100 ms). El bloque `prefers-reduced-motion` de la capa base apaga animaciones, transiciones y desplazamiento suave. El cambio de tema no se anima.
- Usuarios, Tarifas y Configuración solo heredan las variables y `shared/ui` (D50(9)); Clientes usa el mismo sistema.

## Salto al contenido

`app.component.ts` tiene el enlace «Saltar al contenido» (`href="#main-content"`), lo primero que recibe el foco. Con `withHashLocation`, el router tomaría `#main-content` como una ruta, así que el clic cancela la navegación, enfoca el `<main id="main-content" tabindex="-1">` de la página y lo desplaza con `scrollIntoView()`, que sigue el `scroll-behavior` de `styles.css` (D52). La landing, el login y el panel tienen un solo `<main>`, después de su cabecera; una pantalla nueva fuera del panel lleva el suyo.

## Datos del negocio

La landing y el login leen `GET /api/public/negocio` (`api.getNegocio()`): nombre, WhatsApp (también el Nequi) y dirección. Lo vacío no se muestra. Mientras carga, la landing muestra esqueletos; si falla, un aviso sin datos, y el login sigue sin el nombre (RNF-10). Ningún dato del negocio ni precio se escribe en el frontend (RF-36, RF-37).

---

## Servicios API

- **`core/services/api.service.ts`**: cliente HTTP centralizado (inyectable) que agrupa los endpoints por dominio (auth, users, clientes con motos y planes, rates, negocio).
- **`core/services/auth.interceptor.ts`**: interceptor HTTP que inyecta el token JWT en cada petición.
- **`core/services/auth.service.ts`**: gestiona la sesión (token, email, nombre, rol) con `isAuthenticated()`, `isStaff()`, `getRole()`, `logout()`, etc.
- **`core/guards/auth.guard.ts`**: protege las rutas del panel admin.

---

## Variables de entorno

Angular **no** tiene `.env` en tiempo de ejecución; la configuración se declara en `src/environments/` y el build de producción inyecta `environment.prod.ts` mediante `fileReplacements` (`angular.json`).

| Variable | Descripción |
| -------- | ----------- |
| `apiUrl` | URL base de la API backend (ej. `http://localhost:8080`). |

En Vercel, `VITE_API_URL` reemplaza `apiUrl` al construir; la misma URL va en `connect-src` de la CSP de `vercel.json`, o el navegador rechaza la llamada.

En Docker, la URL de la API se configura en tiempo de build con el build-arg `API_URL`, que reemplaza `apiUrl` en `environment.prod.ts` (`frontend/Dockerfile`).

> En desarrollo el CORS del backend ya permite `http://localhost:4200`.
