import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterModule } from '@angular/router';
import { AuthService } from '../../../services/auth.service';
import { AdminService } from '../../../services/admin.service';
import { CertificateService } from '../../../services/certificate.service';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, RouterLink],
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit {
  stats = [
    { label: 'Total Certificates', value: '—' },
    { label: 'Active',             value: '—' },
    { label: 'Revoked',            value: '—' },
    { label: 'CA Users',           value: '—' },
  ];
  loading = true;

  constructor(
    private auth: AuthService,
    private adminApi: AdminService,
    private certApi: CertificateService,
    private router: Router
  ) {}

  ngOnInit(): void {
    window.scrollTo({top: 0, behavior: 'smooth'});
    forkJoin({
      certs: this.certApi.list(true),
      users: this.adminApi.listCaUsers()
    }).subscribe(({ certs, users }) => {
      const total   = certs.length;
      const revoked = certs.filter(c => c.revoked).length;
      const active  = total - revoked;
      const caCount = users.length;

      this.stats = [
        { label: 'Total Certificates', value: String(total) },
        { label: 'Active',             value: String(active) },
        { label: 'Revoked',            value: String(revoked) },
        { label: 'CA Users',           value: String(caCount) },
      ];
      this.loading = false;
    }, _ => this.loading = false);
  }

  logout() { this.auth.logout(); }
}
