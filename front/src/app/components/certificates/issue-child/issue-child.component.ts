import { Component, Inject, PLATFORM_ID } from '@angular/core';
import { CommonModule, isPlatformBrowser, Location } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CertificateService } from '../../../services/certificate.service';
import { CertificateDTO } from '../../../models/pki.models';
import { UserService } from '../../../services/user.service';
import { UserDTO } from '../../../dto/user.dto';
import { formatUserLabel } from '../../../utils/utils';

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
  users: UserDTO[] = [];   // LISTA ZA DROPDOWN OWNERA

  form: FormGroup;
  selectedType: 'ROOT' | 'INTERMEDIATE' | 'END_ENTITY' = 'INTERMEDIATE';

  currentOrg: string | null = null;
  currentRole: string | null = null;
  currentUserId: number | null = null;

  formatUserLabel = formatUserLabel;

  constructor(
    private route: ActivatedRoute,
    private fb: FormBuilder,
    private api: CertificateService,
    private usersApi: UserService,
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
      validTo: ['', Validators.required],

      organization: [''],
      ownerId: [null], // sada će biti dropdown
      storageDir: ['./data/certs'],
      rsaKeySize: [3072],

      subjectAltNames: ['api.ftn.com,www.ftn.com']
    });

    // --- Load user from localStorage ---
    if (isPlatformBrowser(this.platformId)) {
      const raw = localStorage.getItem('user');
      if (raw) {
        try {
          const u = JSON.parse(raw);
          this.currentRole   = u?.role ?? null;
          this.currentOrg    = u?.organization ?? null;
          this.currentUserId = Number(u?.id) || null;

          this.form.patchValue({ ownerId: this.currentUserId });
          if (u?.role === 'ROLE_CA' && u?.organization) {
            this.form.patchValue({ organization: u.organization });
          }

        } catch {}
      }
    }

    // URL override ownerId
    this.route.queryParams.subscribe(q => {
      const oid = Number(q['ownerId']);
      if (!Number.isNaN(oid) && oid > 0) {
        this.form.patchValue({ ownerId: oid });
        this.currentUserId = oid;
      }
    });

    this.route.data.subscribe(d => {
      this.kind = d['kind'] ?? 'INTERMEDIATE';
      this.selectedType = this.kind === 'INTERMEDIATE' ? 'INTERMEDIATE' : 'END_ENTITY';
    });

    this.loadIssuers();
    this.loadUsersForDropdown();
  }

  // --- NORMALIZACIJA ORG ---
  private normalizeOrg(s: unknown): string | null {
    if (typeof s !== 'string') return null;
    const t = s.trim();
    return t ? t.toLowerCase() : null;
  }

  private loadUsersForDropdown() {
    if (this.currentRole === 'ROLE_ADMIN') {
      // Admin vidi sve korisnike
      this.usersApi.getAllUsers().subscribe(res => {
        this.users = res;
      });

    } else if (this.currentRole === 'ROLE_CA' && this.currentOrg) {
      // CA vidi samo korisnike svoje organizacije
      this.usersApi.getUsersByOrganization(this.currentOrg).subscribe(res => {
        this.users = res;
      });

    } else {
      // Običan user vidi samo sebe
      if (this.currentUserId) {
        this.users = [{
          id: this.currentUserId,
          email: '',
          firstName: '',
          lastName: '',
          organization: this.currentOrg,
          role: 'ROLE_USER',
          enabled: true,
          createdAt: ''
        }];
      }
    }
  }

  private getOrgFromCert(c: CertificateDTO): string | null {
    if ((c as any).subjectO && typeof (c as any).subjectO === 'string') {
      return (c as any).subjectO as string;
    }
    return null;
  }

  private loadIssuers() {
    this.api.list().subscribe(list => {
      let base = list.filter(x => x.type !== 'END_ENTITY' && !x.revoked);

      if (this.currentRole !== 'ROLE_ADMIN' && this.currentOrg) {
        const orgNorm = this.normalizeOrg(this.currentOrg);
        base = base.filter(x => this.normalizeOrg(this.getOrgFromCert(x)) === orgNorm);
      }

      base.sort((a, b) => {
        const rank = (t: string) => (t === 'ROOT' ? 0 : 1);
        return rank(a.type) - rank(b.type) || a.subjectCN.localeCompare(b.subjectCN);
      });

      this.issuers = base;

      if (!this.form.value.issuerSerialNumber && base.length === 1) {
        this.form.patchValue({ issuerSerialNumber: base[0].serialNumber });
      }
    });
  }

  onTypeChange(v: 'ROOT' | 'INTERMEDIATE' | 'END_ENTITY') {
    if (v === 'ROOT') this.router.navigate(['/certificates/issue/root']);
    if (v === 'INTERMEDIATE') this.router.navigate(['/certificates/issue/intermediate']);
    if (v === 'END_ENTITY') this.router.navigate(['/certificates/issue/end-entity']);
  }

  private toIsoSeconds(v: string) {
    return v?.length === 16 ? v + ':00' : v;
  }

  submit() {
    if (this.form.invalid) return;

    const v = { ...this.form.value };
    v.type = this.kind;

    v.validFrom = this.toIsoSeconds(v.validFrom);
    v.validTo   = this.toIsoSeconds(v.validTo);

    if (this.kind === 'END_ENTITY') {
      v.subjectAltNames = String(v.subjectAltNames || '')
        .split(',')
        .map(s => s.trim())
        .filter(s => !!s);
    } else {
      delete v.subjectAltNames;
    }

    this.issuing = true;

    this.api.issueChild(v).subscribe({
      next: res => {
        alert(`Issued ${this.kind}: ${res.subjectCN}`);
        this.location.back();
      },
      error: err => {
        alert('Error: ' + (err?.error?.message || err?.error || err?.statusText));
      }
    }).add(() => this.issuing = false);
  }
}
