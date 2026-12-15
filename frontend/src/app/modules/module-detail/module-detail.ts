import { Component, computed, inject, input, numberAttribute, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { ModuleService } from '../../service/module-service';
import { RouterLink } from '@angular/router';
import {optionalNumber} from "../../shared/route-params";
import { SubmoduleService } from '../../service/submoduleService';
import { AddExistingModal } from '../../shared/add-existing-modal/add-existing-modal';
import { firstValueFrom, map } from 'rxjs';

@Component({
  imports: [RouterLink, AddExistingModal],
  selector: 'app-module-detail',
  styleUrl: './module-detail.scss',
  templateUrl: './module-detail.html',
})
export class ModuleDetail {
  private moduleService = inject(ModuleService);
  private submoduleService = inject(SubmoduleService);
  readonly moduleId = input.required({ transform: numberAttribute });
  readonly courseId = input(undefined, { transform: optionalNumber });
  protected readonly removingId = signal<number | null>(null);
  protected readonly removeError = signal<string | null>(null);

  module = rxResource({
    params: () => this.moduleId(),
    stream: ({ params }) => this.moduleService.getIncludeSubModules(params),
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

  protected async removeSubModule(submoduleId : number, submoduleName: string){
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
}
