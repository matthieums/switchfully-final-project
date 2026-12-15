import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map, catchError, throwError, of } from 'rxjs';
import { ModuleResponse } from '../modules/module.model'
import { ClassSummary } from '../model/ClassSummary';
import { CourseDetails } from '../model/CourseDetails';

export interface CourseRequest {
  name: string;
}

export interface CourseResponse {
  id: number;
  name: string;
}

export interface CourseWithModulesResponse {
  id: number;
  name: string;
  modules: ModuleResponse[];
}

@Injectable({ providedIn: 'root' })
export class CourseService {
  private http = inject(HttpClient);
  private base = 'http://localhost:8080/courses';
  create(request: CourseRequest): Observable<CourseResponse> {
    return this.http.post<CourseResponse>(`${this.base}`, request);
  }

  addModule(courseId: number, moduleId: number) {
    return this.http.put(`http://localhost:8080/courses/${courseId}/modules/${moduleId}`, null);
  };

  getById(id: number): Observable<CourseWithModulesResponse> {
    return this.http.get<CourseWithModulesResponse>(`${this.base}/${id}`);
  }

  update(id: number, request: CourseRequest): Observable<CourseResponse> {
    return this.http.put<CourseResponse>(`${this.base}/${id}`, request);
  }

  getAll(): Observable<CourseResponse[]> {
    return this.http.get<CourseResponse[]>(this.base);
  }

  // student: one course, exposed as a list of zero or one item
  getCourseOfCurrentStudent() {
    return this.http.get<CourseResponse | null>(`${this.base}/me`).pipe(
      map((course) => (course ? [course] : [])),
      catchError((e) => (e.status === 404 || e.status === 409 ? of([]) : throwError(() => e))),
    );
  }

  removeModule(courseId: number, moduleId: number){
    return this.http.delete(`http://localhost:8080/courses/${courseId}/modules/${moduleId}`);
  }

  getCourseDetails(id: number) {
    return this.http.get<CourseDetails>(`${this.base}/${id}/details`)
  }
}
