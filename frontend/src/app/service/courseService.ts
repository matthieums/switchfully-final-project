import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ModuleResponse } from '../modules/module.model'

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

  create(request: CourseRequest): Observable<CourseResponse> {
    return this.http.post<CourseResponse>('http://localhost:8080/courses', request);
  }

  getById(id: number): Observable<CourseWithModulesResponse> {
    return this.http.get<CourseWithModulesResponse>(`http://localhost:8080/courses/${id}`);
  }

  update(id: number, request: CourseRequest): Observable<CourseResponse> {
    return this.http.put<CourseResponse>(`http://localhost:8080/courses/${id}`, request);
  }
}
