import { Component, computed, inject, input, numberAttribute, signal } from '@angular/core';
import { Location } from '@angular/common';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { firstValueFrom, map, of } from 'rxjs';
import { ModuleService } from '../../service/module-service';
import { SubmoduleService } from '../../service/submoduleService';
import { CourseService } from '../../service/courseService';
import { optionalNumber } from '../../shared/route-params';
import { AddExistingModal } from '../../shared/add-existing-modal/add-existing-modal';
import { Breadcrumb, BreadcrumbItem } from '../../breadcrumb/breadcrumb';

@Component({
  imports: [RouterLink, AddExistingModal, Breadcrumb],
  selector: 'app-module-detail',
  styleUrl: './module-detail.scss',
  templateUrl: './module-detail.html',
})
export class ModuleDetail {
  private readonly moduleService = inject(ModuleService);
  private readonly submoduleService = inject(SubmoduleService);
  private readonly courseService = inject(CourseService);
  private readonly location = inject(Location);

  readonly moduleId = input.required({ transform: numberAttribute });
  readonly courseId = input(undefined, { transform: optionalNumber });
  protected readonly removingId = signal<number | null>(null);
  protected readonly removeError = signal<string | null>(null);

  module = rxResource({
    params: () => this.moduleId(),
    stream: ({ params }) => this.moduleService.getIncludeSubModules(params),
  });

  private readonly course = rxResource({
    params: () => this.courseId(),
    stream: ({ params }) => (params ? this.courseService.getById(params) : of(null)),
  });

  sortedSubmodules = computed(() =>
    [...(this.module.value()?.submodules ?? [])].sort((a, b) => a.subModuleId - b.subModuleId),
  );

  protected readonly allSubmodules = rxResource({
    stream: () => this.submoduleService.getAll().pipe(map((response) => response.subModules)),
  });

  protected readonly showAddModal = signal(false);

  protected readonly availableSubmodules = computed(() => {
    const assignedIds = new Set((this.module.value()?.submodules ?? []).map((s) => s.subModuleId));
    return (this.allSubmodules.value() ?? []).filter((s) => !assignedIds.has(s.id));
  });

  protected readonly addSubmoduleToModule = (submoduleId: number) =>
    this.moduleService.addSubModule(this.moduleId(), submoduleId);

  protected async removeSubModule(submoduleId: number, submoduleName: string) {
    this.removingId.set(submoduleId);
    this.removeError.set(null);

    try {
      await firstValueFrom(this.moduleService.removeSubModule(this.moduleId(), submoduleId));
      this.module.reload();
    } catch {
      this.removeError.set(`Could not remove "${submoduleName}" from this module.`);
    } finally {
      this.removingId.set(null);
    }
  }

  //Navigation
  readonly hasQueryParams = computed(() => Boolean(this.courseId()));

  readonly breadcrumbs = computed<BreadcrumbItem[]>(() => {
    const items: BreadcrumbItem[] = [
      { label: 'Courses', link: ['/dashboard'], queryParams: { tab: 'courses' } },
    ];

    const c = this.course.value();
    const cId = this.courseId();
    if (c && cId) {
      items.push({ label: c.name, link: ['/courses', cId] });
    }

    const m = this.module.value();
    if (m) {
      items.push({ label: m.name });
    }

    return items;
  });

  goBack(): void {
    this.location.back();
  }
}
