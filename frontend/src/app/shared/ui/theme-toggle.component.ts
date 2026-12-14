import { Component, Input } from '@angular/core';
import { ThemeService } from '../../core/services/theme.service';

@Component({
  selector: 'app-theme-toggle',
  standalone: true,
  template: `
    <button
      [class]="boton"
      (click)="theme.toggle()"
      [attr.aria-label]="theme.isDark ? 'Cambiar a tema claro' : 'Cambiar a tema oscuro'"
    >
      @if (theme.isDark) {
        <svg [attr.class]="size" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="12" cy="12" r="4"></circle>
          <path d="M12 2v2m0 16v2M4.93 4.93l1.41 1.41m11.32 11.32l1.41 1.41M2 12h2m16 0h2M4.93 19.07l1.41-1.41M17.66 6.34l1.41-1.41"></path>
        </svg>
      } @else {
        <svg [attr.class]="size" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
          <path d="M12 3a6 6 0 009 9 9 9 0 11-9-9z"></path>
        </svg>
      }
    </button>
  `,
})
export class ThemeToggleComponent {
  size = 'h-[18px] w-[18px]';
  // RNF-01: la landing y el login lo piden de 44 px; las pantallas privadas lo usan pequeño.
  @Input() boton = 'btn-ghost btn-sm';
  constructor(public theme: ThemeService) {}
}