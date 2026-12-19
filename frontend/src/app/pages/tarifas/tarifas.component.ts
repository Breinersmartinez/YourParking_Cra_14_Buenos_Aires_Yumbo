import { HttpErrorResponse } from '@angular/common/http';
import { Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import type { Concepto, PreciosDeConcepto } from '../../core/models';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { CONCEPTOS } from '../../shared/conceptos';
import { camposDe, mensajeDe } from '../../shared/errores';
import { PRIMERA_ENTRADA, fechaCorta, formatCurrency, hoyEnBogota } from '../../shared/formato';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';

// Lo que está abierto dentro de la página: un formulario a la vez.
interface Panel {
  que: 'nuevo' | 'primero' | 'corregir';
  concepto: Concepto;
}

// Precio de hoy de cada concepto, con sus cambios programados y los anteriores (RF-16). Solo el ADMIN los cambia;
// ocultar los botones no protege nada, la API responde 403 (RN-20). Con un cambio programado sin anular no se ofrece
// otro precio nuevo: se anula y se pone el nuevo (D57(6)).
@Component({
  selector: 'app-tarifas',
  standalone: true,
  imports: [FormsModule, PageHeaderComponent],
  template: `
    <div class="max-w-3xl">
      <app-page-header title="Tarifas" description="El precio de cada concepto. Un precio nuevo rige desde la fecha que elija; lo anterior no cambia."></app-page-header>

      <div #mensajes aria-live="polite">
        @if (aviso) {
          <div class="mb-4 rounded-md border-l-4 border-danger-500 bg-danger-500/10 p-4">
            <p class="text-sm text-danger-500">{{ aviso }}</p>
          </div>
        }
        @if (exito) {
          <div class="mb-4 rounded-md border-l-4 border-success-500 bg-success-500/10 p-4">
            <p class="text-sm text-success-500">{{ exito }}</p>
          </div>
        }
      </div>

      @if (!esAdmin) {
        <p class="mb-4 text-sm text-neutral-400">Solo el administrador cambia los precios.</p>
      }

      @if (cargando) {
        <p class="text-sm text-neutral-400">Cargando…</p>
      }

      <div class="grid gap-3">
        @for (c of conceptos; track c.concepto) {
          <article class="card grid gap-2.5 px-5 py-[18px]">
            <h2 class="text-[17px] font-semibold text-white">{{ nombre(c.concepto) }}</h2>

            @if (c.vigente) {
              <p class="text-[26px] font-semibold tracking-tight [font-variant-numeric:tabular-nums]">
                {{ moneda(c.vigente.valor) }} <small class="text-sm font-normal tracking-normal text-neutral-400">{{ unidad(c.concepto) }}</small>
              </p>
              <p class="text-sm text-neutral-400">Desde el {{ fecha(c.vigente.desde) }}.</p>
            } @else {
              <p class="text-[17px] text-neutral-400">Sin precio todavía</p>
              <p class="text-sm text-neutral-400">No aparece en la página pública hasta que tenga precio.</p>
            }

            @for (p of c.programados; track p.id) {
              <p class="flex flex-wrap items-center gap-x-3 gap-y-1 text-sm text-primary-400">
                Desde el {{ fecha(p.desde) }} pasa a {{ moneda(p.valor) }}.
                @if (esAdmin) {
                  <button type="button" class="btn-ghost min-h-11 px-3" [disabled]="guardando" (click)="anular(p.id)">Anular cambio</button>
                }
              </p>
            }

            @if (c.anteriores.length) {
              <details class="text-sm text-neutral-400">
                <summary class="flex min-h-11 cursor-pointer items-center">Anteriores ({{ c.anteriores.length }})</summary>
                <ul class="grid gap-1 pb-2">
                  @for (p of c.anteriores; track p.id) {
                    <li>{{ moneda(p.valor) }} desde el {{ fecha(p.desde) }}</li>
                  }
                </ul>
              </details>
            }

            @if (esAdmin) {
              @if (panel?.concepto === c.concepto) {
                <form class="grid gap-3.5 border-t border-neutral-800 pt-3.5" (ngSubmit)="guardar(c)" novalidate [attr.aria-label]="titulo(c)">
                  <h3 class="text-[15px] font-semibold text-white">{{ titulo(c) }}</h3>
                  <div class="grid gap-3.5 sm:grid-cols-[200px_240px]">
                    <div>
                      <label class="label" [for]="'valor-' + c.concepto">Valor</label>
                      <div class="relative">
                        <span class="absolute left-3 top-1/2 -translate-y-1/2 text-neutral-400" aria-hidden="true">$</span>
                        <input type="number" inputmode="numeric" min="1" step="1" class="input min-h-11 pl-7 [font-variant-numeric:tabular-nums]"
                          [id]="'valor-' + c.concepto" name="valor" [(ngModel)]="valor"
                          [attr.aria-invalid]="!!campos['valor']" [attr.aria-describedby]="'valor-ayuda-' + c.concepto" />
                      </div>
                      <p class="mt-1 text-xs" [id]="'valor-ayuda-' + c.concepto" [class]="campos['valor'] ? 'text-danger-500' : 'text-neutral-400'">
                        {{ campos['valor'] || 'En pesos, de $1 a $1.000.000.' }}
                      </p>
                    </div>
                    @if (panel?.que !== 'corregir') {
                      <div>
                        <label class="label" [for]="'desde-' + c.concepto">Desde</label>
                        <input type="date" class="input min-h-11" [id]="'desde-' + c.concepto" name="desde" [min]="panel?.que === 'primero' ? primeraEntrada : hoy" [(ngModel)]="desde"
                          [attr.aria-invalid]="!!campos['desde']" [attr.aria-describedby]="'desde-ayuda-' + c.concepto" />
                        <p class="mt-1 text-xs" [id]="'desde-ayuda-' + c.concepto" [class]="campos['desde'] ? 'text-danger-500' : 'text-neutral-400'">
                          {{ campos['desde'] || ayudaDesde() }}
                        </p>
                      </div>
                    }
                  </div>
                  @if (panel?.que === 'corregir') {
                    <p class="text-xs text-neutral-400">Corrige el valor; la fecha no cambia. Lo anotado antes queda anulado, no se borra.</p>
                  }
                  <div class="flex flex-wrap gap-2">
                    <button type="submit" class="btn-primary min-h-11" [disabled]="guardando">{{ panel?.que === 'corregir' ? 'Guardar corrección' : 'Guardar precio' }}</button>
                    <button type="button" class="btn-ghost min-h-11" (click)="cerrar()">Cancelar</button>
                  </div>
                </form>
              } @else if (!c.vigente && !c.programados.length) {
                <div class="-ml-4 flex flex-wrap gap-1">
                  <button type="button" class="btn-outline ml-4 min-h-11" (click)="abrir(c, 'primero')">Poner el primer precio</button>
                </div>
              } @else {
                @if (c.programados.length) {
                  <p class="text-xs text-neutral-400">Para poner otro precio, anule antes el cambio programado.</p>
                }
                <div class="-ml-4 flex flex-wrap gap-1">
                  @if (!c.programados.length) {
                    <button type="button" class="btn-outline ml-4 min-h-11" (click)="abrir(c, 'nuevo')">Poner precio nuevo</button>
                  }
                  @if (c.vigente) {
                    <button type="button" class="btn-ghost min-h-11" (click)="abrir(c, 'corregir')">Corregir precio</button>
                  }
                </div>
              }
            }
          </article>
        }
      </div>
    </div>
  `,
})
export class TarifasComponent implements OnInit {
  conceptos: PreciosDeConcepto[] = [];
  cargando = true;
  guardando = false;
  aviso = '';
  exito = '';
  campos: Record<string, string> = {};
  panel: Panel | null = null;
  valor: number | null = null;
  desde = '';

  readonly esAdmin: boolean;
  readonly hoy = hoyEnBogota();
  readonly primeraEntrada = PRIMERA_ENTRADA;
  readonly fecha = fechaCorta;
  readonly moneda = formatCurrency;

  @ViewChild('mensajes', { static: true }) mensajes!: ElementRef<HTMLElement>;

  constructor(private api: ApiService, auth: AuthService) {
    this.esAdmin = auth.isAdmin();
  }

  ngOnInit(): void {
    this.api.getPrecios().subscribe({
      next: (conceptos) => {
        this.conceptos = conceptos;
        this.cargando = false;
      },
      error: (err: HttpErrorResponse) => {
        this.aviso = mensajeDe(err, 'No se pudieron cargar los precios.');
        this.cargando = false;
      },
    });
  }

  nombre(concepto: Concepto): string {
    return CONCEPTOS[concepto].nombre;
  }

  unidad(concepto: Concepto): string {
    return CONCEPTOS[concepto].unidad;
  }

  titulo(c: PreciosDeConcepto): string {
    const nombre = this.nombre(c.concepto);
    if (this.panel?.que === 'corregir' && c.vigente) {
      return `Corregir el precio de ${this.moneda(c.vigente.valor)} desde el ${this.fecha(c.vigente.desde)}`;
    }
    return this.panel?.que === 'primero' ? `Primer precio: ${nombre.toLowerCase()}` : `Precio nuevo: ${nombre.toLowerCase()}`;
  }

  ayudaDesde(): string {
    return this.panel?.que === 'primero'
      ? 'Puede empezar antes de hoy, no antes del 1 ene 2025.'
      : 'Hoy o una fecha futura. Los cargos ya generados no cambian.';
  }

  abrir(c: PreciosDeConcepto, que: Panel['que']): void {
    this.panel = { que, concepto: c.concepto };
    this.valor = que === 'corregir' ? c.vigente?.valor ?? null : null;
    this.desde = que === 'primero' ? this.hoy : '';
    this.campos = {};
    this.aviso = '';
    this.exito = '';
  }

  cerrar(): void {
    this.panel = null;
    this.campos = {};
  }

  guardar(c: PreciosDeConcepto): void {
    if (this.panel?.que === 'corregir') {
      this.enviar(this.api.corregirPrecio(c.vigente!.id, this.valor), 'Precio corregido.');
    } else {
      this.enviar(this.api.ponerPrecio({ concepto: c.concepto, valor: this.valor, desde: this.desde || null }), 'Precio guardado.');
    }
  }

  anular(idPrecio: number): void {
    this.enviar(this.api.anularPrecio(idPrecio), 'Cambio anulado.');
  }

  // La API devuelve la historia del concepto ya calculada: se reemplaza solo esa tarjeta.
  private enviar(peticion: Observable<PreciosDeConcepto>, mensaje: string): void {
    this.guardando = true;
    this.campos = {};
    this.aviso = '';
    this.exito = '';
    peticion.subscribe({
      next: (cambiado) => {
        this.conceptos = this.conceptos.map((c) => (c.concepto === cambiado.concepto ? cambiado : c));
        this.panel = null;
        this.exito = mensaje;
        this.guardando = false;
        this.traerALaVista();
      },
      error: (err: HttpErrorResponse) => {
        this.campos = camposDe(err);
        this.guardando = false;
        if (!Object.keys(this.campos).length) {
          this.aviso = mensajeDe(err, 'No se pudo guardar.');
          this.traerALaVista();
        }
      },
    });
  }

  private traerALaVista(): void {
    setTimeout(() => this.mensajes.nativeElement.scrollIntoView({ block: 'nearest' }));
  }
}
