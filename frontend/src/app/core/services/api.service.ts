import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import type {
  AuthResponse, Cliente, ClienteDatos, Cuaderno, Cuenta, CuentaDesde, ListaDelPago, Moto, MotoDatos, MotoNueva, Negocio, OpcionDelPago, PagoNuevo, PlanDatos, PrecioNuevo, PrecioPropioNuevo, PreciosDeConcepto, PreciosPropios, Recaudado, RegisterRequest, TarifaPublica, UmbralDeAtraso, User,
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
  crearCliente(data: ClienteDatos & { motos: MotoNueva[]; pagoInicial: PagoNuevo | null }): Observable<Cliente> { return this.http.post<Cliente>(`${BASE_URL}/api/clientes`, data); }
  actualizarCliente(id: number, data: ClienteDatos): Observable<Cliente> { return this.http.put<Cliente>(`${BASE_URL}/api/clientes/${id}`, data); }
  darDeBajaCliente(id: number): Observable<Cliente> { return this.http.post<Cliente>(`${BASE_URL}/api/clientes/${id}/baja`, {}); }
  agregarMoto(idCliente: number, data: MotoNueva): Observable<Moto> { return this.http.post<Moto>(`${BASE_URL}/api/clientes/${idCliente}/motos`, data); }
  actualizarMoto(id: number, data: MotoDatos): Observable<Moto> { return this.http.put<Moto>(`${BASE_URL}/api/motos/${id}`, data); }
  cambiarPlan(idMoto: number, data: PlanDatos): Observable<Moto> { return this.http.post<Moto>(`${BASE_URL}/api/motos/${idMoto}/planes`, data); }
  anularCambioDePlan(idMoto: number, idPlan: number): Observable<Moto> { return this.http.post<Moto>(`${BASE_URL}/api/motos/${idMoto}/planes/${idPlan}/anulacion`, {}); }
  corregirPlan(idMoto: number, idPlan: number, data: PlanDatos): Observable<Moto> { return this.http.post<Moto>(`${BASE_URL}/api/motos/${idMoto}/planes/${idPlan}/correccion`, data); }
  darDeBajaMoto(id: number): Observable<Moto> { return this.http.post<Moto>(`${BASE_URL}/api/motos/${id}/baja`, {}); }

  getCuenta(idCliente: number): Observable<Cuenta> { return this.http.get<Cuenta>(`${BASE_URL}/api/clientes/${idCliente}/cuenta`); }
  registrarPago(idCliente: number, pago: PagoNuevo): Observable<Cuenta> { return this.http.post<Cuenta>(`${BASE_URL}/api/clientes/${idCliente}/pagos`, pago); }
  anularMensualidad(idCliente: number, idCargo: number, motivo: string): Observable<Cuenta> {
    return this.http.post<Cuenta>(`${BASE_URL}/api/clientes/${idCliente}/cargos/${idCargo}/anulacion`, { motivo });
  }
  getCuaderno(): Observable<Cuaderno> { return this.http.get<Cuaderno>(`${BASE_URL}/api/cuaderno`); }
  getRecaudado(): Observable<Recaudado> { return this.http.get<Recaudado>(`${BASE_URL}/api/pagos/recaudado`); }
  anularPago(idCliente: number, idPago: number, motivo: string): Observable<Cuenta> {
    return this.http.post<Cuenta>(`${BASE_URL}/api/clientes/${idCliente}/pagos/${idPago}/anulacion`, { motivo });
  }

  // ---- Precio propio de una moto (RF-17) ----
  getPreciosPropios(idMoto: number): Observable<PreciosPropios> { return this.http.get<PreciosPropios>(`${BASE_URL}/api/motos/${idMoto}/precios`); }
  ponerPrecioPropio(idMoto: number, data: PrecioPropioNuevo): Observable<PreciosPropios> { return this.http.post<PreciosPropios>(`${BASE_URL}/api/motos/${idMoto}/precios`, data); }
  anularPrecioPropio(idMoto: number, idPrecio: number): Observable<PreciosPropios> { return this.http.post<PreciosPropios>(`${BASE_URL}/api/motos/${idMoto}/precios/${idPrecio}/anulacion`, {}); }
  corregirPrecioPropio(idMoto: number, idPrecio: number, valor: number | null): Observable<PreciosPropios> { return this.http.post<PreciosPropios>(`${BASE_URL}/api/motos/${idMoto}/precios/${idPrecio}/correccion`, { valor }); }

  // ---- Precios de los conceptos (RF-16) y tarifas de la página pública (RF-35) ----
  getPrecios(): Observable<PreciosDeConcepto[]> { return this.http.get<PreciosDeConcepto[]>(`${BASE_URL}/api/precios`); }
  ponerPrecio(data: PrecioNuevo): Observable<PreciosDeConcepto> { return this.http.post<PreciosDeConcepto>(`${BASE_URL}/api/precios`, data); }
  anularPrecio(id: number): Observable<PreciosDeConcepto> { return this.http.post<PreciosDeConcepto>(`${BASE_URL}/api/precios/${id}/anulacion`, {}); }
  corregirPrecio(id: number, valor: number | null): Observable<PreciosDeConcepto> { return this.http.post<PreciosDeConcepto>(`${BASE_URL}/api/precios/${id}/correccion`, { valor }); }
  getTarifasPublicas(): Observable<TarifaPublica[]> { return this.http.get<TarifaPublica[]>(`${BASE_URL}/api/public/tarifas`); }

  // ---- Configuración del negocio ----
  getNegocio(): Observable<Negocio> { return this.http.get<Negocio>(`${BASE_URL}/api/public/negocio`); }
  updateNegocio(data: Negocio): Observable<Negocio> { return this.http.put<Negocio>(`${BASE_URL}/api/negocio`, data); }
  getCuentaDesde(): Observable<CuentaDesde> { return this.http.get<CuentaDesde>(`${BASE_URL}/api/negocio/cuenta-desde`); }
  ponerCuentaDesde(cuentaDesde: string): Observable<CuentaDesde> { return this.http.put<CuentaDesde>(`${BASE_URL}/api/negocio/cuenta-desde`, { cuentaDesde }); }
  getUmbralDeAtraso(): Observable<UmbralDeAtraso> { return this.http.get<UmbralDeAtraso>(`${BASE_URL}/api/negocio/umbral-atraso`); }
  ponerUmbralDeAtraso(umbral: number | null): Observable<UmbralDeAtraso> { return this.http.put<UmbralDeAtraso>(`${BASE_URL}/api/negocio/umbral-atraso`, { umbral }); }

  getOpciones(lista: ListaDelPago): Observable<OpcionDelPago[]> { return this.http.get<OpcionDelPago[]>(`${BASE_URL}/api/${lista}`); }
  agregarOpcion(lista: ListaDelPago, nombre: string): Observable<OpcionDelPago> { return this.http.post<OpcionDelPago>(`${BASE_URL}/api/${lista}`, { nombre }); }
  renombrarOpcion(lista: ListaDelPago, id: number, nombre: string): Observable<OpcionDelPago> { return this.http.put<OpcionDelPago>(`${BASE_URL}/api/${lista}/${id}`, { nombre }); }
  activarOpcion(lista: ListaDelPago, id: number, activa: boolean): Observable<OpcionDelPago> {
    return this.http.post<OpcionDelPago>(`${BASE_URL}/api/${lista}/${id}/${activa ? 'activacion' : 'desactivacion'}`, {});
  }
}
