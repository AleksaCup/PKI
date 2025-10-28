import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterModule } from '@angular/router';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-ca-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, RouterLink],
  templateUrl: './ca-dashboard.component.html',
  styleUrls: ['./ca-dashboard.component.css']
})
export class CaDashboardComponent {

  constructor(
    private auth: AuthService, private router: Router) {}

  logout() {
    this.auth.logout();
  }
}
