import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { CoachProfileDetails } from './coach-details';
import { UserService } from '../service/user-service';
import { CoachDetails } from '../model/CoachDetails';

describe('CoachProfileDetails', () => {
  let fixture: ComponentFixture<CoachProfileDetails>;
  let serviceMock: { getCoach: Mock };

  const el = () => fixture.nativeElement as HTMLElement;

  const coach: CoachDetails = {
    id: 10,
    firstname: 'Carl',
    lastname: 'Coach',
    displayName: 'Coach Carl',
    email: 'carl@lms.com',
    lmsClasses: [
      { id: 3, name: 'Java 2027', courseId: null },
      { id: 4, name: 'Angular 2027', courseId: 9 },
    ],
  };

  async function setup(response$: unknown, id: number | null = 10) {
    serviceMock = { getCoach: vi.fn().mockReturnValue(response$) };

    await TestBed.configureTestingModule({
      imports: [CoachProfileDetails],
      providers: [provideRouter([]), { provide: UserService, useValue: serviceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(CoachProfileDetails);
    fixture.componentRef.setInput('id', id);
  }

  async function settle() {
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  describe('loading', () => {
    it('shows the spinner while the request is pending', async () => {
      await setup(new Subject<CoachDetails>());
      fixture.detectChanges();
      await Promise.resolve();
      fixture.detectChanges();

      expect(el().querySelector('app-loading-spinner')).not.toBeNull();
      expect(el().querySelector('.alert-danger')).toBeNull();
    });
  });

  describe('when loaded', () => {
    it('shows the profile fields', async () => {
      await setup(of(coach));
      await settle();

      const text = el().textContent!;
      expect(el().querySelector('h2')?.textContent).toContain('Coach Carl');
      expect(text).toContain('Carl');
      expect(text).toContain('Coach');
      expect(text).toContain('carl@lms.com');
      expect(el().querySelector('app-loading-spinner')).toBeNull();
      expect(el().querySelector('.alert-danger')).toBeNull();
    });

    it('lists every class as a link to its overview', async () => {
      await setup(of(coach));
      await settle();

      const links = Array.from(el().querySelectorAll<HTMLAnchorElement>('.card-body ul a'));
      expect(links.map((a) => a.textContent?.trim())).toEqual(['Java 2027', 'Angular 2027']);
      expect(links.map((a) => a.getAttribute('href'))).toEqual(['/class/3', '/class/4']);
    });

    it('shows a message when the coach has no classes', async () => {
      await setup(of({ ...coach, lmsClasses: [] }));
      await settle();

      expect(el().textContent).toContain('No classes yet.');
      expect(el().querySelector('.card-body ul')).toBeNull();
    });

    it('shows the edit button', async () => {
      await setup(of(coach));
      await settle();

      expect(el().querySelector('.card-footer button')?.textContent).toContain('Edit profile');
    });
  });

  describe('when the request fails', () => {
    it('shows an error and no profile', async () => {
      await setup(throwError(() => new Error('boom')));
      await settle();

      expect(el().querySelector('.alert-danger')?.textContent).toContain('Unable to load profile');
      expect(el().querySelector('.card')).toBeNull();
      expect(el().querySelector('app-loading-spinner')).toBeNull();
    });
  });

  describe('request', () => {
    it('requests "me" when no id is given', async () => {
      await setup(of(coach), null);
      await settle();

      expect(serviceMock.getCoach).toHaveBeenCalledWith(null);
    });

    it('requests the given id', async () => {
      await setup(of(coach), 10);
      await settle();

      expect(serviceMock.getCoach).toHaveBeenCalledWith(10);
    });

    it('reloads when the id input changes', async () => {
      await setup(of(coach), 10);
      await settle();

      fixture.componentRef.setInput('id', 11);
      await settle();

      expect(serviceMock.getCoach).toHaveBeenCalledWith(11);
      expect(serviceMock.getCoach).toHaveBeenCalledTimes(2);
    });
  });
});
