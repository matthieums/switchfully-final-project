import { Component, computed, inject, resource, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ModuleService } from '../../service/module-service';

@Component({
  selector: 'app-module-view',
  imports: [RouterLink],
  templateUrl: './module-view.html',
})
export class ModuleView {
  private readonly moduleService = inject(ModuleService);

  protected readonly modules = resource({
    loader: () => firstValueFrom(this.moduleService.getAll()),
  });

  protected readonly search = signal('');
  protected readonly filtered = computed(() => {
    const term = this.search().trim().toLowerCase();
    const list = this.modules.value() ?? [];
    return term ? list.filter((m) => m.name.toLowerCase().includes(term)) : list;
  });
}
