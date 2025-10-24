import { Injectable } from '@angular/core';
import {AppRole} from '../models/roles';

@Injectable({ providedIn: 'root' })
export class AuthService {
  get accessToken(): string | null { return localStorage.getItem('accessToken'); }
  get user(): any | null {
    const raw = localStorage.getItem('user');
    try { return raw ? JSON.parse(raw) : null; } catch { return null; }
  }

  isLoggedIn(): boolean { return !!this.accessToken; }

  // Vrati JEDNU rolu (string) – preferira user.role; fallback JWT
  get role(): AppRole | null {
    const ur = (this.user?.role ?? null) as string | null;
    if (ur) return ur.toUpperCase() as AppRole;

    // fallback: izvuci iz JWT (ako backend ne šalje user.role)
    const payload = this.decodeJwtPayload<any>();
    const fromJwt =
      (payload?.role as string)
      ?? (Array.isArray(payload?.roles) ? payload.roles[0] : null)
      ?? (Array.isArray(payload?.authorities) ? payload.authorities[0] : null);
    return fromJwt ? (fromJwt.toUpperCase() as AppRole) : null;
  }

  hasRole(needed: AppRole): boolean {
    return (this.role === needed);
  }

  private decodeJwtPayload<T = any>(): T | null {
    try {
      const token = this.accessToken;
      if (!token) return null;
      const [, payload] = token.split('.');
      const json = atob(payload.replace(/-/g, '+').replace(/_/g, '/'));
      // `escape` je OK ovde radi brzine; može i TextDecoder
      return JSON.parse(decodeURIComponent(escape(json)));
    } catch { return null; }
  }
}
