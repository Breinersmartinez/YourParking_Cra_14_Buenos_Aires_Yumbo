import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import type { Rate, Subscription, User, Vehicle, AuthResponse } from '../models';
import { environment } from '../../../environments/environment';

const BASE_URL: string = environment.apiUrl;

@Injectable({ providedIn: 'root' })
export class ApiService {
  constructor(private http: HttpClient) {}

  // ---- Auth ----
  login(email: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${BASE_URL}/api/auth/login`, { email, password });
  }

  // ---- Users ----
  getUsers(): Observable<User[]> { return this.http.get<User[]>(`${BASE_URL}/api/users`); }
  getUserMe(): Observable<User> { return this.http.get<User>(`${BASE_URL}/api/users/me`); }
  getUserById(idCard: number): Observable<User> { return this.http.get<User>(`${BASE_URL}/api/users/${idCard}`); }
  getUsersActive(): Observable<User[]> { return this.http.get<User[]>(`${BASE_URL}/api/users/active`); }
  getUsersByRole(role: string): Observable<User[]> { return this.http.get<User[]>(`${BASE_URL}/api/users/role/${role}`); }
  updateUser(idCard: number, data: Partial<User>): Observable<User> { return this.http.put<User>(`${BASE_URL}/api/users/${idCard}`, data); }
  removeUser(idCard: number): Observable<unknown> { return this.http.delete(`${BASE_URL}/api/users/${idCard}`); }
  activateUser(idCard: number): Observable<unknown> { return this.http.patch(`${BASE_URL}/api/users/${idCard}/activate`, {}); }
  deactivateUser(idCard: number): Observable<unknown> { return this.http.patch(`${BASE_URL}/api/users/${idCard}/deactivate`, {}); }

  // ---- Vehicles ----
  getVehicles(): Observable<Vehicle[]> { return this.http.get<Vehicle[]>(`${BASE_URL}/api/vehicles`); }
  getVehicleByPlate(plate: string): Observable<Vehicle> { return this.http.get<Vehicle>(`${BASE_URL}/api/vehicles/${plate}`); }
  createVehicle(data: Vehicle): Observable<Vehicle> { return this.http.post<Vehicle>(`${BASE_URL}/api/vehicles`, data); }
  updateVehicle(plate: string, data: Partial<Vehicle>): Observable<Vehicle> { return this.http.put<Vehicle>(`${BASE_URL}/api/vehicles/${plate}`, data); }
  removeVehicle(plate: string): Observable<unknown> { return this.http.delete(`${BASE_URL}/api/vehicles/${plate}`); }

  // ---- Rates ----
  getRates(): Observable<Rate[]> { return this.http.get<Rate[]>(`${BASE_URL}/api/rates`); }
  getRateById(id: number): Observable<Rate> { return this.http.get<Rate>(`${BASE_URL}/api/rates/${id}`); }
  calculateRate(tipoVehiculo: string, entry: string, exit: string): Observable<number> {
    return this.http.get<number>(`${BASE_URL}/api/rates/calculate?tipoVehiculo=${encodeURIComponent(tipoVehiculo)}&entry=${encodeURIComponent(entry)}&exit=${encodeURIComponent(exit)}`);
  }
  createRate(data: Rate): Observable<Rate> { return this.http.post<Rate>(`${BASE_URL}/api/rates`, data); }
  updateRate(id: number, data: Rate): Observable<Rate> { return this.http.put<Rate>(`${BASE_URL}/api/rates/${id}`, data); }
  removeRate(id: number): Observable<unknown> { return this.http.delete(`${BASE_URL}/api/rates/${id}`); }

  // ---- Subscriptions ----
  getSubscriptions(): Observable<Subscription[]> { return this.http.get<Subscription[]>(`${BASE_URL}/api/subscriptions`); }
  getSubscriptionById(id: number): Observable<Subscription> { return this.http.get<Subscription>(`${BASE_URL}/api/subscriptions/${id}`); }
  removeSubscription(id: number): Observable<unknown> { return this.http.delete(`${BASE_URL}/api/subscriptions/${id}`); }
}
