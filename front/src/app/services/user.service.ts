import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';
import { UserDTO } from '../dto/user.dto';

@Injectable({ providedIn: 'root' })
export class UserService {

  private readonly API = `${environment.apiUrl}/admin`;

  constructor(private http: HttpClient) {}

  getAllUsers(): Observable<UserDTO[]> {
    return this.http.get<UserDTO[]>(`${this.API}/users`);
  }

  getUsersByOrganization(org: string): Observable<UserDTO[]> {
    return this.http.get<UserDTO[]>(`${this.API}/users/organization/${org}`);
  }
}

