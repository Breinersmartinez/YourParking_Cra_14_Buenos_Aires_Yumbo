import { HttpErrorResponse } from '@angular/common/http';
import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import type { Cuenta, MetodoDePago, OpcionDelPago, PagoNuevo } from '../../core/models';
import { ApiService } from '../../core/services/api.service';
import { camposDe, mensajeDe } from '../../shared/errores';
import { PRIMERA_ENTRADA, formatCurrency, hoyEnBogota } from '../../shared/formato';
import { ModalComponent } from '../../shared/ui/modal.component';

const RECIBIDO_POR = 'yp-pago-recibido-por';

// La ventana del pago (RF-06, RF-27, RF-28, boceto de BSM-30). Trae escrito lo que debe (D60(1)) y recuerda en este
// navegador a quien recibió el último pago (D58(10)), así que pagar una mensualidad son dos toques desde el cliente.
// Las reglas las comprueba la API; aquí solo se muestran sus mensajes bajo cada campo (RNF-16).
@Component({
  selector: 'app-registrar-pago',
  standalone: true,
  imports: [FormsModule, RouterLink, ModalComponent],
  template: `
    <app-modal title="Registrar pago" [descripcion]="descripcion()" [open]="abierta" [showFooter]="true" [movimiento]="true" (onClose)="cerrar.emit()">
      <form id="pago" class="grid gap-4" (ngSubmit)="guardar()" novalidate aria-label="Registrar pago">
        @if (aviso) {
          <div class="rounded-md border-l-4 border-danger-500 bg-danger-500/10 p-4" role="alert">
            <p class="text-sm text-danger-500">{{ aviso }}</p>
          </div>
        }
        @if (cargado && !receptores.length) {
          <p class="rounded-lg border border-primary-500/40 bg-primary-500/10 px-3.5 py-3 text-sm" role="status">
            Falta quién recibe el dinero.<br />
            @if (esAdmin) {
              <a class="font-medium text-primary-400 hover:underline" routerLink="/admin/configuracion">Agregarlo en Configuración</a>
            } @else {
              Pídale al administrador que lo agregue.
            }
          </p>
        }
        <div>
          <label class="label" for="pago-monto">Monto</label>
          <div class="relative">
            <span class="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-neutral-400">$</span>
            <input id="pago-monto" class="input min-h-11 pl-7 text-[17px] font-semibold [font-variant-numeric:tabular-nums]" name="monto"
              inputmode="numeric" autocomplete="off" [ngModel]="montoTexto" (ngModelChange)="escribirMonto($event)"
              [attr.aria-invalid]="!!campos['monto']" aria-describedby="pago-monto-error" />
          </div>
          @if (campos['monto']) {
            <p class="mt-1 text-xs text-danger-500" id="pago-monto-error">{{ campos['monto'] }}</p>
          }
        </div>
        <div>
          <label class="label" for="pago-recibe">Recibido por</label>
          <select id="pago-recibe" class="input min-h-11" name="idReceptor" [(ngModel)]="pago.idReceptor" [disabled]="!receptores.length"
            [attr.aria-invalid]="!!campos['idReceptor']" aria-describedby="pago-recibe-error">
            <option [ngValue]="null" disabled>Elija quién</option>
            @for (r of receptores; track r.id) {
              <option [ngValue]="r.id">{{ r.nombre }}</option>
            }
          </select>
          @if (campos['idReceptor']) {
            <p class="mt-1 text-xs text-danger-500" id="pago-recibe-error">{{ campos['idReceptor'] }}</p>
          }
        </div>
        <div>
          <span class="label" id="pago-metodo">Cómo pagó</span>
          <div class="flex overflow-hidden rounded-lg border border-neutral-700" role="radiogroup" aria-labelledby="pago-metodo">
            @for (m of metodos; track m.valor) {
              <label class="flex min-h-11 flex-1 cursor-pointer items-center justify-center px-4 text-sm has-[:focus-visible]:ring-2 has-[:focus-visible]:ring-inset has-[:focus-visible]:ring-primary-300"
                [class]="pago.metodo === m.valor ? 'bg-primary-600 text-sobre-relleno' : 'text-neutral-300'">
                <input type="radio" class="sr-only" name="metodo" [value]="m.valor" [checked]="pago.metodo === m.valor" (change)="elegirMetodo(m.valor)" />
                {{ m.nombre }}
              </label>
            }
          </div>
          @if (campos['metodo']) {
            <p class="mt-1 text-xs text-danger-500">{{ campos['metodo'] }}</p>
          }
        </div>
        @if (pago.metodo === 'TRANSFERENCIA') {
          <div>
            <label class="label" for="pago-canal">Canal</label>
            <select id="pago-canal" class="input min-h-11" name="idCanal" [(ngModel)]="pago.idCanal"
              [attr.aria-invalid]="!!campos['idCanal']" aria-describedby="pago-canal-error">
              <option [ngValue]="null">Sin canal</option>
              @for (c of canales; track c.id) {
                <option [ngValue]="c.id">{{ c.nombre }}</option>
              }
            </select>
            @if (campos['idCanal']) {
              <p class="mt-1 text-xs text-danger-500" id="pago-canal-error">{{ campos['idCanal'] }}</p>
            }
          </div>
        }
        <div>
          <label class="label" for="pago-fecha">Fecha</label>
          <input id="pago-fecha" type="date" class="input min-h-11" name="fecha" [min]="primeraEntrada" [max]="hoy" [(ngModel)]="pago.fecha"
            [attr.aria-invalid]="!!campos['fecha']" aria-describedby="pago-fecha-error" />
          @if (campos['fecha']) {
            <p class="mt-1 text-xs text-danger-500" id="pago-fecha-error">{{ campos['fecha'] }}</p>
          }
        </div>
        <div>
          <label class="label" for="pago-nota">Nota (opcional)</label>
          <input id="pago-nota" class="input min-h-11" name="nota" maxlength="200" [(ngModel)]="pago.nota"
            [attr.aria-invalid]="!!campos['nota']" aria-describedby="pago-nota-error" />
          @if (campos['nota']) {
            <p class="mt-1 text-xs text-danger-500" id="pago-nota-error">{{ campos['nota'] }}</p>
          }
        </div>
      </form>
      <ng-container modal-footer>
        <button type="button" class="btn-ghost min-h-11" (click)="cerrar.emit()">Cancelar</button>
        <button type="submit" form="pago" class="btn-primary min-h-11" [disabled]="guardando || !receptores.length">Guardar pago</button>
      </ng-container>
    </app-modal>
  `,
})
export class RegistrarPagoComponent implements OnChanges {
  @Input({ required: true }) idCliente!: number;
  @Input({ required: true }) alias!: string;
  @Input({ required: true }) saldo!: number;
  @Input() abierta = false;
  @Input() esAdmin = false;
  @Output() registrado = new EventEmitter<Cuenta>();
  @Output() cerrar = new EventEmitter<void>();

  hoy = hoyEnBogota();
  readonly primeraEntrada = PRIMERA_ENTRADA;
  readonly metodos: { valor: MetodoDePago; nombre: string }[] = [
    { valor: 'EFECTIVO', nombre: 'Efectivo' },
    { valor: 'TRANSFERENCIA', nombre: 'Transferencia' },
  ];

  pago: PagoNuevo = this.enBlanco();
  montoTexto = '';
  receptores: OpcionDelPago[] = [];
  canales: OpcionDelPago[] = [];
  cargado = false;
  guardando = false;
  aviso = '';
  campos: Record<string, string> = {};

  constructor(private api: ApiService) {}

  // Cada vez que se abre empieza de nuevo, con lo que debe y la fecha de ese momento: la página puede seguir abierta
  // pasada la medianoche.
  ngOnChanges(cambios: SimpleChanges): void {
    if (!cambios['abierta'] || !this.abierta) return;
    this.hoy = hoyEnBogota();
    this.pago = this.enBlanco();
    this.montoTexto = this.saldo > 0 ? this.saldo.toLocaleString('es-CO') : '';
    this.pago.monto = this.saldo > 0 ? this.saldo : null;
    this.aviso = '';
    this.campos = {};
    this.guardando = false;
    this.cargarListas();
  }

  descripcion(): string {
    const saldo = this.saldo > 0 ? `Debe ${formatCurrency(this.saldo)}`
      : this.saldo < 0 ? `A favor ${formatCurrency(-this.saldo)}` : 'Saldo $0';
    return `${this.alias} · ${saldo}`;
  }

  // Pesos enteros: se queda con los dígitos y los muestra con punto de miles.
  escribirMonto(texto: string): void {
    const digitos = texto.replace(/\D/g, '').replace(/^0+/, '');
    this.pago.monto = digitos ? Number(digitos) : null;
    this.montoTexto = digitos ? Number(digitos).toLocaleString('es-CO') : '';
  }

  // RN-12, D58(10): el canal solo va en una transferencia.
  elegirMetodo(metodo: MetodoDePago): void {
    this.pago.metodo = metodo;
    if (metodo === 'EFECTIVO') this.pago.idCanal = null;
  }

  guardar(): void {
    this.guardando = true;
    this.aviso = '';
    this.campos = {};
    this.api.registrarPago(this.idCliente, this.pago).subscribe({
      next: (cuenta) => {
        localStorage.setItem(RECIBIDO_POR, String(this.pago.idReceptor));
        this.registrado.emit(cuenta);
      },
      error: (err: HttpErrorResponse) => {
        this.guardando = false;
        this.campos = camposDe(err);
        if (!Object.keys(this.campos).length) this.aviso = mensajeDe(err, 'No se pudo guardar.');
      },
    });
  }

  // Solo se ofrecen los activos (D59(2)); si quien se recordaba ya no recibe pagos, el campo queda vacío.
  private cargarListas(): void {
    this.cargado = false;
    this.api.getOpciones('receptores').subscribe({
      next: (lista) => {
        this.receptores = lista.filter((r) => r.activo);
        const recordado = Number(localStorage.getItem(RECIBIDO_POR));
        this.pago.idReceptor = this.receptores.some((r) => r.id === recordado) ? recordado : null;
        this.cargado = true;
      },
      error: (err: HttpErrorResponse) => (this.aviso = mensajeDe(err, 'No se pudo cargar la configuración.')),
    });
    this.api.getOpciones('canales').subscribe({
      next: (lista) => (this.canales = lista.filter((c) => c.activo)),
      error: (err: HttpErrorResponse) => (this.aviso = mensajeDe(err, 'No se pudo cargar la configuración.')),
    });
  }

  private enBlanco(): PagoNuevo {
    return { monto: null, fecha: hoyEnBogota(), metodo: 'EFECTIVO', idCanal: null, idReceptor: null, nota: '' };
  }
}
