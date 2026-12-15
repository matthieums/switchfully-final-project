import { Component, computed, inject, input, numberAttribute, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { SubmoduleService } from '../../service/submoduleService';
import { optionalNumber } from '../../shared/route-params';
import { firstValueFrom } from 'rxjs';
import { CodelabService } from '../../service/codelabService';
import { AddExistingModal } from '../../shared/add-existing-modal/add-existing-modal';


@Component({
  imports: [RouterLink, AddExistingModal],
  selector: 'app-submodule-overview',
  styleUrl: './submodule-overview.scss',
  templateUrl: './submodule-overview.html',
})
export class SubmoduleOverview {
  private subModuleService = inject(SubmoduleService);
  private codelabService = inject(CodelabService);

  readonly submoduleId = input.required({ transform: numberAttribute });
  readonly moduleId = input(undefined, { transform: optionalNumber });
  protected readonly showAddModal = signal(false);
  protected readonly removingId = signal<number | null>(null);
  protected readonly removeError = signal<string | null>(null);

  submodule = rxResource({
    params: () => this.submoduleId(),
    stream: ({ params }) => this.subModuleService.getIncludeCodelabs(params),
  });

  protected readonly addCodelabToSubModule = (codelabId: number) =>
    this.subModuleService.addSubModule(this.submoduleId(), codelabId);

  protected readonly allCodelabs = rxResource({
    stream: () => this.codelabService.getAllCodelabs(),
  });

  protected readonly availableCodelabs = computed(() => {
    const assignedIds = new Set((this.submodule.value()?.codelabs ?? []).map((c) => c.id));
    return (this.allCodelabs.value() ?? []).filter((c) => !assignedIds.has(c.id));
  });

  protected async removeCodelab(codelabId: number, codelabName: string) {
    this.removingId.set(codelabId);
    this.removeError.set(null);

    try {
      await firstValueFrom(this.subModuleService.removeSubModule(this.submoduleId(), codelabId));
      this.submodule.reload();
    } catch {
      this.removeError.set(`Could not remove "${codelabName}" from this sub-module.`);
    } finally {
      this.removingId.set(null);
    }
  }
}
