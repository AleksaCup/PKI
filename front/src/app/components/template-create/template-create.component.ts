import { Component, Inject, PLATFORM_ID } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, FormsModule } from '@angular/forms';
import { CreateTemplateDTO } from '../../dto/create-template.dto';
import { TemplateService } from '../../services/template.service';
import { CertificateService } from '../../services/certificate.service';
import { CertificateDTO } from '../../dto/certificate.dto';
import { Router } from '@angular/router';

@Component({
  selector: 'app-template-create',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './template-create.component.html',
  styleUrls: ['./template-create.component.css']
})
export class TemplateCreateComponent {

  form: FormGroup;
  submitting = false;

  issuers: CertificateDTO[] = [];
  currentOrg: string | null = null;
  currentUserId: number | null = null;
  currentRole: string | null = null;

  constructor(
    private fb: FormBuilder,
    private tplApi: TemplateService,
    private certApi: CertificateService,
    private router: Router,
    @Inject(PLATFORM_ID) private platformId: Object
  ) {

    this.form = this.fb.group({
      name: ['', Validators.required],
      issuerSerialNumber: ['', Validators.required],

      cnRegex: ['.*', Validators.required],
      sanRegex: ['.*'],

      ttlDays: [365, Validators.required],
      keyUsage: ['digitalSignature,keyCertSign', Validators.required],
      extendedKeyUsage: ['serverAuth,clientAuth']
    });

    // --- user from localStorage ---
    if (isPlatformBrowser(platformId)) {
      try {
        const raw = localStorage.getItem('user');
        if (raw) {
          const u = JSON.parse(raw);
          this.currentOrg = u?.organization ?? null;
          this.currentRole = u?.role ?? null;
          this.currentUserId = Number(u?.id) || null;
        }
      } catch {}
    }

    this.loadIssuers();
  }

  private loadIssuers() {
    this.certApi.list().subscribe(res => {
      let list = res.filter(x =>
        (x.type === 'ROOT' || x.type === 'INTERMEDIATE') &&
        !x.revoked
      );

      if (this.currentRole === 'ROLE_CA' && this.currentOrg) {
        const orgNorm = this.currentOrg.toLowerCase();
        list = list.filter(x => (x.organization || '').toLowerCase() === orgNorm);
      }

      this.issuers = list;
    });
  }


  submit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const v: CreateTemplateDTO = {
      name: this.form.value.name,
      issuerSerialNumber: this.form.value.issuerSerialNumber,
      cnRegex: this.form.value.cnRegex,
      sanRegex: this.form.value.sanRegex,
      ttlDays: this.form.value.ttlDays,
      keyUsage: String(this.form.value.keyUsage)
        .split(',')
        .map(s => s.trim())
        .filter(s => !!s),
      extendedKeyUsage: String(this.form.value.extendedKeyUsage)
        .split(',')
        .map(s => s.trim())
        .filter(s => !!s),
    };

    this.submitting = true;
    this.tplApi.create(v).subscribe({
      next: () => {
        alert('Template created successfully.');
        this.router.navigate(['/templates']);
      },
      error: err => {
        alert('Error: ' + (err.error?.message || err.statusText));
      }
    }).add(() => this.submitting = false);
  }
}
