import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';                     //  dodato
import { AdminService } from '../../services/admin.service';

@Component({
  selector: 'app-ca-users',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './ca-users.component.html',
  styleUrls: ['./ca-users.component.css']
})
export class CaUsersComponent implements OnInit {
  users: any[] = [];
  loading = true;
  error: string | null = null;

  constructor(
    private adminService: AdminService,
    private router: Router                                   //  dodato
  ) {}

  ngOnInit() {
    this.adminService.listCaUsers().subscribe({
      next: (data) => {
        this.users = data;
        this.loading = false;
      },
      error: (err) => {
        console.error(err);
        this.error = 'Failed to load CA users.';
        this.loading = false;
      }
    });
  }

  issueIntermediate(userId: number) {
  this.router.navigate(['/certificates/issue/intermediate'], {
    queryParams: { ownerId: userId }
  });
}

  //  izmenjena metoda
  assignCertificate(userId: number) {
    // vodi admina na formu za izdavanje END ENTITY sertifikata
    this.router.navigate(['/certificates/issue/end-entity'], {
      queryParams: { ownerId: userId }
    });
  }
}
