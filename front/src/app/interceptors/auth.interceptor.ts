// src/app/interceptors/auth.interceptor.ts
import { Injectable } from '@angular/core';
import {
  HttpEvent, HttpHandler, HttpInterceptor, HttpRequest, HttpErrorResponse
} from '@angular/common/http';
import { Observable, BehaviorSubject, catchError, filter, switchMap, take, throwError } from 'rxjs';
import { ApiService } from '../services/api.service';
import { TokenService } from '../services/token.service';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  private refreshing = false;
  private refreshSubject = new BehaviorSubject<string | null>(null);

  constructor(private tokens: TokenService, private api: ApiService) {}

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const at = this.tokens.accessToken;
    const authReq = at ? req.clone({ setHeaders: { Authorization: `Bearer ${at}` } }) : req;

    return next.handle(authReq).pipe(
      catchError((err: HttpErrorResponse) => {
        if (err.status === 401 && this.tokens.refreshToken) {
          return this.handle401(authReq, next);
        }
        return throwError(() => err);
      })
    );
  }

  private handle401(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    if (!this.refreshing) {
      this.refreshing = true;
      this.refreshSubject.next(null);
      return this.api.refresh(this.tokens.refreshToken!).pipe(
        switchMap(res => {
          this.tokens.setSession(res);
          this.refreshing = false;
          this.refreshSubject.next(res.accessToken);
          const retried = req.clone({ setHeaders: { Authorization: `Bearer ${res.accessToken}` } });
          return next.handle(retried);
        }),
        catchError(e => {
          this.refreshing = false;
          this.tokens.clear();
          return throwError(() => e);
        })
      );
    } else {
      return this.refreshSubject.pipe(
        filter(t => t !== null),
        take(1),
        switchMap(token => {
          const retried = req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
          return next.handle(retried);
        })
      );
    }
  }
}
