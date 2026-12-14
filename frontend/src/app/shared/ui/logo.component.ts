import { Component, Input } from '@angular/core';

// D50(6): la marca YP con el pin, en SVG en línea, sin el carro ni la línea «BY BM…».
// Con `cae`, el pin cae sobre la P al aparecer (A1 en la landing, A3 en el login; D50(7)).
@Component({
  selector: 'app-logo',
  standalone: true,
  template: `
    <svg viewBox="0 0 64 64" [attr.width]="tamano" [attr.height]="tamano" aria-hidden="true" [class.logo-cae]="cae">
      <g fill="none" stroke-width="7" stroke-linecap="round" stroke-linejoin="round">
        <path class="stroke-neutral-400" d="M9 20 L21 34 L33 20 M21 34 V56" />
        <path class="stroke-primary-500" d="M33 56 V34 H43 a8 8 0 0 1 0 16 H33" />
      </g>
      <ellipse class="sombra fill-primary-500/35" cx="43" cy="34" rx="5" ry="1.6" />
      <g class="pin">
        <path class="fill-accent-400" d="M43 4 a9 9 0 0 1 9 9 c0 7 -9 18 -9 18 s-9 -11 -9 -18 a9 9 0 0 1 9 -9z" />
        <circle class="fill-ink-950" cx="43" cy="13" r="3.4" />
      </g>
    </svg>
  `,
})
export class LogoComponent {
  @Input() tamano = 36;
  @Input() cae = false;
}
