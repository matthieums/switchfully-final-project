import { Component, HostListener, input, output } from '@angular/core';

@Component({
  selector: 'app-modal',
  templateUrl: './dashboard-modal.html',
})
export class Modal {
  title = input.required<string>();
  size = input<'' | 'modal-lg' | 'modal-xl'>('');
  closed = output<void>();

  @HostListener('document:keydown.escape')
  onEscape() {
    this.closed.emit();
  }
}
