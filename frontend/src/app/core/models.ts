import type { Role } from './enums';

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
  planesAnteriores: Plan[];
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

export type Concepto = 'MENSUALIDAD' | 'DIA_CLIENTE' | 'VISITA_NOCHE' | 'VISITA_DIA' | 'VISITA_24H';

export interface Precio {
  id: number;
  valor: number | null;
  desde: string;
}

// La historia de un concepto: el precio de hoy (vacío si aún no tiene), los programados y los anteriores.
export interface PreciosDeConcepto {
  concepto: Concepto;
  vigente: Precio | null;
  programados: Precio[];
  anteriores: Precio[];
}

// La historia del precio propio de una moto: un `vigente` sin valor es «vuelve a la tarifa estándar».
export interface PreciosPropios {
  vigente: Precio | null;
  programados: Precio[];
  anteriores: Precio[];
}

export interface PrecioPropioNuevo {
  valor: number | null;
  desde: string | null;
}

export interface PrecioNuevo {
  concepto: Concepto;
  valor: number | null;
  desde: string | null;
}

export interface TarifaPublica {
  concepto: Concepto;
  valor: number;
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

// RF-05, RN-06: la cuenta de un cliente. Sin «Usar la app desde el» (D58(16)) no hay cargos y la tarjeta avisa.
export interface Cuenta {
  cuentaDesde: string | null;
  saldo: number;
  cargos: CargoDeCuenta[];
}

export interface CargoDeCuenta {
  id: number;
  fecha: string;
  valor: number;
  idMoto: number;
  placa: string | null;
  descripcion: string | null;
}

export interface CuentaDesde {
  cuentaDesde: string | null;
}

// Quién recibe el dinero (RF-27) y los canales de la transferencia (RF-28): las dos listas que ofrece el pago.
export type ListaDelPago = 'receptores' | 'canales';

export interface OpcionDelPago {
  id: number;
  nombre: string;
  activo: boolean;
}

// RF-37: lo que entrega GET /api/public/negocio; el WhatsApp es también el Nequi (D50(2)).
export interface Negocio {
  nombre: string;
  whatsapp: string | null;
  direccion: string | null;
}
