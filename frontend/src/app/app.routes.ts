import { Routes } from '@angular/router';
import { LandingComponent } from './landing/landing.component';
import { LoginComponent } from './auth/login/login.component';
import { AdminLayoutComponent } from './layouts/admin-layout.component';
import { authGuard } from './core/guards/auth.guard';
import { VehiclesComponent } from './pages/vehicles/vehicles.component';
import { UsersComponent } from './pages/users/users.component';
import { RatesComponent } from './pages/rates/rates.component';
import { ConfiguracionComponent } from './pages/configuracion/configuracion.component';

export const routes: Routes = [
  { path: '', component: LandingComponent },
  { path: 'login', component: LoginComponent },
  {
    path: 'admin',
    component: AdminLayoutComponent,
    canActivate: [authGuard],
    children: [
      // D44(6): hasta el cuaderno digital de I4, /admin abre la página de clientes.
      { path: '', redirectTo: 'clientes', pathMatch: 'full' },
      { path: 'vehiculos', component: VehiclesComponent },
      { path: 'clientes', component: UsersComponent },
      { path: 'tarifas', component: RatesComponent },
      { path: 'configuracion', component: ConfiguracionComponent },
    ],
  },
  { path: '**', redirectTo: '' },
];
