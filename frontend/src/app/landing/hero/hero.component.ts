import { Component } from '@angular/core';
import { Router, RouterModule } from '@angular/router';

@Component({
  selector: 'app-hero',
  standalone: true,
  template: `
    <div class="relative flex flex-col items-center pb-20 pt-16 lg:pb-28 lg:pt-24">
      <div class="pointer-events-none absolute -top-20 left-1/2 h-72 w-72 -translate-x-1/2 rounded-full bg-primary-600/20 blur-3xl"></div>
      <div class="pointer-events-none absolute right-[8%] top-40 h-56 w-56 rounded-full bg-primary-500/10 blur-3xl"></div>

      <div class="relative">
        <div class="mb-8 flex justify-center">
          <span class="inline-flex items-center gap-2 rounded-full border border-primary-500/30 bg-primary-500/10 px-4 py-1.5 text-xs font-medium tracking-wide text-primary-300">
            <span class="h-1.5 w-1.5 animate-pulse rounded-full bg-primary-400"></span>
            Cra 14 · Buenos Aires, Yumbo
          </span>
        </div>
        <h1 class="display-lg text-center tracking-tightest">
          Bienvenido a
          <span class="bg-gradient-to-r from-primary-400 via-primary-500 to-primary-600 bg-clip-text text-transparent">
            YourParking
          </span>
        </h1>
        <p class="mx-auto mt-8 max-w-3xl text-center text-lg text-neutral-400">
          El parqueadero inteligente que te permite reservar, pagar y monitorear
          tu espacio de estacionamiento de forma rápida y segura. Olvídate de
          dar vueltas buscando dónde estacionar.
        </p>
      </div>

      <div class="relative mt-10 flex flex-wrap justify-center gap-4">
        <button class="btn-primary px-8 py-3 text-base" (click)="goLogin()">Reservar</button>
        <a
          href="https://api.whatsapp.com/send/?phone=573138619952&text&type=phone_number&app_absent=0"
          class="btn-outline px-8 py-3 text-base"
        >
          Contactarse
        </a>
      </div>
    </div>
  `,
  imports: [RouterModule],
})
export class HeroComponent {
  constructor(private router: Router) {}

  goLogin(): void {
    this.router.navigate(['/login']);
  }
}
