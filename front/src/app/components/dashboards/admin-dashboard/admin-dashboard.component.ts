import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true, // obavezno
  imports: [CommonModule, RouterModule], //dodaj RouterModule da bi radio routerLink
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent { 
  constructor(private auth: AuthService) {}
  logout() {
    this.auth.logout();
  }
}
