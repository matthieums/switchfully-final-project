import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CourseCreateRequest {
  name: string;
}

export interface CourseCreatedResponse {
  id: number;
  name: string;
}

@Injectable({ providedIn: 'root' })
export class CourseService {
  private http = inject(HttpClient);

  create(request: CourseCreateRequest): Observable<CourseCreatedResponse> {
    return this.http.post<CourseCreatedResponse>('http://localhost:8080/courses', request);
  }

  getById(id: number): Observable<CourseCreatedResponse> {
    return this.http.get<CourseCreatedResponse>(`http://localhost:8080/courses/${id}`);
  }
}
