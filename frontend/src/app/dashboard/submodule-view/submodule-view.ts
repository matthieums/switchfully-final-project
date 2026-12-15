import { Component, computed, inject, resource, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom, map } from 'rxjs';
import { SubmoduleService } from '../../service/submoduleService';

@Component({
  selector: 'app-submodule-view',
  imports: [RouterLink],
  templateUrl: './submodule-view.html',
})
export class SubmoduleView {
  private readonly submoduleService = inject(SubmoduleService);

  protected readonly submodules = resource({
    loader: () =>
      firstValueFrom(
        this.submoduleService.getAll().pipe(map((response) => response.subModules ?? [])),
      ),
  });

  protected readonly search = signal('');
  protected readonly filtered = computed(() => {
    const term = this.search().trim().toLowerCase();
    const list = this.submodules.value() ?? [];
    return term ? list.filter((s) => s.name.toLowerCase().includes(term)) : list;
  });
}
