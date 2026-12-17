const MESES = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic'];

// RN-16: pesos enteros. Sin valor no hay cifra: un «$0» se leería como un precio.
export function formatCurrency(value: number | null | undefined): string {
  if (value == null) return '—';
  return '$' + Number(value).toLocaleString('es-CO', { maximumFractionDigits: 0 });
}

export function formatDate(value: string | number | Date | null | undefined): string {
  if (!value) return '—';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return '—';
  return date.toLocaleDateString('es-CO');
}

// Una fecha de negocio llega como «2026-11-03» y se lee sin pasar por Date, que en Colombia la correría un día.
export function fechaCorta(iso: string): string {
  const [anio, mes, dia] = iso.split('-').map(Number);
  return `${dia} ${MESES[mes - 1]} ${anio}`;
}

// D55: el primer plan de una moto no empieza antes. Es solo la ayuda del calendario; la API es quien rechaza la fecha.
export const PRIMERA_ENTRADA = '2025-01-01';

// RN-14: «hoy» es el de Bogotá, no el del teléfono.
export function hoyEnBogota(): string {
  return new Intl.DateTimeFormat('en-CA', { timeZone: 'America/Bogota' }).format(new Date());
}

export function formatTelefono(telefono: string): string {
  return telefono.replace(/(\d{3})(\d{3})(\d{4})/, '$1 $2 $3');
}
