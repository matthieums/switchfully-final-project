import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ClassDetailsModel } from '../model/ClassDetailsModel';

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

  get(id: number): Observable<ClassDetailsModel> {
    return this.http.get<ClassDetailsModel>(`http://localhost:8080/class/${id}`);
  }
}
