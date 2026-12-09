import { inject, Service, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Coach } from '../model/CoachModel';
import { ClassDetails } from '../model/ClassDetailsModel';
import { CoachDetails } from '../model/CoachDetails';
import { StudentDetails } from '../model/StudentDetails';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private http = inject(HttpClient);
  private base = 'http://localhost:8080';

  getMyStudentProfile() {
    return this.http.get<StudentDetails>(`${this.base}/students/me`);
  }

  getMyCoachProfile() {
    return this.http.get<CoachDetails>(`${this.base}/coaches/me`);
  }

  getStudentDetails(id: number) {
    return this.http.get<StudentDetails>(`${this.base}/students/${id}`);
  }

  getCoachDetails(id: number) {
    return this.http.get<CoachDetails>(`${this.base}/coaches/${id}`);
  }
}
