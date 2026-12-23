import { Component, OnDestroy } from '@angular/core';

// Aviso que confirma sin pedir un clic: entra con fundido, se queda 4 s y se va solo (A8, «Pago registrado»).
// Mostrarlo otra vez antes de que se vaya vuelve a contar los 4 s.
@Component({
  selector: 'app-aviso-breve',
  standalone: true,
  template: `
    <div aria-live="polite">
      @if (mensaje) {
        <p class="fixed bottom-6 left-1/2 z-[60] -translate-x-1/2 whitespace-nowrap rounded-lg border border-success-500/50 bg-ink-850 px-[18px] py-3 font-medium text-success-500 shadow-cardHover"
          role="status" [class.aviso-entra]="!saliendo" [class.aviso-sale]="saliendo">{{ mensaje }}</p>
      }
    </div>
  `,
})
export class AvisoBreveComponent implements OnDestroy {
  mensaje = '';
  saliendo = false;
  private tiempos: ReturnType<typeof setTimeout>[] = [];

  mostrar(mensaje: string): void {
    this.limpiar();
    this.mensaje = mensaje;
    this.saliendo = false;
    this.tiempos.push(setTimeout(() => (this.saliendo = true), 4000));
    this.tiempos.push(setTimeout(() => (this.mensaje = ''), 4200));
  }

  ngOnDestroy(): void {
    this.limpiar();
  }

  private limpiar(): void {
    this.tiempos.forEach(clearTimeout);
    this.tiempos = [];
  }
}
