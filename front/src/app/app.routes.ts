import { Routes } from '@angular/router';
import { CertificateListComponent } from './components/certificates/certificate-list/certificate-list.component';
import { IssueRootComponent } from './components/certificates/issue-root/issue-root.component';
import { IssueChildComponent } from './components/certificates/issue-child/issue-child.component';
import { AdminAddUserComponent } from './components/admin-add-user/admin-add-user.component';
import { AdminDashboardComponent } from './components/dashboards/admin-dashboard/admin-dashboard.component';
import { LoginComponent } from './components/auth/login/login.component';
import { CaUsersComponent } from './components/ca-users/ca-users.component';
import { RegisterComponent } from './components/auth/register/register.component';

import {RoleGuard} from './guards/role.guard';
import {CaDashboardComponent} from './components/dashboards/ca-dashboard/ca-dashboard.component';
import {UserDashboardComponent} from './components/dashboards/user-dashboard/user-dashboard.component';

export const routes: Routes = [
  { path: '', component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  { path: 'dashboard/admin', component: AdminDashboardComponent, canActivate: [RoleGuard], data: { roles: ['ROLE_ADMIN'] } },
  { path: 'dashboard/ca',    component: CaDashboardComponent,    canActivate: [RoleGuard], data: { roles: ['ROLE_CA','ROLE_ADMIN'] } },
  { path: 'dashboard/user',  component: UserDashboardComponent,  canActivate: [RoleGuard], data: { roles: ['ROLE_USER','ROLE_CA','ROLE_ADMIN'] } },

//   { path: 'dashboard/admin', component: AdminDashboardComponent },
  { path: 'dashboard/admin/add-user', component: AdminAddUserComponent },
  { path: 'dashboard/admin/ca-users', component: CaUsersComponent },
  { path: 'admin', component: AdminDashboardComponent },
  { path: 'certificates', component: CertificateListComponent },
  { path: 'certificates/issue/root', component: IssueRootComponent, canActivate: [RoleGuard], data: { roles: ['ROLE_ADMIN'] } },
  { path: 'certificates/issue/intermediate', component: IssueChildComponent, data: { kind: 'INTERMEDIATE' } },
  { path: 'certificates/issue/end-entity', component: IssueChildComponent, data: { kind: 'END_ENTITY' } },

  { path: '**', redirectTo: '', pathMatch: 'full' }

];

// export const routes: Routes = [
//   // Početna strana
// //   { path: '', component: HomeComponent },
//     { path: '', component: LoginComponent },

//   // Admin dashboard
//   { path: 'dashboard/admin', component: AdminDashboardComponent },

//   // Dodavanje CA korisnika
//   { path: 'dashboard/admin/add-user', component: AdminAddUserComponent },

//   { path: 'dashboard/admin/ca-users', component: CaUsersComponent },
  
//  // { path: '', redirectTo: 'admin', pathMatch: 'full' },

//   { path: 'admin', component: AdminDashboardComponent },

//   { path: 'certificates', component: CertificatesListComponent },
//   { path: 'certificates/issue/root', component: IssueRootComponent },
//   { path: 'certificates/issue/intermediate', component: IssueChildComponent, data: { kind: 'INTERMEDIATE' } },
//   { path: 'certificates/issue/end-entity', component: IssueChildComponent, data: { kind: 'END_ENTITY' } },

//   { path: '**', redirectTo: 'admin' }

// //   // Fallback ako se unese pogrešna ruta
// //   { path: '**', redirectTo: '' }
// ];
