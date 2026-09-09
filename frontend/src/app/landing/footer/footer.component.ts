import { Component } from '@angular/core';
import { RouterModule } from '@angular/router';
import { platformLinks } from '../../shared/constants/landing-data';

@Component({
  selector: 'app-footer',
  standalone: true,
  template: `
    <footer class="mt-24 border-t border-neutral-800 bg-ink-900/60 py-14">
      <div class="mx-auto max-w-7xl px-6">
        <div class="grid grid-cols-1 gap-10 lg:grid-cols-3">
          <div>
            <div class="mb-4 flex items-center gap-2">
              <span class="text-lg font-bold text-white">
                Your<em class="not-italic text-primary-500">Parking</em>
              </span>
            </div>
            <p class="max-w-sm text-sm leading-relaxed text-neutral-400">
              Parqueadero inteligente en la Cra 14, Buenos Aires, Yumbo. Reserva, paga y monitorea tu espacio con seguridad.
            </p>
          </div>
          <div>
            <h3 class="mb-4 text-sm font-semibold text-neutral-200">Sitio</h3>
            <ul class="space-y-2.5">
              <li><a routerLink="/" class="text-neutral-400 transition-colors hover:text-primary-400">Inicio</a></li>
              <li><a routerLink="/login" class="text-neutral-400 transition-colors hover:text-primary-400">Ingresar</a></li>
              <li><a routerLink="/signup" class="text-neutral-400 transition-colors hover:text-primary-400">Crear cuenta</a></li>
              <li>
                <a href="https://api.whatsapp.com/send/?phone=573138619952" class="text-neutral-400 transition-colors hover:text-primary-400">
                  Contacto por WhatsApp
                </a>
              </li>
            </ul>
          </div>
          <div>
            <h3 class="mb-4 text-sm font-semibold text-neutral-200">Servicios</h3>
            <ul class="space-y-2.5">
              @for (platform of platformLinks; track platform.text) {
                <li><a routerLink="/signup" class="text-neutral-400 transition-colors hover:text-primary-400">{{ platform.text }}</a></li>
              }
            </ul>
          </div>
        </div>
        <div class="mt-12 flex flex-col items-center justify-between gap-3 border-t border-neutral-800 pt-6 text-sm text-neutral-500 sm:flex-row">
          <span>© {{ currentYear }} YourParking · Todos los derechos reservados.</span>
          <span class="flex gap-5">
            <a href="#" class="transition-colors hover:text-neutral-300" aria-disabled="true">Políticas de privacidad</a>
            <a href="#" class="transition-colors hover:text-neutral-300" aria-disabled="true">Términos y condiciones</a>
          </span>
        </div>
      </div>
    </footer>
  `,
  imports: [RouterModule],
})
export class FooterComponent {
  currentYear = new Date().getFullYear();
  platformLinks = platformLinks;
}
