import { Component, EventEmitter, Input, OnDestroy, Output } from '@angular/core';
import { CerrarIconComponent } from '../icons/icons';

// Ventana sobre la página. Con «movimiento» entra desde abajo en el celular y con fundido en escritorio, y al cerrarse
// se queda 150 ms más para salir (A7, la ventana del pago); sin él aparece y se va de golpe, como hasta ahora.
@Component({
  selector: 'app-modal',
  standalone: true,
  imports: [CerrarIconComponent],
  template: `
    @if (visible) {
      <div class="fixed inset-0 z-50 flex justify-center" [class]="movimiento ? 'items-end sm:items-center sm:p-4' : 'items-center p-4'">
        <div class="absolute inset-0 bg-black/70 backdrop-blur-sm" [class.velo-entra]="movimiento && !saliendo"
          [class.velo-sale]="saliendo" (click)="onClose.emit()"></div>
        <div class="relative w-full max-w-lg border border-neutral-700 bg-ink-900 shadow-cardHover" role="dialog" aria-modal="true" [attr.aria-label]="title"
          [class]="movimiento ? 'rounded-t-2xl sm:rounded-2xl' : 'rounded-2xl'" [class.ventana-entra]="movimiento && !saliendo" [class.ventana-sale]="saliendo">
          <div class="flex items-start justify-between gap-3 border-b border-neutral-800 px-5 py-4">
            <div class="min-w-0">
              <h3 class="text-lg font-semibold tracking-tight text-white">{{ title }}</h3>
              @if (descripcion) {
                <p class="mt-0.5 text-sm text-neutral-400 [overflow-wrap:anywhere]">{{ descripcion }}</p>
              }
            </div>
            <button class="btn-ghost btn-sm" (click)="onClose.emit()" aria-label="Cerrar"><app-icon-cerrar size="h-4 w-4"></app-icon-cerrar></button>
          </div>
          <div class="overflow-y-auto px-5 py-4" [class]="movimiento ? 'max-h-[72vh]' : 'max-h-[70vh]'">
            <ng-content></ng-content>
          </div>
          @if (showFooter) {
            <div class="flex justify-end gap-2 border-t border-neutral-800 px-5 py-4">
              <ng-content select="[modal-footer]"></ng-content>
            </div>
          }
        </div>
      </div>
    }
  `,
})
export class ModalComponent implements OnDestroy {
  @Input() title = '';
  @Input() descripcion = '';
  @Input() showFooter = false;
  @Input() movimiento = false;
  @Output() onClose = new EventEmitter<void>();

  visible = false;
  saliendo = false;
  private salida?: ReturnType<typeof setTimeout>;

  @Input() set open(abierta: boolean) {
    clearTimeout(this.salida);
    if (abierta) {
      this.visible = true;
      this.saliendo = false;
    } else if (this.visible && this.movimiento) {
      this.saliendo = true;
      this.salida = setTimeout(() => {
        this.visible = false;
        this.saliendo = false;
      }, 150);
    } else {
      this.visible = false;
    }
  }

  ngOnDestroy(): void {
    clearTimeout(this.salida);
  }
}
