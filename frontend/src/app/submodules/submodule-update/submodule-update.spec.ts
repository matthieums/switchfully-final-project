import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { SubmoduleUpdate } from './submodule-update';
import { SubmoduleService } from '../../service/submoduleService';
import { UpdateSubmoduleResponse } from '../submodule.model';

describe('SubmoduleUpdate', () => {
  let fixture: ComponentFixture<SubmoduleUpdate>;
  let serviceMock: { updateSubmodule: Mock };

  const response: UpdateSubmoduleResponse = {
    oldName: 'Inheritance',
    updatedName: 'Advanced Inheritance',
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
    serviceMock = { updateSubmodule: vi.fn().mockReturnValue(of(response)) };

    await TestBed.configureTestingModule({
      imports: [SubmoduleUpdate],
      providers: [{ provide: SubmoduleService, useValue: serviceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(SubmoduleUpdate);
    fixture.componentRef.setInput('submoduleId', 7);
    fixture.componentRef.setInput('currentName', 'Inheritance');
    fixture.detectChanges();
  });

  it('initially shows the Edit button and hides the form', () => {
    expect(el().textContent).toContain('Edit');
    expect(el().querySelector('form')).toBeNull();
  });

  it('prefills the current name and disables Save changes', () => {
    openForm();

    expect(el().querySelector<HTMLInputElement>('input')!.value).toBe('Inheritance');
    expect(submitButton().disabled).toBe(true);
  });

  it('discards unsaved changes when cancelling and reopening the form', () => {
    openForm();
    typeName('Another name');

    el().querySelector<HTMLButtonElement>('button[type="button"]')!.click();
    fixture.detectChanges();

    expect(el().querySelector('form')).toBeNull();
    expect(serviceMock.updateSubmodule).not.toHaveBeenCalled();

    openForm();
    expect(el().querySelector<HTMLInputElement>('input')!.value).toBe('Inheritance');
  });

  it('shows an error for an empty name or a name containing only whitespace', () => {
    openForm();
    typeName('');
    el().querySelector('input')!.dispatchEvent(new Event('blur'));
    fixture.detectChanges();

    expect(el().textContent).toContain('Name is required.');
    expect(submitButton().disabled).toBe(true);

    typeName('   ');
    expect(el().textContent).toContain('Name cannot contain only whitespace.');
    expect(submitButton().disabled).toBe(true);
  });

  it('rejects names longer than 100 characters', () => {
    openForm();
    typeName('a'.repeat(101));
    el().querySelector('input')!.dispatchEvent(new Event('blur'));
    fixture.detectChanges();

    expect(el().textContent).toContain('Name cannot exceed 100 characters.');
    expect(submitButton().disabled).toBe(true);

    typeName('a'.repeat(100));
    expect(submitButton().disabled).toBe(false);
  });

  it('does not call the service for an unchanged or invalid name', () => {
    openForm();
    const form = el().querySelector('form')!;
    form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));

    typeName('');
    form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));

    expect(serviceMock.updateSubmodule).not.toHaveBeenCalled();
  });

  it('updates the submodule, emits the response and closes the form', () => {
    const updated = vi.fn();
    fixture.componentInstance.submoduleUpdated.subscribe(updated);

    openForm();
    typeName('Advanced Inheritance');
    submitButton().click();
    fixture.detectChanges();

    expect(serviceMock.updateSubmodule).toHaveBeenCalledTimes(1);
    expect(serviceMock.updateSubmodule).toHaveBeenCalledWith(7, { newName: 'Advanced Inheritance' });
    expect(updated).toHaveBeenCalledWith(response);
    expect(el().textContent).toContain('Inheritance was renamed to Advanced Inheritance.');
    expect(el().querySelector('form')).toBeNull();
  });

  it('disables Save and Cancel while saving', () => {
    const pending = new Subject<UpdateSubmoduleResponse>();
    serviceMock.updateSubmodule.mockReturnValue(pending);

    openForm();
    typeName('Advanced Inheritance');
    submitButton().click();
    fixture.detectChanges();

    expect(submitButton().disabled).toBe(true);
    expect(submitButton().textContent).toContain('Saving...');
    expect(el().querySelector<HTMLButtonElement>('button[type="button"]')!.disabled).toBe(true);
    submitButton().click();
    expect(serviceMock.updateSubmodule).toHaveBeenCalledTimes(1);

    pending.next(response);
    pending.complete();
    fixture.detectChanges();

    expect(el().querySelector('form')).toBeNull();
  });

  it('shows an error and keeps the form open if updating fails', () => {
    serviceMock.updateSubmodule.mockReturnValue(throwError(() => new Error('Server error')));
    const updated = vi.fn();
    fixture.componentInstance.submoduleUpdated.subscribe(updated);

    openForm();
    typeName('Advanced Inheritance');
    submitButton().click();
    fixture.detectChanges();

    expect(el().textContent).toContain('Could not update submodule.');
    expect(el().querySelector<HTMLInputElement>('input')!.value).toBe('Advanced Inheritance');
    expect(submitButton().disabled).toBe(false);
    expect(updated).not.toHaveBeenCalled();
  });
});
