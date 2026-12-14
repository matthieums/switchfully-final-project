import { inject, Service, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CoachDetails } from '../model/CoachDetails';
import { StudentDetails } from '../model/StudentDetails';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private http = inject(HttpClient);
  private base = 'http://localhost:8080';

  getStudent(id: number | null) {
    return this.http.get<StudentDetails>(`${this.base}/students/${id ?? 'me'}`);
  }

  getCoach(id: number | null) {
    return this.http.get<CoachDetails>(`${this.base}/coaches/${id ?? 'me'}`);
  }

  switchMyClass(classId: number) {
    return this.http.put<StudentDetails>(`${this.base}/students/me/class`, { classId });
  }
}
