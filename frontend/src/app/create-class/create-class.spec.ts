import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { CreateClass } from './create-class';
import { ClassService } from '../service/classService';

describe('CreateClass', () => {
  let fixture: ComponentFixture<CreateClass>;
  let serviceMock: { create: Mock };

  const el = () => fixture.nativeElement as HTMLElement;
  const input = () => el().querySelector<HTMLInputElement>('input')!;
  const form = () => el().querySelector<HTMLFormElement>('form')!;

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
    serviceMock = { create: vi.fn().mockReturnValue(of({ id: 1, name: 'Java' })) };

    await TestBed.configureTestingModule({
      imports: [CreateClass],
      providers: [{ provide: ClassService, useValue: serviceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(CreateClass);
    await fixture.whenStable();
  });

  it('renders the input and the submit button', () => {
    expect(input()).not.toBeNull();
    expect(el().querySelector('button[type="submit"]')?.textContent).toContain('Create class');
  });

  it('shows no error before the field is touched', () => {
    expect(el().querySelector('.invalid-feedback')).toBeNull();
  });

  it('shows the required error after blur on an empty field', async () => {
    await blur();
    expect(el().querySelector('.invalid-feedback')?.textContent).toContain(
      'You must enter a valid name.',
    );
    expect(input().classList).toContain('is-invalid');
  });

  it('does not call the service when the form is invalid', async () => {
    await submit();
    expect(serviceMock.create).not.toHaveBeenCalled();
    // submitting an invalid form also reveals the error
    expect(el().querySelector('.invalid-feedback')).not.toBeNull();
  });

  it('calls the service with the typed name when valid', async () => {
    await type('Java Fundamentals');
    await submit();

    expect(serviceMock.create).toHaveBeenCalledTimes(1);
    expect(serviceMock.create).toHaveBeenCalledWith({
      name: 'Java Fundamentals',
      courseId: null,
    });
  });

  it('hides the error once a valid name is entered', async () => {
    await blur();
    await type('Java');
    expect(el().querySelector('.invalid-feedback')).toBeNull();
  });
});
