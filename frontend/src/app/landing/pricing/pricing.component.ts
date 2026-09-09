import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { pricingOptions } from '../../shared/constants/landing-data';
import { CheckIconComponent } from '../../shared/icons/icons';

@Component({
  selector: 'app-pricing',
  standalone: true,
  template: `
    <div class="mt-24" id="Precios">
      <span class="inline-block rounded-md border border-primary-500/30 bg-primary-500/10 px-3 py-1 text-sm font-medium text-primary-300">
        Tarifas
      </span>
      <h2 class="display-md mt-8 max-w-2xl tracking-tightest">
        Tarifas del parqueadero
      </h2>
      <div class="mt-14 grid grid-cols-1 gap-5 md:grid-cols-2 xl:grid-cols-3">
        @for (option of pricingOptions; track option.title) {
          <div
            class="relative flex flex-col rounded-2xl border p-7 transition-all duration-200 hover:-translate-y-1"
            [class]="option.popular
              ? 'border-primary-500 bg-gradient-to-b from-primary-500/15 to-ink-900 shadow-cardHover'
              : 'border-neutral-700 bg-ink-900 hover:border-neutral-500'"
          >
            <div class="flex items-baseline justify-between">
              <p class="text-lg font-semibold text-white">{{ option.title }}</p>
              @if (option.popular) {
                <span class="rounded-md bg-primary-600 px-2.5 py-1 text-xs font-semibold text-[#fff]">
                  Popular
                </span>
              }
            </div>
            <p class="mt-5">
              <span class="nums text-4xl font-bold text-primary-400">{{ option.price }}</span>
            </p>
            <ul class="mb-8 mt-6 flex-1">
              @for (item of option.features; track item) {
                <li class="mt-3 flex items-start text-neutral-300">
                  <app-icon-check [size]="'h-5 w-5'"></app-icon-check>
                  <span class="ml-2">{{ item }}</span>
                </li>
              }
            </ul>
            <button (click)="goLogin()" class="mt-auto w-full py-2.5" [class]="option.popular ? 'btn-primary' : 'btn-outline'">
              Reservar
            </button>
          </div>
        }
      </div>
    </div>
  `,
  imports: [CheckIconComponent],
})
export class PricingComponent {
  pricingOptions = pricingOptions;

  constructor(private router: Router) {}

  goLogin(): void {
    this.router.navigate(['/login']);
  }
}
