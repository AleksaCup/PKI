// src/app/certificates/certificates.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Routes } from '@angular/router';

// Standalone komponente – UVOZI se (ne u declarations)
import { CertificatesListComponent } from './list/certificates-list.component';
import { IssueRootComponent } from './issue-root/issue-root.component';
import { IssueChildComponent } from './issue-child/issue-child.component';

const routes: Routes = [
  { path: '', component: CertificatesListComponent },
  { path: 'issue/root', component: IssueRootComponent },
  { path: 'issue/intermediate', component: IssueChildComponent, data: { kind: 'INTERMEDIATE' } },
  { path: 'issue/end-entity', component: IssueChildComponent, data: { kind: 'END_ENTITY' } },
];

@NgModule({
  declarations: [], // prazno, jer su komponente standalone
  imports: [
    CommonModule,
    RouterModule.forChild(routes),

    // standalone komponente u imports
    CertificatesListComponent,
    IssueRootComponent,
    IssueChildComponent,
  ],
  exports: [
    // opcionalno, ako želiš da ih izvezeš
    CertificatesListComponent,
    IssueRootComponent,
    IssueChildComponent,
  ]
})
export class CertificatesModule { }
