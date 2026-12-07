import { inject, Service, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface UserInfo {
  id: string;
  firstname: string;
  lastname: string;
  displayName: string;
  email: string;
  lmsClassName: string;
}

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private http = inject(HttpClient);

  getUserInfo() {
    return this.http.get<UserInfo>('http://localhost:8080/students/me');
  }
}
