import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';
import { CertificateDTO, RootIssueRequest, ChildIssueRequest } from '../models/pki.models';

@Injectable({ providedIn: 'root' })
export class CertificateService {
  private readonly base = `${environment.apiUrl}/certificates`;

  constructor(private http: HttpClient) {}

  list(): Observable<CertificateDTO[]> {
    return this.http.get<CertificateDTO[]>(this.base);
  }

  issueRoot(req: RootIssueRequest): Observable<CertificateDTO> {
    return this.http.post<CertificateDTO>(`${this.base}/root`, req);
  }

  issueChild(req: ChildIssueRequest): Observable<CertificateDTO> {
    return this.http.post<CertificateDTO>(`${this.base}/issue`, req);
  }

  revoke(serial: string, reason?: string): Observable<void> {
    const params = reason ? { reason } : undefined;
    return this.http.post<void>(`${this.base}/revoke/${encodeURIComponent(serial)}`, null, { params });
  }

  download(certId: number, which: 'p12' | 'jks', password: string): Observable<Blob> {
    const url = `${this.base}/download/${which}/${certId}`;
    return this.http.get(url, { params: { password }, responseType: 'blob' });
  }
}
