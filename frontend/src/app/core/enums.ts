export const ENUMS = {
  Role: ['ADMIN', 'OPERATOR', 'SUPERVISOR', 'VIGILANTE', 'USER'],
  IdentificationType: ['TI', 'CC', 'NUIP', 'CE', 'P'],
  SubscriptionState: ['ACTIVO', 'VENCIDO', 'CANCELADO'],
  VehicleType: ['AUTO', 'MOTO', 'CAMIONETA', 'CAMION', 'BUS', 'BICICLETA'],
} as const;

export type Role = (typeof ENUMS.Role)[number];
export type VehicleType = (typeof ENUMS.VehicleType)[number];
