import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { ModuleCreatedResponse, ModuleCreateRequest } from '../modules/module.model';

@Service()
export class ModuleService {
  private readonly http = inject(HttpClient);

  create(request: ModuleCreateRequest): Observable<ModuleCreatedResponse> {
    return this.http.post<ModuleCreatedResponse>('http://localhost:8080/modules', request);
  }

  createForCourse(id: string, request: ModuleCreateRequest): Observable<ModuleCreatedResponse> {
    return this.http.post<ModuleCreatedResponse>(`http://localhost:8080/courses/${id}/modules`, request);
  }
}
