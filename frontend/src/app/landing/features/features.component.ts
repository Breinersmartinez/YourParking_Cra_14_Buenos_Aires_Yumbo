import { Component } from '@angular/core';
import { features } from '../../shared/constants/landing-data';
import { CheckIconComponent } from '../../shared/icons/icons';

@Component({
  selector: 'app-features',
  standalone: true,
  template: `
    <div class="mt-24 border-b border-neutral-800 pb-8" id="Servicios">
      <span class="inline-block rounded-md border border-primary-500/30 bg-primary-500/10 px-3 py-1 text-sm font-medium text-primary-300">
        Servicios
      </span>
      <div class="mt-8 max-w-2xl">
        <h2 class="display-md tracking-tightest">
          Controlamos cada ingreso y
          <span class="bg-gradient-to-r from-primary-400 to-primary-600 bg-clip-text text-transparent">
            salida para garantizar la seguridad de tu vehículo.
          </span>
        </h2>
      </div>
      <div class="mt-14 grid grid-cols-1 gap-x-10 gap-y-12 sm:grid-cols-2 lg:grid-cols-12">
        @for (feature of features; track feature.text; let i = $index) {
          <div
            class="flex"
            [class]="i % 3 === 0 ? 'lg:col-span-4' : i % 3 === 1 ? 'lg:col-span-5 lg:mt-12' : 'lg:col-span-3 lg:mt-4'"
          >
            <div class="mr-5 flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-primary-500/10 text-primary-400">
              <app-icon-check [size]="'h-5 w-5'"></app-icon-check>
            </div>
            <div>
              <h5 class="mb-3 text-xl font-semibold text-white">{{ feature.text }}</h5>
              <p class="text-neutral-400">{{ feature.description }}</p>
            </div>
          </div>
        }
      </div>
    </div>
  `,
  imports: [CheckIconComponent],
})
export class FeaturesComponent {
  features = features;
}
