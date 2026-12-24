const MESES = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic'];
const MESES_LARGOS = ['enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio', 'julio', 'agosto', 'septiembre', 'octubre',
  'noviembre', 'diciembre'];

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

// Un mes de la API llega como «2026-11»: «nov» en la cuadrícula, «noviembre» y «noviembre 2026» en el celular.
export function mesCorto(mes: string): string {
  return MESES[Number(mes.slice(5, 7)) - 1];
}

export function nombreDelMes(mes: string): string {
  return MESES_LARGOS[Number(mes.slice(5, 7)) - 1];
}

export function mesLargo(mes: string): string {
  return `${nombreDelMes(mes)} ${mes.slice(0, 4)}`;
}

// RF-25, D61(3): la hora llega ya en Bogotá («2026-12-22T15:40:00») y se lee como «22 dic 2026, 3:40 p. m.».
export function fechaYHora(iso: string): string {
  const [fecha, hora] = iso.split('T');
  const [h, m] = hora.split(':').map(Number);
  return `${fechaCorta(fecha)}, ${h % 12 || 12}:${String(m).padStart(2, '0')} ${h < 12 ? 'a. m.' : 'p. m.'}`;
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
