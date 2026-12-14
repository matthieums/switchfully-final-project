import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { CodelabDetail } from './codelab-detail';
import { CodelabService } from '../service/codelabService';
import { ToastService } from '../service/toastService';

describe('CodelabDetail', () => {
  let fixture: ComponentFixture<CodelabDetail>;
  let routeId: string | null;

  let codelabServiceMock: {
    getById: Mock;
    getAllSubModules: Mock;
    update: Mock;
  };

  let toastServiceMock: {
    success: Mock;
    error: Mock;
  };

  const el = () => fixture.nativeElement as HTMLElement;
  const input = () => el().querySelector<HTMLInputElement>('#codelabName')!;
  const form = () => el().querySelector<HTMLFormElement>('form')!;

  async function flushAsync() {
    await new Promise((resolve) => setTimeout(resolve, 0));
    TestBed.flushEffects();
    await fixture.whenStable();
  }

  async function type(value: string) {
    input().value = value;
    input().dispatchEvent(new Event('input'));
    await flushAsync();
  }

  async function submit() {
    form().dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }));
    await flushAsync();
  }

  async function setupComponent(idParam: string | null) {
    routeId = idParam;

    await TestBed.configureTestingModule({
      imports: [CodelabDetail],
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

    fixture = TestBed.createComponent(CodelabDetail);
    fixture.autoDetectChanges(true);
    await flushAsync();
  }

  beforeEach(() => {
    codelabServiceMock = {
      getById: vi.fn().mockReturnValue(
        of({
          id: 7,
          name: 'TypeScript Deep Dive',
          subModules: [
            { subModuleId: 10, name: 'Generics' },
            { subModuleId: 11, name: 'Decorators' },
          ],
        }),
      ),
      getAllSubModules: vi.fn().mockReturnValue(
        of([
          { subModuleId: 10, name: 'Generics' },
          { subModuleId: 11, name: 'Decorators' },
          { subModuleId: 12, name: 'Utility Types' },
        ]),
      ),
      update: vi.fn().mockReturnValue(of({ id: 7, name: 'Updated Codelab' })),
    };

    toastServiceMock = {
      success: vi.fn(),
      error: vi.fn(),
    };
  });

  it('should create', async () => {
    await setupComponent(null);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('fetches codelab and all submodules by route id', async () => {
    await setupComponent('7');

    expect(codelabServiceMock.getById).toHaveBeenCalledTimes(1);
    expect(codelabServiceMock.getById).toHaveBeenCalledWith(7);
    expect(codelabServiceMock.getAllSubModules).toHaveBeenCalledTimes(1);
    expect(fixture.componentInstance['codelab']()?.name).toBe('TypeScript Deep Dive');
    expect(el().textContent).toContain('TypeScript Deep Dive');
  });

  it('shows error toast when initial load fails', async () => {
    codelabServiceMock.getById.mockReturnValueOnce(throwError(() => new Error('Load failed')));
    await setupComponent('7');

    expect(toastServiceMock.error).toHaveBeenCalledWith('Failed to load codelab details.');
  });

  describe('Edit Mode', () => {
    beforeEach(async () => {
      await setupComponent('7');
      fixture.componentInstance['enterEditMode']();
      await flushAsync();
    });

    it('filters available submodules to exclude already assigned ones', () => {
      const available = fixture.componentInstance['availableSubModules']();
      expect(available).toEqual([{ subModuleId: 12, name: 'Utility Types' }]);
    });

    it('adds and removes submodules, updates name, and submits updated payload', async () => {
      const component = fixture.componentInstance;

      // Enable name editing & type new name
      component['enableNameEdit']();
      await flushAsync();
      await type('Updated Codelab');

      // Add submodule 12
      component['startAddingSubModule']();
      component['selectedNewSubModuleId'].set(12);
      component['confirmAddSubModule']();

      // Remove submodule 10
      component['removeSubModule'](10);

      await submit();

      expect(codelabServiceMock.update).toHaveBeenCalledWith(7, {
        name: 'Updated Codelab',
        subModuleIds: [11,12],
      });

      expect(toastServiceMock.success).toHaveBeenCalledWith('Codelab updated successfully.');
      expect(component['isEditing']()).toBe(false);
      expect(component['codelab']()?.name).toBe('Updated Codelab');
    });
  });
});
