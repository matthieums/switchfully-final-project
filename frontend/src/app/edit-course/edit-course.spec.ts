import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { EditCourse } from './edit-course';
import { CourseService } from '../service/courseService';

describe('EditCourse', () => {
  let fixture: ComponentFixture<EditCourse>;
  let serviceMock: { getById: Mock; update: Mock };
  let routerMock: { navigate: Mock };

  const el = () => fixture.nativeElement as HTMLElement;
  const input = () => el().querySelector<HTMLInputElement>('#course-name')!;
  const form = () => el().querySelector<HTMLFormElement>('form')!;
  const fieldErrors = () =>
    Array.from(el().querySelectorAll('.invalid-feedback')).map((e) => e.textContent?.trim());
  const alert = () => el().querySelector('[role="alert"]');
  const button = (text: string) =>
    Array.from(el().querySelectorAll('button')).find((b) => b.textContent?.includes(text))!;

  async function render() {
    fixture = TestBed.createComponent(EditCourse);
    fixture.componentRef.setInput('courseId', '1');
    await fixture.whenStable();
  }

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
    serviceMock = {
      getById: vi.fn().mockReturnValue(of({ courseId: 1, name: 'Java Fundamentals' })),
      update: vi.fn().mockReturnValue(of({ courseId: 1, name: 'Spring Boot' })),
    };
    routerMock = { navigate: vi.fn().mockResolvedValue(true) };

    await TestBed.configureTestingModule({
      imports: [EditCourse],
      providers: [
        { provide: CourseService, useValue: serviceMock },
        { provide: Router, useValue: routerMock },
      ],
    }).compileComponents();
  });

  it('loads the course from the id in the URL and fills in its name', async () => {
    await render();

    expect(serviceMock.getById).toHaveBeenCalledWith(1);
    expect(input().value).toBe('Java Fundamentals');
  });

  it('shows an error and no form when the course cannot be loaded', async () => {
    serviceMock.getById.mockReturnValue(throwError(() => new Error('404')));
    await render();

    expect(alert()?.textContent).toContain('This course could not be loaded.');
    expect(el().querySelector('form')).toBeNull();
  });

  it('shows no error before the field is touched', async () => {
    await render();
    expect(el().querySelector('.invalid-feedback')).toBeNull();
  });

  it('shows the required error when the name is cleared', async () => {
    await render();
    await type('');
    await blur();

    expect(fieldErrors()).toEqual(['You must enter a valid name.']);
    expect(input().classList).toContain('is-invalid');
  });

  it('shows the blank error when the name is only spaces', async () => {
    await render();
    await type('   ');
    await blur();

    expect(fieldErrors()).toEqual(['The name cannot be only spaces.']);
  });

  it('does not call the service when the form is invalid', async () => {
    await render();
    await type('');
    await submit();

    expect(serviceMock.update).not.toHaveBeenCalled();
    expect(fieldErrors()).toEqual(['You must enter a valid name.']);
  });

  it('saves the new name and navigates back to the course', async () => {
    await render();
    await type('Spring Boot');
    await submit();

    expect(serviceMock.update).toHaveBeenCalledTimes(1);
    expect(serviceMock.update).toHaveBeenCalledWith(1, { name: 'Spring Boot' });
    expect(routerMock.navigate).toHaveBeenCalledWith(['/courses', 1]);
  });

  it('shows an alert and stays on the page when saving fails', async () => {
    serviceMock.update.mockReturnValue(throwError(() => new Error('500')));
    await render();
    await type('Spring Boot');
    await submit();

    expect(alert()?.textContent).toContain('The changes could not be saved.');
    expect(routerMock.navigate).not.toHaveBeenCalled();
  });

  it('goes back to the course without saving when cancel is clicked', async () => {
    await render();
    await type('Spring Boot');
    button('Cancel').click();
    await fixture.whenStable();

    expect(serviceMock.update).not.toHaveBeenCalled();
    expect(routerMock.navigate).toHaveBeenCalledWith(['/courses', 1]);
  });
});
