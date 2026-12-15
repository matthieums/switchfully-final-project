import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { SubmoduleView } from './submodule-view';
import { SubmoduleService } from '../../service/submodule-service';
import { ListSubmodule } from '../../submodules/submodule.model';

describe('SubmoduleView', () => {
  let fixture: ComponentFixture<SubmoduleView>;
  let serviceMock: { getAll: Mock };

  const el = () => fixture.nativeElement as HTMLElement;

  const response: ListSubmodule = {
    subModules: [
      { id: 1, name: 'Variables and types' },
      { id: 2, name: 'Control flow' },
      { id: 3, name: 'Inheritance' },
    ],
  };

  async function setup(result: unknown = of(response)) {
    serviceMock = { getAll: vi.fn().mockReturnValue(result) };

    await TestBed.configureTestingModule({
      imports: [SubmoduleView],
      providers: [
        provideRouter([{ path: '**', children: [] }]),
        { provide: SubmoduleService, useValue: serviceMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(SubmoduleView);
  }

  async function settle() {
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  async function type(value: string) {
    const input = el().querySelector<HTMLInputElement>('input[type="search"]')!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
    await settle();
  }

  const cardNames = () =>
    Array.from(el().querySelectorAll('.card .card-title')).map((e) => e.textContent?.trim());

  const cardLinks = () =>
    Array.from(el().querySelectorAll<HTMLAnchorElement>('.card a.stretched-link'));

  describe('loading and errors', () => {
    it('loads the submodules once', async () => {
      await setup();
      await settle();

      expect(serviceMock.getAll).toHaveBeenCalledTimes(1);
    });

    it('shows three skeleton cards while loading', async () => {
      await setup(new Subject<ListSubmodule>());
      fixture.detectChanges();
      await Promise.resolve();
      fixture.detectChanges();

      expect(el().querySelectorAll('.placeholder-glow').length).toBe(3);
    });

    it('shows an error when the request fails', async () => {
      await setup(throwError(() => new Error('boom')));
      await settle();

      expect(el().querySelector('.alert-danger')?.textContent).toContain(
        'Unable to load the submodules.',
      );
      expect(el().querySelector('.card')).toBeNull();
    });
  });

  describe('list', () => {
    it('shows the "Submodules" header and the search box', async () => {
      await setup();
      await settle();

      expect(el().querySelector('h2')?.textContent).toContain('Submodules');
      expect(el().querySelector('input[type="search"]')).not.toBeNull();
    });

    it('unwraps the response and renders a card per submodule', async () => {
      await setup();
      await settle();

      expect(cardNames()).toEqual(['Variables and types', 'Control flow', 'Inheritance']);
    });

    it('shows an empty state when there are no submodules', async () => {
      await setup(of({ subModules: [] }));
      await settle();

      expect(el().textContent).toContain('No submodules yet.');
    });

    it('treats a missing list as empty', async () => {
      await setup(of({ subModules: null }));
      await settle();

      expect(el().textContent).toContain('No submodules yet.');
      expect(el().querySelector('.alert-danger')).toBeNull();
    });
  });

  describe('navigation', () => {
    it('links each card to its submodule page', async () => {
      await setup();
      await settle();

      expect(cardLinks().map((a) => a.getAttribute('href'))).toEqual([
        '/submodules/1',
        '/submodules/2',
        '/submodules/3',
      ]);
    });

    it('navigates to the submodule page when a card is clicked', async () => {
      await setup();
      await settle();
      const router = TestBed.inject(Router);

      cardLinks()[1].click();
      await fixture.whenStable();

      expect(router.url).toBe('/submodules/2');
    });

    it('keeps the right links after filtering', async () => {
      await setup();
      await settle();

      await type('inherit');

      expect(cardLinks().map((a) => a.getAttribute('href'))).toEqual(['/submodules/3']);
    });
  });

  describe('search', () => {
    it('filters by name, case-insensitively', async () => {
      await setup();
      await settle();

      await type('CONTROL');

      expect(cardNames()).toEqual(['Control flow']);
    });

    it('ignores surrounding spaces', async () => {
      await setup();
      await settle();

      await type('  variables  ');

      expect(cardNames()).toEqual(['Variables and types']);
    });

    it('shows a no-match message', async () => {
      await setup();
      await settle();

      await type('zzz');

      expect(cardNames()).toEqual([]);
      expect(el().textContent).toContain('No submodule matches "zzz".');
    });

    it('shows all submodules again when the search is cleared', async () => {
      await setup();
      await settle();

      await type('control');
      await type('');

      expect(cardNames().length).toBe(3);
    });
  });
});
