export const ENUMS = {
  Role: ['ADMIN', 'OPERATOR'],
  IdentificationType: ['TI', 'CC', 'NUIP', 'CE', 'P'],
} as const;

export type Role = (typeof ENUMS.Role)[number];
