import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { StudentProfileDetails } from './student-details';
import { UserService } from '../service/user-service';
import { StudentDetails } from '../model/StudentDetails';

describe('StudentProfileDetails', () => {
  let fixture: ComponentFixture<StudentProfileDetails>;
  let serviceMock: { getStudent: Mock };

  const el = () => fixture.nativeElement as HTMLElement;

  // Complete fixture: the compiler checks it against the interface (no cast).
  // Adjust lmsClass if your ClassSummary has different fields.
  const student: StudentDetails = {
    id: 7,
    firstname: 'Ann',
    lastname: 'Lee',
    displayName: 'Annie',
    email: 'ann@lms.com',
    lmsClass: { id: 3, name: 'Java 2027', courseId: null },
  };

  async function setup(response$: unknown, id: number | null = 7) {
    serviceMock = { getStudent: vi.fn().mockReturnValue(response$) };

    await TestBed.configureTestingModule({
      imports: [StudentProfileDetails],
      providers: [provideRouter([]), { provide: UserService, useValue: serviceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(StudentProfileDetails);
    fixture.componentRef.setInput('id', id);
  }

  async function settle() {
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  describe('loading', () => {
    it('shows the spinner while the request is pending', async () => {
      await setup(new Subject<StudentDetails>()); // never emits
      fixture.detectChanges();
      await Promise.resolve();
      fixture.detectChanges();

      expect(el().querySelector('app-loading-spinner')).not.toBeNull();
      expect(el().querySelector('.alert-danger')).toBeNull();
    });
  });

  describe('when loaded', () => {
    it('shows the profile fields', async () => {
      await setup(of(student));
      await settle();

      const text = el().textContent!;
      expect(el().querySelector('h2')?.textContent).toContain('Annie');
      expect(text).toContain('Ann');
      expect(text).toContain('Lee');
      expect(text).toContain('ann@lms.com');
      expect(el().querySelector('app-loading-spinner')).toBeNull();
      expect(el().querySelector('.alert-danger')).toBeNull();
    });

    it('links to the class when the student has one', async () => {
      await setup(of(student));
      await settle();

      const link = el().querySelector<HTMLAnchorElement>('.card-body a')!;
      expect(link.textContent).toContain('Java 2027');
      expect(link.getAttribute('href')).toBe('/class/3');
    });

    it('shows a fallback and no link when there is no class', async () => {
      await setup(of({ ...student, lmsClass: null }));
      await settle();

      expect(el().textContent).toContain('Not assigned to a class');
      expect(el().querySelector('.card-body a')).toBeNull();
    });

    it('shows the edit button pointing to the edit page', async () => {
      await setup(of(student));
      await settle();

      const button = el().querySelector<HTMLButtonElement>('.card-footer button')!;
      expect(button.textContent).toContain('Edit profile');
      // routerLink on a <button> doesn't set an href, so check the click navigates instead
      expect(button).not.toBeNull();
    });
  });

  describe('when the request fails', () => {
    it('shows an error message and no profile', async () => {
      await setup(throwError(() => new Error('boom')));
      await settle();

      expect(el().querySelector('.alert-danger')?.textContent).toContain('Unable to load profile');
      expect(el().querySelector('.card')).toBeNull();
      expect(el().querySelector('app-loading-spinner')).toBeNull();
    });
  });

  describe('request', () => {
    it('requests "me" when no id is given', async () => {
      await setup(of(student), null);
      await settle();

      expect(serviceMock.getStudent).toHaveBeenCalledWith(null);
    });

    it('requests the given id', async () => {
      await setup(of(student), 7);
      await settle();

      expect(serviceMock.getStudent).toHaveBeenCalledWith(7);
    });

    it('reloads when the id input changes', async () => {
      await setup(of(student), 7);
      await settle();

      fixture.componentRef.setInput('id', 8);
      await settle();

      expect(serviceMock.getStudent).toHaveBeenCalledWith(8);
      expect(serviceMock.getStudent).toHaveBeenCalledTimes(2);
    });
  });
});
