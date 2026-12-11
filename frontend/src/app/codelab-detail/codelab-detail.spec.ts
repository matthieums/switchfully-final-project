import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { CodelabDetail } from './codelab-detail';
import { CodelabService } from '../service/codelabService';

describe('CodelabDetail', () => {
  let fixture: ComponentFixture<CodelabDetail>;
  let codelabServiceMock: { getById: Mock };
  let routeId: string | null;

  const el = () => fixture.nativeElement as HTMLElement;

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
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CodelabDetail);
    await fixture.whenStable();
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
    };
  });

  it('should create', async () => {
    await setupComponent(null);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('fetches codelab by route id and sets the signal', async () => {
    await setupComponent('7');

    expect(codelabServiceMock.getById).toHaveBeenCalledTimes(1);
    expect(codelabServiceMock.getById).toHaveBeenCalledWith(7);
    expect(fixture.componentInstance['codelab']()?.name).toBe('TypeScript Deep Dive');
    expect(el().textContent).toContain('TypeScript Deep Dive');
  });
});
