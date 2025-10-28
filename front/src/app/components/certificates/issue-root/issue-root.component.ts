import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, Validators, FormGroup } from '@angular/forms';
import { Router } from '@angular/router';
import { CertificateService } from '../../../services/certificate.service';
import { CertificateDTO } from '../../../models/pki.models';

@Component({
  selector: 'app-issue-root',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './issue-root.component.html',
  styleUrls: ['./issue-root.component.css']
})
export class IssueRootComponent {
  issuing = false;
  form: FormGroup;
  // za switcher u UI
  selectedType: 'ROOT' | 'INTERMEDIATE' | 'END_ENTITY' = 'ROOT';

  constructor(
    private fb: FormBuilder,
    private api: CertificateService,
    public router: Router // public da može iz templeta (router.navigate)
  ) {
    this.form = this.fb.group({
      cn: ['', Validators.required],
      o: [''],
      ou: [''],
      c: ['RS'],
      e: [''],
      validFrom: ['', Validators.required],
      validTo:   ['', Validators.required],
      organization: [''],
      ownerId: [1],
      storageDir: ['./data/certs'],
      rsaKeySize: [3072]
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
    v.validFrom = this.toIsoSeconds(v.validFrom);
    v.validTo   = this.toIsoSeconds(v.validTo);

    this.issuing = true;
    this.api.issueRoot(v).subscribe({
      next: (res: CertificateDTO) => {
        // optional: show a quick success toast/alert
        alert(`Issued ROOT: ${res.subjectCN}`);
        // navigate to admin dashboard
        this.router.navigate(['dashboard/admin'], { replaceUrl: true, state: { flash: `Root created: ${res.subjectCN}` } });
      },
      error: (err) => {
        const msg = err?.error?.message || err?.error || err?.message || 'Unexpected error';
        alert('Greška: ' + msg);
      }
    }).add(() => this.issuing = false);
  }

}
