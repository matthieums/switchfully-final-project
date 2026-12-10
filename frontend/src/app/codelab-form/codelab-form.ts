import { Component, signal, inject, computed, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { required, maxLength, form, FormField, FormRoot } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';
import { CodelabService, LmsSubModuleSummaryResponse } from '../service/codelabService';
import { ToastService } from '../service/toastService';

@Component({
  imports: [FormField, FormRoot, RouterLink],
  selector: 'app-codelab-form',
  styleUrl: './codelab-form.scss',
  templateUrl: './codelab-form.html',
})
export class CodelabForm implements OnInit {
  private codelabService = inject(CodelabService);
  private toastService = inject(ToastService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  protected readonly codelabId = signal<number | null>(null);
  protected readonly isEditMode = computed(() => this.codelabId() !== null);

  protected readonly codelabModel = signal<{ name: string }>({ name: '' });

  protected readonly assignedSubModules = signal<LmsSubModuleSummaryResponse[]>([]);
  protected readonly allSubModules = signal<LmsSubModuleSummaryResponse[]>([]);
  protected readonly isAddingRow = signal<boolean>(false);
  protected readonly selectedNewSubModuleId = signal<number | null>(null);

  protected readonly availableSubModules = computed(() => {
    const assignedIds = new Set(this.assignedSubModules().map((sm) => sm.subModuleId));
    return this.allSubModules().filter((sm) => !assignedIds.has(sm.subModuleId));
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
          const currentId = this.codelabId();
          const formValue = this.codelabModel();

          try {
            if (currentId !== null) {
              await firstValueFrom(
                this.codelabService.update(currentId, {
                  name: formValue.name,
                  subModuleIds: this.assignedSubModules().map((sm) => sm.subModuleId),
                }),
              );
              this.toastService.success('Codelab updated successfully.');
              await this.router.navigate(['/codelab', currentId]);
            } else {
              const created = await firstValueFrom(
                this.codelabService.create({ name: formValue.name }),
              );
              this.toastService.success('Codelab created successfully.');
              await this.router.navigate(['/codelab', created.id]);
            }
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
      this.codelabId.set(id);

      try {
        const [detail, allSubs] = await Promise.all([
          firstValueFrom(this.codelabService.getById(id)),
          firstValueFrom(this.codelabService.getAllSubModules()),
        ]);

        this.codelabModel.set({ name: detail.name });
        this.assignedSubModules.set(detail.subModules ?? []);
        this.allSubModules.set(allSubs);
      } catch (error) {
        this.toastService.error('Failed to load codelab details.');
      }
    }
  }

  removeSubModule(subModuleId: number): void {
    this.assignedSubModules.update((list) => list.filter((sm) => sm.subModuleId !== subModuleId));
  }

  startAddingSubModule(): void {
    this.selectedNewSubModuleId.set(null);
    this.isAddingRow.set(true);
  }

  cancelAddingSubModule(): void {
    this.isAddingRow.set(false);
    this.selectedNewSubModuleId.set(null);
  }

  confirmAddSubModule(): void {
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
