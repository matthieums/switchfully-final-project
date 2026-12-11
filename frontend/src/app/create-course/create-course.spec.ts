import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { CreateCourse } from './create-course';
import { CourseService } from '../service/courseService';

describe('CreateCourse', () => {
  let fixture: ComponentFixture<CreateCourse>;
  let serviceMock: { create: Mock };
  let routerMock: { navigate: Mock };

  const el = () => fixture.nativeElement as HTMLElement;
  const input = () => el().querySelector<HTMLInputElement>('#course-name')!;
  const form = () => el().querySelector<HTMLFormElement>('form')!;
  const fieldErrors = () =>
    Array.from(el().querySelectorAll('.invalid-feedback')).map((e) => e.textContent?.trim());
  const alert = () => el().querySelector('[role="alert"]');

  async function type(value: string) {
    input().value = value;
    input().dispatchEvent(new Event('input'));
    await fixture.whenStable();
  }

  async function blur() {
    input().dispatchEvent(new Event('blur'));
    await fixture.whenStable();
  }

  async function submit() {
    form().dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }));
    await fixture.whenStable();
  }

  beforeEach(async () => {
    serviceMock = { create: vi.fn().mockReturnValue(of({ id: 1, name: 'Java Fundamentals' })) };
    routerMock = { navigate: vi.fn().mockResolvedValue(true) };

    await TestBed.configureTestingModule({
      imports: [CreateCourse],
      providers: [
        { provide: CourseService, useValue: serviceMock },
        { provide: Router, useValue: routerMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CreateCourse);
    await fixture.whenStable();
  });

  it('renders a labelled input and the submit button', () => {
    expect(input()).not.toBeNull();
    expect(el().querySelector('label[for="course-name"]')?.textContent).toContain('Course name');
    expect(el().querySelector('button[type="submit"]')?.textContent).toContain('Create course');
  });

  it('shows no error before the field is touched', () => {
    expect(el().querySelector('.invalid-feedback')).toBeNull();
    expect(alert()).toBeNull();
  });

  it('shows the required error after blur on an empty field', async () => {
    await blur();
    expect(fieldErrors()).toEqual(['You must enter a valid name.']);
    expect(input().classList).toContain('is-invalid');
  });

  it('shows the blank error when the name is only spaces', async () => {
    await type('   ');
    await blur();
    expect(fieldErrors()).toEqual(['The name cannot be only spaces.']);
    expect(input().classList).toContain('is-invalid');
  });

  it('does not call the service when the form is empty', async () => {
    await submit();
    expect(serviceMock.create).not.toHaveBeenCalled();
    expect(fieldErrors()).toEqual(['You must enter a valid name.']);
  });

  it('does not call the service when the name is only spaces', async () => {
    await type('   ');
    await submit();
    expect(serviceMock.create).not.toHaveBeenCalled();
  });

  it('calls the service with the typed name and navigates to the new course', async () => {
    await type('Java Fundamentals');
    await submit();

    expect(serviceMock.create).toHaveBeenCalledTimes(1);
    expect(serviceMock.create).toHaveBeenCalledWith({ name: 'Java Fundamentals' });
    expect(routerMock.navigate).toHaveBeenCalledWith(['/courses', 1]);
  });

  it('shows an alert and stays on the page when the server fails', async () => {
    serviceMock.create.mockReturnValue(throwError(() => new Error('500')));

    await type('Java Fundamentals');
    await submit();

    expect(alert()?.textContent).toContain('The form could not be submitted.');
    expect(routerMock.navigate).not.toHaveBeenCalled();
  });

  it('hides the error once a valid name is entered', async () => {
    await blur();
    await type('Java');
    expect(el().querySelector('.invalid-feedback')).toBeNull();
    expect(input().classList).not.toContain('is-invalid');
  });
});
