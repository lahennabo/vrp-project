import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { Injector, inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

export const jwtInterceptor: HttpInterceptorFn = (request, next) => {
  const router = inject(Router);
  // AuthService dépend de HttpClient : on le résout à la demande pour éviter un cycle.
  const injector = inject(Injector);
  const token = localStorage.getItem('token');

  if (token) {
    request = request.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
  }

  return next(request).pipe(
    catchError((erreur: HttpErrorResponse) => {
      // Token absent, invalide ou expiré : on repart de la page de connexion
      if (erreur.status === 401) {
        injector.get(AuthService).deconnexion();
        router.navigate(['/connexion']);
      }
      return throwError(() => erreur);
    })
  );
};
