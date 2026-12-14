import {HttpErrorResponse, HttpInterceptorFn} from '@angular/common/http';
import {inject} from '@angular/core';
import {AuthService} from '../services/auth.service';
import { catchError, switchMap, throwError } from 'rxjs';


export const jwtInterceptor :HttpInterceptorFn=(req,next)=>{
const authService=inject(AuthService);
const token=authService.getAccessToken();

const isAuthEndpoint =req.url.includes('/api/v1/auth/login')||
  req.url.includes('/api/v1/auth/register') ||
  req.url.includes('/api/v1/auth/refresh');

let authReq=req;
if(token && !isAuthEndpoint){
  authReq=req.clone(
    {
      setHeaders: {
        Authorization: `Bearer ${token}`,
      },
      }
      );}
  return next(authReq).pipe(
    catchError((error: HttpErrorResponse) => {

      if (error.status === 401 && !isAuthEndpoint) {
        return authService.refreshToken().pipe(
          switchMap((newAuth) => {
            // On rejoue la requête initiale avec le NOUVEAU token
            const retryReq = req.clone({
              setHeaders: {
                Authorization: `Bearer ${newAuth.token}`,
              },
            });
            return next(retryReq);
          }),
          catchError((refreshErr) => {

            authService.clearSession();
            return throwError(() => refreshErr);
          })
        );
      }


      return throwError(() => error);
    })
  );
};
