import { Component, computed, inject, input, output, resource, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { ClassService } from '../../service/classService';
import { UserService } from '../../service/user-service';

@Component({
  selector: 'app-switch-class',
  templateUrl: './switch-class.html',
})
export class SwitchClass {
  private classService = inject(ClassService);
  private userService = inject(UserService);

  currentClassId = input<number | null>(null);
  switched = output<void>();
  cancelled = output<void>();

  protected readonly selectedId = signal<number | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly saving = signal(false);

  protected readonly classes = resource({
    loader: () => firstValueFrom(this.classService.getAvailableClasses()),
  });

  protected readonly canConfirm = computed(
    () =>
      this.selectedId() !== null && this.selectedId() !== this.currentClassId() && !this.saving(),
  );

  async confirm() {
    const id = this.selectedId();
    if (id === null) return;
    this.saving.set(true);
    this.error.set(null);
    try {
      await firstValueFrom(this.userService.switchMyClass(id));
      this.switched.emit();
    } catch {
      this.error.set('Could not change your class. Please try again.');
    } finally {
      this.saving.set(false);
    }
  }
}
