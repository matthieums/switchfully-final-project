import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { ModuleView } from './module-view';
import { ModuleService } from '../../service/module-service';
import { ModuleResponse } from '../../modules/module.model';

describe('ModuleView', () => {
  let fixture: ComponentFixture<ModuleView>;
  let serviceMock: { getAll: Mock };

  const el = () => fixture.nativeElement as HTMLElement;

  const modules: ModuleResponse[] = [
    { id: 1, name: 'Java basics' },
    { id: 2, name: 'Object-oriented programming' },
    { id: 3, name: 'Collections' },
  ];

  async function setup(response: unknown = of(modules)) {
    serviceMock = { getAll: vi.fn().mockReturnValue(response) };

    await TestBed.configureTestingModule({
      imports: [ModuleView],
      providers: [
        provideRouter([{ path: '**', children: [] }]),
        { provide: ModuleService, useValue: serviceMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ModuleView);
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
    it('loads the modules once', async () => {
      await setup();
      await settle();

      expect(serviceMock.getAll).toHaveBeenCalledTimes(1);
    });

    it('shows three skeleton cards while loading', async () => {
      await setup(new Subject<ModuleResponse[]>());
      fixture.detectChanges();
      await Promise.resolve();
      fixture.detectChanges();

      expect(el().querySelectorAll('.placeholder-glow').length).toBe(3);
    });

    it('shows an error when the request fails', async () => {
      await setup(throwError(() => new Error('boom')));
      await settle();

      expect(el().querySelector('.alert-danger')?.textContent).toContain(
        'Unable to load the modules.',
      );
      expect(el().querySelector('.card')).toBeNull();
    });
  });

  describe('list', () => {
    it('shows the "Modules" header and the search box', async () => {
      await setup();
      await settle();

      expect(el().querySelector('h2')?.textContent).toContain('Modules');
      expect(el().querySelector('input[type="search"]')).not.toBeNull();
    });

    it('renders a card per module', async () => {
      await setup();
      await settle();

      expect(cardNames()).toEqual(['Java basics', 'Object-oriented programming', 'Collections']);
    });

    it('shows an empty state when there are no modules', async () => {
      await setup(of([]));
      await settle();

      expect(el().textContent).toContain('No modules yet.');
    });
  });

  describe('navigation', () => {
    it('links each card to its module detail page', async () => {
      await setup();
      await settle();

      expect(cardLinks().map((a) => a.getAttribute('href'))).toEqual([
        '/modules/1',
        '/modules/2',
        '/modules/3',
      ]);
    });

    it('makes the whole card clickable', async () => {
      await setup();
      await settle();

      expect(cardLinks().every((a) => a.classList.contains('stretched-link'))).toBe(true);
    });

    it('navigates to the module page when a card is clicked', async () => {
      await setup();
      await settle();
      const router = TestBed.inject(Router);

      cardLinks()[1].click();
      await fixture.whenStable();

      expect(router.url).toBe('/modules/2');
    });

    it('keeps the right links after filtering', async () => {
      await setup();
      await settle();

      await type('collections');

      expect(cardLinks().map((a) => a.getAttribute('href'))).toEqual(['/modules/3']);
    });
  });

  describe('search', () => {
    it('filters by name, case-insensitively', async () => {
      await setup();
      await settle();

      await type('JAVA');

      expect(cardNames()).toEqual(['Java basics']);
    });

    it('matches part of a name', async () => {
      await setup();
      await settle();

      await type('ion');

      expect(cardNames()).toEqual(['Collections']);
    });

    it('ignores surrounding spaces', async () => {
      await setup();
      await settle();

      await type('  collections  ');

      expect(cardNames()).toEqual(['Collections']);
    });

    it('shows a no-match message', async () => {
      await setup();
      await settle();

      await type('zzz');

      expect(cardNames()).toEqual([]);
      expect(el().textContent).toContain('No module matches "zzz".');
    });

    it('shows all modules again when the search is cleared', async () => {
      await setup();
      await settle();

      await type('java');
      await type('');

      expect(cardNames().length).toBe(3);
    });
  });
});
