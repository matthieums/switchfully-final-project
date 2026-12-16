import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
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

const VIEWS: Record<View, string> = {
  classes: 'app-class-view',
  courses: 'app-course-view',
  modules: 'app-module-view',
  submodules: 'app-submodule-view',
  codelabs: 'app-codelab-view',
};

const ALL_VIEWS = Object.keys(VIEWS) as View[];
const COACH_ONLY: View[] = ['modules', 'submodules', 'codelabs'];

describe('Dashboard', () => {
  let harness: RouterTestingHarness;

  const el = () => harness.routeNativeElement as HTMLElement;

  /** The views currently rendered, by key. */
  const renderedViews = () => ALL_VIEWS.filter((v) => el().querySelector(VIEWS[v]) !== null);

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
        imports: [
          ClassViewStub,
          CourseViewStub,
          ModuleViewStub,
          SubmoduleViewStub,
          CodelabViewStub,
        ],
      },
    });

    harness = await RouterTestingHarness.create(url);
  }

  describe('as a coach', () => {
    it('shows the classes view by default when no tab parameter is provided', async () => {
      await setup('/dashboard');

      expect(renderedViews()).toEqual(['classes']);
    });

    it.each(ALL_VIEWS)('renders the "%s" view when specified in the URL', async (view) => {
      await setup(`/dashboard?tab=${view}`);

      expect(renderedViews()).toEqual([view]);
    });

    it('updates the rendered view when query parameters change', async () => {
      await setup('/dashboard?tab=classes');
      expect(renderedViews()).toEqual(['classes']);

      await harness.navigateByUrl('/dashboard?tab=codelabs');
      expect(renderedViews()).toEqual(['codelabs']);
    });

    it('ignores extra query parameters when determining the active view', async () => {
      await setup('/dashboard?tab=courses&course=2&module=1');

      expect(renderedViews()).toEqual(['courses']);
    });

    it('restores the view when returning to the dashboard URL', async () => {
      await setup('/dashboard?tab=codelabs');
      expect(renderedViews()).toEqual(['codelabs']);

      await harness.navigateByUrl('/other');
      expect(el().textContent).toContain('other page');

      await harness.navigateByUrl('/dashboard?tab=codelabs');
      expect(renderedViews()).toEqual(['codelabs']);
    });

    it('renders nothing when given an unknown tab value', async () => {
      await setup('/dashboard?tab=unknown');

      expect(renderedViews()).toEqual([]);
    });
  });

  describe('as a student', () => {
    it('shows the classes view by default', async () => {
      await setup('/dashboard', { isCoach: false });

      expect(renderedViews()).toEqual(['classes']);
    });

    it('renders the courses view when requested in the URL', async () => {
      await setup('/dashboard?tab=courses', { isCoach: false });

      expect(renderedViews()).toEqual(['courses']);
    });

    it.each(COACH_ONLY)(
      'falls back to the classes view when the URL asks for "%s"',
      async (view) => {
        await setup(`/dashboard?tab=${view}`, { isCoach: false });

        expect(renderedViews()).toEqual(['classes']);
      },
    );
  });
});
