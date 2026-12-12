import type { Role, VehicleType } from './enums';

export type { Role };

export interface User {
  idCard: number;
  identificationType: string;
  firstName: string;
  lastName: string;
  email: string;
  password?: string;
  phoneNumber: string;
  direction: string;
  role: Role;
  active: boolean;
  registrationDate?: string;
}

export interface Vehicle {
  plate: string;
  typeVehicle: VehicleType;
  brandVehicle: string;
  colorVehicle: string;
  propertyCard?: string;
  entryDate?: string | null;
  departureDate?: string | null;
  ownerIdCard?: number | null;
}

export interface Rate {
  idTarifa: number;
  tipoVehiculo: VehicleType;
  precioHora: number;
  precioFraccion: number;
  precioDia: number;
  precioMes: number;
  precioAnio: number;
  fechaVigenciaInicio?: string;
  fechaVigenciaFin?: string;
}

export interface Subscription {
  idAbono: number;
  plate: string;
  tipoAbono: string;
  fechaInicio: string;
  fechaFin: string;
  monto: number;
  estado: string;
}

export interface RegisterRequest {
  idCard: number;
  identificationType: string;
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  phoneNumber: string;
  direction: string;
  role: Role;
}

export interface AuthResponse {
  token: string;
  email: string;
  firstName: string;
  lastName: string;
  role: Role;
}

// RF-37: lo que entrega GET /api/public/negocio; el WhatsApp es también el Nequi (D50(2)).
export interface Negocio {
  nombre: string;
  whatsapp: string | null;
  direccion: string | null;
}
