import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, Router, UrlTree } from '@angular/router';
import { AuthService } from '../services/auth.service';
import {AppRole} from '../models/roles';

@Injectable({ providedIn: 'root' })
export class RoleGuard implements CanActivate {
  constructor(private auth: AuthService, private router: Router) {}

  canActivate(route: ActivatedRouteSnapshot): boolean | UrlTree {
    if (!this.auth.isLoggedIn()) return this.router.parseUrl('/login');
    const need: AppRole | undefined = route.data['role'];
    if (!need) return true; // ako ruta ne traži ništa, pusti
    return this.auth.hasRole(need) ? true : this.router.parseUrl('/forbidden');
  }
}
