import { Component } from '@angular/core';
import { checklistItems } from '../../shared/constants/landing-data';
import { CheckIconComponent } from '../../shared/icons/icons';

@Component({
  selector: 'app-workflow',
  standalone: true,
  template: `
    <div class="mt-24 border-b border-neutral-800 pb-8" id="Caracteristicas">
      <span class="inline-block rounded-md border border-primary-500/30 bg-primary-500/10 px-3 py-1 text-sm font-medium text-primary-300">
        Características
      </span>
      <h2 class="display-md mt-8 max-w-2xl tracking-tightest">
        Todo el parqueadero, controlado desde una sola plataforma
      </h2>
      <div class="mt-14 grid grid-cols-1 gap-10 lg:grid-cols-2 lg:gap-16">
        <div class="relative">
          <img
            src="assets/parqueaderoSeñalizacionRoja.jpg"
            alt="Señalización del parqueadero"
            class="w-full rounded-2xl border border-neutral-800 shadow-cardHover"
          />
          <div class="pointer-events-none absolute -bottom-6 -right-6 hidden h-32 w-32 rounded-2xl bg-primary-500/10 blur-2xl lg:block"></div>
        </div>
        <div class="pt-2 lg:pt-6">
          @for (item of checklistItems; track item.title) {
            <div class="mb-10 flex">
              <div class="mr-5 flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-primary-500/10 text-primary-400">
                <app-icon-check [size]="'h-5 w-5'"></app-icon-check>
              </div>
              <div>
                <h5 class="mb-2 mt-1 text-xl font-semibold text-white">{{ item.title }}</h5>
                <p class="text-neutral-400">{{ item.description }}</p>
              </div>
            </div>
          }
        </div>
      </div>
    </div>
  `,
  imports: [CheckIconComponent],
})
export class WorkflowComponent {
  checklistItems = checklistItems;
}
