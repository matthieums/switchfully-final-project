import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Profile } from './profile';
import { UserService, UserInfo } from '../service/user-service';
import { of, throwError } from 'rxjs';
import { provideRouter } from '@angular/router';

describe('Profile', () => {
  let fixture: ComponentFixture<Profile>;
  let userService: {
    getUserInfo: ReturnType<typeof vi.fn>;
  };

  const mockUser: UserInfo = {
    id: '123',
    firstname: 'John',
    lastname: 'Doe',
    displayName: 'John Doe',
    email: 'john.doe@example.com',
    lmsClassName: 'Angular Fundamentals',
  };

  beforeEach(async () => {
    userService = {
      getUserInfo: vi.fn().mockReturnValue(of(mockUser)),
    };

    await TestBed.configureTestingModule({
      imports: [Profile],
      providers: [{ provide: UserService, useValue: userService }, provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(Profile);
  });

  it('should create the component', () => {
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should call getUserInfo when initialized', async () => {
    fixture.detectChanges();

    await fixture.whenStable();

    expect(userService.getUserInfo).toHaveBeenCalledTimes(1);
  });

  it('should display the user information after loading', async () => {
    fixture.detectChanges();

    await fixture.whenStable();
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.textContent).toContain('John Doe');
    expect(compiled.textContent).toContain('John');
    expect(compiled.textContent).toContain('Doe');
    expect(compiled.textContent).toContain('john.doe@example.com');
    expect(compiled.textContent).toContain('Angular Fundamentals');
  });

  it('should display a message when the user has no class', async () => {
    userService.getUserInfo.mockReturnValue(of({ ...mockUser, lmsClassName: '' }));

    fixture = TestBed.createComponent(Profile);

    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.textContent).toContain('Not assigned to a class');
  });

  it('should display an error message when loading fails', async () => {
    userService.getUserInfo.mockReturnValue(throwError(() => new Error('Server error')));

    fixture = TestBed.createComponent(Profile);

    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.textContent).toContain('Unable to load profile');

    expect(compiled.textContent).toContain('Something went wrong while retrieving your profile.');
  });

  it('should display the edit profile button', async () => {
    fixture.detectChanges();

    await fixture.whenStable();
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;

    const editButton = compiled.querySelector('button[routerLink="/me/edit"]');

    expect(editButton).toBeTruthy();
  });
});
