import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { CourseView } from './course-view';
import { CourseService, CourseResponse } from '../../service/courseService';
import { AuthService } from '../../auth.service/auth.service';
import { CourseDetails } from '../../model/CourseDetails';

describe('CourseView', () => {
  let fixture: ComponentFixture<CourseView>;
  let serviceMock: { getAll: Mock; getCourseOfCurrentStudent: Mock; getCourseDetails: Mock };

  const el = () => fixture.nativeElement as HTMLElement;

  const courses: CourseResponse[] = [
    { id: 1, name: 'Java Basics' },
    { id: 2, name: 'Angular Essentials' },
  ];

  const details: CourseDetails = {
    id: 1,
    name: 'Java Basics',
    modules: [
      {
        id: 10,
        name: 'Module 1: Java basics',
        submodules: [
          { id: 100, name: 'Variables and types', codelabs: [{ id: 1000, name: 'Hello World' }] },
        ],
      },
    ],
  };

  async function setup(options: { isCoach?: boolean; all?: unknown; mine?: unknown } = {}) {
    const { isCoach = true, all = of(courses), mine = of([courses[0]]) } = options;
    serviceMock = {
      getAll: vi.fn().mockReturnValue(all),
      getCourseOfCurrentStudent: vi.fn().mockReturnValue(mine),
      getCourseDetails: vi.fn().mockReturnValue(of(details)),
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
    await settle();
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
        '/courses/1/edit',
        '/courses/2/edit',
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

  describe('course detail modal', () => {
    const openCourse = (index = 0) =>
      click(el().querySelectorAll<HTMLButtonElement>('.card-title button')[index]);

    it('is not shown initially', async () => {
      await setup();
      await settle();

      expect(el().querySelector('app-course-detail-modal')).toBeNull();
    });

    it('opens with the clicked course name as title', async () => {
      await setup();
      await settle();

      await openCourse(0);

      expect(el().querySelector('app-course-detail-modal')).not.toBeNull();
      expect(el().querySelector('.modal-title')?.textContent).toContain('Java Basics');
    });

    it('loads the details of the clicked course', async () => {
      await setup();
      await settle();

      await openCourse(1);

      expect(serviceMock.getCourseDetails).toHaveBeenCalledWith(2);
    });

    it('shows the loaded details', async () => {
      await setup();
      await settle();

      await openCourse(0);

      expect(el().textContent).toContain('Module 1: Java basics');
      expect(el().textContent).toContain('Variables and types');
      expect(el().textContent).toContain('Hello World');
    });

    it('works for a student too', async () => {
      await setup({ isCoach: false });
      await settle();

      await openCourse(0);

      expect(serviceMock.getCourseDetails).toHaveBeenCalledWith(1);
      expect(el().textContent).toContain('Module 1: Java basics');
    });

    it('closes with the close button', async () => {
      await setup();
      await settle();
      await openCourse(0);

      await click(el().querySelector<HTMLButtonElement>('.btn-close')!);

      expect(el().querySelector('app-course-detail-modal')).toBeNull();
    });

    it('reloads the details when reopened', async () => {
      await setup();
      await settle();
      await openCourse(0);
      await click(el().querySelector<HTMLButtonElement>('.btn-close')!);

      await openCourse(0);

      expect(serviceMock.getCourseDetails).toHaveBeenCalledTimes(2);
    });
  });
});
