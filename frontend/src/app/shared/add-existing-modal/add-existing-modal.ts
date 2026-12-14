import { Component, input, output, signal } from '@angular/core';
import { Observable, firstValueFrom } from 'rxjs';

export interface PickableItem {
  id: number;
  name: string;
}

@Component({
  selector: 'app-add-existing-modal',
  templateUrl: './add-existing-modal.html',
})
export class AddExistingModal {
  readonly title = input.required<string>();
  readonly label = input('Item');
  readonly items = input.required<PickableItem[]>();
  readonly loading = input(false);
  readonly emptyMessage = input('Nothing left to add.');
  readonly addFn = input.required<(id: number) => Observable<unknown>>();

  readonly added = output<void>();
  readonly closed = output<void>();

  protected readonly selectedId = signal<number | null>(null);
  protected readonly adding = signal(false);
  protected readonly error = signal<string | null>(null);

  protected async add() {
    const id = this.selectedId();
    if (id === null) return;

    this.adding.set(true);
    this.error.set(null);
    try {
      await firstValueFrom(this.addFn()(id));
      this.added.emit();
    } catch {
      this.error.set('Could not be added.');
    } finally {
      this.adding.set(false);
    }
  }
}
