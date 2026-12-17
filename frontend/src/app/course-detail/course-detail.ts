import { Component, computed, inject, input, numberAttribute, signal } from '@angular/core';
import { CourseService } from '../service/courseService';
import { ModuleService } from '../service/module-service';
import { RouterLink } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';
import { AddExistingModal } from '../shared/add-existing-modal/add-existing-modal';
import { firstValueFrom } from 'rxjs';
import { Location } from '@angular/common';

@Component({
  imports: [RouterLink, AddExistingModal],
  selector: 'app-course-detail',
  styleUrl: './course-detail.scss',
  templateUrl: './course-detail.html',
})
export class CourseDetail {
  private courseService = inject(CourseService);
  private moduleService = inject(ModuleService);
  readonly courseId = input.required({ transform: numberAttribute });
  protected readonly removingId = signal<number | null>(null);
  protected readonly removeError = signal<string | null>(null);
  private readonly location = inject(Location);

  protected readonly course = rxResource({
    params: () => this.courseId(),
    stream: ({ params }) => this.courseService.getById(params),
  });

  protected readonly allModules = rxResource({
    stream: () => this.moduleService.getAll(),
  });

  sortedModules = computed(() =>
    [...(this.course.value()?.modules ?? [])].sort((a, b) => a.id - b.id),
  );

  // all modules that are not in this course yet
  protected readonly availableModules = computed(() => {
    const assignedIds = new Set((this.course.value()?.modules ?? []).map((m) => m.id));
    return (this.allModules.value() ?? []).filter((m) => !assignedIds.has(m.id));
  });

  protected readonly showAddModal = signal(false);

  protected readonly addModuleToCourse = (moduleId: number) =>
    this.courseService.addModule(this.courseId(), moduleId);

  protected async removeModule(moduleId: number, moduleName: string) {
    this.removingId.set(moduleId);
    this.removeError.set(null);

    try {
      await firstValueFrom(this.courseService.removeModule(this.courseId(), moduleId));
      this.course.reload();
    } catch {
      this.removeError.set(`Could not remove "${moduleName}" from this course.`);
    } finally {
      this.removingId.set(null);
    }
  }

  goBack(): void {
    this.location.back();
  }
}
