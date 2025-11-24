import { Component, Inject, PLATFORM_ID } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { CertificateDTO } from '../../models/pki.models';
import { CertificateService } from '../../services/certificate.service';

@Component({
  selector: 'app-upload-csr',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './upload-csr.component.html',
  styleUrls: ['./upload-csr.component.css']
})
export class UploadCsrComponent {

  form: FormGroup;
  submitting = false;

  issuers: CertificateDTO[] = [];

  currentOrg: string | null = null;
  currentRole: string | null = null;
  currentUserId: number | null = null;
  ownerId: number | null = null;

  private isBrowser: boolean;

  constructor(
    private fb: FormBuilder,
    private api: CertificateService,
    private router: Router,
    @Inject(PLATFORM_ID) platformId: Object
  ) {
    this.isBrowser = isPlatformBrowser(platformId);

    this.form = this.fb.group({
      issuerSerialNumber: ['', Validators.required],
      csrPem: ['', Validators.required],
      validFrom: ['', Validators.required],
      validTo: ['', Validators.required],
      organization: [''],
      storageDir: ['./data/csr']
    });

    // 1) Učitaj ulogovanog korisnika iz localStorage
    if (this.isBrowser) {
      const raw = localStorage.getItem('user');
      if (raw) {
        try {
          const u = JSON.parse(raw);
          this.currentRole   = u?.role ?? null;
          this.currentOrg    = u?.organization ?? null;
          this.currentUserId = Number(u?.id ?? u?.userId ?? u?.uid) || null;
          this.ownerId       = this.currentUserId;

          if (this.currentOrg) {
            this.form.patchValue({ organization: this.currentOrg });
          }
        } catch {
          // ignore parse errors
        }
      }
    }

    // 2) Učitaj CA izdavaoce
    this.loadIssuers();
  }

  // ---------- helpers za organizaciju / filter CA sertifikata ----------

  private normalizeOrg(s: unknown): string | null {
    if (typeof s !== 'string') return null;
    const t = s.trim();
    return t ? t.toLowerCase() : null;
  }

  private getOrgFromCert(c: CertificateDTO): string | null {
    if ((c as any).organization && typeof (c as any).organization === 'string') {
      return (c as any).organization as string;
    }

    if ((c as any).subjectO && typeof (c as any).subjectO === 'string') {
      return (c as any).subjectO as string;
    }

    const dn: string | undefined = (c as any).subjectDN || (c as any).subject || undefined;
    if (dn) {
      const m = /(?:^|,\s*)O=([^,]+)/.exec(dn);
      if (m && m[1]) return m[1].trim();
    }
    return null;
  }

  private loadIssuers() {
    const targetOrg = (this.currentOrg || '').trim();
    const targetOrgNorm = this.normalizeOrg(targetOrg);
    const isAdmin = this.currentUserId === 1 || this.currentRole === 'ROLE_ADMIN';

    this.api.list(isAdmin).subscribe(list => {
      // dozvoljeni izdavaoci: ROOT + INTERMEDIATE, ne END_ENTITY, ne revoked
      let base = list.filter(x => x.type !== 'END_ENTITY' && (x as any)?.revoked !== true);

      if (!isAdmin && targetOrgNorm) {
        base = base.filter(x => {
          const raw =
            (x as any).organization ??
            this.getOrgFromCert(x) ??
            '';
          const certOrgNorm = this.normalizeOrg(raw);
          return certOrgNorm === targetOrgNorm;
        });
      }

      // root pre intermediate
      base.sort((a, b) => {
        const rank = (t: string) => (t === 'ROOT' ? 0 : 1);
        return rank(a.type) - rank(b.type) || a.subjectCN.localeCompare(b.subjectCN);
      });

      this.issuers = base;

      // ako postoji tačno jedan izdavalac, auto-popuni
      if (!this.form.value.issuerSerialNumber && base.length === 1) {
        this.form.patchValue({ issuerSerialNumber: base[0].serialNumber });
      }
    });
  }

  private toIsoSeconds(v: string) {
    return v?.length === 16 ? v + ':00' : v;
  }

  // ---------- upload fajla sa CSR-om ----------

  onFileSelected(ev: Event) {
    if (!this.isBrowser) return;

    const input = ev.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;

    const file = input.files[0];
    const reader = new FileReader();
    reader.onload = () => {
      const text = (reader.result || '').toString();
      this.form.patchValue({ csrPem: text });
    };
    reader.readAsText(file);
  }

  // ---------- submit ----------

  submit() {
    if (this.form.invalid || !this.ownerId) {
      this.form.markAllAsTouched();
      return;
    }

    const v: any = { ...this.form.value };

    v.validFrom = this.toIsoSeconds(v.validFrom);
    v.validTo   = this.toIsoSeconds(v.validTo);

    if (!v.organization && this.currentOrg) {
      v.organization = this.currentOrg;
    }

    v.ownerId = this.ownerId;

    this.submitting = true;

    // očekuje se da CertificateService ima metod issueFromCSR(...)
    this.api.issueFromCSR(v).subscribe({
      next: (res) => {
        alert(`CSR accepted. Certificate will be issued: ${res.subjectCN || 'pending'}`);
        this.router.navigate(['/certificates']);
      },
      error: (err) => {
        const msg = err?.error?.message || err?.error || err?.statusText || 'Unknown error';
        alert('Error: ' + msg);
      }
    }).add(() => this.submitting = false);
  }
}
