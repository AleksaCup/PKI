import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Template } from '../models/certificate-template';
import { CreateTemplateDTO } from '../dto/create-template.dto';


@Injectable({ providedIn: 'root' })
export class TemplateService {

  private readonly base = `${environment.apiUrl}/templates`;

  constructor(private http: HttpClient) {}

  create(dto: CreateTemplateDTO) {
    return this.http.post<Template>(`${this.base}`, dto);
  }

  getForIssuer(serial: string) {
    return this.http.get<Template[]>(`${this.base}/issuer/${serial}`);
  }

  getMy() {
    return this.http.get<Template[]>(`${this.base}/my`);
  }

  delete(id: number) {
    return this.http.delete(`${this.base}/${id}`);
  }
}
