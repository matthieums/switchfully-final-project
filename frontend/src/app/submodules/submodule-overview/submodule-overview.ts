import { Component, computed, inject, input, numberAttribute, signal } from '@angular/core';
import { Location } from '@angular/common';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { firstValueFrom, of, switchMap } from 'rxjs';
import { SubmoduleService } from '../../service/submoduleService';
import { ModuleService } from '../../service/module-service';
import { CourseService } from '../../service/courseService';
import { CodelabService } from '../../service/codelabService';
import { ToastService } from '../../service/toastService';
import { optionalNumber } from '../../shared/route-params';
import { Breadcrumb, BreadcrumbItem } from '../../breadcrumb/breadcrumb';
import { AddExistingModal } from '../../shared/add-existing-modal/add-existing-modal';

@Component({
  imports: [RouterLink, Breadcrumb, AddExistingModal],
  selector: 'app-submodule-overview',
  styleUrl: './submodule-overview.scss',
  templateUrl: './submodule-overview.html',
})
export class SubmoduleOverview {
  private readonly submoduleService = inject(SubmoduleService);
  private readonly moduleService = inject(ModuleService);
  private readonly courseService = inject(CourseService);
  private readonly codelabService = inject(CodelabService);
  private readonly toastService = inject(ToastService);
  private readonly location = inject(Location);

  readonly submoduleId = input.required({ transform: numberAttribute });
  readonly moduleId = input(undefined, { transform: optionalNumber });
  readonly courseId = input(undefined, { transform: optionalNumber });

  submodule = rxResource({
    params: () => this.submoduleId(),
    stream: ({ params }) => this.submoduleService.getIncludeCodelabs(params),
  });

  private readonly parentModule = rxResource({
    params: () => this.moduleId(),
    stream: ({ params }) => (params ? this.moduleService.getIncludeSubModules(params) : of(null)),
  });

  private readonly course = rxResource({
    params: () => this.courseId(),
    stream: ({ params }) => (params ? this.courseService.getById(params) : of(null)),
  });

  // Add & Remove Codelab state
  protected readonly showAddModal = signal(false);
  protected readonly removingId = signal<number | null>(null);

  protected readonly allCodelabs = rxResource({
    stream: () => this.codelabService.getAll(),
  });

  protected readonly availableCodelabs = computed(() => {
    const assignedIds = new Set((this.submodule.value()?.codelabs ?? []).map((c) => c.id));
    return (this.allCodelabs.value() ?? []).filter((c) => !assignedIds.has(c.id));
  });

  protected readonly addCodelabToSubmodule = (codelabId: number) =>
    this.codelabService.getById(codelabId).pipe(
      switchMap((codelab) => {
        const existingSubIds = codelab.subModules.map((sm) => sm.subModuleId);
        const updatedSubIds = Array.from(new Set([...existingSubIds, this.submoduleId()]));

        return this.codelabService.update(codelabId, {
          name: codelab.name,
          subModuleIds: updatedSubIds,
        });
      }),
    );

  protected async removeCodelab(codelabId: number, codelabName: string): Promise<void> {
    this.removingId.set(codelabId);
    try {
      const codelab = await firstValueFrom(this.codelabService.getById(codelabId));
      const updatedSubIds = codelab.subModules
        .map((sm) => sm.subModuleId)
        .filter((id) => id !== this.submoduleId());

      await firstValueFrom(
        this.codelabService.update(codelabId, {
          name: codelab.name,
          subModuleIds: updatedSubIds,
        }),
      );

      this.toastService.success(`Removed "${codelabName}" from sub-module.`);
      this.submodule.reload();
    } catch (error) {
      this.toastService.error(`Failed to remove "${codelabName}".`);
    } finally {
      this.removingId.set(null);
    }
  }

  // Navigation
  readonly hasQueryParams = computed(() => Boolean(this.courseId() || this.moduleId()));

  readonly breadcrumbs = computed<BreadcrumbItem[]>(() => {
    const items: BreadcrumbItem[] = [
      { label: 'Courses', link: ['/dashboard'], queryParams: { tab: 'courses' } },
    ];

    const c = this.course.value();
    const cId = this.courseId();
    if (c && cId) {
      items.push({ label: c.name, link: ['/courses', cId] });
    }

    const m = this.parentModule.value();
    const mId = this.moduleId();
    if (m && mId) {
      items.push({
        label: m.name,
        link: ['/modules', mId],
        queryParams: cId ? { courseId: cId } : undefined,
      });
    }

    const s = this.submodule.value();
    if (s) {
      items.push({ label: s.name });
    }

    return items;
  });

  goBack(): void {
    this.location.back();
  }
}
