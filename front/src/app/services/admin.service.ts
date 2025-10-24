import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CreateCaUserDTO {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  organization: string;
}

@Injectable({ providedIn: 'root' })
export class AdminService {
  private baseUrl = 'https://localhost:8443/api/admin';

  constructor(private http: HttpClient) {}

  // POST /api/admin/users/ca
  createCaUser(dto: CreateCaUserDTO): Observable<any> {
    return this.http.post(`${this.baseUrl}/users/ca`, dto);
  }

  // GET /api/admin/users/ca
  getAllCaUsers(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/users/ca`);
  }
}
