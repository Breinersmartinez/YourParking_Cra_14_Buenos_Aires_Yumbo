import { Routes } from '@angular/router';
import { LandingComponent } from './landing/landing.component';
import { LoginComponent } from './auth/login/login.component';
import { AdminLayoutComponent } from './layouts/admin-layout.component';
import { adminGuard, authGuard } from './core/guards/auth.guard';
import { ClienteDetalleComponent } from './pages/clientes/cliente-detalle.component';
import { ClientesComponent } from './pages/clientes/clientes.component';
import { UsersComponent } from './pages/users/users.component';
import { TarifasComponent } from './pages/tarifas/tarifas.component';
import { ConfiguracionComponent } from './pages/configuracion/configuracion.component';

export const routes: Routes = [
  { path: '', component: LandingComponent },
  { path: 'login', component: LoginComponent },
  {
    path: 'admin',
    component: AdminLayoutComponent,
    canActivate: [authGuard],
    children: [
      // D58(7): /admin abre el cuaderno digital, como el cuaderno de papel que reemplaza. Llega en su propio archivo
      // para que el paquete inicial no pase de los 500 kB del presupuesto.
      { path: '', redirectTo: 'cuaderno', pathMatch: 'full' },
      { path: 'cuaderno', loadComponent: () => import('./pages/cuaderno/cuaderno.component').then((m) => m.CuadernoComponent) },
      { path: 'clientes', component: ClientesComponent },
      // Por el mismo presupuesto, «Nuevo cliente» también llega aparte desde que trae el primer pago (BSM-34).
      {
        path: 'clientes/nuevo',
        loadComponent: () => import('./pages/clientes/cliente-nuevo.component').then((m) => m.ClienteNuevoComponent),
      },
      { path: 'clientes/:id', component: ClienteDetalleComponent },
      { path: 'usuarios', component: UsersComponent },
      { path: 'tarifas', component: TarifasComponent },
      { path: 'configuracion', component: ConfiguracionComponent, canActivate: [adminGuard] },
    ],
  },
  { path: '**', redirectTo: '' },
];
