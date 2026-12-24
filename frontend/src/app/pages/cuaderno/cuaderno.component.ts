import { Component, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import type { Atraso, CeldaDelCuaderno, Cuaderno, FilaDelCuaderno, Recaudado } from '../../core/models';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { fechaCorta, formatCurrency, hoyEnBogota, mesCorto, mesLargo, nombreDelMes } from '../../shared/formato';
import { ChevronIconComponent } from '../../shared/icons/icons';
import { AvisoBreveComponent } from '../../shared/ui/aviso-breve.component';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';
import { RegistrarPagoComponent } from '../clientes/registrar-pago.component';

// El cuaderno digital (RF-09, D63, boceto de BSM-33): lo que abre /admin (D58(7)). Estados, montos y atrasos llegan
// calculados de la API (RN-11); aquí solo se muestran. En escritorio, la cuadrícula de meses; a 360 px, un mes a la vez
// (D63(1)). «Pagar» abre la ventana de BSM-30 y, al guardar, la fila resalta una vez (A6) y sale el aviso (A8).
@Component({
  selector: 'app-cuaderno',
  standalone: true,
  imports: [RouterLink, PageHeaderComponent, ChevronIconComponent, RegistrarPagoComponent, AvisoBreveComponent],
  template: `
    <div class="max-w-6xl">
      <app-page-header title="Cuaderno" [description]="'Hoy es ' + fechaCorta(hoy)"></app-page-header>

      @if (cargando) {
        <ul class="grid gap-4 rounded-xl border border-neutral-800 bg-ink-900 p-4" aria-busy="true" aria-label="Cargando el cuaderno">
          @for (i of [1, 2, 3, 4, 5, 6]; track i) {
            <li class="grid gap-2"><span class="esqueleto h-4 w-[55%]"></span><span class="esqueleto h-3.5 w-[35%]"></span></li>
          }
        </ul>
      } @else if (error) {
        <p class="text-sm text-danger-500" role="alert">No se pudo cargar el cuaderno. Revise la conexión.</p>
        <button type="button" class="btn-outline mt-3 min-h-11" (click)="cargar()">Intentar de nuevo</button>
      } @else if (cuaderno && !cuaderno.cuentaDesde) {
        <!-- D58(8), CD-29: sin la fecha no hay mensualidades que mostrar. -->
        <p class="rounded-lg border border-primary-500/40 bg-primary-500/10 px-3.5 py-3 text-sm" role="status">
          Falta la fecha «Usar la app desde el»: sin ella la app no anota mensualidades.<br />
          @if (esAdmin) {
            <a class="font-medium text-primary-400 hover:underline" routerLink="/admin/configuracion">Ponerla en Configuración</a>
          } @else {
            Pídale al administrador que la ponga.
          }
        </p>
        <p class="mt-4 text-sm text-neutral-400">Cuando esté la fecha, aquí sale cada cliente con sus meses.</p>
      } @else if (cuaderno && !cuaderno.filas.length) {
        <div class="card grid justify-items-center gap-3 px-5 py-7 text-center">
          <p class="font-medium">Todavía no hay clientes con mensualidad.</p>
          <p class="text-sm text-neutral-400">Cuando registre uno, aparece aquí con sus meses.</p>
          <a class="btn-primary min-h-11" routerLink="/admin/clientes/nuevo">Agregar cliente</a>
        </div>
      } @else if (cuaderno && recaudado) {
        <section class="grid gap-3 sm:grid-cols-2" aria-label="Resumen">
          <div class="card grid gap-1 px-[18px] py-4">
            <span class="text-sm text-neutral-400">Deben</span>
            <span class="text-[22px] font-semibold [font-variant-numeric:tabular-nums]">{{ moneda(totalQueDeben()) }}</span>
            <span class="text-sm text-neutral-400">{{ cuantosDeben() === 1 ? '1 cliente' : cuantosDeben() + ' clientes' }}</span>
          </div>
          <div class="card grid gap-1 px-[18px] py-4">
            <span class="text-sm text-neutral-400">Recibido en {{ nombreDelMes(recaudado.mes) }}</span>
            <span class="text-[22px] font-semibold [font-variant-numeric:tabular-nums]">{{ moneda(recaudado.total) }}</span>
            @if (recaudado.porPersona.length) {
              <span class="text-sm text-neutral-400 [overflow-wrap:anywhere]">{{ porPersona() }}</span>
            }
          </div>
        </section>

        <div class="mt-5 flex flex-wrap items-center justify-between gap-2">
          <div class="flex overflow-hidden rounded-lg border border-neutral-700" role="radiogroup" aria-label="Qué clientes ver">
            @for (f of filtros; track f.nombre) {
              <label class="flex min-h-11 cursor-pointer items-center px-4 text-sm has-[:focus-visible]:ring-2 has-[:focus-visible]:ring-inset has-[:focus-visible]:ring-primary-300"
                [class]="soloDeben === f.soloDeben ? 'bg-primary-600 text-sobre-relleno' : 'text-neutral-300'">
                <input type="radio" class="sr-only" name="filtro" [checked]="soloDeben === f.soloDeben" (change)="soloDeben = f.soloDeben" />
                {{ f.nombre }}
              </label>
            }
          </div>
          <span class="text-sm text-neutral-400">Atrasado: más de {{ cuaderno.umbral === 1 ? '1 día' : cuaderno.umbral + ' días' }}</span>
        </div>

        <!-- Escritorio: la cuadrícula se desliza de lado y el nombre queda fijo. -->
        <div class="relative mt-3 hidden overflow-x-auto rounded-xl border border-neutral-800 bg-ink-900 md:block">
          <table class="w-full border-separate border-spacing-0 text-sm [&_tbody_tr:last-child>*]:border-b-0">
            <thead>
              <tr>
                <th scope="col" class="sticky left-0 z-[1] border-b border-r border-neutral-800 bg-ink-900 px-3 py-2.5 text-left text-[13px] font-medium text-neutral-400">Cliente</th>
                @for (m of cuaderno.meses; track m) {
                  <th scope="col" class="min-w-16 border-b border-neutral-800 px-1.5 py-2.5 text-center text-[13px]"
                    [class]="m === mesActual ? 'font-semibold text-white' : 'font-medium text-neutral-400'">{{ mesCorto(m) }}</th>
                }
                <th scope="col" class="border-b border-neutral-800 px-3 py-2.5 text-right text-[13px] font-medium text-neutral-400">Debe</th>
                <th scope="col" class="border-b border-neutral-800"><span class="sr-only">Pagar</span></th>
              </tr>
            </thead>
            <tbody>
              @for (f of filas(); track f.idCliente) {
                <tr [class.resalta]="f.idCliente === resaltada">
                  <th scope="row" class="sticky left-0 z-[1] min-w-[180px] max-w-[240px] border-b border-r border-neutral-800 bg-ink-900 px-3 py-2.5 text-left font-normal">
                    <a class="text-[15px] font-semibold text-white hover:underline [overflow-wrap:anywhere]" [routerLink]="['/admin/clientes', f.idCliente]">{{ f.alias }}</a>
                    @if (f.fechaBaja) {
                      <span class="ml-1.5 inline-block rounded-full border border-neutral-700 px-2 text-xs font-medium text-neutral-400">De baja</span>
                    }
                    <span class="mt-0.5 block text-[13px] text-neutral-400">{{ diasDePago(f.diasDePago) }}</span>
                  </th>
                  @for (c of f.celdas; track $index) {
                    <td class="whitespace-nowrap border-b border-neutral-800 px-1.5 py-2.5 text-center"
                      [class]="colorDeCelda(c) + (cuaderno.meses[$index] === mesActual ? ' bg-ink-850' : '')">{{ textoDeCelda(c, cuaderno.meses[$index] === mesActual) }}</td>
                  }
                  <td class="whitespace-nowrap border-b border-neutral-800 px-3 py-2.5 text-right [font-variant-numeric:tabular-nums]">
                    <span [class]="f.saldo < 0 ? 'text-success-500' : f.saldo === 0 ? 'text-neutral-400' : ''">{{ saldo(f.saldo) }}</span>
                    @if (f.atraso) {
                      <span class="mt-0.5 block text-[13px]" [class]="colorDelAtraso(f.atraso)">{{ atraso(f.atraso, f.diasDeAtraso) }}</span>
                    }
                  </td>
                  <td class="border-b border-neutral-800 px-2.5 py-1.5 text-right">
                    <button type="button" class="btn-outline min-h-11 px-3.5" (click)="pagar(f)">Pagar</button>
                  </td>
                </tr>
              } @empty {
                <!-- Sin filas solo se llega con «Solo los que deben»: el cuaderno vacío tiene su propia tarjeta. -->
                <tr><td class="px-3 py-6 text-center text-neutral-400" [attr.colspan]="cuaderno.meses.length + 3">Nadie debe por ahora.</td></tr>
              }
            </tbody>
          </table>
        </div>

        <!-- A 360 px, un mes a la vez (D63(1)), con el atraso de ese mes y «Vence el 28» si aún no llega (D63(8)). -->
        <div class="md:hidden">
          <div class="mt-4 flex items-center justify-between gap-2 rounded-xl border border-neutral-800 bg-ink-900 p-1">
            <button type="button" class="btn-ghost min-h-11 min-w-11 disabled:opacity-40" aria-label="Mes anterior" [disabled]="indice === 0" (click)="indice = indice - 1">
              <app-icon-chevron class="rotate-180"></app-icon-chevron>
            </button>
            <strong class="text-base">{{ mesLargo(cuaderno.meses[indice]) }}</strong>
            <button type="button" class="btn-ghost min-h-11 min-w-11 disabled:opacity-40" aria-label="Mes siguiente" [disabled]="indice === cuaderno.meses.length - 1" (click)="indice = indice + 1">
              <app-icon-chevron></app-icon-chevron>
            </button>
          </div>
          <ul class="mt-3 grid rounded-xl border border-neutral-800 bg-ink-900">
            @for (f of filas(); track f.idCliente) {
              <li class="grid grid-cols-[1fr_auto] gap-x-3 gap-y-0.5 border-t border-neutral-800 px-3.5 py-3 first:border-t-0" [class.resalta]="f.idCliente === resaltada">
                <span class="min-w-0">
                  <a class="text-base font-semibold text-white [overflow-wrap:anywhere]" [routerLink]="['/admin/clientes', f.idCliente]">{{ f.alias }}</a>
                  @if (f.fechaBaja) {
                    <span class="ml-1.5 inline-block rounded-full border border-neutral-700 px-2 text-xs font-medium text-neutral-400">De baja</span>
                  }
                </span>
                <span class="col-start-2 row-span-3 row-start-1 self-center">
                  <button type="button" class="btn-outline min-h-11 px-3.5" (click)="pagar(f)">Pagar</button>
                </span>
                @if (f.celdas[indice]; as c) {
                  <span class="text-[15px] font-medium">
                    @if (c.estado) {
                      <span [class]="colorDeCelda(c)">{{ textoDeCelda(c) }}</span>
                      @if (c.atraso) {
                        <span class="text-sm font-normal" [class]="colorDelAtraso(c.atraso)"> · {{ atraso(c.atraso, c.diasDeAtraso) }}</span>
                      }
                    } @else if (c.vence) {
                      {{ textoDeCelda(c) }}
                    } @else {
                      <span class="text-neutral-400">Sin mensualidad este mes</span>
                    }
                  </span>
                }
                <span class="text-sm text-neutral-400 [overflow-wrap:anywhere]">{{ resumenDeFila(f) }}</span>
              </li>
            } @empty {
              <li class="px-3.5 py-6 text-center text-neutral-400">Nadie debe por ahora.</li>
            }
          </ul>
        </div>
      }

      @if (filaDelPago) {
        <app-registrar-pago [idCliente]="filaDelPago.idCliente" [alias]="filaDelPago.alias" [saldo]="filaDelPago.saldo" [esAdmin]="esAdmin"
          [abierta]="pagando" (cerrar)="pagando = false" (registrado)="pagoRegistrado()"></app-registrar-pago>
      }
      <app-aviso-breve></app-aviso-breve>
    </div>
  `,
})
export class CuadernoComponent implements OnInit, OnDestroy {
  readonly hoy = hoyEnBogota();
  readonly mesActual = this.hoy.slice(0, 7);
  readonly esAdmin: boolean;
  readonly filtros = [{ nombre: 'Todos', soloDeben: false }, { nombre: 'Solo los que deben', soloDeben: true }];
  readonly fechaCorta = fechaCorta;
  readonly mesCorto = mesCorto;
  readonly mesLargo = mesLargo;
  readonly nombreDelMes = nombreDelMes;
  readonly moneda = formatCurrency;

  cuaderno?: Cuaderno;
  recaudado?: Recaudado;
  cargando = true;
  error = false;
  soloDeben = false;
  // El mes que se ve a 360 px, como posición en «meses».
  indice = 0;
  filaDelPago?: FilaDelCuaderno;
  pagando = false;
  resaltada: number | null = null;

  @ViewChild(AvisoBreveComponent) private aviso!: AvisoBreveComponent;
  private tiempos: ReturnType<typeof setTimeout>[] = [];

  constructor(private api: ApiService, auth: AuthService) {
    this.esAdmin = auth.isAdmin();
  }

  ngOnInit(): void {
    this.cargar();
  }

  ngOnDestroy(): void {
    this.tiempos.forEach(clearTimeout);
  }

  // Tras un pago se piden otra vez el cuaderno y lo recibido sin el esqueleto: cambian la fila y la tarjeta de
  // arriba, y el mes que se veía en el celular se conserva.
  cargar(resaltar: number | null = null): void {
    if (!this.cuaderno) this.cargando = true;
    this.error = false;
    forkJoin({ cuaderno: this.api.getCuaderno(), recaudado: this.api.getRecaudado() }).subscribe({
      next: ({ cuaderno, recaudado }) => {
        const visto = this.cuaderno?.meses[this.indice] ?? this.mesActual;
        this.cuaderno = cuaderno;
        this.recaudado = recaudado;
        this.indice = Math.max(0, cuaderno.meses.indexOf(cuaderno.meses.includes(visto) ? visto : this.mesActual));
        this.cargando = false;
        if (resaltar !== null) this.resaltar(resaltar);
      },
      error: () => {
        this.cargando = false;
        this.error = true;
      },
    });
  }

  filas(): FilaDelCuaderno[] {
    const filas = this.cuaderno?.filas ?? [];
    return this.soloDeben ? filas.filter((f) => f.saldo > 0) : filas;
  }

  // D63(3): suma lo que ya calculó la API para cada fila; no recalcula saldos.
  totalQueDeben(): number {
    return (this.cuaderno?.filas ?? []).filter((f) => f.saldo > 0).reduce((total, f) => total + f.saldo, 0);
  }

  cuantosDeben(): number {
    return (this.cuaderno?.filas ?? []).filter((f) => f.saldo > 0).length;
  }

  porPersona(): string {
    return (this.recaudado?.porPersona ?? []).map((p) => `${p.nombre} ${formatCurrency(p.total)}`).join(' · ');
  }

  diasDePago(dias: number[]): string {
    if (!dias.length) return '';
    if (dias.length === 1) return `Paga el ${dias[0]}`;
    return `Pagan el ${dias.slice(0, -1).join(', ')} y el ${dias[dias.length - 1]}`;
  }

  // D63(4): los textos del boceto, sin «cargo» ni «ciclo». En la cuadrícula, «Vence» solo va en el mes en curso
  // (D63(9)); en el celular, en cualquier mes que se mire (D63(8)).
  textoDeCelda(celda: CeldaDelCuaderno, conVence = true): string {
    switch (celda.estado) {
      case 'PAGADO': return 'Pagó';
      case 'DEBE': return 'Debe';
      case 'PARCIAL': return `Falta ${formatCurrency(celda.falta)}`;
      case 'ADELANTADO': return 'Adelantado';
      default: return celda.vence && conVence ? `Vence el ${Number(celda.vence.slice(8, 10))}` : '';
    }
  }

  colorDeCelda(celda: CeldaDelCuaderno): string {
    switch (celda.estado) {
      case 'PAGADO': return 'text-success-500';
      case 'DEBE': return 'text-danger-500';
      case 'PARCIAL': return 'text-accent-500';
      case 'ADELANTADO': return 'text-primary-400';
      default: return 'text-neutral-400';
    }
  }

  // RF-38, RN-17: una etiqueta sin recargo; el día de pago mismo es «hoy».
  atraso(atraso: Atraso, dias: number): string {
    const cuando = dias === 0 ? 'hoy' : dias === 1 ? '1 día' : `${dias} días`;
    return `${atraso === 'ATRASADO' ? 'Atrasado' : 'Por cobrar'} · ${cuando}`;
  }

  colorDelAtraso(atraso: Atraso): string {
    return atraso === 'ATRASADO' ? 'text-danger-500' : 'text-accent-500';
  }

  saldo(saldo: number): string {
    return saldo < 0 ? `A favor ${formatCurrency(-saldo)}` : formatCurrency(saldo);
  }

  resumenDeFila(fila: FilaDelCuaderno): string {
    const partes = [this.diasDePago(fila.diasDePago)];
    if (fila.saldo > 0) partes.push(`debe ${formatCurrency(fila.saldo)}`);
    if (fila.saldo < 0) partes.push(`a favor ${formatCurrency(-fila.saldo)}`);
    return partes.filter((p) => p).join(' · ');
  }

  pagar(fila: FilaDelCuaderno): void {
    this.filaDelPago = fila;
    this.pagando = true;
  }

  // A8: la ventana se va y el aviso confirma; la fila del cliente resalta cuando llega el cuaderno nuevo (A6).
  pagoRegistrado(): void {
    this.pagando = false;
    this.aviso.mostrar('Pago registrado');
    this.cargar(this.filaDelPago?.idCliente ?? null);
  }

  // La clase se quita y se vuelve a poner para que la animación corra otra vez con un segundo pago a la misma fila.
  private resaltar(idCliente: number): void {
    this.resaltada = null;
    this.tiempos.push(setTimeout(() => (this.resaltada = idCliente)));
    this.tiempos.push(setTimeout(() => (this.resaltada = null), 1000));
  }
}
