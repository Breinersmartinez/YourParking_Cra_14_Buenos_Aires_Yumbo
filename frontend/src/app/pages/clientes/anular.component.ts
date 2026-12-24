import { HttpErrorResponse } from '@angular/common/http';
import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { FormsModule } from '@angular/forms';
import type { Cuenta } from '../../core/models';
import { ApiService } from '../../core/services/api.service';
import { camposDe, mensajeDe } from '../../shared/errores';
import { ModalComponent } from '../../shared/ui/modal.component';

export interface QueSeAnula {
  tipo: 'mensualidad' | 'pago';
  id: number;
  descripcion: string;
}

// La ventana para anular una mensualidad o un pago (RF-08, RN-10, boceto de BSM-31), como la del pago (A7). Dice qué
// pasa después, porque anular cambia lo que debe el cliente (D58(1), D61(1)). El motivo y si ya estaba anulado los
// comprueba la API; aquí solo se muestran sus mensajes.
@Component({
  selector: 'app-anular',
  standalone: true,
  imports: [FormsModule, ModalComponent],
  template: `
    <app-modal [title]="titulo()" [descripcion]="que?.descripcion ?? ''" [open]="abierta" [showFooter]="true" [movimiento]="true" (onClose)="cerrar.emit()">
      <form id="anular" class="grid gap-4" (ngSubmit)="anular()" novalidate [attr.aria-label]="titulo()">
        @if (aviso) {
          <div class="rounded-md border-l-4 border-danger-500 bg-danger-500/10 p-4" role="alert">
            <p class="text-sm text-danger-500">{{ aviso }}</p>
          </div>
        }
        <p class="text-sm text-neutral-400">
          @if (que?.tipo === 'pago') {
            Las mensualidades que cubría vuelven a quedar por pagar.
          } @else {
            Esta mensualidad deja de cobrarse y no se vuelve a anotar. Si tenía algo pagado, pasa a la siguiente o queda a favor.
          }
        </p>
        <div>
          <label class="label" for="anular-motivo">Motivo</label>
          <textarea id="anular-motivo" class="input min-h-[88px] resize-y [overflow-wrap:anywhere]" name="motivo" maxlength="200" [(ngModel)]="motivo"
            [attr.aria-invalid]="!!campos['motivo']" aria-describedby="anular-motivo-error"></textarea>
          @if (campos['motivo']) {
            <p class="mt-1 text-xs text-danger-500" id="anular-motivo-error">{{ campos['motivo'] }}</p>
          }
        </div>
      </form>
      <ng-container modal-footer>
        <button type="button" class="btn-ghost min-h-11" (click)="cerrar.emit()">Cancelar</button>
        <button type="submit" form="anular" class="btn-danger min-h-11" [disabled]="guardando">{{ titulo() }}</button>
      </ng-container>
    </app-modal>
  `,
})
export class AnularComponent implements OnChanges {
  @Input({ required: true }) idCliente!: number;
  @Input() que: QueSeAnula | null = null;
  @Input() abierta = false;
  @Output() anulado = new EventEmitter<Cuenta>();
  @Output() cerrar = new EventEmitter<void>();

  motivo = '';
  guardando = false;
  aviso = '';
  campos: Record<string, string> = {};

  constructor(private api: ApiService) {}

  // Cada vez que se abre empieza sin motivo ni mensajes.
  ngOnChanges(cambios: SimpleChanges): void {
    if (!cambios['abierta'] || !this.abierta) return;
    this.motivo = '';
    this.aviso = '';
    this.campos = {};
    this.guardando = false;
  }

  titulo(): string {
    return this.que?.tipo === 'pago' ? 'Anular pago' : 'Anular mensualidad';
  }

  anular(): void {
    if (!this.que) return;
    this.guardando = true;
    this.aviso = '';
    this.campos = {};
    const peticion = this.que.tipo === 'pago'
      ? this.api.anularPago(this.idCliente, this.que.id, this.motivo)
      : this.api.anularMensualidad(this.idCliente, this.que.id, this.motivo);
    peticion.subscribe({
      next: (cuenta) => this.anulado.emit(cuenta),
      error: (err: HttpErrorResponse) => {
        this.guardando = false;
        this.campos = camposDe(err);
        if (!Object.keys(this.campos).length) this.aviso = mensajeDe(err, 'No se pudo guardar.');
      },
    });
  }
}
