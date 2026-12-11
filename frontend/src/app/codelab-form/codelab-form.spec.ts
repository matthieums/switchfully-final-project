import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { CodelabForm } from './codelab-form';
import { CodelabService } from '../service/codelabService';
import { ToastService } from '../service/toastService';

describe('CodelabForm', () => {
  let fixture: ComponentFixture<CodelabForm>;
  let router: Router;
  let routeId: string | null;

  let codelabServiceMock: {
    getById: Mock;
    getAllSubModules: Mock;
    create: Mock;
    update: Mock;
  };

  let toastServiceMock: {
    success: Mock;
    error: Mock;
  };

  const el = () => fixture.nativeElement as HTMLElement;
  const input = () =>
    el().querySelector<HTMLInputElement>('input[type="text"], input:not([type])')!;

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

  async function setupComponent(idParam: string | null = null) {
    routeId = idParam;

    await TestBed.configureTestingModule({
      imports: [CodelabForm],
      providers: [
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: {
                get: (key: string) => (key === 'id' ? routeId : null),
              },
            },
          },
        },
        { provide: CodelabService, useValue: codelabServiceMock },
        { provide: ToastService, useValue: toastServiceMock },
      ],
    }).compileComponents();

    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);

    fixture = TestBed.createComponent(CodelabForm);
    await fixture.whenStable();
    TestBed.flushEffects();
    await fixture.whenStable();
  }

  beforeEach(() => {
    codelabServiceMock = {
      getById: vi.fn().mockReturnValue(
        of({
          id: 42,
          name: 'Existing Codelab',
          subModules: [{ subModuleId: 1, name: 'Intro' }],
        }),
      ),
      getAllSubModules: vi.fn().mockReturnValue(
        of([
          { subModuleId: 1, name: 'Intro' },
          { subModuleId: 2, name: 'Advanced' },
        ]),
      ),
      create: vi.fn().mockReturnValue(of({ id: 99, name: 'New Codelab' })),
      update: vi.fn().mockReturnValue(of({ id: 42, name: 'Updated Codelab' })),
    };

    toastServiceMock = {
      success: vi.fn(),
      error: vi.fn(),
    };
  });

  describe('Create Mode', () => {
    beforeEach(async () => {
      await setupComponent(null);
    });

    it('shows no error before the field is touched', () => {
      expect(el().querySelector('.invalid-feedback')).toBeNull();
    });

    it('shows the required error after blur on an empty field', async () => {
      await blur();
      expect(el().querySelector('.invalid-feedback')?.textContent).toContain(
        'You must enter a valid name.',
      );
    });

    it('shows maxLength error when name exceeds 100 characters', async () => {
      await type('a'.repeat(101));
      await blur();
      expect(el().querySelector('.invalid-feedback')?.textContent).toContain(
        'Name must be at most 100 characters.',
      );
    });

    it('does not call create when the form is invalid', async () => {
      await submit();
      expect(codelabServiceMock.create).not.toHaveBeenCalled();
    });

    it('creates codelab, shows toast, and navigates when valid', async () => {
      await type('Angular Signals');
      await submit();

      expect(codelabServiceMock.create).toHaveBeenCalledWith({
        name: 'Angular Signals',
      });
      expect(toastServiceMock.success).toHaveBeenCalledWith('Codelab created successfully.');
      expect(router.navigate).toHaveBeenCalledWith(['/codelab', 99]);
    });

    it('shows error toast when create fails', async () => {
      codelabServiceMock.create.mockReturnValueOnce(throwError(() => new Error('API Error')));

      await type('Angular Signals');
      await submit();

      expect(toastServiceMock.error).toHaveBeenCalledWith(
        'Something went wrong while saving the codelab.',
      );
      expect(router.navigate).not.toHaveBeenCalled();
    });
  });

  describe('Edit Mode', () => {
    beforeEach(async () => {
      await setupComponent('42');
    });

    it('loads existing codelab details and populates the input', () => {
      expect(codelabServiceMock.getById).toHaveBeenCalledWith(42);
      expect(codelabServiceMock.getAllSubModules).toHaveBeenCalledTimes(1);
      expect(input().value).toBe('Existing Codelab');
    });

    it('filters available submodules to exclude already assigned ones', () => {
      const available = fixture.componentInstance['availableSubModules']();
      expect(available).toEqual([{ subModuleId: 2, name: 'Advanced' }]);
    });

    it('adds and removes submodules and submits updated payload', async () => {
      const component = fixture.componentInstance;

      // Add submodule 2
      component.startAddingSubModule();
      component['selectedNewSubModuleId'].set(2);
      component.confirmAddSubModule();

      // Remove submodule 1
      component.removeSubModule(1);

      await type('Updated Codelab');
      await submit();

      expect(codelabServiceMock.update).toHaveBeenCalledWith(42, {
        name: 'Updated Codelab',
        subModuleIds: [2],
      });

      expect(toastServiceMock.success).toHaveBeenCalledWith('Codelab updated successfully.');
      expect(router.navigate).toHaveBeenCalledWith(['/codelab', 42]);
    });
  });
});
