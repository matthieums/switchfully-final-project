import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { ClassOverview } from './class-overview';
import { ClassService } from '../service/classService';
import { AuthService } from '../auth.service/auth.service';
import { ClassDetails } from '../model/ClassDetails';

describe('ClassOverview', () => {
  let fixture: ComponentFixture<ClassOverview>;
  let serviceMock: { get: Mock };

  const el = () => fixture.nativeElement as HTMLElement;

  const details: ClassDetails = {
    id: 5,
    name: 'Java 2027',
    course: { id: 9, name: 'Full Stack Java Developer' },
    students: [
      { id: 1, displayName: 'Annie' },
      { id: 2, displayName: 'Bobby' },
    ],
    coaches: [{ id: 10, displayName: 'Carl' }],
  } as ClassDetails;

  async function setup(response$: unknown, isCoach = true, id = 5) {
    serviceMock = { get: vi.fn().mockReturnValue(response$) };

    await TestBed.configureTestingModule({
      imports: [ClassOverview],
      providers: [
        provideRouter([]),
        { provide: ClassService, useValue: serviceMock },
        { provide: AuthService, useValue: { isCoach } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ClassOverview);
    fixture.componentRef.setInput('id', id);
  }

  async function settle() {
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  const httpError = (status: number) => throwError(() => new HttpErrorResponse({ status }));

  describe('loading', () => {
    it('shows the spinner while the request is pending', async () => {
      await setup(new Subject<ClassDetails>());
      fixture.detectChanges();
      await Promise.resolve();
      fixture.detectChanges();

      expect(el().querySelector('app-loading-spinner')).not.toBeNull();
      expect(el().querySelector('h2')).toBeNull();
    });
  });

  describe('when loaded', () => {
    it('shows the class name and course', async () => {
      await setup(of(details));
      await settle();

      expect(el().querySelector('h2')?.textContent).toContain('Java 2027');
      expect(el().textContent).toContain('Full Stack Java Developer');
    });

    it('shows a fallback when there is no course', async () => {
      await setup(of({ ...details, course: null }));
      await settle();

      expect(el().textContent).toContain('No course assigned');
      expect(el().textContent).not.toContain('Full Stack Java Developer');
    });

    it('lists the coaches with a count', async () => {
      await setup(of(details));
      await settle();

      expect(el().textContent).toContain('Coaches (1)');
      expect(el().querySelectorAll('ul.list-group li').length).toBe(1);
    });

    it('lists the students with a count', async () => {
      await setup(of(details));
      await settle();

      expect(el().textContent).toContain('Students (2)');
      expect(el().querySelectorAll('tbody tr').length).toBe(2);
      expect(el().textContent).toContain('Annie');
      expect(el().textContent).toContain('Bobby');
    });

    it('shows empty states when there are no members', async () => {
      await setup(of({ ...details, coaches: [], students: [] }));
      await settle();

      expect(el().textContent).toContain('No coaches yet.');
      expect(el().textContent).toContain('No students in this class yet.');
      expect(el().querySelector('table')).toBeNull();
    });
  });

  describe('student links', () => {
    it('links to each student profile for a coach', async () => {
      await setup(of(details), true);
      await settle();

      const links = Array.from(el().querySelectorAll<HTMLAnchorElement>('tbody a'));
      expect(links.map((a) => a.getAttribute('href'))).toEqual(['/students/1', '/students/2']);
      expect(links[0].textContent).toContain('Annie');
    });

    it('shows plain names without links for a non-coach', async () => {
      await setup(of(details), false);
      await settle();

      expect(el().querySelector('tbody a')).toBeNull();
      expect(el().textContent).toContain('Annie');
    });
  });

  describe('errors', () => {
    it.each([
      [403, 'You are not allowed to view this class.'],
      [404, 'This class does not exist.'],
      [401, 'Please log in again.'],
      [500, 'Something went wrong. Please try again.'],
    ])('maps status %i to a message', async (status, message) => {
      await setup(httpError(status));
      await settle();

      expect(el().querySelector('.alert-danger')?.textContent).toContain(message);
      expect(el().querySelector('h2')).toBeNull();
    });
  });

  describe('request', () => {
    it('requests the class by id', async () => {
      await setup(of(details), true, 5);
      await settle();

      expect(serviceMock.get).toHaveBeenCalledWith(5);
    });

    it('reloads when the id changes', async () => {
      await setup(of(details), true, 5);
      await settle();

      fixture.componentRef.setInput('id', 6);
      await settle();

      expect(serviceMock.get).toHaveBeenCalledWith(6);
      expect(serviceMock.get).toHaveBeenCalledTimes(2);
    });
  });
});
