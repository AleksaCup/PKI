import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CertificateDTO } from '../dto/certificate.dto';
import { RootIssueRequest } from '../models/root-issue-request';
import { ChildIssueRequest } from '../models/child-issue-request';
import { CsrIssueRequest } from '../models/csr-issue-request';


@Injectable({ providedIn: 'root' })
export class CertificateService {
  private readonly base = `${environment.apiUrl}/certificates`; // /api/certificates
  private readonly adminBase = `${environment.apiUrl}/admin`;   // /api/admin

  constructor(private http: HttpClient) {}

  /** Lista svih sertifikata (ako je admin — koristi admin endpoint) */
  list(isAdmin: boolean = false): Observable<CertificateDTO[]> {
    const url = isAdmin ? `${this.adminBase}/certificates` : this.base;
    return this.http.get<CertificateDTO[]>(url);
  }

  /** Izdavanje ROOT sertifikata */
  issueRoot(req: RootIssueRequest): Observable<CertificateDTO> {
    return this.http.post<CertificateDTO>(`${this.base}/root`, req);
  }

  /** Izdavanje INTERMEDIATE ili END_ENTITY sertifikata */
  issueChild(req: ChildIssueRequest): Observable<CertificateDTO> {
    return this.http.post<CertificateDTO>(`${this.base}/child`, req);
  }

  listIssuersForUser(): Observable<CertificateDTO[]> {
    return this.http.get<CertificateDTO[]>(`${this.base}/issuers`);
  }

  /** Povlačenje (revocation) sertifikata */
  revoke(serial: string, reason?: string): Observable<void> {
    const params = reason ? { reason } : undefined;
    // encodeURIComponent zbog heks serijskog broja
    return this.http.post<void>(`${this.base}/revoke/${encodeURIComponent(serial)}`, null, { params });
  }

  /** Preuzimanje keystore fajla (p12 ili jks) */
  download(certId: number, which: 'p12' | 'jks', password: string): Observable<Blob> {
    const url = `${this.base}/download/${which}/${certId}`;
    return this.http.get(url, { params: { password }, responseType: 'blob' });
  }

  /** (Admin) – svi sertifikati za konkretnog korisnika */
  getUserCertificates(userId: number): Observable<CertificateDTO[]> {
    return this.http.get<CertificateDTO[]>(`${this.adminBase}/users/${userId}/certificates`);
  }

  issueFromCSR(req: CsrIssueRequest): Observable<CertificateDTO> {
      return this.http.post<CertificateDTO>(`${this.base}/csr`, req);
    }

  getMyCertificates(): Observable<CertificateDTO[]> {
    return this.http.get<CertificateDTO[]>(`${this.base}/my`);
  }
}
