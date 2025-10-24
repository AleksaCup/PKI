// src/app/services/token.service.ts
import { Injectable } from '@angular/core';

const AK = 'accessToken';
const RK = 'refreshToken';
const AX = 'accessTokenExpiresAt';
const RX = 'refreshTokenExpiresAt';
const UI = 'user';

@Injectable({ providedIn: 'root' })
export class TokenService {
  setSession(res: any) {
    localStorage.setItem(AK, res.accessToken);
    localStorage.setItem(RK, res.refreshToken);
    localStorage.setItem(AX, res.accessTokenExpiresAt);
    localStorage.setItem(RX, res.refreshTokenExpiresAt);
    localStorage.setItem(UI, JSON.stringify(res.user));
  }

  clear() {
    localStorage.removeItem(AK);
    localStorage.removeItem(RK);
    localStorage.removeItem(AX);
    localStorage.removeItem(RX);
    localStorage.removeItem(UI);
  }

  get accessToken() { return localStorage.getItem(AK); }
  get refreshToken() { return localStorage.getItem(RK); }
  get user() { const u = localStorage.getItem(UI); return u ? JSON.parse(u) : null; }

  get isLoggedIn(): boolean {
    const at = localStorage.getItem(AK);
    const ax = localStorage.getItem(AX);
    return !!at && !!ax && new Date(ax) > new Date();
  }

  get role(): string | null {
    const u = this.user;
    // backend vraća user.role ili claim u access tokenu
    return u?.role || null;
  }
}
