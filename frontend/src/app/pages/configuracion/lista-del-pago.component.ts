import { HttpErrorResponse } from '@angular/common/http';
import { Component, Input, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { camposDe } from '../../shared/errores';
import type { ListaDelPago, OpcionDelPago } from '../../core/models';

// Una de las dos listas que ofrece el pago, quién recibe el dinero (RF-27) o los canales de la transferencia (RF-28),
// con agregar, cambiar el nombre, desactivar y activar (D59). Nada se borra (RN-10). Los textos llegan del padre y son
// los del boceto aprobado de BSM-29.
@Component({
  selector: 'app-lista-del-pago',
  standalone: true,
  imports: [FormsModule],
  template: `
    <section class="card mt-5 space-y-4 p-5" [attr.aria-label]="titulo">
      <h2 class="text-lg font-semibold text-white">{{ titulo }}</h2>
      <p class="text-sm text-neutral-400">{{ ayuda }}</p>
      <div aria-live="polite">
        @if (error) {
          <div class="rounded-md border-l-4 border-danger-500 bg-danger-500/10 p-4">
            <p class="text-sm text-danger-500">{{ error }}</p>
          </div>
        }
      </div>

      @if (opciones.length) {
        <ul class="border-t border-neutral-800">
          @for (o of opciones; track o.id) {
            <li class="flex flex-wrap items-center justify-between gap-x-3 gap-y-1.5 border-b border-neutral-800 py-2.5">
              @if (editando === o.id) {
                <form class="flex w-full flex-wrap items-start gap-2" (ngSubmit)="renombrar(o)" novalidate [attr.aria-label]="'Cambiar nombre de ' + o.nombre">
                  <label class="label w-full" [for]="lista + '-nombre-' + o.id">Nombre</label>
                  <div class="min-w-0 flex-[1_1_180px]">
                    <input class="input min-h-11" [id]="lista + '-nombre-' + o.id" name="nombre" maxlength="40" [(ngModel)]="nombreNuevo"
                      [attr.aria-invalid]="!!camposEdicion['nombre']" [attr.aria-describedby]="camposEdicion['nombre'] ? lista + '-nombre-error' : null" />
                    @if (camposEdicion['nombre']) {
                      <p class="mt-1 text-xs text-danger-500" [id]="lista + '-nombre-error'">{{ camposEdicion['nombre'] }}</p>
                    }
                  </div>
                  <button type="submit" class="btn-primary min-h-11" [disabled]="guardando">Guardar</button>
                  <button type="button" class="btn-ghost min-h-11" (click)="cerrar()">Cancelar</button>
                </form>
              } @else {
                <span class="min-w-0 break-words" [class.text-neutral-400]="!o.activo">
                  {{ o.nombre }}
                  @if (!o.activo) {
                    <span class="ml-1.5 inline-flex rounded-full border border-neutral-700 px-2.5 py-0.5 text-xs text-neutral-400">{{ desactivado }}</span>
                  }
                </span>
                <span class="flex flex-wrap gap-1">
                  <button type="button" class="btn-ghost min-h-11" (click)="abrir(o)">Cambiar nombre</button>
                  <button type="button" class="btn-ghost min-h-11" [disabled]="guardando" (click)="activar(o, !o.activo)">
                    {{ o.activo ? 'Desactivar' : 'Activar' }}
                  </button>
                </span>
              }
            </li>
          }
        </ul>
      } @else if (vacio && !cargando && !error) {
        <p class="rounded-lg border border-primary-500/40 bg-primary-500/10 px-3.5 py-3 text-sm">{{ vacio }}</p>
      }

      <form class="flex flex-wrap items-start gap-2.5" (ngSubmit)="agregar()" novalidate [attr.aria-label]="etiquetaAgregar">
        <div class="min-w-0 flex-[1_1_200px]">
          <label class="label" [for]="lista + '-agregar'">{{ etiquetaAgregar }}</label>
          <input class="input min-h-11" [id]="lista + '-agregar'" name="nuevo" maxlength="40" [(ngModel)]="nombre"
            [attr.aria-invalid]="!!campos['nombre']" [attr.aria-describedby]="campos['nombre'] ? lista + '-agregar-error' : null" />
          @if (campos['nombre']) {
            <p class="mt-1 text-xs text-danger-500" [id]="lista + '-agregar-error'">{{ campos['nombre'] }}</p>
          }
        </div>
        <button type="submit" class="btn-primary min-h-11 sm:mt-6" [disabled]="guardando">Agregar</button>
      </form>
    </section>
  `,
})
export class ListaDelPagoComponent implements OnInit {
  @Input({ required: true }) lista!: ListaDelPago;
  @Input({ required: true }) titulo!: string;
  @Input({ required: true }) ayuda!: string;
  @Input({ required: true }) etiquetaAgregar!: string;
  @Input({ required: true }) desactivado!: string;
  @Input() vacio = '';

  opciones: OpcionDelPago[] = [];
  cargando = true;
  guardando = false;
  error = '';
  nombre = '';
  campos: Record<string, string> = {};
  editando: number | null = null;
  nombreNuevo = '';
  camposEdicion: Record<string, string> = {};

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.cargar();
  }

  abrir(opcion: OpcionDelPago): void {
    this.editando = opcion.id;
    this.nombreNuevo = opcion.nombre;
    this.camposEdicion = {};
    this.error = '';
  }

  cerrar(): void {
    this.editando = null;
    this.camposEdicion = {};
  }

  agregar(): void {
    this.empezar();
    this.api.agregarOpcion(this.lista, this.nombre).subscribe({
      next: () => {
        this.nombre = '';
        this.listo();
      },
      error: (err: HttpErrorResponse) => this.fallo(err, (c) => (this.campos = c)),
    });
  }

  renombrar(opcion: OpcionDelPago): void {
    this.empezar();
    this.api.renombrarOpcion(this.lista, opcion.id, this.nombreNuevo).subscribe({
      next: () => {
        this.editando = null;
        this.listo();
      },
      error: (err: HttpErrorResponse) => this.fallo(err, (c) => (this.camposEdicion = c)),
    });
  }

  activar(opcion: OpcionDelPago, activa: boolean): void {
    this.empezar();
    this.api.activarOpcion(this.lista, opcion.id, activa).subscribe({
      next: () => this.listo(),
      error: (err: HttpErrorResponse) => this.fallo(err, () => undefined),
    });
  }

  private cargar(): void {
    this.api.getOpciones(this.lista).subscribe({
      next: (opciones) => {
        this.opciones = opciones;
        this.cargando = false;
      },
      error: (err: HttpErrorResponse) => {
        this.error = err.status === 0 ? 'Error de conexión con el servidor.' : 'No se pudo cargar la configuración.';
        this.cargando = false;
      },
    });
  }

  // Cada acción empieza sin el error de la anterior, también el que quedó bajo un campo.
  private empezar(): void {
    this.guardando = true;
    this.error = '';
    this.campos = {};
    this.camposEdicion = {};
  }

  // El orden lo da la API (activos primero, cada grupo por nombre), así que la lista se vuelve a pedir.
  private listo(): void {
    this.guardando = false;
    this.cargar();
  }

  // Un 400 o un 409 traen el motivo junto al campo; cualquier otro error va arriba de la tarjeta.
  private fallo(err: HttpErrorResponse, ponerCampos: (campos: Record<string, string>) => void): void {
    if ((err.status === 400 || err.status === 409) && err.error?.campos) {
      ponerCampos(camposDe(err));
    } else {
      this.error = this.mensajeDeError(err);
    }
    this.guardando = false;
  }

  private mensajeDeError(err: HttpErrorResponse): string {
    if (err.status === 0) return 'Error de conexión con el servidor.';
    if (err.status === 403) return 'Solo el administrador puede cambiar la configuración del negocio.';
    return err.error?.message || 'No se pudo guardar la configuración.';
  }
}
