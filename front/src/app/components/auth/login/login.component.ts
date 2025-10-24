import { Component, OnInit, Inject, PLATFORM_ID } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule, FormGroup } from '@angular/forms';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { Router } from '@angular/router';
import { ApiService } from '../../../services/api.service';
import { routeForRole } from '../../../models/roles';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {
  loginForm: FormGroup;
  message: string | null = null;
  showPassword = false;

  private readonly isBrowser: boolean;

  constructor(
    private fb: FormBuilder,
    private api: ApiService,
    private router: Router,
    @Inject(PLATFORM_ID) platformId: Object
  ) {
    this.isBrowser = isPlatformBrowser(platformId);

    // ✅ Inicijalizuj formu u konstruktoru da template ZATEKNE FormGroup
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    // ✅ Lokalni storage koristi samo u browseru (ne na serveru)
    if (this.isBrowser) {
      localStorage.clear();
    }
  }

  get f() { return this.loginForm.controls; }

  toggleShowPassword() { this.showPassword = !this.showPassword; }

  goToRegister() { this.router.navigate(['/register']); }

  onSubmit() {
    if (this.loginForm.invalid) return;

    this.api.login(this.loginForm.value).subscribe({
      next: (res) => {
        if (this.isBrowser) {
          localStorage.setItem('accessToken', res.accessToken);
          localStorage.setItem('refreshToken', res.refreshToken);
          localStorage.setItem('accessTokenExpiresAt', String(res.accessTokenExpiresAt));
          localStorage.setItem('refreshTokenExpiresAt', String(res.refreshTokenExpiresAt));
          localStorage.setItem('user', JSON.stringify(res.user));
        }

        const role = (res.user as any)?.role || '';
        const target = routeForRole(role);

        this.message = 'Logged in ✓';
        this.router.navigate([target]);
      },
      error: (err) => {
        const apiMsg = err?.error?.error;
        this.message =
          err.status === 403 ? 'Account not activated. Check your email.'
          : err.status === 401 ? 'Incorrect email or password.'
          : apiMsg || 'Server error';
      }
    });
  }
}
