import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';
import { CertificateDTO } from '../dto/certificate.dto';

export interface CreateCaUserDTO {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  organization: string;
}

export interface CaUser {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  organization: string;
  role: string;
  enabled: boolean;
}

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly adminBase = `${environment.apiUrl}/admin`;

  constructor(private http: HttpClient) {}

  createCaUser(dto: CreateCaUserDTO) {
    return this.http.post<CaUser>(`${this.adminBase}/users/ca`, dto);
  }

  listCaUsers(): Observable<CaUser[]> {
    return this.http.get<CaUser[]>(`${this.adminBase}/users/ca`);
  }

  /** Admin: svi sertifikati */
  listAllCertificates(): Observable<CertificateDTO[]> {
    return this.http.get<CertificateDTO[]>(`${this.adminBase}/certificates`);
  }

  /** Admin: sertifikati za usera */
  getUserCertificates(userId: number): Observable<CertificateDTO[]> {
    return this.http.get<CertificateDTO[]>(`${this.adminBase}/users/${userId}/certificates`);
  }
}
