import { HttpErrorResponse } from '@angular/common/http';
import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { FormsModule } from '@angular/forms';
import type { Cuenta, PagoNuevo } from '../../core/models';
import { ApiService } from '../../core/services/api.service';
import { camposDe, mensajeDe } from '../../shared/errores';
import { formatCurrency } from '../../shared/formato';
import { ModalComponent } from '../../shared/ui/modal.component';
import { PagoCamposComponent, pagoEnBlanco, recordarQuienRecibio } from './pago-campos.component';

// La ventana del pago (RF-06, RF-27, RF-28, boceto de BSM-30). Trae escrito lo que debe (D60(1)) y recuerda en este
// navegador a quien recibió el último pago (D58(10)), así que pagar una mensualidad son dos toques desde el cliente.
// Los campos son los de app-pago-campos, que también usa el alta (D58(3)).
@Component({
  selector: 'app-registrar-pago',
  standalone: true,
  imports: [FormsModule, ModalComponent, PagoCamposComponent],
  template: `
    <app-modal title="Registrar pago" [descripcion]="descripcion()" [open]="abierta" [showFooter]="true" [movimiento]="true" (onClose)="cerrar.emit()">
      <form id="pago" class="grid gap-4" (ngSubmit)="guardar()" novalidate aria-label="Registrar pago">
        @if (aviso) {
          <div class="rounded-md border-l-4 border-danger-500 bg-danger-500/10 p-4" role="alert">
            <p class="text-sm text-danger-500">{{ aviso }}</p>
          </div>
        }
        <!-- Lo que va dentro de app-modal se crea con la página aunque la ventana esté cerrada: así los campos se crean
             en cada apertura, con las listas al día, y no antes de la primera. -->
        @for (vez of [aperturas]; track vez) {
          @if (vez > 0) {
            <app-pago-campos [pago]="pago" [errores]="errores" [esAdmin]="esAdmin" (hayQuienRecibe)="hayQuienRecibe = $event"></app-pago-campos>
          }
        }
      </form>
      <ng-container modal-footer>
        <button type="button" class="btn-ghost min-h-11" (click)="cerrar.emit()">Cancelar</button>
        <button type="submit" form="pago" class="btn-primary min-h-11" [disabled]="guardando || !hayQuienRecibe">Guardar pago</button>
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

  pago: PagoNuevo = pagoEnBlanco();
  aperturas = 0;
  hayQuienRecibe = false;
  guardando = false;
  aviso = '';
  errores: Record<string, string> = {};

  constructor(private api: ApiService) {}

  // Cada vez que se abre empieza de nuevo, con lo que debe y la fecha de ese momento: la página puede seguir abierta
  // pasada la medianoche.
  ngOnChanges(cambios: SimpleChanges): void {
    if (!cambios['abierta'] || !this.abierta) return;
    this.pago = pagoEnBlanco();
    this.pago.monto = this.saldo > 0 ? this.saldo : null;
    this.aperturas++;
    this.hayQuienRecibe = false;
    this.aviso = '';
    this.errores = {};
    this.guardando = false;
  }

  descripcion(): string {
    const saldo = this.saldo > 0 ? `Debe ${formatCurrency(this.saldo)}`
      : this.saldo < 0 ? `A favor ${formatCurrency(-this.saldo)}` : 'Saldo $0';
    return `${this.alias} · ${saldo}`;
  }

  guardar(): void {
    this.guardando = true;
    this.aviso = '';
    this.errores = {};
    this.api.registrarPago(this.idCliente, this.pago).subscribe({
      next: (cuenta) => {
        recordarQuienRecibio(this.pago);
        this.registrado.emit(cuenta);
      },
      error: (err: HttpErrorResponse) => {
        this.guardando = false;
        this.errores = camposDe(err);
        if (!Object.keys(this.errores).length) this.aviso = mensajeDe(err, 'No se pudo guardar.');
      },
    });
  }
}
