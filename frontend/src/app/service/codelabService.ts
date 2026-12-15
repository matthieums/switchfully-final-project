import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';

export interface CodelabCreateRequest {
  name: string;
}

export interface CodelabCreatedResponse {
  id: number;
  name: string;
}

export interface CodelabResponse {
  id: number;
  name: string;
}

export interface CodelabUpdateRequest {
  name: string;
  subModuleIds: number[];
}

export interface LmsSubModuleSummaryResponse {
  subModuleId: number;
  name: string;
}

export interface CodelabDetailResponse {
  id: number;
  name: string;
  description: string | null;
  subModules: LmsSubModuleSummaryResponse[];
}
export interface OverviewLmsSubModuleResponse {
  id: number;
  name: string;
}

export interface ListOverviewLmsSubModulesResponse {
  subModules: OverviewLmsSubModuleResponse[];
}

export interface LmsCodelabCommentCreateRequest {
  message: string;
}

export interface LmsCodelabCommentResponse {
  id: number;
  comment: string;
  createdAt: string;
}

@Injectable({ providedIn: 'root' })
export class CodelabService {
  private http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/codelabs';

  getAll(): Observable<CodelabResponse[]> {
    return this.http.get<CodelabResponse[]>(this.baseUrl);
  }

  getById(id: number): Observable<CodelabDetailResponse> {
    return this.http.get<CodelabDetailResponse>(`${this.baseUrl}/${id}`);
  }

  create(request: CodelabCreateRequest): Observable<CodelabCreatedResponse> {
    return this.http.post<CodelabCreatedResponse>(this.baseUrl, request);
  }

  update(id: number, request: CodelabUpdateRequest): Observable<CodelabDetailResponse> {
    return this.http.put<CodelabDetailResponse>(`${this.baseUrl}/${id}`, request);
  }

  getAllSubModules(): Observable<LmsSubModuleSummaryResponse[]> {
    // Note: Verify if @GetMapping("/submodules") is on LmsCodelabController (meaning /codelabs/submodules)
    // or on a root controller (meaning /submodules)
    return this.http
      .get<ListOverviewLmsSubModulesResponse>('http://localhost:8080/submodules')
      .pipe(
        map((response) =>
          response.subModules.map((sm) => ({
            subModuleId: sm.id,
            name: sm.name,
          })),
        ),
      );
  }
  ///codelabs/{codelabId}/comments
  getComments(codelabId: number): Observable<LmsCodelabCommentResponse[]> {
    return this.http.get<LmsCodelabCommentResponse[]>(`${this.baseUrl}/${codelabId}/comments`);
  }

  createComment(
    codelabId: number,
    request: LmsCodelabCommentCreateRequest,
  ): Observable<LmsCodelabCommentResponse> {
    return this.http.post<LmsCodelabCommentResponse>(
      `${this.baseUrl}/${codelabId}/comments`,
      request,
    );
  }

  getAllCodelabs(): Observable<CodelabResponse[]> {
    return this.http.get<CodelabResponse[]>(`${this.baseUrl}`);
  };
}
