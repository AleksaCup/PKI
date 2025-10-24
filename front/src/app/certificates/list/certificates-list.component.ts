
import { Component } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CertificateDTO } from '../../models/pki.models';
import { CertificateService } from '../certificate.service';
import {RouterLink} from '@angular/router';

@Component({
  selector: 'app-certificates-list',
  standalone: true,
  templateUrl: './certificates-list.component.html',
  imports: [CommonModule, DatePipe, FormsModule,RouterLink]
})
export class CertificatesListComponent {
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

  constructor(private api: CertificateService) {
    this.refresh();
  }

  refresh() {
    this.loading = true;
    this.api.list().subscribe({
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
    // opcionalno: zabrani export povučenih i ovde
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

  // helper za disable dugmadi exporta
  canExport(c: CertificateDTO) {
    return !c.revoked;
  }
}
