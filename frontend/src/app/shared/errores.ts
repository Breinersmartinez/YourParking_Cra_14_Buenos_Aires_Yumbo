import type { HttpErrorResponse } from '@angular/common/http';

// Un 400 o un 409 traen el motivo por campo, para mostrarlo bajo cada casilla (spec 03-clientes-motos, 4.4). La API
// da los motivos en minúscula, como Bean Validation; bajo el campo se leen como una frase.
export function camposDe(err: HttpErrorResponse): Record<string, string> {
  const campos = (err.error?.campos ?? {}) as Record<string, string>;
  return Object.fromEntries(
    Object.entries(campos).map(([campo, motivo]) => [campo, motivo.charAt(0).toUpperCase() + motivo.slice(1)]),
  );
}

export function mensajeDe(err: HttpErrorResponse, porDefecto: string): string {
  if (err.status === 0) return 'Error de conexión con el servidor.';
  if (err.status === 403) return 'Solo el administrador puede hacer esto.';
  return err.error?.message || porDefecto;
}
