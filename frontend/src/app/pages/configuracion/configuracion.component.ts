import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { camposDe } from '../../shared/errores';
import { PRIMERA_ENTRADA } from '../../shared/formato';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';
import { ListaDelPagoComponent } from './lista-del-pago.component';
import type { Negocio } from '../../core/models';

// RF-37: el ADMIN edita el nombre, el WhatsApp (que es también el Nequi, D50(2)) y la dirección del negocio, y la
// fecha desde la que la app anota mensualidades (D58(8), D58(16)), que no es pública (CS-11) y se guarda aparte, y
// las dos listas que ofrece el pago (RF-27, RF-28, D59). Solo el ADMIN llega aquí (D59(4)).
// La protección es el permiso de configuración en la API; esta pantalla solo muestra lo que responde.
@Component({
  selector: 'app-configuracion',
  standalone: true,
  imports: [FormsModule, PageHeaderComponent, ListaDelPagoComponent],
  template: `
    <app-page-header title="Configuración del negocio"></app-page-header>

    <div class="max-w-2xl">
      @if (cargando) {
        <p class="text-sm text-neutral-400">Cargando…</p>
      } @else {
        <form class="card space-y-5 p-5" (ngSubmit)="guardar()" novalidate aria-label="Datos del negocio">
          <p class="text-sm text-neutral-400">Datos de contacto para la página pública.</p>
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

        <form class="card mt-5 space-y-5 p-5" (ngSubmit)="guardarInicio()" novalidate aria-label="Inicio en la app">
          <h2 class="text-lg font-semibold text-white">Inicio en la app</h2>
          <div aria-live="polite">
            @if (errorInicio) {
              <div class="rounded-md border-l-4 border-danger-500 bg-danger-500/10 p-4">
                <p class="text-sm text-danger-500">{{ errorInicio }}</p>
              </div>
            }
            @if (inicioGuardado) {
              <div class="rounded-md border-l-4 border-success-500 bg-success-500/10 p-4">
                <p class="text-sm text-success-500">Fecha guardada.</p>
              </div>
            }
            @if (!inicio && !errorInicio) {
              <p class="rounded-lg border border-primary-500/40 bg-primary-500/10 px-3.5 py-3 text-sm">Sin esta fecha la app no anota mensualidades.</p>
            }
          </div>

          <div class="max-w-[240px]">
            <label for="inicio" class="label">Usar la app desde el</label>
            <input id="inicio" name="inicio" type="date" class="input min-h-11" [min]="primeraEntrada" [(ngModel)]="inicio"
              [attr.aria-invalid]="!!camposInicio['cuentaDesde']" aria-describedby="inicio-ayuda" />
            @if (camposInicio['cuentaDesde']) {
              <p id="inicio-ayuda" class="mt-1 text-xs text-danger-500">{{ camposInicio['cuentaDesde'] }}</p>
            } @else {
              <p id="inicio-ayuda" class="mt-1 text-xs text-neutral-400">Lo anterior a esta fecha queda en el cuaderno.</p>
            }
          </div>

          <div class="flex justify-end border-t border-neutral-800 pt-4">
            <button type="submit" class="btn-primary" [disabled]="guardandoInicio || !inicio">Guardar fecha</button>
          </div>
        </form>

        <form class="card mt-5 space-y-5 p-5" (ngSubmit)="guardarUmbral()" novalidate aria-label="Atraso">
          <h2 class="text-lg font-semibold text-white">Atraso</h2>
          <div aria-live="polite">
            @if (errorUmbral) {
              <div class="rounded-md border-l-4 border-danger-500 bg-danger-500/10 p-4">
                <p class="text-sm text-danger-500">{{ errorUmbral }}</p>
              </div>
            }
            @if (umbralGuardado) {
              <div class="rounded-md border-l-4 border-success-500 bg-success-500/10 p-4">
                <p class="text-sm text-success-500">Guardado.</p>
              </div>
            }
          </div>

          <div class="max-w-[240px]">
            <label for="umbral" class="label">Días antes de «Atrasado»</label>
            <input id="umbral" name="umbral" class="input min-h-11" inputmode="numeric" autocomplete="off" [(ngModel)]="umbral"
              [attr.aria-invalid]="!!camposUmbral['umbral']" aria-describedby="umbral-error umbral-ayuda" />
            @if (camposUmbral['umbral']) {
              <p id="umbral-error" class="mt-1 text-xs text-danger-500">{{ camposUmbral['umbral'] }}</p>
            }
          </div>
          <!-- RF-38, D63(7): solo cambia la etiqueta del cuaderno; ningún cobro cambia. -->
          <p id="umbral-ayuda" class="text-xs text-neutral-400">Hasta {{ diasDeLaAyuda() }} {{ diasDeLaAyuda() === 1 ? 'día' : 'días' }} después del día de pago, el cuaderno dice «Por cobrar»; desde el día {{ diasDeLaAyuda() + 1 }}, «Atrasado». Solo cambia lo que se ve: no cobra nada de más.</p>

          <div class="flex justify-end border-t border-neutral-800 pt-4">
            <button type="submit" class="btn-primary" [disabled]="guardandoUmbral">Guardar días</button>
          </div>
        </form>

        <app-lista-del-pago lista="receptores" titulo="Quién recibe el dinero"
          ayuda="Personas de la familia que reciben pagos. No necesitan entrar a la app."
          etiquetaAgregar="Agregar persona" desactivado="Ya no recibe pagos" vacio="Todavía no hay nadie en la lista."></app-lista-del-pago>
        <app-lista-del-pago lista="canales" titulo="Canales de transferencia"
          ayuda="Por dónde llegan las transferencias. Al registrar un pago, elegirlo es opcional."
          etiquetaAgregar="Agregar canal" desactivado="Desactivado"></app-lista-del-pago>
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

  inicio = '';
  camposInicio: Record<string, string> = {};
  errorInicio = '';
  inicioGuardado = false;
  guardandoInicio = false;
  readonly primeraEntrada = PRIMERA_ENTRADA;

  // Lo que escribe el ADMIN y lo último guardado, que da el número de la ayuda mientras lo escrito no sea válido.
  umbral = '';
  private umbralActual = 5;
  camposUmbral: Record<string, string> = {};
  errorUmbral = '';
  umbralGuardado = false;
  guardandoUmbral = false;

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
    this.api.getCuentaDesde().subscribe({
      next: (r) => (this.inicio = r.cuentaDesde ?? ''),
      error: (err: HttpErrorResponse) => (this.errorInicio = this.mensajeDeError(err)),
    });
    this.api.getUmbralDeAtraso().subscribe({
      next: (r) => this.verUmbral(r.umbral),
      error: (err: HttpErrorResponse) => (this.errorUmbral = this.mensajeDeError(err)),
    });
  }

  diasDeLaAyuda(): number {
    const escrito = Number(this.umbral);
    return Number.isInteger(escrito) && escrito >= 1 && escrito <= 30 ? escrito : this.umbralActual;
  }

  // D62(5): de 1 a 30 lo decide la API; un texto que no es número viaja vacío y la API dice el mismo mensaje.
  guardarUmbral(): void {
    this.guardandoUmbral = true;
    this.umbralGuardado = false;
    this.errorUmbral = '';
    this.camposUmbral = {};
    const escrito = this.umbral.trim();
    this.api.ponerUmbralDeAtraso(/^\d+$/.test(escrito) ? Number(escrito) : null).subscribe({
      next: (r) => {
        this.verUmbral(r.umbral);
        this.umbralGuardado = true;
        this.guardandoUmbral = false;
      },
      error: (err: HttpErrorResponse) => {
        if (err.status === 400 && err.error?.campos) {
          this.camposUmbral = camposDe(err);
        } else {
          this.errorUmbral = this.mensajeDeError(err);
        }
        this.guardandoUmbral = false;
      },
    });
  }

  private verUmbral(dias: number): void {
    this.umbral = String(dias);
    this.umbralActual = dias;
  }

  guardarInicio(): void {
    this.guardandoInicio = true;
    this.inicioGuardado = false;
    this.errorInicio = '';
    this.camposInicio = {};
    this.api.ponerCuentaDesde(this.inicio).subscribe({
      next: (r) => {
        this.inicio = r.cuentaDesde ?? '';
        this.inicioGuardado = true;
        this.guardandoInicio = false;
      },
      error: (err: HttpErrorResponse) => {
        // Un 400 trae el motivo junto al campo; cualquier otro error va arriba de la tarjeta.
        if (err.status === 400 && err.error?.campos) {
          this.camposInicio = camposDe(err);
        } else {
          this.errorInicio = this.mensajeDeError(err);
        }
        this.guardandoInicio = false;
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
          this.campos = camposDe(err);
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
