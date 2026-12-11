import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { LmsTableOfContentsResponse } from './progress.model';

@Injectable({
  providedIn: 'root',
})
export class ProgressService {
  private http = inject(HttpClient);

  getTableOfContents(courseId: number) {
    return this.http.get<LmsTableOfContentsResponse>(
      `http://localhost:8080/courses/${courseId}/toc`,
    );
  }
}
