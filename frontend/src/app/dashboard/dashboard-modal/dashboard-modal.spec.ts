import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Modal } from './dashboard-modal';

@Component({
  imports: [Modal],
  template: `
    <app-modal [title]="title" [size]="size" (closed)="closedCount = closedCount + 1">
      <p class="projected">Hello content</p>
    </app-modal>
  `,
})
class HostComponent {
  title = 'My modal';
  size: '' | 'modal-lg' | 'modal-xl' = '';
  closedCount = 0;
}

describe('Modal', () => {
  let fixture: ComponentFixture<HostComponent>;
  let host: HostComponent;

  const el = () => fixture.nativeElement as HTMLElement;
  const dialog = () => el().querySelector<HTMLElement>('.modal-dialog')!;

  async function render() {
    fixture.detectChanges();
    await fixture.whenStable();
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [HostComponent] }).compileComponents();
    fixture = TestBed.createComponent(HostComponent);
    host = fixture.componentInstance;
  });

  describe('rendering', () => {
    it('shows the title', async () => {
      await render();
      expect(el().querySelector('.modal-title')?.textContent).toContain('My modal');
    });

    it('projects the content into the body', async () => {
      await render();
      expect(el().querySelector('.modal-body .projected')?.textContent).toContain('Hello content');
    });

    it('renders the backdrop and the dialog', async () => {
      await render();
      expect(el().querySelector('.modal-backdrop')).not.toBeNull();
      expect(el().querySelector('.modal[aria-modal="true"]')).not.toBeNull();
    });

    it('has no size class by default', async () => {
      await render();
      expect(dialog().classList).not.toContain('modal-lg');
      expect(dialog().classList).not.toContain('modal-xl');
    });

    it('applies the requested size', async () => {
      host.size = 'modal-xl';
      await render();
      expect(dialog().classList).toContain('modal-xl');
    });

    it('keeps the base dialog classes when a size is set', async () => {
      host.size = 'modal-lg';
      await render();
      expect(dialog().classList).toContain('modal-dialog-centered');
      expect(dialog().classList).toContain('modal-lg');
    });
  });

  describe('closing', () => {
    it('emits closed when the close button is clicked', async () => {
      await render();
      el().querySelector<HTMLButtonElement>('.btn-close')!.click();
      expect(host.closedCount).toBe(1);
    });

    it('emits closed when the backdrop area is clicked', async () => {
      await render();
      el().querySelector<HTMLElement>('.modal')!.click();
      expect(host.closedCount).toBe(1);
    });

    it('does not emit closed when clicking inside the dialog', async () => {
      await render();
      dialog().click();
      el().querySelector<HTMLElement>('.projected')!.click();
      expect(host.closedCount).toBe(0);
    });

    it('emits closed when Escape is pressed', async () => {
      await render();
      document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }));
      expect(host.closedCount).toBe(1);
    });

    it('ignores other keys', async () => {
      await render();
      document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter' }));
      expect(host.closedCount).toBe(0);
    });
  });
});
