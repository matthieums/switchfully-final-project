import {inject, Injectable} from '@angular/core';
import { HttpClient } from '@angular/common/http';
import {
  ListSubmoduleOverview,
  CreateSubmoduleRequest,
  CreateSubmoduleResponse,
  UpdateSubmoduleRequest,
  UpdateSubmoduleResponse,
} from './submodule.model';

@Injectable({
  providedIn: 'root'
})

export class SubmoduleService {

  private http = inject(HttpClient);

  private baseUrl = 'http://localhost:8080';


  getSubmoduleOverviews() {
    return this.http.get<ListSubmoduleOverview>(`${this.baseUrl}/submodules/overview`);
  }

  createSubmodule(moduleId: number, request: CreateSubmoduleRequest) {
    return this.http.post<CreateSubmoduleResponse>(`${this.baseUrl}/modules/${moduleId}/submodules`, request);
  }

  updateSubmodule(submoduleId: number, request: UpdateSubmoduleRequest) {
    return this.http.put<UpdateSubmoduleResponse>(
      `${this.baseUrl}/submodules/${submoduleId}`,
      request
    );
  }




}
