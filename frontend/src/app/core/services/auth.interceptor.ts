import { HttpErrorResponse, HttpEvent, HttpHandlerFn, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

// RNF-11: el login no lleva token; un 401 suyo es «clave incorrecta» y lo muestra el formulario.
// En cualquier otra ruta, un 401 dice que el token venció o el usuario se desactivó: la sesión se borra.
export const authInterceptor: HttpInterceptorFn = (req: HttpRequest<unknown>, next: HttpHandlerFn): Observable<HttpEvent<unknown>> => {
  if (req.url.endsWith('/api/auth/login')) {
    return next(req);
  }

  const auth = inject(AuthService);
  const router = inject(Router);
  const token = auth.getToken();
  const conToken = token && !req.headers.has('Authorization')
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(conToken).pipe(
    catchError((err: unknown) => {
      // Si ya hay otro token, el 401 llegó tarde de una sesión vieja y no debe cerrar la nueva.
      if (err instanceof HttpErrorResponse && err.status === 401 && auth.getToken() === token) {
        auth.clear();
        router.navigate(['/login'], { replaceUrl: true });
      }
      return throwError(() => err);
    }),
  );
};
