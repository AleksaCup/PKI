import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, Validators, FormGroup } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CertificateService } from '../../../services/certificate.service';
import { CertificateDTO } from '../../../models/pki.models';

@Component({
  selector: 'app-issue-child',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './issue-child.component.html',
  styleUrls: ['./issue-child.component.css']
})
export class IssueChildComponent {
  kind: 'INTERMEDIATE' | 'END_ENTITY' = 'INTERMEDIATE';
  issuing = false;
  issuers: CertificateDTO[] = [];
  form: FormGroup;

  // za switcher u UI
  selectedType: 'ROOT' | 'INTERMEDIATE' | 'END_ENTITY' = 'INTERMEDIATE';

  constructor(
    private route: ActivatedRoute,
    private fb: FormBuilder,
    private api: CertificateService,
    private router: Router
  ) {
    this.form = this.fb.group({
      issuerSerialNumber: [''],
      cn: ['', Validators.required],
      o: [''],
      ou: [''],
      c: ['RS'],
      e: [''],
      validFrom: ['', Validators.required],
      validTo:   ['', Validators.required],
      organization: ['FTN'],
      ownerId: [2],
      storageDir: ['./data/certs'],
      rsaKeySize: [3072],
      // koristi se samo za END_ENTITY
      subjectAltNames: ['api.ftn.com,www.ftn.com']
    });

    this.route.queryParams.subscribe(q => {
      const oid = Number(q['ownerId']);
      if (oid) this.form.patchValue({ ownerId: oid });
    });

    this.route.data.subscribe(d => {
      this.kind = d['kind'] ?? 'INTERMEDIATE';
      this.selectedType = this.kind === 'INTERMEDIATE' ? 'INTERMEDIATE' : 'END_ENTITY';
    });

    // popuni listu CA izdavača (ROOT/INTERMEDIATE koji nisu revoke-ovani)
    this.api.list().subscribe(list => {
      this.issuers = list.filter(x => x.type !== 'END_ENTITY' && !x.revoked);
    });
  }

  onTypeChange(v: 'ROOT' | 'INTERMEDIATE' | 'END_ENTITY') {
    this.selectedType = v;
    if (v === 'ROOT') this.router.navigate(['/certificates/issue/root']);
    if (v === 'INTERMEDIATE') this.router.navigate(['/certificates/issue/intermediate']);
    if (v === 'END_ENTITY') this.router.navigate(['/certificates/issue/end-entity']);
  }

  private toIsoSeconds(v: string) {
    return v?.length === 16 ? v + ':00' : v;
  }

  submit() {
    if (this.form.invalid) return;

    const v = { ...this.form.value } as any;
    v.type = this.kind;
    v.validFrom = this.toIsoSeconds(v.validFrom);
    v.validTo   = this.toIsoSeconds(v.validTo);

    if (this.kind === 'END_ENTITY') {
      v.subjectAltNames = String(v.subjectAltNames || '')
        .split(',')
        .map((s: string) => s.trim())
        .filter((s: string) => !!s);
    } else {
      delete v.subjectAltNames;
    }

    this.issuing = true;
    this.api.issueChild(v).subscribe({
      next: (res) => {
        alert(`Issued ${this.kind}: ${res.subjectCN}`);
        this.issuing = false;
      },
      error: (err) => {
        alert('Greška: ' + (err?.error || err?.message));
        this.issuing = false;
      }
    });
  }
}
