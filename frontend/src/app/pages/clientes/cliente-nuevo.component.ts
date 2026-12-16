import { HttpErrorResponse } from '@angular/common/http';
import { Component, ElementRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import type { ClienteDatos } from '../../core/models';
import { ApiService } from '../../core/services/api.service';
import { camposDe, mensajeDe } from '../../shared/errores';
import { ChevronIconComponent } from '../../shared/icons/icons';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';
import { ClienteCamposComponent } from './cliente-campos.component';
import { MotoCamposComponent, MotoForm, aMotoNueva, motoEnBlanco } from './moto-campos.component';

// RN-01: el alta de un cliente con sus motos y el plan inicial de cada una, todo o nada.
@Component({
  selector: 'app-cliente-nuevo',
  standalone: true,
  imports: [FormsModule, RouterLink, PageHeaderComponent, ClienteCamposComponent, MotoCamposComponent,
    ChevronIconComponent],
  template: `
    <div class="max-w-3xl">
      <a class="inline-flex min-h-11 items-center text-sm text-neutral-400 hover:text-white" routerLink="/admin/clientes"><app-icon-chevron class="mr-1 inline-block rotate-180" size="h-4 w-4"></app-icon-chevron>Clientes</a>
      <app-page-header title="Nuevo cliente"></app-page-header>

      <form class="grid gap-4" (ngSubmit)="guardar()" novalidate>
        <div aria-live="polite">
          @if (aviso) {
            <div class="rounded-md border-l-4 border-danger-500 bg-danger-500/10 p-4">
              <p class="text-sm text-danger-500">{{ aviso }}</p>
            </div>
          }
        </div>

        <section class="card grid gap-4 p-5" aria-labelledby="titulo-cliente">
          <h2 id="titulo-cliente" class="font-semibold text-white">Cliente</h2>
          <app-cliente-campos [cliente]="cliente" [errores]="campos"></app-cliente-campos>
        </section>

        @for (moto of motos; track moto; let i = $index) {
          <section class="card grid gap-4 p-5" [attr.aria-label]="'Moto ' + (i + 1)">
            <div class="flex items-center justify-between gap-2">
              <h2 class="font-semibold text-white">Moto {{ i + 1 }}</h2>
              @if (i > 0) {
                <button type="button" class="btn-ghost min-h-11" (click)="quitar(i)">Quitar</button>
              }
            </div>
            <app-moto-campos [moto]="moto" [idBase]="'moto' + i" [errores]="campos" [prefijo]="'motos[' + i + '].'"></app-moto-campos>
          </section>
        }

        <div><button type="button" class="btn-outline min-h-11" (click)="agregar()">Agregar otra moto</button></div>
        <div class="flex flex-wrap justify-end gap-2">
          <a class="btn-ghost min-h-11" routerLink="/admin/clientes">Cancelar</a>
          <button type="submit" class="btn-primary min-h-11" [disabled]="guardando">{{ guardando ? 'Guardando…' : 'Guardar cliente' }}</button>
        </div>
      </form>
    </div>
  `,
})
export class ClienteNuevoComponent {
  cliente: ClienteDatos = { alias: '', telefono: '', nota: '' };
  motos: MotoForm[] = [motoEnBlanco()];
  campos: Record<string, string> = {};
  aviso = '';
  guardando = false;

  constructor(private api: ApiService, private router: Router, private host: ElementRef<HTMLElement>) {}

  agregar(): void {
    this.motos.push(motoEnBlanco());
  }

  // Los errores van por posición: al quitar una moto quedarían junto a otra.
  quitar(indice: number): void {
    this.motos.splice(indice, 1);
    this.campos = {};
    this.aviso = '';
  }

  guardar(): void {
    this.guardando = true;
    this.campos = {};
    this.aviso = '';
    this.api.crearCliente({ ...this.cliente, motos: this.motos.map(aMotoNueva) }).subscribe({
      next: () => this.router.navigate(['/admin/clientes']),
      error: (err: HttpErrorResponse) => {
        this.campos = camposDe(err);
        this.aviso = this.resumen(err);
        this.guardando = false;
        // El formulario es largo en el celular: el primer campo con error se trae a la vista.
        setTimeout(() => (this.host.nativeElement.querySelector('[aria-invalid="true"]') ?? this.host.nativeElement)
          .scrollIntoView({ block: 'center' }));
      },
    });
  }

  private resumen(err: HttpErrorResponse): string {
    const marcados = Object.keys(this.campos);
    if (!marcados.length) return mensajeDe(err, 'No se pudo guardar el cliente.');
    const posicion = /^motos\[(\d+)\]\.placa$/.exec(marcados[0]);
    if (err.status === 409 && posicion) {
      const placa = this.motos[Number(posicion[1])].placa.replace(/\s/g, '').toUpperCase();
      return `No se guardó: la placa ${placa} está repetida.`;
    }
    return marcados.length === 1 ? 'Revise el campo marcado.' : `Revise los ${marcados.length} campos marcados.`;
  }
}
