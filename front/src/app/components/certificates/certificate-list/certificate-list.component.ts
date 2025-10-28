import { Component, Inject, PLATFORM_ID } from '@angular/core';
import { CertificateDTO } from '../../../models/pki.models';
import { CertificateService } from '../../../services/certificate.service';
import { CommonModule, DatePipe, isPlatformBrowser } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-certificate-list',
  imports: [CommonModule, FormsModule, DatePipe, RouterLink],
  templateUrl: './certificate-list.component.html',
  styleUrl: './certificate-list.component.css'
})
export class CertificateListComponent {
  items: CertificateDTO[] = [];
  loading = true;

  allowedReasons = [
    'UNSPECIFIED','KEY_COMPROMISE','CA_COMPROMISE','AFFILIATION_CHANGED',
    'SUPERSEDED','CESSATION_OF_OPERATION','CERTIFICATE_HOLD',
    'PRIVILEGE_WITHDRAWN','AA_COMPROMISE'
  ];

  revocationReasons: Record<string, string | undefined> = {};

  constructor(
    private api: CertificateService,
    @Inject(PLATFORM_ID) private platformId: Object
  ) {
    this.refresh();
  }

  /** normalize: trim + lower */
  private normalizeOrg(s: unknown): string | null {
    if (typeof s !== 'string') return null;
    const t = s.trim();
    return t ? t.toLowerCase() : null;
  }

  /** Org iz DTO: organization > subjectO > DN(O=...) */
  private getOrgFromCert(c: CertificateDTO): string | null {
    // @ts-ignore prefer server field if present
    if ((c as any).organization) return String((c as any).organization);
    // @ts-ignore subjectO if present
    if ((c as any).subjectO && typeof (c as any).subjectO === 'string') {
      return (c as any).subjectO as string;
    }
    // @ts-ignore DN fallback
    const dn: string | undefined = (c as any).subjectDN || (c as any).subject || undefined;
    if (dn) {
      const m = /(?:^|,\s*)O=([^,]+)/.exec(dn);
      if (m && m[1]) return m[1].trim();
    }
    return null;
  }

  private readUserFromLocalStorage(): { id: number | null; role: string | null; org: string | null } {
    if (!isPlatformBrowser(this.platformId)) {
      return { id: null, role: null, org: null };
    }
    try {
      const raw = localStorage.getItem('user');
      if (!raw) return { id: null, role: null, org: null };
      const u = JSON.parse(raw);
      const id = Number(u?.id ?? u?.userId ?? u?.uid);
      const role = (u?.role ?? null) as string | null;
      const org = (u?.organization ?? null) as string | null;
      return { id: Number.isNaN(id) ? null : id, role, org };
    } catch {
      return { id: null, role: null, org: null };
    }
  }

  refresh() {
    this.loading = true;

    const { id, role, org } = this.readUserFromLocalStorage();
    const isAdmin = id === 1 || role === 'ROLE_ADMIN';
    const isCA = role === 'ROLE_CA';
    const targetOrgNorm = this.normalizeOrg(org);

    // ako backend koristi flag da vrati sve za admina, prosledimo ga:
    this.api.list(isAdmin).subscribe({
      next: (res) => {
        let list = res;

        // CA vidi samo svoju organizaciju
        if (!isAdmin && isCA && targetOrgNorm) {
          list = res.filter(c => this.normalizeOrg(this.getOrgFromCert(c)) === targetOrgNorm);
        }

        this.items = list;
        this.loading = false;
      },
      error: _ => { this.loading = false; }
    });
  }

  revoke(serial: string) {
    const reason = this.revocationReasons[serial] || 'UNSPECIFIED';
    this.api.revoke(serial, reason).subscribe({
      next: () => {
        delete this.revocationReasons[serial];
        this.refresh();
      }
    });
  }

  download(id: number, which: 'p12' | 'jks') {
    const cert = this.items.find(x => x.id === id);
    if (cert && cert.revoked) {
      alert('Ovaj sertifikat je povučen i ne može se izvesti.');
      return;
    }
    const password = prompt(`Password for ${which.toUpperCase()} file:`);
    if (!password) return;

    this.api.download(id, which, password).subscribe((blob) => {
      const a = document.createElement('a');
      a.href = URL.createObjectURL(blob);
      a.download = which === 'p12' ? 'certificate.p12' : 'certificate.jks';
      a.click();
      URL.revokeObjectURL(a.href);
    });
  }

  canExport(c: CertificateDTO) {
    return !c.revoked;
  }
}
