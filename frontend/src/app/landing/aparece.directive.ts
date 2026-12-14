import { Directive, ElementRef, Input, OnDestroy, OnInit } from '@angular/core';

// A1 (RNF-22, Anexo C): el bloque aparece una sola vez, cuando entra en la vista. El valor es el retraso en ms,
// para que los bloques de una misma fila no aparezcan juntos.
@Directive({
  selector: '[appAparece]',
  standalone: true,
  host: { class: 'aparece', '[style.animation-delay.ms]': 'retraso' },
})
export class ApareceDirective implements OnInit, OnDestroy {
  @Input({ alias: 'appAparece', transform: (valor: unknown) => Number(valor) || 0 }) retraso = 0;
  private observador?: IntersectionObserver;

  constructor(private elemento: ElementRef<HTMLElement>) {}

  ngOnInit(): void {
    // El navegador puede entregar juntas la entrada "fuera de vista" y la de "en vista" (pasa cuando la
    // respuesta de la API cambia la altura de la página); basta con que una diga que el bloque se ve.
    this.observador = new IntersectionObserver((entradas) => {
      if (entradas.some((entrada) => entrada.isIntersecting)) {
        this.elemento.nativeElement.classList.add('visible');
        this.observador?.disconnect();
      }
    });
    this.observador.observe(this.elemento.nativeElement);
  }

  ngOnDestroy(): void {
    this.observador?.disconnect();
  }
}
