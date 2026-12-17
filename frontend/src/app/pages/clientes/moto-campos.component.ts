import { Component, Input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import type { MotoNueva, TipoPlan } from '../../core/models';
import { PRIMERA_ENTRADA, hoyEnBogota } from '../../shared/formato';
import { TipoPlanComponent } from './tipo-plan.component';

export interface MotoForm {
  placa: string;
  descripcion: string;
  tipo: TipoPlan;
  desde: string;
}

export function motoEnBlanco(): MotoForm {
  return { placa: '', descripcion: '', tipo: 'MENSUAL', desde: hoyEnBogota() };
}

export function aMotoNueva(moto: MotoForm): MotoNueva {
  return { placa: moto.placa, descripcion: moto.descripcion, plan: { tipo: moto.tipo, desde: moto.desde || null } };
}

// Los campos de una moto, para el alta, «Agregar moto» y «Editar moto», que no lleva plan (RF-02, RN-01). El error de
// cada campo va debajo de él; «prefijo» es la ruta del campo en la respuesta de la API (spec 03-clientes-motos, 4.4).
@Component({
  selector: 'app-moto-campos',
  standalone: true,
  imports: [FormsModule, TipoPlanComponent],
  host: { class: 'grid gap-4' },
  template: `
    <div class="grid gap-4 sm:grid-cols-2">
      <div>
        <label class="label" [for]="idBase + '-placa'">Placa <span class="font-normal text-neutral-400">(opcional)</span></label>
        <input class="input min-h-11 font-semibold uppercase tracking-wide placeholder:font-normal placeholder:normal-case placeholder:tracking-normal"
          [id]="idBase + '-placa'" maxlength="8" autocomplete="off" autocapitalize="characters" placeholder="Sin placa"
          [(ngModel)]="moto.placa" [attr.aria-invalid]="!!error('placa')" [attr.aria-describedby]="idBase + '-placa-ayuda'" />
        <p class="mt-1 text-xs" [id]="idBase + '-placa-ayuda'" [class]="error('placa') ? 'text-danger-500' : 'text-neutral-400'">
          {{ error('placa') || 'Como ABC12D. Si no tiene, déjela vacía.' }}
        </p>
      </div>
      <div>
        <label class="label" [for]="idBase + '-descripcion'">Descripción <span class="font-normal text-neutral-400">(opcional)</span></label>
        <input class="input min-h-11" [id]="idBase + '-descripcion'" maxlength="80" [(ngModel)]="moto.descripcion"
          [attr.aria-invalid]="!!error('descripcion')" />
        @if (error('descripcion')) {
          <p class="mt-1 text-xs text-danger-500">{{ error('descripcion') }}</p>
        }
      </div>
    </div>

    @if (conPlan) {
      <app-tipo-plan [nombre]="idBase + '-plan'" [(valor)]="moto.tipo"></app-tipo-plan>
      <div class="max-w-[280px]">
        <label class="label" [for]="idBase + '-desde'">Empieza el</label>
        <input type="date" class="input min-h-11" [id]="idBase + '-desde'" [min]="primeraEntrada" [(ngModel)]="moto.desde"
          [attr.aria-invalid]="!!errorDelPlan()" [attr.aria-describedby]="idBase + '-desde-ayuda'" />
        <p class="mt-1 text-xs" [id]="idBase + '-desde-ayuda'" [class]="errorDelPlan() ? 'text-danger-500' : 'text-neutral-400'">
          {{ errorDelPlan() || ayudaDelPlan() }}
        </p>
      </div>
    }
  `,
})
export class MotoCamposComponent {
  @Input({ required: true }) moto!: MotoForm;
  @Input({ required: true }) idBase!: string;
  @Input() errores: Record<string, string> = {};
  @Input() prefijo = '';
  @Input() conPlan = true;

  readonly primeraEntrada = PRIMERA_ENTRADA;

  error(campo: string): string {
    return this.errores[this.prefijo + campo] ?? '';
  }

  errorDelPlan(): string {
    return this.error('plan.desde') || this.error('plan');
  }

  ayudaDelPlan(): string {
    if (this.moto.tipo === 'POR_DIAS') return 'El precio de cada día se define en Tarifas.';
    const paga = this.moto.desde ? `Paga el ${Number(this.moto.desde.slice(8))} de cada mes. ` : '';
    return paga + 'Para un cliente del cuaderno, ponga el día en que entró.';
  }
}
