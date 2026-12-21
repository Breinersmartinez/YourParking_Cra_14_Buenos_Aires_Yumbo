import type { Concepto } from '../core/models';

// RF-16: los cinco conceptos con precio. Solo los nombres y las unidades; ninguna cifra sale del frontend (RF-35). El
// panel usa `nombre` y `unidad`; la página pública, `publico` y, si lo trae, `unidadPublica`.
export const CONCEPTOS: Record<Concepto, { nombre: string; unidad: string; publico: string; unidadPublica?: string }> = {
  MENSUALIDAD: { nombre: 'Mensualidad', unidad: 'por mes', publico: 'Mensualidad', unidadPublica: 'por mes' },
  DIA_CLIENTE: { nombre: 'Día de cliente', unidad: 'por día', publico: 'Por días', unidadPublica: 'por día' },
  VISITA_NOCHE: { nombre: 'Visita de noche', unidad: 'por noche', publico: 'Visita de noche' },
  VISITA_DIA: { nombre: 'Visita de día', unidad: 'por día', publico: 'Visita de día' },
  VISITA_24H: { nombre: 'Visita de 24 horas', unidad: 'por día', publico: 'Visita de 24 horas', unidadPublica: 'por día' },
};
