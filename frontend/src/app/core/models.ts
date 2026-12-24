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

// RF-05, RN-06: la cuenta de un cliente. Sin «Usar la app desde el» (D58(16)) no hay cargos y la tarjeta avisa. Un
// saldo negativo es lo que queda a favor (RN-07). Lo anulado viene aparte y no suma (RN-10).
export interface Cuenta {
  cuentaDesde: string | null;
  saldo: number;
  cargos: CargoDeCuenta[];
  pagos: PagoDeCuenta[];
  cargosAnulados: CargoAnulado[];
  pagosAnulados: PagoAnulado[];
}

// RN-11: lo calcula la API; PARCIAL y DEBE traen lo que falta y los días de atraso.
export type EstadoDelMes = 'PAGADO' | 'PARCIAL' | 'DEBE';

export interface CargoDeCuenta {
  id: number;
  fecha: string;
  valor: number;
  idMoto: number;
  placa: string | null;
  descripcion: string | null;
  estado: EstadoDelMes;
  falta: number;
  diasDeAtraso: number;
}

export type MetodoDePago = 'EFECTIVO' | 'TRANSFERENCIA';

// El canal es nulo en efectivo o si no se eligió (RF-28). Quien registró es el usuario de la app, no quien recibió
// (RF-25); la fecha y hora llegan en hora de Bogotá, como «2026-12-22T15:40:00».
export interface PagoDeCuenta {
  id: number;
  fecha: string;
  monto: number;
  metodo: MetodoDePago;
  canal: string | null;
  recibio: string;
  nota: string | null;
  registradoPor: string;
  registradoEl: string;
}

// Quién anuló, cuándo (hora de Bogotá) y por qué (RN-10, D61(2)).
export interface Anulacion {
  anuladoPor: string;
  anuladoEl: string;
  motivo: string;
}

export type CargoAnulado = Omit<CargoDeCuenta, 'estado' | 'falta' | 'diasDeAtraso'> & Anulacion;

export type PagoAnulado = PagoDeCuenta & Anulacion;

export interface PagoNuevo {
  monto: number | null;
  fecha: string;
  metodo: MetodoDePago;
  idCanal: number | null;
  idReceptor: number | null;
  nota: string;
}

export interface CuentaDesde {
  cuentaDesde: string | null;
}

// RF-09, D62: el cuaderno que arma la API, con una celda por mes en el orden de «meses» («2026-11»). Una celda sin
// estado es un mes sin mensualidad; «vence» es el día de pago de ese mes que aún no llega (D63(8), D63(9)). Saldo
// negativo es a favor (RN-07); atraso nulo, sin deuda (RF-38).
export type Atraso = 'POR_COBRAR' | 'ATRASADO';

export interface CeldaDelCuaderno {
  estado: EstadoDelMes | 'ADELANTADO' | null;
  falta: number;
  diasDeAtraso: number;
  atraso: Atraso | null;
  vence: string | null;
}

export interface FilaDelCuaderno {
  idCliente: number;
  alias: string;
  fechaBaja: string | null;
  diasDePago: number[];
  saldo: number;
  diasDeAtraso: number;
  atraso: Atraso | null;
  celdas: CeldaDelCuaderno[];
}

export interface Cuaderno {
  cuentaDesde: string | null;
  umbral: number;
  meses: string[];
  filas: FilaDelCuaderno[];
}

// RF-38, D62(5): los días entre «Por cobrar» y «Atrasado», de 1 a 30.
export interface UmbralDeAtraso {
  umbral: number;
}

// Lo recibido en el mes por quien recibió el dinero (RF-27, CD-23).
export interface Recaudado {
  mes: string;
  total: number;
  porPersona: { idReceptor: number; nombre: string; total: number }[];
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
