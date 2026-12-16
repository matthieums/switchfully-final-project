import { Component, computed, inject, resource, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { CodelabService } from '../../service/codelabService';

@Component({
  selector: 'app-codelab-view',
  imports: [RouterLink],
  templateUrl: './codelab-view.html',
})
export class CodelabView {
  private readonly codelabService = inject(CodelabService);

  protected readonly codelabs = resource({
    loader: () => firstValueFrom(this.codelabService.getAllCodelabs()),
  });

  protected readonly search = signal('');
  protected readonly filtered = computed(() => {
    const term = this.search().trim().toLowerCase();
    const list = this.codelabs.value() ?? [];
    return term ? list.filter((c) => c.name.toLowerCase().includes(term)) : list;
  });
}
