import { HttpInterceptorFn } from '@angular/common/http';

export const jwtInterceptor: HttpInterceptorFn = (request, next) => {
  const token = localStorage.getItem('token');
  
  console.log('JWT Interceptor - Token:', token ? 'Présent' : 'Absent');
  console.log('JWT Interceptor - URL:', request.url);
  
  if (token) {
    request = request.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
    console.log('JWT Interceptor - Token ajouté au header');
  }

  return next(request);
};
