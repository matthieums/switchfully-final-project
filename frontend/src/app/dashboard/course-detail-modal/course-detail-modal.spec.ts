import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { CourseDetailModal } from './course-detail-modal';
import { CourseService } from '../../service/courseService';
import { AuthService } from '../../auth.service/auth.service';
import { CourseDetails } from '../../model/CourseDetails';

describe('CourseDetailModal', () => {
  let fixture: ComponentFixture<CourseDetailModal>;
  let serviceMock: { getCourseDetails: Mock };

  const el = () => fixture.nativeElement as HTMLElement;

  const details: CourseDetails = {
    id: 1,
    name: 'Java Basics',
    modules: [
      {
        id: 10,
        name: 'Module 1: Java basics',
        submodules: [
          {
            id: 100,
            name: 'Variables and types',
            codelabs: [
              { id: 1000, name: 'Hello World' },
              { id: 1001, name: 'Primitive types' },
            ],
          },
          { id: 101, name: 'Control flow', codelabs: [] },
        ],
      },
      {
        id: 11,
        name: 'Module 2: Object-oriented programming',
        submodules: [
          {
            id: 110,
            name: 'Classes and objects',
            codelabs: [{ id: 1100, name: 'Your first class' }],
          },
        ],
      },
      { id: 12, name: 'Module 3: Collections', submodules: [] },
    ],
  };

  async function setup(options: { isCoach?: boolean; response?: unknown } = {}) {
    const { isCoach = true, response = of(details) } = options;
    serviceMock = { getCourseDetails: vi.fn().mockReturnValue(response) };

    await TestBed.configureTestingModule({
      imports: [CourseDetailModal],
      providers: [
        provideRouter([{ path: '**', children: [] }]),
        { provide: CourseService, useValue: serviceMock },
        { provide: AuthService, useValue: { isCoach } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CourseDetailModal);
    fixture.componentRef.setInput('course', { id: 1, name: 'Java Basics' });
  }

  async function settle() {
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  async function click(element: HTMLElement) {
    element.click();
    await settle();
  }
  const moduleButtons = () =>
    Array.from(
      el().querySelectorAll<HTMLButtonElement>('.modal-body button.list-group-item-action'),
    );

  describe('loading', () => {
    it('requests the details of the given course', async () => {
      await setup();
      await settle();

      expect(serviceMock.getCourseDetails).toHaveBeenCalledWith(1);
    });

    it('shows the course name as title', async () => {
      await setup();
      await settle();

      expect(el().querySelector('.modal-title')?.textContent).toContain('Java Basics');
    });

    it('shows a spinner while loading', async () => {
      await setup({ response: new Subject<CourseDetails>() });
      fixture.detectChanges();
      await Promise.resolve();
      fixture.detectChanges();

      expect(el().querySelector('.spinner-border')).not.toBeNull();
      expect(moduleButtons().length).toBe(0);
    });

    it('shows an error when the request fails', async () => {
      await setup({ response: throwError(() => new Error('boom')) });
      await settle();

      expect(el().querySelector('.alert-danger')?.textContent).toContain(
        'Unable to load the course details.',
      );
      expect(moduleButtons().length).toBe(0);
    });
  });

  describe('modules', () => {
    it('lists the modules with their submodule count', async () => {
      await setup();
      await settle();

      const buttons = moduleButtons();
      expect(buttons.map((b) => b.textContent?.replace(/\s+/g, ' ').trim())).toEqual([
        'Module 1: Java basics 2',
        'Module 2: Object-oriented programming 1',
        'Module 3: Collections 0',
      ]);
    });

    it('selects the first module by default', async () => {
      await setup();
      await settle();

      expect(moduleButtons()[0].classList).toContain('active');
      expect(el().textContent).toContain('Variables and types');
      expect(el().textContent).toContain('Hello World');
    });

    it('shows another module content when selected', async () => {
      await setup();
      await settle();

      await click(moduleButtons()[1]);

      expect(moduleButtons()[1].classList).toContain('active');
      expect(moduleButtons()[0].classList).not.toContain('active');
      expect(el().textContent).toContain('Classes and objects');
      expect(el().textContent).toContain('Your first class');
      expect(el().textContent).not.toContain('Variables and types');
    });

    it('shows a message for a module without submodules', async () => {
      await setup();
      await settle();

      await click(moduleButtons()[2]);

      expect(el().textContent).toContain('No submodules in this module yet.');
    });

    it('shows a message for a submodule without codelabs', async () => {
      await setup();
      await settle();

      expect(el().textContent).toContain('Control flow');
      expect(el().textContent).toContain('No codelabs.');
    });

    it('shows a message when the course has no modules', async () => {
      await setup({ response: of({ id: 1, name: 'Java Basics', modules: [] }) });
      await settle();

      expect(el().textContent).toContain('This course has no modules yet.');
      expect(el().textContent).not.toContain('No submodules in this module yet.');
    });
  });

  describe('manage course link', () => {
    it('is shown to a coach and points to the edit page', async () => {
      await setup({ isCoach: true });
      await settle();

      const link = el().querySelector<HTMLAnchorElement>('.modal-body a.btn-primary');
      expect(link?.getAttribute('href')).toBe('/courses/1/edit');
    });

    it('is hidden from a student', async () => {
      await setup({ isCoach: false });
      await settle();

      expect(el().querySelector('.modal-body a.btn-primary')).toBeNull();
    });

    it('closes the modal when clicked', async () => {
      await setup({ isCoach: true });
      await settle();
      const closed = vi.fn();
      fixture.componentInstance.closed.subscribe(closed);

      el().querySelector<HTMLAnchorElement>('.modal-body a.btn-primary')!.click();
      await fixture.whenStable();

      expect(closed).toHaveBeenCalledTimes(1);
    });
  });

  describe('closing', () => {
    it('emits closed when the close button is clicked', async () => {
      await setup();
      await settle();
      const closed = vi.fn();
      fixture.componentInstance.closed.subscribe(closed);

      el().querySelector<HTMLButtonElement>('.btn-close')!.click();

      expect(closed).toHaveBeenCalledTimes(1);
    });
  });
});
