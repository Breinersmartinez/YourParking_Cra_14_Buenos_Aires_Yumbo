import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

// D44(4) y D45(7): hasta I2 la raíz solo muestra este aviso y el acceso del personal, sin animación;
// la landing con los datos del negocio llega con RF-36.
@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [RouterLink],
  template: `
    <section class="flex min-h-screen flex-col items-center justify-center gap-6 bg-ink-950 px-6 text-center">
      <h1 class="text-xl font-semibold text-white">Parqueadero de motos. Muy pronto, más información.</h1>
      <a routerLink="/login" class="btn-primary">Ingresar</a>
    </section>
  `,
})
export class LandingComponent {}
