import { Component } from '@angular/core';
import { testimonials } from '../../shared/constants/landing-data';

@Component({
  selector: 'app-testimonials',
  standalone: true,
  template: `
    <div class="mt-24" id="Opiniones">
      <span class="inline-block rounded-md border border-primary-500/30 bg-primary-500/10 px-3 py-1 text-sm font-medium text-primary-300">
        Opiniones
      </span>
      <h2 class="display-md mt-8 max-w-2xl tracking-tightest">
        Tres palabras que se repiten: rápido, seguro, confiable
      </h2>
      <div class="mt-14 space-y-5 md:columns-2 xl:columns-3 [&>*]:break-inside-avoid">
        @for (testimonial of testimonials; track testimonial.user) {
          <div class="rounded-2xl border border-neutral-800 bg-ink-900 p-6">
            <div class="mb-4 text-primary-400">
              ★★★★★
            </div>
            <p class="text-neutral-300">{{ testimonial.text }}</p>
            <div class="mt-8 flex items-start">
              <div class="mr-4 flex h-12 w-12 shrink-0 items-center justify-center rounded-xl border border-primary-500/30 bg-primary-500/10 text-sm font-semibold text-primary-300">
                {{ initials(testimonial.user) }}
              </div>
              <div>
                <h6 class="text-white">{{ testimonial.user }}</h6>
                <span class="text-sm italic text-primary-400">{{ testimonial.company }}</span>
              </div>
            </div>
          </div>
        }
      </div>
    </div>
  `,
})
export class TestimonialsComponent {
  testimonials = testimonials;

  initials(name: string): string {
    return name
      .split(' ')
      .map((part) => part[0])
      .slice(0, 2)
      .join('')
      .toUpperCase();
  }
}
