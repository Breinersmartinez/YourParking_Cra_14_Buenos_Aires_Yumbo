import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet],
  template: `
    <a href="#main-content" (click)="saltarAlContenido($event)" class="sr-only focus:not-sr-only focus:fixed focus:left-4 focus:top-4 focus:z-[60] focus:rounded-lg focus:bg-primary-600 focus:px-4 focus:py-2.5 focus:text-sobre-relleno">
      Saltar al contenido
    </a>
    <router-outlet></router-outlet>
  `,
})
export class AppComponent {
  // D52: con withHashLocation el router tomaría #main-content como una ruta y llevaría a la landing. El salto lo hace
  // el código: el <main> de cada página recibe el foco y se desplaza a la vista; con prefers-reduced-motion, sin
  // animación, porque scrollIntoView sigue el scroll-behavior de styles.css (RNF-22).
  saltarAlContenido(evento: Event): void {
    evento.preventDefault();
    const contenido = document.getElementById('main-content');
    contenido?.focus({ preventScroll: true });
    contenido?.scrollIntoView();
  }
}
