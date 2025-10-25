import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ApiService } from '../../../services/api.service';

@Component({
  selector: 'app-confirm',
  templateUrl: './confirm.component.html'
})
export class ConfirmComponent implements OnInit {
  message = 'Confirming...';

  constructor(private route: ActivatedRoute, private api: ApiService) {}

  ngOnInit(): void {
    const token = this.route.snapshot.queryParamMap.get('token');
    if (token) {
      this.api.confirm(token).subscribe({
        next: res => this.message = res,
        error: err => this.message = err.error || 'Invalid or expired token'
      });
    } else {
      this.message = 'Token is missing';
    }
  }
}
