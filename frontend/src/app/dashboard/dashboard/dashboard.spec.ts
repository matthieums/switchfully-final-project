import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { vi } from 'vitest';
import { Dashboard } from './dashboard';
import { ClassView } from '../class-view/class-view';
import { CourseView } from '../course-view/course-view';
import { ModuleView } from '../module-view/module-view';
import { SubmoduleView } from '../submodule-view/submodule-view';
import { CodelabView } from '../codelab-view/codelab-view';
import { AuthService } from '../../auth.service/auth.service';

@Component({ selector: 'app-class-view', template: '<p>class stub</p>' })
class ClassViewStub {}

@Component({ selector: 'app-course-view', template: '<p>course stub</p>' })
class CourseViewStub {}

@Component({ selector: 'app-module-view', template: '<p>module stub</p>' })
class ModuleViewStub {}

@Component({ selector: 'app-submodule-view', template: '<p>submodule stub</p>' })
class SubmoduleViewStub {}

@Component({ selector: 'app-codelab-view', template: '<p>codelab stub</p>' })
class CodelabViewStub {}

@Component({ template: '<p>other page</p>' })
class OtherPage {}

type View = 'classes' | 'courses' | 'modules' | 'submodules' | 'codelabs';

const VIEWS: Record<View, { label: string; selector: string }> = {
  classes: { label: 'Classes', selector: 'app-class-view' },
  courses: { label: 'Courses', selector: 'app-course-view' },
  modules: { label: 'Modules', selector: 'app-module-view' },
  submodules: { label: 'Submodules', selector: 'app-submodule-view' },
  codelabs: { label: 'Codelabs', selector: 'app-codelab-view' },
};

const COACH_ONLY: View[] = ['modules', 'submodules', 'codelabs'];

describe('Dashboard', () => {
  let harness: RouterTestingHarness;
  let router: Router;

  const el = () => harness.routeNativeElement as HTMLElement;
  const tabs = () => Array.from(el().querySelectorAll<HTMLButtonElement>('button[role="tab"]'));
  const tab = (label: string) => tabs().find((t) => t.textContent?.trim() === label)!;
  const activeTabs = () => tabs().filter((t) => t.classList.contains('active'));

  async function setup(url = '/dashboard', options: { isCoach?: boolean } = {}) {
    const { isCoach = true } = options;

    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: 'dashboard', component: Dashboard },
          { path: 'other', component: OtherPage },
        ]),
        { provide: AuthService, useValue: { isCoach, isStudent: !isCoach } },
      ],
    }).overrideComponent(Dashboard, {
      remove: { imports: [ClassView, CourseView, ModuleView, SubmoduleView, CodelabView] },
      add: {
        imports: [ClassViewStub, CourseViewStub, ModuleViewStub, SubmoduleViewStub, CodelabViewStub],
      },
    });

    harness = await RouterTestingHarness.create(url);
    router = TestBed.inject(Router);
  }

  async function settle() {
    await harness.fixture.whenStable();
    harness.detectChanges();
  }

  async function click(button: HTMLButtonElement) {
    button.click();
    await settle();
  }

  /** The views currently rendered, by key. */
  const renderedViews = () =>
    (Object.keys(VIEWS) as View[]).filter((v) => el().querySelector(VIEWS[v].selector) !== null);

  describe('as a coach', () => {
    describe('tabs', () => {
      beforeEach(() => setup());

      it('renders the five tabs in order', () => {
        expect(tabs().map((t) => t.textContent?.trim())).toEqual([
          'Classes',
          'Courses',
          'Modules',
          'Submodules',
          'Codelabs',
        ]);
      });

      it('shows the classes tab by default', () => {
        expect(renderedViews()).toEqual(['classes']);
        expect(activeTabs().map((t) => t.textContent?.trim())).toEqual(['Classes']);
      });

      it('marks the active tab for assistive technology', () => {
        expect(tabs().map((t) => t.getAttribute('aria-selected'))).toEqual([
          'true',
          'false',
          'false',
          'false',
          'false',
        ]);
      });

      it.each(Object.keys(VIEWS) as View[])('switches to the %s view when its tab is clicked', async (view) => {
        await click(tab(VIEWS[view].label));

        expect(renderedViews()).toEqual([view]);
        expect(activeTabs().map((t) => t.textContent?.trim())).toEqual([VIEWS[view].label]);
        expect(tab(VIEWS[view].label).getAttribute('aria-selected')).toBe('true');
      });

      it('switches back to the classes view', async () => {
        await click(tab('Codelabs'));
        await click(tab('Classes'));

        expect(renderedViews()).toEqual(['classes']);
      });

      it('keeps the same view when the active tab is clicked again', async () => {
        await click(tab('Classes'));

        expect(renderedViews()).toEqual(['classes']);
        expect(activeTabs().map((t) => t.textContent?.trim())).toEqual(['Classes']);
      });
    });

    describe('URL state', () => {
      it('writes the selected tab to the URL', async () => {
        await setup();

        await click(tab('Codelabs'));

        expect(router.url).toBe('/dashboard?tab=codelabs');
      });

      it.each(Object.keys(VIEWS) as View[])('opens the "%s" tab given in the URL', async (view) => {
        await setup(`/dashboard?tab=${view}`);

        expect(renderedViews()).toEqual([view]);
        expect(activeTabs().map((t) => t.textContent?.trim())).toEqual([VIEWS[view].label]);
      });

      it('clears other parameters when switching tab', async () => {
        await setup('/dashboard?tab=courses&course=2&module=1');

        await click(tab('Codelabs'));

        expect(router.url).toBe('/dashboard?tab=codelabs');
      });

      it('replaces the URL instead of adding a history entry when switching tabs', async () => {
        await setup();
        const navigate = vi.spyOn(router, 'navigate');

        await click(tab('Codelabs'));

        expect(navigate).toHaveBeenCalledWith(
          [],
          expect.objectContaining({ queryParams: { tab: 'codelabs' }, replaceUrl: true }),
        );
      });

      it('restores the tab when returning to the dashboard URL', async () => {
        await setup('/dashboard');
        await click(tab('Codelabs'));
        const dashboardUrl = router.url;

        await harness.navigateByUrl('/other');
        expect(el().textContent).toContain('other page');

        await harness.navigateByUrl(dashboardUrl);

        expect(router.url).toBe('/dashboard?tab=codelabs');
        expect(renderedViews()).toEqual(['codelabs']);
      });
    });
  });

  describe('as a student', () => {
    it('only shows the Classes and Courses tabs', async () => {
      await setup('/dashboard', { isCoach: false });

      expect(tabs().map((t) => t.textContent?.trim())).toEqual(['Classes', 'Courses']);
    });

    it('shows the classes tab by default', async () => {
      await setup('/dashboard', { isCoach: false });

      expect(renderedViews()).toEqual(['classes']);
    });

    it('can still switch to the courses view', async () => {
      await setup('/dashboard', { isCoach: false });

      await click(tab('Courses'));

      expect(renderedViews()).toEqual(['courses']);
    });

    it.each(COACH_ONLY)('falls back to the classes tab when the URL asks for "%s"', async (view) => {
      await setup(`/dashboard?tab=${view}`, { isCoach: false });

      expect(renderedViews()).toEqual(['classes']);
      expect(activeTabs().map((t) => t.textContent?.trim())).toEqual(['Classes']);
    });
  });
});
