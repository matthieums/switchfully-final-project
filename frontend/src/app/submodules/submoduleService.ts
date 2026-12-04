import { Service } from '@angular/core';

import {inject, Injectable} from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ListSubmoduleOverview } from './submodule.model';

@Injectable({
  providedIn: 'root'
})

@Service()
export class SubmoduleService {

  private http = inject(HttpClient);

  private baseUrl = 'http://localhost:8080/submodules';


  getSubmoduleOverviews() {
    return this.http.get<ListSubmoduleOverview[]>(`${this.baseUrl}/overview`);
  }


}
