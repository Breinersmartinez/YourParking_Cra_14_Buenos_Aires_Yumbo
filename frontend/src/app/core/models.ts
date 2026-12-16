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

export type TipoPlan = 'MENSUAL' | 'POR_DIAS';

export interface Plan {
  id: number;
  tipo: TipoPlan;
  desde: string;
}

export interface Moto {
  id: number;
  placa: string | null;
  descripcion: string | null;
  fechaBaja: string | null;
  planVigente: Plan | null;
  planAnterior: Plan | null;
  cambiosProgramados: Plan[];
}

export interface Cliente {
  id: number;
  alias: string;
  telefono: string | null;
  nota: string | null;
  fechaBaja: string | null;
  motos: Moto[];
}

export interface ClienteDatos {
  alias: string;
  telefono: string;
  nota: string;
}

export interface MotoDatos {
  placa: string;
  descripcion: string;
}

export interface PlanDatos {
  tipo: TipoPlan;
  desde: string | null;
}

export interface MotoNueva extends MotoDatos {
  plan: PlanDatos;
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
