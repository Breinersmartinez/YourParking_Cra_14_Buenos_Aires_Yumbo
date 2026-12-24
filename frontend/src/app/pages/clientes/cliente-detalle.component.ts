import { HttpErrorResponse } from '@angular/common/http';
import { Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import type { CargoAnulado, CargoDeCuenta, Cliente, ClienteDatos, Cuenta, Moto, PagoAnulado, PagoDeCuenta, Plan, Precio, PreciosPropios, TipoPlan } from '../../core/models';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { camposDe, mensajeDe } from '../../shared/errores';
import { PRIMERA_ENTRADA, fechaCorta, fechaYHora, formatCurrency, formatTelefono, hoyEnBogota } from '../../shared/formato';
import { ChevronIconComponent } from '../../shared/icons/icons';
import { AvisoBreveComponent } from '../../shared/ui/aviso-breve.component';
import { PageHeaderComponent } from '../../shared/ui/page-header.component';
import { AnularComponent, QueSeAnula } from './anular.component';
import { ClienteCamposComponent } from './cliente-campos.component';
import { MotoCamposComponent, MotoForm, aMotoNueva, motoEnBlanco } from './moto-campos.component';
import { PlanChipComponent, nombreDelPlan } from './plan-chip.component';
import { RegistrarPagoComponent } from './registrar-pago.component';
import { TipoPlanComponent } from './tipo-plan.component';

// Lo que está abierto dentro de la página: un formulario o una confirmación a la vez.
interface Panel {
  que: 'datos' | 'agregar' | 'baja' | 'editar' | 'plan' | 'corregir' | 'baja-moto'
    | 'precio' | 'precio-primero' | 'precio-corregir' | 'precio-volver';
  moto?: number;
}

// Una fila de la sección «Anulado», sea mensualidad o pago.
interface Anulado {
  clave: string;
  titulo: string;
  valor: number;
  detalle: string;
  anuladoPor: string;
  anuladoEl: string;
  motivo: string;
}

// Un cliente con sus motos (RF-01, RF-02, RF-04) y, en las motos por días, su precio propio (RF-17). Cambiar, corregir o
// anular un plan o un precio y las bajas solo se ofrecen al ADMIN (D53(2), D54(1)); ocultarlos no protege nada, la API
// responde 403 (RN-20). Con un cambio de precio programado no se ofrece otro precio nuevo (D57(6)). La tarjeta «Cuenta»
// muestra el estado de cada mensualidad y los pagos, y abre la ventana del pago (RF-06, RN-11); el ADMIN anula desde
// ella y lo anulado queda abajo con quién, cuándo y por qué (RF-08, RN-10).
@Component({
  selector: 'app-cliente-detalle',
  standalone: true,
  imports: [FormsModule, RouterLink, PageHeaderComponent, ClienteCamposComponent, MotoCamposComponent,
    PlanChipComponent, TipoPlanComponent, ChevronIconComponent, RegistrarPagoComponent, AnularComponent, AvisoBreveComponent],
  template: `
    <div class="max-w-3xl [overflow-wrap:anywhere]">
      <a class="inline-flex min-h-11 items-center text-sm text-neutral-400 hover:text-white" routerLink="/admin/clientes"><app-icon-chevron class="mr-1 inline-block rotate-180" size="h-4 w-4"></app-icon-chevron>Clientes</a>

      <div #mensajes aria-live="polite">
        @if (aviso) {
          <div class="mb-4 rounded-md border-l-4 border-danger-500 bg-danger-500/10 p-4">
            <p class="text-sm text-danger-500">{{ aviso }}</p>
          </div>
        }
        @if (exito) {
          <div class="mb-4 rounded-md border-l-4 border-success-500 bg-success-500/10 p-4">
            <p class="text-sm text-success-500">{{ exito }}</p>
          </div>
        }
      </div>

      @if (cargando) {
        <p class="text-sm text-neutral-400">Cargando…</p>
      } @else if (cliente) {
        <app-page-header [title]="cliente.alias" [description]="cliente.fechaBaja ? 'De baja desde el ' + fecha(cliente.fechaBaja) + '.' : ''">
          @if (panel?.que !== 'datos') {
            <button type="button" class="btn-outline min-h-11" (click)="abrirDatos()">Editar datos</button>
          }
        </app-page-header>

        @if (panel?.que === 'datos') {
          <form class="card grid gap-4 p-5" (ngSubmit)="guardarDatos()" novalidate aria-label="Editar datos del cliente">
            <app-cliente-campos [cliente]="datos" [errores]="campos"></app-cliente-campos>
            <div class="flex flex-wrap justify-end gap-2">
              <button type="button" class="btn-ghost min-h-11" (click)="cerrar()">Cancelar</button>
              <button type="submit" class="btn-primary min-h-11" [disabled]="guardando">Guardar datos</button>
            </div>
          </form>
        } @else {
          <section class="card p-5" aria-label="Datos del cliente">
            <dl class="grid gap-3 sm:grid-cols-2">
              <div>
                <dt class="text-xs text-neutral-400">Teléfono</dt>
                <dd class="mt-0.5 text-sm" [class.text-neutral-400]="!cliente.telefono">{{ cliente.telefono ? telefono(cliente.telefono) : 'Sin teléfono' }}</dd>
              </div>
              <div>
                <dt class="text-xs text-neutral-400">Nota</dt>
                <dd class="mt-0.5 text-sm" [class.text-neutral-400]="!cliente.nota">{{ cliente.nota || 'Sin nota' }}</dd>
              </div>
            </dl>
          </section>
        }

        <section class="card mt-7 grid gap-3.5 p-5" aria-label="Cuenta del cliente">
          <div class="flex flex-wrap items-baseline justify-between gap-x-4 gap-y-1">
            <h2 class="text-lg font-semibold text-white">Cuenta</h2>
            @if (cuenta) {
              <p class="text-[22px] font-semibold [font-variant-numeric:tabular-nums]">
                <span class="mr-1.5 text-sm font-normal text-neutral-400">{{ cuenta.saldo > 0 ? 'Debe' : cuenta.saldo < 0 ? 'A favor' : 'Saldo' }}</span>{{ moneda(abs(cuenta.saldo)) }}
              </p>
            }
          </div>
          @if (cuenta) {
            <div><button type="button" class="btn-primary min-h-11" (click)="pagando = true">Registrar pago</button></div>
          }
          @if (cuenta && !cuenta.cuentaDesde) {
            <p class="rounded-lg border border-primary-500/40 bg-primary-500/10 px-3.5 py-3 text-sm" role="status">
              Falta la fecha de inicio en la app. Sin ella no se anotan mensualidades.<br />
              @if (esAdmin) {
                <a class="font-medium text-primary-400 hover:underline" routerLink="/admin/configuracion">Ponerla en Configuración</a>
              } @else {
                Pídale al administrador que la ponga.
              }
            </p>
          } @else if (cuenta && !cuenta.cargos.length) {
            <p class="text-sm text-neutral-400">Todavía no hay mensualidades anotadas.</p>
          } @else if (cuenta) {
            <ul class="grid">
              @for (c of cuenta.cargos; track c.id) {
                <li class="grid grid-cols-[1fr_auto] gap-x-3 gap-y-0.5 border-t border-neutral-800 py-3">
                  <span class="font-medium">{{ fecha(c.fecha) }}</span>
                  <span class="text-right [font-variant-numeric:tabular-nums]">{{ moneda(c.valor) }}</span>
                  <span class="col-span-2 text-sm text-neutral-400">
                    <span [class.font-semibold]="c.placa" [class.tracking-wide]="c.placa">{{ c.placa || 'Sin placa' }}</span>{{ c.descripcion ? ' · ' + c.descripcion : '' }}
                  </span>
                  <span class="self-center text-sm font-medium" [class]="colorDelEstado(c)">{{ estadoDe(c) }}</span>
                  @if (esAdmin) {
                    <button type="button" class="btn-ghost min-h-11 justify-self-end px-2.5 text-sm text-neutral-400" (click)="anularMensualidad(c)">Anular</button>
                  }
                </li>
              }
            </ul>
          }
          @if (cuenta) {
            <h3 class="mt-1.5 font-semibold text-white">Pagos</h3>
            @if (cuenta.pagos.length) {
              <ul class="grid">
                @for (p of cuenta.pagos; track p.id) {
                  <li class="grid grid-cols-[1fr_auto] gap-x-3 gap-y-0.5 border-t border-neutral-800 py-3">
                    <span class="font-medium">{{ fecha(p.fecha) }}</span>
                    <span class="text-right [font-variant-numeric:tabular-nums]">{{ moneda(p.monto) }}</span>
                    <span class="col-span-2 text-sm text-neutral-400">{{ comoPago(p) }}</span>
                    @if (p.nota) {
                      <span class="col-span-2 text-sm text-neutral-400 [overflow-wrap:anywhere]">{{ p.nota }}</span>
                    }
                    <span class="self-center text-[13px] text-neutral-400 [overflow-wrap:anywhere]">Registró {{ p.registradoPor }} · {{ fechaHora(p.registradoEl) }}</span>
                    @if (esAdmin) {
                      <button type="button" class="btn-ghost min-h-11 justify-self-end px-2.5 text-sm text-neutral-400" (click)="anularPago(p)">Anular</button>
                    }
                  </li>
                }
              </ul>
            } @else {
              <p class="text-sm text-neutral-400">Todavía no hay pagos.</p>
            }
            @if (anulados.length) {
              <h3 class="mt-1.5 font-semibold text-white">Anulado</h3>
              <ul class="grid">
                @for (a of anulados; track a.clave) {
                  <li class="grid grid-cols-[1fr_auto] gap-x-3 gap-y-0.5 border-t border-neutral-800 py-3 opacity-75">
                    <span class="font-medium">{{ a.titulo }}</span>
                    <span class="text-right line-through [font-variant-numeric:tabular-nums]">{{ moneda(a.valor) }}</span>
                    <span class="col-span-2 text-sm text-neutral-400 [overflow-wrap:anywhere]">{{ a.detalle }}</span>
                    <span class="col-span-2 text-sm text-neutral-400 [overflow-wrap:anywhere]">Anuló {{ a.anuladoPor }} · {{ fechaHora(a.anuladoEl) }}</span>
                    <span class="col-span-2 text-sm text-neutral-400 [overflow-wrap:anywhere]">Motivo: {{ a.motivo }}</span>
                  </li>
                }
              </ul>
            }
          }
        </section>

        @if (cuenta) {
          <app-registrar-pago [idCliente]="cliente.id" [alias]="cliente.alias" [saldo]="cuenta.saldo" [esAdmin]="esAdmin"
            [abierta]="pagando" (cerrar)="pagando = false" (registrado)="pagoRegistrado($event)"></app-registrar-pago>
          <app-anular [idCliente]="cliente.id" [que]="queSeAnula" [abierta]="anulando" (cerrar)="anulando = false"
            (anulado)="anuladoListo($event)"></app-anular>
        }

        <div class="mt-7 flex flex-wrap items-center justify-between gap-3">
          <h2 class="text-lg font-semibold text-white">Motos</h2>
          @if (!cliente.fechaBaja && panel?.que !== 'agregar') {
            <button type="button" class="btn-outline min-h-11" (click)="abrirAgregar()">Agregar moto</button>
          }
        </div>

        <div class="mt-3 grid gap-3">
          @if (panel?.que === 'agregar') {
            <form class="card grid gap-4 p-5" (ngSubmit)="agregarMoto()" novalidate aria-label="Agregar moto">
              <app-moto-campos [moto]="moto" idBase="nueva" [errores]="campos"></app-moto-campos>
              <div class="flex flex-wrap justify-end gap-2">
                <button type="button" class="btn-ghost min-h-11" (click)="cerrar()">Cancelar</button>
                <button type="submit" class="btn-primary min-h-11" [disabled]="guardando">Guardar moto</button>
              </div>
            </form>
          }

          @for (m of cliente.motos; track m.id) {
            <article class="card grid gap-3 px-5 py-4">
              <div class="flex flex-wrap items-baseline justify-between gap-2">
                <p class="min-w-0">
                  <span class="text-[17px]" [class]="m.placa ? 'font-semibold tracking-wide text-neutral-100' : 'text-neutral-400'">{{ m.placa || 'Sin placa' }}</span>
                  @if (m.descripcion) {
                    <span class="text-neutral-400"> · {{ m.descripcion }}</span>
                  }
                </p>
                @if (!m.fechaBaja && !cliente.fechaBaja) {
                  <app-plan-chip [moto]="m"></app-plan-chip>
                }
              </div>

              <div class="grid gap-1 text-sm text-neutral-400">
                @if (m.fechaBaja) {
                  <span>De baja desde el {{ fecha(m.fechaBaja) }}.</span>
                }
                @if (historia(m); as texto) {
                  <span>{{ texto }}</span>
                }
                @if (!m.fechaBaja && !cliente.fechaBaja) {
                  @for (cambio of m.cambiosProgramados; track cambio.id) {
                    <span class="text-primary-400">{{ programado(m, cambio) }}</span>
                  }
                }
              </div>

              @if (porDias(m) && propios[m.id]; as pp) {
                <div class="grid gap-1 border-t border-neutral-800 pt-3 text-sm text-neutral-400">
                  <p>
                    <span class="text-xl font-semibold text-white [font-variant-numeric:tabular-nums]">{{ moneda(valorDelDia(pp)) }}</span>
                    por día · {{ origenDelPrecio(pp) }}
                  </p>
                  @if (propioVigente(pp)) {
                    <p>La tarifa estándar es {{ moneda(estandar) }}.</p>
                  }
                  @for (p of pp.programados; track p.id) {
                    <p class="text-primary-400">{{ cambioDePrecio(p) }}</p>
                  }
                  @if (pp.programados.length && esAdmin) {
                    <p class="text-xs">Para poner otro precio, anule antes el cambio programado.</p>
                  }
                </div>
              }

              @if (!m.fechaBaja && !cliente.fechaBaja) {
                @if (panel?.moto === m.id && panel?.que === 'editar') {
                  <form class="grid gap-3.5 border-t border-neutral-800 pt-3.5" (ngSubmit)="guardarMoto(m)" novalidate aria-label="Editar moto">
                    <app-moto-campos [moto]="moto" [idBase]="'editar' + m.id" [errores]="campos" [conPlan]="false"></app-moto-campos>
                    <div class="flex flex-wrap gap-2">
                      <button type="submit" class="btn-primary min-h-11" [disabled]="guardando">Guardar moto</button>
                      <button type="button" class="btn-ghost min-h-11" (click)="cerrar()">Cancelar</button>
                    </div>
                  </form>
                } @else if (panel?.moto === m.id && panel?.que === 'plan') {
                  <form class="grid gap-3.5 border-t border-neutral-800 pt-3.5" (ngSubmit)="guardarPlan(m)" novalidate aria-label="Cambiar plan">
                    <div>
                      <app-tipo-plan titulo="Nuevo plan" [nombre]="'cambio' + m.id" [(valor)]="nuevoPlan.tipo"></app-tipo-plan>
                      @if (campos['tipo']) {
                        <p class="mt-1 text-xs text-danger-500" role="alert">{{ campos['tipo'] }}</p>
                      }
                    </div>
                    <div class="max-w-[280px]">
                      <label class="label" [for]="'desde' + m.id">Desde</label>
                      <input type="date" class="input min-h-11" [id]="'desde' + m.id" name="desde" [min]="hoy" [(ngModel)]="nuevoPlan.desde"
                        [attr.aria-invalid]="!!campos['desde']" [attr.aria-describedby]="'desde-ayuda' + m.id" />
                      <p class="mt-1 text-xs" [id]="'desde-ayuda' + m.id" [class]="campos['desde'] ? 'text-danger-500' : 'text-neutral-400'">
                        {{ campos['desde'] || 'Hoy o una fecha futura. Las mensualidades ya anotadas no cambian.' }}
                      </p>
                    </div>
                    <div class="flex flex-wrap gap-2">
                      <button type="submit" class="btn-primary min-h-11" [disabled]="guardando">Guardar cambio</button>
                      <button type="button" class="btn-ghost min-h-11" (click)="cerrar()">Cancelar</button>
                    </div>
                  </form>
                } @else if (panel?.moto === m.id && panel?.que === 'corregir') {
                  <form class="grid gap-3.5 border-t border-neutral-800 pt-3.5" (ngSubmit)="guardarCorreccion(m)" novalidate aria-label="Corregir plan">
                    <p class="text-sm text-neutral-400">Solo para un plan que se anotó mal. Si el plan cambia de ahora en adelante, use «Cambiar plan».</p>
                    @if (corregibles(m).length > 1) {
                      <div class="max-w-[280px]">
                        <label class="label" [for]="'corregido' + m.id">Plan que se corrige</label>
                        <select class="input min-h-11" [id]="'corregido' + m.id" name="corregido" [ngModel]="correccion.idPlan" (ngModelChange)="elegirPlan(m, $event)">
                          @for (p of corregibles(m); track p.id) {
                            <option [ngValue]="p.id">{{ descripcionDelPlan(p) }}</option>
                          }
                        </select>
                      </div>
                    }
                    <app-tipo-plan titulo="Plan correcto" [nombre]="'correccion' + m.id" [(valor)]="correccion.tipo"></app-tipo-plan>
                    <div class="max-w-[280px]">
                      <label class="label" [for]="'inicio' + m.id">Desde</label>
                      <input type="date" class="input min-h-11" [id]="'inicio' + m.id" name="desde" [min]="primeraEntrada" [(ngModel)]="correccion.desde"
                        [attr.aria-invalid]="!!campos['desde']" [attr.aria-describedby]="'inicio-ayuda' + m.id" />
                      <p class="mt-1 text-xs" [id]="'inicio-ayuda' + m.id" [class]="campos['desde'] ? 'text-danger-500' : 'text-neutral-400'">
                        {{ campos['desde'] || 'El día en que de verdad empezó. Lo anotado antes queda anulado, no se borra.' }}
                      </p>
                    </div>
                    <div class="flex flex-wrap gap-2">
                      <button type="submit" class="btn-primary min-h-11" [disabled]="guardando">Guardar corrección</button>
                      <button type="button" class="btn-ghost min-h-11" (click)="cerrar()">Cancelar</button>
                    </div>
                  </form>
                } @else if (panel?.moto === m.id && esPanelDePrecio()) {
                  <form class="grid gap-3.5 border-t border-neutral-800 pt-3.5" (ngSubmit)="guardarPrecio(m)" novalidate [attr.aria-label]="tituloDelPrecio()">
                    <h3 class="text-[15px] font-semibold text-white">{{ tituloDelPrecio() }}</h3>
                    @if (panel?.que === 'precio-volver') {
                      <p class="text-sm text-neutral-400">La moto paga la tarifa estándar de {{ moneda(estandar) }} por día desde la fecha que elija. Los días ya cargados no cambian.</p>
                    }
                    <div class="grid gap-3.5 sm:grid-cols-[200px_240px]">
                      @if (panel?.que !== 'precio-volver') {
                        <div>
                          <label class="label" [for]="'valor' + m.id">Valor por día</label>
                          <div class="relative">
                            <span class="absolute left-3 top-1/2 -translate-y-1/2 text-neutral-400" aria-hidden="true">$</span>
                            <input type="number" inputmode="numeric" min="1" step="1" class="input min-h-11 pl-7 [font-variant-numeric:tabular-nums]"
                              [id]="'valor' + m.id" name="valor" [(ngModel)]="precio.valor"
                              [attr.aria-invalid]="!!campos['valor']" [attr.aria-describedby]="'valor-ayuda' + m.id" />
                          </div>
                          <p class="mt-1 text-xs" [id]="'valor-ayuda' + m.id" [class]="campos['valor'] ? 'text-danger-500' : 'text-neutral-400'">
                            {{ campos['valor'] || 'En pesos, de $1 a $1.000.000.' }}
                          </p>
                        </div>
                      }
                      @if (panel?.que !== 'precio-corregir') {
                        <div>
                          <label class="label" [for]="'desde-precio' + m.id">Desde</label>
                          <input type="date" class="input min-h-11" [id]="'desde-precio' + m.id" name="desdePrecio" [min]="panel?.que === 'precio-primero' ? primeraEntrada : hoy" [(ngModel)]="precio.desde"
                            [attr.aria-invalid]="!!campos['desde']" [attr.aria-describedby]="'desde-precio-ayuda' + m.id" />
                          <p class="mt-1 text-xs" [id]="'desde-precio-ayuda' + m.id" [class]="campos['desde'] ? 'text-danger-500' : 'text-neutral-400'">
                            {{ campos['desde'] || ayudaDelPrecio() }}
                          </p>
                        </div>
                      }
                    </div>
                    @if (panel?.que === 'precio-corregir') {
                      <p class="text-xs text-neutral-400">Corrige el valor; la fecha no cambia. Lo anotado antes queda anulado, no se borra.</p>
                    }
                    <div class="flex flex-wrap gap-2">
                      <button type="submit" class="btn-primary min-h-11" [disabled]="guardando">{{ botonDelPrecio() }}</button>
                      <button type="button" class="btn-ghost min-h-11" (click)="cerrar()">Cancelar</button>
                    </div>
                  </form>
                } @else if (panel?.moto === m.id && panel?.que === 'baja-moto') {
                  <div class="rounded-lg border border-danger-500/40 bg-danger-500/10 p-3.5 text-sm" role="alertdialog" [attr.aria-labelledby]="'baja' + m.id">
                    <p class="font-semibold" [id]="'baja' + m.id">¿Dar de baja la moto {{ m.placa || 'sin placa' }}{{ !m.placa && m.descripcion ? ' (' + m.descripcion + ')' : '' }}?</p>
                    <p class="mt-1">Después de hoy no se anotan más mensualidades. Su deuda y su historial se conservan. Por ahora no se puede deshacer desde la app.</p>
                    <div class="mt-3 flex flex-wrap gap-2">
                      <button type="button" class="btn-danger min-h-11" [disabled]="guardando" (click)="bajaMoto(m)">Dar de baja</button>
                      <button type="button" class="btn-ghost min-h-11" (click)="cerrar()">Cancelar</button>
                    </div>
                  </div>
                } @else {
                  <div class="-ml-4 flex flex-wrap gap-1">
                    <button type="button" class="btn-ghost min-h-11" (click)="abrirEditar(m)">Editar moto</button>
                    @if (esAdmin) {
                      <button type="button" class="btn-ghost min-h-11" (click)="abrirPlan(m)">Cambiar plan</button>
                      <button type="button" class="btn-ghost min-h-11" (click)="abrirCorreccion(m)">Corregir plan</button>
                      @if (porDias(m) && propios[m.id]; as pp) {
                        @if (pp.programados.length) {
                          <button type="button" class="btn-ghost min-h-11" [disabled]="guardando" (click)="anularPrecio(m, pp.programados[0])">Anular cambio de precio</button>
                          @if (propioVigente(pp)) {
                            <button type="button" class="btn-ghost min-h-11" (click)="abrirPrecio(m, 'precio-corregir', pp)">Corregir precio</button>
                          }
                        } @else if (propioVigente(pp)) {
                          <button type="button" class="btn-ghost min-h-11" (click)="abrirPrecio(m, 'precio', pp)">Cambiar precio propio</button>
                          <button type="button" class="btn-ghost min-h-11" (click)="abrirPrecio(m, 'precio-corregir', pp)">Corregir precio</button>
                          <button type="button" class="btn-ghost min-h-11" (click)="abrirPrecio(m, 'precio-volver', pp)">Volver a la tarifa estándar</button>
                        } @else {
                          <button type="button" class="btn-ghost min-h-11" (click)="abrirPrecio(m, pp.vigente ? 'precio' : 'precio-primero', pp)">Poner precio propio</button>
                        }
                      }
                      <button type="button" class="btn-ghost min-h-11" (click)="abrir({ que: 'baja-moto', moto: m.id })">Dar de baja</button>
                      @if (m.planVigente || m.cambiosProgramados.length > 1) {
                        @for (cambio of m.cambiosProgramados; track cambio.id) {
                          <button type="button" class="btn-ghost min-h-11" [disabled]="guardando" (click)="anular(m, cambio)">
                            Anular cambio{{ m.cambiosProgramados.length > 1 ? ' del ' + fecha(cambio.desde) : '' }}
                          </button>
                        }
                      }
                    }
                  </div>
                }
              }
            </article>
          }
        </div>

        @if (esAdmin && !cliente.fechaBaja) {
          <section class="mt-8 border-t border-neutral-800 pt-5">
            <h2 class="font-semibold text-white">Dar de baja al cliente</h2>
            <p class="mt-1.5 max-w-xl text-sm text-neutral-400">Después de hoy no se anotan más mensualidades de sus motos. La deuda y el historial se conservan. Por ahora no se puede deshacer desde la app.</p>
            @if (panel?.que === 'baja') {
              <div class="mt-3 rounded-lg border border-danger-500/40 bg-danger-500/10 p-3.5 text-sm" role="alertdialog" aria-labelledby="baja-cliente">
                <p class="font-semibold" id="baja-cliente">¿Dar de baja a {{ cliente.alias }}?</p>
                <p class="mt-1">Por ahora no se puede deshacer desde la app.</p>
                <div class="mt-3 flex flex-wrap gap-2">
                  <button type="button" class="btn-danger min-h-11" [disabled]="guardando" (click)="bajaCliente()">Dar de baja</button>
                  <button type="button" class="btn-ghost min-h-11" (click)="cerrar()">Cancelar</button>
                </div>
              </div>
            } @else {
              <button type="button" class="btn-outline mt-3 min-h-11 border-danger-500/50 text-danger-500" (click)="abrir({ que: 'baja' })">
                Dar de baja a {{ cliente.alias }}
              </button>
            }
          </section>
        }
      }
      <app-aviso-breve></app-aviso-breve>
    </div>
  `,
})
export class ClienteDetalleComponent implements OnInit {
  cliente?: Cliente;
  cuenta?: Cuenta;
  cargando = true;
  guardando = false;
  aviso = '';
  exito = '';
  campos: Record<string, string> = {};
  panel: Panel | null = null;
  pagando = false;
  anulando = false;
  queSeAnula: QueSeAnula | null = null;
  anulados: Anulado[] = [];
  @ViewChild(AvisoBreveComponent, { static: true }) private avisoDelPago!: AvisoBreveComponent;

  datos: ClienteDatos = { alias: '', telefono: '', nota: '' };
  moto: MotoForm = motoEnBlanco();
  nuevoPlan: { tipo: TipoPlan; desde: string } = { tipo: 'MENSUAL', desde: '' };
  correccion: { idPlan: number; tipo: TipoPlan; desde: string } = { idPlan: 0, tipo: 'MENSUAL', desde: '' };
  precio: { valor: number | null; desde: string } = { valor: null, desde: '' };
  propios: Record<number, PreciosPropios> = {};
  estandar: number | null = null;

  readonly esAdmin: boolean;
  readonly hoy = hoyEnBogota();
  readonly primeraEntrada = PRIMERA_ENTRADA;
  readonly fecha = fechaCorta;
  readonly fechaHora = fechaYHora;
  readonly moneda = formatCurrency;
  readonly telefono = formatTelefono;

  private readonly id: number;
  private avisoAlEntrar: string | null;

  @ViewChild('mensajes', { static: true }) mensajes!: ElementRef<HTMLElement>;

  constructor(private api: ApiService, auth: AuthService, route: ActivatedRoute, router: Router) {
    this.esAdmin = auth.isAdmin();
    this.id = Number(route.snapshot.paramMap.get('id'));
    // D64(3): el alta llega aquí con su aviso; al recargar la página ya no viene.
    this.avisoAlEntrar = router.getCurrentNavigation()?.extras.state?.['aviso'] ?? null;
  }

  ngOnInit(): void {
    this.cargar();
  }

  // El plan que rige y el anterior; los que todavía no rigen van aparte.
  historia(moto: Moto): string {
    const { planVigente, planesAnteriores } = moto;
    if (!planVigente) return '';
    const anterior = planesAnteriores.at(-1);
    const antes = anterior
      ? ` Antes: ${nombreDelPlan(anterior.tipo).toLowerCase()} desde el ${fechaCorta(anterior.desde)}.`
      : '';
    return `${this.descripcionDelPlan(planVigente)}.${antes}`;
  }

  descripcionDelPlan(plan: Plan): string {
    return `${nombreDelPlan(plan.tipo)} desde el ${fechaCorta(plan.desde)}`;
  }

  abs(valor: number): number {
    return Math.abs(valor);
  }

  // RN-11, RN-17: el atraso se muestra sin recargo; el día de pago mismo no es atraso.
  estadoDe(cargo: CargoDeCuenta): string {
    if (cargo.estado === 'PAGADO') return 'Pagado';
    const dias = cargo.diasDeAtraso === 0 ? 'hoy es el día de pago'
      : cargo.diasDeAtraso === 1 ? '1 día de atraso' : `${cargo.diasDeAtraso} días de atraso`;
    return cargo.estado === 'PARCIAL' ? `Faltan ${formatCurrency(cargo.falta)} · ${dias}` : `Debe · ${dias}`;
  }

  colorDelEstado(cargo: CargoDeCuenta): string {
    return cargo.estado === 'PAGADO' ? 'text-success-500' : cargo.estado === 'PARCIAL' ? 'text-accent-500' : 'text-danger-500';
  }

  comoPago(pago: PagoDeCuenta): string {
    const metodo = pago.metodo === 'EFECTIVO' ? 'Efectivo' : pago.canal ? `Transferencia · ${pago.canal}` : 'Transferencia';
    return `${metodo} · recibió ${pago.recibio}`;
  }

  // A8: la ventana se va y el aviso confirma; la cuenta que responde la API ya trae el pago.
  pagoRegistrado(cuenta: Cuenta): void {
    this.verCuenta(cuenta);
    this.pagando = false;
    this.avisoDelPago.mostrar('Pago registrado');
  }

  anularMensualidad(cargo: CargoDeCuenta): void {
    this.queSeAnula = { tipo: 'mensualidad', id: cargo.id, descripcion: `${fechaCorta(cargo.fecha)} · ${formatCurrency(cargo.valor)} · ${cargo.placa || 'Sin placa'}` };
    this.anulando = true;
  }

  anularPago(pago: PagoDeCuenta): void {
    const metodo = pago.metodo === 'EFECTIVO' ? 'Efectivo' : 'Transferencia';
    this.queSeAnula = { tipo: 'pago', id: pago.id, descripcion: `${fechaCorta(pago.fecha)} · ${formatCurrency(pago.monto)} · ${metodo}` };
    this.anulando = true;
  }

  // A8, como el pago: la cuenta que responde la API ya trae lo anulado en su sección.
  anuladoListo(cuenta: Cuenta): void {
    this.verCuenta(cuenta);
    this.anulando = false;
    this.avisoDelPago.mostrar(this.queSeAnula?.tipo === 'pago' ? 'Pago anulado' : 'Mensualidad anulada');
  }

  // Todos los que se pueden corregir, del más antiguo al programado más lejano (D54(1)).
  corregibles(moto: Moto): Plan[] {
    const vigente = moto.planVigente ? [moto.planVigente] : [];
    return [...moto.planesAnteriores, ...vigente, ...moto.cambiosProgramados];
  }

  // RF-17: el precio propio es de las motos por días.
  porDias(moto: Moto): boolean {
    return !moto.fechaBaja && !this.cliente?.fechaBaja && moto.planVigente?.tipo === 'POR_DIAS';
  }

  // Un precio propio sin valor es «volver a la tarifa estándar»: la moto paga lo mismo que un cliente nuevo.
  propioVigente(precios: PreciosPropios): Precio | null {
    return precios.vigente?.valor != null ? precios.vigente : null;
  }

  valorDelDia(precios: PreciosPropios): number | null {
    return this.propioVigente(precios)?.valor ?? this.estandar;
  }

  origenDelPrecio(precios: PreciosPropios): string {
    const propio = this.propioVigente(precios);
    return propio ? `precio propio desde el ${fechaCorta(propio.desde)}` : 'tarifa estándar';
  }

  cambioDePrecio(cambio: Precio): string {
    return cambio.valor == null
      ? `Desde el ${fechaCorta(cambio.desde)} vuelve a la tarifa estándar.`
      : `Desde el ${fechaCorta(cambio.desde)} pasa a ${formatCurrency(cambio.valor)}.`;
  }

  esPanelDePrecio(): boolean {
    return !!this.panel?.que.startsWith('precio');
  }

  tituloDelPrecio(): string {
    switch (this.panel?.que) {
      case 'precio-primero': return 'Poner precio propio';
      case 'precio-corregir': return 'Corregir el precio propio';
      case 'precio-volver': return 'Volver a la tarifa estándar';
      default: return 'Cambiar el precio propio';
    }
  }

  ayudaDelPrecio(): string {
    return this.panel?.que === 'precio-primero'
      ? 'Puede empezar antes de hoy, no antes del 1 ene 2025.'
      : 'Hoy o una fecha futura. Los días ya cargados no cambian.';
  }

  botonDelPrecio(): string {
    switch (this.panel?.que) {
      case 'precio-corregir': return 'Guardar corrección';
      case 'precio-volver': return 'Volver a la estándar';
      default: return 'Guardar precio';
    }
  }

  programado(moto: Moto, cambio: Plan): string {
    const tipo = nombreDelPlan(cambio.tipo).toLowerCase();
    return moto.planVigente
      ? `Desde el ${fechaCorta(cambio.desde)} pasa a ${tipo}.`
      : `Empieza el ${fechaCorta(cambio.desde)} como ${tipo}.`;
  }

  abrir(panel: Panel): void {
    this.panel = panel;
    this.campos = {};
    this.aviso = '';
    this.exito = '';
  }

  cerrar(): void {
    this.panel = null;
    this.campos = {};
  }

  abrirPrecio(moto: Moto, que: Panel['que'], precios: PreciosPropios): void {
    this.precio = { valor: que === 'precio-corregir' ? this.propioVigente(precios)?.valor ?? null : null, desde: que === 'precio-primero' ? this.hoy : '' };
    this.abrir({ que, moto: moto.id });
  }

  abrirDatos(): void {
    const c = this.cliente!;
    this.datos = { alias: c.alias, telefono: c.telefono ?? '', nota: c.nota ?? '' };
    this.abrir({ que: 'datos' });
  }

  abrirAgregar(): void {
    this.moto = motoEnBlanco();
    this.abrir({ que: 'agregar' });
  }

  abrirEditar(moto: Moto): void {
    this.moto = { ...motoEnBlanco(), placa: moto.placa ?? '', descripcion: moto.descripcion ?? '' };
    this.abrir({ que: 'editar', moto: moto.id });
  }

  abrirPlan(moto: Moto): void {
    this.nuevoPlan = { tipo: moto.planVigente?.tipo === 'MENSUAL' ? 'POR_DIAS' : 'MENSUAL', desde: this.hoy };
    this.abrir({ que: 'plan', moto: moto.id });
  }

  // Se abre sobre el plan que rige o, si aún no empieza, sobre el primero programado.
  abrirCorreccion(moto: Moto): void {
    this.elegirPlan(moto, (moto.planVigente ?? moto.cambiosProgramados[0]).id);
    this.abrir({ que: 'corregir', moto: moto.id });
  }

  elegirPlan(moto: Moto, idPlan: number): void {
    const { tipo, desde } = this.corregibles(moto).find((p) => p.id === idPlan)!;
    this.correccion = { idPlan, tipo, desde };
    this.campos = {};
  }

  guardarDatos(): void {
    this.enviar(this.api.actualizarCliente(this.id, this.datos), 'Datos guardados.');
  }

  agregarMoto(): void {
    this.enviar(this.api.agregarMoto(this.id, aMotoNueva(this.moto)), 'Moto agregada.');
  }

  guardarMoto(moto: Moto): void {
    this.enviar(this.api.actualizarMoto(moto.id, { placa: this.moto.placa, descripcion: this.moto.descripcion }), 'Moto guardada.');
  }

  guardarPlan(moto: Moto): void {
    this.enviar(this.api.cambiarPlan(moto.id, { tipo: this.nuevoPlan.tipo, desde: this.nuevoPlan.desde || null }), 'Cambio guardado.');
  }

  guardarCorreccion(moto: Moto): void {
    const { idPlan, tipo, desde } = this.correccion;
    this.enviar(this.api.corregirPlan(moto.id, idPlan, { tipo, desde: desde || null }), 'Plan corregido.');
  }

  guardarPrecio(moto: Moto): void {
    const precios = this.propios[moto.id];
    const desde = this.precio.desde || null;
    switch (this.panel?.que) {
      case 'precio-corregir':
        this.enviar(this.api.corregirPrecioPropio(moto.id, this.propioVigente(precios)!.id, this.precio.valor), 'Precio corregido.');
        break;
      case 'precio-volver':
        this.enviar(this.api.ponerPrecioPropio(moto.id, { valor: null, desde }), 'Desde esa fecha la moto paga la tarifa estándar.');
        break;
      default:
        this.enviar(this.api.ponerPrecioPropio(moto.id, { valor: this.precio.valor, desde }), 'Precio guardado.');
    }
  }

  anularPrecio(moto: Moto, cambio: Precio): void {
    this.enviar(this.api.anularPrecioPropio(moto.id, cambio.id), 'Cambio de precio anulado.');
  }

  anular(moto: Moto, cambio: Plan): void {
    this.enviar(this.api.anularCambioDePlan(moto.id, cambio.id), 'Cambio anulado.');
  }

  bajaMoto(moto: Moto): void {
    this.enviar(this.api.darDeBajaMoto(moto.id), 'La moto quedó de baja.');
  }

  bajaCliente(): void {
    this.enviar(this.api.darDeBajaCliente(this.id), 'El cliente quedó de baja.');
  }

  private cargar(): void {
    this.api.getCliente(this.id).subscribe({
      next: (cliente) => {
        this.cliente = cliente;
        this.cargando = false;
        this.guardando = false;
        this.cargarPrecios(cliente);
        this.cargarCuenta();
      },
      error: (err: HttpErrorResponse) => {
        this.aviso = mensajeDe(err, 'No se pudo cargar el cliente.');
        this.cargando = false;
        this.guardando = false;
      },
    });
  }

  // Mensualidades y pagos anulados en una sola lista, lo último que se anuló primero.
  private verCuenta(cuenta: Cuenta): void {
    this.cuenta = cuenta;
    this.anulados = [
      ...cuenta.cargosAnulados.map((c: CargoAnulado) => ({
        clave: `c${c.id}`, titulo: `Mensualidad · ${fechaCorta(c.fecha)}`, valor: c.valor,
        detalle: (c.placa || 'Sin placa') + (c.descripcion ? ` · ${c.descripcion}` : ''),
        anuladoPor: c.anuladoPor, anuladoEl: c.anuladoEl, motivo: c.motivo,
      })),
      ...cuenta.pagosAnulados.map((p: PagoAnulado) => ({
        clave: `p${p.id}`, titulo: `Pago · ${fechaCorta(p.fecha)}`, valor: p.monto, detalle: this.comoPago(p),
        anuladoPor: p.anuladoPor, anuladoEl: p.anuladoEl, motivo: p.motivo,
      })),
    ].sort((a, b) => b.anuladoEl.localeCompare(a.anuladoEl));
  }

  // Leer la cuenta genera los cargos que se omitieron hasta hoy (RF-05); el saldo lo calcula la API (RN-06).
  private cargarCuenta(): void {
    this.api.getCuenta(this.id).subscribe({
      next: (cuenta) => {
        this.verCuenta(cuenta);
        if (this.avisoAlEntrar) this.avisoDelPago.mostrar(this.avisoAlEntrar);
        this.avisoAlEntrar = null;
      },
      error: (err: HttpErrorResponse) => (this.aviso = mensajeDe(err, 'No se pudo cargar la cuenta.')),
    });
  }

  // El precio propio y la tarifa estándar con la que se compara los calcula la API; si no llegan, la moto se muestra
  // sin precio en vez de uno inventado.
  private cargarPrecios(cliente: Cliente): void {
    this.api.getPrecios().subscribe({
      next: (conceptos) => (this.estandar = conceptos.find((c) => c.concepto === 'DIA_CLIENTE')?.vigente?.valor ?? null),
      error: () => (this.estandar = null),
    });
    for (const moto of cliente.motos.filter((m) => this.porDias(m))) {
      this.api.getPreciosPropios(moto.id).subscribe({
        next: (precios) => (this.propios = { ...this.propios, [moto.id]: precios }),
        error: (err: HttpErrorResponse) => (this.aviso = mensajeDe(err, 'No se pudo cargar el precio de una moto.')),
      });
    }
  }

  // Después de cada cambio se vuelve a leer el cliente: el plan vigente y los programados los calcula la API.
  private enviar(peticion: Observable<unknown>, mensaje: string): void {
    this.guardando = true;
    this.campos = {};
    this.aviso = '';
    this.exito = '';
    peticion.subscribe({
      next: () => {
        this.panel = null;
        this.exito = mensaje;
        this.cargar();
        this.traerALaVista(this.mensajes.nativeElement);
      },
      error: (err: HttpErrorResponse) => {
        this.campos = camposDe(err);
        this.guardando = false;
        if (!Object.keys(this.campos).length) {
          this.aviso = mensajeDe(err, 'No se pudo guardar.');
          this.traerALaVista(this.mensajes.nativeElement);
        }
      },
    });
  }

  private traerALaVista(elemento: HTMLElement): void {
    setTimeout(() => elemento.scrollIntoView({ block: 'nearest' }));
  }
}
