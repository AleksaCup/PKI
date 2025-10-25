import { Component } from '@angular/core';
import { CertificateDTO } from '../../../models/pki.models';
import { AuthService } from '../../../services/auth.service';
import { CertificateService } from '../../../services/certificate.service';
import { CommonModule, DatePipe } from '@angular/common';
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
  
    // X.509 razlozi po specifikaciji (string vrednosti koje backend očekuje)
    allowedReasons = [
      'UNSPECIFIED',
      'KEY_COMPROMISE',
      'CA_COMPROMISE',
      'AFFILIATION_CHANGED',
      'SUPERSEDED',
      'CESSATION_OF_OPERATION',
      'CERTIFICATE_HOLD',
      'PRIVILEGE_WITHDRAWN',
      'AA_COMPROMISE'
    ];
  
    // pamti izbor razloga po serijskom broju
    revocationReasons: Record<string, string | undefined> = {};
  
    constructor(
      private api: CertificateService,
      private auth: AuthService
    ) {
      this.refresh();
    }
  
    refresh() {
      this.loading = true;
      const isAdmin = this.auth.role === 'ROLE_ADMIN';
      this.api.list(isAdmin).subscribe({
        next: (res) => { this.items = res; this.loading = false; },
        error: _ => this.loading = false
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
