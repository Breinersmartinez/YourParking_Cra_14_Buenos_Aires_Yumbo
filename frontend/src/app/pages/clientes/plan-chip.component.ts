import { Component, Input } from '@angular/core';
import type { Moto, TipoPlan } from '../../core/models';
import { fechaCorta } from '../../shared/formato';

export function nombreDelPlan(tipo: TipoPlan): string {
  return tipo === 'MENSUAL' ? 'Mensual' : 'Por días';
}

// El plan que rige hoy; en el mensual, el día de DESDE es el día de pago (RN-02, D53(6)). Una moto cuyo primer plan
// todavía no empieza muestra desde cuándo.
@Component({
  selector: 'app-plan-chip',
  standalone: true,
  host: { class: 'shrink-0' },
  template: `
    <span class="inline-flex min-h-7 items-center gap-1.5 whitespace-nowrap rounded-full border border-neutral-800 bg-ink-850 px-2.5 text-[13px] text-neutral-100">
      <span class="h-1.5 w-1.5 rounded-full" [class]="esMensual() ? 'bg-primary-400' : 'bg-neutral-400'"></span>
      {{ texto() }}
    </span>
  `,
})
export class PlanChipComponent {
  @Input({ required: true }) moto!: Moto;

  esMensual(): boolean {
    return !this.moto.fechaBaja && (this.moto.planVigente ?? this.moto.cambiosProgramados[0])?.tipo === 'MENSUAL';
  }

  texto(): string {
    // En «De baja» se ve que la moto ya lo estaba antes que su cliente (RF-04).
    if (this.moto.fechaBaja) return 'De baja';
    const vigente = this.moto.planVigente;
    if (vigente) {
      return vigente.tipo === 'MENSUAL' ? `Mensual · paga el ${Number(vigente.desde.slice(8))}` : 'Por días';
    }
    const proximo = this.moto.cambiosProgramados[0];
    return proximo ? `${nombreDelPlan(proximo.tipo)} desde el ${fechaCorta(proximo.desde)}` : 'Sin plan';
  }
}
