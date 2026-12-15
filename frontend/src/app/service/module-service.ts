import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import {
  ModuleCreatedResponse,
  ModuleCreateRequest,
  ModuleRequest,
  ModuleResponse,
  ModuleWithSubModulesResponse,
} from '../modules/module.model';

@Service()
export class ModuleService {
  private readonly http = inject(HttpClient);

  create(request: ModuleCreateRequest): Observable<ModuleCreatedResponse> {
    return this.http.post<ModuleCreatedResponse>('http://localhost:8080/modules', request);
  }

  createForCourse(id: number, request: ModuleCreateRequest): Observable<ModuleCreatedResponse> {
    return this.http.post<ModuleCreatedResponse>(
      `http://localhost:8080/courses/${id}/modules`,
      request,
    );
  }

  getIncludeSubModules(id: number): Observable<ModuleWithSubModulesResponse> {
    return this.http.get<ModuleWithSubModulesResponse>(`http://localhost:8080/modules/${id}`);
  }

  update(id: number, request: ModuleRequest): Observable<ModuleResponse> {
    return this.http.put<ModuleResponse>(`http://localhost:8080/modules/${id}`, request);
  }

  getAll(): Observable<ModuleResponse[]> {
    return this.http.get<ModuleResponse[]>(`http://localhost:8080/modules`);
  }

  addSubModule(moduleId: number, submoduleId: number) {
    return this.http.put(
      `http://localhost:8080/modules/${moduleId}/submodules/${submoduleId}`,
      null,
    );
  }

  removeSubModule(moduleId: number, submoduleId: number) {
    return this.http.delete(`http://localhost:8080/modules/${moduleId}/submodules/${submoduleId}`);
  }
}
