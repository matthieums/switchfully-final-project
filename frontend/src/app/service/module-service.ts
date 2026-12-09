import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ClassCreatedResponse, ClassCreateRequest } from './classService';

@Service()
export class ModuleService {
  private readonly http = inject(HttpClient);

  create(request: ModuleCreateRequest): Observable<ModuleCreatedResponse> {
    return this.http.post<ModuleCreatedResponse>('http://localhost:8080/modules', request);
  }
}
