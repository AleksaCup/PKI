import { Routes } from '@angular/router';
import { CertificateListComponent } from './components/certificates/certificate-list/certificate-list.component';
import { IssueRootComponent } from './components/certificates/issue-root/issue-root.component';
import { IssueChildComponent } from './components/certificates/issue-child/issue-child.component';
import { AdminAddUserComponent } from './components/admin-add-user/admin-add-user.component';
import { AdminDashboardComponent } from './components/dashboards/admin-dashboard/admin-dashboard.component';
import { LoginComponent } from './components/auth/login/login.component';
import { CaUsersComponent } from './components/ca-users/ca-users.component';
import { RegisterComponent } from './components/auth/register/register.component';

import {RoleGuard} from './auth/role.guard';
import {CaDashboardComponent} from './components/dashboards/ca-dashboard/ca-dashboard.component';
import {UserDashboardComponent} from './components/dashboards/user-dashboard/user-dashboard.component';
import { UploadCsrComponent } from './components/upload-csr/upload-csr.component';
import { TemplateCreateComponent } from './components/template-create/template-create.component';

export const routes: Routes = [
  { path: '', component: LoginComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  { path: 'dashboard/admin', component: AdminDashboardComponent, canActivate: [RoleGuard], data: { roles: ['ROLE_ADMIN'] } },
  { path: 'dashboard/ca',    component: CaDashboardComponent,    canActivate: [RoleGuard], data: { roles: ['ROLE_CA'] } },
  { path: 'dashboard/user',  component: UserDashboardComponent,  canActivate: [RoleGuard], data: { roles: ['ROLE_USER'] } },

//   { path: 'dashboard/admin', component: AdminDashboardComponent },
  { path: 'dashboard/admin/add-user', component: AdminAddUserComponent, canActivate: [RoleGuard], data: { roles: ['ROLE_ADMIN'] } },
  { path: 'dashboard/admin/ca-users', component: CaUsersComponent, canActivate: [RoleGuard], data: { roles: ['ROLE_ADMIN'] } },
  // { path: 'admin', component: AdminDashboardComponent },
  { path: 'certificates', component: CertificateListComponent },
  { path: 'certificates/issue/root', component: IssueRootComponent, canActivate: [RoleGuard], data: { roles: ['ROLE_ADMIN'] } },
  { path: 'certificates/issue/intermediate', component: IssueChildComponent, canActivate: [RoleGuard], data: { roles: ['ROLE_CA','ROLE_ADMIN'], kind: 'INTERMEDIATE' } },
  { path: 'certificates/issue/end-entity', component: IssueChildComponent, canActivate: [RoleGuard], data: { roles: ['ROLE_CA','ROLE_ADMIN'], kind: 'END_ENTITY' } },
  { path: 'csr/upload', component: UploadCsrComponent, canActivate: [RoleGuard], data: { roles: ['ROLE_CA','ROLE_ADMIN','ROLE_USER'] } },
  { path: 'templates/create', component: TemplateCreateComponent, canActivate: [RoleGuard], data: { roles: ['ROLE_CA','ROLE_ADMIN'] } },
  { path: '**', redirectTo: '', pathMatch: 'full' }

];
