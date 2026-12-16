import { TestBed, ComponentFixture } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Home } from './home';
import { AuthService } from '../auth.service/auth.service';
import { vi, type Mock } from 'vitest';

describe('Home', () => {
  let fixture: ComponentFixture<Home>;
  let authMock: { isAuthenticated: boolean; register: Mock; login: Mock };

  async function setup(isAuthenticated: boolean) {
    authMock = {
      isAuthenticated,
      register: vi.fn(),
      login: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [Home],
      providers: [provideRouter([]), { provide: AuthService, useValue: authMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(Home);
    fixture.detectChanges();
  }

  const el = () => fixture.nativeElement as HTMLElement;
  const button = (label: string) =>
    Array.from(el().querySelectorAll('button')).find((b) => b.textContent?.trim() === label)!;

  describe('when logged out', () => {
    it('shows the "Get started" and "Log in" buttons', async () => {
      await setup(false);

      expect(button('Get started')).toBeDefined();
      expect(button('Log in')).toBeDefined();
      expect(el().textContent).not.toContain('Go to Dashboard');
    });

    it('calls register() when "Get started" is clicked', async () => {
      await setup(false);

      button('Get started').click();

      expect(authMock.register).toHaveBeenCalledTimes(1);
    });

    it('calls login() when "Log in" is clicked', async () => {
      await setup(false);

      button('Log in').click();

      expect(authMock.login).toHaveBeenCalledTimes(1);
    });
  });

  describe('when logged in', () => {
    it('shows links to the dashboard and profile instead of auth buttons', async () => {
      await setup(true);

      expect(button('Get started')).toBeUndefined();
      expect(button('Log in')).toBeUndefined();
      expect(el().querySelector('a[href="/dashboard"]')?.textContent).toContain('Go to Dashboard');
      expect(el().querySelector('a[href="/me"]')?.textContent).toContain('View Profile');
    });
  });

  describe('content', () => {
    it('shows the hero headline and tagline', async () => {
      await setup(false);

      expect(el().querySelector('h1')?.textContent).toContain('Master your craft');
      expect(el().querySelector('p.lead')?.textContent).toContain('Follow structured courses');
    });

    it('renders the three feature highlight cards', async () => {
      await setup(false);

      const headings = Array.from(el().querySelectorAll('h2')).map((h) => h.textContent?.trim());
      expect(headings).toEqual(['Guided Classes', 'Structured Courses', 'Hands-on Codelabs']);
    });
  });
});
