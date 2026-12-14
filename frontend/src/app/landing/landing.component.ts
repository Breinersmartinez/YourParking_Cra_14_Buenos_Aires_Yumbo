import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService } from '../core/services/api.service';
import { Negocio } from '../core/models';
import { LogoComponent } from '../shared/ui/logo.component';
import { ThemeToggleComponent } from '../shared/ui/theme-toggle.component';
import { ApareceDirective } from './aparece.directive';

// RF-36: la página pública dice solo lo verdadero. El nombre, el WhatsApp (que es también el Nequi) y la dirección
// salen de la Configuración del negocio (RF-37, CS-11), nunca del código; sin cifras de tarifas hasta I3 (D50(1)).
@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [RouterLink, LogoComponent, ThemeToggleComponent, ApareceDirective],
  template: `
    <header class="border-b border-neutral-800">
      <div class="mx-auto flex h-16 w-full max-w-[1080px] items-center justify-between gap-2 px-5">
        <a routerLink="/" class="flex min-h-11 min-w-11 items-center gap-2.5 text-lg font-bold tracking-tight">
          <app-logo></app-logo>
          <!-- A 360 px la palabra se ve oculta pero sigue siendo el nombre del enlace para el lector de pantalla. -->
          <span class="max-[400px]:sr-only">YourParking</span>
        </a>
        <div class="flex items-center gap-1">
          <app-theme-toggle boton="btn-ghost h-11 w-11 p-0"></app-theme-toggle>
          <a routerLink="/login" class="btn-outline min-h-11 px-[18px] text-[15px]">Ingreso del personal</a>
        </div>
      </div>
    </header>

    <main id="main-content" tabindex="-1" class="mx-auto w-full max-w-[1080px] px-5 outline-none">
      <section class="grid items-end gap-6 pb-4 pt-12 min-[820px]:grid-cols-[1.25fr_1fr] min-[820px]:gap-12 min-[820px]:pt-24">
        <div appAparece>
          <h1 class="display-lg max-w-[14ch]">Parqueadero de motos en Yumbo</h1>
          @if (estado === 'cargando') {
            <span class="esqueleto mt-3.5 h-[1.1em] w-3/4"></span>
          } @else if (negocio) {
            <p class="funde mt-3.5 break-all text-[15px] text-neutral-400">{{ negocio.nombre }}</p>
          }
          <p class="mt-5 max-w-[46ch] text-lg leading-relaxed">
            Parqueadero de motos cubierto y vigilado. Por mes, por días o por una visita.
          </p>
          @if (estado === 'cargando') {
            <span class="esqueleto mt-7 h-11 w-52"></span>
          } @else if (negocio?.whatsapp) {
            <a [href]="enlaceWhatsApp" class="btn-primary funde mt-7 min-h-11 px-[18px] text-[15px]">Escribir por WhatsApp</a>
          }
        </div>

        @if (estado === 'error') {
          <div class="card p-6" appAparece="80" role="status">
            <h2 class="mb-3 text-xl font-semibold tracking-tight">No se pudieron cargar los datos</h2>
            <p class="text-neutral-400">El contacto y la dirección no están disponibles en este momento. Intente de nuevo más tarde.</p>
          </div>
        } @else if (estado === 'cargando' || negocio?.direccion) {
          <div class="card p-6" appAparece="80">
            <h2 class="mb-3 text-xl font-semibold tracking-tight">Dónde queda</h2>
            @if (estado === 'cargando') {
              <span class="esqueleto mb-4 h-9 w-full"></span>
              <span class="esqueleto h-11 w-40"></span>
            } @else {
              <p class="funde mb-4 text-[clamp(1.5rem,4.5vw,2.25rem)] font-semibold leading-tight tracking-tight">{{ negocio?.direccion }}</p>
              <a [href]="enlaceMapa" class="btn-outline funde min-h-11 px-[18px] text-[15px]">Abrir en el mapa</a>
            }
          </div>
        }
      </section>

      <section class="grid gap-4 pb-14 pt-4 min-[820px]:grid-cols-2">
        <div class="card p-6" appAparece="140">
          <h2 class="mb-3 text-xl font-semibold tracking-tight">Cómo se paga</h2>
          <div class="flex items-baseline justify-between gap-3 py-3">Efectivo</div>
          @if (estado === 'cargando') {
            <div class="flex items-baseline justify-between gap-3 border-t border-neutral-800 py-3">
              <span>Nequi</span><span class="esqueleto h-[1.1em] w-28"></span>
            </div>
          } @else if (negocio?.whatsapp) {
            <div class="flex items-baseline justify-between gap-3 border-t border-neutral-800 py-3">
              <span>Nequi</span><span class="nums funde whitespace-nowrap">{{ numero }}</span>
            </div>
            <p class="mt-1.5 text-[13px] text-neutral-400">El Nequi es el mismo número del WhatsApp.</p>
          }
        </div>
        <div class="card p-6" appAparece="200">
          <h2 class="mb-3 text-xl font-semibold tracking-tight">Tarifas</h2>
          <p class="leading-relaxed">Mensualidad, por días, o una visita de noche, de día o de 24 horas.</p>
          @if (estado === 'cargando') {
            <span class="esqueleto mt-2 h-[1.1em] w-2/3"></span>
          } @else if (negocio?.whatsapp) {
            <p class="funde mt-2 text-neutral-400">Pregunte el valor por WhatsApp: <span class="nums whitespace-nowrap">{{ numero }}</span>.</p>
          }
        </div>
      </section>
    </main>

    <!-- D50(4): lo vacío no se muestra; sin nombre (cargando o con la API caída) no queda una franja vacía. -->
    @if (negocio?.nombre) {
      <footer class="funde border-t border-neutral-800 py-6 text-sm text-neutral-400">
        <div class="mx-auto w-full max-w-[1080px] px-5">
          <span class="break-all">{{ negocio?.nombre }}</span>
        </div>
      </footer>
    }
  `,
})
export class LandingComponent implements OnInit {
  estado: 'cargando' | 'listo' | 'error' = 'cargando';
  negocio: Negocio | null = null;

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    // RNF-10: si el servidor duerme, el esqueleto queda hasta que responda; si falla, un aviso sin datos.
    this.api.getNegocio().subscribe({
      next: (negocio) => {
        this.negocio = negocio;
        this.estado = 'listo';
      },
      error: () => (this.estado = 'error'),
    });
  }

  get enlaceWhatsApp(): string {
    return `https://wa.me/57${this.negocio?.whatsapp}`;
  }

  // D50(8): una búsqueda de Google Maps con la dirección codificada, sin mapa incrustado.
  get enlaceMapa(): string {
    return `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(this.negocio?.direccion ?? '')}`;
  }

  get numero(): string {
    const w = this.negocio?.whatsapp ?? '';
    return `${w.slice(0, 3)} ${w.slice(3, 6)} ${w.slice(6)}`;
  }
}
