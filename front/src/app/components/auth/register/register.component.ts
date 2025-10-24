import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import { Subscription } from 'rxjs';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { ApiService } from '../../../services/api.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent implements OnInit, OnDestroy {
  registerForm!: FormGroup;
  message: string | null = null;

  showPassword = false;
  showConfirmPassword = false;

  strength = { score: 0, label: 'Very weak', percent: 0 };
  pwChecks = { length: false, upper: false, lower: false, number: false, special: false };

  private subs: Subscription = new Subscription();

  constructor(private fb: FormBuilder, private api: ApiService, private router: Router) {}

  ngOnInit(): void {
    this.registerForm = this.fb.group(
      {
        email: ['', [Validators.required, Validators.email]],
        password: ['', [Validators.required, this.passwordValidator.bind(this)]],
        confirmPassword: ['', Validators.required],
        firstName: ['', Validators.required],
        lastName: ['', Validators.required],
        organization: ['', Validators.required]
      },
      { validators: this.passwordsMatchValidator }
    );

    const pwSub = this.registerForm.get('password')?.valueChanges.subscribe(val => {
      this.updatePasswordStrength(val || '');
      this.registerForm.updateValueAndValidity({ onlySelf: false, emitEvent: false });
    });

    if (pwSub) this.subs.add(pwSub);
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  get f() {
    return this.registerForm.controls;
  }

  toggleShowPassword() { this.showPassword = !this.showPassword; }
  toggleShowConfirm() { this.showConfirmPassword = !this.showConfirmPassword; }

  onSubmit() {
    this.registerForm.markAllAsTouched();

    if (this.registerForm.invalid) {
      this.message = 'Please fix the errors above';
      return;
    }

    const payload = { ...this.registerForm.value };

    const sub = this.api.register(payload).subscribe({
      next: res => {
        this.message = res?.message || 'Registration successful';
        setTimeout(() => this.router.navigate(['/login']), 2000);
      },
      error: err => {
        this.message = err?.error?.error || err?.error?.message || 'Registration failed';
      }
    });

    this.subs.add(sub);
  }

  // Validator: password minimalni zahtevi
  passwordValidator(control: AbstractControl): ValidationErrors | null {
    const val = control.value || '';
    const checks = this.computeChecks(val);
    this.pwChecks = checks;
    const valid = Object.values(checks).every(v => v);
    return valid ? null : { minRequirements: true };
  }

  // Validator: password i confirmPassword moraju da se poklapaju
  passwordsMatchValidator(group: AbstractControl): ValidationErrors | null {
    const pw = group.get('password')?.value;
    const cpw = group.get('confirmPassword')?.value;
    if (!pw || !cpw) return null;
    return pw === cpw ? null : { passwordsMismatch: true };
  }

  private computeChecks(pw: string) {
    return {
      length: pw.length >= 8,
      upper: /[A-Z]/.test(pw),
      lower: /[a-z]/.test(pw),
      number: /[0-9]/.test(pw),
      special: /[!@#$%^&*()_\-+=\[\]{};:'",.<>\/\\|`~?]/.test(pw)
    };
  }

  private updatePasswordStrength(pw: string) {
    const checks = this.computeChecks(pw);
    this.pwChecks = checks;
    let score = Object.values(checks).filter(v => v).length;
    if (pw.length >= 12) score++;

    if (score <= 1) this.strength = { score: 0, label: 'Very weak', percent: 20 };
    else if (score === 2) this.strength = { score: 1, label: 'Weak', percent: 40 };
    else if (score === 3) this.strength = { score: 2, label: 'Medium', percent: 60 };
    else if (score === 4) this.strength = { score: 3, label: 'Strong', percent: 80 };
    else this.strength = { score: 4, label: 'Very strong', percent: 100 };
  }
}
