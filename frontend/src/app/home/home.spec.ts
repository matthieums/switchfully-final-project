import { TestBed, ComponentFixture } from '@angular/core/testing';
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
      providers: [{ provide: AuthService, useValue: authMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(Home);
    fixture.detectChanges();
  }

  const el = () => fixture.nativeElement as HTMLElement;

  it('shows the welcome title', async () => {
    await setup(false);
    expect(el().querySelector('h1')?.textContent).toContain('Welcome to LMS');
  });

  it('shows "Get started" and the login link when logged out', async () => {
    await setup(false);
    expect(el().textContent).toContain('Get started');
    expect(el().textContent).toContain('Already registered?');
  });

  it('hides the buttons when logged in', async () => {
    await setup(true);
    expect(el().textContent).not.toContain('Get started');
    expect(el().textContent).not.toContain('Already registered?');
  });

  it('calls register() when "Get started" is clicked', async () => {
    await setup(false);
    el().querySelector<HTMLButtonElement>('button.btn-primary')!.click();
    expect(authMock.register).toHaveBeenCalledTimes(1);
  });

  it('calls login() when "Log in here" is clicked', async () => {
    await setup(false);
    el().querySelector<HTMLElement>('p a')!.click();
    expect(authMock.login).toHaveBeenCalledTimes(1);
  });

  it('shows the tagline', async () => {
    await setup(false);
    expect(el().querySelector('p.lead')?.textContent).toContain('Follow courses');
  });

  it('shows the title and tagline when logged in', async () => {
    await setup(true);
    expect(el().querySelector('h1')?.textContent).toContain('Welcome to LMS');
    expect(el().querySelector('p.lead')).not.toBeNull();
  });

  it('prevents the default navigation on the login link', async () => {
    await setup(false);
    const event = new MouseEvent('click', { bubbles: true, cancelable: true });
    el().querySelector('p a')!.dispatchEvent(event);
    expect(event.defaultPrevented).toBe(true);
  });

});
