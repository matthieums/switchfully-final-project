import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { SubmoduleCreate } from './submodule-create';
import { SubmoduleService } from '../../service/submoduleService';
import { CreateSubmoduleResponse } from '../submodule.model';

describe('SubmoduleCreate', () => {
  let fixture: ComponentFixture<SubmoduleCreate>;
  let serviceMock: { createSubmodule: Mock };

  const response: CreateSubmoduleResponse = {
    subModuleId: 7,
    moduleId: 5,
    name: 'Inheritance',
  };

  const el = () => fixture.nativeElement as HTMLElement;
  const submitButton = () => el().querySelector<HTMLButtonElement>('button[type="submit"]')!;

  function openForm() {
    el().querySelector<HTMLButtonElement>('button[type="button"]')!.click();
    fixture.detectChanges();
  }

  function typeName(name: string) {
    const input = el().querySelector<HTMLInputElement>('input')!;
    input.value = name;
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
  }

  beforeEach(async () => {
    serviceMock = { createSubmodule: vi.fn().mockReturnValue(of(response)) };

    await TestBed.configureTestingModule({
      imports: [SubmoduleCreate],
      providers: [{ provide: SubmoduleService, useValue: serviceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(SubmoduleCreate);
    fixture.componentRef.setInput('moduleId', 5);
    fixture.detectChanges();
  });

  it('initially hides the form', () => {
    expect(el().querySelector('form')).toBeNull();
    expect(el().textContent).toContain('+ Create submodule');
  });

  it('opens the form and closes it when Cancel is clicked', () => {
    openForm();
    expect(el().querySelector('form')).not.toBeNull();

    el().querySelector<HTMLButtonElement>('button[type="button"]')!.click();
    fixture.detectChanges();

    expect(el().querySelector('form')).toBeNull();
  });

  it('shows a required error after leaving an empty input', () => {
    openForm();
    expect(el().textContent).not.toContain('Name is required.');

    el().querySelector('input')!.dispatchEvent(new Event('blur'));
    fixture.detectChanges();

    expect(el().textContent).toContain('Name is required.');
    expect(submitButton().disabled).toBe(true);
  });

  it('rejects whitespace and names longer than 100 characters', () => {
    openForm();
    typeName('   ');
    expect(submitButton().disabled).toBe(true);

    typeName('a'.repeat(101));
    expect(submitButton().disabled).toBe(true);
    expect(fixture.componentInstance.submoduleForm.controls.name.hasError('maxlength')).toBe(true);

    typeName('a'.repeat(100));
    expect(submitButton().disabled).toBe(false);
  });

  it('does not call the service when the form is invalid', () => {
    openForm();
    el().querySelector('form')!.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));

    expect(serviceMock.createSubmodule).not.toHaveBeenCalled();
  });

  it('creates a submodule, emits the response and clears the form', () => {
    const created = vi.fn();
    fixture.componentInstance.submoduleCreated.subscribe(created);

    openForm();
    typeName('Inheritance');
    submitButton().click();
    fixture.detectChanges();

    expect(serviceMock.createSubmodule).toHaveBeenCalledTimes(1);
    expect(serviceMock.createSubmodule).toHaveBeenCalledWith(5, { name: 'Inheritance' });
    expect(created).toHaveBeenCalledWith(response);
    expect(el().textContent).toContain('Inheritance was successfully created.');
    expect(fixture.componentInstance.submoduleForm.controls.name.value).toBe('');
    expect(el().querySelector('form')).toBeNull();
  });

  it('disables the submit button while saving', () => {
    const pending = new Subject<CreateSubmoduleResponse>();
    serviceMock.createSubmodule.mockReturnValue(pending);

    openForm();
    typeName('Inheritance');
    submitButton().click();
    fixture.detectChanges();

    expect(submitButton().disabled).toBe(true);
    expect(submitButton().textContent).toContain('creating...');
    submitButton().click();
    expect(serviceMock.createSubmodule).toHaveBeenCalledTimes(1);

    pending.next(response);
    pending.complete();
    fixture.detectChanges();

    expect(el().textContent).toContain('Inheritance was successfully created.');
  });

  it('shows an error and keeps the entered name if creation fails', () => {
    serviceMock.createSubmodule.mockReturnValue(throwError(() => new Error('Server error')));
    const created = vi.fn();
    fixture.componentInstance.submoduleCreated.subscribe(created);

    openForm();
    typeName('Inheritance');
    submitButton().click();
    fixture.detectChanges();

    expect(el().textContent).toContain('Could not create submodule');
    expect(el().querySelector<HTMLInputElement>('input')!.value).toBe('Inheritance');
    expect(submitButton().disabled).toBe(false);
    expect(created).not.toHaveBeenCalled();
  });
});
