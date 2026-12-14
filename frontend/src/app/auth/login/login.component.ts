import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { EMPTY, catchError, finalize } from 'rxjs';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { LogoComponent } from '../../shared/ui/logo.component';
import { ThemeToggleComponent } from '../../shared/ui/theme-toggle.component';
import type { AuthResponse } from '../../core/models';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterLink, LogoComponent, ThemeToggleComponent],
  template: `
    <div class="flex min-h-screen flex-col bg-ink-950">
      <div class="mx-auto flex h-16 w-full max-w-[1080px] items-center justify-between px-5">
        <a routerLink="/" class="btn-ghost min-h-11 px-2.5 text-[15px]">Volver al inicio</a>
        <app-theme-toggle boton="btn-ghost h-11 w-11 p-0"></app-theme-toggle>
      </div>

      <main id="main-content" tabindex="-1" class="flex flex-1 items-center justify-center px-4 pb-12 pt-4 outline-none">
        <div class="card sube w-full max-w-[400px] p-7">
          <div class="mb-6 flex flex-col items-center text-center">
            <app-logo [tamano]="64" [cae]="true"></app-logo>
            <h1 class="mt-3.5 text-2xl font-bold tracking-tight text-white">Ingreso del personal</h1>
            <!-- RF-37: el nombre llega del GET público sin detener el formulario; si falla, no se muestra (RNF-10). -->
            <p class="mt-1 min-h-5 break-all text-sm text-neutral-400">
              @if (nombre) {
                <span class="funde">{{ nombre }}</span>
              }
            </p>
          </div>

          <form class="grid gap-4" (ngSubmit)="onSubmit()">
            <div>
              <label for="email" class="label">Correo electrónico</label>
              <input
                id="email"
                type="email"
                required
                [(ngModel)]="email"
                name="email"
                autocomplete="username"
                [disabled]="isLoading"
                class="input min-h-11 bg-ink-950 text-[15px]"
              />
            </div>
            <div>
              <label for="password" class="label">Contraseña</label>
              <input
                id="password"
                type="password"
                required
                [(ngModel)]="password"
                name="password"
                autocomplete="current-password"
                [disabled]="isLoading"
                class="input min-h-11 bg-ink-950 text-[15px]"
              />
            </div>

            <div aria-live="polite">
              @if (error) {
                <p class="sube sube-rapido rounded-lg border border-danger-500/40 bg-danger-500/10 px-3.5 py-3 text-sm text-danger-500">
                  {{ error }}
                </p>
              }
            </div>

            <!-- Mientras espera, el botón conserva su color: con opacidad, el texto blanco baja de AA en el tema claro (CA6). -->
            <button type="submit" [disabled]="isLoading" class="btn-primary min-h-11 w-full text-[15px] disabled:opacity-100">
              @if (isLoading) {
                <span class="h-4 w-4 animate-spin rounded-full border-2 border-sobre-relleno/35 border-t-sobre-relleno"></span>
                Ingresando
              } @else {
                Ingresar
              }
            </button>
            <p class="min-h-5 text-center text-[13px] text-neutral-400" aria-live="polite">
              @if (despertando) {
                Despertando el servidor…
              }
            </p>
          </form>
        </div>
      </main>
    </div>
  `,
})
export class LoginComponent implements OnInit {
  email = '';
  password = '';
  error = '';
  isLoading = false;
  nombre = '';
  despertando = false;
  private avisoDespertar?: ReturnType<typeof setTimeout>;

  constructor(
    private api: ApiService,
    private auth: AuthService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    this.api.getNegocio().pipe(catchError(() => EMPTY)).subscribe((negocio) => (this.nombre = negocio.nombre));
  }

  onSubmit(): void {
    this.isLoading = true;
    this.error = '';
    // RNF-10 (A4): el servidor puede estar dormido y tardar en responder; a los 3 s se dice, para que no parezca colgado.
    this.avisoDespertar = setTimeout(() => (this.despertando = true), 3000);

    this.api.login(this.email, this.password).pipe(finalize(() => this.terminarEspera())).subscribe({
      next: (data: AuthResponse) => {
        // Desde I1 las credenciales malas responden 401; un 200 sin token sería una falla del servidor.
        if (!data.token) {
          this.error = 'No se pudo iniciar sesión.';
          this.isLoading = false;
          return;
        }

        this.auth.login({
          token: data.token,
          email: data.email,
          firstName: data.firstName,
          lastName: data.lastName,
          role: data.role,
        });

        this.isLoading = false;
        // D44(5): todos entran al panel, sin importar el rol.
        this.router.navigate(['/admin'], { replaceUrl: true });
      },
      error: (err: HttpErrorResponse) => {
        this.error = this.mensajeDeError(err);
        this.isLoading = false;
      },
    });
  }

  // RNF-13: desde el sexto intento fallido en un minuto la API responde 429 y dice en Retry-After cuánto esperar (CS-01).
  private mensajeDeError(err: HttpErrorResponse): string {
    if (err.status === 0) return 'No hay conexión con el servidor. Intente de nuevo.';
    if (err.status === 429) {
      const segundos = Number(err.headers.get('Retry-After'));
      return segundos > 0
        ? `Demasiados intentos. Espere ${segundos} segundos.`
        : 'Demasiados intentos. Espere un momento.';
    }
    if (err.status === 401) return 'Correo o contraseña incorrectos.';
    return err.error?.message || 'No se pudo iniciar sesión.';
  }

  private terminarEspera(): void {
    clearTimeout(this.avisoDespertar);
    this.despertando = false;
  }
}
