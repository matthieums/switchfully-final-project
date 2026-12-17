import { Component, inject, signal, computed, OnInit, input } from '@angular/core';
import { Location } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { rxResource } from '@angular/core/rxjs-interop';
import { required, maxLength, form, FormField, FormRoot } from '@angular/forms/signals';
import { firstValueFrom, of } from 'rxjs';
import {
  CodelabService,
  CodelabDetailResponse,
  LmsSubModuleSummaryResponse,
} from '../service/codelabService';
import { ToastService } from '../service/toastService';
import { SubmoduleService } from '../service/submoduleService';
import { ModuleService } from '../service/module-service';
import { CourseService } from '../service/courseService';
import { optionalNumber } from '../shared/route-params';
import { Breadcrumb, BreadcrumbItem } from '../breadcrumb/breadcrumb';

@Component({
  selector: 'app-codelab-detail',
  imports: [FormField, FormRoot, Breadcrumb, RouterLink],
  templateUrl: './codelab-detail.html',
  styleUrl: './codelab-detail.scss',
})
export class CodelabDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private location = inject(Location);
  private codelabService = inject(CodelabService);
  private toastService = inject(ToastService);
  private submoduleService = inject(SubmoduleService);
  private moduleService = inject(ModuleService);
  private courseService = inject(CourseService);

  readonly submoduleId = input(undefined, { transform: optionalNumber });
  readonly moduleId = input(undefined, { transform: optionalNumber });
  readonly courseId = input(undefined, { transform: optionalNumber });

  private readonly parentSubmodule = rxResource({
    params: () => this.submoduleId(),
    stream: ({ params }) => (params ? this.submoduleService.getIncludeCodelabs(params) : of(null)),
  });

  private readonly parentModule = rxResource({
    params: () => this.moduleId(),
    stream: ({ params }) => (params ? this.moduleService.getIncludeSubModules(params) : of(null)),
  });

  private readonly course = rxResource({
    params: () => this.courseId(),
    stream: ({ params }) => (params ? this.courseService.getById(params) : of(null)),
  });

  protected readonly codelab = signal<CodelabDetailResponse | null>(null);
  protected readonly isEditing = signal<boolean>(false);
  protected readonly isEditingName = signal<boolean>(false);

  //Navigation
  protected readonly hasQueryParams = computed(() =>
    Boolean(this.courseId() || this.moduleId() || this.submoduleId()),
  );

  protected readonly breadcrumbs = computed<BreadcrumbItem[]>(() => {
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

    const s = this.parentSubmodule.value();
    const sId = this.submoduleId();
    if (s && sId) {
      items.push({
        label: s.name,
        link: ['/submodules', sId],
        queryParams: {
          ...(cId ? { courseId: cId } : {}),
          ...(mId ? { moduleId: mId } : {}),
        },
      });
    }

    const lab = this.codelab();
    if (lab) {
      items.push({ label: lab.name });
    }

    return items;
  });

  protected readonly codelabModel = signal<{ name: string }>({ name: '' });
  protected readonly assignedSubModules = signal<LmsSubModuleSummaryResponse[]>([]);
  protected readonly allSubModules = signal<LmsSubModuleSummaryResponse[]>([]);
  protected readonly isAddingRow = signal<boolean>(false);
  protected readonly selectedNewSubModuleId = signal<number | null>(null);

  protected readonly availableSubModules = computed(() => {
    const assignedIds = new Set(this.assignedSubModules().map((sm) => sm.subModuleId));
    return this.allSubModules().filter((sm) => !assignedIds.has(sm.subModuleId));
  });

  protected readonly displayedSubModules = computed(() => {
    return this.isEditing() ? this.assignedSubModules() : (this.codelab()?.subModules ?? []);
  });

  codelabForm = form(
    this.codelabModel,
    (request) => {
      required(request.name, { message: 'You must enter a valid name.' });
      maxLength(request.name, 100, { message: 'Name must be at most 100 characters.' });
    },
    {
      submission: {
        action: async () => {
          const current = this.codelab();
          if (!current) return;

          const formValue = this.codelabModel();
          const updatedSubModules = this.assignedSubModules();

          try {
            await firstValueFrom(
              this.codelabService.update(current.id, {
                name: formValue.name,
                subModuleIds: updatedSubModules.map((sm) => sm.subModuleId),
              }),
            );

            this.codelab.set({
              ...current,
              name: formValue.name,
              subModules: updatedSubModules,
            });

            this.isEditing.set(false);
            this.isEditingName.set(false);
            this.isAddingRow.set(false);
            this.toastService.success('Codelab updated successfully.');
          } catch (error) {
            this.toastService.error('Something went wrong while saving the codelab.');
          }
        },
      },
    },
  );

  async ngOnInit(): Promise<void> {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const id = Number(idParam);
      try {
        const [detail, allSubs] = await Promise.all([
          firstValueFrom(this.codelabService.getById(id)),
          firstValueFrom(this.codelabService.getAllSubModules()),
        ]);

        this.codelab.set(detail);
        this.allSubModules.set(allSubs);
      } catch (error) {
        this.toastService.error('Failed to load codelab details.');
      }
    }
  }

  protected goBack(): void {
    this.location.back();
  }

  protected enterEditMode(): void {
    const current = this.codelab();
    if (!current) return;

    this.codelabModel.set({ name: current.name });
    this.assignedSubModules.set([...(current.subModules ?? [])]);
    this.isEditingName.set(false);
    this.isAddingRow.set(false);
    this.selectedNewSubModuleId.set(null);
    this.isEditing.set(true);
  }

  protected cancelEditMode(): void {
    this.isEditing.set(false);
    this.isEditingName.set(false);
    this.isAddingRow.set(false);
    this.selectedNewSubModuleId.set(null);
  }

  protected enableNameEdit(): void {
    this.isEditingName.set(true);
  }

  protected removeSubModule(subModuleId: number): void {
    this.assignedSubModules.update((list) => list.filter((sm) => sm.subModuleId !== subModuleId));
  }

  protected startAddingSubModule(): void {
    this.selectedNewSubModuleId.set(null);
    this.isAddingRow.set(true);
  }

  protected cancelAddingSubModule(): void {
    this.isAddingRow.set(false);
    this.selectedNewSubModuleId.set(null);
  }

  protected confirmAddSubModule(): void {
    const selectedId = this.selectedNewSubModuleId();
    if (selectedId === null) return;

    const alreadyExists = this.assignedSubModules().some((sm) => sm.subModuleId === selectedId);
    if (alreadyExists) return;

    const subModuleToAdd = this.allSubModules().find((sm) => sm.subModuleId === selectedId);

    if (subModuleToAdd) {
      this.assignedSubModules.update((list) => [...list, subModuleToAdd]);
    }

    this.isAddingRow.set(false);
    this.selectedNewSubModuleId.set(null);
  }
}
