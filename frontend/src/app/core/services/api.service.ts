import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import type {
  AuthResponse, Cliente, ClienteDatos, Moto, MotoDatos, MotoNueva, Negocio, PlanDatos, Rate, RegisterRequest, User,
} from '../models';
import { environment } from '../../../environments/environment';

const BASE_URL: string = environment.apiUrl;

@Injectable({ providedIn: 'root' })
export class ApiService {
  constructor(private http: HttpClient) {}

  // ---- Auth ----
  login(email: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${BASE_URL}/api/auth/login`, { email, password });
  }
  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${BASE_URL}/api/auth/register`, data);
  }

  // ---- Users ----
  getUsers(): Observable<User[]> { return this.http.get<User[]>(`${BASE_URL}/api/users`); }
  getUserMe(): Observable<User> { return this.http.get<User>(`${BASE_URL}/api/users/me`); }
  getUserById(idCard: number): Observable<User> { return this.http.get<User>(`${BASE_URL}/api/users/${idCard}`); }
  getUsersActive(): Observable<User[]> { return this.http.get<User[]>(`${BASE_URL}/api/users/active`); }
  getUsersByRole(role: string): Observable<User[]> { return this.http.get<User[]>(`${BASE_URL}/api/users/role/${role}`); }
  updateUser(idCard: number, data: Partial<User>): Observable<User> { return this.http.put<User>(`${BASE_URL}/api/users/${idCard}`, data); }
  activateUser(idCard: number): Observable<unknown> { return this.http.patch(`${BASE_URL}/api/users/${idCard}/activate`, {}); }
  deactivateUser(idCard: number): Observable<unknown> { return this.http.patch(`${BASE_URL}/api/users/${idCard}/deactivate`, {}); }

  // ---- Clientes, motos y planes ----
  getClientes(): Observable<Cliente[]> { return this.http.get<Cliente[]>(`${BASE_URL}/api/clientes`); }
  getCliente(id: number): Observable<Cliente> { return this.http.get<Cliente>(`${BASE_URL}/api/clientes/${id}`); }
  crearCliente(data: ClienteDatos & { motos: MotoNueva[] }): Observable<Cliente> { return this.http.post<Cliente>(`${BASE_URL}/api/clientes`, data); }
  actualizarCliente(id: number, data: ClienteDatos): Observable<Cliente> { return this.http.put<Cliente>(`${BASE_URL}/api/clientes/${id}`, data); }
  darDeBajaCliente(id: number): Observable<Cliente> { return this.http.post<Cliente>(`${BASE_URL}/api/clientes/${id}/baja`, {}); }
  agregarMoto(idCliente: number, data: MotoNueva): Observable<Moto> { return this.http.post<Moto>(`${BASE_URL}/api/clientes/${idCliente}/motos`, data); }
  actualizarMoto(id: number, data: MotoDatos): Observable<Moto> { return this.http.put<Moto>(`${BASE_URL}/api/motos/${id}`, data); }
  cambiarPlan(idMoto: number, data: PlanDatos): Observable<Moto> { return this.http.post<Moto>(`${BASE_URL}/api/motos/${idMoto}/planes`, data); }
  anularCambioDePlan(idMoto: number, idPlan: number): Observable<Moto> { return this.http.post<Moto>(`${BASE_URL}/api/motos/${idMoto}/planes/${idPlan}/anulacion`, {}); }
  corregirPlan(idMoto: number, idPlan: number, data: PlanDatos): Observable<Moto> { return this.http.post<Moto>(`${BASE_URL}/api/motos/${idMoto}/planes/${idPlan}/correccion`, data); }
  darDeBajaMoto(id: number): Observable<Moto> { return this.http.post<Moto>(`${BASE_URL}/api/motos/${id}/baja`, {}); }

  // ---- Rates ----
  getRates(): Observable<Rate[]> { return this.http.get<Rate[]>(`${BASE_URL}/api/rates`); }
  getRateById(id: number): Observable<Rate> { return this.http.get<Rate>(`${BASE_URL}/api/rates/${id}`); }
  calculateRate(tipoVehiculo: string, entry: string, exit: string): Observable<number> {
    return this.http.get<number>(`${BASE_URL}/api/rates/calculate?tipoVehiculo=${encodeURIComponent(tipoVehiculo)}&entry=${encodeURIComponent(entry)}&exit=${encodeURIComponent(exit)}`);
  }
  createRate(data: Rate): Observable<Rate> { return this.http.post<Rate>(`${BASE_URL}/api/rates`, data); }
  updateRate(id: number, data: Rate): Observable<Rate> { return this.http.put<Rate>(`${BASE_URL}/api/rates/${id}`, data); }

  // ---- Configuración del negocio ----
  getNegocio(): Observable<Negocio> { return this.http.get<Negocio>(`${BASE_URL}/api/public/negocio`); }
  updateNegocio(data: Negocio): Observable<Negocio> { return this.http.put<Negocio>(`${BASE_URL}/api/negocio`, data); }
}
