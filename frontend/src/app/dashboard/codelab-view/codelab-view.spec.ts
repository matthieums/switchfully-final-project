import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, Subject, throwError } from 'rxjs';
import { vi, type Mock } from 'vitest';
import { CodelabView } from './codelab-view';
import { CodelabResponse, CodelabService } from '../../service/codelabService';

describe('CodelabView', () => {
  let fixture: ComponentFixture<CodelabView>;
  let serviceMock: { getAllCodelabs: Mock };

  const el = () => fixture.nativeElement as HTMLElement;

  const codelabs: CodelabResponse[] = [
    { id: 1, name: 'Hello World' },
    { id: 2, name: 'Primitive types' },
    { id: 3, name: 'Your first class' },
  ];

  async function setup(result: unknown = of(codelabs)) {
    serviceMock = { getAllCodelabs: vi.fn().mockReturnValue(result) };

    await TestBed.configureTestingModule({
      imports: [CodelabView],
      providers: [
        provideRouter([{ path: '**', children: [] }]),
        { provide: CodelabService, useValue: serviceMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CodelabView);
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
    it('loads the codelabs once', async () => {
      await setup();
      await settle();

      expect(serviceMock.getAllCodelabs).toHaveBeenCalledTimes(1);
    });

    it('shows three skeleton cards while loading', async () => {
      await setup(new Subject<CodelabResponse[]>());
      fixture.detectChanges();
      await Promise.resolve();
      fixture.detectChanges();

      expect(el().querySelectorAll('.placeholder-glow').length).toBe(3);
    });

    it('shows an error when the request fails', async () => {
      await setup(throwError(() => new Error('boom')));
      await settle();

      expect(el().querySelector('.alert-danger')?.textContent).toContain(
        'Unable to load the codelabs.',
      );
      expect(el().querySelector('.card')).toBeNull();
    });
  });

  describe('list', () => {
    it('shows the "Codelabs" header, search box, and new codelab button', async () => {
      await setup();
      await settle();

      expect(el().querySelector('h2')?.textContent).toContain('Codelabs');
      expect(el().querySelector('input[type="search"]')).not.toBeNull();
      expect(el().querySelector('a[href="/codelabs/new"]')?.textContent).toContain('New codelab');
    });

    it('renders a card per codelab', async () => {
      await setup();
      await settle();

      expect(cardNames()).toEqual(['Hello World', 'Primitive types', 'Your first class']);
    });

    it('shows an empty state when there are no codelabs', async () => {
      await setup(of([]));
      await settle();

      expect(el().textContent).toContain('No codelabs yet.');
    });
  });

  describe('navigation', () => {
    it('links each card to its codelab page', async () => {
      await setup();
      await settle();

      expect(cardLinks().map((a) => a.getAttribute('href'))).toEqual([
        '/codelabs/1',
        '/codelabs/2',
        '/codelabs/3',
      ]);
    });

    it('navigates to the codelab page when a card is clicked', async () => {
      await setup();
      await settle();
      const router = TestBed.inject(Router);

      cardLinks()[2].click();
      await fixture.whenStable();

      expect(router.url).toBe('/codelabs/3');
    });

    it('keeps the right links after filtering', async () => {
      await setup();
      await settle();

      await type('primitive');

      expect(cardLinks().map((a) => a.getAttribute('href'))).toEqual(['/codelabs/2']);
    });

    it('navigates to /codelabs/new when clicking New codelab', async () => {
      await setup();
      await settle();
      const router = TestBed.inject(Router);

      el().querySelector<HTMLAnchorElement>('a[href="/codelabs/new"]')!.click();
      await fixture.whenStable();

      expect(router.url).toBe('/codelabs/new');
    });
  });

  describe('search', () => {
    it('filters by name, case-insensitively', async () => {
      await setup();
      await settle();

      await type('HELLO');

      expect(cardNames()).toEqual(['Hello World']);
    });

    it('matches part of a name', async () => {
      await setup();
      await settle();

      await type('class');

      expect(cardNames()).toEqual(['Your first class']);
    });

    it('ignores surrounding spaces', async () => {
      await setup();
      await settle();

      await type('  hello world  ');

      expect(cardNames()).toEqual(['Hello World']);
    });

    it('shows a no-match message', async () => {
      await setup();
      await settle();

      await type('zzz');

      expect(cardNames()).toEqual([]);
      expect(el().textContent).toContain('No codelab matches "zzz".');
    });

    it('shows all codelabs again when the search is cleared', async () => {
      await setup();
      await settle();

      await type('hello');
      await type('');

      expect(cardNames().length).toBe(3);
    });
  });
});
