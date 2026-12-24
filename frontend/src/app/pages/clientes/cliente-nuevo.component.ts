import { HttpErrorResponse } from '@angular/common/http';
import { Component, DoCheck, ElementRef, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import type { ClienteDatos } from '../../core/models';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { camposDe, mensajeDe } from '../../shared/errores';
import { ChevronIconComponent } from '../../shared/icons/icons';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';
import { ClienteCamposComponent } from './cliente-campos.component';
import { MotoCamposComponent, MotoForm, aMotoNueva, motoEnBlanco } from './moto-campos.component';
import { PagoCamposComponent, pagoEnBlanco, recordarQuienRecibio } from './pago-campos.component';

// RN-01: el alta de un cliente con sus motos y el plan inicial de cada una, todo o nada. D58(3): con el primer pago,
// si quien cobra lo deja marcado; va en la misma petición y, si no pasa, no queda nada.
@Component({
  selector: 'app-cliente-nuevo',
  standalone: true,
  imports: [FormsModule, RouterLink, PageHeaderComponent, ClienteCamposComponent, MotoCamposComponent,
    PagoCamposComponent, ChevronIconComponent],
  template: `
    <div class="max-w-3xl">
      <a class="inline-flex min-h-11 items-center text-sm text-neutral-400 hover:text-white" routerLink="/admin/clientes"><app-icon-chevron class="mr-1 inline-block rotate-180" size="h-4 w-4"></app-icon-chevron>Clientes</a>
      <app-page-header title="Nuevo cliente"></app-page-header>

      <form class="grid gap-4" (ngSubmit)="guardar()" novalidate>
        <div aria-live="polite">
          @if (aviso) {
            <div class="rounded-md border-l-4 border-danger-500 bg-danger-500/10 p-4">
              <p class="text-sm text-danger-500">{{ aviso }}</p>
            </div>
          }
        </div>

        <section class="card grid gap-4 p-5" aria-labelledby="titulo-cliente">
          <h2 id="titulo-cliente" class="font-semibold text-white">Cliente</h2>
          <app-cliente-campos [cliente]="cliente" [errores]="campos"></app-cliente-campos>
        </section>

        @for (moto of motos; track moto; let i = $index) {
          <section class="card grid gap-4 p-5" [attr.aria-label]="'Moto ' + (i + 1)">
            <div class="flex items-center justify-between gap-2">
              <h2 class="font-semibold text-white">Moto {{ i + 1 }}</h2>
              @if (i > 0) {
                <button type="button" class="btn-ghost min-h-11" (click)="quitar(i)">Quitar</button>
              }
            </div>
            <app-moto-campos [moto]="moto" [idBase]="'moto' + i" [errores]="campos" [prefijo]="'motos[' + i + '].'"></app-moto-campos>
          </section>
        }

        <div><button type="button" class="btn-outline min-h-11" (click)="agregar()">Agregar otra moto</button></div>

        @if (ofrecePago()) {
          <section class="card grid gap-4 p-5" aria-labelledby="titulo-pago">
            <h2 id="titulo-pago" class="font-semibold text-white">Primer pago</h2>
            <label class="flex min-h-11 cursor-pointer items-center gap-2.5 text-[15px]">
              <input type="checkbox" class="h-5 w-5 accent-primary-600" name="conPago" [(ngModel)]="conPago" />
              Registrar el primer pago
            </label>
            @if (conPago) {
              <app-pago-campos [pago]="pago" [errores]="campos" prefijo="pagoInicial." [esAdmin]="esAdmin"
                [ayudaDelMonto]="sugerido() ? 'Sugerido: una mensualidad por cada moto mensual.' : ''"
                (montoEscrito)="montoEscrito = true" (hayQuienRecibe)="hayQuienRecibe = $event"></app-pago-campos>
            }
          </section>
        }
        <div class="flex flex-wrap justify-end gap-2">
          <a class="btn-ghost min-h-11" routerLink="/admin/clientes">Cancelar</a>
          <button type="submit" class="btn-primary min-h-11" [disabled]="guardando || (pagaAhora() && !hayQuienRecibe)">{{ guardando ? 'Guardando…' : 'Guardar cliente' }}</button>
        </div>
      </form>
    </div>
  `,
})
export class ClienteNuevoComponent implements OnInit, DoCheck {
  cliente: ClienteDatos = { alias: '', telefono: '', nota: '' };
  motos: MotoForm[] = [motoEnBlanco()];
  campos: Record<string, string> = {};
  aviso = '';
  guardando = false;

  // RN-02, D64(2): la mensualidad es por adelantado, así que la casilla empieza marcada.
  conPago = true;
  pago = pagoEnBlanco();
  montoEscrito = false;
  hayQuienRecibe = false;
  private cuentaDesde: string | null = null;
  private mensualidad: number | null = null;
  readonly esAdmin: boolean;

  constructor(private api: ApiService, private router: Router, private host: ElementRef<HTMLElement>,
    auth: AuthService) {
    this.esAdmin = auth.isAdmin();
  }

  // Si una de las dos no carga, el alta queda como antes, sin «Primer pago»: el pago se puede registrar después.
  ngOnInit(): void {
    this.api.getCuentaDesde().subscribe({
      next: ({ cuentaDesde }) => (this.cuentaDesde = cuentaDesde),
      error: () => (this.cuentaDesde = null),
    });
    this.api.getPrecios().subscribe({
      next: (precios) => (this.mensualidad = precios.find((p) => p.concepto === 'MENSUALIDAD')?.vigente?.valor ?? null),
      error: () => (this.mensualidad = null),
    });
  }

  // El sugerido sigue a las motos mientras quien cobra no haya escrito otro monto (spec 04-pago-inicial, 4.4).
  ngDoCheck(): void {
    if (!this.montoEscrito) this.pago.monto = this.sugerido();
  }

  // D64(4), D64(5): sin «Usar la app desde el» o sin moto mensual no aparece, sin aviso; los días llegan en I7.
  ofrecePago(): boolean {
    return !!this.cuentaDesde && this.motos.some((m) => m.tipo === 'MENSUAL');
  }

  pagaAhora(): boolean {
    return this.ofrecePago() && this.conPago;
  }

  // D64(1): una mensualidad por cada moto mensual, al precio de hoy.
  sugerido(): number | null {
    if (!this.mensualidad) return null;
    return this.mensualidad * this.motos.filter((m) => m.tipo === 'MENSUAL').length;
  }

  agregar(): void {
    this.motos.push(motoEnBlanco());
  }

  // Los errores van por posición: al quitar una moto quedarían junto a otra.
  quitar(indice: number): void {
    this.motos.splice(indice, 1);
    this.campos = {};
    this.aviso = '';
  }

  guardar(): void {
    this.guardando = true;
    this.campos = {};
    this.aviso = '';
    const pagaAhora = this.pagaAhora();
    const alta = { ...this.cliente, motos: this.motos.map(aMotoNueva), pagoInicial: pagaAhora ? this.pago : null };
    this.api.crearCliente(alta).subscribe({
      next: (creado) => {
        if (pagaAhora) recordarQuienRecibio(this.pago);
        // A8, D64(3): el detalle confirma con un aviso breve y muestra el primer mes pagado.
        const aviso = pagaAhora ? 'Cliente y pago registrados' : 'Cliente registrado';
        this.router.navigate(['/admin/clientes', creado.id], { state: { aviso } });
      },
      error: (err: HttpErrorResponse) => {
        this.campos = camposDe(err);
        this.aviso = this.resumen(err);
        this.guardando = false;
        // El formulario es largo en el celular: el primer campo con error se trae a la vista.
        setTimeout(() => (this.host.nativeElement.querySelector('[aria-invalid="true"]') ?? this.host.nativeElement)
          .scrollIntoView({ block: 'center' }));
      },
    });
  }

  private resumen(err: HttpErrorResponse): string {
    const marcados = Object.keys(this.campos);
    if (!marcados.length) return mensajeDe(err, 'No se pudo guardar el cliente.');
    const posicion = /^motos\[(\d+)\]\.placa$/.exec(marcados[0]);
    if (err.status === 409 && posicion) {
      const placa = this.motos[Number(posicion[1])].placa.replace(/\s/g, '').toUpperCase();
      return `No se guardó: la placa ${placa} está repetida.`;
    }
    return marcados.length === 1 ? 'Revise el campo marcado.' : `Revise los ${marcados.length} campos marcados.`;
  }
}
