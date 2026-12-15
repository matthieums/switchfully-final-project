import {inject, Injectable} from '@angular/core';
import { HttpClient } from '@angular/common/http';
import {
  ListSubmoduleOverview,
  CreateSubmoduleRequest,
  CreateSubmoduleResponse,
  UpdateSubmoduleRequest,
  UpdateSubmoduleResponse,
  SubmoduleIncludeCodelabsResponse,
  SubmoduleOverview,
  ListSubmodule,
} from '../submodules/submodule.model';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class SubmoduleService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080';

  getSubmoduleOverviews(moduleId: number): Observable<ListSubmoduleOverview> {
    return this.http.get<ListSubmoduleOverview>(`${this.baseUrl}/modules/${moduleId}/submodules`);
  }

  getAll(): Observable<ListSubmodule> {
    return this.http.get<ListSubmodule>(`${this.baseUrl}/submodules`);
  }

  getIncludeCodelabs(submoduleId: number): Observable<SubmoduleIncludeCodelabsResponse> {
    return this.http.get<SubmoduleIncludeCodelabsResponse>(
      `${this.baseUrl}/submodules/${submoduleId}`,
    );
  }

  createForModule(moduleId: number, request: CreateSubmoduleRequest) {
    return this.http.post<CreateSubmoduleResponse>(
      `${this.baseUrl}/modules/${moduleId}/submodules`,
      request,
    );
  }

  create(request: CreateSubmoduleRequest) {
    return this.http.post<SubmoduleOverview>(`${this.baseUrl}/submodules`, request);
  }

  updateSubmodule(submoduleId: number, request: UpdateSubmoduleRequest) {
    return this.http.put<UpdateSubmoduleResponse>(
      `${this.baseUrl}/submodules/${submoduleId}`,
      request,
    );
  }

  removeSubModule(submoduleId: number, codelabId: number) {
    return this.http.delete(`${this.baseUrl}/submodules/${submoduleId}/codelabs/${codelabId}`);
  }

  addSubModule(submoduleId: number, codelabId: number) {
    return this.http.put(
      `http://localhost:8080/submodules/${submoduleId}/codelabs/${codelabId}`,
      null,
    );
  }
}
