import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Observable, of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { SubmoduleOverview } from './submodule-overview';
import { SubmoduleService } from '../../service/submoduleService';
import { ListSubmoduleOverview } from '../submodule.model';

describe('SubmoduleOverview', () => {
  let fixture: ComponentFixture<SubmoduleOverview>;
  let serviceMock: { getSubmoduleOverviews: Mock };

  const response: ListSubmoduleOverview = {
    subModules: [
      { id: 7, name: 'Inheritance' },
      { id: 8, name: 'Polymorphism' },
    ],
  };

  const el = () => fixture.nativeElement as HTMLElement;

  async function setup(result: Observable<ListSubmoduleOverview> = of(response)) {
    serviceMock = { getSubmoduleOverviews: vi.fn().mockReturnValue(result) };

    await TestBed.configureTestingModule({
      imports: [SubmoduleOverview],
      providers: [{ provide: SubmoduleService, useValue: serviceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(SubmoduleOverview);
    fixture.componentRef.setInput('moduleId', 5);
    fixture.detectChanges();
  }

  it('requests the submodules of the supplied module ID', async () => {
    await setup();
    await fixture.whenStable();

    expect(serviceMock.getSubmoduleOverviews).toHaveBeenCalledTimes(1);
    expect(serviceMock.getSubmoduleOverviews).toHaveBeenCalledWith(5);
  });

  it('displays the returned submodule names', async () => {
    await setup();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(el().textContent).toContain('Submodules overview');
    expect(el().textContent).toContain('Inheritance');
    expect(el().textContent).toContain('Polymorphism');
  });

  it('shows a loading message until the service responds', async () => {
    const pending = new Subject<ListSubmoduleOverview>();
    await setup(pending);

    // Do not wait for stability before responding: the resource is still loading.
    TestBed.tick();
    fixture.detectChanges();
    expect(el().textContent).toContain('Loading submodules...');

    pending.next(response);
    pending.complete();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(el().textContent).not.toContain('Loading submodules...');
    expect(el().textContent).toContain('Inheritance');
  });

  it('displays no submodule rows when the module is empty', async () => {
    await setup(of({ subModules: [] }));
    await fixture.whenStable();
    fixture.detectChanges();

    expect(el().textContent).toContain('Submodules overview');
    expect(el().querySelectorAll('p')).toHaveLength(0);
  });

  it('shows an error message if the request fails', async () => {
    await setup(throwError(() => new Error('Server error')));
    await fixture.whenStable();
    fixture.detectChanges();

    expect(el().textContent).toContain('Something went wrong while loading submodules.');
    expect(el().textContent).not.toContain('Loading submodules...');
  });

  it('retrieves a new list when the module ID changes', async () => {
    await setup();
    await fixture.whenStable();

    serviceMock.getSubmoduleOverviews.mockReturnValue(of({
      subModules: [{ id: 9, name: 'SQL Joins' }],
    }));
    fixture.componentRef.setInput('moduleId', 6);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(serviceMock.getSubmoduleOverviews).toHaveBeenLastCalledWith(6);
    expect(el().textContent).toContain('SQL Joins');
    expect(el().textContent).not.toContain('Inheritance');
  });
});
