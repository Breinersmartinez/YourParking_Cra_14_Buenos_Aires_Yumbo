import { HttpErrorResponse } from '@angular/common/http';
import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import type { MetodoDePago, OpcionDelPago, PagoNuevo } from '../../core/models';
import { ApiService } from '../../core/services/api.service';
import { mensajeDe } from '../../shared/errores';
import { PRIMERA_ENTRADA, hoyEnBogota } from '../../shared/formato';

const RECIBIDO_POR = 'yp-pago-recibido-por';

export function pagoEnBlanco(): PagoNuevo {
  return { monto: null, fecha: hoyEnBogota(), metodo: 'EFECTIVO', idCanal: null, idReceptor: null, nota: '' };
}

// D58(10): el formulario recuerda en este navegador a quien recibió el último pago guardado.
export function recordarQuienRecibio(pago: PagoNuevo): void {
  localStorage.setItem(RECIBIDO_POR, String(pago.idReceptor));
}

// Los campos de un pago, para la ventana de BSM-30 y el «Primer pago» del alta (RF-06, RF-27, RF-28, D58(3)). Ofrece
// solo a las personas y los canales activos (D59(2)); las reglas las comprueba la API y aquí solo se muestran sus
// mensajes bajo cada campo; «prefijo» es la ruta del campo en la respuesta (spec 04-pago-inicial, 4.3).
@Component({
  selector: 'app-pago-campos',
  standalone: true,
  imports: [FormsModule, RouterLink],
  host: { class: 'grid gap-4' },
  template: `
    @if (avisoDeListas) {
      <div class="rounded-md border-l-4 border-danger-500 bg-danger-500/10 p-4" role="alert">
        <p class="text-sm text-danger-500">{{ avisoDeListas }}</p>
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
          inputmode="numeric" autocomplete="off" [ngModel]="montoTexto()" (ngModelChange)="escribirMonto($event)"
          [attr.aria-invalid]="!!error('monto')" aria-describedby="pago-monto-ayuda" />
      </div>
      @if (error('monto')) {
        <p class="mt-1 text-xs text-danger-500" id="pago-monto-ayuda">{{ error('monto') }}</p>
      } @else if (ayudaDelMonto) {
        <p class="mt-1 text-xs text-neutral-400" id="pago-monto-ayuda">{{ ayudaDelMonto }}</p>
      }
    </div>
    <div>
      <label class="label" for="pago-recibe">Recibido por</label>
      <select id="pago-recibe" class="input min-h-11" name="idReceptor" [(ngModel)]="pago.idReceptor" [disabled]="!receptores.length"
        [attr.aria-invalid]="!!error('idReceptor')" aria-describedby="pago-recibe-error">
        <option [ngValue]="null" disabled>Elija quién</option>
        @for (r of receptores; track r.id) {
          <option [ngValue]="r.id">{{ r.nombre }}</option>
        }
      </select>
      @if (error('idReceptor')) {
        <p class="mt-1 text-xs text-danger-500" id="pago-recibe-error">{{ error('idReceptor') }}</p>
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
      @if (error('metodo')) {
        <p class="mt-1 text-xs text-danger-500">{{ error('metodo') }}</p>
      }
    </div>
    @if (pago.metodo === 'TRANSFERENCIA') {
      <div>
        <label class="label" for="pago-canal">Canal</label>
        <select id="pago-canal" class="input min-h-11" name="idCanal" [(ngModel)]="pago.idCanal"
          [attr.aria-invalid]="!!error('idCanal')" aria-describedby="pago-canal-error">
          <option [ngValue]="null">Sin canal</option>
          @for (c of canales; track c.id) {
            <option [ngValue]="c.id">{{ c.nombre }}</option>
          }
        </select>
        @if (error('idCanal')) {
          <p class="mt-1 text-xs text-danger-500" id="pago-canal-error">{{ error('idCanal') }}</p>
        }
      </div>
    }
    <div>
      <label class="label" for="pago-fecha">Fecha</label>
      <input id="pago-fecha" type="date" class="input min-h-11" name="fecha" [min]="primeraEntrada" [max]="hoy" [(ngModel)]="pago.fecha"
        [attr.aria-invalid]="!!error('fecha')" aria-describedby="pago-fecha-error" />
      @if (error('fecha')) {
        <p class="mt-1 text-xs text-danger-500" id="pago-fecha-error">{{ error('fecha') }}</p>
      }
    </div>
    <div>
      <label class="label" for="pago-nota">Nota (opcional)</label>
      <input id="pago-nota" class="input min-h-11" name="nota" maxlength="200" [(ngModel)]="pago.nota"
        [attr.aria-invalid]="!!error('nota')" aria-describedby="pago-nota-error" />
      @if (error('nota')) {
        <p class="mt-1 text-xs text-danger-500" id="pago-nota-error">{{ error('nota') }}</p>
      }
    </div>
  `,
})
export class PagoCamposComponent implements OnInit {
  @Input({ required: true }) pago!: PagoNuevo;
  @Input() errores: Record<string, string> = {};
  @Input() prefijo = '';
  @Input() esAdmin = false;
  @Input() ayudaDelMonto = '';
  @Output() montoEscrito = new EventEmitter<void>();
  // Sin nadie que reciba el dinero el pago no se puede guardar (D58(10)); quien usa los campos apaga su botón.
  @Output() hayQuienRecibe = new EventEmitter<boolean>();

  readonly hoy = hoyEnBogota();
  readonly primeraEntrada = PRIMERA_ENTRADA;
  readonly metodos: { valor: MetodoDePago; nombre: string }[] = [
    { valor: 'EFECTIVO', nombre: 'Efectivo' },
    { valor: 'TRANSFERENCIA', nombre: 'Transferencia' },
  ];

  receptores: OpcionDelPago[] = [];
  canales: OpcionDelPago[] = [];
  cargado = false;
  avisoDeListas = '';

  constructor(private api: ApiService) {}

  // Se crea cada vez que se abre la ventana o la página: las listas y la persona recordada llegan frescas.
  ngOnInit(): void {
    this.api.getOpciones('receptores').subscribe({
      next: (lista) => {
        this.receptores = lista.filter((r) => r.activo);
        const recordado = Number(localStorage.getItem(RECIBIDO_POR));
        this.pago.idReceptor = this.receptores.some((r) => r.id === recordado) ? recordado : null;
        this.cargado = true;
        this.hayQuienRecibe.emit(this.receptores.length > 0);
      },
      error: (err: HttpErrorResponse) => (this.avisoDeListas = mensajeDe(err, 'No se pudo cargar la configuración.')),
    });
    this.api.getOpciones('canales').subscribe({
      next: (lista) => (this.canales = lista.filter((c) => c.activo)),
      error: (err: HttpErrorResponse) => (this.avisoDeListas = mensajeDe(err, 'No se pudo cargar la configuración.')),
    });
  }

  error(campo: string): string {
    return this.errores[this.prefijo + campo] ?? '';
  }

  // Pesos enteros, con punto de miles.
  montoTexto(): string {
    return this.pago.monto ? this.pago.monto.toLocaleString('es-CO') : '';
  }

  escribirMonto(texto: string): void {
    const digitos = texto.replace(/\D/g, '').replace(/^0+/, '');
    this.pago.monto = digitos ? Number(digitos) : null;
    this.montoEscrito.emit();
  }

  // RN-12, D58(10): el canal solo va en una transferencia.
  elegirMetodo(metodo: MetodoDePago): void {
    this.pago.metodo = metodo;
    if (metodo === 'EFECTIVO') this.pago.idCanal = null;
  }
}
