import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { CreateClass } from './create-class';
import { ClassService } from '../service/classService';

describe('CreateClass', () => {
  let fixture: ComponentFixture<CreateClass>;
  let serviceMock: { create: Mock };
  let routerMock: { navigate: Mock };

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
    routerMock = { navigate: vi.fn().mockResolvedValue(true) };

    await TestBed.configureTestingModule({
      imports: [CreateClass],
      providers: [
        { provide: ClassService, useValue: serviceMock },
        { provide: Router, useValue: routerMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CreateClass);
    await fixture.whenStable();
  });


  it('redirects to the new class after a successful creation', async () => {
    await type('Java Fundamentals');
    await submit();

    expect(routerMock.navigate).toHaveBeenCalledWith(['/class', 1]);
  });

  it('does not redirect when the request fails', async () => {
    serviceMock.create.mockReturnValue(throwError(() => new Error('boom')));
    await type('Java');
    await submit();

    expect(routerMock.navigate).not.toHaveBeenCalled();
  });

  it('does not redirect when the form is invalid', async () => {
    await submit();

    expect(routerMock.navigate).not.toHaveBeenCalled();
  });
});
