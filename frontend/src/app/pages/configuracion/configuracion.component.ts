import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';
import type { Negocio } from '../../core/models';

// RF-37: el ADMIN edita el nombre, el WhatsApp (que es también el Nequi, D50(2)) y la dirección del negocio.
// La protección es el permiso de configuración en la API; esta pantalla solo muestra lo que responde.
@Component({
  selector: 'app-configuracion',
  standalone: true,
  imports: [FormsModule, PageHeaderComponent],
  template: `
    <app-page-header title="Configuración del negocio" description="Datos de contacto para la página pública."></app-page-header>

    <div class="max-w-2xl">
      @if (cargando) {
        <p class="text-sm text-neutral-400">Cargando…</p>
      } @else {
        <form class="card space-y-5 p-5" (ngSubmit)="guardar()" novalidate>
          <div aria-live="polite">
            @if (error) {
              <div class="rounded-md border-l-4 border-danger-500 bg-danger-500/10 p-4">
                <p class="text-sm text-danger-500">{{ error }}</p>
              </div>
            }
            @if (guardado) {
              <div class="rounded-md border-l-4 border-success-500 bg-success-500/10 p-4">
                <p class="text-sm text-success-500">Datos guardados.</p>
              </div>
            }
          </div>

          <div>
            <label for="nombre" class="label">Nombre del negocio</label>
            <input id="nombre" name="nombre" class="input" maxlength="80" required [(ngModel)]="form.nombre"
              [attr.aria-invalid]="!!campos['nombre']" [attr.aria-describedby]="campos['nombre'] ? 'nombre-error' : null" />
            @if (campos['nombre']) {
              <p id="nombre-error" class="mt-1 text-xs text-danger-500">{{ campos['nombre'] }}</p>
            }
          </div>

          <div>
            <label for="whatsapp" class="label">WhatsApp y Nequi</label>
            <input id="whatsapp" name="whatsapp" class="input" inputmode="numeric" autocomplete="tel-national" maxlength="10"
              [(ngModel)]="form.whatsapp" [attr.aria-invalid]="!!campos['whatsapp']" aria-describedby="whatsapp-ayuda" />
            @if (campos['whatsapp']) {
              <p id="whatsapp-ayuda" class="mt-1 text-xs text-danger-500">{{ campos['whatsapp'] }}</p>
            } @else {
              <p id="whatsapp-ayuda" class="mt-1 text-xs text-neutral-400">10 dígitos, sin el 57. Es el mismo número para Nequi.</p>
            }
          </div>

          <div>
            <label for="direccion" class="label">Dirección</label>
            <textarea id="direccion" name="direccion" class="input" rows="2" maxlength="160" [(ngModel)]="form.direccion"
              [attr.aria-invalid]="!!campos['direccion']" aria-describedby="direccion-ayuda"></textarea>
            @if (campos['direccion']) {
              <p id="direccion-ayuda" class="mt-1 text-xs text-danger-500">{{ campos['direccion'] }}</p>
            } @else {
              <p id="direccion-ayuda" class="mt-1 text-xs text-neutral-400">Si la deja vacía, la página pública no muestra la dirección ni el enlace al mapa.</p>
            }
          </div>

          <div class="flex justify-end border-t border-neutral-800 pt-4">
            <button type="submit" class="btn-primary" [disabled]="guardando">{{ guardando ? 'Guardando…' : 'Guardar' }}</button>
          </div>
        </form>
      }
    </div>
  `,
})
export class ConfiguracionComponent implements OnInit {
  form: Negocio = { nombre: '', whatsapp: '', direccion: '' };
  campos: Record<string, string> = {};
  error = '';
  guardado = false;
  cargando = true;
  guardando = false;

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.api.getNegocio().subscribe({
      next: (negocio) => {
        this.form = { nombre: negocio.nombre, whatsapp: negocio.whatsapp ?? '', direccion: negocio.direccion ?? '' };
        this.cargando = false;
      },
      error: (err: HttpErrorResponse) => {
        this.error = err.status === 0 ? 'Error de conexión con el servidor.' : 'No se pudo cargar la configuración.';
        this.cargando = false;
      },
    });
  }

  guardar(): void {
    this.guardando = true;
    this.guardado = false;
    this.error = '';
    this.campos = {};
    this.api.updateNegocio(this.form).subscribe({
      next: (negocio) => {
        this.form = { nombre: negocio.nombre, whatsapp: negocio.whatsapp ?? '', direccion: negocio.direccion ?? '' };
        this.guardado = true;
        this.guardando = false;
      },
      error: (err: HttpErrorResponse) => {
        // Un 400 trae el motivo por campo y se muestra bajo cada uno (spec 4.3).
        if (err.status === 400 && err.error?.campos) {
          // La API da los motivos en minúscula, como Bean Validation; bajo el campo se leen como una frase.
          this.campos = Object.fromEntries(
            Object.entries(err.error.campos as Record<string, string>).map(([campo, motivo]) => [campo, motivo.charAt(0).toUpperCase() + motivo.slice(1)]),
          );
        } else {
          this.error = this.mensajeDeError(err);
        }
        this.guardando = false;
      },
    });
  }

  private mensajeDeError(err: HttpErrorResponse): string {
    if (err.status === 0) return 'Error de conexión con el servidor.';
    if (err.status === 403) return 'Solo el administrador puede cambiar la configuración del negocio.';
    return err.error?.message || 'No se pudo guardar la configuración.';
  }
}
