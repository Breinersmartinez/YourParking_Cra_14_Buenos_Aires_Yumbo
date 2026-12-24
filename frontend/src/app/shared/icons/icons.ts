import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-icon-menu',
  standalone: true,
  template: `<svg [attr.class]="size" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 6h16M4 12h16M4 18h16"/></svg>`,
})
export class MenuIconComponent {
  @Input() size = 'h-5 w-5';
}

@Component({
  selector: 'app-icon-cuaderno',
  standalone: true,
  template: `<svg [attr.class]="size" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M6 3h11a1 1 0 011 1v16a1 1 0 01-1 1H6a2 2 0 01-2-2V5a2 2 0 012-2z"/><path d="M8 3v18M11 8h4M11 12h4"/></svg>`,
})
export class CuadernoIconComponent {
  @Input() size = 'h-5 w-5';
}

@Component({
  selector: 'app-icon-clientes',
  standalone: true,
  template: `<svg [attr.class]="size" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M5 17h14l1-7H4l1 7z"/><path d="M4 10l-1 4M21 10l1 4"/><circle cx="7" cy="17" r="2"/><circle cx="17" cy="17" r="2"/></svg>`,
})
export class ClientesIconComponent {
  @Input() size = 'h-5 w-5';
}

@Component({
  selector: 'app-icon-users',
  standalone: true,
  template: `<svg [attr.class]="size" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="9" cy="8" r="3"/><path d="M3 20a6 6 0 0112 0M16 11a3 3 0 010 6M14 20a5 5 0 013-4"/></svg>`,
})
export class UsersIconComponent {
  @Input() size = 'h-5 w-5';
}

@Component({
  selector: 'app-icon-rates',
  standalone: true,
  template: `<svg [attr.class]="size" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M12 7v10M15 9.5c-.5-1-1.5-1.5-3-1.5-1.6 0-3 .8-3 2s1.4 2 3 2 3 .8 3 2-1.4 2-3 2c-1.5 0-2.5-.5-3-1.5"/></svg>`,
})
export class RatesIconComponent {
  @Input() size = 'h-5 w-5';
}

@Component({
  selector: 'app-icon-logout',
  standalone: true,
  template: `<svg [attr.class]="size" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M9 21H5a2 2 0 01-2-2V5a2 2 0 012-2h4M16 17l5-5-5-5M21 12H9"/></svg>`,
})
export class LogoutIconComponent {
  @Input() size = 'h-5 w-5';
}

@Component({
  selector: 'app-icon-configuracion',
  standalone: true,
  template: `<svg [attr.class]="size" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 6h10M18 6h2M4 12h4M12 12h8M4 18h12"/><circle cx="16" cy="6" r="2"/><circle cx="10" cy="12" r="2"/><circle cx="18" cy="18" r="2"/></svg>`,
})
export class ConfiguracionIconComponent {
  @Input() size = 'h-5 w-5';
}

// RNF-28: el cierre del modal es un ícono del mismo trazo que los demás, no un carácter de texto.
@Component({
  selector: 'app-icon-cerrar',
  standalone: true,
  template: `<svg [attr.class]="size" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18"/></svg>`,
})
export class CerrarIconComponent {
  @Input() size = 'h-5 w-5';
}

@Component({
  selector: 'app-icon-chevron',
  standalone: true,
  template: `<svg [attr.class]="size" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M9 6l6 6-6 6"/></svg>`,
})
export class ChevronIconComponent {
  @Input() size = 'h-5 w-5';
}
