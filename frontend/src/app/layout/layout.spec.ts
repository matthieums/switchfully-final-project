import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { Layout } from './layout';
import { Header } from './header/header';
import { Footer } from './footer/footer';
import { AuthService } from '../auth.service/auth.service';

@Component({ selector: 'app-header', template: '<header>header stub</header>' })
class HeaderStub {}

@Component({ selector: 'app-footer', template: '<footer>footer stub</footer>' })
class FooterStub {}

@Component({ template: '<p>dummy page</p>' })
class DummyPage {}

type Section = 'classes' | 'courses' | 'modules' | 'submodules' | 'codelabs';

const SECTIONS: Record<Section, string> = {
  classes: 'Classes',
  courses: 'Courses',
  modules: 'Modules',
  submodules: 'Submodules',
  codelabs: 'Codelabs',
};

describe('Layout', () => {
  let harness: RouterTestingHarness;
  let router: Router;

  const el = () => harness.fixture.nativeElement as HTMLElement;
  const sidebar = () => el().querySelector('aside.chalkboard-sidebar');
  const navLinks = () => Array.from(el().querySelectorAll<HTMLAnchorElement>('aside .nav-link'));
  const navLink = (label: string) => navLinks().find((a) => a.textContent?.trim() === label)!;
  const activeLinks = () => navLinks().filter((a) => a.classList.contains('active'));

  async function setup(url = '/dashboard', options: { isCoach?: boolean } = {}) {
    const { isCoach = true } = options;

    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          {
            path: '',
            component: Layout,
            children: [
              { path: '', component: DummyPage },
              { path: 'dashboard', component: DummyPage },
              { path: 'class/:id', component: DummyPage },
              { path: 'create-class', component: DummyPage },
              { path: 'courses/:id', component: DummyPage },
              { path: 'modules/:id', component: DummyPage },
              { path: 'submodules/:id', component: DummyPage },
              { path: 'codelabs/:id', component: DummyPage },
              { path: 'other', component: DummyPage },
            ],
          },
        ]),
        { provide: AuthService, useValue: { isCoach, isStudent: !isCoach } },
      ],
    }).overrideComponent(Layout, {
      remove: { imports: [Header, Footer] },
      add: { imports: [HeaderStub, FooterStub] },
    });

    harness = await RouterTestingHarness.create(url);
    router = TestBed.inject(Router);
  }

  async function click(link: HTMLAnchorElement) {
    link.click();
    await harness.fixture.whenStable();
    harness.detectChanges();
  }

  describe('sidebar visibility', () => {
    it('hides the sidebar on the root landing page ("/")', async () => {
      await setup('/');

      expect(sidebar()).toBeNull();
    });

    it('shows the sidebar on application routes', async () => {
      await setup('/dashboard');

      expect(sidebar()).not.toBeNull();
    });

    it('toggles the sidebar when navigating between "/" and "/dashboard"', async () => {
      await setup('/');
      expect(sidebar()).toBeNull();

      await harness.navigateByUrl('/dashboard');
      expect(sidebar()).not.toBeNull();
    });
  });

  describe('as a coach', () => {
    it('renders all five navigation links in order', async () => {
      await setup('/dashboard');

      expect(navLinks().map((a) => a.textContent?.trim())).toEqual([
        'Classes',
        'Courses',
        'Modules',
        'Submodules',
        'Codelabs',
      ]);
    });

    it('highlights Classes by default on /dashboard', async () => {
      await setup('/dashboard');

      expect(activeLinks().map((a) => a.textContent?.trim())).toEqual(['Classes']);
    });

    it.each(Object.keys(SECTIONS) as Section[])(
      'highlights "%s" when on /dashboard?tab=%s',
      async (section) => {
        await setup(`/dashboard?tab=${section}`);

        expect(activeLinks().map((a) => a.textContent?.trim())).toEqual([SECTIONS[section]]);
      },
    );

    it.each([
      ['/class/1', 'Classes'],
      ['/create-class', 'Classes'],
      ['/courses/2', 'Courses'],
      ['/modules/3', 'Modules'],
      ['/submodules/4', 'Submodules'],
      ['/codelabs/5', 'Codelabs'],
    ])('highlights %s on detail route "%s"', async (route, expectedLabel) => {
      await setup(route);

      expect(activeLinks().map((a) => a.textContent?.trim())).toEqual([expectedLabel]);
    });

    it('highlights nothing on unrelated routes', async () => {
      await setup('/other');

      expect(activeLinks()).toEqual([]);
    });

    it('navigates to /dashboard?tab=codelabs when clicking Codelabs', async () => {
      await setup('/dashboard');

      await click(navLink('Codelabs'));

      expect(router.url).toBe('/dashboard?tab=codelabs');
      expect(activeLinks().map((a) => a.textContent?.trim())).toEqual(['Codelabs']);
    });

    it('navigates to /dashboard?tab=classes when clicking the brand logo', async () => {
      await setup('/dashboard?tab=codelabs');
      const brand = el().querySelector<HTMLAnchorElement>('a.sidebar-brand')!;

      await click(brand);

      expect(router.url).toBe('/dashboard?tab=classes');
      expect(activeLinks().map((a) => a.textContent?.trim())).toEqual(['Classes']);
    });
  });

  describe('as a student', () => {
    it('only renders the Classes and Courses links', async () => {
      await setup('/dashboard', { isCoach: false });

      expect(navLinks().map((a) => a.textContent?.trim())).toEqual(['Classes', 'Courses']);
    });
  });
});
