import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { AdminService, CreateCaUserDTO } from '../services/admin.service';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-admin-add-user',
  standalone: true, // ✅ važno
  imports: [CommonModule, ReactiveFormsModule], // ✅ dodato
  templateUrl: './admin-add-user.component.html',
  styleUrls: ['./admin-add-user.component.css']
})
export class AdminAddUserComponent {
  addUserForm: FormGroup;
  message: string | null = null;
  error: string | null = null;
  loading = false;

  constructor(
    private fb: FormBuilder,
    private adminService: AdminService,
    private router: Router
  ) {
    this.addUserForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      organization: ['', Validators.required]
    });
  }

  onSubmit(): void {
    if (this.addUserForm.invalid) {
      this.error = 'Please fill all fields correctly.';
      return;
    }

    this.loading = true;
    this.error = null;
    this.message = null;

    const dto: CreateCaUserDTO = this.addUserForm.value;

    this.adminService.createCaUser(dto).subscribe({
      next: () => {
        this.message = 'CA user created successfully!';
        this.loading = false;
        setTimeout(() => this.router.navigate(['/dashboard/admin']), 2000);
      },
      error: (err) => {
        this.loading = false;
        this.error = err.error?.message || 'Failed to create CA user.';
      }
    });
  }
}
