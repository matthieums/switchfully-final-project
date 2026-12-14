import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { CourseView } from './course-view';
import { CourseService, CourseResponse } from '../../service/courseService';
import { AuthService } from '../../auth.service/auth.service';

describe('CourseView', () => {
  let fixture: ComponentFixture<CourseView>;
  let serviceMock: { getAll: Mock; getCourseOfCurrentStudent: Mock };

  const el = () => fixture.nativeElement as HTMLElement;

  const courses: CourseResponse[] = [
    { id: 1, name: 'Java Basics' },
    { id: 2, name: 'Angular Essentials' },
  ];

  async function setup(options: { isCoach?: boolean; all?: unknown; mine?: unknown } = {}) {
    const { isCoach = true, all = of(courses), mine = of([courses[0]]) } = options;
    serviceMock = {
      getAll: vi.fn().mockReturnValue(all),
      getCourseOfCurrentStudent: vi.fn().mockReturnValue(mine),
    };

    await TestBed.configureTestingModule({
      imports: [CourseView],
      providers: [
        provideRouter([]),
        { provide: CourseService, useValue: serviceMock },
        { provide: AuthService, useValue: { isCoach } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CourseView);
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

  describe('data source by role', () => {
    it('a coach loads all courses', async () => {
      await setup({ isCoach: true });
      await settle();

      expect(serviceMock.getAll).toHaveBeenCalledTimes(1);
      expect(serviceMock.getCourseOfCurrentStudent).not.toHaveBeenCalled();
    });

    it('a student loads only their own course', async () => {
      await setup({ isCoach: false });
      await settle();

      expect(serviceMock.getCourseOfCurrentStudent).toHaveBeenCalledTimes(1);
      expect(serviceMock.getAll).not.toHaveBeenCalled();
    });
  });

  describe('loading and errors', () => {
    it('shows three skeleton cards for a coach', async () => {
      await setup({ all: new Subject<CourseResponse[]>() });
      fixture.detectChanges();
      await Promise.resolve();
      fixture.detectChanges();

      expect(el().querySelectorAll('.placeholder-glow').length).toBe(3);
    });

    it('shows one skeleton card for a student', async () => {
      await setup({ isCoach: false, mine: new Subject<CourseResponse[]>() });
      fixture.detectChanges();
      await Promise.resolve();
      fixture.detectChanges();

      expect(el().querySelectorAll('.placeholder-glow').length).toBe(1);
    });

    it('shows an error when the request fails', async () => {
      await setup({ all: throwError(() => new Error('boom')) });
      await settle();

      expect(el().querySelector('.alert-danger')?.textContent).toContain('Unable to load');
      expect(el().querySelector('.card')).toBeNull();
    });
  });

  describe('as a coach', () => {
    it('shows the "Courses" header and the search box', async () => {
      await setup();
      await settle();

      expect(el().querySelector('h2')?.textContent).toContain('Courses');
      expect(el().querySelector('input[type="search"]')).not.toBeNull();
    });

    it('renders a card per course', async () => {
      await setup();
      await settle();

      expect(cardNames()).toEqual(['Java Basics', 'Angular Essentials']);
    });

    it('shows an edit link per course pointing to the edit page', async () => {
      await setup();
      await settle();

      const links = Array.from(el().querySelectorAll<HTMLAnchorElement>('a[aria-label^="Edit"]'));
      expect(links.map((a) => a.getAttribute('href'))).toEqual([
        '/edit-course/1',
        '/edit-course/2',
      ]);
      expect(links[0].getAttribute('aria-label')).toBe('Edit Java Basics');
    });

    it('filters by name, case-insensitively', async () => {
      await setup();
      await settle();

      await type('angular');

      expect(cardNames()).toEqual(['Angular Essentials']);
    });

    it('shows a no-match message', async () => {
      await setup();
      await settle();

      await type('zzz');

      expect(el().textContent).toContain('No course matches "zzz".');
    });

    it('shows an empty state when there are no courses', async () => {
      await setup({ all: of([]) });
      await settle();

      expect(el().textContent).toContain('No courses yet.');
    });
  });

  describe('as a student', () => {
    it('shows the "My course" header and no search box', async () => {
      await setup({ isCoach: false });
      await settle();

      expect(el().querySelector('h2')?.textContent).toContain('My course');
      expect(el().querySelector('input[type="search"]')).toBeNull();
    });

    it('shows their single course without an edit link', async () => {
      await setup({ isCoach: false });
      await settle();

      expect(cardNames()).toEqual(['Java Basics']);
      expect(el().querySelector('a[aria-label^="Edit"]')).toBeNull();
    });

    it('shows a specific message when not enrolled', async () => {
      await setup({ isCoach: false, mine: of([]) });
      await settle();

      expect(el().textContent).toContain('You are not enrolled in a course yet.');
    });
  });

  describe('composition modal', () => {
    async function openFirstCourse() {
      await click(el().querySelector<HTMLButtonElement>('.card-title button')!);
    }

    it('opens with the course name as title', async () => {
      await setup();
      await settle();

      await openFirstCourse();

      expect(el().querySelector('.modal-title')?.textContent).toContain('Java Basics');
    });

    it('lists the modules and shows the first one selected', async () => {
      await setup();
      await settle();
      await openFirstCourse();

      const modules = el().querySelectorAll('.modal-body .list-group-item-action');
      expect(modules.length).toBe(3);
      expect(modules[0].classList).toContain('active');
      expect(el().textContent).toContain('Variables and types');
    });

    it('shows another module content when selected, and the empty message', async () => {
      await setup();
      await settle();
      await openFirstCourse();

      const modules = el().querySelectorAll<HTMLButtonElement>(
        '.modal-body .list-group-item-action',
      );
      await click(modules[1]);
      expect(el().textContent).toContain('Classes and objects');
      expect(el().textContent).not.toContain('Variables and types');

      await click(modules[2]);
      expect(el().textContent).toContain('No submodules in this module yet.');
    });

    it('resets to the first module when reopened', async () => {
      await setup();
      await settle();
      await openFirstCourse();
      await click(
        el().querySelectorAll<HTMLButtonElement>('.modal-body .list-group-item-action')[1],
      );
      await click(el().querySelector<HTMLButtonElement>('.btn-close')!);

      await openFirstCourse();

      const modules = el().querySelectorAll('.modal-body .list-group-item-action');
      expect(modules[0].classList).toContain('active');
    });

    it('closes with the close button', async () => {
      await setup();
      await settle();
      await openFirstCourse();

      await click(el().querySelector<HTMLButtonElement>('.btn-close')!);

      expect(el().querySelector('app-modal')).toBeNull();
    });

    it('shows "Edit course" for a coach only', async () => {
      await setup({ isCoach: true });
      await settle();
      await openFirstCourse();
      const link = el().querySelector<HTMLAnchorElement>('.modal-body a.btn-primary');
      expect(link?.getAttribute('href')).toBe('/edit-course/1');

      TestBed.resetTestingModule();
      await setup({ isCoach: false });
      await settle();
      await openFirstCourse();
      expect(el().querySelector('.modal-body a.btn-primary')).toBeNull();
    });

  });
});
