import {Component, Inject, PLATFORM_ID} from '@angular/core';
import {CommonModule, isPlatformBrowser, Location} from '@angular/common';
import {FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators} from '@angular/forms';
import {ActivatedRoute, Router} from '@angular/router';
import {CertificateService} from '../../../services/certificate.service';
import {CertificateDTO} from '../../../models/pki.models';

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

  selectedType: 'ROOT' | 'INTERMEDIATE' | 'END_ENTITY' = 'INTERMEDIATE';

  currentOrg: string | null = null;
  currentRole: string | null = null;
  currentUserId: number | null = null;

  constructor(
    private route: ActivatedRoute,
    private fb: FormBuilder,
    private api: CertificateService,
    private router: Router,
    private location: Location,
    @Inject(PLATFORM_ID) private platformId: Object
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
      organization: [''],
      ownerId: [null],
      storageDir: ['./data/certs'],
      rsaKeySize: [3072],
      subjectAltNames: ['api.ftn.com,www.ftn.com'] // samo za END_ENTITY
    });

    // 1) user iz localStorage
    if (isPlatformBrowser(this.platformId)) {
      const raw = localStorage.getItem('user');
      if (raw) {
        try {
          const u = JSON.parse(raw);
          this.currentRole   = u?.role ?? null;
          this.currentOrg    = u?.organization ?? null;
          this.currentUserId = Number(u?.id ?? u?.userId ?? u?.uid) || null;

          if (this.currentUserId && !this.form.value.ownerId) {
            this.form.patchValue({ ownerId: this.currentUserId });
          }
          if (u?.role === 'ROLE_CA' && u?.organization) {
            this.form.patchValue({ organization: u.organization });
          }
        } catch {/* ignore */}
      }
    }

    // 2) ownerId iz query stringa (pregazi ako je prosleđen)
    this.route.queryParams.subscribe(q => {
      const oid = Number(q['ownerId']);
      if (!Number.isNaN(oid) && oid > 0) {
        this.form.patchValue({ ownerId: oid });
        this.currentUserId = oid; // ažuriraj i ovde, da bi radio admin bypass
      }
    });

    // 3) tip izdavanja
    this.route.data.subscribe(d => {
      this.kind = d['kind'] ?? 'INTERMEDIATE';
      this.selectedType = this.kind === 'INTERMEDIATE' ? 'INTERMEDIATE' : 'END_ENTITY';
    });

    // 4) re-load kad se promeni organization
    this.form.get('organization')?.valueChanges.subscribe(() => this.loadIssuers());

    // inicijalno
    this.loadIssuers();
  }

  private normalizeOrg(s: unknown): string | null {
    if (typeof s !== 'string') return null;
    const t = s.trim();
    return t ? t.toLowerCase() : null;
  }

  private getOrgFromCert(c: CertificateDTO): string | null {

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

    console.log('targetOrg =', targetOrg, '| isAdmin =', isAdmin);

    this.api.list().subscribe(list => {
      let base = list.filter(x => x.type !== 'END_ENTITY' && (x as any)?.revoked !== true);
      console.log('BASE length =', base.length, base);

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
      // admin vidi sve

      base.sort((a, b) => {
        const rank = (t: string) => (t === 'ROOT' ? 0 : 1);
        return rank(a.type) - rank(b.type) || a.subjectCN.localeCompare(b.subjectCN);
      });

      console.log('Issuers count =', base.length, base);
      this.issuers = base;

      if (!this.form.value.issuerSerialNumber && base.length === 1) {
        this.form.patchValue({ issuerSerialNumber: base[0].serialNumber });
      }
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
        alert(`Issued ${this.kind}: ${res.subjectCN || v.cn}`);
        this.issuing = false;

        if (isPlatformBrowser(this.platformId) && window.history.length > 1) {
          this.location.back();
        } else {
          this.router.navigate(['/certificates']);
        }
      },
      error: (err) => {
        const msg = err?.error?.message || err?.error || err?.statusText || 'Unknown error';
        alert('Error: ' + msg);
        this.issuing = false;
      }
    });
  }
}
