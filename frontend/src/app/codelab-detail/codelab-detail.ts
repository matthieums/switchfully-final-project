import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { required, maxLength, form, FormField, FormRoot } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';
import {
  CodelabService,
  CodelabDetailResponse,
  LmsSubModuleSummaryResponse,
} from '../service/codelabService';
import { ToastService } from '../service/toastService';

@Component({
  selector: 'app-codelab-detail',
  standalone: true,
  imports: [FormField, FormRoot],
  templateUrl: './codelab-detail.html',
  styleUrl: './codelab-detail.scss',
})
export class CodelabDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private codelabService = inject(CodelabService);
  private toastService = inject(ToastService);

  // Core data & mode signals
  protected readonly codelab = signal<CodelabDetailResponse | null>(null);
  protected readonly isEditing = signal<boolean>(false);
  protected readonly isEditingName = signal<boolean>(false);

  // Form & submodule signals (from your CodelabForm)
  protected readonly codelabModel = signal<{ name: string }>({ name: '' });
  protected readonly assignedSubModules = signal<LmsSubModuleSummaryResponse[]>([]);
  protected readonly allSubModules = signal<LmsSubModuleSummaryResponse[]>([]);
  protected readonly isAddingRow = signal<boolean>(false);
  protected readonly selectedNewSubModuleId = signal<number | null>(null);

  protected readonly availableSubModules = computed(() => {
    const assignedIds = new Set(this.assignedSubModules().map((sm) => sm.subModuleId));
    return this.allSubModules().filter((sm) => !assignedIds.has(sm.subModuleId));
  });

  // Switch between saved submodules (view mode) and draft submodules (edit mode)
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

            // Update local view state immediately without needing a page reload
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
