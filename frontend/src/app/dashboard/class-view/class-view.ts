import { Component, computed, inject, resource, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { CreateClass } from '../../create-class/create-class';
import { ClassService } from '../../service/classService';
import { ClassOverview } from '../../class-overview/class-overview';
import { AuthService } from '../../auth.service/auth.service';
import { Modal } from '../dashboard-modal/dashboard-modal';
import { SwitchClass } from '../switch-class/switch-class';
type OpenModal = { type: 'create' } | { type: 'class'; id: number } | { type: 'switch' } | null;

@Component({
  imports: [CreateClass, ClassOverview, Modal, SwitchClass],
  selector: 'app-class-view',
  styleUrl: './class-view.scss',
  templateUrl: './class-view.html',
})
export class ClassView {
  private classService = inject(ClassService);
  protected readonly auth = inject(AuthService);

  protected readonly modal = signal<OpenModal>(null);
  protected readonly studentOpen = signal(false);
  protected readonly search = signal('');

  protected readonly classes = resource({
    loader: () => firstValueFrom(this.classService.getMyClasses()),
  });

  protected readonly filtered = computed(() => {
    const term = this.search().trim().toLowerCase();
    const list = this.classes.value() ?? [];
    return term ? list.filter((c) => c.name.toLowerCase().includes(term)) : list;
  });
  protected readonly currentClassId = computed(() => this.classes.value()?.[0]?.id ?? null);
  protected readonly currentClass = computed(() => this.classes.value()?.[0] ?? null);

  openCreate() {
    this.modal.set({ type: 'create' });
  }
  openClass(id: number) {
    this.studentOpen.set(false);
    this.modal.set({ type: 'class', id });
  }
  closeModal() {
    this.studentOpen.set(false);
    this.modal.set(null);
  }
  openSwitch() {
    this.modal.set({ type: 'switch' });
  }
  onSwitched() {
    this.closeModal();
    this.classes.reload();
  }
  onCreated() {
    this.closeModal();
    this.classes.reload();
  }

}
