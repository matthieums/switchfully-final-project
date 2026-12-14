import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { ProgressService } from '../progressService';
import { JsonPipe } from '@angular/common';
import { TableOfContents } from '../table-of-contents/table-of-contents';
import { LmsTableOfContentsSubModuleResponse } from '../progress.model';

@Component({
  imports: [JsonPipe, TableOfContents],
  selector: 'app-progress-overview',
  styleUrl: './progress-overview.scss',
  templateUrl: './progress-overview.html',
})
export class ProgressOverview {
  private progressService = inject(ProgressService);

  selectedSubModule = signal<LmsTableOfContentsSubModuleResponse | null>(null);

  courseId = 1;

  tocResource = rxResource({
    stream: () => this.progressService.getTableOfContents(this.courseId),
  });
}
