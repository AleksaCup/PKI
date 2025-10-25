// src/app/certificates/certificates.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Routes } from '@angular/router';

// Standalone komponente – UVOZI se (ne u declarations)
import { CertificateListComponent } from './certificate-list/certificate-list.component';
import { IssueRootComponent } from './issue-root/issue-root.component';
import { IssueChildComponent } from './issue-child/issue-child.component';

const routes: Routes = [
  { path: '', component: CertificateListComponent },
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
    CertificateListComponent,
    IssueRootComponent,
    IssueChildComponent,
  ],
  exports: [
    // opcionalno, ako želiš da ih izvezeš
    CertificateListComponent,
    IssueRootComponent,
    IssueChildComponent,
  ]
})
export class CertificatesModule { }
