import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ClassDetails } from '../model/ClassDetails';
import { ClassSummary } from '../model/ClassSummary';

export interface ClassCreateRequest {
  name: string;
  courseId: number | null;
}

export interface ClassCreatedResponse {
  id: number;
  name: string;
}

@Injectable({ providedIn: 'root' })
export class ClassService {
  private http = inject(HttpClient);

  create(request: ClassCreateRequest): Observable<ClassCreatedResponse> {
    return this.http.post<ClassCreatedResponse>('http://localhost:8080/class', request);
  }

  get(id: number): Observable<ClassDetails> {
    return this.http.get<ClassDetails>(`http://localhost:8080/class/${id}`);
  }

  getMyClasses(): Observable<ClassSummary[]> {
    return this.http.get<ClassSummary[]>(`http://localhost:8080/class`);
  }

  getAvailableClasses(): Observable<ClassSummary[]> {
    return this.http.get<ClassSummary[]>('http://localhost:8080/class/available');
  }

  assignCourse(classId: number, courseId: number) {
    return this.http.put(`http://localhost:8080/class/${classId}/courses/${courseId}`, null);
  }
}
