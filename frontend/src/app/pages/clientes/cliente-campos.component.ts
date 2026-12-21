import { Component, Input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import type { ClienteDatos } from '../../core/models';

// Alias, teléfono y nota del cliente, sin cédula (RF-01, D53(9)); el alta y «Editar datos» usan los mismos.
@Component({
  selector: 'app-cliente-campos',
  standalone: true,
  imports: [FormsModule],
  host: { class: 'grid gap-4' },
  template: `
    <div>
      <label class="label" for="alias">Alias o nombre</label>
      <input class="input min-h-11" id="alias" name="alias" maxlength="80" [(ngModel)]="cliente.alias"
        [attr.aria-invalid]="!!errores['alias']" aria-describedby="alias-ayuda" />
      <p class="mt-1 text-xs" id="alias-ayuda" [class]="errores['alias'] ? 'text-danger-500' : 'text-neutral-400'">
        {{ errores['alias'] || 'Como lo conocen en la casa. No se pide cédula.' }}
      </p>
    </div>
    <div class="grid gap-4 sm:grid-cols-2">
      <div>
        <label class="label" for="telefono">Teléfono <span class="font-normal text-neutral-400">(opcional)</span></label>
        <input class="input min-h-11" id="telefono" name="telefono" inputmode="numeric" autocomplete="off" maxlength="10"
          [(ngModel)]="cliente.telefono" [attr.aria-invalid]="!!errores['telefono']" aria-describedby="telefono-ayuda" />
        <p class="mt-1 text-xs" id="telefono-ayuda" [class]="errores['telefono'] ? 'text-danger-500' : 'text-neutral-400'">
          {{ errores['telefono'] || '10 dígitos, sin el 57.' }}
        </p>
      </div>
      <div>
        <label class="label" for="nota">Nota <span class="font-normal text-neutral-400">(opcional)</span></label>
        <input class="input min-h-11" id="nota" name="nota" maxlength="500" [(ngModel)]="cliente.nota"
          [attr.aria-invalid]="!!errores['nota']" />
        @if (errores['nota']) {
          <p class="mt-1 text-xs text-danger-500">{{ errores['nota'] }}</p>
        }
      </div>
    </div>
  `,
})
export class ClienteCamposComponent {
  @Input({ required: true }) cliente!: ClienteDatos;
  @Input() errores: Record<string, string> = {};
}
