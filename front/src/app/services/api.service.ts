import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CertificateDTO } from '../dto/certificates.dto';
import { LoginResponse } from '../models/auth.models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly API = environment.apiUrl;
  private readonly baseUrl = `${this.API}/auth`;
  private readonly certUrl = `${this.API}/certificates`;

  constructor(private http: HttpClient) {}

  register(data: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/register`, data);
  }

  confirm(token: string): Observable<any> {
    return this.http.get(`${this.baseUrl}/confirm`, { params: { token } });
  }

  login(data: { email: string; password: string }): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.baseUrl}/login`, data);
  }

  refresh(refreshToken: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.baseUrl}/refresh`, { refreshToken });
  }

  // --- Certificates (ostaje tvoje) ---
  generateRoot(): Observable<string> {
    return this.http.post(`${this.certUrl}/root`, null, { responseType: 'text' as const });
  }

  generateCertificate(type: string, ownerName: string, validityDays: number, issuerId: number): Observable<string> {
    const params = new HttpParams()
      .set('type', type)
      .set('ownerName', ownerName)
      .set('validityDays', validityDays.toString())
      .set('issuerId', issuerId.toString());
    return this.http.post(`${this.certUrl}/issue`, null, { params, responseType: 'text' as const });
  }

  downloadCertificate(id: number, password: string): Observable<Blob> {
    const params = new HttpParams().set('password', password);
    return this.http.get(`${this.certUrl}/download/${id}`, { params, responseType: 'blob' });
  }

  getAllCertificates(): Observable<CertificateDTO[]> {
    return this.http.get<CertificateDTO[]>(this.certUrl);
  }
}
