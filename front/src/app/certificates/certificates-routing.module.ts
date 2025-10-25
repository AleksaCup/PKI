import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { IssueRootComponent } from './issue-root/issue-root.component';
import { IssueChildComponent } from './issue-child/issue-child.component';
import { CertificateListComponent } from './certificate-list/certificate-list.component';

const routes: Routes = [
  { path: '', redirectTo: 'list', pathMatch: 'full' },
  { path: 'root', component: IssueRootComponent },
  { path: 'intermediate', component: IssueChildComponent, data: { kind: 'INTERMEDIATE' } },
  { path: 'end-entity', component: IssueChildComponent, data: { kind: 'END_ENTITY' } },
  { path: 'list', component: CertificateListComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class CertificatesRoutingModule {}
