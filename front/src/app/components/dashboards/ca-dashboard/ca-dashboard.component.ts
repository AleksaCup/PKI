import { Component } from '@angular/core';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-ca-dashboard',
  imports: [],
  templateUrl: './ca-dashboard.component.html',
  styleUrl: './ca-dashboard.component.css'
})
export class CaDashboardComponent {
  constructor(private auth: AuthService) {}
  logout() {
    this.auth.logout();
  }
}
