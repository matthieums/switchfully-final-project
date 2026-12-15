import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Location } from '@angular/common';
import { provideLocationMocks } from '@angular/common/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { Dashboard } from './dashboard';
import { ClassView } from '../class-view/class-view';
import { CourseView } from '../course-view/course-view';

@Component({ selector: 'app-class-view', template: '<p>class stub</p>' })
class ClassViewStub {}

@Component({ selector: 'app-course-view', template: '<p>course stub</p>' })
class CourseViewStub {}

@Component({ template: '<p>other page</p>' })
class OtherPage {}

describe('Dashboard', () => {
  let harness: RouterTestingHarness;
  let router: Router;

  const el = () => harness.routeNativeElement as HTMLElement;
  const tabs = () => Array.from(el().querySelectorAll<HTMLButtonElement>('button[role="tab"]'));
  const tab = (label: string) => tabs().find((t) => t.textContent?.trim() === label)!;

  async function setup(url = '/dashboard') {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: 'dashboard', component: Dashboard },
          { path: 'other', component: OtherPage },
        ]),
        provideLocationMocks(),
      ],
    }).overrideComponent(Dashboard, {
      remove: { imports: [ClassView, CourseView] },
      add: { imports: [ClassViewStub, CourseViewStub] },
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

  describe('tabs', () => {
    beforeEach(() => setup());

    it('renders the two tabs', () => {
      expect(tabs().map((t) => t.textContent?.trim())).toEqual(['Classes', 'Courses']);
    });

    it('shows the classes tab by default', () => {
      expect(el().querySelector('app-class-view')).not.toBeNull();
      expect(el().querySelector('app-course-view')).toBeNull();
      expect(tab('Classes').classList).toContain('active');
      expect(tab('Courses').classList).not.toContain('active');
    });

    it('marks the active tab for assistive technology', () => {
      expect(tab('Classes').getAttribute('aria-selected')).toBe('true');
      expect(tab('Courses').getAttribute('aria-selected')).toBe('false');
    });

    it('switches to the courses view when Courses is clicked', async () => {
      await click(tab('Courses'));

      expect(el().querySelector('app-course-view')).not.toBeNull();
      expect(el().querySelector('app-class-view')).toBeNull();
      expect(tab('Courses').classList).toContain('active');
      expect(tab('Classes').classList).not.toContain('active');
      expect(tab('Courses').getAttribute('aria-selected')).toBe('true');
    });

    it('switches back to the classes view', async () => {
      await click(tab('Courses'));
      await click(tab('Classes'));

      expect(el().querySelector('app-class-view')).not.toBeNull();
      expect(el().querySelector('app-course-view')).toBeNull();
    });

    it('keeps the same view when the active tab is clicked again', async () => {
      await click(tab('Classes'));

      expect(el().querySelector('app-class-view')).not.toBeNull();
      expect(tab('Classes').classList).toContain('active');
    });
  });

  describe('URL state', () => {
    it('writes the selected tab to the URL', async () => {
      await setup();

      await click(tab('Courses'));

      expect(router.url).toBe('/dashboard?tab=courses');
    });

    it('opens the tab given in the URL', async () => {
      await setup('/dashboard?tab=courses');

      expect(el().querySelector('app-course-view')).not.toBeNull();
      expect(el().querySelector('app-class-view')).toBeNull();
      expect(tab('Courses').classList).toContain('active');
    });

    it('clears the course and module when switching tab', async () => {
      await setup('/dashboard?tab=courses&course=2&module=1');

      await click(tab('Classes'));

      expect(router.url).toBe('/dashboard?tab=classes');
    });

    it('replaces the URL instead of adding a history entry when switching tabs', async () => {
      await setup();
      const navigate = vi.spyOn(router, 'navigate');

      await click(tab('Courses'));

      expect(navigate).toHaveBeenCalledWith(
        [],
        expect.objectContaining({
          queryParams: expect.objectContaining({ tab: 'courses' }),
          replaceUrl: true,
        }),
      );
    });

    it('restores the tab when returning to the dashboard URL', async () => {
      await setup('/dashboard');
      await click(tab('Courses'));
      const dashboardUrl = router.url;

      await harness.navigateByUrl('/other');
      expect(el().textContent).toContain('other page');

      await harness.navigateByUrl(dashboardUrl);

      expect(router.url).toBe('/dashboard?tab=courses');
      expect(el().querySelector('app-course-view')).not.toBeNull();
      expect(tab('Courses').classList).toContain('active');
    });
  });
});
