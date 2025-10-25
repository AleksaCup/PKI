import {RouterModule, Routes} from '@angular/router';
import { RegisterComponent } from './components/auth/register/register.component';
import { ConfirmComponent } from './components/auth/confirm/confirm.component';
import { LoginComponent } from './components/auth/login/login.component';
import {AdminDashboardComponent} from './components/dashboards/admin-dashboard/admin-dashboard.component';
import {RoleGuard} from './guards/role.guard';
import {CaDashboardComponent} from './components/dashboards/ca-dashboard/ca-dashboard.component';
import {UserDashboardComponent} from './components/dashboards/user-dashboard/user-dashboard.component';
import {NgModule} from '@angular/core';
import { AdminAddUserComponent } from './components/admin-add-user/admin-add-user.component';

export const routes: Routes = [
  { path: 'register', component: RegisterComponent },
  { path: 'confirm', component: ConfirmComponent },
  { path: 'login', component: LoginComponent },

  { path: 'dashboard/admin', component: AdminDashboardComponent, canActivate: [RoleGuard], data: { roles: ['ROLE_ADMIN'] } },
  { path: 'dashboard/ca',    component: CaDashboardComponent,    canActivate: [RoleGuard], data: { roles: ['ROLE_CA','ROLE_ADMIN'] } },
  { path: 'dashboard/user',  component: UserDashboardComponent,  canActivate: [RoleGuard], data: { roles: ['ROLE_USER','ROLE_CA','ROLE_ADMIN'] } },

  { path: 'admin', redirectTo: 'dashboard/admin', pathMatch: 'full' },
  // lazy za certificates
  { path: 'certificates', loadChildren: () => import('./components/certificates/certificates.module').then(m => m.CertificatesModule) },
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'dashboard/admin/add-user', component: AdminAddUserComponent },
  // default
  //{ path: '', redirectTo: '/login', pathMatch: 'full' },
];


@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}
