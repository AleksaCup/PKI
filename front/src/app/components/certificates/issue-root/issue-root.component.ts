import { Component, Inject, PLATFORM_ID } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, Validators, FormGroup } from '@angular/forms';
import { Router } from '@angular/router';
import { CertificateService } from '../../../services/certificate.service';
import { CertificateDTO } from '../../../dto/certificate.dto';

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
  adminId: number | null = null;
  selectedType: 'ROOT' = 'ROOT';

  constructor(
    private fb: FormBuilder,
    private api: CertificateService,
    public router: Router,
    @Inject(PLATFORM_ID) private platformId: Object
  ) {

    // FORM BEZ ownerId polja
    this.form = this.fb.group({
      cn: ['', Validators.required],
      o: [''],
      ou: [''],
      c: ['RS'],
      e: [''],
      validFrom: ['', Validators.required],
      validTo: ['', Validators.required],
      organization: [''],
      storageDir: ['./data/certs'],
      rsaKeySize: [3072]
    });

    // ✔ Automatski povuci ulogovanog korisnika (admina)
    if (isPlatformBrowser(this.platformId)) {
      const raw = localStorage.getItem('user');
      if (raw) {
        try {
          const user = JSON.parse(raw);

          if (user?.role === 'ROLE_ADMIN' && user?.id) {
            this.adminId = user.id;
          } else {
            // Ako CA ili user proba da otvori ovo, vrati ga nazad
            router.navigate(['/certificates'], { replaceUrl: true });
          }

        } catch {}
      }
    }
  }

  onTypeChange(v: 'ROOT' | 'INTERMEDIATE' | 'END_ENTITY') {
    if (v === 'ROOT') return;
    if (v === 'INTERMEDIATE') this.router.navigate(['/certificates/issue/intermediate']);
    if (v === 'END_ENTITY') this.router.navigate(['/certificates/issue/end-entity']);
  }

  private toIsoSeconds(v: string) {
    return v?.length === 16 ? v + ':00' : v;
  }

  submit() {
    if (this.form.invalid || !this.adminId) return;

    const v: any = { ...this.form.value };

    v.validFrom = this.toIsoSeconds(v.validFrom);
    v.validTo   = this.toIsoSeconds(v.validTo);
    v.ownerId = this.adminId;

    this.issuing = true;

    this.api.issueRoot(v).subscribe({
      next: (res: CertificateDTO) => {
        alert(`Issued ROOT certificate: ${res.subjectCN}`);
        this.router.navigate(['dashboard/admin'], {
          replaceUrl: true,
          state: { flash: `Root created: ${res.subjectCN}` }
        });
      },
      error: (err) => {
        const msg = err?.error?.message || err?.error || err?.message || 'Unexpected error';
        alert('Error: ' + msg);
      }
    }).add(() => this.issuing = false);
  }
}
