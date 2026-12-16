import { Component, EventEmitter, Input, Output } from '@angular/core';
import type { TipoPlan } from '../../core/models';
import { nombreDelPlan } from './plan-chip.component';

// Mensual o por días, en dos botones de radio (boceto de BSM-20).
@Component({
  selector: 'app-tipo-plan',
  standalone: true,
  template: `
    <span class="label" [id]="nombre + '-titulo'">{{ titulo }}</span>
    <div class="inline-flex overflow-hidden rounded-lg border border-neutral-700" role="radiogroup" [attr.aria-labelledby]="nombre + '-titulo'">
      @for (tipo of tipos; track tipo) {
        <label class="flex min-h-11 cursor-pointer items-center px-4 text-sm has-[:focus-visible]:ring-2 has-[:focus-visible]:ring-inset has-[:focus-visible]:ring-primary-300"
          [class]="valor === tipo ? 'bg-primary-600 text-sobre-relleno' : 'text-neutral-300'">
          <input type="radio" class="sr-only" [name]="nombre" [value]="tipo" [checked]="valor === tipo" (change)="valorChange.emit(tipo)" />
          {{ nombreDelPlan(tipo) }}
        </label>
      }
    </div>
  `,
})
export class TipoPlanComponent {
  @Input({ required: true }) nombre!: string;
  @Input() titulo = 'Plan';
  @Input({ required: true }) valor!: TipoPlan;
  @Output() valorChange = new EventEmitter<TipoPlan>();

  readonly tipos: TipoPlan[] = ['MENSUAL', 'POR_DIAS'];
  readonly nombreDelPlan = nombreDelPlan;
}
