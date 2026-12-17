import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import type { Cliente, Moto } from '../../core/models';
import { ApiService } from '../../core/services/api.service';
import { mensajeDe } from '../../shared/errores';
import { ChevronIconComponent } from '../../shared/icons/icons';
import { formatTelefono } from '../../shared/formato';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';
import { PlanChipComponent } from './plan-chip.component';

// RF-01, RF-02 y RF-04: la lista de clientes con sus motos y su plan, con los de baja aparte.
@Component({
  selector: 'app-clientes',
  standalone: true,
  imports: [FormsModule, RouterLink, PageHeaderComponent, PlanChipComponent, ChevronIconComponent],
  template: `
    <app-page-header title="Clientes" description="Vecinos con mensualidad y clientes por días, con sus motos.">
      <a class="btn-primary min-h-11" routerLink="/admin/clientes/nuevo">Nuevo cliente</a>
    </app-page-header>

    @if (error) {
      <div class="rounded-md border-l-4 border-danger-500 bg-danger-500/10 p-4" role="alert">
        <p class="text-sm text-danger-500">{{ error }}</p>
      </div>
    } @else if (cargando) {
      <p class="text-sm text-neutral-400">Cargando…</p>
    } @else {
      <div class="flex flex-wrap items-end justify-between gap-3">
        <div class="flex gap-1 border-b border-neutral-800" role="tablist" aria-label="Estado">
          @for (tab of pestanas; track tab.bajas) {
            <button type="button" role="tab" class="-mb-px min-h-11 border-b-2 px-3.5 text-sm"
              [attr.aria-selected]="verBajas === tab.bajas"
              [class]="verBajas === tab.bajas ? 'border-primary-400 text-neutral-100' : 'border-transparent text-neutral-400'"
              (click)="verBajas = tab.bajas">
              {{ tab.nombre }} <span class="ml-1 text-neutral-400">{{ deEstado(tab.bajas).length }}</span>
            </button>
          }
        </div>
        <input type="search" class="input min-h-11 w-full sm:max-w-xs" placeholder="Buscar por alias o placa"
          aria-label="Buscar por alias o placa" [(ngModel)]="busqueda" />
      </div>

      <div class="card mt-4 overflow-hidden">
        @if (visibles().length) {
          <div class="hidden grid-cols-[1.3fr_.8fr_2fr_20px] gap-3 border-b border-neutral-800 px-4 py-3 text-xs text-neutral-400 md:grid">
            <span>Cliente</span><span>Teléfono</span><span>Motos y plan</span><span></span>
          </div>
        }
        @for (cliente of visibles(); track cliente.id) {
          <a class="grid gap-2.5 border-t border-neutral-800 p-4 first:border-t-0 hover:bg-ink-850 md:grid-cols-[1.3fr_.8fr_2fr_20px] md:items-center md:gap-3"
            [routerLink]="['/admin/clientes', cliente.id]">
            <span class="min-w-0 break-words">
              <span class="block font-semibold text-neutral-100">{{ cliente.alias }}</span>
              @if (cliente.nota) {
                <span class="mt-0.5 block text-sm text-neutral-400">{{ cliente.nota }}</span>
              }
              @if (cliente.telefono) {
                <span class="mt-0.5 block text-sm text-neutral-400 md:hidden">{{ telefono(cliente.telefono) }}</span>
              }
            </span>
            <span class="hidden text-sm text-neutral-200 md:block">{{ cliente.telefono ? telefono(cliente.telefono) : '—' }}</span>
            <span class="flex min-w-0 flex-col gap-1.5">
              @for (moto of motosDe(cliente); track moto.id) {
                <span class="flex min-w-0 items-center gap-2 text-sm">
                  <span class="flex min-w-0 flex-1 flex-wrap items-baseline gap-x-2 gap-y-0.5 break-words md:flex-initial">
                    <span class="whitespace-nowrap" [class]="moto.placa ? 'font-semibold tracking-wide text-neutral-100' : 'text-neutral-400'">{{ moto.placa || 'Sin placa' }}</span>
                    @if (moto.descripcion) {
                      <span class="min-w-0 text-neutral-400">{{ moto.descripcion }}</span>
                    }
                  </span>
                  <app-plan-chip [moto]="moto"></app-plan-chip>
                </span>
              } @empty {
                <span class="text-sm text-neutral-400">Sin motos activas</span>
              }
            </span>
            <app-icon-chevron class="hidden text-neutral-400 md:block" size="h-4 w-4"></app-icon-chevron>
          </a>
        } @empty {
          <div class="px-4 py-8 text-center">
            <p class="font-semibold text-neutral-100">{{ sinResultados() }}</p>
            <p class="mt-1 text-sm text-neutral-400">{{ sugerencia() }}</p>
          </div>
        }
      </div>
    }
  `,
})
export class ClientesComponent implements OnInit {
  clientes: Cliente[] = [];
  cargando = true;
  error = '';
  verBajas = false;
  busqueda = '';

  readonly pestanas = [{ nombre: 'Activos', bajas: false }, { nombre: 'De baja', bajas: true }];
  readonly telefono = formatTelefono;

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.api.getClientes().subscribe({
      next: (clientes) => {
        this.clientes = clientes;
        this.cargando = false;
      },
      error: (err: HttpErrorResponse) => {
        this.error = mensajeDe(err, 'No se pudieron cargar los clientes.');
        this.cargando = false;
      },
    });
  }

  deEstado(bajas: boolean): Cliente[] {
    return this.clientes.filter((c) => !!c.fechaBaja === bajas);
  }

  visibles(): Cliente[] {
    const alias = sinTildes(this.busqueda.trim());
    if (!alias) return this.deEstado(this.verBajas);
    const placa = alias.replace(/\s/g, '');
    return this.deEstado(this.verBajas).filter((c) =>
      sinTildes(c.alias).includes(alias) || this.motosDe(c).some((m) => m.placa?.includes(placa)));
  }

  // Las motos de baja de un cliente activo ya no cuentan; las de un cliente de baja se conservan a la vista (RF-04).
  motosDe(cliente: Cliente): Moto[] {
    return cliente.fechaBaja ? cliente.motos : cliente.motos.filter((m) => !m.fechaBaja);
  }

  sinResultados(): string {
    const estado = this.verBajas ? 'de baja' : 'activo';
    if (this.busqueda.trim()) return `Ningún cliente ${estado} con «${this.busqueda.trim()}».`;
    return this.verBajas ? 'No hay clientes de baja.' : 'Aún no hay clientes.';
  }

  sugerencia(): string {
    if (this.busqueda.trim()) {
      return this.verBajas ? 'Revise la pestaña Activos.' : 'Revise la pestaña De baja o cree uno nuevo.';
    }
    return this.verBajas ? '' : 'Cree el primero con «Nuevo cliente».';
  }
}

// «lucia» encuentra a Lucía, y «abc12d» la placa ABC12D.
function sinTildes(texto: string): string {
  return texto.normalize('NFD').replace(/\p{Diacritic}/gu, '').toUpperCase();
}
