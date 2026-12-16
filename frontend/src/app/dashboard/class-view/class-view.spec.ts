import { Component, input, output } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { ClassView } from './class-view';
import { ClassService } from '../../service/classService';
import { AuthService } from '../../auth.service/auth.service';
import { CreateClass } from '../../create-class/create-class';
import { ClassOverview } from '../../class-overview/class-overview';
import { ClassSummary } from '../../model/ClassSummary';

@Component({ selector: 'app-create-class', template: '<p>create stub</p>' })
class CreateClassStub {
  redirectAfterCreate = input(true);
  created = output<unknown>();
  cancelled = output<void>();
}

@Component({ selector: 'app-class-overview', template: '<p>overview stub</p>' })
class ClassOverviewStub {
  id = input.required<number>();
  selectedStudentChange = output<number | null>();
}

describe('ClassView', () => {
  let fixture: ComponentFixture<ClassView>;
  let serviceMock: { getMyClasses: Mock };

  const el = () => fixture.nativeElement as HTMLElement;

  const classes: ClassSummary[] = [
    { id: 1, name: 'Java 2027', course: { id: 9, name: 'Full Stack Java Developer' } },
    { id: 2, name: 'Angular Bootcamp', course: null },
  ];

  async function setup(response$: unknown, isCoach = true) {
    serviceMock = { getMyClasses: vi.fn().mockReturnValue(response$) };

    await TestBed.configureTestingModule({
      imports: [ClassView],
      providers: [
        { provide: ClassService, useValue: serviceMock },
        { provide: AuthService, useValue: { isCoach } },
      ],
    })
      .overrideComponent(ClassView, {
        remove: { imports: [CreateClass, ClassOverview] },
        add: { imports: [CreateClassStub, ClassOverviewStub] },
      })
      .compileComponents();

    fixture = TestBed.createComponent(ClassView);
  }

  async function settle() {
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  async function click(element: HTMLElement) {
    element.click();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  async function type(value: string) {
    const input = el().querySelector<HTMLInputElement>('input[type="search"]')!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
    await fixture.whenStable();
    fixture.detectChanges();
  }

  const cardNames = () =>
    Array.from(el().querySelectorAll('.card .card-title')).map((e) => e.textContent?.trim());

  describe('loading and errors', () => {
    it('shows skeleton cards while loading', async () => {
      await setup(new Subject<ClassSummary[]>());
      fixture.detectChanges();
      await Promise.resolve();
      fixture.detectChanges();

      expect(el().querySelectorAll('.placeholder-glow').length).toBe(3);
    });

    it('shows an error when the request fails', async () => {
      await setup(throwError(() => new Error('boom')));
      await settle();

      expect(el().querySelector('.alert-danger')?.textContent).toContain('Unable to load');
      expect(el().querySelector('.card')).toBeNull();
    });
  });

  describe('list', () => {
    it('renders a card per class', async () => {
      await setup(of(classes));
      await settle();

      expect(cardNames()).toEqual(['Java 2027', 'Angular Bootcamp']);
    });

    it('shows the course name or the fallback', async () => {
      await setup(of(classes));
      await settle();

      const cards = el().querySelectorAll('.card');
      expect(cards[0].textContent).toContain('Full Stack Java Developer');
      expect(cards[1].textContent).toContain('No course assigned');
    });

    it('shows an empty state when there are no classes', async () => {
      await setup(of([]));
      await settle();

      expect(el().textContent).toContain('No classes yet.');
    });
  });

  describe('search (coach)', () => {
    it('filters cards by name, case-insensitively', async () => {
      await setup(of(classes));
      await settle();

      await type('angular');

      expect(cardNames()).toEqual(['Angular Bootcamp']);
    });

    it('shows a no-match message', async () => {
      await setup(of(classes));
      await settle();

      await type('zzz');

      expect(el().textContent).toContain('No class matches "zzz".');
    });
  });

  describe('roles', () => {
    it('shows search and "New class" for a coach', async () => {
      await setup(of(classes), true);
      await settle();

      expect(el().querySelector('input[type="search"]')).not.toBeNull();
      expect(el().textContent).toContain('New class');
    });

    it('hides search and "New class" for a student', async () => {
      await setup(of(classes), false);
      await settle();

      expect(el().querySelector('input[type="search"]')).toBeNull();
      expect(el().textContent).not.toContain('New class');
    });
  });

  describe('modals', () => {
    it('opens the overview with the class id when a card is clicked', async () => {
      await setup(of(classes));
      await settle();

      await click(el().querySelectorAll<HTMLButtonElement>('.card-title button')[1]);

      const overview = fixture.debugElement.query(By.directive(ClassOverviewStub));
      expect(overview).not.toBeNull();
      expect(overview.componentInstance.id()).toBe(2);
      expect(el().querySelector('.modal-title')?.textContent).toContain('Class overview');
    });

    it('opens the create form when "New class" is clicked', async () => {
      await setup(of(classes));
      await settle();

      const button = Array.from(el().querySelectorAll<HTMLButtonElement>('button')).find((b) =>
        b.textContent?.includes('New class'),
      )!;
      await click(button);

      const create = fixture.debugElement.query(By.directive(CreateClassStub));
      expect(create).not.toBeNull();
      expect(create.componentInstance.redirectAfterCreate()).toBe(false);
      expect(fixture.debugElement.query(By.directive(ClassOverviewStub))).toBeNull();
    });

    it('closes the modal with the close button', async () => {
      await setup(of(classes));
      await settle();
      await click(el().querySelector<HTMLButtonElement>('.card-title button')!);

      await click(el().querySelector<HTMLButtonElement>('.btn-close')!);

      expect(el().querySelector('app-modal')).toBeNull();
    });

    it('closes the create modal when the form is cancelled', async () => {
      await setup(of(classes));
      await settle();
      const button = Array.from(el().querySelectorAll<HTMLButtonElement>('button')).find((b) =>
        b.textContent?.includes('New class'),
      )!;
      await click(button);

      fixture.debugElement.query(By.directive(CreateClassStub)).componentInstance.cancelled.emit();
      await fixture.whenStable();
      fixture.detectChanges();

      expect(el().querySelector('app-modal')).toBeNull();
    });

    it('closes the modal and reloads the list after a class is created', async () => {
      await setup(of(classes));
      await settle();
      const button = Array.from(el().querySelectorAll<HTMLButtonElement>('button')).find((b) =>
        b.textContent?.includes('New class'),
      )!;
      await click(button);
      expect(serviceMock.getMyClasses).toHaveBeenCalledTimes(1);

      fixture.debugElement.query(By.directive(CreateClassStub)).componentInstance.created.emit({});
      await settle();

      expect(el().querySelector('app-modal')).toBeNull();
      expect(serviceMock.getMyClasses).toHaveBeenCalledTimes(2);
    });

    it('switches the modal title while a student profile is open', async () => {
      await setup(of(classes));
      await settle();
      await click(el().querySelector<HTMLButtonElement>('.card-title button')!);
      const overview = fixture.debugElement.query(By.directive(ClassOverviewStub));
      const title = () => el().querySelector('.modal-title')?.textContent;

      overview.componentInstance.selectedStudentChange.emit(1);
      await fixture.whenStable();
      fixture.detectChanges();
      expect(title()).toContain('Student profile');

      overview.componentInstance.selectedStudentChange.emit(null);
      await fixture.whenStable();
      fixture.detectChanges();
      expect(title()).toContain('Class overview');
    });
  });
});
