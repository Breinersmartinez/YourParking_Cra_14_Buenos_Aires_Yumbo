import { NgTemplateOutlet } from '@angular/common';
import { Component } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/services/auth.service';
import {
  MenuIconComponent, CuadernoIconComponent, ClientesIconComponent, UsersIconComponent, RatesIconComponent,
  LogoutIconComponent, ConfiguracionIconComponent,
} from '../shared/icons/icons';

import { ThemeToggleComponent } from '../shared/ui/theme-toggle.component';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, NgTemplateOutlet,
    MenuIconComponent, CuadernoIconComponent, ClientesIconComponent, UsersIconComponent, RatesIconComponent,
    LogoutIconComponent, ConfiguracionIconComponent, ThemeToggleComponent],
  template: `
    <div class="min-h-screen bg-ink-950">
      <!-- Sidebar desktop -->
      <aside class="fixed inset-y-0 left-0 z-40 hidden w-64 flex-col border-r border-neutral-800 bg-ink-900 lg:flex">
        <ng-container *ngTemplateOutlet="sidebarContent"></ng-container>
      </aside>

      <!-- Sidebar móvil -->
      @if (open) {
        <div class="fixed inset-0 z-50 lg:hidden">
          <div class="absolute inset-0 bg-black/60" (click)="open = false"></div>
          <aside class="absolute inset-y-0 left-0 flex w-64 flex-col border-r border-neutral-800 bg-ink-900">
            <ng-container *ngTemplateOutlet="sidebarContent"></ng-container>
          </aside>
        </div>
      }

      <!-- Main -->
      <div class="lg:pl-64">
        <header class="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-neutral-800 bg-ink-900/80 px-4 backdrop-blur sm:px-6">
          <div class="flex items-center gap-3">
            <button class="btn-ghost btn-sm lg:hidden" (click)="open = true"><app-icon-menu></app-icon-menu></button>
            <div class="flex items-center gap-2">
              <span class="h-3 w-3 rounded-full bg-primary-500"></span>
              <span class="text-sm font-semibold text-neutral-200">Panel de Administración</span>
            </div>
          </div>
          <div class="flex items-center gap-3">
            <app-theme-toggle></app-theme-toggle>
            <div class="hidden text-right sm:block">
              <p class="text-sm font-semibold text-neutral-100">{{ auth.getFullName() }}</p>
              <p class="text-xs text-neutral-400">{{ auth.getRole() }}</p>
            </div>
            <button (click)="logout()" class="btn-danger btn-sm">Salir</button>
          </div>
        </header>

        <main id="main-content" tabindex="-1" class="p-4 outline-none sm:p-6 lg:p-8">
          <router-outlet></router-outlet>
        </main>
      </div>
    </div>

    <ng-template #sidebarContent>
      <div class="flex h-16 items-center gap-2 border-b border-neutral-800 px-5">
        <span class="text-lg font-bold tracking-tight text-white">
          Your<em class="text-primary-400 not-italic">Parking</em>
        </span>
      </div>
      <nav class="flex-1 space-y-6 overflow-y-auto p-4">
        <div>
          <p class="mb-2 px-3 text-xs font-medium text-neutral-500">Gestión</p>
          <ul class="space-y-1">
            <li><a routerLink="/admin/cuaderno" [class]="navClass('/admin/cuaderno')" (click)="open = false"><span class="shrink-0"><app-icon-cuaderno></app-icon-cuaderno></span>Cuaderno</a></li>
            <li><a routerLink="/admin/clientes" [class]="navClass('/admin/clientes')" (click)="open = false"><span class="shrink-0"><app-icon-clientes></app-icon-clientes></span>Clientes</a></li>
            <li><a routerLink="/admin/tarifas" [class]="navClass('/admin/tarifas')" (click)="open = false"><span class="shrink-0"><app-icon-rates></app-icon-rates></span>Tarifas</a></li>
            <li><a routerLink="/admin/usuarios" [class]="navClass('/admin/usuarios')" (click)="open = false"><span class="shrink-0"><app-icon-users></app-icon-users></span>Usuarios</a></li>
            <!-- D50(5): solo el ADMIN cambia la configuración; ocultarlo evita un 403 seguro, la protección está en la API. -->
            @if (auth.isAdmin()) {
              <li><a routerLink="/admin/configuracion" [class]="navClass('/admin/configuracion')" (click)="open = false"><span class="shrink-0"><app-icon-configuracion></app-icon-configuracion></span>Configuración</a></li>
            }
          </ul>
        </div>
      </nav>
      <div class="border-t border-neutral-800 p-4">
        <button (click)="logout()" class="btn-outline w-full text-neutral-300">
          <app-icon-logout></app-icon-logout>
          Cerrar sesión
        </button>
      </div>
    </ng-template>
  `,
})
export class AdminLayoutComponent {
  open = false;

  constructor(public auth: AuthService, private router: Router) {}

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }

  navClass(path: string, end = false): string {
    const active = this.router.isActive(path, end);
    return 'flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium ' +
      (active ? 'bg-primary-600 text-sobre-relleno' : 'text-neutral-300 hover:bg-neutral-800 hover:text-white');
  }
}
