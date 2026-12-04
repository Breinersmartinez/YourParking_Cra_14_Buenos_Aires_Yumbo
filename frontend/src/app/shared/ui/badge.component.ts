import { Component, Input } from '@angular/core';

const STATE_COLORS: Record<string, string> = {
  true: 'badge-green',
  false: 'badge-red',
};

const LABELS: Record<string, string> = {
  ADMIN: 'Administrador',
  OPERATOR: 'Operador',
  SUPERVISOR: 'Supervisor',
  VIGILANTE: 'Vigilante',
  USER: 'Usuario',
};

@Component({
  selector: 'app-badge',
  standalone: true,
  template: `<span [class]="statusClass()">{{ statusLabel() }}</span>`,
})
export class BadgeComponent {
  @Input() value: unknown;

  statusClass(): string {
    const v = this.value;
    if (v === true || v === false) return STATE_COLORS[String(v)] || 'badge-gray';
    return STATE_COLORS[String(v)] || 'badge-gray';
  }

  statusLabel(): string {
    const v = this.value;
    if (v === true || v === false) return v ? 'Activo' : 'Inactivo';
    return LABELS[String(v)] || String(v);
  }
}
