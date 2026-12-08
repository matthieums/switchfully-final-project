import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CourseRequest {
  name: string;
}

export interface CourseResponse {
  id: number;
  name: string;
}

@Injectable({ providedIn: 'root' })
export class CourseService {
  private http = inject(HttpClient);

  create(request: CourseRequest): Observable<CourseResponse> {
    return this.http.post<CourseResponse>('http://localhost:8080/courses', request);
  }

  getById(id: number): Observable<CourseResponse> {
    return this.http.get<CourseResponse>(`http://localhost:8080/courses/${id}`);
  }

  update(id: number, request: CourseRequest): Observable<CourseResponse> {
    return this.http.put<CourseResponse>(`http://localhost:8080/courses/${id}`, request);
  }
}
