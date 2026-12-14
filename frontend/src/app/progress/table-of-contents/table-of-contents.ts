import { Component, computed, input, output, signal } from '@angular/core';
import {
  LmsTableOfContentsResponse,
  LmsTableOfContentsSubModuleResponse,
  ProgressCounts,
} from '../progress.model';

@Component({
  selector: 'app-table-of-contents',
  imports: [],
  templateUrl: './table-of-contents.html',
  styleUrl: './table-of-contents.scss',
})
export class TableOfContents {
  toc = input.required<LmsTableOfContentsResponse>();

  selectedId = input<number | null>(null);
  subModuleSelected = output<LmsTableOfContentsSubModuleResponse>();

  hideCompleted = signal(false);

  visibleModules = computed(() => {
    const modules = this.toc().modules;

    if (!this.hideCompleted()) {
      return modules;
    }

    return modules
      .filter((module) => !this.isCompleted(module.progressCounts))
      .map((module) => ({
        ...module,
        subModules: module.subModules.filter(
          (subModule) => !this.isCompleted(subModule.progressCounts),
        ),
      }));
  });

  isCompleted(progress: ProgressCounts): boolean {
    return progress.completedCodelabs === progress.totalCodelabs;
  }

  percentage(progress: ProgressCounts): number {
    if (progress.totalCodelabs === 0) {
      return 100;
    }

    return Math.round((progress.completedCodelabs / progress.totalCodelabs) * 100);
  }
}
