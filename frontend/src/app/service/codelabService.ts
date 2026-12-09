import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CodelabCreateRequest {
  name: string;
}

export interface CodelabCreatedResponse {
  id: number;
  name: string;
}

export interface CodelabUpdateRequest {
  name: string;
}

export interface CodelabUpdatedResponse {
  id: number;
  name: string;
}

@Injectable({ providedIn: 'root' })
export class CodelabService {
  private http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/codelabs';

  create(request: CodelabCreateRequest): Observable<CodelabCreatedResponse> {
    return this.http.post<CodelabCreatedResponse>(this.baseUrl, request);
  }

  update(id: number, request: CodelabUpdateRequest): Observable<CodelabUpdatedResponse> {
    return this.http.put<CodelabUpdatedResponse>(`${this.baseUrl}/${id}`, request);
  }
}
